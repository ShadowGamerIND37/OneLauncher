package org.tg.tgpolyplus.mixin.client.pause;

import org.tg.tgpolyplus.client.gui.pausescreen.PauseStage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if > 1.8.9 {
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
//?} else {
/*import java.nio.FloatBuffer;
import net.minecraft.client.render.GameRenderer;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
*///?}

//? if > 1.8.9 && < 26.1 {
/*import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
*///?}

@Mixin(GameRenderer.class)
public class MixinPauseRenderer {
    //? if > 1.8.9 {
    @Unique
    private static final Matrix4f tgpolyplus$bobPose = new Matrix4f();

    @Unique
    private static final Matrix3f tgpolyplus$bobNormal = new Matrix3f();

    @Inject(method = "render", at = @At("HEAD"))
    private void tgpolyplus$stepPauseStage(CallbackInfo ci) {
        PauseStage.frame();
    }

    @Inject(method = {"bobHurt", "bobView"}, at = @At("HEAD"))
    private void tgpolyplus$keepPauseBob(CallbackInfo ci, @Local(argsOnly = true) PoseStack poseStack) {
        tgpolyplus$bobPose.set(poseStack.last().pose());
        tgpolyplus$bobNormal.set(poseStack.last().normal());
    }

    @Inject(method = {"bobHurt", "bobView"}, at = @At("RETURN"))
    private void tgpolyplus$fadePauseBob(CallbackInfo ci, @Local(argsOnly = true) PoseStack poseStack) {
        float keep = PauseStage.bobKeep();
        if (keep >= 1.0F) return;
        PoseStack.Pose last = poseStack.last();
        tgpolyplus$bobPose.lerp(last.pose(), keep, last.pose());
        tgpolyplus$bobNormal.lerp(last.normal(), keep, last.normal());
    }
    //?} else {
    /*@Unique
    private static final FloatBuffer tgpolyplus$bobBefore = BufferUtils.createFloatBuffer(16);

    @Unique
    private static final FloatBuffer tgpolyplus$bobAfter = BufferUtils.createFloatBuffer(16);

    @Inject(method = "render(FJ)V", at = @At("HEAD"))
    private void tgpolyplus$stepPauseStage(float tickDelta, long startTime, CallbackInfo ci) {
        PauseStage.frame();
    }

    @Inject(method = {"applyHurtCam", "applyViewBobbing"}, at = @At("HEAD"))
    private void tgpolyplus$keepPauseBob(float tickDelta, CallbackInfo ci) {
        if (PauseStage.bobKeep() >= 1.0F) return;
        tgpolyplus$bobBefore.clear();
        GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, tgpolyplus$bobBefore);
    }

    @Inject(method = {"applyHurtCam", "applyViewBobbing"}, at = @At("RETURN"))
    private void tgpolyplus$fadePauseBob(float tickDelta, CallbackInfo ci) {
        float keep = PauseStage.bobKeep();
        if (keep >= 1.0F) return;
        tgpolyplus$bobAfter.clear();
        GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, tgpolyplus$bobAfter);
        for (int i = 0; i < 16; i++) {
            float before = tgpolyplus$bobBefore.get(i);
            tgpolyplus$bobAfter.put(i, before + (tgpolyplus$bobAfter.get(i) - before) * keep);
        }
        tgpolyplus$bobAfter.rewind();
        GL11.glLoadMatrix(tgpolyplus$bobAfter);
    }

    @Inject(method = "getFov", at = @At("HEAD"))
    private void tgpolyplus$pauseFovPass(float tickDelta, boolean fovChanged, CallbackInfoReturnable<Float> cir) {
        PauseStage.fovPass(fovChanged);
    }

    @Inject(method = "transformCamera", at = @At("HEAD"), cancellable = true)
    private void tgpolyplus$pauseCamera(float tickDelta, CallbackInfo ci) {
        if (PauseStage.applyLegacyCamera(tickDelta)) ci.cancel();
    }
    *///?}

    //? if > 1.8.9 && < 26.1 {
    /*@Inject(method = "getFov", at = @At("HEAD"))
    private void tgpolyplus$pauseFovPass(Camera camera, float partialTick, boolean useFovSetting, CallbackInfoReturnable<?> cir) {
        PauseStage.fovPass(useFovSetting);
    }
    *///?}
}
