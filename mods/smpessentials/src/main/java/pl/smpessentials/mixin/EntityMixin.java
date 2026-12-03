package pl.smpessentials.mixin;

import net.minecraft.class_1297;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.smpessentials.feature.Freelook;

@Mixin({class_1297.class})
public abstract class EntityMixin {
   @Inject(
      method = {"method_5872"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void smpe$freelook(double yawDelta, double pitchDelta, CallbackInfo ci) {
      if ((Object)this instanceof class_746 && Freelook.turn(yawDelta, pitchDelta)) {
         ci.cancel();
      }

   }
}
