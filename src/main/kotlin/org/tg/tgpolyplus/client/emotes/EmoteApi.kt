package org.tg.tgpolyplus.client.emotes

//? if > 1.8.9 {
import net.minecraft.client.player.AbstractClientPlayer
//?} else {
/*import net.minecraft.client.entity.living.player.ClientPlayerEntity as AbstractClientPlayer
*///?}
import org.tg.tgpolyplus.client.cosmetics.CosmeticCatalog
import org.tg.tgpolyplus.client.cosmetics.CosmeticService
import org.tg.tgpolyplus.client.cosmetics.access.PlayerEmotesAccess

object EmoteApi {
    fun stop(player: AbstractClientPlayer) {
        (player as PlayerEmotesAccess).`tgpolyplus$emoteController`().stop()
    }

    fun playOwnedEmote(player: AbstractClientPlayer, emoteId: Int): Boolean {
        if (emoteId !in CosmeticCatalog.ownedEmoteIds()) {
            return false
        }
        return CosmeticService.playEmote(emoteId).isSuccess
    }
}
