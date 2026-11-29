package org.tg.tgpolyplus.mixin.client;

//? if >= 26.1 {
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import org.tg.tgpolyplus.client.gui.screens.ScreenShell;
import org.tg.tgpolyplus.client.gui.screens.ShellScreen;
import org.tg.tgpolyplus.client.gui.screens.connection.TerrainCard;
import org.tg.tgpolyplus.client.lobby.LobbyScene;
import org.tg.tgpolyplus.client.utils.ClientPlatform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class MixinGameRendererShellScene {
    @Inject(method = "extract", at = @At("RETURN"))
    private void tgpolyplus$extractLobbyBehindShell(DeltaTracker deltaTracker, boolean advanceGameTime, CallbackInfo ci) {
        Screen screen = ClientPlatform.INSTANCE.currentScreen();
        TerrainCard.sweep(screen);
        if (advanceGameTime) return;
        if (screen instanceof ShellScreen shellScreen && shellScreen.getShell() == ScreenShell.Lobby) {
            LobbyScene.onExtractEnd((GameRenderer) (Object) this, deltaTracker);
        }
    }
}
//?} elif = 1.8.9 {
/*import net.minecraft.client.render.GameRenderer;
import org.tg.tgpolyplus.client.gui.screens.connection.TerrainCard;
import org.tg.tgpolyplus.client.utils.ClientPlatform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class MixinGameRendererShellScene {
    @Inject(method = "render(FJ)V", at = @At("HEAD"))
    private void tgpolyplus$sweepTerrainCard(float tickDelta, long startTime, CallbackInfo ci) {
        TerrainCard.sweep(ClientPlatform.INSTANCE.currentScreen());
    }
}
*///?} else {
/*import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import org.tg.tgpolyplus.client.gui.screens.connection.TerrainCard;
import org.tg.tgpolyplus.client.utils.ClientPlatform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class MixinGameRendererShellScene {
    @Inject(method = "render", at = @At("HEAD"))
    private void tgpolyplus$sweepTerrainCard(DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo ci) {
        TerrainCard.sweep(ClientPlatform.INSTANCE.currentScreen());
    }
}
*///?}
