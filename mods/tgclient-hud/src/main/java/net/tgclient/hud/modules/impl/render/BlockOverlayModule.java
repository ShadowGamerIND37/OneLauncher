package net.tgclient.hud.modules.impl.render;

import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.gui.DisplaySpace;
import net.tgclient.hud.gui.TgClientUI;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.modules.settings.BooleanSetting;
import net.tgclient.hud.modules.settings.ColorSetting;
import net.tgclient.hud.modules.settings.ModeSetting;
import net.tgclient.hud.modules.settings.NumberSetting;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_3965;
import net.minecraft.class_7923;
import net.minecraft.class_239.class_240;

@Environment(EnvType.CLIENT)
public class BlockOverlayModule extends Module {
   private final ColorSetting overlayColor = (ColorSetting)this.register(new ColorSetting("color", "Overlay color", -11633665));
   private final ColorSetting outlineColor = (ColorSetting)this.register(new ColorSetting("outline_color", "Outline color", -11633665));
   private final NumberSetting fillTransparency = (NumberSetting)this.register(new NumberSetting("fill_transparency", "Fill opacity: 0 is invisible and 255 is fully opaque", (double)48.0F, (double)0.0F, (double)255.0F, (double)1.0F));
   private final NumberSetting outlineTransparency = (NumberSetting)this.register(new NumberSetting("outline_transparency", "Border opacity: 0 is invisible and 255 is fully opaque", (double)220.0F, (double)0.0F, (double)255.0F, (double)1.0F));
   private final BooleanSetting showOutline = (BooleanSetting)this.register(new BooleanSetting("show_outline", "Show outline", true));
   private final BooleanSetting showFill = (BooleanSetting)this.register(new BooleanSetting("show_fill", "Show filled overlay", true));
   private final NumberSetting outlineWidth = (NumberSetting)this.register(new NumberSetting("outline_width", "Outline thickness", (double)2.0F, (double)1.0F, (double)5.0F, (double)0.5F));
   private final NumberSetting expandAmount = (NumberSetting)this.register(new NumberSetting("expand", "Expand overlay (prevents z-fighting)", 0.002, (double)0.0F, 0.01, 0.001));
   private final BooleanSetting showHud = (BooleanSetting)this.register(new BooleanSetting("show_hud", "Show block info HUD", true));
   private final BooleanSetting showIcon = (BooleanSetting)this.register(new BooleanSetting("show_icon", "Show block icon", true));
   private final BooleanSetting showBlockName = (BooleanSetting)this.register(new BooleanSetting("show_name", "Show block name", true));
   private final BooleanSetting showModName = (BooleanSetting)this.register(new BooleanSetting("show_mod", "Show mod/namespace", true));
   private final BooleanSetting showCoords = (BooleanSetting)this.register(new BooleanSetting("show_coords", "Show block coordinates", false));
   private final BooleanSetting hudBackground = (BooleanSetting)this.register(new BooleanSetting("hud_background", "Show HUD background", true));
   private final ColorSetting hudBgColor = (ColorSetting)this.register(new ColorSetting("hud_bg_color", "HUD background color", 22, 22, 22, 153));
   private final NumberSetting hudBgOpacity = (NumberSetting)this.register(new NumberSetting("hud_bg_opacity", "HUD background opacity", (double)153.0F, (double)0.0F, (double)255.0F, (double)1.0F));
   private final ColorSetting hudModColor = (ColorSetting)this.register(new ColorSetting("hud_mod_color", "Mod name color", 255, 255, 255, 255));
   private final ModeSetting hudPosition = (ModeSetting)this.register(new ModeSetting("hud_position", "HUD position", "Custom", new String[]{"Custom", "Top Center", "Top Left", "Top Right", "Bottom Center", "Bottom Left", "Bottom Right"}));
   private final NumberSetting hudOffsetX = (NumberSetting)this.register(new NumberSetting("hud_offset_x", "HUD X offset", (double)0.0F, (double)-500.0F, (double)500.0F, (double)1.0F));
   private final NumberSetting hudOffsetY = (NumberSetting)this.register(new NumberSetting("hud_offset_y", "HUD Y offset", (double)50.0F, (double)-500.0F, (double)500.0F, (double)1.0F));
   private String cachedBlockName = "";
   private String cachedModName = "";
   private class_2338 cachedBlockPos = null;
   private class_1799 cachedItemStack;

   public BlockOverlayModule() {
      super("Block Overlay", "Highlights the block you're looking at with optional WAILA-like HUD", Category.RENDER);
      this.cachedItemStack = class_1799.field_8037;
      NumberSetting var10000 = this.fillTransparency;
      BooleanSetting var10001 = this.showFill;
      Objects.requireNonNull(var10001);
      var10000.visibleWhen(var10001::isEnabled);
      var10000 = this.outlineTransparency;
      var10001 = this.showOutline;
      Objects.requireNonNull(var10001);
      var10000.visibleWhen(var10001::isEnabled);
      this.hudModColor.visibleWhen(() -> (Boolean)this.showHud.getValue() && (Boolean)this.showModName.getValue());
   }

   public void onRender(class_332 graphics, float tickDelta) {
      if (this.isHudPreview()) {
         this.renderInfo(graphics, new class_2338(128, 64, -256), new class_1799(class_1802.field_8270), "Grass Block", "Minecraft");
      } else if (this.isInGame() && (Boolean)this.showHud.getValue()) {
         if (mc.field_1765 != null && mc.field_1765.method_17783() == class_240.field_1332) {
            class_3965 blockHit = (class_3965)mc.field_1765;
            class_2338 blockPos = blockHit.method_17777();
            class_2680 blockState = mc.field_1687.method_8320(blockPos);
            class_2248 block = blockState.method_26204();
            if (!blockPos.equals(this.cachedBlockPos)) {
               this.cachedBlockPos = blockPos;
               this.cachedItemStack = new class_1799(block.method_8389());
               this.cachedBlockName = block.method_9518().getString();
               class_2960 blockId = class_7923.field_41175.method_10221(block);
               String namespace = blockId.method_12836();
               this.cachedModName = this.formatModName(namespace);
            }

            this.renderInfo(graphics, blockPos, this.cachedItemStack, this.cachedBlockName, this.cachedModName);
         }
      }
   }

   private void renderInfo(class_332 graphics, class_2338 blockPos, class_1799 cachedItemStack, String cachedBlockName, String cachedModName) {
      int padding = 6;
      int iconSize = (Boolean)this.showIcon.getValue() ? 16 : 0;
      int iconPadding = (Boolean)this.showIcon.getValue() ? 4 : 0;
      int textHeight = 0;
      int maxTextWidth = 0;
      if ((Boolean)this.showBlockName.getValue()) {
         maxTextWidth = Math.max(maxTextWidth, mc.field_1772.method_1727(cachedBlockName));
         textHeight += 10;
      }

      if ((Boolean)this.showModName.getValue()) {
         maxTextWidth = Math.max(maxTextWidth, mc.field_1772.method_1727(cachedModName));
         textHeight += 10;
      }

      if ((Boolean)this.showCoords.getValue()) {
         String coordsText = String.format("X: %d  Y: %d  Z: %d", blockPos.method_10263(), blockPos.method_10264(), blockPos.method_10260());
         maxTextWidth = Math.max(maxTextWidth, mc.field_1772.method_1727(coordsText));
         textHeight += 10;
      }

      int hudWidth = padding * 2 + iconSize + iconPadding + maxTextWidth;
      int hudHeight = padding * 2 + Math.max(iconSize, textHeight);
      int x = this.getHudX();
      int y = this.getHudY();
      float scale = this.getHudScale();
      graphics.method_51448().pushMatrix();
      graphics.method_51448().translate((float)x, (float)y);
      graphics.method_51448().scale(scale, scale);
      graphics.method_51448().translate((float)(-x), (float)(-y));
      if ((Boolean)this.hudBackground.getValue()) {
         int color = this.hudBgOpacity.getIntValue() << 24 | this.hudBgColor.getRGB() & 16777215;
         TgClientUI.hudPanelColored(graphics, x, y, hudWidth, hudHeight, color);
      }

      int contentX = x + padding;
      int contentY = y + padding;
      if ((Boolean)this.showIcon.getValue() && !cachedItemStack.method_7960()) {
         graphics.method_51427(cachedItemStack, contentX, contentY);
         contentX += iconSize + iconPadding;
      }

      if ((Boolean)this.showIcon.getValue() && textHeight < iconSize) {
         contentY += (iconSize - textHeight) / 2;
      }

      if ((Boolean)this.showBlockName.getValue()) {
         graphics.method_51433(mc.field_1772, cachedBlockName, contentX, contentY, this.getHudAppearance().textColor(), this.getHudAppearance().shadow());
         contentY += 10;
      }

      if ((Boolean)this.showModName.getValue()) {
         graphics.method_51433(mc.field_1772, cachedModName, contentX, contentY, this.hudModColor.getRGB(), this.getHudAppearance().shadow());
         contentY += 10;
      }

      if ((Boolean)this.showCoords.getValue()) {
         String coordsText = String.format("X: %d  Y: %d  Z: %d", blockPos.method_10263(), blockPos.method_10264(), blockPos.method_10260());
         graphics.method_51433(mc.field_1772, coordsText, contentX, contentY, this.getHudAppearance().textColor(), this.getHudAppearance().shadow());
      }

      graphics.method_51448().popMatrix();
   }

   public int getHudX() {
      if (!this.isHudPreviewPanel() && this.hudPosition != null && !this.hudPosition.is("Custom") && this.hasViewport()) {
         String position = (String)this.hudPosition.getValue();
         int width = Math.round((float)this.getHudWidth() * this.getHudScale());
         int x = position.endsWith("Left") ? 10 : (position.endsWith("Right") ? DisplaySpace.width() - width - 10 : (DisplaySpace.width() - width) / 2);
         return x + this.hudOffsetX.getIntValue();
      } else {
         return super.getHudX();
      }
   }

   public int getHudY() {
      if (!this.isHudPreviewPanel() && this.hudPosition != null && !this.hudPosition.is("Custom") && this.hasViewport()) {
         String position = (String)this.hudPosition.getValue();
         int y = position.startsWith("Bottom") ? DisplaySpace.height() - Math.round((float)this.getHudHeight() * this.getHudScale()) - (position.endsWith("Center") ? 60 : 10) : 10;
         return y + this.hudOffsetY.getIntValue();
      } else {
         return super.getHudY();
      }
   }

   private String formatModName(String namespace) {
      if (namespace.equals("minecraft")) {
         return "Minecraft";
      } else {
         String[] parts = namespace.split("_");
         StringBuilder formatted = new StringBuilder();

         for(String part : parts) {
            if (!part.isEmpty()) {
               formatted.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1)).append(" ");
            }
         }

         return formatted.toString().trim();
      }
   }

   public int getHudWidth() {
      int padding = 6;
      int iconSize = (Boolean)this.showIcon.getValue() ? 16 : 0;
      int iconPadding = (Boolean)this.showIcon.getValue() ? 4 : 0;
      int maxTextWidth = 0;
      String blockName = this.isHudPreview() ? "Grass Block" : (this.cachedBlockName.isEmpty() ? "Block Name" : this.cachedBlockName);
      String modName = this.isHudPreview() ? "Minecraft" : (this.cachedModName.isEmpty() ? "Minecraft" : this.cachedModName);
      if ((Boolean)this.showBlockName.getValue()) {
         maxTextWidth = Math.max(maxTextWidth, mc.field_1772.method_1727(blockName));
      }

      if ((Boolean)this.showModName.getValue()) {
         maxTextWidth = Math.max(maxTextWidth, mc.field_1772.method_1727(modName));
      }

      if ((Boolean)this.showCoords.getValue()) {
         String coordsText = this.isHudPreview() ? "X: 128  Y: 64  Z: -256" : (this.cachedBlockPos != null ? String.format("X: %d  Y: %d  Z: %d", this.cachedBlockPos.method_10263(), this.cachedBlockPos.method_10264(), this.cachedBlockPos.method_10260()) : "X: 000  Y: 00  Z: 000");
         maxTextWidth = Math.max(maxTextWidth, mc.field_1772.method_1727(coordsText));
      }

      return padding * 2 + iconSize + iconPadding + maxTextWidth;
   }

   public int getHudHeight() {
      int padding = 6;
      int iconSize = (Boolean)this.showIcon.getValue() ? 16 : 0;
      int textHeight = 0;
      if ((Boolean)this.showBlockName.getValue()) {
         textHeight += 10;
      }

      if ((Boolean)this.showModName.getValue()) {
         textHeight += 10;
      }

      if ((Boolean)this.showCoords.getValue()) {
         textHeight += 10;
      }

      return padding * 2 + Math.max(iconSize, textHeight);
   }

   public int getOverlayColorARGB() {
      int rgb = this.overlayColor.getRGB() & 16777215;
      int alpha = ((Double)this.fillTransparency.getValue()).intValue();
      return alpha << 24 | rgb;
   }

   public int getOutlineColorARGB() {
      int rgb = this.outlineColor.getRGB() & 16777215;
      int alpha = ((Double)this.outlineTransparency.getValue()).intValue();
      return alpha << 24 | rgb;
   }

   public boolean shouldShowOutline() {
      return (Boolean)this.showOutline.getValue();
   }

   public boolean shouldShowFill() {
      return (Boolean)this.showFill.getValue();
   }

   public float getOutlineWidth() {
      return this.outlineWidth.getFloatValue();
   }

   public double getExpandAmount() {
      return (Double)this.expandAmount.getValue();
   }

   public boolean isHudVisible() {
      return (Boolean)this.showHud.getValue();
   }

   public boolean isHudEnabled() {
      return (Boolean)this.showHud.getValue();
   }

   public boolean isCustomPosition() {
      return this.hudPosition.is("Custom");
   }

   public void setHudPosition(int x, int y) {
      super.setHudPosition(x, y);
      if (!this.hudPosition.is("Custom")) {
         this.hudPosition.setValue("Custom");
      }

   }
}
