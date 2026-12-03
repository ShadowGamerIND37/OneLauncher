package pl.smpessentials.mixin;

import net.minecraft.class_10055;
import net.minecraft.class_10444;
import net.minecraft.class_11659;
import net.minecraft.class_1306;
import net.minecraft.class_1799;
import net.minecraft.class_4587;
import net.minecraft.class_5697;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.smpessentials.feature.ShieldStatuses;

@Mixin({class_5697.class})
public abstract class PlayerItemInHandLayerMixin {
   @Inject(
      method = {"method_62594(Lnet/minecraft/class_10055;Lnet/minecraft/class_10444;Lnet/minecraft/class_1799;Lnet/minecraft/class_1306;Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;I)V"},
      at = {@At("HEAD")}
   )
   private void smpe$focus(class_10055 state, class_10444 item, class_1799 stack, class_1306 arm, class_4587 pose, class_11659 collector, int light, CallbackInfo ci) {
      ShieldStatuses.focus(state.field_53528);
   }

   @Inject(
      method = {"method_62594(Lnet/minecraft/class_10055;Lnet/minecraft/class_10444;Lnet/minecraft/class_1799;Lnet/minecraft/class_1306;Lnet/minecraft/class_4587;Lnet/minecraft/class_11659;I)V"},
      at = {@At("RETURN")}
   )
   private void smpe$unfocus(class_10055 state, class_10444 item, class_1799 stack, class_1306 arm, class_4587 pose, class_11659 collector, int light, CallbackInfo ci) {
      ShieldStatuses.focused = null;
   }
}
