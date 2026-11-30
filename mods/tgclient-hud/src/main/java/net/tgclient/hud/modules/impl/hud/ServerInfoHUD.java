package net.tgclient.hud.modules.impl.hud;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.layout.ServerAddress;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.modules.settings.BooleanSetting;
import net.minecraft.class_332;

@Environment(EnvType.CLIENT)
public class ServerInfoHUD extends Module {
   private final BooleanSetting background = (BooleanSetting)this.register(new BooleanSetting("background", "Show background", true));

   public ServerInfoHUD() {
      super("ServerInfo", "Shows the connected server address", Category.HUD);
   }

   public void onRender(class_332 graphics, float tickDelta) {
      String serverAddress = this.address();
      if (!serverAddress.isEmpty()) {
         int x = this.getHudX();
         int y = this.getHudY();
         float scale = this.getHudScale();
         graphics.method_51448().pushMatrix();
         graphics.method_51448().translate((float)x, (float)y);
         graphics.method_51448().scale(scale, scale);
         graphics.method_51448().translate((float)(-x), (float)(-y));
         if (this.background.isEnabled()) {
            this.drawHudText(graphics, serverAddress, x, y, this.getHudAppearance().textColor());
         } else {
            graphics.method_51433(mc.field_1772, serverAddress, x, y, this.getHudAppearance().textColor(), this.getHudAppearance().shadow());
         }

         graphics.method_51448().popMatrix();
      }
   }

   public int getHudWidth() {
      return mc.field_1772.method_1727(this.address()) + 10;
   }

   private String address() {
      return this.isHudPreview() ? "fastpvp.net" : ServerAddress.display(mc.method_1558() == null ? null : mc.method_1558().field_3761);
   }

   public int getHudHeight() {
      return 17;
   }
}
