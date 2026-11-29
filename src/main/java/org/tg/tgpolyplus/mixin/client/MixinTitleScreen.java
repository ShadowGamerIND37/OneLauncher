package org.tg.tgpolyplus.mixin.client;

//? if > 1.8.9 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.screens.TitleScreen;
import org.tg.tgpolyplus.client.gui.MainMenuReplacement;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(TitleScreen.class)
public class MixinTitleScreen {
    @WrapMethod(method = "init")
    private void tgpolyplus$replaceMainMenu(Operation<Void> original) {
        if (MainMenuReplacement.replacesTitleScreen() && !MainMenuReplacement.alreadyOpen()) {
            MainMenuReplacement.open();
            return;
        }
        original.call();
    }
}
//?} else {
/*import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.platform.GlStateManager;
import org.tg.tgpolyplus.client.gui.MainMenuReplacement;
import org.tg.tgpolyplus.client.gui.VanillaMenuButton;
import org.tg.tgpolyplus.mixin.client.access.ScreenAccessor;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public class MixinTitleScreen {
    @WrapMethod(method = "init")
    private void tgpolyplus$replaceMainMenu(Operation<Void> original) {
        original.call();
        if (Minecraft.getInstance().screen != (Object) this) return;
        if (MainMenuReplacement.replacesTitleScreen() && !MainMenuReplacement.alreadyOpen()) {
            MainMenuReplacement.open();
            return;
        }
        ((ScreenAccessor) this).tgpolyplus$buttons().addAll(VanillaMenuButton.legacyButtons(((Screen) (Object) this).width));
    }

    // argentum skips clearing the default framebuffer, which the panorama blur draws into, clear it manually
    @Inject(method = "drawBackground", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/pipeline/RenderTarget;unbindWrite()V", shift = At.Shift.AFTER))
    private void tgpolyplus$clearDefaultFramebuffer(int mouseX, int mouseY, float tickDelta, CallbackInfo ci) {
        GlStateManager.clear(GL11.GL_DEPTH_BUFFER_BIT);
    }

    @Inject(method = "buttonClicked", at = @At("HEAD"), cancellable = true)
    private void tgpolyplus$openTGPolyPlusMenu(ButtonWidget button, CallbackInfo ci) {
        if (VanillaMenuButton.onLegacyButton(button.id)) ci.cancel();
    }
}
*///?}
