package pl.smpessentials.mixin;

import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_636;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.smpessentials.feature.Combat;
import pl.smpessentials.feature.CrosshairAddons;
import pl.smpessentials.feature.ShieldFixes;
import pl.smpessentials.feature.ShieldState;

@Mixin({class_636.class})
public abstract class MultiPlayerGameModeMixin {
   @Inject(
      method = {"method_2918"},
      at = {@At("HEAD")}
   )
   private void smpe$trackReach(class_1657 player, class_1297 target, CallbackInfo ci) {
      Combat.attack(player, target);
      CrosshairAddons.onAttack(target);
      if (target instanceof class_1657 targetPlayer) {
         ShieldState.onAttack(targetPlayer);
      }

      ShieldFixes.onAttack(target);
   }
}
