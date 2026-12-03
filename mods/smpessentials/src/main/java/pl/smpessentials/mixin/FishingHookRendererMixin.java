package pl.smpessentials.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.class_10026;
import net.minecraft.class_11659;
import net.minecraft.class_12075;
import net.minecraft.class_1921;
import net.minecraft.class_4587;
import net.minecraft.class_906;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import pl.smpessentials.module.Modules;

@Mixin({class_906.class})
public abstract class FishingHookRendererMixin {
   @WrapOperation(
      method = {"method_3974(Lnet/minecraft/class_10026;Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;Lnet/minecraft/class_12075;)V"},
      at = {@At(
   value = "INVOKE",
   ordinal = 0,
   target = "Lnet/minecraft/class_11659;method_73483(Lnet/minecraft/class_4587;Lnet/minecraft/class_1921;Lnet/minecraft/class_11659$class_11660;)V"
)}
   )
   private void smpe$hideBobber(class_11659 collector, class_4587 pose, class_1921 type, class_11659.class_11660 renderer, Operation<Void> original, class_10026 state, class_4587 outerPose, class_11659 outerCollector, class_12075 camera) {
      if (!Modules.NO_BOBBER.enabled) {
         original.call(new Object[]{collector, pose, type, renderer});
      }
   }
}
