package pl.smpessentials.mixin;

import net.minecraft.class_1920;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_761;
import net.minecraft.class_765;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.smpessentials.module.Modules;

@Mixin({class_761.class})
public abstract class LightCoordsUtilMixin {
   @Inject(
      method = {"method_23793(Lnet/minecraft/class_761$class_10948;Lnet/minecraft/class_1920;Lnet/minecraft/class_2680;Lnet/minecraft/class_2338;)I"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private static void smpe$debrisGlow(class_761.class_10948 getter, class_1920 level, class_2680 state, class_2338 pos, CallbackInfoReturnable<Integer> cir) {
      if (Modules.BLUE_DEBRIS.enabled && Modules.BLUE_DEBRIS_GLOW.value && state.method_27852(class_2246.field_22109)) {
         cir.setReturnValue(15728880);
      } else if (Modules.OBVIOUS_STRING.enabled && Modules.OBVIOUS_STRING_GLOW.value && state.method_27852(class_2246.field_10589)) {
         int light = cir.getReturnValueI();
         if (class_765.method_24186(light) < 4) {
            cir.setReturnValue(class_765.method_23687(4, class_765.method_24187(light)));
         }
      }

   }
}
