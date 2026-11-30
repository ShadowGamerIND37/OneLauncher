package net.tgclient.hud.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.core.ModuleManager;
import net.tgclient.hud.modules.impl.render.Particles;
import net.minecraft.class_12077;
import net.minecraft.class_243;
import net.minecraft.class_4597;
import net.minecraft.class_9976;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({class_9976.class})
public class WeatherRendererMixin {
   @Inject(
      method = {"method_62320"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRenderWeather(class_4597 bufferSource, class_243 cameraPos, class_12077 state, CallbackInfo ci) {
      ModuleManager mm = ModuleManager.getInstance();
      if (mm != null) {
         Particles module = (Particles)mm.getModule(Particles.class);
         if (module != null && module.isEnabled()) {
            if (!module.shouldShowWeather()) {
               ci.cancel();
            }

         }
      }
   }
}
