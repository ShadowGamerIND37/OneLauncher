package pl.smpessentials.mixin;

import net.minecraft.class_310;
import net.minecraft.class_412;
import net.minecraft.class_442;
import net.minecraft.class_500;
import net.minecraft.class_638;
import net.minecraft.class_639;
import net.minecraft.class_642;
import net.minecraft.class_9112;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({class_500.class})
public abstract class JoinMultiplayerScreenMixin {
   @Inject(
      method = {"method_2548"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void smpe$leaveThenJoin(class_642 server, CallbackInfo ci) {
      class_310 minecraft = class_310.method_1551();
      if (minecraft.field_1687 != null) {
         ci.cancel();
         minecraft.method_73360(class_638.field_61021);
         class_412.method_36877(new class_500(new class_442()), minecraft, class_639.method_2950(server.field_3761), server, false, (class_9112)null);
      }
   }
}
