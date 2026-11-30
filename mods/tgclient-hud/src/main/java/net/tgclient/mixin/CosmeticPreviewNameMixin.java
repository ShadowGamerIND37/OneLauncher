package net.tgclient.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.client.gui.CosmeticPreviewPlayer;
import net.minecraft.class_1309;
import net.minecraft.class_922;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin({class_922.class})
public abstract class CosmeticPreviewNameMixin {
   @Inject(
      method = {"method_4055"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void tgclient$previewName(class_1309 entity, double distance, CallbackInfoReturnable<Boolean> callback) {
      if (entity instanceof CosmeticPreviewPlayer) {
         callback.setReturnValue(false);
      }

   }
}
