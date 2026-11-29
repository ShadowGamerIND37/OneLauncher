package org.tg.tgpolyplus.client.network.http

import org.tg.tgpolyplus.libs.ktor.client.plugins.ClientRequestException
import org.tg.tgpolyplus.libs.ktor.client.plugins.ServerResponseException
import org.tg.tgpolyplus.libs.ktor.client.request.setBody
import org.tg.tgpolyplus.libs.ktor.client.statement.bodyAsText
import org.tg.tgpolyplus.libs.ktor.http.ContentType
import org.tg.tgpolyplus.libs.ktor.http.HttpMethod
import org.tg.tgpolyplus.libs.ktor.http.HttpStatusCode
import org.tg.tgpolyplus.libs.ktor.http.contentType
import org.tg.tgpolyplus.libs.ktor.http.isSuccess
import org.tg.tgpolyplus.client.TGPolyPlusClient
import org.tg.tgpolyplus.client.TGPolyPlusConfig
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.tg.tgpolyplus.client.network.http.responses.LinkedAccountInfo
import org.tg.tgpolyplus.client.network.http.responses.PlayerStatus
import org.tg.tgpolyplus.client.network.http.responses.PlayerStatusBody
import org.tg.tgpolyplus.client.network.http.responses.StartLinkResponse
import org.tg.tgpolyplus.client.utils.runSuspendCatching

@Serializable
private data class LinkPuidRequest(@SerialName("product_user_id") val productUserId: String)

object AccountApi {
    suspend fun linkPuid(productUserId: String): Result<Unit> = runSuspendCatching {
        TGPolyPlusClient.HTTP.postAuthorized("${TGPolyPlusConfig.apiUrl}/account/link-puid") {
            contentType(ContentType.Application.Json)
            setBody(LinkPuidRequest(productUserId))
        }
        Unit
    }

    suspend fun status(): Result<PlayerStatus> =
        TGPolyPlusClient.HTTP.getBodyAuthorized<PlayerStatusBody>("${TGPolyPlusConfig.apiUrl}/account/status").map { it.status }

    suspend fun setStatus(status: PlayerStatus): Result<Unit> = runSuspendCatching {
        val response = TGPolyPlusClient.HTTP.requestAuthorized("${TGPolyPlusConfig.apiUrl}/account/status", HttpMethod.Put) {
            contentType(ContentType.Application.Json)
            setBody(PlayerStatusBody(status))
        }
        check(response.status.isSuccess()) { "HTTP ${response.status.value}: ${response.bodyAsText()}" }
    }

    suspend fun links(): Result<List<LinkedAccountInfo>> =
        TGPolyPlusClient.HTTP.getBodyAuthorized<List<LinkedAccountInfo>>("${TGPolyPlusConfig.apiUrl}/account/links")

    suspend fun startDiscordLink(): Result<String> =
        TGPolyPlusClient.HTTP.postBodyAuthorized<StartLinkResponse>("${TGPolyPlusConfig.apiUrl}/account/links/discord").map { it.url }

    suspend fun unlink(provider: String): Result<Unit> = runSuspendCatching {
        val response = TGPolyPlusClient.HTTP.deleteAuthorized("${TGPolyPlusConfig.apiUrl}/account/links/$provider")
        if (!response.status.isSuccess() && response.status != HttpStatusCode.NotFound) {
            val text = response.bodyAsText()
            throw if (response.status.value >= 500) ServerResponseException(response, text) else ClientRequestException(response, text)
        }
    }
}
