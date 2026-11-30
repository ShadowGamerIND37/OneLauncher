package net.tgclient.hud.gui.components;

import java.util.Objects;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.gui.TgClientFonts;
import net.tgclient.hud.gui.TgClientUI;
import net.tgclient.hud.input.ValueEditor;
import net.tgclient.hud.layout.NumericSliderLayout;
import net.tgclient.hud.render.AnimationUtils;
import net.tgclient.hud.render.Theme;
import net.minecraft.class_11909;
import net.minecraft.class_310;
import net.minecraft.class_332;

@Environment(EnvType.CLIENT)
public class Slider extends UIComponent {
   private final int valueWidth;
   private final String label;
   private double value;
   private final double min;
   private final double max;
   private final double step;
   private final Consumer<Double> onChange;
   private boolean dragging = false;
   private float hoverProgress;
   private float handleScale = 1.0F;
   private long lastUpdate = System.currentTimeMillis();

   public Slider(int x, int y, int width, int height, String label, double value, double min, double max, double step, Consumer<Double> onChange) {
      super(x, y, width, height);
      this.label = label;
      this.value = value;
      this.min = min;
      this.max = max;
      this.step = step;
      this.onChange = onChange;
      this.valueEditor = ValueEditor.number(() -> this.value, min, max, step, (next) -> {
         this.value = next;
         if (onChange != null) {
            onChange.accept(next);
         }

      });
      class_310 mc = class_310.method_1551();
      this.valueWidth = Math.max(this.uiTextWidth(mc, this.formatValue(min)), this.uiTextWidth(mc, this.formatValue(max))) + this.uiTextWidth(mc, this.formatValue(step));
      Objects.requireNonNull(mc.field_1772);
      this.height = Math.max(32, Math.round(9.0F * TgClientFonts.bodyScale()) + 10);
   }

   public void render(class_332 graphics, int mouseX, int mouseY, float delta) {
      this.hovered = this.isHovered((double)mouseX, (double)mouseY);
      long now = System.currentTimeMillis();
      float dt = (float)(now - this.lastUpdate) / 1000.0F;
      this.lastUpdate = now;
      this.hoverProgress = AnimationUtils.smoothDelta(this.hoverProgress, !this.hovered && !this.dragging ? 0.0F : 1.0F, 0.4F, dt * 60.0F);
      float targetScale = this.dragging ? 1.3F : (this.hovered ? 1.15F : 1.0F);
      this.handleScale = AnimationUtils.smoothDelta(this.handleScale, targetScale, 0.35F, dt * 60.0F);
      class_310 mc = class_310.method_1551();
      if (this.hoverProgress > 0.01F) {
         int bgAlpha = (int)(15.0F * this.hoverProgress);
         TgClientUI.squareRect(graphics, this.x, this.y, this.width, this.height, 4, TgClientUI.withAlpha(-265935322, bgAlpha));
      }

      String displayLabel = this.fitText(mc, Theme.formatSettingName(this.label), this.width / 2 - 24);
      int labelColor = TgClientUI.blend(-7303024, -723724, this.hoverProgress);
      this.drawUiText(graphics, mc, displayLabel, this.x + 12, this.centeredTextY(mc, this.y, this.height), labelColor);
      int valueColor = this.dragging ? -11633665 : -7303024;
      this.valueEditor.beginFrame();
      int valueX = this.x + this.width - Math.max(40, this.valueWidth) - 12;
      this.drawUiText(graphics, mc, this.valueEditor.display(valueX, this.y + 4, Math.max(40, this.valueWidth), this.height - 8, (rx, ry, rw, rh, c) -> TgClientUI.rect(graphics, rx, ry, rw, rh, c), (text) -> this.uiTextWidth(mc, text)), valueX, this.centeredTextY(mc, this.y, this.height), valueColor);
      int trackY = this.y + this.height / 2 - 3;
      int trackHeight = 6;
      int trackPadding = NumericSliderLayout.compactTrackX(this.width);
      int trackWidth = NumericSliderLayout.compactTrackWidth(this.width, this.valueWidth);
      int fillWidth = Theme.sliderTrack((bx, by, bw, bh, color) -> TgClientUI.rect(graphics, bx, by, bw, bh, color), this.x + trackPadding, trackY, trackWidth, trackHeight, (this.value - this.min) / (this.max - this.min));
      int handleBaseSize = 10;
      int handleSize = (int)((float)handleBaseSize * this.handleScale);
      int handleX = this.x + trackPadding + fillWidth;
      int handleCenterY = trackY + trackHeight / 2;
      int handleColor = this.dragging ? -4426718 : -723724;
      TgClientUI.rect(graphics, handleX - handleSize / 2, handleCenterY - handleSize / 2, handleSize, handleSize, handleColor);
   }

   public boolean mouseClicked(class_11909 event, boolean bl) {
      if (event.method_74245() == 0 && this.valueEditor.click(event.comp_4798(), event.comp_4799())) {
         return true;
      } else if (super.mouseClicked(event, bl) && event.method_74245() == 0) {
         if (event.comp_4798() < (double)(this.x + this.width / 2)) {
            return false;
         } else {
            this.dragging = true;
            this.updateValue(event.comp_4798());
            return true;
         }
      } else {
         return false;
      }
   }

   public boolean mouseReleased(class_11909 event) {
      this.dragging = false;
      return false;
   }

   public boolean mouseDragged(class_11909 event, double deltaX, double deltaY) {
      if (this.dragging) {
         this.updateValue(event.comp_4798());
         return true;
      } else {
         return false;
      }
   }

   private void updateValue(double mouseX) {
      int trackPadding = NumericSliderLayout.compactTrackX(this.width);
      int trackWidth = NumericSliderLayout.compactTrackWidth(this.width, this.valueWidth);
      double percent = Math.max((double)0.0F, Math.min((double)1.0F, (mouseX - (double)this.x - (double)trackPadding) / (double)trackWidth));
      double newValue = this.min + (this.max - this.min) * percent;
      newValue = (double)Math.round(newValue / this.step) * this.step;
      this.value = Math.max(this.min, Math.min(this.max, newValue));
      if (this.onChange != null) {
         this.onChange.accept(this.value);
      }

   }

   public double getValue() {
      return this.value;
   }

   private String formatValue(double number) {
      return NumericSliderLayout.format(number, this.step);
   }

   public void setValue(double value) {
      this.value = Math.max(this.min, Math.min(this.max, value));
   }
}
