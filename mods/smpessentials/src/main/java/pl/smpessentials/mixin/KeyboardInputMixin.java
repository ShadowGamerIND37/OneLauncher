package pl.smpessentials.mixin;

import net.minecraft.class_743;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import pl.smpessentials.module.Modules;

@Mixin({class_743.class})
public abstract class KeyboardInputMixin {
   @ModifyArg(
      method = {"method_3129"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_10185;<init>(ZZZZZZZ)V"
)},
      index = 6
   )
   private boolean smpe$alwaysSprint(boolean sprint) {
      return sprint || Modules.ALWAYS_SPRINT.enabled;
   }
}
