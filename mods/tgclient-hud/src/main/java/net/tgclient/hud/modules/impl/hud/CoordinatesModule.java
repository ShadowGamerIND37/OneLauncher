package net.tgclient.hud.modules.impl.hud;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.modules.settings.BooleanSetting;
import net.tgclient.hud.modules.settings.ModeSetting;
import net.minecraft.class_1959;
import net.minecraft.class_2338;
import net.minecraft.class_332;
import net.minecraft.class_6880;

@Environment(EnvType.CLIENT)
public class CoordinatesModule extends Module {
   private final ModeSetting displayMode = (ModeSetting)this.register(new ModeSetting("display_mode", "Display format", "compact", new String[]{"compact", "detailed", "minimal"}));
   private final BooleanSetting showDimension = (BooleanSetting)this.register(new BooleanSetting("show_dimension", "Show dimension", true));
   private final BooleanSetting showDirection = (BooleanSetting)this.register(new BooleanSetting("show_direction", "Show facing direction", true));
   private final BooleanSetting showBiome = (BooleanSetting)this.register(new BooleanSetting("show_biome", "Show biome", false));
   private final ModeSetting colorMode = (ModeSetting)this.register(new ModeSetting("color_mode", "Color mode", "static", new String[]{"static", "axis"}));
   private final BooleanSetting background = (BooleanSetting)this.register(new BooleanSetting("background", "Show background", true));

   public CoordinatesModule() {
      super("Coordinates", "Display player coordinates on screen", Category.HUD);
      this.colorMode.visibleWhen(() -> this.displayMode.is("detailed"));
      this.showDimension.visibleWhen(() -> !this.displayMode.is("minimal"));
      this.showDirection.visibleWhen(() -> !this.displayMode.is("minimal"));
      this.showBiome.visibleWhen(() -> this.displayMode.is("detailed"));
   }

   public void onRender(class_332 graphics, float tickDelta) {
      if (this.isHudPreview() || this.isInGame() && mc.field_1724 != null) {
         int x = this.getHudX();
         int y = this.getHudY();
         float scale = this.getHudScale();
         graphics.method_51448().pushMatrix();
         graphics.method_51448().translate((float)x, (float)y);
         graphics.method_51448().scale(scale, scale);
         graphics.method_51448().translate((float)(-x), (float)(-y));
         double playerX = this.isHudPreview() ? (double)128.0F : mc.field_1724.method_23317();
         double playerY = this.isHudPreview() ? (double)64.0F : mc.field_1724.method_23318();
         double playerZ = this.isHudPreview() ? (double)-256.0F : mc.field_1724.method_23321();
         int lineHeight = 11;
         int currentY = y;
         int maxWidth = 0;
         String[] lines = this.buildDisplayLines(playerX, playerY, playerZ);

         for(String line : lines) {
            int lineWidth = mc.field_1772.method_1727(line.replaceAll("§.", ""));
            if (lineWidth > maxWidth) {
               maxWidth = lineWidth;
            }
         }

         if ((Boolean)this.background.getValue()) {
            int totalHeight = lines.length * lineHeight + 6;
            this.drawHudPanel(graphics, x - 5, y - 4, maxWidth + 10, totalHeight);
         }

         for(int i = 0; i < lines.length; ++i) {
            int color = this.colorMode.is("axis") && this.displayMode.is("detailed") && i < 3 ? (new int[]{-43691, -11141291, -11184641})[i] : this.getHudAppearance().textColor();
            graphics.method_51433(mc.field_1772, lines[i], x, currentY, color, this.getHudAppearance().shadow());
            currentY += lineHeight;
         }

         graphics.method_51448().popMatrix();
      }
   }

   private String[] buildDisplayLines(double playerX, double playerY, double playerZ) {
      List<String> lines = new ArrayList();
      if (this.displayMode.is("minimal")) {
         lines.add(String.format("%.0f, %.0f, %.0f", playerX, playerY, playerZ));
      } else if (this.displayMode.is("compact")) {
         lines.add(String.format("XYZ: %.1f / %.1f / %.1f", playerX, playerY, playerZ));
         if ((Boolean)this.showDirection.getValue()) {
            lines.add("Facing: " + this.getCardinalDirection());
         }

         if ((Boolean)this.showDimension.getValue()) {
            lines.add("Dim: " + this.getDimensionName());
         }
      } else {
         lines.add(String.format("X: %.2f", playerX));
         lines.add(String.format("Y: %.2f", playerY));
         lines.add(String.format("Z: %.2f", playerZ));
         if ((Boolean)this.showDirection.getValue()) {
            float yaw = this.isHudPreview() ? 0.0F : mc.field_1724.method_36454();
            lines.add(String.format("Facing: %s (%.1f°)", this.getCardinalDirection(), this.wrapDegrees(yaw)));
         }

         if ((Boolean)this.showDimension.getValue()) {
            lines.add("Dimension: " + this.getDimensionName());
         }

         if ((Boolean)this.showBiome.getValue()) {
            lines.add("Biome: " + this.getBiomeName());
         }

         class_2338 blockPos = this.isHudPreview() ? new class_2338(128, 64, -256) : mc.field_1724.method_24515();
         lines.add(String.format("Block: %d, %d, %d", blockPos.method_10263(), blockPos.method_10264(), blockPos.method_10260()));
      }

      return (String[])lines.toArray(new String[0]);
   }

   private String getCardinalDirection() {
      if (this.isHudPreview()) {
         return "S";
      } else if (mc.field_1724 == null) {
         return "?";
      } else {
         float yaw = this.wrapDegrees(mc.field_1724.method_36454());
         if ((double)yaw >= (double)-22.5F && (double)yaw < (double)22.5F) {
            return "S";
         } else if ((double)yaw >= (double)22.5F && (double)yaw < (double)67.5F) {
            return "SW";
         } else if ((double)yaw >= (double)67.5F && (double)yaw < (double)112.5F) {
            return "W";
         } else if ((double)yaw >= (double)112.5F && (double)yaw < (double)157.5F) {
            return "NW";
         } else if (!((double)yaw >= (double)157.5F) && !((double)yaw < (double)-157.5F)) {
            if ((double)yaw >= (double)-157.5F && (double)yaw < (double)-112.5F) {
               return "NE";
            } else if ((double)yaw >= (double)-112.5F && (double)yaw < (double)-67.5F) {
               return "E";
            } else {
               return (double)yaw >= (double)-67.5F && (double)yaw < (double)-22.5F ? "SE" : "?";
            }
         } else {
            return "N";
         }
      }
   }

   private float wrapDegrees(float degrees) {
      degrees %= 360.0F;
      if (degrees >= 180.0F) {
         degrees -= 360.0F;
      }

      if (degrees < -180.0F) {
         degrees += 360.0F;
      }

      return degrees;
   }

   private String getDimensionName() {
      if (this.isHudPreview()) {
         return "Overworld";
      } else if (mc.field_1687 == null) {
         return "Unknown";
      } else {
         String var10000;
         String dimension = mc.field_1687.method_27983().method_29177().method_12832();
         switch (dimension) {
            case "overworld" -> var10000 = "Overworld";
            case "the_nether" -> var10000 = "Nether";
            case "the_end" -> var10000 = "End";
            default -> var10000 = dimension;
         }

         return var10000;
      }
   }

   private String getBiomeName() {
      if (this.isHudPreview()) {
         return "Plains";
      } else if (mc.field_1687 != null && mc.field_1724 != null) {
         class_2338 pos = mc.field_1724.method_24515();
         class_6880<class_1959> biomeHolder = mc.field_1687.method_23753(pos);
         String biomePath = (String)biomeHolder.method_40230().map((key) -> key.method_41185().method_12832()).orElse("unknown");
         return this.prettifyName(biomePath);
      } else {
         return "Unknown";
      }
   }

   private String prettifyName(String name) {
      String[] parts = name.split("_");
      StringBuilder result = new StringBuilder();

      for(String part : parts) {
         if (!part.isEmpty()) {
            result.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1)).append(" ");
         }
      }

      return result.toString().trim();
   }

   public int getHudWidth() {
      if (!this.isHudPreview() && mc.field_1724 == null) {
         return 120;
      } else {
         double playerX = this.isHudPreview() ? (double)128.0F : mc.field_1724.method_23317();
         double playerY = this.isHudPreview() ? (double)64.0F : mc.field_1724.method_23318();
         double playerZ = this.isHudPreview() ? (double)-256.0F : mc.field_1724.method_23321();
         String[] lines = this.buildDisplayLines(playerX, playerY, playerZ);
         int maxWidth = 0;

         for(String line : lines) {
            int lineWidth = mc.field_1772.method_1727(line.replaceAll("§.", ""));
            if (lineWidth > maxWidth) {
               maxWidth = lineWidth;
            }
         }

         return maxWidth + 10;
      }
   }

   public int getHudHeight() {
      if (!this.isHudPreview() && mc.field_1724 == null) {
         return 33;
      } else {
         double playerX = this.isHudPreview() ? (double)128.0F : mc.field_1724.method_23317();
         double playerY = this.isHudPreview() ? (double)64.0F : mc.field_1724.method_23318();
         double playerZ = this.isHudPreview() ? (double)-256.0F : mc.field_1724.method_23321();
         String[] lines = this.buildDisplayLines(playerX, playerY, playerZ);
         return lines.length * 11 + 6;
      }
   }
}
