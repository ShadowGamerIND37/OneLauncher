package org.tg.tgpolyplus.client.network.http

import org.tg.tgpolyplus.libs.ktor.client.request.setBody
import org.tg.tgpolyplus.libs.ktor.http.ContentType
import org.tg.tgpolyplus.libs.ktor.http.contentType
import org.tg.tgpolyplus.TGPolyPlusConstants
import org.tg.tgpolyplus.client.TGPolyPlusClient
import org.tg.tgpolyplus.client.TGPolyPlusConfig
import org.tg.tgpolyplus.client.network.http.responses.CreateSessionRequest
import org.tg.tgpolyplus.client.network.http.responses.SessionInvite
import org.tg.tgpolyplus.client.network.http.responses.SessionResponse
import org.tg.tgpolyplus.client.network.http.responses.UpdateSessionRequest
import org.tg.tgpolyplus.client.utils.runSuspendCatching

object SessionsApi {
    suspend fun create(eosSessionId: String? = null): Result<SessionResponse> =
        TGPolyPlusClient.HTTP.postBodyAuthorized("${TGPolyPlusConfig.apiUrl}/sessions") {
            contentType(ContentType.Application.Json)
            setBody(CreateSessionRequest(eosSessionId, TGPolyPlusConstants.MINECRAFT_VERSION, TGPolyPlusConstants.LOADER))
        }

    suspend fun updateEosSessionId(sessionId: String, eosSessionId: String): Result<SessionResponse> =
        TGPolyPlusClient.HTTP.patchBodyAuthorized("${TGPolyPlusConfig.apiUrl}/sessions/$sessionId") {
            contentType(ContentType.Application.Json)
            setBody(UpdateSessionRequest(eosSessionId))
        }

    suspend fun close(sessionId: String): Result<Unit> = runSuspendCatching {
        TGPolyPlusClient.HTTP.deleteAuthorized("${TGPolyPlusConfig.apiUrl}/sessions/$sessionId")
        Unit
    }

    suspend fun invite(sessionId: String, player: String): Result<SessionInvite> =
        TGPolyPlusClient.HTTP.postBodyAuthorized("${TGPolyPlusConfig.apiUrl}/sessions/$sessionId/invites/$player")

    suspend fun incomingInvites(): Result<List<SessionInvite>> =
        TGPolyPlusClient.HTTP.getBodyAuthorized("${TGPolyPlusConfig.apiUrl}/sessions/invites/incoming")

    suspend fun acceptInvite(inviteId: Int): Result<Unit> = runSuspendCatching {
        TGPolyPlusClient.HTTP.postAuthorized("${TGPolyPlusConfig.apiUrl}/sessions/invites/$inviteId/accept")
        Unit
    }

    suspend fun declineInvite(inviteId: Int): Result<Unit> = runSuspendCatching {
        TGPolyPlusClient.HTTP.postAuthorized("${TGPolyPlusConfig.apiUrl}/sessions/invites/$inviteId/decline")
        Unit
    }
}
