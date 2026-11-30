package net.tgclient.client.analytics.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.client.analytics.PartnerTrafficBridge;
import net.minecraft.class_500;
import net.minecraft.class_642;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({class_500.class})
public class PartnerListMixin {
   @Inject(
      method = {"method_2548"},
      at = {@At("HEAD")}
   )
   private void tgclient$partnerClick(class_642 server, CallbackInfo unusedCi) {
      PartnerTrafficBridge.click(server);
   }
}
