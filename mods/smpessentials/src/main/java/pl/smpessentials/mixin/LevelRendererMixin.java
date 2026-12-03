package pl.smpessentials.mixin;

import net.minecraft.class_11658;
import net.minecraft.class_11659;
import net.minecraft.class_4587;
import net.minecraft.class_761;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.smpessentials.feature.WorldOutlines;
import pl.smpessentials.module.Modules;

@Mixin({class_761.class})
public abstract class LevelRendererMixin {
   @ModifyArg(
      method = {"method_62210"},
      at = {@At(
   value = "INVOKE",
   ordinal = 1,
   target = "Lnet/minecraft/class_761;method_22712(Lnet/minecraft/class_4587;Lnet/minecraft/class_4588;DDDLnet/minecraft/class_12074;IF)V"
)},
      index = 6
   )
   private int smpe$outlineColor(int color) {
      return Modules.BLOCK_OUTLINE.enabled ? Modules.BLOCK_OUTLINE_COLOR.argb() : color;
   }

   @Inject(
      method = {"method_72916"},
      at = {@At("TAIL")}
   )
   private void smpe$outlines(class_4587 pose, class_11658 state, class_11659 collector, CallbackInfo ci) {
      WorldOutlines.submit(new class_4587(), collector, state.field_63082.field_63078);
   }
}
