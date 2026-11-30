package net.tgclient.hud.modules.impl.hud;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.modules.settings.BooleanSetting;
import net.minecraft.class_332;
import net.minecraft.class_640;

@Environment(EnvType.CLIENT)
public class PingDisplay extends Module {
   private final BooleanSetting background = (BooleanSetting)this.register(new BooleanSetting("background", "Show background", true));

   public PingDisplay() {
      super("PingDisplay", "Shows network latency", Category.HUD);
   }

   public void onRender(class_332 graphics, float tickDelta) {
      if (this.isHudPreview() || this.isInGame()) {
         int x = this.getHudX();
         int y = this.getHudY();
         float scale = this.getHudScale();
         graphics.method_51448().pushMatrix();
         graphics.method_51448().translate((float)x, (float)y);
         graphics.method_51448().scale(scale, scale);
         graphics.method_51448().translate((float)(-x), (float)(-y));
         int ping = this.isHudPreview() ? 42 : 0;
         if (!this.isHudPreview() && mc.method_1562() != null && mc.field_1724 != null) {
            class_640 entry = mc.method_1562().method_2871(mc.field_1724.method_5667());
            if (entry != null) {
               ping = entry.method_2959();
            }
         }

         String text = ping + " ms";
         int color = this.getHudAppearance().textColor();
         if (this.background.isEnabled()) {
            this.drawHudText(graphics, text, x, y, color);
         } else {
            graphics.method_51433(mc.field_1772, text, x, y, color, this.getHudAppearance().shadow());
         }

         graphics.method_51448().popMatrix();
      }
   }

   public int getHudWidth() {
      int ping = this.isHudPreview() ? 42 : 0;
      if (!this.isHudPreview() && mc.method_1562() != null && mc.field_1724 != null) {
         class_640 entry = mc.method_1562().method_2871(mc.field_1724.method_5667());
         if (entry != null) {
            ping = entry.method_2959();
         }
      }

      String text = ping + " ms";
      return mc.field_1772.method_1727(text) + 10;
   }

   public int getHudHeight() {
      return 17;
   }
}
