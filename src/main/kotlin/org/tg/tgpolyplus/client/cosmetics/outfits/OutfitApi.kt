package org.tg.tgpolyplus.client.cosmetics.outfits

import org.tg.tgpolyplus.libs.ktor.client.plugins.ClientRequestException
import org.tg.tgpolyplus.libs.ktor.client.plugins.ServerResponseException
import org.tg.tgpolyplus.libs.ktor.client.request.setBody
import org.tg.tgpolyplus.libs.ktor.http.ContentType
import org.tg.tgpolyplus.libs.ktor.http.HttpMethod
import org.tg.tgpolyplus.libs.ktor.http.HttpStatusCode
import org.tg.tgpolyplus.libs.ktor.http.contentType
import kotlinx.serialization.json.JsonObject
import org.tg.tgpolyplus.client.TGPolyPlusClient
import org.tg.tgpolyplus.client.TGPolyPlusConfig
import org.tg.tgpolyplus.client.cosmetics.MojangSkinException
import org.tg.tgpolyplus.client.network.http.requestBodyAuthorized
import org.tg.tgpolyplus.client.privacy.OnlineServicesDisabledException
import org.tg.tgpolyplus.privacy.PrivacyConsent

internal object OutfitApi {
    const val PRIVACY_MESSAGE =
        "Outfits need the Terms of Service and Privacy Policy. Accept them under Privacy in the TG PolyPlus settings."
    private const val OFFLINE_MESSAGE = "Couldn't reach the TG PolyPlus servers."

    fun url(path: String): String = "${TGPolyPlusConfig.apiUrl}$path"

    fun allowed(): Boolean = PrivacyConsent.allowsOnlineServices()

    fun <T> privacyFailure(): Result<T> = Result.failure(OutfitException(PRIVACY_MESSAGE))

    suspend inline fun <reified T> send(
        method: HttpMethod,
        path: String,
        body: JsonObject? = null,
    ): Result<T> = TGPolyPlusClient.HTTP.requestBodyAuthorized<T>(url(path), method) {
        if (body != null) {
            contentType(ContentType.Application.Json)
            setBody(body)
        }
    }

    fun failureMessage(error: Throwable, notFound: String, conflict: String, badRequest: String): String = when (error) {
        is OutfitException -> error.message ?: OFFLINE_MESSAGE
        is MojangSkinException -> error.message ?: OFFLINE_MESSAGE
        is OnlineServicesDisabledException -> PRIVACY_MESSAGE
        is ClientRequestException -> when (error.response.status) {
            HttpStatusCode.NotFound -> notFound
            HttpStatusCode.Conflict -> conflict
            HttpStatusCode.BadRequest -> backendText(error) ?: badRequest
            HttpStatusCode.Unauthorized, HttpStatusCode.Forbidden ->
                "Couldn't sign in to TG PolyPlus. Try again in a moment."
            HttpStatusCode.TooManyRequests -> "Too many changes at once. Try again in a moment."
            else -> backendText(error) ?: OFFLINE_MESSAGE
        }
        is ServerResponseException -> "The TG PolyPlus servers are having trouble. Try again later."
        else -> OFFLINE_MESSAGE
    }

    private fun backendText(error: ClientRequestException): String? =
        error.message.substringAfter("Text: \"", "").substringBeforeLast('"').trim().takeIf { it.isNotBlank() }
}
