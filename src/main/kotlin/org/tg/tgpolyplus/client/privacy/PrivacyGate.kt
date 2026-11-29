package org.tg.tgpolyplus.client.privacy

import org.tg.tgpolyplus.libs.ktor.client.plugins.api.createClientPlugin
import org.tg.tgpolyplus.libs.ktor.http.Url
import org.tg.tgpolyplus.client.TGPolyPlusConfig
import org.tg.tgpolyplus.privacy.PrivacyConsent

class OnlineServicesDisabledException(url: String) : IllegalStateException(
    "TG PolyPlus online features are disabled (Terms of Service / Privacy Policy not accepted): $url",
) {
    override fun fillInStackTrace(): Throwable = this
}

private const val POLYFROST_DOMAIN = "polyfrost.org"

fun isPolyfrostHost(host: String, backendHost: String?): Boolean {
    val normalized = host.lowercase().trimEnd('.')
    if (normalized == backendHost?.lowercase()?.trimEnd('.')) return true
    return normalized == POLYFROST_DOMAIN || normalized.endsWith(".$POLYFROST_DOMAIN")
}

private fun backendHost(): String? =
    runCatching { Url(TGPolyPlusConfig.apiUrl.url).host }.getOrNull()

val PrivacyGate = createClientPlugin("TGPolyPlusPrivacyGate") {
    onRequest { request, _ ->
        if (!isPolyfrostHost(request.url.host, backendHost())) return@onRequest
        if (!PrivacyConsent.allowsOnlineServices()) {
            throw OnlineServicesDisabledException(request.url.buildString())
        }
    }
}
