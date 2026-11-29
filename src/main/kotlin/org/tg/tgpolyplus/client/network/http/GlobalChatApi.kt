package org.tg.tgpolyplus.client.network.http

import org.tg.tgpolyplus.libs.ktor.client.request.parameter
import org.tg.tgpolyplus.libs.ktor.client.request.setBody
import org.tg.tgpolyplus.libs.ktor.http.ContentType
import org.tg.tgpolyplus.libs.ktor.http.contentType
import org.tg.tgpolyplus.client.TGPolyPlusClient
import org.tg.tgpolyplus.client.TGPolyPlusConfig
import org.tg.tgpolyplus.client.network.http.responses.GlobalChatMessage
import org.tg.tgpolyplus.client.network.http.responses.SendGlobalChatMessageRequest

object GlobalChatApi {
    suspend fun history(before: Long? = null, limit: Long? = null): Result<List<GlobalChatMessage>> =
        TGPolyPlusClient.HTTP.getBodyAuthorized("${TGPolyPlusConfig.apiUrl}/chat/global") {
            if (before != null) parameter("before", before)
            if (limit != null) parameter("limit", limit)
        }

    suspend fun send(content: String): Result<GlobalChatMessage> =
        TGPolyPlusClient.HTTP.postBodyAuthorized("${TGPolyPlusConfig.apiUrl}/chat/global") {
            contentType(ContentType.Application.Json)
            setBody(SendGlobalChatMessageRequest(content))
        }
}
