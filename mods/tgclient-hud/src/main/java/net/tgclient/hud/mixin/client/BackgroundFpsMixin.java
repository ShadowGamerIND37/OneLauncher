package net.tgclient.hud.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.input.ClientPreferences;
import net.minecraft.class_310;
import net.minecraft.class_9919;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin({class_9919.class})
public class BackgroundFpsMixin {
   @Inject(
      method = {"method_61937"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void tgclient$backgroundLimit(CallbackInfoReturnable<Integer> cir) {
      cir.setReturnValue(ClientPreferences.backgroundLimit((Integer)cir.getReturnValue(), class_310.method_1551().method_1569()));
   }
}
