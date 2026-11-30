package net.tgclient.hud.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.client.TgClientCoreClient;
import net.tgclient.hud.appearance.PlayerAppearanceService;
import net.tgclient.hud.modules.impl.render.TgClientSkinsModule;
import net.minecraft.class_310;
import net.minecraft.class_742;
import net.minecraft.class_8685;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin({class_742.class})
public abstract class AbstractClientPlayerMixin {
   @Inject(
      method = {"method_52814"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void tgclient$resolveAppearance(CallbackInfoReturnable<class_8685> callback) {
      if (TgClientSkinsModule.isActive()) {
         class_742 player = (class_742)(Object)this;
         if (player != class_310.method_1551().field_1724 || TgClientCoreClient.canRenderOwnAppearance()) {
            callback.setReturnValue(PlayerAppearanceService.getInstance().resolve((class_8685)callback.getReturnValue(), player.method_5667(), player.method_7334().name()));
         }
      }
   }
}
