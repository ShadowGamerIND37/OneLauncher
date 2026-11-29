package org.tg.tgpolyplus.client.social

import org.apache.logging.log4j.LogManager
import org.tg.tgpolyplus.client.TGPolyPlusClient
import org.tg.tgpolyplus.client.network.http.SpecialChatApi
import org.tg.tgpolyplus.client.network.http.responses.SpecialChatStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

object SpecialChatRepository {
    private val LOGGER = LogManager.getLogger()

    private val _status = MutableStateFlow<SpecialChatStatus?>(null)
    val status = _status.asStateFlow()

    fun refreshTargets() = TGPolyPlusClient.SCOPE.launch {
        SpecialChatApi.status()
            .onSuccess { result ->
                _status.value = result
                GroupsRepository.syncGroups()
            }
            .onFailure { LOGGER.error("Failed to refresh Special Chat status", it) }
    }
}
