package net.tgclient.hud.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.network.TpsTracker;
import net.minecraft.class_2703;
import net.minecraft.class_2761;
import net.minecraft.class_634;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({class_634.class})
public class ClientConnectionMixin {
   @Inject(
      method = {"method_11079"},
      at = {@At("TAIL")}
   )
   private void tgclient$sampleTime(class_2761 packet, CallbackInfo ci) {
      TpsTracker.SERVER.sample(this, packet.comp_3219(), System.nanoTime());
   }

   @Inject(
      method = {"method_11113"},
      at = {@At("TAIL")}
   )
   private void onPlayerInfoUpdate(class_2703 packet, CallbackInfo ci) {
   }
}
