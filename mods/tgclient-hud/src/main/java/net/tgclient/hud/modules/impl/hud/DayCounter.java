package net.tgclient.hud.modules.impl.hud;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.modules.settings.BooleanSetting;
import net.minecraft.class_332;

@Environment(EnvType.CLIENT)
public class DayCounter extends Module {
   private final BooleanSetting showLabel = (BooleanSetting)this.register(new BooleanSetting("show_label", "Show 'Day' label", true));
   private final BooleanSetting showTime = (BooleanSetting)this.register(new BooleanSetting("show_time", "Show in-game time", false));
   private final BooleanSetting background = (BooleanSetting)this.register(new BooleanSetting("background", "Show background", true));

   public DayCounter() {
      super("DayCounter", "Shows in-game day count", Category.HUD);
   }

   public void onRender(class_332 graphics, float tickDelta) {
      if (this.isHudPreview() || this.isInGame() && mc.field_1687 != null) {
         int x = this.getHudX();
         int y = this.getHudY();
         float scale = this.getHudScale();
         graphics.method_51448().pushMatrix();
         graphics.method_51448().translate((float)x, (float)y);
         graphics.method_51448().scale(scale, scale);
         graphics.method_51448().translate((float)(-x), (float)(-y));
         long worldTime = this.isHudPreview() ? 246000L : mc.field_1687.method_8532();
         long day = worldTime / 24000L + 1L;
         StringBuilder text = new StringBuilder();
         if (this.showLabel.isEnabled()) {
            text.append("Day ");
         }

         text.append(day);
         if (this.showTime.isEnabled()) {
            int hours = (int)(worldTime % 24000L / 1000L + 6L) % 24;
            int minutes = (int)(worldTime % 1000L * 60L / 1000L);
            text.append(String.format(" (%02d:%02d)", hours, minutes));
         }

         String displayText = text.toString();
         if (this.background.isEnabled()) {
            this.drawHudText(graphics, displayText, x, y, this.getHudAppearance().textColor());
         } else {
            graphics.method_51433(mc.field_1772, displayText, x, y, this.getHudAppearance().textColor(), this.getHudAppearance().shadow());
         }

         graphics.method_51448().popMatrix();
      }
   }

   public int getHudWidth() {
      if (!this.isHudPreview() && mc.field_1687 == null) {
         return 60;
      } else {
         long worldTime = this.isHudPreview() ? 246000L : mc.field_1687.method_8532();
         long day = worldTime / 24000L + 1L;
         StringBuilder text = new StringBuilder();
         if (this.showLabel.isEnabled()) {
            text.append("Day ");
         }

         text.append(day);
         if (this.showTime.isEnabled()) {
            int hours = (int)(worldTime % 24000L / 1000L + 6L) % 24;
            int minutes = (int)(worldTime % 1000L * 60L / 1000L);
            text.append(String.format(" (%02d:%02d)", hours, minutes));
         }

         return mc.field_1772.method_1727(text.toString()) + 10;
      }
   }

   public int getHudHeight() {
      return 17;
   }
}
