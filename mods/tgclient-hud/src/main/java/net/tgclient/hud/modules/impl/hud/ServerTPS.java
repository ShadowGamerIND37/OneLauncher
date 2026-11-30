package net.tgclient.hud.modules.impl.hud;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.modules.settings.BooleanSetting;
import net.tgclient.hud.network.TpsTracker;
import net.minecraft.class_332;

@Environment(EnvType.CLIENT)
public class ServerTPS extends Module {
   private final BooleanSetting background = (BooleanSetting)this.register(new BooleanSetting("background", "Show background", true));

   public ServerTPS() {
      super("ServerTPS", "Server TPS estimated from game-time packets", Category.HUD);
   }

   public void onRender(class_332 graphics, float tickDelta) {
      String text = this.isHudPreview() ? "20.0 TPS" : TpsTracker.SERVER.text(mc.method_1562());
      if (this.isHudPreview() || this.isInGame()) {
         int x = this.getHudX();
         int y = this.getHudY();
         float scale = this.getHudScale();
         graphics.method_51448().pushMatrix();
         graphics.method_51448().translate((float)x, (float)y);
         graphics.method_51448().scale(scale, scale);
         graphics.method_51448().translate((float)(-x), (float)(-y));
         if (this.background.isEnabled()) {
            this.drawHudText(graphics, text, x, y, this.getHudAppearance().textColor());
         } else {
            graphics.method_51433(mc.field_1772, text, x, y, this.getHudAppearance().textColor(), this.getHudAppearance().shadow());
         }

         graphics.method_51448().popMatrix();
      }
   }

   public int getHudWidth() {
      return mc.field_1772.method_1727(this.isHudPreview() ? "20.0 TPS" : TpsTracker.SERVER.text(mc.method_1562())) + 10;
   }

   public int getHudHeight() {
      return 17;
   }
}
