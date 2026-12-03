package pl.smpessentials.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.class_11910;
import net.minecraft.class_310;
import net.minecraft.class_312;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.smpessentials.Compat;
import pl.smpessentials.feature.Cps;
import pl.smpessentials.feature.Zoom;

@Mixin({class_312.class})
public abstract class MouseHandlerMixin {
   @Inject(
      method = {"method_1601"},
      at = {@At("HEAD")}
   )
   private void smpe$countClick(long window, class_11910 info, int action, CallbackInfo ci) {
      class_310 minecraft = class_310.method_1551();
      if (action == 1 && Compat.screen() == null && minecraft.field_1724 != null) {
         Cps.click(info.comp_4801());
      }
   }

   @Inject(
      method = {"method_1598"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void smpe$zoomScroll(long window, double scrollX, double scrollY, CallbackInfo ci) {
      if (Zoom.scroll(scrollY)) {
         ci.cancel();
      }

   }

   @ModifyExpressionValue(
      method = {"method_1606"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_746;method_31550()Z"
)}
   )
   private boolean smpe$spyglassTurn(boolean original) {
      return original || Zoom.fakeScoping();
   }
}
