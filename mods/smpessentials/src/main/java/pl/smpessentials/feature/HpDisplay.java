package pl.smpessentials.feature;

import net.minecraft.class_124;
import net.minecraft.class_1657;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_3486;
import pl.smpessentials.gui.Draw;
import pl.smpessentials.module.Modules;

public class HpDisplay {
   public static void render(class_332 graphics, class_1657 player, int top, int right) {
      if (Modules.HP_DISPLAY.enabled) {
         int y = top - 10;
         if (player.method_5777(class_3486.field_15517) || player.method_5669() < player.method_5748()) {
            y -= 10;
         }

         float extra = player.method_6067();
         int total = (int)Math.ceil((double)(player.method_6032() + extra));
         class_124 color = extra > 0.0F ? class_124.field_1065 : class_124.field_1079;
         class_2561 text = class_2561.method_43470(Integer.toString(total)).method_27692(color);
         class_327 font = class_310.method_1551().field_1772;
         Draw.text(graphics, font, (class_2561)text, right - 81 + (81 - font.method_27525(text)) / 2, y, -1, true);
      }
   }
}
