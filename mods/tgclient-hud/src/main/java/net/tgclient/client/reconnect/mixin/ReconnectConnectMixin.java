package net.tgclient.client.reconnect.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.client.reconnect.ReconnectTarget;
import net.minecraft.class_310;
import net.minecraft.class_412;
import net.minecraft.class_639;
import net.minecraft.class_642;
import net.minecraft.class_9112;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({class_412.class})
public class ReconnectConnectMixin {
   @Inject(
      method = {"method_2130"},
      at = {@At("HEAD")}
   )
   private void tgclient$rememberServer(class_310 unusedClient, class_639 address, class_642 data, class_9112 unusedTransfer, CallbackInfo unusedCi) {
      ReconnectTarget.remember(address, data);
   }
}
