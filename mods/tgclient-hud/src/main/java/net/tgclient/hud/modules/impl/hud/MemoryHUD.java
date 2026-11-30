package net.tgclient.hud.modules.impl.hud;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.modules.settings.BooleanSetting;
import net.tgclient.hud.modules.settings.ModeSetting;
import net.minecraft.class_332;

@Environment(EnvType.CLIENT)
public class MemoryHUD extends Module {
   private final ModeSetting displayMode = (ModeSetting)this.register(new ModeSetting("display", "Display format", "percent", new String[]{"percent", "mb", "both"}));
   private final BooleanSetting colorByUsage = (BooleanSetting)this.register(new BooleanSetting("color_by_usage", "Color by usage", false));
   private final BooleanSetting background = (BooleanSetting)this.register(new BooleanSetting("background", "Show background", true));

   public MemoryHUD() {
      super("Memory", "Shows RAM/memory usage", Category.HUD);
   }

   public void onRender(class_332 graphics, float tickDelta) {
      int x = this.getHudX();
      int y = this.getHudY();
      float scale = this.getHudScale();
      graphics.method_51448().pushMatrix();
      graphics.method_51448().translate((float)x, (float)y);
      graphics.method_51448().scale(scale, scale);
      graphics.method_51448().translate((float)(-x), (float)(-y));
      Runtime runtime = Runtime.getRuntime();
      long maxMemory = this.isHudPreview() ? 4294967296L : runtime.maxMemory();
      long totalMemory = runtime.totalMemory();
      long freeMemory = runtime.freeMemory();
      long usedMemory = this.isHudPreview() ? 1073741824L : totalMemory - freeMemory;
      int percent = (int)(usedMemory * 100L / maxMemory);
      long usedMB = usedMemory / 1048576L;
      long maxMB = maxMemory / 1048576L;
      String var10000;
      switch ((String)this.displayMode.getValue()) {
         case "mb" -> var10000 = usedMB + "/" + maxMB + " MB";
         case "both" -> var10000 = percent + "% (" + usedMB + "/" + maxMB + " MB)";
         default -> var10000 = percent + "% RAM";
      }

      String text = var10000;
      int color = (Boolean)this.colorByUsage.getValue() ? (percent >= 90 ? -43691 : (percent >= 70 ? -11633665 : -8323200)) : this.getHudAppearance().textColor();
      if (this.background.isEnabled()) {
         this.drawHudText(graphics, text, x, y, color);
      } else {
         graphics.method_51433(mc.field_1772, text, x, y, color, this.getHudAppearance().shadow());
      }

      graphics.method_51448().popMatrix();
   }

   public int getHudWidth() {
      Runtime runtime = Runtime.getRuntime();
      long maxMemory = this.isHudPreview() ? 4294967296L : runtime.maxMemory();
      long totalMemory = runtime.totalMemory();
      long freeMemory = runtime.freeMemory();
      long usedMemory = this.isHudPreview() ? 1073741824L : totalMemory - freeMemory;
      int percent = (int)(usedMemory * 100L / maxMemory);
      long usedMB = usedMemory / 1048576L;
      long maxMB = maxMemory / 1048576L;
      String var10000;
      switch ((String)this.displayMode.getValue()) {
         case "mb" -> var10000 = usedMB + "/" + maxMB + " MB";
         case "both" -> var10000 = percent + "% (" + usedMB + "/" + maxMB + " MB)";
         default -> var10000 = percent + "% RAM";
      }

      String text = var10000;
      return mc.field_1772.method_1727(text) + 10;
   }

   public int getHudHeight() {
      return 17;
   }
}
