package pl.tgshift.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.class_1657;
import net.minecraft.class_2561;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import pl.tgshift.feature.TierTagger;
import pl.tgshift.module.Modules;

@Mixin({class_1657.class})
public abstract class PlayerMixin {
   @ModifyReturnValue(
      method = {"method_5476"},
      at = @At("RETURN")
   )
   private class_2561 tgshift$tier(class_2561 original) {
      return !Modules.TIER_TAGGER.enabled ? original : TierTagger.prepend(((class_1657)(Object)this).method_5667(), original);
   }
}
