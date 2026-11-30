package net.tgclient.hud.mixin.client;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.function.IntSupplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.input.LoadingProgress;
import net.tgclient.hud.layout.LoadingBar;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_1060;
import net.minecraft.class_10799;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_4011;
import net.minecraft.class_425;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({class_425.class})
public class LoadingOverlayMixin {
   @Shadow
   @Final
   @Mutable
   private static IntSupplier field_25041;
   @Shadow
   @Final
   private class_4011 field_17767;
   @Unique
   private static final class_2960 TGCLIENT_LOGO = class_2960.method_60655("tgclient-hud", "loading-logo");
   @Unique
   private final LoadingProgress tgclient$progress = new LoadingProgress();

   @Inject(
      method = {"<clinit>"},
      at = {@At("TAIL")}
   )
   private static void tgclient$black(CallbackInfo ci) {
      field_25041 = () -> -16777216;
   }

   @Inject(
      method = {"method_18819"},
      at = {@At("TAIL")}
   )
   private static void tgclient$loadLogo(class_1060 textures, CallbackInfo ci) {
      try {
         InputStream stream = LoadingOverlayMixin.class.getResourceAsStream("/assets/tgclient-hud/textures/gui/title-tgclient-logo.png");

         try {
            if (stream == null) {
               throw new IOException("Missing TgClient loading logo");
            }

            textures.method_4616(TGCLIENT_LOGO, new class_1043(() -> "TgClient loading logo", class_1011.method_4309(stream)));
         } catch (Throwable var6) {
            if (stream != null) {
               try {
                  stream.close();
               } catch (Throwable var5) {
                  var6.addSuppressed(var5);
               }
            }

            throw var6;
         }

         if (stream != null) {
            stream.close();
         }

      } catch (IOException exception) {
         throw new UncheckedIOException(exception);
      }
   }

   @Redirect(
      method = {"method_25394"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_332;method_25293(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/class_2960;IIFFIIIIIII)V"
)
   )
   private void tgclient$omitVanillaLogo(class_332 graphics, RenderPipeline pipeline, class_2960 texture, int x, int y, float u, float v, int width, int height, int regionWidth, int regionHeight, int textureWidth, int textureHeight, int color) {
   }

   @Inject(
      method = {"method_18103"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void tgclient$draw(class_332 graphics, int left, int top, int right, int bottom, float alpha, CallbackInfo ci) {
      int screenW = graphics.method_51421();
      int screenH = graphics.method_51443();
      int opacity = Math.max(0, Math.min(255, Math.round(alpha * 255.0F)));
      drawBackgroundGradient(graphics, screenW, screenH, opacity);
      int width = Math.max(30, Math.min(screenW * 3 / 10, screenH * 3 / 4));
      int height = Math.max(1, Math.round((float)width * 161.0F / 510.0F));
      int x = (screenW - width) / 2;
      int y = screenH / 2 - height * 3 / 4;
      drawSoftGlow(graphics, x, y, width, height, Math.max(24, width / 8), opacity, 5150719);
      graphics.method_25293(class_10799.field_56883, TGCLIENT_LOGO, x, y, 0.0F, 0.0F, width, height, 510, 161, 510, 161, (opacity << 24) | 16777215);
      int barY = y + height + Math.max(8, width / 9);
      int barHeight = Math.max(3, width / 42);
      float progress = this.tgclient$progress.update(this.field_17767.method_18229(), this.field_17767.method_18787(), System.nanoTime());
      drawSoftGlow(graphics, x, barY, width, barHeight, Math.max(10, barHeight * 3), opacity, 5150719);
      LoadingBar.draw((px, py, color) -> graphics.method_25294(px, py, px + 1, py + 1, color), x, barY, width, barHeight, progress, opacity, -14472906, -11633665, -7713281);
      drawStatusText(graphics, x, barY + barHeight + Math.max(6, width / 40), width, progress, opacity);
      ci.cancel();
   }

   private static void drawSoftGlow(class_332 g, int x, int y, int w, int h, int reach, int opacity, int rgb) {
      int layers = 10;
      for(int i = 0; i < layers; ++i) {
         float t = (float)(i + 1) / (float)layers;
         int inset = Math.round((float)reach * (1.0F - t));
         int alpha = Math.round((float)opacity * t * t / 9.0F);
         if (alpha <= 0) {
            continue;
         }

         fillRounded(g, x - inset, y - inset, w + inset * 2, h + inset * 2, Math.min(24, reach), (alpha << 24) | rgb);
      }

   }

   private static void drawBackgroundGradient(class_332 graphics, int screenW, int screenH, int opacity) {
      int top = 724764;
      int bot = 1383734;
      for(int yy = 0; yy < screenH; ++yy) {
         float t = screenH <= 1 ? 1.0F : (float)yy / (float)(screenH - 1);
         int tr = top >> 16 & 255;
         int tg = top >> 8 & 255;
         int tb = top & 255;
         int br = bot >> 16 & 255;
         int bg = bot >> 8 & 255;
         int bb = bot & 255;
         int r = Math.round((float)tr + ((float)br - (float)tr) * t);
         int g = Math.round((float)tg + ((float)bg - (float)tg) * t);
         int b = Math.round((float)tb + ((float)bb - (float)tb) * t);
         graphics.method_25294(0, yy, screenW, yy + 1, (opacity << 24) | r << 16 | g << 8 | b);
      }

   }

   private static void fillRounded(class_332 g, int x, int y, int w, int h, int r, int color) {
      if (r <= 0 || h < r * 2) {
         g.method_25294(x, y, x + w, y + h, color);
      } else {
         for(int i = 0; i < r; ++i) {
            int d = r - i;
            int inset = Math.max(0, r - (int)Math.ceil(Math.sqrt((double)(r * r - d * d))));
            g.method_25294(x + inset, y + i, x + w - inset, y + i + 1, color);
            g.method_25294(x + inset, y + h - 1 - i, x + w - inset, y + h - i, color);
         }

         g.method_25294(x, y + r, x + w, y + h - r, color);
      }
   }

   private static void drawStatusText(class_332 graphics, int x, int y, int width, float progress, int opacity) {
      class_327 font = class_310.method_1551().field_1772;
      if (font != null) {
         String label = String.format(java.util.Locale.ROOT, "Loading\u2026 %.0f%%", (double)Math.max(0.0F, Math.min(1.0F, progress)) * 100.0F);
         int tw = font.method_1727(label);
         int color = (Math.round((float)opacity * 0.55F) << 24) | 9081768;
         graphics.method_51433(font, label, x + (width - tw) / 2, y, color, false);
      }
   }
}
