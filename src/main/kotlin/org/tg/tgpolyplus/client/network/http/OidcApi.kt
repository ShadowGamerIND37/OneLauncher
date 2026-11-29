package org.tg.tgpolyplus.client.network.http

import org.tg.tgpolyplus.libs.ktor.client.request.post
import org.tg.tgpolyplus.libs.ktor.client.request.setBody
import org.tg.tgpolyplus.libs.ktor.http.ContentType
import org.tg.tgpolyplus.libs.ktor.http.contentType
import org.tg.tgpolyplus.client.TGPolyPlusClient
import org.tg.tgpolyplus.client.TGPolyPlusConfig
import org.tg.tgpolyplus.client.network.http.responses.OidcAuthorizeRequest
import org.tg.tgpolyplus.client.network.http.responses.OidcAuthorizeResponse
import org.tg.tgpolyplus.client.network.http.responses.OidcTokenRequest
import org.tg.tgpolyplus.client.network.http.responses.OidcTokenResponse
import org.tg.tgpolyplus.client.utils.runSuspendCatching

object OidcApi {
    suspend fun authorize(clientId: String, redirectUri: String, codeChallenge: String): Result<OidcAuthorizeResponse> =
        TGPolyPlusClient.HTTP.postBodyAuthorized("${TGPolyPlusConfig.apiUrl}/oidc/authorize") {
            contentType(ContentType.Application.Json)
            setBody(OidcAuthorizeRequest(clientId, redirectUri, codeChallenge, "S256"))
        }

    suspend fun token(clientId: String, redirectUri: String, code: String, codeVerifier: String): Result<OidcTokenResponse> = runSuspendCatching {
        TGPolyPlusClient.HTTP.post("${TGPolyPlusConfig.apiUrl}/oidc/token") {
            contentType(ContentType.Application.Json)
            setBody(OidcTokenRequest(code = code, clientId = clientId, redirectUri = redirectUri, codeVerifier = codeVerifier))
        }.bodyOrThrow()
    }
}
