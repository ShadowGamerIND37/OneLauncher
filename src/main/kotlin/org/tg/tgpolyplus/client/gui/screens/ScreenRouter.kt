package org.tg.tgpolyplus.client.gui.screens

//? if > 1.8.9 {
import net.minecraft.client.gui.screens.Screen
//?} else {
/*import net.minecraft.client.gui.screen.Screen
*///?}
import org.tg.tgpolyplus.client.TGPolyPlusScreensConfig
import org.tg.tgpolyplus.client.MainMenuChoice
import org.tg.tgpolyplus.client.gui.MainMenuReplacement
import org.tg.tgpolyplus.client.gui.TGPolyPlusLobbyScreen
import org.tg.tgpolyplus.client.gui.TGPolyPlusMainMenuScreen
import org.tg.tgpolyplus.client.gui.pausescreen.TGLauncherPauseScreen
import org.tg.tgpolyplus.client.gui.screens.connection.ConnectionRoutes
import org.tg.tgpolyplus.client.gui.screens.packs.PackRoutes
import org.tg.tgpolyplus.client.gui.screens.realms.RealmsRoutes
import org.tg.tgpolyplus.client.gui.screens.settings.SettingsRoutes
import org.tg.tgpolyplus.client.gui.screens.world.WorldRoutes
import org.tg.tgpolyplus.client.gui.screens.worldoptions.WorldOptionsRoutes
import org.tg.tgpolyplus.client.lobby.LobbyScene
import org.tg.tgpolyplus.client.utils.ClientPlatform

enum class ScreenShell { Lobby, Menu, InGame }

class Routed(val screen: Screen?, val consumed: Boolean) {
    companion object {
        fun show(screen: Screen?) = Routed(screen, false)
        val Consumed = Routed(null, true)
    }
}

object ScreenRouter {
    @JvmStatic
    fun route(screen: Screen?): Routed {
        if (screen == null) WorldRoutes.forget()
        if (screen == null || screen is ShellScreen) return Routed.show(screen)
        WorldRoutes.wrapperOf(screen)?.let { return it }
        RealmsRoutes.wrapperOf(screen)?.let { return it }
        val current = ClientPlatform.currentScreen()
        val origin = originOf(current)
        val inLobby = origin == ScreenShell.Lobby
        val config = TGPolyPlusScreensConfig
        return (if (config.customSettings) SettingsRoutes.route(screen, origin) else null)
            ?: (if (config.customWorlds || inLobby) WorldRoutes.route(screen, origin) else null)
            ?: (if (config.customConnecting) ConnectionRoutes.route(screen, origin) else null)
            ?: (if (config.customSettings) PackRoutes.route(screen, origin) else null)
            ?: (if (config.customSettings) WorldOptionsRoutes.route(screen, origin) else null)
            ?: (if (config.customRealms) RealmsRoutes.route(screen, origin) else null)
            ?: Routed.show(screen)
    }

    fun originOf(current: Screen?): ScreenShell? = when (current) {
        is TGPolyPlusLobbyScreen -> ScreenShell.Lobby
        is TGPolyPlusMainMenuScreen -> ScreenShell.Menu
        is TGLauncherPauseScreen -> ScreenShell.InGame
        is ShellScreen -> current.shell
        else -> null
    }

    fun contextShell(): ScreenShell =
        if (!inGame() && MainMenuReplacement.choice() == MainMenuChoice.LOBBY) ScreenShell.Lobby else fallbackShell()

    fun fallbackShell(): ScreenShell = if (inGame()) ScreenShell.InGame else ScreenShell.Menu

    private fun inGame(): Boolean = ClientPlatform.inWorld() && !LobbyScene.terrainActive()

    fun lobby(): TGPolyPlusLobbyScreen? = ClientPlatform.currentScreen() as? TGPolyPlusLobbyScreen
}
