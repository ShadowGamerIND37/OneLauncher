package org.tg.tgpolyplus.mixin.client.lobby;

//? if > 1.8.9 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.packs.resources.ReloadInstance;
import org.tg.tgpolyplus.client.lobby.LobbyScene;
import org.tg.tgpolyplus.client.lobby.StartupOverlay;
import org.tg.tgpolyplus.client.utils.ClientPlatform;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >= 26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}

import java.util.Optional;
import java.util.function.Consumer;

@Mixin(value = LoadingOverlay.class, priority = 1500)
public class MixinLoadingOverlay {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Shadow
    @Final
    private ReloadInstance reload;

    @Shadow
    @Final
    private boolean fadeIn;

    @Shadow
    private long fadeOutStart;

    @Shadow
    @Final
    private Consumer<Optional<Throwable>> onFinish;

    @Unique
    private boolean tgpolyplus$branded;

    @Unique
    private StartupOverlay.ReloadState tgpolyplus$reloadState;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void tgpolyplus$claimInitialLoad(CallbackInfo ci) {
        LobbyScene.noteReload(reload::isDone);
        tgpolyplus$branded = StartupOverlay.begin(fadeIn, minecraft.isGameLoadFinished());
        if (!tgpolyplus$branded && StartupOverlay.ownsReload(fadeIn)) tgpolyplus$reloadState = new StartupOverlay.ReloadState();
    }

    //? if >= 26.1 {
    @WrapMethod(method = "extractRenderState")
    private void tgpolyplus$drawReload(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partial, Operation<Void> original) {
    //?} else {
    /*@WrapMethod(method = "render")
    private void tgpolyplus$drawReload(GuiGraphics graphics, int mouseX, int mouseY, float partial, Operation<Void> original) {
    *///?}
        if (tgpolyplus$reloadState == null) {
            original.call(graphics, mouseX, mouseY, partial);
            return;
        }
        tgpolyplus$finishReload(graphics.guiWidth(), graphics.guiHeight());
        if (StartupOverlay.reloadFrame(minecraft, graphics, partial, tgpolyplus$reloadState, reload.getActualProgress(), fadeOutStart > -1L)) {
            tgpolyplus$close();
        }
    }

    //? if >= 26.1 {
    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private void tgpolyplus$drawStartup(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partial, CallbackInfo ci) {
    //?} else {
    /*@Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void tgpolyplus$drawStartup(GuiGraphics graphics, int mouseX, int mouseY, float partial, CallbackInfo ci) {
    *///?}
        if (!tgpolyplus$branded) return;
        //? if >= 26.1 {
        boolean tgpolyplus$visible = graphics.getClass() == GuiGraphicsExtractor.class;
        //?} else {
        /*boolean tgpolyplus$visible = graphics.getClass() == GuiGraphics.class;
        *///?}
        if (!tgpolyplus$visible) {
            tgpolyplus$branded = false;
            StartupOverlay.abandon(reload.done());
            return;
        }
        ci.cancel();
        //? if < 1.21.10
        /*tgpolyplus$finishReload(graphics.guiWidth(), graphics.guiHeight());*/
        StartupOverlay.frame(minecraft, graphics, partial, reload.getActualProgress(), fadeOutStart > -1L);
    }

    @Unique
    private void tgpolyplus$finishReload(int width, int height) {
        if (fadeOutStart != -1L || !reload.isDone()) return;
        try {
            reload.checkExceptions();
            onFinish.accept(Optional.empty());
        } catch (Throwable error) {
            onFinish.accept(Optional.of(error));
        }
        fadeOutStart = System.currentTimeMillis();
        Screen screen = ClientPlatform.INSTANCE.currentScreen();
        if (screen == null) return;
        //? if >= 1.21.11 {
        screen.init(width, height);
        //?} else {
        /*screen.init(minecraft, width, height);
        *///?}
    }

    @Unique
    private void tgpolyplus$close() {
        //? if >= 26.2 {
        if (minecraft.gui.overlay() == (Object) this) minecraft.gui.setOverlay(null);
        //?} else {
        /*if (minecraft.getOverlay() == (Object) this) minecraft.setOverlay(null);
        *///?}
    }
}
//?}
