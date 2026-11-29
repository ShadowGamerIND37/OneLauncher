package org.tg.tgpolyplus.mixin.compat.lambdynlights;

import net.minecraft.client.Minecraft;
import org.tg.tgpolyplus.api.lobby.LobbyApi;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "dev.lambdaurora.lambdynlights.LambDynLights", remap = false)
public class MixinLambDynLights {
    @Inject(method = "onEndLevelTick", at = @At("HEAD"), cancellable = true, remap = false, require = 0, expect = 0)
    private void tgpolyplus$skipLobbyTick(CallbackInfo ci) {
        if (tgpolyplus$outsideWorld()) ci.cancel();
    }

    @Inject(method = "addLightSource", at = @At("HEAD"), cancellable = true, remap = false, require = 0, expect = 0)
    private void tgpolyplus$skipLobbySource(CallbackInfo ci) {
        if (tgpolyplus$outsideWorld()) ci.cancel();
    }

    @Inject(method = "getDynamicLightLevel", at = @At("HEAD"), cancellable = true, remap = false, require = 0, expect = 0)
    private void tgpolyplus$noLobbyLight(CallbackInfoReturnable<Double> cir) {
        if (tgpolyplus$outsideWorld()) cir.setReturnValue(0.0);
    }

    @Unique
    private static boolean tgpolyplus$outsideWorld() {
        //? if > 1.8.9 {
        return LobbyApi.isRendering() || Minecraft.getInstance().level == null;
        //?} else {
        /*return LobbyApi.isRendering() || Minecraft.getInstance().world == null;
        *///?}
    }
}
