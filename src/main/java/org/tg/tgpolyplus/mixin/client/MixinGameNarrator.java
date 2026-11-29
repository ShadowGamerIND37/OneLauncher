package org.tg.tgpolyplus.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.text2speech.Narrator;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.NarratorStatus;
import net.minecraft.client.Options;
import net.minecraft.sounds.SoundSource;
import org.tg.tgpolyplus.client.TGPolyPlusConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameNarrator.class)
public class MixinGameNarrator {
    @Unique
    private static final Logger TGPOLYPLUS_LOGGER = LoggerFactory.getLogger("tgpolyplus/narrator");

    @Shadow
    @Final
    private Narrator narrator;

    @Unique
    private static boolean tgpolyplus$isMuted() {
        if (!TGPolyPlusConfig.getDisableNarratorWhileMuted()) return false;
        Options options = Minecraft.getInstance().options;
        return options != null
            && (options.getSoundSourceVolume(SoundSource.MASTER) <= 0f || options.getSoundSourceVolume(SoundSource.VOICE) <= 0f);
    }

    @ModifyReturnValue(method = "getStatus", at = @At("RETURN"))
    private NarratorStatus tgpolyplus$offWhileMuted(NarratorStatus original) {
        return tgpolyplus$isMuted() ? NarratorStatus.OFF : original;
    }

    @ModifyReturnValue(method = "isActive", at = @At("RETURN"))
    private boolean tgpolyplus$inactiveWhileMuted(boolean original) {
        return original && !tgpolyplus$isMuted();
    }

    @Inject(method = "checkStatus", at = @At("HEAD"), cancellable = true)
    private void tgpolyplus$skipNarratorFailureDialog(boolean requiredActive, CallbackInfo ci) {
        if (requiredActive && !narrator.active()) {
            TGPOLYPLUS_LOGGER.warn("Text-to-speech library failed to initialize; narrator is unavailable");
        }
        ci.cancel();
    }
}
