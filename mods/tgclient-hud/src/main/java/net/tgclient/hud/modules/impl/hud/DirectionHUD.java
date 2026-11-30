package net.tgclient.hud.modules.impl.hud;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.gui.DisplaySpace;
import net.tgclient.hud.gui.TgClientUI;
import net.tgclient.hud.layout.CompassStrip;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.modules.settings.BooleanSetting;
import net.minecraft.class_332;

@Environment(EnvType.CLIENT)
public class DirectionHUD extends Module {
   private final BooleanSetting background = (BooleanSetting)this.register(new BooleanSetting("background", "Show background", true));

   public DirectionHUD() {
      super("DirectionHUD", "Shows facing direction and yaw", Category.HUD);
   }

   public void onRender(final class_332 graphics, float tickDelta) {
      if (this.isHudPreview() || this.isInGame()) {
         int x = this.getHudX() - 5;
         int y = this.getHudY() - 4;
         float scale = this.getHudScale();
         int[] bounds = this.getHudBounds();
         DisplaySpace.enableScissor(graphics, bounds[0], bounds[1], bounds[0] + bounds[2], bounds[1] + bounds[3]);
         graphics.method_51448().pushMatrix();
         graphics.method_51448().translate((float)this.getHudX(), (float)this.getHudY());
         graphics.method_51448().scale(scale, scale);
         graphics.method_51448().translate((float)(-this.getHudX()), (float)(-this.getHudY()));

         try {
            if (this.background.isEnabled()) {
               this.drawHudPanel(graphics, x, y, this.getHudWidth(), this.getHudHeight());
            }

            CompassStrip.draw(new CompassStrip.Renderer() {
               public void text(String text, float centerX, float top, float size, int color) {
                  graphics.method_51448().pushMatrix();
                  graphics.method_51448().translate(centerX, top);
                  graphics.method_51448().scale(size, size);
                  graphics.method_51433(DirectionHUD.mc.field_1772, text, -DirectionHUD.mc.field_1772.method_1727(text) / 2, 0, TgClientUI.withAlpha(DirectionHUD.this.getHudAppearance().textColor(), color >>> 24), DirectionHUD.this.getHudAppearance().shadow());
                  graphics.method_51448().popMatrix();
               }

               public void rect(float left, float top, float width, float height, int color) {
                  graphics.method_51448().pushMatrix();
                  graphics.method_51448().translate(left, top);
                  graphics.method_51448().scale(width, height);
                  graphics.method_25294(0, 0, 1, 1, TgClientUI.withAlpha(DirectionHUD.this.getHudAppearance().textColor(), color >>> 24));
                  graphics.method_51448().popMatrix();
               }
            }, this.isHudPreview() ? 0.0F : CompassStrip.interpolate(mc.field_1724.field_5982, mc.field_1724.method_36454(), tickDelta), x, y);
         } finally {
            graphics.method_51448().popMatrix();
            DisplaySpace.disableScissor(graphics);
         }

      }
   }

   public int getHudWidth() {
      return 240;
   }

   public int getHudHeight() {
      return 30;
   }
}
