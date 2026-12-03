package pl.smpessentials.mixin;

import net.minecraft.class_5481;
import net.minecraft.class_5684;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.smpessentials.feature.FoodTooltip;

@Mixin({class_5684.class})
public interface ClientTooltipComponentMixin {
   @Inject(
      method = {"method_32662(Lnet/minecraft/class_5481;)Lnet/minecraft/class_5684;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void smpe$foodOverlay(class_5481 text, CallbackInfoReturnable<class_5684> cir) {
      if (text instanceof FoodTooltip.Line line) {
         cir.setReturnValue(line.overlay);
      }

   }
}
