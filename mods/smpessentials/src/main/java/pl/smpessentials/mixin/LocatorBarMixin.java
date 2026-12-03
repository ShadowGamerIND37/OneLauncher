package pl.smpessentials.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.class_11200;
import net.minecraft.class_11226;
import net.minecraft.class_11728;
import net.minecraft.class_1297;
import net.minecraft.class_1937;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.smpessentials.feature.LocatorHeads;

@Mixin({class_11226.class})
public abstract class LocatorBarMixin {
   @Inject(
      method = {"*"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_332;method_52707(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/class_2960;IIIII)V",
   shift = Shift.BEFORE
)}
   )
   private void smpe$captureWaypoint(class_1297 camera, class_1937 level, class_11728 ticks, class_332 graphics, int top, class_11200 waypoint, CallbackInfo ci) {
      LocatorHeads.capture(level, camera, waypoint);
   }

   @WrapOperation(
      method = {"*"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_332;method_52707(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/class_2960;IIIII)V"
)}
   )
   private void smpe$drawHead(class_332 graphics, RenderPipeline pipeline, class_2960 icon, int x, int y, int width, int height, int color, Operation<Void> original) {
      if (!LocatorHeads.on() || !LocatorHeads.hidden) {
         if (LocatorHeads.replaceIcon()) {
            LocatorHeads.drawHead(graphics, x, y, width, height);
         } else {
            original.call(new Object[]{graphics, pipeline, icon, x, y, width, height, color});
         }

      }
   }
}
