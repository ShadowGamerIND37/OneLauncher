package pl.smpessentials.mixin;

import net.minecraft.class_11224;
import net.minecraft.class_11226;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_9779;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.smpessentials.feature.LocatorHeads;
import pl.smpessentials.module.Modules;

@Mixin({class_11224.class})
public abstract class ExperienceBarMixin {
   @Inject(
      method = {"method_70868"},
      at = {@At("RETURN")}
   )
   private void smpe$locatorOverXp(class_332 graphics, class_9779 delta, CallbackInfo ci) {
      class_310 minecraft = class_310.method_1551();
      if (LocatorHeads.on() && Modules.LOCATOR_ALWAYS_XP.value && minecraft.field_1687 != null && minecraft.method_1560() != null) {
         (new class_11226(minecraft)).method_70868(graphics, delta);
      }
   }
}
