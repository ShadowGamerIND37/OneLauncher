package net.tgclient.hud.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.TgClientHUDClient;
import net.tgclient.hud.core.ModuleManager;
import net.tgclient.hud.modules.impl.render.Crosshair;
import net.minecraft.class_310;
import net.minecraft.class_329;
import net.minecraft.class_332;
import net.minecraft.class_9779;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({class_329.class})
public class InGameHudMixin {
   @Shadow
   @Final
   private class_310 field_2035;

   @Inject(
      method = {"method_1736"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRenderCrosshair(class_332 graphics, class_9779 deltaTracker, CallbackInfo ci) {
      ModuleManager mm = ModuleManager.getInstance();
      if (mm != null) {
         Crosshair crosshairModule = (Crosshair)mm.getModule(Crosshair.class);
         if (crosshairModule != null && crosshairModule.isEnabled()) {
            ci.cancel();
         }
      }

   }

   @Inject(
      method = {"method_1753"},
      at = {@At("TAIL")}
   )
   private void onRenderHud(class_332 graphics, class_9779 deltaTracker, CallbackInfo ci) {
      if (!this.field_2035.field_1690.field_1842) {
         TgClientHUDClient instance = TgClientHUDClient.getInstance();
         if (instance != null && instance.getRenderManager() != null) {
            instance.getRenderManager().onRenderHudDirect(graphics, deltaTracker);
         }

      }
   }
}
