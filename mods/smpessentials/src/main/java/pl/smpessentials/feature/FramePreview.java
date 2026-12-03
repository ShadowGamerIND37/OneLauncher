package pl.smpessentials.feature;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import net.minecraft.class_10799;
import net.minecraft.class_12137;
import net.minecraft.class_276;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_6367;
import pl.smpessentials.mixin.GuiGraphicsInvoker;

public class FramePreview {
   public static class_6367 target;
   public static boolean captured;

   public static void capture(class_276 main) {
      captured = false;
      if (Previews.any() && class_310.method_1551().field_1687 != null) {
         int width = main.field_1482;
         int height = main.field_1481;
         if (width > 0 && height > 0) {
            if (target == null) {
               target = new class_6367("smpe_preview", width, height, false);
            } else if (target.field_1482 != width || target.field_1481 != height) {
               target.method_1234(width, height);
            }

            RenderSystem.getDevice().createCommandEncoder().copyTextureToTexture(main.method_30277(), target.method_30277(), 0, 0, 0, 0, 0, width, height);
            captured = true;
         }
      }
   }

   public static void draw(class_332 graphics, int x, int y, int width, int height) {
      if (captured && target != null) {
         class_12137 sampler = RenderSystem.getSamplerCache().method_75294(FilterMode.LINEAR);
         ((GuiGraphicsInvoker)graphics).smpe$blit(class_10799.field_56883, target.method_71639(), sampler, x, y, x + width, y + height, 0.0F, 1.0F, 1.0F, 0.0F, -1);
      }
   }
}
