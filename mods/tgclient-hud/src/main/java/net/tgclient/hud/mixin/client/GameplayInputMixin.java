package net.tgclient.hud.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.core.GameplayInput;
import net.minecraft.class_310;
import net.minecraft.class_437;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({class_310.class})
public class GameplayInputMixin {
   @Inject(
      method = {"method_1507"},
      at = {@At("HEAD")}
   )
   private void screenChanged(class_437 screen, CallbackInfo ci) {
      GameplayInput.suspend();
   }
}
