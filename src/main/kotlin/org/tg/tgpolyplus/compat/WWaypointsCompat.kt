package org.tg.tgpolyplus.compat

//? if wwaypoints {
import net.fabricmc.loader.api.FabricLoader
import org.tg.tgoneconfig.api.event.v1.eventHandler
import org.tg.tgoneconfig.api.event.v1.events.TickEvent
import org.tg.tgpolyplus.client.utils.ServerUtils
import org.tg.tgpolyplus.mixin.compat.wwaypoints.ServerFeaturePolicyInvoker

object WWaypointsCompat {
    // cached once a tick since wWaypoints checks its policy several times a frame
    @JvmStatic
    @Volatile
    var isOnHypixel = false
        private set

    fun initialize() {
        if (!Mods.wwaypoints) return
        eventHandler { _: TickEvent.End ->
            val onHypixel = ServerUtils.isOnHypixel()
            if (onHypixel == isOnHypixel) return@eventHandler
            isOnHypixel = onHypixel
            // wWaypoints only tells its listeners (like TG OneConfig's greyed out rows) about policy changes the server sends
            ServerFeaturePolicyInvoker.`tgpolyplus$notifyListeners`()
        }
    }
}
//?}
