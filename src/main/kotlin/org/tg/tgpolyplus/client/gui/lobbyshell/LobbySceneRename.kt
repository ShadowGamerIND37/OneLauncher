@file:OptIn(ExperimentalTGOneConfigUiApi::class)

package org.tg.tgpolyplus.client.gui.lobbyshell

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import org.tg.tgoneconfig.api.ui.v1.ExperimentalTGOneConfigUiApi
import org.tg.tgoneconfig.api.ui.v1.components.DialogButtonLayout
import org.tg.tgoneconfig.api.ui.v1.components.TextPromptDialog
import org.tg.tgpolyplus.client.gui.SOCIAL_ASSETS
import org.tg.tgpolyplus.client.lobby.LobbySceneEntry
import org.tg.tgpolyplus.client.lobby.LobbySceneStore

@Composable
internal fun RenameSceneDialog(entry: LobbySceneEntry, onDismiss: () -> Unit) {
    TextPromptDialog(
        title = "Rename capture",
        initial = entry.label,
        onConfirm = {
            LobbySceneStore.rename(entry, it)
            onDismiss()
        },
        onDismiss = onDismiss,
        validate = { if (it.isBlank()) "Enter a name." else null },
        subtitle = "Pick a name for this scene.",
        placeholder = entry.label,
        maxLength = LobbySceneStore.MAX_LABEL_LENGTH,
        width = 400.dp,
        buttonLayout = DialogButtonLayout.Fill,
        confirmIcon = LobbyIcons.TICK,
        dismissIcon = SOCIAL_ASSETS + "x-close.svg",
    )
}
