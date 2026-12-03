package pl.smpessentials.gui;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1799;
import net.minecraft.class_2960;
import net.minecraft.class_327;
import net.minecraft.class_332;
import pl.smpessentials.module.Module;

public class Theme {
   public static final int HUD_TEXT = -1;
   public static final int HUD_BACKGROUND = 1879048192;
   public static final int KEY_IDLE = Integer.MIN_VALUE;
   public static final int KEY_PRESSED = -419430401;
   public static final int BAR_BACKGROUND = Integer.MIN_VALUE;
   public static final int STATE_GOOD = -11141257;
   public static final int STATE_WARN = -11443;
   public static final int STATE_BAD = -43691;
   public static final int STATE_IDLE = -5197648;
   public static final int ACCENT = -11559425;
   public static final int ACCENT_DARK = -13733935;
   public static final int PANEL = -267250407;
   public static final int PANEL_HEADER = -15065306;
   public static final int PANEL_BORDER = -13880515;
   public static final int CARD = -14933463;
   public static final int CARD_HOVER = -14340810;
   public static final int TEXT = -854793;
   public static final int TEXT_DIM = -7497819;
   public static final int SWITCH_OFF = -12959155;
   public static final int EDITOR_DIM = 1342177280;
   public static final int EDITOR_BOX = -1862270977;
   public static final int EDITOR_BOX_HOVER = -11559425;
   public static final int EDITOR_FILL_HOVER = 542088703;
   public static final int EDITOR_GUIDE = 1615830527;
   public static final int EDITOR_SNAP = -43521;
   public static final int EDITOR_LOCKED = -9803158;
   public static final int EDITOR_LOCKED_FILL = -2143272896;
   public static final class_2960 GEAR_SPRITE = class_2960.method_60655("smpessentials", "hud/gear");

   public static void outline(class_332 graphics, int x, int y, int w, int h, int color) {
      graphics.method_25294(x, y, x + w, y + 1, color);
      graphics.method_25294(x, y + h - 1, x + w, y + h, color);
      graphics.method_25294(x, y + 1, x + 1, y + h - 1, color);
      graphics.method_25294(x + w - 1, y + 1, x + w, y + h - 1, color);
   }

   public static void panel(class_332 graphics, int x, int y, int w, int h, int color, int border) {
      graphics.method_25294(x, y, x + w, y + h, color);
      outline(graphics, x, y, w, h, border);
   }

   public static void toggle(class_332 graphics, int x, int y, boolean on, boolean hover) {
      int track = on ? (hover ? -11559425 : -13733935) : (hover ? -11906208 : -12959155);
      graphics.method_25294(x, y + 1, x + 20, y + 9, track);
      graphics.method_25294(x + 1, y, x + 19, y + 10, track);
      int knobX = on ? x + 11 : x + 1;
      graphics.method_25294(knobX, y + 1, knobX + 8, y + 9, -854793);
   }

   public static void button(class_332 graphics, class_327 font, int x, int y, int w, int h, String label, boolean hover) {
      panel(graphics, x, y, w, h, hover ? -14340810 : -14933463, hover ? -11559425 : -13880515);
      Draw.text(graphics, font, label, x + (w - font.method_1727(label)) / 2, y + (h - 8) / 2, -854793, false);
   }

   public static void slider(class_332 graphics, int x, int y, int w, double progress, boolean hover) {
      graphics.method_25294(x, y + 3, x + w, y + 5, -12959155);
      int filled = (int)Math.round((double)w * progress);
      graphics.method_25294(x, y + 3, x + filled, y + 5, hover ? -11559425 : -13733935);
      int knob = x + filled - 2;
      graphics.method_25294(knob, y, knob + 4, y + 8, -854793);
   }

   public static void gear(class_332 graphics, int x, int y, int size, boolean hover) {
      panel(graphics, x, y, size, size, hover ? -266057088 : -535817192, hover ? -11559425 : -13880515);
      int offset = (size - 9) / 2;
      Draw.sprite(graphics, GEAR_SPRITE, x + offset, y + offset, 9, 9, hover ? -1 : -3617323);
   }

   public static void icon(class_332 graphics, Module module, int x, int y) {
      if (module.iconItem != null && module.icon == null) {
         module.icon = new class_1799(module.iconItem);
      }

      if (module.icon != null) {
         Draw.item(graphics, module.icon, x, y);
      } else if (module.iconSprite != null) {
         Draw.sprite(graphics, module.iconSprite, x, y, 16, 16);
      }

      if (module.badge != 0) {
         Draw.stratum(graphics);
         int bx = x + 10;
         int by = y + 9;
         graphics.method_25294(bx - 1, by - 1, bx + 7, by + 8, -15723496);
         if (module.badge == 1) {
            graphics.method_25294(bx + 2, by, bx + 4, by + 7, -854793);
            graphics.method_25294(bx + 1, by + 1, bx + 5, by + 2, -854793);
            graphics.method_25294(bx + 1, by + 5, bx + 5, by + 6, -854793);
            graphics.method_25294(bx, by + 2, bx + 6, by + 3, -854793);
            graphics.method_25294(bx, by + 4, bx + 6, by + 5, -854793);
         } else {
            graphics.method_25294(bx, by + 3, bx + 6, by + 4, -854793);
            graphics.method_25294(bx + 1, by + 2, bx + 2, by + 5, -854793);
            graphics.method_25294(bx + 4, by + 2, bx + 5, by + 5, -854793);
            graphics.method_25294(bx + 2, by + 1, bx + 3, by + 6, -854793);
            graphics.method_25294(bx + 3, by + 1, bx + 4, by + 6, -854793);
         }

      }
   }

   public static String trim(class_327 font, String text, int width) {
      if (font.method_1727(text) <= width) {
         return text;
      } else {
         String var10000 = font.method_27523(text, Math.max(0, width - font.method_1727("...")));
         return var10000 + "...";
      }
   }

   public static List<String> wrap(class_327 font, String text, int width, int maxLines) {
      List<String> lines = new ArrayList();
      StringBuilder line = new StringBuilder();
      String[] words = text.split(" ");

      for(int i = 0; i < words.length; ++i) {
         String candidate = line.isEmpty() ? words[i] : String.valueOf(line) + " " + words[i];
         if (font.method_1727(candidate) > width && !line.isEmpty()) {
            if (lines.size() == maxLines - 1) {
               StringBuilder rest = new StringBuilder(line);

               for(int j = i; j < words.length; ++j) {
                  rest.append(' ').append(words[j]);
               }

               lines.add(trim(font, rest.toString(), width));
               return lines;
            }

            lines.add(line.toString());
            line.setLength(0);
            line.append(words[i]);
         } else {
            line.setLength(0);
            line.append(candidate);
         }
      }

      if (!line.isEmpty()) {
         lines.add(trim(font, line.toString(), width));
      }

      return lines;
   }

   public static boolean inside(double mouseX, double mouseY, int x, int y, int w, int h) {
      return mouseX >= (double)x && mouseX < (double)(x + w) && mouseY >= (double)y && mouseY < (double)(y + h);
   }
}
