package org.tg.tgpolyplus.client.network.http

import org.tg.tgpolyplus.client.TGPolyPlusClient
import org.tg.tgpolyplus.client.TGPolyPlusConfig
import org.tg.tgpolyplus.client.network.http.responses.SpecialChatStatus
import org.tg.tgpolyplus.client.social.ChatIdentity.applyActAs

object SpecialChatApi {
    suspend fun status(): Result<SpecialChatStatus> =
        TGPolyPlusClient.HTTP.getBodyAuthorized("${TGPolyPlusConfig.apiUrl}/special-chat") { applyActAs() }
}
