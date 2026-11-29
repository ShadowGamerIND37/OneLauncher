package org.tg.tgpolyplus.client.network.http

import org.tg.tgpolyplus.client.TGPolyPlusClient
import org.tg.tgpolyplus.client.TGPolyPlusConfig
import org.tg.tgpolyplus.client.network.http.responses.BlockedPlayer
import org.tg.tgpolyplus.client.network.http.responses.Friend
import org.tg.tgpolyplus.client.network.http.responses.FriendRequest
import org.tg.tgpolyplus.client.utils.runSuspendCatching

object SocialApi {
    suspend fun friendsPage(cursor: String?): Result<CursorPage<Friend>> =
        TGPolyPlusClient.HTTP.pageAuthorized("${TGPolyPlusConfig.apiUrl}/v1/social/friends", cursor)

    suspend fun removeFriend(player: String): Result<Unit> = runSuspendCatching {
        TGPolyPlusClient.HTTP.deleteAuthorized("${TGPolyPlusConfig.apiUrl}/social/friends/$player")
        Unit
    }

    suspend fun incomingRequestsPage(cursor: String?): Result<CursorPage<FriendRequest>> =
        TGPolyPlusClient.HTTP.pageAuthorized("${TGPolyPlusConfig.apiUrl}/v1/social/requests/incoming", cursor)

    suspend fun outgoingRequestsPage(cursor: String?): Result<CursorPage<FriendRequest>> =
        TGPolyPlusClient.HTTP.pageAuthorized("${TGPolyPlusConfig.apiUrl}/v1/social/requests/outgoing", cursor)

    suspend fun sendRequest(player: String): Result<FriendRequest?> =
        TGPolyPlusClient.HTTP.postBodyAuthorized("${TGPolyPlusConfig.apiUrl}/social/requests/$player")

    suspend fun acceptRequest(id: Int): Result<Unit> = runSuspendCatching {
        TGPolyPlusClient.HTTP.postAuthorized("${TGPolyPlusConfig.apiUrl}/social/requests/$id/accept")
        Unit
    }

    suspend fun declineRequest(id: Int): Result<Unit> = runSuspendCatching {
        TGPolyPlusClient.HTTP.postAuthorized("${TGPolyPlusConfig.apiUrl}/social/requests/$id/decline")
        Unit
    }

    suspend fun cancelRequest(id: Int): Result<Unit> = runSuspendCatching {
        TGPolyPlusClient.HTTP.deleteAuthorized("${TGPolyPlusConfig.apiUrl}/social/requests/$id")
        Unit
    }

    suspend fun blockedPage(cursor: String?): Result<CursorPage<BlockedPlayer>> =
        TGPolyPlusClient.HTTP.pageAuthorized("${TGPolyPlusConfig.apiUrl}/v1/social/blocked", cursor)

    suspend fun block(player: String): Result<Unit> = runSuspendCatching {
        TGPolyPlusClient.HTTP.postAuthorized("${TGPolyPlusConfig.apiUrl}/social/blocked/$player")
        Unit
    }

    suspend fun unblock(player: String): Result<Unit> = runSuspendCatching {
        TGPolyPlusClient.HTTP.deleteAuthorized("${TGPolyPlusConfig.apiUrl}/social/blocked/$player")
        Unit
    }
}
