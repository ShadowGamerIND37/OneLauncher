package pl.tgshift.mixin;

import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.tgshift.feature.DropConfirm;

@Mixin({class_746.class})
public abstract class LocalPlayerMixin {
   @Inject(
      method = {"method_7290"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void tgshift$dropConfirm(boolean fullStack, CallbackInfoReturnable<Boolean> cir) {
      if (!DropConfirm.allow(false)) {
         cir.setReturnValue(false);
      }

   }
}
