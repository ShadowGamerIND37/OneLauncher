package org.tg.tgpolyplus.client.network.http

import org.tg.tgpolyplus.libs.ktor.client.request.parameter
import org.tg.tgpolyplus.libs.ktor.client.request.setBody
import org.tg.tgpolyplus.libs.ktor.http.ContentType
import org.tg.tgpolyplus.libs.ktor.http.contentType
import org.tg.tgpolyplus.client.TGPolyPlusClient
import org.tg.tgpolyplus.client.TGPolyPlusConfig
import org.tg.tgpolyplus.client.network.http.responses.CreateGroupRequest
import org.tg.tgpolyplus.client.network.http.responses.EditGroupMessageRequest
import org.tg.tgpolyplus.client.network.http.responses.GroupMessage
import org.tg.tgpolyplus.client.network.http.responses.GroupSummary
import org.tg.tgpolyplus.client.network.http.responses.SendGroupMessageRequest
import org.tg.tgpolyplus.client.social.ChatIdentity.applyActAs
import org.tg.tgpolyplus.client.utils.runSuspendCatching

object GroupsApi {
    suspend fun listPage(cursor: String?): Result<CursorPage<GroupSummary>> =
        TGPolyPlusClient.HTTP.pageAuthorized("${TGPolyPlusConfig.apiUrl}/v1/groups", cursor) { applyActAs() }

    suspend fun delegations(): Result<List<String>> =
        TGPolyPlusClient.HTTP.getBodyAuthorized("${TGPolyPlusConfig.apiUrl}/groups/delegations")

    suspend fun openDirectMessage(player: String): Result<GroupSummary> =
        TGPolyPlusClient.HTTP.postBodyAuthorized("${TGPolyPlusConfig.apiUrl}/groups/dm/$player")

    suspend fun createGroup(name: String, members: List<String>): Result<GroupSummary> =
        TGPolyPlusClient.HTTP.postBodyAuthorized("${TGPolyPlusConfig.apiUrl}/groups") {
            contentType(ContentType.Application.Json)
            setBody(CreateGroupRequest(name, members))
        }

    suspend fun addMember(groupId: Int, player: String): Result<Unit> = runSuspendCatching {
        TGPolyPlusClient.HTTP.postAuthorized("${TGPolyPlusConfig.apiUrl}/groups/$groupId/members/$player")
        Unit
    }

    suspend fun removeMember(groupId: Int, player: String): Result<Unit> = runSuspendCatching {
        TGPolyPlusClient.HTTP.deleteAuthorized("${TGPolyPlusConfig.apiUrl}/groups/$groupId/members/$player")
        Unit
    }

    suspend fun messages(groupId: Int, before: Long? = null, limit: Long? = null): Result<List<GroupMessage>> =
        TGPolyPlusClient.HTTP.getBodyAuthorized("${TGPolyPlusConfig.apiUrl}/groups/$groupId/messages") {
            applyActAs()
            if (before != null) parameter("before", before)
            if (limit != null) parameter("limit", limit)
        }

    suspend fun sendMessage(groupId: Int, content: String, idempotencyKey: String? = null): Result<GroupMessage> =
        TGPolyPlusClient.HTTP.postBodyAuthorized("${TGPolyPlusConfig.apiUrl}/groups/$groupId/messages") {
            applyActAs()
            contentType(ContentType.Application.Json)
            setBody(SendGroupMessageRequest(content, idempotencyKey))
        }

    suspend fun editMessage(groupId: Int, messageId: Long, content: String): Result<GroupMessage> =
        TGPolyPlusClient.HTTP.patchBodyAuthorized("${TGPolyPlusConfig.apiUrl}/groups/$groupId/messages/$messageId") {
            applyActAs()
            contentType(ContentType.Application.Json)
            setBody(EditGroupMessageRequest(content))
        }

    suspend fun deleteMessage(groupId: Int, messageId: Long): Result<Unit> = runSuspendCatching {
        TGPolyPlusClient.HTTP.deleteAuthorized("${TGPolyPlusConfig.apiUrl}/groups/$groupId/messages/$messageId") { applyActAs() }
        Unit
    }

    suspend fun markRead(groupId: Int, messageId: Long): Result<Unit> = runSuspendCatching {
        TGPolyPlusClient.HTTP.postAuthorized("${TGPolyPlusConfig.apiUrl}/groups/$groupId/read/$messageId") { applyActAs() }
        Unit
    }

    suspend fun claim(groupId: Int): Result<GroupSummary> =
        TGPolyPlusClient.HTTP.postBodyAuthorized("${TGPolyPlusConfig.apiUrl}/groups/$groupId/claim") { applyActAs() }
}
