package pl.smpessentials.mixin;

import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_1735;
import net.minecraft.class_310;
import net.minecraft.class_465;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.smpessentials.feature.DropConfirm;
import pl.smpessentials.feature.MouseTweaks;

@Mixin({class_465.class})
public abstract class AbstractContainerScreenMixin {
   @Shadow
   protected class_1735 field_2787;

   @Inject(
      method = {"method_25404"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void smpe$dropConfirm(class_11908 event, CallbackInfoReturnable<Boolean> cir) {
      if (this.field_2787 != null && this.field_2787.method_7681()) {
         if (class_310.method_1551().field_1690.field_1869.method_1417(event)) {
            if (!DropConfirm.allow(true)) {
               cir.setReturnValue(true);
            }

         }
      }
   }

   @Inject(
      method = {"method_25402"},
      at = {@At("HEAD")}
   )
   private void smpe$mouseClicked(class_11909 event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
      MouseTweaks.onMouseClicked((class_465)(Object)this, event.comp_4798(), event.comp_4799(), event.method_74245());
   }

   @Inject(
      method = {"method_25403"},
      at = {@At("HEAD")}
   )
   private void smpe$mouseDragged(class_11909 event, double dragX, double dragY, CallbackInfoReturnable<Boolean> cir) {
      MouseTweaks.onMouseDrag((class_465)(Object)this, event.comp_4798(), event.comp_4799(), event.method_74245());
   }

   @Inject(
      method = {"method_25406"},
      at = {@At("HEAD")}
   )
   private void smpe$mouseReleased(class_11909 event, CallbackInfoReturnable<Boolean> cir) {
      MouseTweaks.onMouseReleased((class_465)(Object)this, event.comp_4798(), event.comp_4799(), event.method_74245());
   }

   @Inject(
      method = {"method_25401"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void smpe$mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY, CallbackInfoReturnable<Boolean> cir) {
      if (!cir.getReturnValueZ()) {
         if (MouseTweaks.onMouseScrolled((class_465)(Object)this, mouseX, mouseY, scrollY)) {
            cir.setReturnValue(true);
         }

      }
   }
}
