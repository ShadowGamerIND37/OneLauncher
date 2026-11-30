package net.tgclient.hud.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.core.ModuleManager;
import net.tgclient.hud.modules.impl.render.TimeChanger;
import net.minecraft.class_638;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin({class_638.class_5271.class})
public class ClientLevelDataMixin {
   @Inject(
      method = {"method_217"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onGetDayTime(CallbackInfoReturnable<Long> cir) {
      ModuleManager mm = ModuleManager.getInstance();
      if (mm != null) {
         TimeChanger timeChanger = (TimeChanger)mm.getModule(TimeChanger.class);
         if (timeChanger != null && timeChanger.isEnabled()) {
            cir.setReturnValue(timeChanger.getCustomTime());
         }
      }

   }
}
