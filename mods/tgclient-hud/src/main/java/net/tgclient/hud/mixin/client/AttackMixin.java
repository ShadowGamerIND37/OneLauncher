package net.tgclient.hud.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.modules.impl.hud.ComboCounter;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_636;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({class_636.class})
public class AttackMixin {
   @Inject(
      method = {"method_2918"},
      at = {@At("HEAD")}
   )
   private void tgclient$onAttack(class_1657 player, class_1297 target, CallbackInfo ci) {
      ComboCounter comboCounter = ComboCounter.getInstance();
      if (comboCounter != null && comboCounter.isEnabled()) {
         comboCounter.onHit();
      }

   }
}
