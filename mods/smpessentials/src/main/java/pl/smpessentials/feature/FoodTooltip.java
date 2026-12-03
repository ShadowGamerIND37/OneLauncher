package pl.smpessentials.feature;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_10712;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1836;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_2960;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_4174;
import net.minecraft.class_5223;
import net.minecraft.class_5224;
import net.minecraft.class_5481;
import net.minecraft.class_5684;
import net.minecraft.class_7417;
import net.minecraft.class_8828;
import net.minecraft.class_9334;
import pl.smpessentials.gui.Draw;
import pl.smpessentials.module.Modules;

public class FoodTooltip {
   public static void onTooltip(class_1799 stack, class_1792.class_9635 context, class_1836 flag, List<class_2561> lines) {
      if (stack != null && lines != null && !stack.method_7960()) {
         if (Modules.SATURATION.enabled && Modules.SATURATION_TOOLTIP.value) {
            if (flag.method_47370() || !((class_10712)stack.method_58695(class_9334.field_56400, class_10712.field_56318)).comp_3600()) {
               if (AppleSkin.isFood(stack)) {
                  Overlay overlay = new Overlay(stack);
                  if (overlay.hungerBars > 0) {
                     try {
                        lines.add(new Line(overlay));
                     } catch (UnsupportedOperationException var6) {
                     }

                  }
               }
            }
         }
      }
   }

   public static class Line implements class_2561, class_5481 {
      public static final List<class_2561> NO_SIBLINGS = new ArrayList();
      public final Overlay overlay;

      public Line(Overlay overlay) {
         this.overlay = overlay;
      }

      public class_2583 method_10866() {
         return class_2583.field_24360;
      }

      public class_7417 method_10851() {
         return class_8828.field_46625;
      }

      public List<class_2561> method_10855() {
         return NO_SIBLINGS;
      }

      public class_5481 method_30937() {
         return this;
      }

      public boolean accept(class_5224 sink) {
         return class_5223.method_27476(this, this.method_10866(), sink);
      }
   }

   public static class Overlay implements class_5684 {
      public final class_1799 stack;
      public final class_4174 food;
      public int hungerBars;
      public String hungerBarsText;
      public int saturationBars;
      public String saturationBarsText;

      public Overlay(class_1799 stack) {
         this.stack = stack;
         this.food = (class_4174)stack.method_58694(class_9334.field_50075);
         int hunger = this.food.comp_2491();
         float saturation = this.food.comp_2492();
         this.hungerBars = (int)Math.ceil((double)((float)Math.abs(hunger) / 2.0F));
         if (this.hungerBars > 10) {
            this.hungerBarsText = "x" + (hunger < 0 ? -1 : 1) * this.hungerBars;
            this.hungerBars = 1;
         }

         this.saturationBars = (int)Math.ceil((double)(Math.abs(saturation) / 2.0F));
         if (this.saturationBars > 10 || this.saturationBars == 0) {
            this.saturationBarsText = "x" + (saturation < 0.0F ? -1 : 1) * this.saturationBars;
            this.saturationBars = 1;
         }

      }

      public int method_32661(class_327 font) {
         return 20;
      }

      public int method_32664(class_327 font) {
         int hungerLength = this.hungerBars * 9 + (this.hungerBarsText != null ? font.method_1727(this.hungerBarsText) : 0);
         int saturationLength = this.saturationBars * 7 + (this.saturationBarsText != null ? font.method_1727(this.saturationBarsText) : 0);
         return Math.max(hungerLength, saturationLength);
      }

      public void method_32666(class_327 font, int toolTipX, int toolTipY, int width, int height, class_332 graphics) {
         int hunger = this.food.comp_2491();
         boolean rotten = AppleSkin.isRotten(this.stack);
         int x = toolTipX + (this.hungerBars - 1) * 9;
         int y = toolTipY;
         int faint = AppleSkin.argb(0.25F);

         for(int i = 0; i < this.hungerBars * 2; i += 2) {
            Draw.sprite(graphics, AppleSkin.FOOD_EMPTY, x, y, 9, 9);
            boolean half = hunger - 1 == i;
            class_2960 icon = half ? (rotten ? AppleSkin.FOOD_HALF_HUNGER : AppleSkin.FOOD_HALF) : (rotten ? AppleSkin.FOOD_FULL_HUNGER : AppleSkin.FOOD_FULL);
            Draw.sprite(graphics, icon, x, y, 9, 9, faint);
            if (hunger > i) {
               Draw.sprite(graphics, icon, x, y, 9, 9);
            }

            x -= 9;
         }

         if (this.hungerBarsText != null) {
            x += 18;
            Draw.push(graphics);
            Draw.translate(graphics, (float)x, (float)y);
            Draw.scale(graphics, 0.75F, 0.75F);
            Draw.text(graphics, font, (String)this.hungerBarsText, 2, 2, -5592406, true);
            Draw.pop(graphics);
         }

         x = toolTipX + (this.saturationBars - 1) * 7;
         y += 10;
         float saturation = this.food.comp_2492();
         float absSaturation = Math.abs(saturation);

         for(int i = 0; i < this.saturationBars * 2; i += 2) {
            float effective = (absSaturation - (float)i) / 2.0F;
            boolean faded = absSaturation <= (float)i;
            int color = AppleSkin.argb(faded ? 0.5F : 1.0F);
            int u = effective >= 1.0F ? 21 : (effective > 0.5F ? 14 : (effective > 0.25F ? 7 : (effective > 0.0F ? 0 : 28)));
            Draw.blit(graphics, AppleSkin.ICONS, x, y, (float)u, saturation >= 0.0F ? 27.0F : 34.0F, 7, 7, 256, 256, color);
            x -= 7;
         }

         if (this.saturationBarsText != null) {
            x += 14;
            Draw.push(graphics);
            Draw.translate(graphics, (float)x, (float)y);
            Draw.scale(graphics, 0.75F, 0.75F);
            Draw.text(graphics, font, (String)this.saturationBarsText, 2, 1, -5592406, true);
            Draw.pop(graphics);
         }

      }
   }
}
