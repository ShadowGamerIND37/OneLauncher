package pl.smpessentials.mixin;

import java.util.Map;
import net.minecraft.class_304;
import net.minecraft.class_4666;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.smpessentials.module.Modules;

@Mixin({class_304.class})
public abstract class KeyMappingMixin {
   @Shadow
   @Final
   private static Map<String, class_304> field_1657;

   @Shadow
   protected abstract void method_1425();

   @Inject(
      method = {"method_1437"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void smpe$keepToggleSneak(CallbackInfo ci) {
      if (Modules.INVENTORY_SNEAK.enabled) {
         for(class_304 mapping : field_1657.values()) {
            if (mapping.method_1431().equals("key.sneak") && mapping instanceof class_4666) {
               class_4666 toggle = (class_4666)mapping;
               if (((ToggleKeyMappingAccessor)toggle).smpe$needsToggle().getAsBoolean()) {
                  continue;
               }
            }

            ((KeyMappingMixin)mapping).method_1425();
         }

         ci.cancel();
      }
   }
}
