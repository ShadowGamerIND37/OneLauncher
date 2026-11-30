package net.tgclient.hud.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.render.SaturationOverlay;
import net.minecraft.class_332;
import net.minecraft.class_340;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({class_340.class})
public abstract class SaturationDebugMixin {
   @Shadow
   public abstract boolean method_53536();

   @Inject(
      method = {"method_1846"},
      at = {@At("TAIL")}
   )
   private void tgclient$debug(class_332 graphics, CallbackInfo ci) {
      if (this.method_53536()) {
         SaturationOverlay.debug(graphics);
      }

   }
}
