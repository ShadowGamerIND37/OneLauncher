package pl.tgshift.mixin;

import net.minecraft.class_10509;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import pl.tgshift.feature.ShieldStatuses;

@Mixin({class_10509.class})
public abstract class ShieldSpecialRendererMixin {
   @ModifyConstant(
      method = {"method_65707(Lnet/minecraft/class_9323;Lnet/minecraft/class_811;Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;IIZI)V"},
      constant = {@Constant(
   intValue = -1,
   ordinal = 0
)}
   )
   private int tgshift$tintFirst(int original) {
      return ShieldStatuses.tint(original);
   }

   @ModifyConstant(
      method = {"method_65707(Lnet/minecraft/class_9323;Lnet/minecraft/class_811;Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;IIZI)V"},
      constant = {@Constant(
   intValue = -1,
   ordinal = 1
)}
   )
   private int tgshift$tintSecond(int original) {
      return ShieldStatuses.tint(original);
   }
}
