package net.tgclient.hud.modules.impl.hud;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.gui.TgClientUI;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.modules.settings.BooleanSetting;
import net.tgclient.hud.modules.settings.ModeSetting;
import net.tgclient.hud.render.SaturationOverlay;
import net.tgclient.hud.render.Theme;
import net.minecraft.class_332;

@Environment(EnvType.CLIENT)
public class SaturationHUD extends Module {
   private final ModeSetting displayMode = (ModeSetting)this.register(new ModeSetting("display_mode", "Vanilla bar overlays or the movable classic widget", "Vanilla HUD Overlay", new String[]{"Vanilla HUD Overlay", "Classic Widget"}));
   private final BooleanSetting saturationOverlay = (BooleanSetting)this.register(new BooleanSetting("saturation_overlay", "Gold marks show current saturation; ~ means estimated", true));
   private final BooleanSetting exhaustionIndicator = (BooleanSetting)this.register(new BooleanSetting("exhaustion_indicator", "Purple exhaustion meter when authoritative server data is available", true));
   private final BooleanSetting foodPreview = (BooleanSetting)this.register(new BooleanSetting("food_preview", "Cyan marks preview the held food", true));
   private final BooleanSetting healthPreview = (BooleanSetting)this.register(new BooleanSetting("health_restoration_preview", "Estimated healing; requires known natural regeneration rules", true));
   private final BooleanSetting foodTooltips = (BooleanSetting)this.register(new BooleanSetting("food_tooltips", "Food and saturation restoration icons in tooltips", true));
   private final BooleanSetting debugInformation = (BooleanSetting)this.register(new BooleanSetting("debug_information", "Hunger, saturation and exhaustion in F3", true));
   private final BooleanSetting showBar = (BooleanSetting)this.register(new BooleanSetting("show_bar", "Show progress bar", true));
   private final BooleanSetting background = (BooleanSetting)this.register(new BooleanSetting("background", "Show background", true));

   public SaturationHUD() {
      super("Saturation", "Shows hidden hunger saturation", Category.HUD);
   }

   public boolean isHudVisible() {
      return this.displayMode.is("Classic Widget");
   }

   public boolean overlay() {
      return this.isEnabled() && this.displayMode.is("Vanilla HUD Overlay");
   }

   public boolean saturationOverlay() {
      return (Boolean)this.saturationOverlay.getValue();
   }

   public boolean exhaustionIndicator() {
      return (Boolean)this.exhaustionIndicator.getValue();
   }

   public boolean foodPreview() {
      return (Boolean)this.foodPreview.getValue();
   }

   public boolean healthPreview() {
      return (Boolean)this.healthPreview.getValue();
   }

   public boolean foodTooltips() {
      return (Boolean)this.foodTooltips.getValue();
   }

   public boolean debugInformation() {
      return (Boolean)this.debugInformation.getValue();
   }

   public void onTick() {
      SaturationOverlay.tick();
   }

   public void onRender(class_332 graphics, float tickDelta) {
      if (this.displayMode.is("Classic Widget")) {
         if (this.isHudPreview() || this.isInGame() && mc.field_1724 != null) {
            int x = this.getHudX();
            int y = this.getHudY();
            float scale = this.getHudScale();
            graphics.method_51448().pushMatrix();
            graphics.method_51448().translate((float)x, (float)y);
            graphics.method_51448().scale(scale, scale);
            graphics.method_51448().translate((float)(-x), (float)(-y));
            float saturation = this.isHudPreview() ? 12.5F : SaturationOverlay.saturation();
            int food = this.isHudPreview() ? 20 : mc.field_1724.method_7344().method_7586();
            if (this.background.isEnabled()) {
               int height = 12;
               if (this.showBar.isEnabled()) {
                  height += 6;
               }

               this.drawHudPanel(graphics, x - 5, y - 4, 90, height + 6);
            }

            String satText = String.format("Sat: %s%.1f/%d", !this.isHudPreview() && !SaturationOverlay.exact() ? "~" : "", saturation, food);
            graphics.method_51433(mc.field_1772, satText, x, y, this.getHudAppearance().textColor(), this.getHudAppearance().shadow());
            if (this.showBar.isEnabled()) {
               int lineY = y + 10;
               Theme.sliderTrack((bx, by, bw, bh, color) -> TgClientUI.rect(graphics, bx, by, bw, bh, color), x, lineY, 80, 4, (double)(saturation / 20.0F));
            }

            graphics.method_51448().popMatrix();
         }
      }
   }

   public int getHudWidth() {
      return 90;
   }

   public int getHudHeight() {
      return this.showBar.isEnabled() ? 24 : 18;
   }
}
