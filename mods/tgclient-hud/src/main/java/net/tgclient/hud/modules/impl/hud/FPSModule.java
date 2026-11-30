package net.tgclient.hud.modules.impl.hud;

import java.util.LinkedList;
import java.util.Queue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.modules.settings.BooleanSetting;
import net.tgclient.hud.modules.settings.ModeSetting;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_332;
import net.minecraft.class_5250;

@Environment(EnvType.CLIENT)
public class FPSModule extends Module {
   private final BooleanSetting showAverage = (BooleanSetting)this.register(new BooleanSetting("show_average", "Show average FPS", true));
   private final BooleanSetting showMin = (BooleanSetting)this.register(new BooleanSetting("show_min", "Show minimum FPS", true));
   private final ModeSetting colorMode = (ModeSetting)this.register(new ModeSetting("color_mode", "Color mode", "static", new String[]{"dynamic", "static"}));
   private final BooleanSetting background = (BooleanSetting)this.register(new BooleanSetting("background", "Show background", true));
   private final Queue<Integer> fpsHistory = new LinkedList();
   private int minFps = Integer.MAX_VALUE;
   private int avgFps = 0;
   private long lastUpdate = 0L;

   public FPSModule() {
      super("FPS", "Advanced FPS counter", Category.HUD);
   }

   protected void onEnable() {
      this.fpsHistory.clear();
      this.minFps = Integer.MAX_VALUE;
   }

   public void onTick() {
      if (System.currentTimeMillis() - this.lastUpdate > 50L) {
         int currentFps = mc.method_47599();
         this.fpsHistory.add(currentFps);
         if (this.fpsHistory.size() > 100) {
            this.fpsHistory.poll();
         }

         if (currentFps < this.minFps && currentFps > 0) {
            this.minFps = currentFps;
         }

         this.avgFps = (int)this.fpsHistory.stream().mapToInt(Integer::intValue).average().orElse((double)0.0F);
         this.lastUpdate = System.currentTimeMillis();
      }

   }

   public void onRender(class_332 graphics, float tickDelta) {
      if (this.isHudPreview() || this.isInGame()) {
         int fps = this.isHudPreview() ? 60 : mc.method_47599();
         int x = this.getHudX();
         int y = this.getHudY();
         float scale = this.getHudScale();
         graphics.method_51448().pushMatrix();
         graphics.method_51448().translate((float)x, (float)y);
         graphics.method_51448().scale(scale, scale);
         graphics.method_51448().translate((float)(-x), (float)(-y));
         class_2561 displayText = this.buildDisplayText(fps);
         if ((Boolean)this.background.getValue()) {
            int width = mc.field_1772.method_27525(displayText);
            this.drawHudPanel(graphics, x - 5, y - 4, width + 10, 17);
         }

         graphics.method_51439(mc.field_1772, displayText, x, y, this.getHudAppearance().textColor(), this.getHudAppearance().shadow());
         graphics.method_51448().popMatrix();
      }
   }

   private class_2561 buildDisplayText(int fps) {
      int color = this.colorMode.is("dynamic") ? (fps >= 60 ? 8454016 : (fps >= 30 ? 16777045 : 16733525)) : this.getHudAppearance().textColor();
      class_5250 text = class_2561.method_43473().method_10852(class_2561.method_43470(fps + " FPS").method_27696(class_2583.field_24360.method_36139(color & 16777215)));
      if ((Boolean)this.showAverage.getValue()) {
         int var10001 = this.isHudPreview() ? 60 : this.avgFps;
         text.method_10852(class_2561.method_43470(" (Avg: " + var10001 + ")").method_27696(class_2583.field_24360.method_36139(this.getHudAppearance().textColor() & 16777215)));
      }

      if ((Boolean)this.showMin.getValue() && (this.isHudPreview() || this.minFps != Integer.MAX_VALUE)) {
         int var4 = this.isHudPreview() ? 60 : this.minFps;
         text.method_10852(class_2561.method_43470(" (Min: " + var4 + ")").method_27696(class_2583.field_24360.method_36139(this.getHudAppearance().textColor() & 16777215)));
      }

      return text;
   }

   public int getHudWidth() {
      int fps = this.isHudPreview() ? 60 : mc.method_47599();
      return mc.field_1772.method_27525(this.buildDisplayText(fps)) + 10;
   }

   public int getHudHeight() {
      return 17;
   }
}
