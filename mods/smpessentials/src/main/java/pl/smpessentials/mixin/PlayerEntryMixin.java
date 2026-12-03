package pl.smpessentials.mixin;

import net.minecraft.class_4185;
import net.minecraft.class_5519;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.smpessentials.feature.NoChatReports;
import pl.smpessentials.module.Modules;

@Mixin({class_5519.class})
public abstract class PlayerEntryMixin {
   @Shadow
   private class_4185 field_39622;

   @Inject(
      method = {"<init>"},
      at = {@At("RETURN")}
   )
   private void smpe$hideReport(CallbackInfo ci) {
      if (NoChatReports.on() && Modules.NCR_HIDE_REPORT.value && this.field_39622 != null) {
         this.field_39622.field_22764 = false;
         this.field_39622.field_22763 = false;
      }
   }
}
