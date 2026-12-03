package pl.smpessentials.mixin;

import net.minecraft.class_1297;
import net.minecraft.class_2663;
import net.minecraft.class_2664;
import net.minecraft.class_2668;
import net.minecraft.class_2767;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_634;
import net.minecraft.class_8143;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.smpessentials.feature.Combat;
import pl.smpessentials.feature.CrosshairAddons;
import pl.smpessentials.feature.ShieldFixes;
import pl.smpessentials.feature.ShieldState;

@Mixin({class_634.class})
public abstract class ClientPacketListenerMixin {
   @Inject(
      method = {"method_49034"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_2600;method_11074(Lnet/minecraft/class_2596;Lnet/minecraft/class_2547;Lnet/minecraft/class_11980;)V",
   shift = Shift.AFTER
)}
   )
   private void smpe$trackDamage(class_8143 packet, CallbackInfo ci) {
      Combat.damage(packet.comp_1267(), packet.comp_1269());
   }

   @Inject(
      method = {"method_11085"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_2600;method_11074(Lnet/minecraft/class_2596;Lnet/minecraft/class_2547;Lnet/minecraft/class_11980;)V",
   shift = Shift.AFTER
)}
   )
   private void smpe$arrowHit(class_2668 packet, CallbackInfo ci) {
      if (packet.method_11491() == class_2668.field_25651) {
         CrosshairAddons.onArrowHit();
      }

   }

   @Inject(
      method = {"method_11148"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_2600;method_11074(Lnet/minecraft/class_2596;Lnet/minecraft/class_2547;Lnet/minecraft/class_11980;)V",
   shift = Shift.AFTER
)}
   )
   private void smpe$shieldBreak(class_2663 packet, CallbackInfo ci) {
      if (packet.method_11470() == 30 && class_310.method_1551().field_1687 != null) {
         class_1297 entity = packet.method_11469(class_310.method_1551().field_1687);
         if (entity != null) {
            CrosshairAddons.onShieldDisabled(entity);
            ShieldState.disable(entity);
            ShieldFixes.onDisable(entity);
         }
      }
   }

   @Inject(
      method = {"method_11124"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_2600;method_11074(Lnet/minecraft/class_2596;Lnet/minecraft/class_2547;Lnet/minecraft/class_11980;)V",
   shift = Shift.AFTER
)}
   )
   private void smpe$explosion(class_2664 packet, CallbackInfo ci) {
      ShieldFixes.onExplosion(packet.comp_2883(), packet.comp_4594());
   }

   @Inject(
      method = {"method_11146"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_2600;method_11074(Lnet/minecraft/class_2596;Lnet/minecraft/class_2547;Lnet/minecraft/class_11980;)V",
   shift = Shift.AFTER
)}
   )
   private void smpe$sound(class_2767 packet, CallbackInfo ci) {
      ShieldState.onSound((class_3414)packet.method_11894().comp_349(), packet.method_11890(), packet.method_11889(), packet.method_11893());
   }
}
