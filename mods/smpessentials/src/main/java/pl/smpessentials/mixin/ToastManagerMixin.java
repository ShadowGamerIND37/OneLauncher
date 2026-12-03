package pl.smpessentials.mixin;

import net.minecraft.class_368;
import net.minecraft.class_370;
import net.minecraft.class_374;
import net.minecraft.class_370.class_9037;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.smpessentials.feature.NoChatReports;
import pl.smpessentials.module.Modules;

@Mixin({class_374.class})
public abstract class ToastManagerMixin {
   @Inject(
      method = {"method_1999"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void smpe$hideInsecureToast(class_368 toast, CallbackInfo ci) {
      if (NoChatReports.on() && Modules.NCR_HIDE_TOAST.value) {
         if (toast instanceof class_370) {
            class_370 system = (class_370)toast;
            if (system.method_1989() == class_9037.field_47589) {
               ci.cancel();
            }
         }

      }
   }
}
