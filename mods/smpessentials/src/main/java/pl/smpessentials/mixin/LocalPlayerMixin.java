package pl.smpessentials.mixin;

import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.smpessentials.feature.DropConfirm;

@Mixin({class_746.class})
public abstract class LocalPlayerMixin {
   @Inject(
      method = {"method_7290"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void smpe$dropConfirm(boolean fullStack, CallbackInfoReturnable<Boolean> cir) {
      if (!DropConfirm.allow(false)) {
         cir.setReturnValue(false);
      }

   }
}
