package pl.smpessentials.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.class_10799;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_329;
import net.minecraft.class_332;
import net.minecraft.class_746;
import net.minecraft.class_9779;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.smpessentials.feature.AppleSkin;
import pl.smpessentials.feature.AttackIndicator;
import pl.smpessentials.feature.CrosshairAddons;
import pl.smpessentials.feature.HpDisplay;
import pl.smpessentials.feature.LocatorHeads;
import pl.smpessentials.feature.PumpkinBlur;
import pl.smpessentials.feature.Zoom;
import pl.smpessentials.module.Modules;

@Mixin({class_329.class})
public abstract class HudMixin {
   @Shadow
   private int field_2042;
   @Shadow
   private class_2561 field_2018;
   @Shadow
   private class_2561 field_2016;
   @Shadow
   private class_2561 field_2039;

   @Shadow
   public abstract class_327 method_1756();

   @WrapOperation(
      method = {"method_55800"},
      at = {@At(
   value = "INVOKE",
   target = "Lorg/joml/Matrix3x2fStack;translate(FF)Lorg/joml/Matrix3x2f;"
)}
   )
   private Matrix3x2f smpe$moveActionBar(Matrix3x2fStack stack, float x, float y, Operation<Matrix3x2f> original, class_332 graphics, class_9779 deltaTracker) {
      if (!Modules.ACTION_BAR.moved()) {
         return (Matrix3x2f)original.call(new Object[]{stack, x, y});
      } else {
         float scale = (float)Modules.ACTION_BAR.scale;
         int width = graphics.method_51421();
         int height = graphics.method_51443();
         float half = ((float)this.method_1756().method_27525(this.field_2018) / 2.0F + 2.0F) * scale;
         float anchorX = keepInside(Modules.ACTION_BAR.anchorX(width), half, (float)width - half);
         float anchorY = keepInside(Modules.ACTION_BAR.anchorY(height), 6.0F * scale, (float)height - 7.0F * scale);
         Matrix3x2f result = (Matrix3x2f)original.call(new Object[]{stack, anchorX, anchorY});
         stack.scale(scale, scale);
         return result;
      }
   }

   @WrapOperation(
      method = {"method_55801"},
      at = {@At(
   value = "INVOKE",
   target = "Lorg/joml/Matrix3x2fStack;translate(FF)Lorg/joml/Matrix3x2f;"
)}
   )
   private Matrix3x2f smpe$moveTitle(Matrix3x2fStack stack, float x, float y, Operation<Matrix3x2f> original, class_332 graphics, class_9779 deltaTracker) {
      if (!Modules.TITLE.moved()) {
         return (Matrix3x2f)original.call(new Object[]{stack, x, y});
      } else {
         float scale = (float)Modules.TITLE.scale;
         int width = graphics.method_51421();
         int height = graphics.method_51443();
         class_327 font = this.method_1756();
         int titleWidth = this.field_2016 == null ? 0 : font.method_27525(this.field_2016) * 4;
         int subtitleWidth = this.field_2039 == null ? 0 : font.method_27525(this.field_2039) * 2;
         float half = ((float)Math.max(titleWidth, subtitleWidth) / 2.0F + 4.0F) * scale;
         float anchorX = keepInside(Modules.TITLE.anchorX(width), half, (float)width - half);
         float anchorY = keepInside(Modules.TITLE.anchorY(height), 42.0F * scale, (float)height - 30.0F * scale);
         Matrix3x2f result = (Matrix3x2f)original.call(new Object[]{stack, anchorX, anchorY});
         stack.scale(scale, scale);
         return result;
      }
   }

   private static float keepInside(float value, float min, float max) {
      return min > max ? (min + max) / 2.0F : Math.max(min, Math.min(max, value));
   }

   @Inject(
      method = {"method_1736"},
      at = {@At("HEAD")}
   )
   private void smpe$crosshairAddons(class_332 graphics, class_9779 deltaTracker, CallbackInfo ci) {
      AttackIndicator.renderFullness = false;
      CrosshairAddons.render(graphics);
   }

   @WrapOperation(
      method = {"method_1736"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_746;method_7261(F)F"
)}
   )
   private float smpe$crosshairProgress(class_746 player, float partialTick, Operation<Float> original) {
      return AttackIndicator.crosshair((Float)original.call(new Object[]{player, partialTick}));
   }

   @WrapOperation(
      method = {"method_1736"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_1297;method_5805()Z"
)}
   )
   private boolean smpe$noPlus(class_1297 entity, Operation<Boolean> original) {
      return Modules.ATTACK_INDICATOR.enabled ? false : (Boolean)original.call(new Object[]{entity});
   }

   @WrapOperation(
      method = {"method_1736"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_332;method_52706(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/class_2960;IIII)V"
)}
   )
   private void smpe$moveIndicator(class_332 graphics, RenderPipeline pipeline, class_2960 sprite, int x, int y, int width, int height, Operation<Void> original) {
      int moved = sprite.method_12832().contains("crosshair_attack") ? CrosshairAddons.attackIndicatorY(graphics.method_51443(), y) : y;
      original.call(new Object[]{graphics, pipeline, sprite, x, moved, width, height});
   }

   @WrapOperation(
      method = {"method_1736"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_332;method_70846(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/class_2960;IIIIIIII)V"
)}
   )
   private void smpe$moveIndicatorProgress(class_332 graphics, RenderPipeline pipeline, class_2960 sprite, int textureWidth, int textureHeight, int u, int v, int x, int y, int width, int height, Operation<Void> original) {
      int moved = sprite.method_12832().contains("crosshair_attack") ? CrosshairAddons.attackIndicatorY(graphics.method_51443(), y) : y;
      original.call(new Object[]{graphics, pipeline, sprite, textureWidth, textureHeight, u, v, x, moved, width, height});
   }

   @Inject(
      method = {"method_1736"},
      at = {@At("TAIL")}
   )
   private void smpe$fullness(class_332 graphics, class_9779 deltaTracker, CallbackInfo ci) {
      if (AttackIndicator.renderFullness) {
         AttackIndicator.renderFullness = false;
         int y = CrosshairAddons.attackIndicatorY(graphics.method_51443(), graphics.method_51443() / 2 - 7 + 16);
         int x = graphics.method_51421() / 2 - 8;
         graphics.method_52706(class_10799.field_56890, class_2960.method_60656("hud/crosshair_attack_indicator_full"), x, y, 16, 16);
      }
   }

   @WrapOperation(
      method = {"method_1759"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_746;method_7261(F)F"
)}
   )
   private float smpe$hotbarProgress(class_746 player, float partialTick, Operation<Float> original) {
      return AttackIndicator.hotbar((Float)original.call(new Object[]{player, partialTick}));
   }

   @WrapMethod(
      method = {"method_1765"}
   )
   private void smpe$moveEffects(class_332 graphics, class_9779 deltaTracker, Operation<Void> original) {
      Modules.EFFECTS.begin(graphics);

      try {
         original.call(new Object[]{graphics, deltaTracker});
      } finally {
         Modules.EFFECTS.end(graphics);
      }

   }

   @ModifyExpressionValue(
      method = {"method_55798"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_746;method_31550()Z"
)}
   )
   private boolean smpe$spyglassOverlay(boolean original) {
      return original || Zoom.fakeScoping();
   }

   @Inject(
      method = {"method_31977"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void smpe$pumpkinBlur(class_332 graphics, class_2960 texture, float alpha, CallbackInfo ci) {
      if (Modules.PUMPKIN_BLUR.enabled && texture.method_12832().contains("pumpkinblur")) {
         ci.cancel();
         PumpkinBlur.draw(graphics, texture, 0, 0, graphics.method_51421(), graphics.method_51443(), alpha * PumpkinBlur.opacity());
      }
   }

   @Inject(
      method = {"method_58477"},
      at = {@At("HEAD")}
   )
   private void smpe$beforeFood(class_332 graphics, class_1657 player, int top, int right, CallbackInfo ci) {
      AppleSkin.beforeFood(graphics, player, top, right);
   }

   @WrapOperation(
      method = {"method_58477"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_332;method_52706(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/class_2960;IIII)V",
   ordinal = 0
)}
   )
   private void smpe$recordFoodIcon(class_332 graphics, RenderPipeline pipeline, class_2960 sprite, int x, int y, int width, int height, Operation<Void> original) {
      AppleSkin.recordFoodIcon(x, y);
      original.call(new Object[]{graphics, pipeline, sprite, x, y, width, height});
   }

   @Inject(
      method = {"method_58477"},
      at = {@At("TAIL")}
   )
   private void smpe$afterFood(class_332 graphics, class_1657 player, int top, int right, CallbackInfo ci) {
      AppleSkin.afterFood(graphics, player, top, right);
      HpDisplay.render(graphics, player, top, right);
   }

   @Inject(
      method = {"method_37298"},
      at = {@At("TAIL")}
   )
   private void smpe$afterHearts(class_332 graphics, class_1657 player, int left, int bottom, int rowHeight, int regenIndex, float maxHealth, int health, int displayHealth, int absorption, boolean blinking, CallbackInfo ci) {
      AppleSkin.afterHearts(graphics, player, left, bottom, this.field_2042);
   }

   @Inject(
      method = {"method_70840"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void smpe$alwaysShowXp(CallbackInfoReturnable<Boolean> cir) {
      class_310 minecraft = class_310.method_1551();
      if (LocatorHeads.on() && Modules.LOCATOR_ALWAYS_XP.value && minecraft.field_1687 != null && minecraft.method_1560() != null && minecraft.field_1724 != null && !minecraft.field_1724.method_5765()) {
         cir.setReturnValue(true);
      }

   }
}
