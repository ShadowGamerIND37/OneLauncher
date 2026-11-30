package net.tgclient.hud.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.core.ModuleManager;
import net.tgclient.hud.modules.impl.render.NoHurtCam;
import net.tgclient.hud.modules.impl.utility.ZoomModule;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_757;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin({class_757.class})
public class GameRendererMixin {
   @Inject(
      method = {"method_3196"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void zoom(class_4184 camera, float partialTick, boolean useFovSetting, CallbackInfoReturnable<Float> cir) {
      ModuleManager manager = ModuleManager.getInstance();
      ZoomModule module = manager == null ? null : (ZoomModule)manager.getModule(ZoomModule.class);
      if (module != null) {
         cir.setReturnValue((float)(useFovSetting ? module.applyZoom((double)(Float)cir.getReturnValue()) : module.applyHandZoom((double)(Float)cir.getReturnValue())));
      }

   }

   @Inject(
      method = {"method_3198"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onBobHurt(class_4587 poseStack, float f, CallbackInfo ci) {
      ModuleManager mm = ModuleManager.getInstance();
      if (mm != null) {
         NoHurtCam noHurtCam = (NoHurtCam)mm.getModule(NoHurtCam.class);
         if (noHurtCam != null && noHurtCam.isEnabled()) {
            ci.cancel();
         }
      }

   }
}
