package pl.smpessentials.mixin;

import net.minecraft.class_11401;
import net.minecraft.class_11403;
import net.minecraft.class_4184;
import net.minecraft.class_638;
import net.minecraft.class_7285;
import net.minecraft.class_9779;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.smpessentials.module.Modules;

@Mixin({class_11403.class, class_11401.class})
public abstract class FogEnvironmentMixin {
   @Inject(
      method = {"method_42591"},
      at = {@At("RETURN")}
   )
   private void smpe$clearFluid(class_7285 data, class_4184 camera, class_638 level, float renderDistance, class_9779 deltaTracker, CallbackInfo ci) {
      boolean water = (Object)this instanceof class_11403;
      if (water) {
         if (!Modules.CLEAR_WATER.enabled || !Modules.CLEAR_WATER_FOG.value) {
            return;
         }
      } else if (!Modules.CLEAR_LAVA.enabled) {
         return;
      }

      data.field_60582 = renderDistance;
      data.field_60584 = renderDistance * 2.0F;
      data.field_60099 = Math.max(data.field_60099, renderDistance);
      data.field_60100 = Math.max(data.field_60100, renderDistance * 2.0F);
   }
}
