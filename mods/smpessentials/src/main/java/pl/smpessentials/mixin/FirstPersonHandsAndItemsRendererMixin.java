package pl.smpessentials.mixin;

import net.minecraft.class_11659;
import net.minecraft.class_1268;
import net.minecraft.class_1799;
import net.minecraft.class_4587;
import net.minecraft.class_742;
import net.minecraft.class_759;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.smpessentials.feature.ShieldStatuses;
import pl.smpessentials.feature.Shields;

@Mixin({class_759.class})
public abstract class FirstPersonHandsAndItemsRendererMixin {
   @Inject(
      method = {"method_3228", "submitArmWithItem"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_759;method_3233(Lnet/minecraft/class_1309;Lnet/minecraft/class_1799;Lnet/minecraft/class_811;Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;I)V",
   ordinal = 1
)}
   )
   private void smpe$shieldTweaks(class_742 player, float partialTick, float pitch, class_1268 hand, float swing, class_1799 stack, float equip, class_4587 pose, class_11659 collector, int light, CallbackInfo ci) {
      Shields.apply(pose, hand, stack);
   }

   @Inject(
      method = {"method_3228", "submitArmWithItem"},
      at = {@At("HEAD")}
   )
   private void smpe$focusSelf(class_742 player, float partialTick, float pitch, class_1268 hand, float swing, class_1799 stack, float equip, class_4587 pose, class_11659 collector, int light, CallbackInfo ci) {
      ShieldStatuses.focused = player;
   }

   @Inject(
      method = {"method_3228", "submitArmWithItem"},
      at = {@At("RETURN")}
   )
   private void smpe$unfocusSelf(class_742 player, float partialTick, float pitch, class_1268 hand, float swing, class_1799 stack, float equip, class_4587 pose, class_11659 collector, int light, CallbackInfo ci) {
      ShieldStatuses.focused = null;
   }
}
