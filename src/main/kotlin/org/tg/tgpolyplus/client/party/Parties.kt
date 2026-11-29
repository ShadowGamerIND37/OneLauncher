package org.tg.tgpolyplus.client.party

import org.apache.logging.log4j.LogManager
import org.tg.tgoneconfig.api.event.v1.eventHandler
import org.tg.tgoneconfig.api.event.v1.events.TickEvent
import org.tg.tgoneconfig.api.hud.v1.HudManager
import org.tg.tgpolyplus.TGPolyPlusConstants
import org.tg.tgpolyplus.client.TGPolyPlusClient
import org.tg.tgpolyplus.client.network.eos.EosLogThrottle
import org.tg.tgpolyplus.client.network.websocket.PolyConnection
import org.tg.tgpolyplus.client.utils.ClientPlatform
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

object Parties {
    private val LOGGER = LogManager.getLogger()

    private val ticks: List<Pair<String, () -> Unit>> = listOf(
        "voice" to PartyVoice::tick,
        "scene transfer" to SceneTransfer::tick,
        "scene" to PartyScene::tick,
        "leader follow" to LeaderFollow::tick,
        "host join requests" to HostJoinRequests::tick,
        "play together" to PlayTogether::tick,
        "presence" to PartyPresence::tick,
        "join" to PartyJoin::tick,
    )

    private val tickThrottle = EosLogThrottle()
    private val tracedSteps = HashSet<String>()

    fun initialize() {
        PartyRepository.earlyInitialize()
        PlayTogether.earlyInitialize()
        LeaderFollow.earlyInitialize()
        HostJoinRequests.earlyInitialize()
        HudManager.register(PartyVoiceHud(), TGPolyPlusConstants.ID, "assets/tgpolyplus/brand/tg.svg")
        PartyRepository.refreshed.onEach { PartyPresence.forceSend() }.launchIn(TGPolyPlusClient.SCOPE)
        PolyConnection.onClosed { ClientPlatform.runOnMain(::resetSession) }
        eventHandler<TickEvent.End> {
            ticks.forEach { (name, step) -> runCatching(step).onFailure { error -> reportTickFailure(name, error) } }
        }
    }

    private fun reportTickFailure(name: String, error: Throwable) {
        val suppressed = tickThrottle.onMessage("$name ${error.javaClass.name}: ${error.message}", System.currentTimeMillis()) ?: return
        if (tracedSteps.add(name)) {
            LOGGER.error("Party tick step '{}' failed", name, error)
        } else {
            LOGGER.warn("Party tick step '{}' failed again ({} repeats hidden): {}", name, suppressed, error.toString())
        }
    }

    private fun resetSession() {
        PartyVoice.leave()
        PartyPresence.reset()
        PartyRepository.reset()
    }
}
