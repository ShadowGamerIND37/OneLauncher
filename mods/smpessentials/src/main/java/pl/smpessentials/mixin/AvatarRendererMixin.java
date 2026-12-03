package pl.smpessentials.mixin;

import net.minecraft.class_1007;
import net.minecraft.class_11890;
import net.minecraft.class_1268;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_572;
import net.minecraft.class_572.class_573;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.smpessentials.feature.ShieldFixes;
import pl.smpessentials.feature.ShieldState;

@Mixin({class_1007.class})
public abstract class AvatarRendererMixin {
   @Inject(
      method = {"method_4210(Lnet/minecraft/class_11890;Lnet/minecraft/class_1799;Lnet/minecraft/class_1268;)Lnet/minecraft/class_572$class_573;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void smpe$shieldPose(class_11890 avatar, class_1799 stack, class_1268 hand, CallbackInfoReturnable<class_572.class_573> cir) {
      if (ShieldFixes.on() && ShieldFixes.remote(avatar) && avatar instanceof class_1657 player) {
         if (stack.method_31574(class_1802.field_8255)) {
            if (player.method_6058() == hand && player.method_6014() > 0) {
               cir.setReturnValue(ShieldState.usingShield(player, ShieldFixes.delay()) ? class_573.field_3406 : class_573.field_3410);
               return;
            }

            return;
         }
      }

   }
}
