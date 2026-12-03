package pl.smpessentials.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.class_12155;
import net.minecraft.class_12178;
import net.minecraft.class_12179;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_238;
import net.minecraft.class_243;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.smpessentials.module.Modules;

@Mixin({class_12155.class})
public abstract class EntityHitboxDebugRendererMixin {
   @Inject(
      method = {"method_75432"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void smpe$playersOnly(class_1297 entity, float partialTick, boolean server, CallbackInfo ci) {
      if (Modules.PLAYER_HITBOX.enabled && !(entity instanceof class_1657)) {
         ci.cancel();
      }

   }

   @WrapOperation(
      method = {"method_75432"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_12180;method_75541(Lnet/minecraft/class_238;Lnet/minecraft/class_12179;)Lnet/minecraft/class_12178;",
   ordinal = 0
)}
   )
   private class_12178 smpe$ownBox(class_238 box, class_12179 style, Operation<class_12178> original) {
      return Modules.PLAYER_HITBOX.enabled ? null : (class_12178)original.call(new Object[]{box, style});
   }

   @WrapOperation(
      method = {"method_75432"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_12180;method_75541(Lnet/minecraft/class_238;Lnet/minecraft/class_12179;)Lnet/minecraft/class_12178;",
   ordinal = 2
)}
   )
   private class_12178 smpe$eyeLine(class_238 box, class_12179 style, Operation<class_12178> original) {
      return Modules.PLAYER_HITBOX.enabled && Modules.PLAYER_HITBOX_HIDE_LINES.value ? null : (class_12178)original.call(new Object[]{box, style});
   }

   @WrapOperation(
      method = {"method_75432"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_12180;method_75555(Lnet/minecraft/class_243;Lnet/minecraft/class_243;I)Lnet/minecraft/class_12178;",
   ordinal = 0
)}
   )
   private class_12178 smpe$lookArrow(class_243 from, class_243 to, int color, Operation<class_12178> original) {
      return Modules.PLAYER_HITBOX.enabled && Modules.PLAYER_HITBOX_HIDE_LINES.value ? null : (class_12178)original.call(new Object[]{from, to, color});
   }
}
