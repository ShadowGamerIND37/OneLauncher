package net.tgclient.hud.mixin.client;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.render.MotionBlurShaderManager;
import net.minecraft.class_243;
import net.minecraft.class_4184;
import net.minecraft.class_761;
import net.minecraft.class_9779;
import net.minecraft.class_9922;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({class_761.class})
public class LevelRendererMixin {
   @Unique
   private final Matrix4f prevModelView = new Matrix4f();
   @Unique
   private final Matrix4f prevProjection = new Matrix4f();
   @Unique
   private double prevCamX;
   @Unique
   private double prevCamY;
   @Unique
   private double prevCamZ;
   @Unique
   private boolean tgclient$appliedThisFrame = false;

   @Inject(
      method = {"method_22710"},
      at = {@At("HEAD")}
   )
   private void tgclient$onRenderHead(class_9922 resourceAllocator, class_9779 deltaTracker, boolean renderOutline, class_4184 camera, Matrix4f modelViewMatrix, Matrix4f projection, Matrix4f matrix4f3, GpuBufferSlice terrainFog, Vector4f fogColor, boolean shouldRenderSky, CallbackInfo ci) {
      if (!MotionBlurShaderManager.isEnabled()) {
         this.tgclient$appliedThisFrame = false;
      } else {
         this.tgclient$appliedThisFrame = false;
         MotionBlurShaderManager.captureAllocator(resourceAllocator);
         class_243 pos = camera.method_71156();
         double cx = pos.method_10216();
         double cy = pos.method_10214();
         double cz = pos.method_10215();
         float dx = (float)(cx - this.prevCamX);
         float dy = (float)(cy - this.prevCamY);
         float dz = (float)(cz - this.prevCamZ);
         Matrix4f modelView = new Matrix4f(modelViewMatrix);
         Matrix4f proj = new Matrix4f(projection);
         MotionBlurShaderManager.setFrameMotionBlur(modelView, this.prevModelView, proj, this.prevProjection, dx, dy, dz);
         this.prevModelView.set(modelView);
         this.prevProjection.set(proj);
         this.prevCamX = cx;
         this.prevCamY = cy;
         this.prevCamZ = cz;
      }
   }

   @Inject(
      method = {"method_62214"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_11684;method_73002()V"
)}
   )
   private void tgclient$beforeRenderEntities(CallbackInfo ci) {
      if (!this.tgclient$appliedThisFrame && MotionBlurShaderManager.shouldExcludeEntities()) {
         this.tgclient$appliedThisFrame = true;
         MotionBlurShaderManager.applyMotionBlur();
      }

   }

   @Inject(
      method = {"method_22710"},
      at = {@At("TAIL")}
   )
   private void tgclient$onRenderLevelTail(class_9922 resourceAllocator, class_9779 deltaTracker, boolean renderOutline, class_4184 camera, Matrix4f modelViewMatrix, Matrix4f projection, Matrix4f matrix4f3, GpuBufferSlice terrainFog, Vector4f fogColor, boolean shouldRenderSky, CallbackInfo ci) {
      if (!this.tgclient$appliedThisFrame) {
         this.tgclient$appliedThisFrame = true;
         MotionBlurShaderManager.applyMotionBlur();
      }

   }
}
