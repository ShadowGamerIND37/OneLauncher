package pl.smpessentials.mixin;

import net.minecraft.class_310;
import net.minecraft.class_7853;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.smpessentials.feature.NoChatReports;
import pl.smpessentials.module.Modules;

@Mixin({class_310.class})
public abstract class MinecraftMixin {
   @Inject(
      method = {"method_43590"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void smpe$noSigningKeys(CallbackInfoReturnable<class_7853> cir) {
      if (NoChatReports.blockKeys()) {
         cir.setReturnValue(class_7853.field_40800);
      }

   }

   @Inject(
      method = {"method_47596"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void smpe$noTelemetry(CallbackInfoReturnable<Boolean> cir) {
      if (NoChatReports.on() && Modules.NCR_TELEMETRY.value) {
         cir.setReturnValue(false);
      }

   }
}
