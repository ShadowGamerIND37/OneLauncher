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
      int width = Math.max(30, Math.min(graphics.method_51421() * 3 / 10, graphics.method_51443() * 3 / 4));
      int height = Math.max(1, Math.round((float)width * 161.0F / 510.0F));
      int x = (graphics.method_51421() - width) / 2;
      int y = graphics.method_51443() / 2 - height * 3 / 4;
      int opacity = Math.max(0, Math.min(255, Math.round(alpha * 255.0F))) << 24;
      graphics.method_25293(class_10799.field_56883, TGCLIENT_LOGO, x, y, 0.0F, 0.0F, width, height, 510, 161, 510, 161, opacity | 16777215);
      int barY = y + height + Math.max(8, width / 9);
      int barHeight = Math.max(2, width / 42);
      float progress = this.tgclient$progress.update(this.field_17767.method_18229(), this.field_17767.method_18787(), System.nanoTime());
      LoadingBar.draw((px, py, color) -> graphics.method_25294(px, py, px + 1, py + 1, color), x, barY, width, barHeight, progress, opacity >>> 24);
      ci.cancel();
   }
}
