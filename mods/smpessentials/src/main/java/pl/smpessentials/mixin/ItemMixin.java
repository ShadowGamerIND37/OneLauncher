package pl.smpessentials.mixin;

import java.util.Optional;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_5632;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.smpessentials.feature.ShulkerPreview;

@Mixin({class_1792.class})
public abstract class ItemMixin {
   @Inject(
      method = {"method_32346"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void smpe$shulkerPreview(class_1799 stack, CallbackInfoReturnable<Optional<class_5632>> cir) {
      Optional<class_5632> image = ShulkerPreview.image(stack);
      if (image.isPresent()) {
         cir.setReturnValue(image);
      }

   }
}
