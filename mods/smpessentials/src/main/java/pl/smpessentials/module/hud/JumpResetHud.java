package pl.smpessentials.module.hud;

import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import pl.smpessentials.gui.Draw;
import pl.smpessentials.module.HudModule;
import pl.smpessentials.module.Setting;

public class JumpResetHud extends HudModule {
   public static int hurtAge;
   public static int jumpAge;
   public static long lastModTime;
   public final Setting.NumberSetting ticks = this.number("ticks", "Tick Window", (double)1.0F, (double)20.0F, (double)1.0F, (double)10.0F, " ticks");
   public final Setting.BoolSetting background = this.bool("background", "Background", false);
   public final Setting.ColorSetting textColor = this.color("text_color", "Text Color", -1);
   public final Setting.ColorSetting backgroundColor = this.color("background_color", "Background Color", 838860800);

   public JumpResetHud() {
      super("jump_reset", "Jump Reset Indicator", "Shows how close you were to a perfect jump reset", false, 0, 0);
   }

   public static void onJump(int age) {
      jumpAge = age;
      lastModTime = System.currentTimeMillis();
   }

   public static void onHurt(int age) {
      hurtAge = age;
   }

   public String text() {
      if (lastModTime + 2500L > System.currentTimeMillis() && !((double)Math.abs(jumpAge - hurtAge) >= this.ticks.value)) {
         if (jumpAge == hurtAge + 1) {
            return "Perfect!";
         } else if (hurtAge + 1 < jumpAge) {
            int var1 = jumpAge - hurtAge;
            return "Late: " + (var1 + 1) + " Tick";
         } else {
            int var10000 = hurtAge + 1;
            return "Early: " + (var10000 - jumpAge) + " Tick";
         }
      } else {
         return "No Jump";
      }
   }

   public int width(boolean editing) {
      return 80;
   }

   public int height(boolean editing) {
      return 20;
   }

   public boolean stacked() {
      return true;
   }

   public int defaultLeft(int screenWidth, int scaledWidth) {
      return 2;
   }

   public int defaultTop(int screenHeight, int scaledHeight) {
      return this.stackTop(screenHeight);
   }

   public void render(class_332 graphics, boolean editing) {
      class_327 font = class_310.method_1551().field_1772;
      String diff = editing && lastModTime == 0L ? "Perfect!" : this.text();
      if (this.background.value) {
         graphics.method_25294(0, 0, 80, 20, this.backgroundColor.argb());
      }

      int drawX = (int)(40.0F - (float)font.method_1727(diff) / 2.0F);
      int drawY = 6;
      Draw.text(graphics, font, diff, drawX, drawY, this.textColor.argb(), true);
   }
}
