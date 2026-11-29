package org.tg.tgpolyplus.client.network.http

import org.tg.tgpolyplus.libs.ktor.client.plugins.ClientRequestException
import org.tg.tgpolyplus.libs.ktor.client.request.setBody
import org.tg.tgpolyplus.libs.ktor.http.ContentType
import org.tg.tgpolyplus.libs.ktor.http.HttpStatusCode
import org.tg.tgpolyplus.libs.ktor.http.contentType
import org.tg.tgpolyplus.client.TGPolyPlusClient
import org.tg.tgpolyplus.client.TGPolyPlusConfig
import org.tg.tgpolyplus.client.network.http.responses.PlayerLookupResponse
import org.tg.tgpolyplus.client.network.http.responses.ResolvePlayersRequest
import org.tg.tgpolyplus.client.network.http.responses.ResolvePlayersResponse

object PlayersApi {
    suspend fun resolve(ids: List<String>): Result<Map<String, String>> =
        TGPolyPlusClient.HTTP.postBodyAuthorized<ResolvePlayersResponse>("${TGPolyPlusConfig.apiUrl}/players/resolve") {
            contentType(ContentType.Application.Json)
            setBody(ResolvePlayersRequest(ids))
        }.map { response -> response.players.associate { it.id to it.username } }

    suspend fun lookupByUsername(username: String): Result<String?> =
        TGPolyPlusClient.HTTP.getBodyAuthorized<PlayerLookupResponse>("${TGPolyPlusConfig.apiUrl}/players/by-username/$username")
            .map<String?, PlayerLookupResponse> { it.id }
            .recoverCatching { error ->
                if (error is ClientRequestException && error.response.status == HttpStatusCode.NotFound) {
                    null
                } else {
                    throw error
                }
            }
}
