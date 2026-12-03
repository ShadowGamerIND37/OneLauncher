package pl.smpessentials.module.hud;

import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_315;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_9848;
import pl.smpessentials.feature.Cps;
import pl.smpessentials.gui.Draw;
import pl.smpessentials.module.HudModule;
import pl.smpessentials.module.Setting;

public class KeystrokesHud extends HudModule {
   public final Setting.BoolSetting showCps = this.bool("show_cps", "Show CPS", true);
   public final Setting.BoolSetting shadow = this.bool("shadow", "Text Shadow", true);
   public final Setting.ColorSetting keyColor = this.color("key_color", "Key Color", Integer.MIN_VALUE);
   public final Setting.ColorSetting pressedColor = this.color("pressed_color", "Pressed Key Color", -419430401);
   public final Setting.ColorSetting textColor = this.color("text_color", "Text Color", -1);
   public final Setting.ColorSetting pressedTextColor = this.color("pressed_text_color", "Pressed Text Color", -16777216);
   public final float[] fade = new float[7];
   public final String[] labels = new String[]{"W", "A", "S", "D"};
   public long lastFrame;

   public KeystrokesHud() {
      super("keystrokes", "Keystrokes", "Shows your movement keys and mouse buttons", true, -2, -2);
   }

   public void tick(class_310 minecraft) {
      class_315 options = minecraft.field_1690;
      class_304[] keys = new class_304[]{options.field_1894, options.field_1913, options.field_1881, options.field_1849};

      for(int i = 0; i < keys.length; ++i) {
         this.labels[i] = keys[i].method_16007().getString();
      }

   }

   public int width(boolean editing) {
      return 70;
   }

   public int height(boolean editing) {
      return 84;
   }

   public void render(class_332 graphics, boolean editing) {
      class_310 minecraft = class_310.method_1551();
      class_315 options = minecraft.field_1690;
      class_327 font = minecraft.field_1772;
      long now = System.nanoTime();
      float delta = this.lastFrame == 0L ? 0.0F : Math.min(0.1F, (float)(now - this.lastFrame) / 1.0E9F);
      this.lastFrame = now;
      boolean[] down = new boolean[]{options.field_1894.method_1434(), options.field_1913.method_1434(), options.field_1881.method_1434(), options.field_1849.method_1434(), options.field_1886.method_1434(), options.field_1904.method_1434(), options.field_1903.method_1434()};

      for(int i = 0; i < this.fade.length; ++i) {
         this.fade[i] = Math.max(0.0F, Math.min(1.0F, this.fade[i] + (float)(down[i] ? 1 : -1) * delta * 10.0F));
      }

      this.key(graphics, font, 24, 0, 22, 22, this.labels[0], (String)null, this.fade[0]);
      this.key(graphics, font, 0, 24, 22, 22, this.labels[1], (String)null, this.fade[1]);
      this.key(graphics, font, 24, 24, 22, 22, this.labels[2], (String)null, this.fade[2]);
      this.key(graphics, font, 48, 24, 22, 22, this.labels[3], (String)null, this.fade[3]);
      this.key(graphics, font, 0, 48, 34, 22, "LMB", this.showCps.value ? Cps.count(Cps.LEFT) + " CPS" : null, this.fade[4]);
      this.key(graphics, font, 36, 48, 34, 22, "RMB", this.showCps.value ? Cps.count(Cps.RIGHT) + " CPS" : null, this.fade[5]);
      int spaceColor = class_9848.method_75605(this.fade[6], this.keyColor.argb(), this.pressedColor.argb());
      graphics.method_25294(0, 72, 70, 84, spaceColor);
      int barColor = class_9848.method_75605(this.fade[6], this.textColor.argb(), this.pressedTextColor.argb());
      graphics.method_25294(22, 77, 48, 79, barColor);
   }

   public void key(class_332 graphics, class_327 font, int x, int y, int w, int h, String label, String subLabel, float pressed) {
      graphics.method_25294(x, y, x + w, y + h, class_9848.method_75605(pressed, this.keyColor.argb(), this.pressedColor.argb()));
      int ink = class_9848.method_75605(pressed, this.textColor.argb(), this.pressedTextColor.argb());
      String shown = font.method_1727(label) > w - 4 ? font.method_27523(label, w - 4) : label;
      if (subLabel == null) {
         Draw.text(graphics, font, shown, x + (w - font.method_1727(shown)) / 2, y + (h - 8) / 2, ink, this.shadow.value && pressed < 0.5F);
      } else {
         Draw.text(graphics, font, shown, x + (w - font.method_1727(shown)) / 2, y + 3, ink, this.shadow.value && pressed < 0.5F);
         Draw.push(graphics);
         Draw.translate(graphics, (float)x + (float)w / 2.0F, (float)(y + 14));
         Draw.scale(graphics, 0.75F, 0.75F);
         Draw.text(graphics, font, (String)subLabel, -font.method_1727(subLabel) / 2, 0, ink, false);
         Draw.pop(graphics);
      }
   }
}
