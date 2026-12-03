package pl.smpessentials.module.hud;

import net.minecraft.class_1109;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3532;
import net.minecraft.class_746;
import net.minecraft.class_9848;
import pl.smpessentials.gui.Draw;
import pl.smpessentials.module.HudModule;
import pl.smpessentials.module.Modules;
import pl.smpessentials.module.Setting;

public class LowHealthHud extends HudModule {
   public final Setting.NumberSetting threshold = this.number("threshold", "Hearts", (double)1.0F, (double)10.0F, (double)0.5F, (double)3.0F, " hearts");
   public final Setting.BoolSetting flash = this.bool("flash", "Screen Flash", true);
   public final Setting.BoolSetting sound = this.bool("sound", "Warning Sound", false);
   public final Setting.NumberSetting strength = this.number("strength", "Red Border Strength", (double)0.0F, (double)300.0F, (double)10.0F, (double)100.0F, "%");
   public boolean low;

   public LowHealthHud() {
      super("low_health", "Low Health Notifier", "Warns you when your health drops low", true, 0, 0);
   }

   public void tick(class_310 minecraft) {
      class_746 player = minecraft.field_1724;
      boolean nowLow = player != null && !player.method_68878() && !player.method_7325() && player.method_5805() && (double)player.method_6032() <= this.threshold.value * (double)2.0F;
      if (nowLow && !this.low && this.sound.value) {
         minecraft.method_1483().method_4873(class_1109.method_4757((class_3414)class_3417.field_14622.comp_349(), 0.7F, 1.0F));
      }

      this.low = nowLow;
   }

   public boolean visible() {
      return this.low;
   }

   public int width(boolean editing) {
      return 16;
   }

   public int height(boolean editing) {
      return 19;
   }

   public int defaultLeft(int screenWidth, int scaledWidth) {
      return (screenWidth - scaledWidth) / 2;
   }

   public int defaultTop(int screenHeight, int scaledHeight) {
      return screenHeight - 37 - scaledHeight;
   }

   public void render(class_332 graphics, boolean editing) {
      float phase = (float)(System.currentTimeMillis() % 900L) / 900.0F * ((float)Math.PI * 2F);
      int bob = Math.round(1.5F - 1.5F * class_3532.method_15374((double)phase));
      Draw.sprite(graphics, Modules.WARNING_SPRITE, 0, bob, 16, 16);
   }

   public void vignette(class_332 graphics) {
      if (this.enabled && this.low && this.flash.value) {
         int width = graphics.method_51421();
         int height = graphics.method_51443();
         float pulse = 0.5F + 0.5F * class_3532.method_15374((double)((float)(System.currentTimeMillis() % 1200L) / 1200.0F * ((float)Math.PI * 2F)));
         double scaleStrength = this.strength.value / (double)100.0F;
         int alpha = (int)Math.min(255L, Math.round((double)(40.0F + 60.0F * pulse) * scaleStrength));
         if (alpha > 0) {
            int band = Math.max(12, (int)Math.round((double)height / (double)6.0F * Math.max((double)0.5F, Math.min((double)2.0F, scaleStrength))));
            int edge = class_9848.method_61330(alpha, 12582912);
            int clear = class_9848.method_61330(0, 12582912);
            graphics.method_25296(0, 0, width, band, edge, clear);
            graphics.method_25296(0, height - band, width, height, clear, edge);
            int steps = 8;
            int side = Math.max(12, (int)Math.round((double)width / (double)10.0F * Math.max((double)0.5F, Math.min((double)2.0F, scaleStrength))));

            for(int i = 0; i < steps; ++i) {
               int color = class_9848.method_61330(Math.round((float)alpha * (1.0F - (float)i / (float)steps)), 12582912);
               int x0 = side * i / steps;
               int x1 = side * (i + 1) / steps;
               graphics.method_25294(x0, 0, x1, height, color);
               graphics.method_25294(width - x1, 0, width - x0, height, color);
            }

         }
      }
   }
}
