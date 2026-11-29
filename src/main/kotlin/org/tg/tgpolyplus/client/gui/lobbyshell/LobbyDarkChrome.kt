@file:OptIn(ExperimentalTGOneConfigUiApi::class)

package org.tg.tgpolyplus.client.gui.lobbyshell

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import org.tg.tgoneconfig.api.ui.v1.ExperimentalTGOneConfigUiApi
import org.tg.tgoneconfig.api.ui.v1.components.ProvideThemeVariant
import org.tg.tgoneconfig.api.ui.v1.theme.TGOneConfigTheme

private val LocalUserLight = compositionLocalOf<Boolean?> { null }

@Composable
internal fun LobbyDarkChrome(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalUserLight provides TGOneConfigTheme.current.isLight) {
        ProvideThemeVariant(dark = true, keepAccent = true, content = content)
    }
}

@Composable
internal fun LobbyUserTheme(content: @Composable () -> Unit) {
    val light = LocalUserLight.current
    if (light == null) content() else ProvideThemeVariant(dark = !light, keepAccent = true, content = content)
}
