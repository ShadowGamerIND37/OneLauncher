package net.tgclient.hud.modules.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.gui.DisplaySpace;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.modules.settings.ColorSetting;
import net.tgclient.hud.modules.settings.ModeSetting;
import net.tgclient.hud.modules.settings.NumberSetting;
import net.minecraft.class_332;

@Environment(EnvType.CLIENT)
public class Crosshair extends Module {
   private final ModeSetting style = (ModeSetting)this.register(new ModeSetting("style", "Crosshair style", "cross", new String[]{"cross", "dot", "circle", "square"}));
   private final NumberSetting size = (NumberSetting)this.register(new NumberSetting("size", "Crosshair size", (double)6.0F, (double)1.0F, (double)30.0F, (double)1.0F));
   private final NumberSetting thickness = (NumberSetting)this.register(new NumberSetting("thickness", "Line thickness", (double)1.0F, (double)0.5F, (double)10.0F, (double)0.5F));
   private final NumberSetting gap = (NumberSetting)this.register(new NumberSetting("gap", "Center gap", (double)2.0F, (double)0.0F, (double)15.0F, (double)1.0F));
   private final ColorSetting color = (ColorSetting)this.register(new ColorSetting("color", "Crosshair color", 255, 255, 255));

   public Crosshair() {
      super("Crosshair", "Custom crosshair replacement", Category.RENDER);
      this.gap.visibleWhen(() -> this.style.is("cross"));
      this.thickness.visibleWhen(() -> !this.style.is("circle"));
   }

   public void onRender(class_332 graphics, float tickDelta) {
      if (this.isInGame()) {
         if (mc.field_1690.method_31044().method_31034()) {
            int centerX = DisplaySpace.width() / 2;
            int centerY = DisplaySpace.height() / 2;
            int crosshairColor = this.color.getRGB() | -16777216;
            int sizeVal = this.size.getIntValue();
            float thicknessVal = ((Double)this.thickness.getValue()).floatValue();
            int gapVal = this.gap.getIntValue();
            switch ((String)this.style.getValue()) {
               case "cross":
                  int halfThick = Math.max(1, (int)Math.ceil((double)(thicknessVal / 2.0F)));
                  int thickOffset = thicknessVal < 1.0F ? 0 : halfThick - 1;
                  graphics.method_25294(centerX - thickOffset, centerY - sizeVal - gapVal, centerX + halfThick, centerY - gapVal, crosshairColor);
                  graphics.method_25294(centerX - thickOffset, centerY + gapVal + 1, centerX + halfThick, centerY + sizeVal + gapVal + 1, crosshairColor);
                  graphics.method_25294(centerX - sizeVal - gapVal, centerY - thickOffset, centerX - gapVal, centerY + halfThick, crosshairColor);
                  graphics.method_25294(centerX + gapVal + 1, centerY - thickOffset, centerX + sizeVal + gapVal + 1, centerY + halfThick, crosshairColor);
                  break;
               case "dot":
                  int dotSize = Math.max(1, (int)thicknessVal);
                  int dotHalf = dotSize / 2;
                  graphics.method_25294(centerX - dotHalf, centerY - dotHalf, centerX + dotSize - dotHalf, centerY + dotSize - dotHalf, crosshairColor);
                  break;
               case "circle":
                  this.drawCircleOutline(graphics, centerX, centerY, sizeVal, crosshairColor);
                  break;
               case "square":
                  int squareThick = Math.max(1, (int)thicknessVal);
                  graphics.method_25294(centerX - sizeVal, centerY - sizeVal, centerX + sizeVal, centerY - sizeVal + squareThick, crosshairColor);
                  graphics.method_25294(centerX - sizeVal, centerY + sizeVal - squareThick, centerX + sizeVal, centerY + sizeVal, crosshairColor);
                  graphics.method_25294(centerX - sizeVal, centerY - sizeVal, centerX - sizeVal + squareThick, centerY + sizeVal, crosshairColor);
                  graphics.method_25294(centerX + sizeVal - squareThick, centerY - sizeVal, centerX + sizeVal, centerY + sizeVal, crosshairColor);
            }

         }
      }
   }

   private void drawCircleOutline(class_332 graphics, int centerX, int centerY, int radius, int color) {
      int segments = Math.max(16, radius * 4);
      double angleStep = (Math.PI * 2D) / (double)segments;

      for(int i = 0; i < segments; ++i) {
         double angle = (double)i * angleStep;
         int x = centerX + (int)(Math.cos(angle) * (double)radius);
         int y = centerY + (int)(Math.sin(angle) * (double)radius);
         graphics.method_25294(x, y, x + 1, y + 1, color);
      }

   }
}
