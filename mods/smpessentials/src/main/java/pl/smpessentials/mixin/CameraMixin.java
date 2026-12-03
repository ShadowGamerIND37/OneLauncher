package pl.smpessentials.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.class_4184;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import pl.smpessentials.feature.Freelook;

@Mixin({class_4184.class})
public abstract class CameraMixin {
   @WrapOperation(
      method = {"method_19321"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_4184;method_19325(FF)V"
)}
   )
   private void smpe$freelook(class_4184 camera, float yaw, float pitch, Operation<Void> original) {
      if (Freelook.active) {
         original.call(new Object[]{camera, Freelook.yaw, Freelook.pitch});
      } else {
         original.call(new Object[]{camera, yaw, pitch});
      }

   }
}
