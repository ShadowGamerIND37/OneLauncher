package org.tg.tgpolyplus.client.party

import org.tg.tgoneconfig.api.notifications.v1.Notification
import org.tg.tgoneconfig.api.notifications.v1.NotificationAction
import org.tg.tgoneconfig.api.notifications.v1.Notifications
import org.tg.tgoneconfig.api.notifications.v1.NotificationsManager
import org.tg.tgpolyplus.client.gui.TGPolyPlusLobbyScreen
import org.tg.tgpolyplus.client.gui.SocialOverlayScreen
import org.tg.tgpolyplus.client.social.SocialOverlay
import org.tg.tgpolyplus.client.utils.ClientPlatform

internal object PartyNotices {
    const val INVITE_MS = 30_000f
    const val MOVE_MS = 60_000f

    fun send(
        message: String,
        duration: Float,
        join: String,
        onJoin: () -> Unit,
        dismiss: String? = null,
        onDismiss: () -> Unit = {},
    ): Notification {
        val builder = Notifications.builder("TG PolyPlus", message)
            .duration(duration)
            .action(NotificationAction(join, primary = true, onClick = { ClientPlatform.runOnMain(onJoin) }))
        if (dismiss != null) builder.action(NotificationAction(dismiss, onClick = { ClientPlatform.runOnMain(onDismiss) }))
        return builder.send()
    }

    fun retire(notification: Notification) = NotificationsManager.remove(notification)

    fun showDialogs() = ClientPlatform.runOnMain {
        when (ClientPlatform.currentScreen()) {
            is SocialOverlayScreen, is TGPolyPlusLobbyScreen -> Unit
            else -> SocialOverlay.open()
        }
    }
}
