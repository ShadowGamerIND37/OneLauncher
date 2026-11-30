package net.tgclient.hud.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.core.ModuleManager;
import net.tgclient.hud.modules.impl.utility.ZoomModule;
import net.minecraft.class_312;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Environment(EnvType.CLIENT)
@Mixin({class_312.class})
public class ZoomMouseMixin {
   @ModifyArgs(
      method = {"method_1606"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_746;method_5872(DD)V"
)
   )
   private void tgclient$zoomSensitivity(Args args) {
      ModuleManager manager = ModuleManager.getInstance();
      ZoomModule zoom = manager == null ? null : (ZoomModule)manager.getModule(ZoomModule.class);
      if (zoom != null) {
         double factor = zoom.sensitivityFactor();
         args.set(0, (Double)args.get(0) * factor);
         args.set(1, (Double)args.get(1) * factor);
      }
   }

   @Inject(
      method = {"method_1598"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void tgclient$scrollZoom(long window, double horizontal, double vertical, CallbackInfo ci) {
      ModuleManager manager = ModuleManager.getInstance();
      ZoomModule zoom = manager == null ? null : (ZoomModule)manager.getModule(ZoomModule.class);
      if (zoom != null && zoom.scroll(vertical)) {
         ci.cancel();
      }

   }
}
