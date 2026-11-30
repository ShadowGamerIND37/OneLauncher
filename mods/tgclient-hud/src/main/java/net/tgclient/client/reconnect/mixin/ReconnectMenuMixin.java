package net.tgclient.client.reconnect.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.client.reconnect.ReconnectTarget;
import net.minecraft.class_437;
import net.minecraft.class_442;
import net.minecraft.class_4905;
import net.minecraft.class_500;
import net.minecraft.class_526;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({class_437.class})
public class ReconnectMenuMixin {
   @Inject(
      method = {"method_25423", "<init>(Lnet/minecraft/class_310;II)V"},
      at = {@At("HEAD")}
   )
   private void tgclient$forgetServer(CallbackInfo unusedCi) {
      if ((Object)this instanceof class_442 || (Object)this instanceof class_500 || (Object)this instanceof class_526 || (Object)this instanceof class_4905) {
         ReconnectTarget.clear();
      }

   }
}
