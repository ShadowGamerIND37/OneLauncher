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
      long now = System.nanoTime();
      drawBackground(graphics, screenW, screenH, opacity, now);
      int width = Math.max(30, Math.min(screenW * 3 / 10, screenH * 3 / 4));
      int height = Math.max(1, Math.round((float)width * 161.0F / 510.0F));
      int x = (screenW - width) / 2;
      int y = screenH / 2 - height - Math.max(10, height / 5);
      drawSoftGlow(graphics, x, y, width, height, Math.max(24, width / 7), opacity, 5150719);
      graphics.method_25293(class_10799.field_56883, TGCLIENT_LOGO, x, y, 0.0F, 0.0F, width, height, 510, 161, 510, 161, (opacity << 24) | 16777215);
      int barY = y + height + Math.max(14, width / 8);
      int barHeight = Math.max(4, width / 38);
      float progress = this.tgclient$progress.update(this.field_17767.method_18229(), this.field_17767.method_18787(), now);
      drawSoftGlow(graphics, x, barY, width, barHeight, Math.max(12, barHeight * 4), opacity, 5150719);
      LoadingBar.draw((px, py, color) -> graphics.method_25294(px, py, px + 1, py + 1, color), x, barY, width, barHeight, progress, opacity, -14472906, -11633665, -7713281);
      int fillX = x + Math.round((float)width * Math.max(0.0F, Math.min(1.0F, progress)));
      if (progress > 0.003F && fillX > x && fillX < x + width) {
         fillRounded(graphics, fillX - 2, barY - 2, 4, barHeight + 4, 2, (Math.round((float)opacity * 0.9F) << 24) | 12500479);
      }

      drawStatusText(graphics, x, barY + barHeight + Math.max(10, width / 36), width, progress, opacity);
      drawVignette(graphics, screenW, screenH, opacity);
      ci.cancel();
   }

   private static void drawBackground(class_332 graphics, int screenW, int screenH, int opacity, long now) {
      int top = 922664;
      int bot = 1845065;
      for(int yy = 0; yy < screenH; yy += 2) {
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
         graphics.method_25294(0, yy, screenW, yy + 2, (opacity << 24) | r << 16 | g << 8 | b);
      }

      double t = (double)now / 1.0E9;
      int reach = Math.max(120, Math.min(screenW, screenH) / 2);
      int cx1 = (int)((double)screenW * (0.5 + 0.28 * Math.sin(t * 0.21)));
      int cy1 = (int)((double)screenH * (0.32 + 0.10 * Math.cos(t * 0.17)));
      drawRadialGlow(graphics, cx1, cy1, reach, Math.round((float)opacity * 0.24F), 5150719);
      int cx2 = (int)((double)screenW * (0.5 + 0.28 * Math.sin(t * 0.13 + 2.1)));
      int cy2 = (int)((double)screenH * (0.72 + 0.10 * Math.sin(t * 0.19 + 1.2)));
      drawRadialGlow(graphics, cx2, cy2, reach, Math.round((float)opacity * 0.20F), 9067519);
   }

   private static void drawRadialGlow(class_332 g, int cx, int cy, int reach, int maxAlpha, int rgb) {
      if (maxAlpha <= 0) {
         return;
      }

      for(int dy = -reach; dy <= reach; dy += 2) {
         double half = Math.sqrt((double)(reach * reach - dy * dy));
         float fade = 1.0F - (float)Math.abs(dy) / (float)reach;
         int alpha = Math.round((float)maxAlpha * fade * fade);
         if (alpha > 0) {
            g.method_25294(cx - (int)half, cy + dy, (int)(half * 2.0), 2, (alpha << 24) | rgb);
         }
      }

   }

   private static void drawSoftGlow(class_332 g, int x, int y, int w, int h, int reach, int opacity, int rgb) {
      int layers = 10;
      for(int i = 0; i < layers; ++i) {
         float t = (float)(i + 1) / (float)layers;
         int inset = Math.round((float)reach * (1.0F - t));
         int alpha = Math.round((float)opacity * t * t / 6.0F);
         if (alpha > 0) {
            fillRounded(g, x - inset, y - inset, w + inset * 2, h + inset * 2, Math.min(24, reach), (alpha << 24) | rgb);
         }
      }

   }

   private static void drawVignette(class_332 g, int w, int h, int opacity) {
      int steps = 7;
      int band = 14;
      for(int i = 0; i < steps; ++i) {
         int alpha = Math.round((float)opacity * 0.22F * (1.0F - (float)i / (float)steps));
         if (alpha <= 0) {
            break;
         }

         int color = alpha << 24;
         g.method_25294(0, i * band, w, band, color);
         g.method_25294(0, h - (i + 1) * band, w, band, color);
         g.method_25294(i * band, 0, band, h, color);
         g.method_25294(w - (i + 1) * band, 0, band, h, color);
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
         float pct = Math.max(0.0F, Math.min(1.0F, progress)) * 100.0F;
         String label = String.format(java.util.Locale.ROOT, "Loading\u2026 %.0f%%", (double)pct);
         int tw = font.method_1727(label);
         int color = (Math.round((float)opacity * 0.62F) << 24) | 10147496;
         graphics.method_51433(font, label, x + (width - tw) / 2, y, color, false);
      }
   }
}
