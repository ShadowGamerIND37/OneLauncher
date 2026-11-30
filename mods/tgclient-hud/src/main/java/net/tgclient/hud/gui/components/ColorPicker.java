package net.tgclient.hud.gui.components;

import java.awt.Color;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.gui.TgClientUI;
import net.tgclient.hud.input.ValueEditor;
import net.tgclient.hud.render.AnimationUtils;
import net.tgclient.hud.render.Theme;
import net.minecraft.class_11909;
import net.minecraft.class_310;
import net.minecraft.class_332;

@Environment(EnvType.CLIENT)
public class ColorPicker extends UIComponent {
   private final String label;
   private Color color;
   private final Consumer<Color> onChange;
   private boolean expanded = false;
   private float hue = 0.0F;
   private float saturation = 1.0F;
   private float brightness = 1.0F;
   private float hoverProgress = 0.0F;
   private float expandProgress = 0.0F;
   private long lastUpdate = System.currentTimeMillis();
   private boolean draggingHue = false;
   private boolean draggingSatBright = false;
   private static final int PICKER_WIDTH = 180;
   private static final int PICKER_HEIGHT = 150;
   private static final int HUE_BAR_HEIGHT = 16;
   private static final int SB_AREA_HEIGHT = 100;
   private static final int SB_RESOLUTION = 16;
   private static final int HUE_SEGMENTS = 24;

   public ColorPicker(int x, int y, int width, int height, String label, Color initialColor, Consumer<Color> onChange) {
      super(x, y, width, height);
      this.label = label;
      this.color = initialColor;
      this.onChange = onChange;
      this.valueEditor = ValueEditor.hex(() -> this.color.getRGB(), (argb) -> {
         this.setColor(new Color(argb, true));
         if (onChange != null) {
            onChange.accept(this.color);
         }

      });
      float[] hsb = Color.RGBtoHSB(this.color.getRed(), this.color.getGreen(), this.color.getBlue(), (float[])null);
      this.hue = hsb[0];
      this.saturation = hsb[1];
      this.brightness = hsb[2];
   }

   public void render(class_332 graphics, int mouseX, int mouseY, float delta) {
      this.hovered = this.isHovered((double)mouseX, (double)mouseY);
      long now = System.currentTimeMillis();
      float dt = (float)(now - this.lastUpdate) / 1000.0F;
      this.lastUpdate = now;
      float targetHover = this.hovered ? 1.0F : 0.0F;
      this.hoverProgress = AnimationUtils.smoothDelta(this.hoverProgress, targetHover, 0.4F, dt * 60.0F);
      float targetExpand = this.expanded ? 1.0F : 0.0F;
      this.expandProgress = AnimationUtils.smoothDelta(this.expandProgress, targetExpand, 0.3F, dt * 60.0F);
      class_310 mc = class_310.method_1551();
      if (this.hoverProgress > 0.01F && !this.expanded) {
         int bgAlpha = (int)(15.0F * this.hoverProgress);
         TgClientUI.squareRect(graphics, this.x, this.y, this.width, this.height, 4, TgClientUI.withAlpha(-265935322, bgAlpha));
      }

      String displayLabel = this.fitText(mc, Theme.formatSettingName(this.label), this.width / 2 - 24);
      int labelColor = TgClientUI.blend(-7303024, -723724, this.hoverProgress);
      this.drawUiText(graphics, mc, displayLabel, this.x + 12, this.centeredTextY(mc, this.y, this.height), labelColor);
      int previewSize = 24;
      int previewX = this.x + this.width - previewSize - 12;
      int previewY = this.y + (this.height - previewSize) / 2;
      int checkSize = 6;

      for(int cx = 0; cx < previewSize / checkSize; ++cx) {
         for(int cy = 0; cy < previewSize / checkSize; ++cy) {
            int checkColor = (cx + cy) % 2 == 0 ? -8355712 : -12566464;
            graphics.method_25294(previewX + cx * checkSize, previewY + cy * checkSize, previewX + (cx + 1) * checkSize, previewY + (cy + 1) * checkSize, checkColor);
         }
      }

      graphics.method_25294(previewX, previewY, previewX + previewSize, previewY + previewSize, this.color.getRGB() | -16777216);
      int borderColor = TgClientUI.blend(-13421773, -11633665, this.hoverProgress);
      TgClientUI.outline(graphics, previewX - 1, previewY - 1, previewSize + 2, previewSize + 2, borderColor);
      String hexValue = String.format("#%02X%02X%02X", this.color.getRed(), this.color.getGreen(), this.color.getBlue());
      int hexX = previewX - this.uiTextWidth(mc, hexValue) - 8;
      this.valueEditor.beginFrame();
      this.drawHex(graphics, mc, hexX, this.y + 4);
      if (this.expandProgress > 0.01F) {
         this.renderExpandedPicker(graphics, mouseX, mouseY, mc);
      }

   }

   private void renderExpandedPicker(class_332 graphics, int mouseX, int mouseY, class_310 mc) {
      int pickerX = this.x + this.width - 180 - 12;
      int pickerY = this.popupY(170);
      int animatedHeight = (int)(150.0F * this.expandProgress);
      int alpha = (int)(255.0F * this.expandProgress);
      TgClientUI.squareRect(graphics, pickerX - 4, pickerY - 4, 188, animatedHeight + 8, 5, TgClientUI.withAlpha(-434760170, alpha));
      graphics.method_25294(pickerX - 4, pickerY - 4, pickerX + 180 + 4, pickerY - 2, TgClientUI.withAlpha(-11633665, alpha));
      if (!(this.expandProgress < 0.3F)) {
         int sbWidth = 180;
         int sbHeight = 100;
         this.renderSaturationBrightnessGradient(graphics, pickerX, pickerY, sbWidth, sbHeight);
         TgClientUI.outline(graphics, pickerX - 1, pickerY - 1, sbWidth + 2, sbHeight + 2, -13421773);
         int selectorX = pickerX + (int)(this.saturation * (float)sbWidth);
         int selectorY = pickerY + (int)((1.0F - this.brightness) * (float)sbHeight);
         graphics.method_25294(selectorX - 5, selectorY - 1, selectorX + 5, selectorY + 2, -1);
         graphics.method_25294(selectorX - 1, selectorY - 5, selectorX + 2, selectorY + 5, -1);
         graphics.method_25294(selectorX - 4, selectorY, selectorX + 4, selectorY + 1, -16777216);
         graphics.method_25294(selectorX, selectorY - 4, selectorX + 1, selectorY + 4, -16777216);
         int hueY = pickerY + sbHeight + 8;
         this.renderHueGradient(graphics, pickerX, hueY, sbWidth, 16);
         TgClientUI.outline(graphics, pickerX - 1, hueY - 1, sbWidth + 2, 18, -13421773);
         int hueSelectorX = pickerX + (int)(this.hue * (float)sbWidth);
         graphics.method_25294(hueSelectorX - 2, hueY - 2, hueSelectorX + 3, hueY + 16 + 2, -1);
         graphics.method_25294(hueSelectorX - 1, hueY - 1, hueSelectorX + 2, hueY + 16 + 1, -16777216);
         graphics.method_25294(hueSelectorX, hueY, hueSelectorX + 1, hueY + 16, Color.HSBtoRGB(this.hue, 1.0F, 1.0F) | -16777216);
         int previewY2 = hueY + 16 + 8;
         graphics.method_25294(pickerX, previewY2, pickerX + 40, previewY2 + 18, this.color.getRGB() | -16777216);
         TgClientUI.outline(graphics, pickerX - 1, previewY2 - 1, 42, 20, -13421773);
         this.drawHex(graphics, mc, pickerX + 48, previewY2);
      }
   }

   private void renderSaturationBrightnessGradient(class_332 graphics, int x, int y, int width, int height) {
      int cellWidth = width / 16;
      int cellHeight = height / 16;

      for(int row = 0; row < 16; ++row) {
         for(int col = 0; col < 16; ++col) {
            int x1 = x + col * cellWidth;
            int y1 = y + row * cellHeight;
            int x2 = col == 15 ? x + width : x1 + cellWidth;
            int y2 = row == 15 ? y + height : y1 + cellHeight;
            float s = ((float)col + 0.5F) / 16.0F;
            float b = 1.0F - ((float)row + 0.5F) / 16.0F;
            int cellColor = Color.HSBtoRGB(this.hue, s, b) | -16777216;
            graphics.method_25294(x1, y1, x2, y2, cellColor);
         }
      }

   }

   private void renderHueGradient(class_332 graphics, int x, int y, int width, int height) {
      int segmentWidth = width / 24;

      for(int i = 0; i < 24; ++i) {
         int x1 = x + i * segmentWidth;
         int x2 = i == 23 ? x + width : x1 + segmentWidth;
         float h = ((float)i + 0.5F) / 24.0F;
         int segColor = Color.HSBtoRGB(h, 1.0F, 1.0F) | -16777216;
         graphics.method_25294(x1, y, x2, y + height, segColor);
      }

   }

   public boolean mouseClicked(class_11909 event, boolean bl) {
      double mouseX = event.comp_4798();
      double mouseY = event.comp_4799();
      int button = event.method_74245();
      if (button != 0) {
         return false;
      } else if (this.valueEditor.click(mouseX, mouseY)) {
         return true;
      } else if (this.expanded && this.expandProgress > 0.9F) {
         int pickerX = this.x + this.width - 180 - 12;
         int pickerY = this.popupY(170);
         int sbWidth = 180;
         int sbHeight = 100;
         int hueY = pickerY + sbHeight + 8;
         if (mouseX >= (double)pickerX && mouseX <= (double)(pickerX + sbWidth) && mouseY >= (double)pickerY && mouseY <= (double)(pickerY + sbHeight)) {
            this.draggingSatBright = true;
            this.updateSaturationBrightness(mouseX, mouseY, pickerX, pickerY, sbWidth, sbHeight);
            return true;
         } else if (mouseX >= (double)pickerX && mouseX <= (double)(pickerX + sbWidth) && mouseY >= (double)hueY && mouseY <= (double)(hueY + 16)) {
            this.draggingHue = true;
            this.updateHue(mouseX, pickerX, sbWidth);
            return true;
         } else if (!(mouseX < (double)(pickerX - 4)) && !(mouseX > (double)(pickerX + 180 + 4)) && !(mouseY < (double)(pickerY - 4)) && !(mouseY > (double)(pickerY + 150 + 4))) {
            return true;
         } else {
            this.expanded = false;
            return true;
         }
      } else if (this.isHovered((double)((int)mouseX), (double)((int)mouseY))) {
         this.expanded = !this.expanded;
         return true;
      } else {
         return false;
      }
   }

   public boolean mouseDragged(class_11909 event, double deltaX, double deltaY) {
      double mouseX = event.comp_4798();
      double mouseY = event.comp_4799();
      int button = event.method_74245();
      if (button != 0) {
         return false;
      } else {
         int pickerX = this.x + this.width - 180 - 12;
         int pickerY = this.popupY(170);
         int sbWidth = 180;
         int sbHeight = 100;
         if (this.draggingSatBright) {
            this.updateSaturationBrightness(mouseX, mouseY, pickerX, pickerY, sbWidth, sbHeight);
            return true;
         } else if (this.draggingHue) {
            this.updateHue(mouseX, pickerX, sbWidth);
            return true;
         } else {
            return false;
         }
      }
   }

   public boolean mouseReleased(class_11909 event) {
      this.draggingHue = false;
      this.draggingSatBright = false;
      return false;
   }

   private void updateSaturationBrightness(double mouseX, double mouseY, int pickerX, int pickerY, int sbWidth, int sbHeight) {
      this.saturation = (float)Math.max((double)0.0F, Math.min((double)1.0F, (mouseX - (double)pickerX) / (double)sbWidth));
      this.brightness = (float)Math.max((double)0.0F, Math.min((double)1.0F, (double)1.0F - (mouseY - (double)pickerY) / (double)sbHeight));
      this.updateColor();
   }

   private void updateHue(double mouseX, int pickerX, int hueWidth) {
      this.hue = (float)Math.max((double)0.0F, Math.min((double)1.0F, (mouseX - (double)pickerX) / (double)hueWidth));
      this.updateColor();
   }

   private void updateColor() {
      int rgb = Color.HSBtoRGB(this.hue, this.saturation, this.brightness);
      this.color = new Color(this.color.getAlpha() << 24 | rgb & 16777215, true);
      if (this.onChange != null) {
         this.onChange.accept(this.color);
      }

   }

   public int getHeight() {
      return this.expanded && this.expandProgress > 0.5F ? this.height + 150 + 8 : this.height;
   }

   public boolean isExpanded() {
      return this.expanded;
   }

   public void closeOverlay() {
      super.closeOverlay();
      this.expanded = false;
      this.expandProgress = 0.0F;
      this.draggingHue = this.draggingSatBright = false;
   }

   public Color getColor() {
      return this.color;
   }

   private void drawHex(class_332 graphics, class_310 mc, int left, int top) {
      String text = this.valueEditor.display(left, top, this.uiTextWidth(mc, "#FFFFFF"), 20, (rx, ry, rw, rh, c) -> TgClientUI.rect(graphics, rx, ry, rw, rh, c));
      this.drawUiText(graphics, mc, text, left, this.centeredTextY(mc, top, 20), -723724);
   }

   public void setColor(Color color) {
      this.color = color;
      float[] hsb = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), (float[])null);
      this.hue = hsb[0];
      this.saturation = hsb[1];
      this.brightness = hsb[2];
   }
}
