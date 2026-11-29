package org.tg.tgpolyplus.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import org.tg.tgpolyplus.client.gui.MainMenuReplacement;
import org.tg.tgpolyplus.client.gui.pausescreen.PauseRouter;
import org.tg.tgpolyplus.client.gui.pausescreen.PauseStage;
import org.tg.tgpolyplus.client.gui.screens.Routed;
import org.tg.tgpolyplus.client.gui.screens.ScreenRouter;
import org.tg.tgpolyplus.client.gui.screens.settings.SettingsMemory;
import org.tg.tgpolyplus.client.lobby.LobbyScene;
import org.tg.tgpolyplus.mixin.client.access.MinecraftAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

//? if >= 26.2 {
import net.minecraft.client.gui.Gui;
//?}

//? if = 26.2 {
/*import net.minecraft.client.gui.screens.MultiplayerOptionsScreen;
*///?}

//? if < 26.3 {
/*import org.tg.tgpolyplus.client.TGPolyPlusPauseConfig;
import org.tg.tgpolyplus.client.social.SocialOverlay;
import org.tg.tgpolyplus.client.utils.ClientPlatform;
import org.tg.tgpolyplus.privacy.PrivacyConsent;
*///?}

//? if < 26.2 && > 1.8.9 {
/*import net.minecraft.client.gui.screens.ShareToLanScreen;
*///?} elif = 1.8.9 {
/*import net.minecraft.client.gui.screen.menu.world.OpenToLanScreen;
*///?}

//? if >= 26.2 {
@Mixin(Gui.class)
//?} else {
/*@Mixin(Minecraft.class)
*///?}
public class MixinGui {
    //? if > 1.8.9 {
    @WrapMethod(method = "setScreen")
    //?} else {
    /*@WrapMethod(method = "openScreen")
    *///?}
    private void tgpolyplus$replaceScreen(Screen screen, Operation<Void> original) {
        // on 26.3+ the LAN controls live inside World Options, so MixinWorldOptionsScreen handles them instead
        //? if = 26.2 {
        /*if (TGPolyPlusPauseConfig.getReplacePauseLanButton() && PrivacyConsent.allowsOnlineServices() && screen instanceof MultiplayerOptionsScreen) {
            SocialOverlay.INSTANCE.openHostCurrentWorld(ClientPlatform.INSTANCE.currentScreen());
            return;
        }
        *///?} elif < 26.2 && > 1.8.9 {
        /*if (TGPolyPlusPauseConfig.getReplacePauseLanButton() && PrivacyConsent.allowsOnlineServices() && screen instanceof ShareToLanScreen) {
            SocialOverlay.INSTANCE.openHostCurrentWorld(ClientPlatform.INSTANCE.currentScreen());
            return;
        }
        *///?} elif = 1.8.9 {
        /*if (TGPolyPlusPauseConfig.getReplacePauseLanButton() && PrivacyConsent.allowsOnlineServices() && screen instanceof OpenToLanScreen) {
            SocialOverlay.INSTANCE.openHostCurrentWorld(ClientPlatform.INSTANCE.currentScreen());
            return;
        }
        *///?}
        if (screen == null) screen = SettingsMemory.returning();
        screen = PauseRouter.replace(screen);
        PauseStage.onScreen(screen);
        screen = MainMenuReplacement.replaceLists(screen);
        Routed routed = ScreenRouter.route(screen);
        if (routed.getConsumed()) return;
        screen = routed.getScreen();
        if (MainMenuReplacement.enabled() && tgpolyplus$opensTitleScreen(screen)) {
            if (!MainMenuReplacement.alreadyOpen()) {
                original.call(MainMenuReplacement.create());
            }
            return;
        }
        boolean leavingPause = PauseRouter.leaving(screen);
        original.call(screen);
        if (leavingPause) ((MinecraftAccessor) Minecraft.getInstance()).tgpolyplus$setAttackDelay(0);
    }

    @Unique
    private static boolean tgpolyplus$opensTitleScreen(Screen screen) {
        return screen instanceof TitleScreen || (screen == null && !LobbyScene.hasRealPlayer());
    }
}
