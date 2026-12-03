package pl.smpessentials.mixin;

import net.minecraft.class_1282;
import net.minecraft.class_1309;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.smpessentials.module.hud.JumpResetHud;

@Mixin({class_1309.class})
public abstract class LivingEntityMixin {
   @Inject(
      method = {"method_6043"},
      at = {@At("HEAD")}
   )
   private void smpe$jump(CallbackInfo ci) {
      class_310 minecraft = class_310.method_1551();
      if ((Object)this == minecraft.field_1724) {
         JumpResetHud.onJump(minecraft.field_1724.field_6012);
      }

   }

   @Inject(
      method = {"method_48922"},
      at = {@At("HEAD")}
   )
   private void smpe$damage(class_1282 source, CallbackInfo ci) {
      class_310 minecraft = class_310.method_1551();
      if ((Object)this == minecraft.field_1724) {
         JumpResetHud.onHurt(minecraft.field_1724.field_6012);
      }

   }
}
