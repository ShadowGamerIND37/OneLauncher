package net.tgclient.hud.modules.impl.hud;

import java.text.SimpleDateFormat;
import java.util.Date;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.modules.settings.BooleanSetting;
import net.tgclient.hud.modules.settings.ModeSetting;
import net.minecraft.class_332;

@Environment(EnvType.CLIENT)
public class ClockHUD extends Module {
   private final ModeSetting format = (ModeSetting)this.register(new ModeSetting("format", "Time format", "24h", new String[]{"24h", "12h", "24h_seconds", "12h_seconds"}));
   private final BooleanSetting showDate = (BooleanSetting)this.register(new BooleanSetting("show_date", "Show date", false));
   private final BooleanSetting background = (BooleanSetting)this.register(new BooleanSetting("background", "Show background", true));
   private final SimpleDateFormat format24h = new SimpleDateFormat("HH:mm");
   private final SimpleDateFormat format12h = new SimpleDateFormat("hh:mm a");
   private final SimpleDateFormat format24hSec = new SimpleDateFormat("HH:mm:ss");
   private final SimpleDateFormat format12hSec = new SimpleDateFormat("hh:mm:ss a");
   private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");

   public ClockHUD() {
      super("Clock", "Shows the current real-world time", Category.HUD);
   }

   public void onRender(class_332 graphics, float tickDelta) {
      int x = this.getHudX();
      int y = this.getHudY();
      float scale = this.getHudScale();
      graphics.method_51448().pushMatrix();
      graphics.method_51448().translate((float)x, (float)y);
      graphics.method_51448().scale(scale, scale);
      graphics.method_51448().translate((float)(-x), (float)(-y));
      Date now = new Date(this.isHudPreview() ? 1735734896000L : System.currentTimeMillis());
      String time = this.getFormattedTime(now);
      if (this.showDate.isEnabled()) {
         String var10000 = this.dateFormat.format(now);
         time = var10000 + " " + time;
      }

      if (this.background.isEnabled()) {
         this.drawHudText(graphics, time, x, y, this.getHudAppearance().textColor());
      } else {
         graphics.method_51433(mc.field_1772, time, x, y, this.getHudAppearance().textColor(), this.getHudAppearance().shadow());
      }

      graphics.method_51448().popMatrix();
   }

   private String getFormattedTime(Date date) {
      String var10000;
      switch ((String)this.format.getValue()) {
         case "12h" -> var10000 = this.format12h.format(date);
         case "24h_seconds" -> var10000 = this.format24hSec.format(date);
         case "12h_seconds" -> var10000 = this.format12hSec.format(date);
         default -> var10000 = this.format24h.format(date);
      }

      return var10000;
   }

   public int getHudWidth() {
      Date now = new Date(this.isHudPreview() ? 1735734896000L : System.currentTimeMillis());
      String time = this.getFormattedTime(now);
      if (this.showDate.isEnabled()) {
         String var10000 = this.dateFormat.format(now);
         time = var10000 + " " + time;
      }

      return mc.field_1772.method_1727(time) + 10;
   }

   public int getHudHeight() {
      return 17;
   }
}
