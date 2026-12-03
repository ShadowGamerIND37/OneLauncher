package pl.tgshift.mixin;

import net.minecraft.class_7591;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.tgshift.feature.NoChatReports;
import pl.tgshift.module.Modules;

@Mixin({class_7591.class})
public abstract class GuiMessageTagMixin {
   @Inject(
      method = {"method_44751", "method_47391"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void tgshift$hideSystemTag(CallbackInfoReturnable<class_7591> cir) {
      if (NoChatReports.on() && Modules.NCR_HIDE_SYSTEM.value) {
         cir.setReturnValue(null);
      }

   }
}
