package net.tgclient.hud.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.render.SaturationOverlay;
import net.minecraft.class_1657;
import net.minecraft.class_329;
import net.minecraft.class_332;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({class_329.class})
public class SaturationHudMixin {
   @Inject(
      method = {"method_58477"},
      at = {@At("TAIL")}
   )
   private void tgclient$food(class_332 graphics, class_1657 player, int y, int right, CallbackInfo ci) {
      SaturationOverlay.hunger(graphics, y, right);
   }

   @Inject(
      method = {"method_37298"},
      at = {@At("TAIL")}
   )
   private void tgclient$health(class_332 graphics, class_1657 player, int x, int y, int rowHeight, int regenerationIndex, float maxHealth, int health, int displayHealth, int absorption, boolean blink, CallbackInfo ci) {
      SaturationOverlay.health(graphics, x, y, rowHeight);
   }
}
