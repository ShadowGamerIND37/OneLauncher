package org.tg.tgpolyplus.mixin.client;

//? if = 1.8.9 {
/*import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.menu.options.ControlsOptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.options.GameOptions;
import org.tg.tgpolyplus.client.features.PylonRawInput;
import org.tg.tgpolyplus.client.features.SensitivityConverter;
import org.tg.tgpolyplus.client.gui.SensitivityConverterScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ControlsOptionsScreen.class)
public abstract class MixinControlsOptionsScreen extends Screen {
    @Unique
    private static final int tgpolyplus$CONVERT_BUTTON = 8675310;

    @Shadow
    private GameOptions options;

    @Inject(method = "init", at = @At("RETURN"))
    private void tgpolyplus$addConvertButton(CallbackInfo ci) {
        if (PylonRawInput.isAvailable()) {
            this.buttons.add(new ButtonWidget(tgpolyplus$CONVERT_BUTTON, this.width / 2 + 5, 18 + 24, 150, 20, tgpolyplus$rawInputLabel()));
            return;
        }
        if (!SensitivityConverter.INSTANCE.isWindows()) return;
        this.buttons.add(new ButtonWidget(tgpolyplus$CONVERT_BUTTON, this.width / 2 + 5, 18 + 24, 150, 20, "Convert Sensitivity..."));
    }

    @Inject(method = "buttonClicked", at = @At("HEAD"), cancellable = true)
    private void tgpolyplus$openConverter(ButtonWidget button, CallbackInfo ci) {
        if (button.id != tgpolyplus$CONVERT_BUTTON) return;
        ci.cancel();

        if (PylonRawInput.isAvailable()) {
            PylonRawInput.setEnabled(!PylonRawInput.getEnabled());
            button.message = tgpolyplus$rawInputLabel();
            return;
        }
        this.minecraft.openScreen(new SensitivityConverterScreen(this, this.options));
    }

    @Unique
    private static String tgpolyplus$rawInputLabel() {
        return "Raw Input: " + (PylonRawInput.getEnabled() ? "ON" : "OFF");
    }
}
*///?}
