package org.tg.tgpolyplus.client.gui.screens.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.tg.tgpolyplus.client.gui.lobbyshell.LobbyLayout
import org.tg.tgpolyplus.client.gui.lobbyshell.LobbyPage
import org.tg.tgpolyplus.client.gui.lobbyshell.LobbyShell
import org.tg.tgpolyplus.client.gui.lobbyshell.PageScrim
import org.tg.tgpolyplus.client.gui.screens.ScreenShell
import org.tg.tgpolyplus.client.gui.screens.ShellPanel
import org.tg.tgpolyplus.client.utils.ClientPlatform

@Composable
internal fun SettingsLobbyPage(lobby: LobbyShell) {
    Box(Modifier.fillMaxSize()) {
        PageScrim()
        ShellPanel(
            "Settings",
            { lobby.show(LobbyPage.Home) },
            ScreenShell.Lobby,
            Modifier
                .padding(start = LobbyLayout.Margin, end = LobbyLayout.Margin, top = LobbyLayout.Top, bottom = LobbyLayout.PageBottom)
                .fillMaxSize(),
        ) {
            SettingsBody({ ClientPlatform.currentScreen() })
        }
    }
}
