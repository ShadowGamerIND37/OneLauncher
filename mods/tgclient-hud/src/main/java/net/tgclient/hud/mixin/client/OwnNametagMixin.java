package net.tgclient.hud.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.modules.impl.render.NametagIconModule;
import net.minecraft.class_1309;
import net.minecraft.class_310;
import net.minecraft.class_922;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin({class_922.class})
public class OwnNametagMixin {
   @Inject(
      method = {"method_4055"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void tgclient$ownName(class_1309 entity, double distanceSquared, CallbackInfoReturnable<Boolean> cir) {
      class_310 mc = class_310.method_1551();
      if (entity == mc.field_1724) {
         cir.setReturnValue(NametagIconModule.showInThirdPerson() && (mc.field_1755 == null || NametagIconModule.showWhileMenusOpen()) && !mc.field_1690.method_31044().method_31034() && !mc.field_1690.field_1842 && !entity.method_5756(mc.field_1724) && !entity.method_5782());
      }

   }
}
