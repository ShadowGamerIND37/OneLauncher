package pl.smpessentials.mixin;

import java.util.function.Consumer;
import net.minecraft.class_1792;
import net.minecraft.class_1836;
import net.minecraft.class_2561;
import net.minecraft.class_9288;
import net.minecraft.class_9473;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.smpessentials.module.Modules;

@Mixin({class_9288.class})
public abstract class ItemContainerContentsMixin {
   @Inject(
      method = {"method_57409"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void smpe$hideLines(class_1792.class_9635 context, Consumer<class_2561> consumer, class_1836 flag, class_9473 components, CallbackInfo ci) {
      if (Modules.SHULKER_TOOLTIP.enabled) {
         ci.cancel();
      }

   }
}
