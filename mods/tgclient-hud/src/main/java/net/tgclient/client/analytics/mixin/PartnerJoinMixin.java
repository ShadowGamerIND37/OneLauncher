package net.tgclient.client.analytics.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.client.analytics.PartnerTrafficBridge;
import net.minecraft.class_2678;
import net.minecraft.class_634;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({class_634.class})
public class PartnerJoinMixin {
   @Inject(
      method = {"method_11120"},
      at = {@At("TAIL")}
   )
   private void tgclient$partnerJoin(class_2678 unusedPacket, CallbackInfo unusedCi) {
      PartnerTrafficBridge.joined();
   }
}
