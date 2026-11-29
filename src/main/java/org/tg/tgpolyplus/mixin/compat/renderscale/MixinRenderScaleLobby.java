package org.tg.tgpolyplus.mixin.compat.renderscale;

//? if >= 1.21.4 {
import org.tg.tgpolyplus.client.lobby.LobbyScene;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "dev.zelo.renderscale.RenderScale", remap = false)
public abstract class MixinRenderScaleLobby {
    @Unique private boolean tgpolyplus$lobbyNative;
    @Unique private boolean tgpolyplus$targetReady;
    @Unique private boolean tgpolyplus$skippedScale;

    @Shadow public abstract void resizeRenderTarget();

    @Inject(method = "getRenderScaleFactor", at = @At("HEAD"), cancellable = true, require = 0)
    private void tgpolyplus$nativeLobby(CallbackInfoReturnable<Double> cir) {
        if (LobbyScene.showing()) cir.setReturnValue(1.0);
    }

    @Inject(method = "setShouldScale", at = @At("HEAD"), cancellable = true, require = 0)
    private void tgpolyplus$keepLobbyTarget(boolean shouldScale, CallbackInfo ci) {
        if (shouldScale) {
            tgpolyplus$skippedScale = tgpolyplus$targetReady && LobbyScene.showing();
            tgpolyplus$targetReady = true;
            if (tgpolyplus$skippedScale) ci.cancel();
        } else if (tgpolyplus$skippedScale) {
            tgpolyplus$skippedScale = false;
            ci.cancel();
        }
    }

    @Inject(method = "updateDynamicScale", at = @At("RETURN"), require = 0)
    private void tgpolyplus$resizeForLobby(CallbackInfo ci) {
        boolean lobby = LobbyScene.showing();
        if (lobby == tgpolyplus$lobbyNative) return;
        tgpolyplus$lobbyNative = lobby;
        resizeRenderTarget();
    }
}
//?}
