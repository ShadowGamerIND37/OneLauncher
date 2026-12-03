package pl.smpessentials.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.class_1799;
import net.minecraft.class_759;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import pl.smpessentials.feature.Previews;

@Mixin({class_759.class})
public abstract class HandItemsMixin {
   @ModifyExpressionValue(
      method = {"method_3220"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_746;method_6079()Lnet/minecraft/class_1799;"
)}
   )
   private class_1799 smpe$previewShield(class_1799 original) {
      return Previews.offhand(original);
   }
}
