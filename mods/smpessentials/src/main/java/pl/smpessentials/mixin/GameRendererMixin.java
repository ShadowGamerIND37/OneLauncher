package pl.smpessentials.mixin;

import net.minecraft.class_310;
import net.minecraft.class_4184;
import net.minecraft.class_757;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.smpessentials.feature.FramePreview;
import pl.smpessentials.feature.Zoom;

@Mixin({class_757.class})
public abstract class GameRendererMixin {
   @Inject(
      method = {"method_3192"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_758;method_71108()V"
)}
   )
   private void smpe$capturePreview(CallbackInfo ci) {
      FramePreview.capture(class_310.method_1551().method_1522());
   }

   @Inject(
      method = {"method_3172"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void smpe$zoomHideHand(float partialTick, boolean sleeping, Matrix4f projection, CallbackInfo ci) {
      if (Zoom.hideHand()) {
         ci.cancel();
      }

   }

   @Inject(
      method = {"method_3196"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void smpe$zoom(class_4184 camera, float partialTick, boolean useSetting, CallbackInfoReturnable<Float> cir) {
      cir.setReturnValue(Zoom.apply(cir.getReturnValueF()));
   }
}
