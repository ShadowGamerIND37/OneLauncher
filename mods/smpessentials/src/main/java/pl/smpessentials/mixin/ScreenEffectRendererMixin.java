package pl.smpessentials.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.class_1058;
import net.minecraft.class_11659;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.class_4603;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.smpessentials.feature.Previews;
import pl.smpessentials.module.Modules;

@Mixin({class_4603.class})
public abstract class ScreenEffectRendererMixin {
   @ModifyExpressionValue(
      method = {"method_23067", "submit"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_746;method_5809()Z"
)}
   )
   private boolean smpe$previewFire(boolean original) {
      return original || Previews.fire();
   }

   @Inject(
      method = {"method_23070"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void smpe$hideFire(class_4587 pose, class_4597 buffers, class_1058 sprite, CallbackInfo ci) {
      if (Modules.LOW_FIRE.enabled && Modules.LOW_FIRE_HIDE.value) {
         ci.cancel();
      }

   }

   @Inject(
      method = {"method_23069"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void smpe$hideWater(class_310 minecraft, class_4587 pose, class_4597 buffers, CallbackInfo ci) {
      if (Modules.CLEAR_WATER.enabled && Modules.CLEAR_WATER_FOG.value) {
         ci.cancel();
      }

   }

   @Inject(
      method = {"method_70939"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_10444;method_65604(Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;III)V"
)}
   )
   private static void smpe$smallTotem(class_4587 pose, float partialTick, class_11659 collector, CallbackInfo ci) {
      if (Modules.SMALL_TOTEM.enabled) {
         pose.method_34425((new Matrix4f()).translate(0.0F, -0.25F, 0.0F).scale(0.3F).rotateY((float)Math.PI));
      }
   }

   @ModifyArg(
      method = {"method_23070"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_4587;method_46416(FFF)V"
)},
      index = 1
   )
   private static float smpe$lowFire(float y) {
      return !Modules.LOW_FIRE.enabled ? y : y - (float)(Modules.LOW_FIRE_AMOUNT.value / (double)100.0F * (double)0.5F);
   }
}
