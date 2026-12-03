package pl.smpessentials.feature;

import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import pl.smpessentials.gui.Draw;
import pl.smpessentials.module.Modules;

public class PumpkinBlur {
   public static void draw(class_332 graphics, class_2960 texture, int x, int y, int width, int height, float alpha) {
      int value = class_3532.method_15340(Math.round(alpha * 255.0F), 0, 255);
      if (value != 0) {
         Draw.blit(graphics, texture, x, y, 0.0F, 0.0F, width, height, width, height, value << 24 | 16777215);
      }
   }

   public static float opacity() {
      return (float)(Modules.PUMPKIN_BLUR_OPACITY.value / (double)100.0F);
   }

   public static void preview(class_332 graphics, int x, int y, int width, int height) {
      class_2960 texture = class_2960.method_60656("textures/misc/pumpkinblur.png");
      draw(graphics, texture, x, y, width, height, Modules.PUMPKIN_BLUR.enabled ? opacity() : 1.0F);
   }
}
