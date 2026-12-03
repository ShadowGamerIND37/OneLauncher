package pl.smpessentials.mixin;

import net.minecraft.class_10468;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_310;
import net.minecraft.class_638;
import net.minecraft.class_811;
import net.minecraft.class_9334;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.smpessentials.feature.Previews;
import pl.smpessentials.feature.ShieldFixes;
import pl.smpessentials.feature.ShieldState;

@Mixin({class_10468.class})
public abstract class IsUsingItemMixin {
   @Inject(
      method = {"method_65638"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void smpe$remoteShield(class_1799 stack, class_638 level, class_1309 owner, int seed, class_811 context, CallbackInfoReturnable<Boolean> cir) {
      if (owner != null && owner == class_310.method_1551().field_1724 && Previews.shieldRaised() && stack.method_57826(class_9334.field_56396)) {
         cir.setReturnValue(true);
      } else if (ShieldFixes.on() && ShieldFixes.remote(owner) && stack.method_31574(class_1802.field_8255)) {
         cir.setReturnValue(ShieldState.usingShield((class_1657)owner, ShieldFixes.delay()));
      }
   }
}
