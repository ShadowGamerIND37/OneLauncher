package org.tg.tgpolyplus.client.lobby

import net.minecraft.client.Minecraft
import org.tg.tgoneconfig.internal.ui.sound.UiSounds
import org.tg.tgpolyplus.client.TGPolyPlusLobbyConfig
import org.tg.tgpolyplus.client.gui.pausescreen.PauseEvergreenMedia
import org.tg.tgpolyplus.client.utils.ClientPlatform
import org.tg.tgpolyplus.compat.Mods

object AmbienceQuiet {
    private const val CHECK_TICKS = 10

    private var ticks = 0
    private var watching = false

    @JvmStatic
    var quiet = false
        private set

    fun tick() {
        if (++ticks < CHECK_TICKS) return
        ticks = 0
        val watch = TGPolyPlusLobbyConfig.muteAmbienceDuringMedia && Mods.evergreenHud && PauseEvergreenMedia.supported() && menusOpen()
        if (watch != watching) {
            watching = watch
            if (watch) PauseEvergreenMedia.acquire() else PauseEvergreenMedia.release()
        }
        val now = TGPolyPlusLobbyConfig.lobbyMusicMuted || watching && PauseEvergreenMedia.playing()
        if (now == quiet) return
        quiet = now
        runCatching { (UiSounds as Any as UiAmbienceAccess).`tgpolyplus$setQuiet`(now) }
    }

    private fun menusOpen(): Boolean = Minecraft.getInstance().level == null || ClientPlatform.currentScreen() != null
}
