package net.tgclient.hud.modules.impl.hud;

import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.modules.settings.BooleanSetting;
import net.minecraft.class_1959;
import net.minecraft.class_332;
import net.minecraft.class_6880;

@Environment(EnvType.CLIENT)
public class BiomeHUD extends Module {
   private final BooleanSetting showLabel = (BooleanSetting)this.register(new BooleanSetting("show_label", "Show 'Biome:' label", true));
   private final BooleanSetting formatName = (BooleanSetting)this.register(new BooleanSetting("format_name", "Format biome name", true));
   private final BooleanSetting background = (BooleanSetting)this.register(new BooleanSetting("background", "Show background", true));

   public BiomeHUD() {
      super("Biome", "Shows the current biome", Category.HUD);
   }

   public void onRender(class_332 graphics, float tickDelta) {
      if (this.isHudPreview() || this.isInGame() && mc.field_1724 != null && mc.field_1687 != null) {
         int x = this.getHudX();
         int y = this.getHudY();
         float scale = this.getHudScale();
         graphics.method_51448().pushMatrix();
         graphics.method_51448().translate((float)x, (float)y);
         graphics.method_51448().scale(scale, scale);
         graphics.method_51448().translate((float)(-x), (float)(-y));
         String biomeName = this.isHudPreview() ? "plains" : this.getBiomeName(mc.field_1687.method_23753(mc.field_1724.method_24515()));
         if (this.formatName.isEnabled()) {
            biomeName = this.formatBiomeName(biomeName);
         }

         String text = this.showLabel.isEnabled() ? "Biome: " + biomeName : biomeName;
         if (this.background.isEnabled()) {
            this.drawHudText(graphics, text, x, y, this.getHudAppearance().textColor());
         } else {
            graphics.method_51433(mc.field_1772, text, x, y, this.getHudAppearance().textColor(), this.getHudAppearance().shadow());
         }

         graphics.method_51448().popMatrix();
      }
   }

   private String getBiomeName(class_6880<class_1959> biomeHolder) {
      return (String)biomeHolder.method_40230().map((key) -> key.method_29177().method_12832()).orElse("unknown");
   }

   private String formatBiomeName(String name) {
      String[] parts = name.split("_");
      StringBuilder formatted = new StringBuilder();

      for(String part : parts) {
         if (!part.isEmpty()) {
            formatted.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1).toLowerCase(Locale.ROOT)).append(" ");
         }
      }

      return formatted.toString().trim();
   }

   public int getHudWidth() {
      if (this.isHudPreview() || mc.field_1724 != null && mc.field_1687 != null) {
         String biomeName = this.isHudPreview() ? "plains" : this.getBiomeName(mc.field_1687.method_23753(mc.field_1724.method_24515()));
         if (this.formatName.isEnabled()) {
            biomeName = this.formatBiomeName(biomeName);
         }

         String text = this.showLabel.isEnabled() ? "Biome: " + biomeName : biomeName;
         return mc.field_1772.method_1727(text) + 10;
      } else {
         return 80;
      }
   }

   public int getHudHeight() {
      return 17;
   }
}
