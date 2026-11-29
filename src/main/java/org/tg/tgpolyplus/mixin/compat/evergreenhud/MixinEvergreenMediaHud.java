package org.tg.tgpolyplus.mixin.compat.evergreenhud;

import org.tg.tgpolyplus.client.gui.MainMenuReplacement;
import org.tg.tgpolyplus.client.lobby.LobbyScene;
import org.tg.tgpolyplus.client.utils.ClientPlatform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "org.polyfrost.evergreenhud.client.hud.media.MediaHud", remap = false)
public class MixinEvergreenMediaHud {
    @Inject(method = "click", at = @At("HEAD"), cancellable = true, require = 0)
    private void tgpolyplus$ignoreClicksBehindMenu(CallbackInfo ci) {
        if (LobbyScene.showing() || MainMenuReplacement.isMenu(ClientPlatform.INSTANCE.currentScreen())) ci.cancel();
    }
}
