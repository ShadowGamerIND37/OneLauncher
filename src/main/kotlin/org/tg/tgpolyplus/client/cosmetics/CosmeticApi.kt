package org.tg.tgpolyplus.client.cosmetics

//? if > 1.8.9 {
import net.minecraft.client.player.AbstractClientPlayer
//?} else {
/*import net.minecraft.client.entity.living.player.ClientPlayerEntity as AbstractClientPlayer
*///?}
import org.tg.tgpolyplus.client.cosmetics.access.PlayerCosmeticsAccess
import org.tg.tgpolyplus.client.cosmetics.runtime.AttachedCosmetic
import org.tg.tgpolyplus.client.network.http.responses.BodySlot

object CosmeticApi {
    fun equippedSlot(player: AbstractClientPlayer, slot: BodySlot): CosmeticEquipment.EquippedEntry? =
        (player as PlayerCosmeticsAccess).`tgpolyplus$cosmeticEquipment`().get(slot)

    fun equipLocal(player: AbstractClientPlayer, cosmetic: AttachedCosmetic): Boolean =
        (player as PlayerCosmeticsAccess).`tgpolyplus$cosmeticEquipment`().equip(cosmetic)

    fun unequipSlot(player: AbstractClientPlayer, slot: BodySlot): Boolean =
        (player as PlayerCosmeticsAccess).`tgpolyplus$cosmeticEquipment`().unequip(slot)
}
