package pl.smpessentials.gui;

import java.awt.Color;
import java.util.List;
import java.util.Locale;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_342;
import net.minecraft.class_3532;
import pl.smpessentials.module.Setting;

public class ColorPicker {
   public static final class_2960 WHEEL = class_2960.method_60655("smpessentials", "color_wheel");
   public static final int WIDTH = 232;
   public static final int HEIGHT = 140;
   public static final int WHEEL_SIZE = 100;
   public static boolean wheelReady;
   public final Setting.ColorSetting color;
   public final class_342 hex;
   public final class_342 red;
   public final class_342 green;
   public final class_342 blue;
   public final List<class_342> boxes;
   public int x;
   public int y;
   public int dragging;
   public boolean updating;

   public ColorPicker(Setting.ColorSetting color, class_327 font, int screenWidth, int screenHeight) {
      this.color = color;
      this.x = (screenWidth - 232) / 2;
      this.y = (screenHeight - 140) / 2;
      int fieldX = this.x + 156;
      this.hex = new class_342(font, fieldX, this.y + 48, 68, 14, class_2561.method_43470("Hex"));
      this.red = new class_342(font, fieldX + 14, this.y + 72, 36, 14, class_2561.method_43470("Red"));
      this.green = new class_342(font, fieldX + 14, this.y + 90, 36, 14, class_2561.method_43470("Green"));
      this.blue = new class_342(font, fieldX + 14, this.y + 108, 36, 14, class_2561.method_43470("Blue"));
      this.hex.method_1880(9);
      this.red.method_1880(3);
      this.green.method_1880(3);
      this.blue.method_1880(3);
      this.boxes = List.of(this.hex, this.red, this.green, this.blue);
      this.refreshFields();
      this.hex.method_1863(this::onHex);
      this.red.method_1863((text) -> this.onChannel());
      this.green.method_1863((text) -> this.onChannel());
      this.blue.method_1863((text) -> this.onChannel());
   }

   public static void ensureWheel() {
      if (!wheelReady) {
         int size = 128;
         class_1011 image = new class_1011(size, size, false);
         double center = (double)(size - 1) / (double)2.0F;

         for(int py = 0; py < size; ++py) {
            for(int px = 0; px < size; ++px) {
               double dx = ((double)px - center) / center;
               double dy = ((double)py - center) / center;
               double distance = Math.sqrt(dx * dx + dy * dy);
               if (distance > (double)1.0F + (double)1.0F / center) {
                  image.method_61941(px, py, 0);
               } else {
                  float hue = (float)((Math.atan2(dy, dx) / (Math.PI * 2D) + (double)1.0F) % (double)1.0F);
                  float saturation = (float)Math.min((double)1.0F, distance);
                  int rgb = Color.HSBtoRGB(hue, saturation, 1.0F) & 16777215;
                  double edge = class_3532.method_15350(((double)1.0F + (double)1.0F / center - distance) * center, (double)0.0F, (double)1.0F);
                  image.method_61941(px, py, (int)Math.round(edge * (double)255.0F) << 24 | rgb);
               }
            }
         }

         class_310.method_1551().method_1531().method_4616(WHEEL, new class_1043(() -> "smpessentials color wheel", image));
         wheelReady = true;
      }
   }

   public int rgb() {
      return this.color.argb() & 16777215;
   }

   public void refreshFields() {
      this.updating = true;
      int argb = this.color.argb();
      this.hex.method_1852(String.format(Locale.ROOT, "#%08X", argb));
      this.red.method_1852(Integer.toString(argb >> 16 & 255));
      this.green.method_1852(Integer.toString(argb >> 8 & 255));
      this.blue.method_1852(Integer.toString(argb & 255));
      this.updating = false;
   }

   public void onHex(String text) {
      if (!this.updating) {
         String clean = text.replace("#", "").trim();
         if (clean.length() == 6 || clean.length() == 8) {
            try {
               long value = Long.parseLong(clean, 16);
               int argb = clean.length() == 6 ? Math.round(this.color.alpha * 255.0F) << 24 | (int)value : (int)value;
               this.color.set(argb);
               this.updating = true;
               int now = this.color.argb();
               this.red.method_1852(Integer.toString(now >> 16 & 255));
               this.green.method_1852(Integer.toString(now >> 8 & 255));
               this.blue.method_1852(Integer.toString(now & 255));
               this.updating = false;
            } catch (NumberFormatException var7) {
            }

         }
      }
   }

   public void onChannel() {
      if (!this.updating) {
         try {
            int r = class_3532.method_15340(Integer.parseInt(this.red.method_1882().trim()), 0, 255);
            int g = class_3532.method_15340(Integer.parseInt(this.green.method_1882().trim()), 0, 255);
            int b = class_3532.method_15340(Integer.parseInt(this.blue.method_1882().trim()), 0, 255);
            this.color.set(Math.round(this.color.alpha * 255.0F) << 24 | r << 16 | g << 8 | b);
            this.updating = true;
            this.hex.method_1852(String.format(Locale.ROOT, "#%08X", this.color.argb()));
            this.updating = false;
         } catch (NumberFormatException var4) {
         }

      }
   }

   public int wheelX() {
      return this.x + 8;
   }

   public int wheelY() {
      return this.y + 28;
   }

   public int brightnessX() {
      return this.x + 116;
   }

   public int alphaX() {
      return this.x + 134;
   }

   public void render(class_332 graphics, class_327 font, int mouseX, int mouseY) {
      ensureWheel();
      graphics.method_25294(0, 0, 10000, 10000, 1610612736);
      Theme.panel(graphics, this.x, this.y, 232, 140, -267250407, -13733935);
      graphics.method_25294(this.x + 1, this.y + 1, this.x + 232 - 1, this.y + 20, -15065306);
      Draw.text(graphics, font, this.color.name, this.x + 8, this.y + 6, -854793, false);
      boolean closeHover = Theme.inside((double)mouseX, (double)mouseY, this.x + 232 - 18, this.y + 3, 14, 14);
      Draw.text(graphics, font, "x", this.x + 232 - 14, this.y + 6, closeHover ? -43691 : -7497819, false);
      int level = Math.round(this.color.brightness * 255.0F);
      Draw.blit(graphics, WHEEL, this.wheelX(), this.wheelY(), 0.0F, 0.0F, 100, 100, 100, 100, -16777216 | level << 16 | level << 8 | level);
      double angle = (double)this.color.hue * Math.PI * (double)2.0F;
      int markerX = this.wheelX() + 50 + (int)Math.round(Math.cos(angle) * (double)this.color.saturation * (double)49.0F);
      int markerY = this.wheelY() + 50 + (int)Math.round(Math.sin(angle) * (double)this.color.saturation * (double)49.0F);
      Theme.outline(graphics, markerX - 3, markerY - 3, 7, 7, -16777216);
      Theme.outline(graphics, markerX - 2, markerY - 2, 5, 5, -1);
      int full = Color.HSBtoRGB(this.color.hue, this.color.saturation, 1.0F) | -16777216;
      int bx = this.brightnessX();
      int top = this.wheelY();
      graphics.method_25296(bx, top, bx + 10, top + 100, full, -16777216);
      Theme.outline(graphics, bx - 1, top - 1, 12, 102, -13880515);
      int brightnessY = top + Math.round((1.0F - this.color.brightness) * 99.0F);
      graphics.method_25294(bx - 2, brightnessY - 1, bx + 12, brightnessY + 2, -1);
      int ax = this.alphaX();

      for(int cy = 0; cy < 100; cy += 5) {
         for(int cx = 0; cx < 10; cx += 5) {
            graphics.method_25294(ax + cx, top + cy, ax + cx + 5, top + cy + 5, (cx + cy) / 5 % 2 == 0 ? -3355444 : -8947849);
         }
      }

      int solid = this.color.argb() | -16777216;
      graphics.method_25296(ax, top, ax + 10, top + 100, solid, solid & 16777215);
      Theme.outline(graphics, ax - 1, top - 1, 12, 102, -13880515);
      int alphaY = top + Math.round((1.0F - this.color.alpha) * 99.0F);
      graphics.method_25294(ax - 2, alphaY - 1, ax + 12, alphaY + 2, -1);
      int fieldX = this.x + 156;
      Theme.panel(graphics, fieldX, this.y + 28, 68, 16, -16777216, -13880515);
      graphics.method_25294(fieldX + 1, this.y + 29, fieldX + 67, this.y + 43, this.color.argb());
      Draw.text(graphics, font, "R", fieldX, this.y + 75, -43691, false);
      Draw.text(graphics, font, "G", fieldX, this.y + 93, -11141257, false);
      Draw.text(graphics, font, "B", fieldX, this.y + 111, -11559425, false);
   }

   public boolean inside(double mouseX, double mouseY) {
      return Theme.inside(mouseX, mouseY, this.x, this.y, 232, 140);
   }

   public boolean closeClicked(double mouseX, double mouseY) {
      return Theme.inside(mouseX, mouseY, this.x + 232 - 18, this.y + 3, 14, 14);
   }

   public boolean press(double mouseX, double mouseY) {
      double cx = (double)this.wheelX() + (double)50.0F;
      double cy = (double)this.wheelY() + (double)50.0F;
      if (Math.hypot(mouseX - cx, mouseY - cy) <= (double)52.0F) {
         this.dragging = 1;
      } else if (Theme.inside(mouseX, mouseY, this.brightnessX() - 2, this.wheelY() - 2, 14, 104)) {
         this.dragging = 2;
      } else {
         if (!Theme.inside(mouseX, mouseY, this.alphaX() - 2, this.wheelY() - 2, 14, 104)) {
            return false;
         }

         this.dragging = 3;
      }

      this.drag(mouseX, mouseY);
      return true;
   }

   public void drag(double mouseX, double mouseY) {
      if (this.dragging == 1) {
         double dx = mouseX - ((double)this.wheelX() + (double)50.0F);
         double dy = mouseY - ((double)this.wheelY() + (double)50.0F);
         this.color.hue = (float)((Math.atan2(dy, dx) / (Math.PI * 2D) + (double)1.0F) % (double)1.0F);
         this.color.saturation = (float)class_3532.method_15350(Math.hypot(dx, dy) / (double)49.0F, (double)0.0F, (double)1.0F);
      } else if (this.dragging == 2) {
         this.color.brightness = (float)class_3532.method_15350((double)1.0F - (mouseY - (double)this.wheelY()) / (double)99.0F, (double)0.0F, (double)1.0F);
      } else {
         if (this.dragging != 3) {
            return;
         }

         this.color.alpha = (float)class_3532.method_15350((double)1.0F - (mouseY - (double)this.wheelY()) / (double)99.0F, (double)0.0F, (double)1.0F);
      }

      this.refreshFields();
   }
}
