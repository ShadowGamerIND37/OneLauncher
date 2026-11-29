package org.tg.tgpolyplus.client.gui

import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.TitleScreen
//? if > 1.8.9
import com.mojang.realmsclient.RealmsMainScreen
import org.tg.tgpolyplus.client.MainMenuChoice
import org.tg.tgpolyplus.client.TGPolyPlusConfig
import org.tg.tgpolyplus.client.TGPolyPlusMainMenuConfig
import org.tg.tgpolyplus.client.TGPolyPlusPauseConfig
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen
import org.tg.tgpolyplus.client.gui.lobbyshell.LobbyPage
import org.tg.tgpolyplus.client.gui.lobbyshell.onboardingPending
import org.tg.tgpolyplus.client.gui.pausescreen.PauseScreenStyle
import org.tg.tgpolyplus.client.lobby.LOBBY_LOGGER
import org.tg.tgpolyplus.client.lobby.LobbyScene
import org.tg.tgpolyplus.client.utils.ClientPlatform

object MainMenuReplacement {
    private var playing = false
    private var lobbyFailed = false
    private var vanillaServerList = false

    internal fun choice(): MainMenuChoice {
        val chosen = TGPolyPlusMainMenuConfig.mainMenu
        return if (chosen == MainMenuChoice.LOBBY && lobbyFailed) MainMenuChoice.VANILLA else chosen
    }

    @JvmStatic
    fun enabled(): Boolean = choice() == MainMenuChoice.LOBBY

    @JvmStatic
    fun replacesTitleScreen(): Boolean = choice() != MainMenuChoice.VANILLA

    @JvmStatic
    fun isMenu(screen: Screen?): Boolean = screen is TGPolyPlusLobbyScreen || screen is TGPolyPlusMainMenuScreen

    @JvmStatic
    fun alreadyOpen(): Boolean = ClientPlatform.currentScreen().let { isMenu(it) || it is TGPolyPlusOnboardingScreen }

    @JvmStatic
    fun create(): Screen = when {
        choice() != MainMenuChoice.TGPOLYPLUS -> TGPolyPlusLobbyScreen()
        onboardingPending() -> TGPolyPlusOnboardingScreen()
        else -> TGPolyPlusMainMenuScreen()
    }

    @JvmStatic
    fun open() = ClientPlatform.setScreen(create())

    fun dismissVanillaOffer() {
        TGPolyPlusConfig.vanillaOfferDismissed = true
        TGPolyPlusConfig.save()
    }

    fun useVanillaOffer() {
        TGPolyPlusConfig.brandedStartup = false
        TGPolyPlusPauseConfig.pauseScreenStyle = PauseScreenStyle.VANILLA
        TGPolyPlusPauseConfig.save()
        dismissVanillaOffer()
        switchTo(MainMenuChoice.TGPOLYPLUS)
    }

    @JvmStatic
    fun switchToLobby() = switchTo(MainMenuChoice.LOBBY)

    @JvmStatic
    fun switchToTGPolyPlusMenu() = switchTo(MainMenuChoice.TGPOLYPLUS)

    @JvmStatic
    fun switchToVanilla() = switchTo(MainMenuChoice.VANILLA)

    private fun switchTo(choice: MainMenuChoice) {
        TGPolyPlusMainMenuConfig.mainMenu = choice
        TGPolyPlusMainMenuConfig.save()
        if (choice != MainMenuChoice.LOBBY) LobbyScene.stop()
        ClientPlatform.setScreen(if (replacesTitleScreen()) create() else TitleScreen())
    }

    fun fallBackToVanilla() {
        LOBBY_LOGGER.warn("The lobby can't run, using the vanilla title screen until the next launch")
        lobbyFailed = true
        LobbyScene.stop()
        ClientPlatform.setScreen(
            when {
                ClientPlatform.inWorld() -> null
                onboardingPending() -> TGPolyPlusOnboardingScreen()
                else -> TitleScreen()
            },
        )
    }

    fun openVanillaServerList(screen: JoinMultiplayerScreen) {
        vanillaServerList = true
        try {
            ClientPlatform.setScreen(screen)
        } finally {
            vanillaServerList = false
        }
    }

    private fun keepsVanillaServerList(): Boolean =
        vanillaServerList || ClientPlatform.currentScreen() is JoinMultiplayerScreen

    @JvmStatic
    fun replaceLists(screen: Screen?): Screen? {
        val inWorld = ClientPlatform.inWorld() && !LobbyScene.terrainActive()
        if (inWorld) playing = true
        val left = playing && !inWorld
        if (left && screen is TitleScreen) playing = false
        if (!enabled()) {
            if (inWorld || screen !is TGPolyPlusLobbyScreen) return screen
            playing = false
            LobbyScene.stop()
            return TitleScreen()
        }
        if (left && screen is TGPolyPlusLobbyScreen) {
            playing = false
            screen.showPage(LobbyPage.Home)
            return screen
        }
        if (inWorld) return screen
        //? if > 1.8.9 {
        if (left && screen is RealmsMainScreen) {
            playing = false
            return lobbyPage(LobbyPage.Home)
        }
        //?}
        when (screen?.javaClass) {
            JoinMultiplayerScreen::class.java -> {
                if (!left && keepsVanillaServerList()) return screen
                if (!left) return lobbyPage(LobbyPage.Multiplayer)
                playing = false
                return lobbyPage(LobbyPage.Home)
            }
            SelectWorldScreen::class.java -> return lobbyPage(LobbyPage.Singleplayer)
        }
        return screen
    }

    private fun lobbyPage(page: LobbyPage): Screen {
        val open = ClientPlatform.currentScreen() as? TGPolyPlusLobbyScreen ?: return TGPolyPlusLobbyScreen(page)
        open.showPage(page)
        return open
    }
}
