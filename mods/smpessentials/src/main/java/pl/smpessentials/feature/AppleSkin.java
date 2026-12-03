package pl.smpessentials.feature;

import java.util.Random;
import net.minecraft.class_10124;
import net.minecraft.class_10132;
import net.minecraft.class_10134;
import net.minecraft.class_1132;
import net.minecraft.class_1267;
import net.minecraft.class_1291;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_1657;
import net.minecraft.class_1702;
import net.minecraft.class_1799;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3222;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_4081;
import net.minecraft.class_4174;
import net.minecraft.class_9334;
import pl.smpessentials.gui.Draw;
import pl.smpessentials.mixin.FoodDataAccessor;
import pl.smpessentials.module.Modules;

public class AppleSkin {
   public static final class_2960 ICONS = class_2960.method_60655("smpessentials", "textures/gui/appleskin_icons.png");
   public static final class_2960 FOOD_EMPTY = class_2960.method_60656("hud/food_empty");
   public static final class_2960 FOOD_HALF = class_2960.method_60656("hud/food_half");
   public static final class_2960 FOOD_FULL = class_2960.method_60656("hud/food_full");
   public static final class_2960 FOOD_EMPTY_HUNGER = class_2960.method_60656("hud/food_empty_hunger");
   public static final class_2960 FOOD_HALF_HUNGER = class_2960.method_60656("hud/food_half_hunger");
   public static final class_2960 FOOD_FULL_HUNGER = class_2960.method_60656("hud/food_full_hunger");
   public static final float MAX_EXHAUSTION = 4.0F;
   public static final float REGEN_EXHAUSTION_INCREMENT = 6.0F;
   public static final int[] FOOD_X = new int[10];
   public static final int[] FOOD_Y = new int[10];
   public static final Random RANDOM = new Random();
   public static int foodIcons;
   public static float flashAlpha;
   public static float unclampedFlashAlpha;
   public static int alphaDirection = 1;
   public static boolean naturalRegeneration = true;

   public static boolean active() {
      return Modules.SATURATION.enabled;
   }

   public static boolean anyOverlay() {
      return Modules.SATURATION_FOOD_PREVIEW.value || Modules.SATURATION_OVERLAY.value || Modules.SATURATION_HEALTH_PREVIEW.value;
   }

   public static int argb(float alpha) {
      return class_3532.method_15357((double)alpha * (double)255.0F) << 24 | 16777215;
   }

   public static boolean isFood(class_1799 stack) {
      return stack.method_57826(class_9334.field_50075) && stack.method_57826(class_9334.field_53964);
   }

   public static boolean canConsume(class_1657 player, class_1799 stack) {
      class_4174 food = (class_4174)stack.method_58694(class_9334.field_50075);
      return food != null && player.method_7332(food.comp_2493());
   }

   public static class_1799 heldFood(class_1657 player) {
      class_1799 main = player.method_6047();
      if (isFood(main) && canConsume(player, main)) {
         return main;
      } else {
         class_1799 off = player.method_6079();
         return Modules.SATURATION_OFFHAND.value && isFood(off) && canConsume(player, off) ? off : class_1799.field_8037;
      }
   }

   public static boolean isRotten(class_1799 stack) {
      class_10124 consumable = (class_10124)stack.method_58694(class_9334.field_53964);
      if (consumable == null) {
         return false;
      } else {
         for(class_10134 effect : consumable.comp_3089()) {
            if (effect instanceof class_10132) {
               class_10132 apply = (class_10132)effect;

               for(class_1293 instance : apply.comp_3094()) {
                  if (((class_1291)instance.method_5579().comp_349()).method_18792() == class_4081.field_18272) {
                     return true;
                  }
               }
            }
         }

         return false;
      }
   }

   public static void tick(class_310 minecraft) {
      unclampedFlashAlpha += (float)alphaDirection * 0.125F;
      if (unclampedFlashAlpha >= 1.5F) {
         alphaDirection = -1;
      } else if (unclampedFlashAlpha <= -0.5F) {
         alphaDirection = 1;
      }

      float maxAlpha = (float)class_3532.method_15350(Modules.SATURATION_FLASH.value / (double)100.0F, (double)0.0F, (double)1.0F);
      flashAlpha = class_3532.method_15363(unclampedFlashAlpha, 0.0F, 1.0F) * maxAlpha;
   }

   public static void resetFlash() {
      unclampedFlashAlpha = 0.0F;
      flashAlpha = 0.0F;
      alphaDirection = 1;
   }

   public static float exhaustion(class_1657 player) {
      class_1132 server = class_310.method_1551().method_1576();
      if (server != null) {
         class_3222 serverPlayer = server.method_3760().method_14602(player.method_5667());
         if (serverPlayer != null) {
            return ((FoodDataAccessor)serverPlayer.method_7344()).smpe$getExhaustionLevel();
         }
      }

      return ((FoodDataAccessor)player.method_7344()).smpe$getExhaustionLevel();
   }

   public static void beforeFood(class_332 graphics, class_1657 player, int top, int right) {
      foodIcons = 0;
      if (active() && Modules.SATURATION_EXHAUSTION.value) {
         float ratio = Math.min(1.0F, Math.max(0.0F, exhaustion(player) / 4.0F));
         int width = (int)(ratio * 81.0F);
         Draw.blit(graphics, ICONS, right - width, top, (float)(81 - width), 18.0F, width, 9, 256, 256, argb(0.75F));
      }
   }

   public static void recordFoodIcon(int x, int y) {
      if (foodIcons < FOOD_X.length) {
         FOOD_X[foodIcons] = x;
         FOOD_Y[foodIcons] = y;
         ++foodIcons;
      }
   }

   public static void afterFood(class_332 graphics, class_1657 player, int top, int right) {
      if (active() && anyOverlay()) {
         for(int i = foodIcons; i < FOOD_X.length; ++i) {
            FOOD_X[i] = right - i * 8 - 9;
            FOOD_Y[i] = top;
         }

         class_1702 stats = player.method_7344();
         float saturation = stats.method_7589();
         int foodLevel = stats.method_7586();
         if (Modules.SATURATION_OVERLAY.value) {
            drawSaturation(graphics, 0.0F, saturation, 1.0F);
         }

         class_1799 held = heldFood(player);
         if (held.method_7960()) {
            resetFlash();
         } else if (Modules.SATURATION_FOOD_PREVIEW.value) {
            class_4174 food = (class_4174)held.method_58694(class_9334.field_50075);
            int hunger = food.comp_2491();
            float saturationIncrement = food.comp_2492();
            drawHunger(graphics, hunger, foodLevel, flashAlpha, isRotten(held));
            int newFood = foodLevel + hunger;
            float newSaturation = saturation + saturationIncrement;
            if (Modules.SATURATION_OVERLAY.value) {
               float gained = newSaturation > (float)newFood ? (float)newFood - saturation : saturationIncrement;
               drawSaturation(graphics, gained, saturation, flashAlpha);
            }

         }
      }
   }

   public static void drawSaturation(class_332 graphics, float gained, float saturation, float alpha) {
      if (!(saturation + gained < 0.0F)) {
         int color = argb(alpha);
         float modified = Math.max(0.0F, Math.min(saturation + gained, 20.0F));
         int start = gained != 0.0F ? (int)Math.max(saturation / 2.0F, 0.0F) : 0;
         int end = (int)Math.ceil((double)(modified / 2.0F));

         for(int i = start; i < end && i < FOOD_X.length; ++i) {
            float effective = modified / 2.0F - (float)i;
            int u = effective >= 1.0F ? 27 : (effective > 0.5F ? 18 : (effective > 0.25F ? 9 : 0));
            Draw.blit(graphics, ICONS, FOOD_X[i], FOOD_Y[i], (float)u, 0.0F, 9, 9, 256, 256, color);
         }

      }
   }

   public static void drawHunger(class_332 graphics, int restored, int foodLevel, float alpha, boolean rotten) {
      if (restored > 0) {
         int color = argb(alpha);
         int background = argb(alpha * 0.25F);
         int modifiedFood = Math.max(0, Math.min(20, foodLevel + restored));
         int start = Math.max(0, foodLevel / 2);
         int end = (int)Math.ceil((double)((float)modifiedFood / 2.0F));

         for(int i = start; i < end && i < FOOD_X.length; ++i) {
            int x = FOOD_X[i];
            int y = FOOD_Y[i];
            Draw.sprite(graphics, rotten ? FOOD_EMPTY_HUNGER : FOOD_EMPTY, x, y, 9, 9, background);
            boolean half = i * 2 + 1 == modifiedFood;
            class_2960 icon = half ? (rotten ? FOOD_HALF_HUNGER : FOOD_HALF) : (rotten ? FOOD_FULL_HUNGER : FOOD_FULL);
            Draw.sprite(graphics, icon, x, y, 9, 9, color);
         }

      }
   }

   public static boolean showEstimatedHealth(class_1657 player) {
      if (!Modules.SATURATION_HEALTH_PREVIEW.value) {
         return false;
      } else if (player.method_73183().method_8407() == class_1267.field_5801) {
         return false;
      } else if (player.method_7344().method_7586() >= 18) {
         return false;
      } else {
         return !player.method_6059(class_1294.field_5899) && !player.method_6059(class_1294.field_5920) && !player.method_6059(class_1294.field_5924);
      }
   }

   public static float estimatedHealthIncrement(class_1657 player, class_1799 stack) {
      if (!player.method_7317()) {
         return 0.0F;
      } else {
         class_4174 food = (class_4174)stack.method_58694(class_9334.field_50075);
         class_1702 stats = player.method_7344();
         int foodLevel = Math.min(stats.method_7586() + food.comp_2491(), 20);
         float increment = 0.0F;
         if ((float)foodLevel >= 18.0F && naturalRegeneration) {
            float saturationLevel = Math.min(stats.method_7589() + food.comp_2492(), (float)foodLevel);
            increment = estimatedHealthIncrement(foodLevel, saturationLevel, exhaustion(player));
         }

         class_10124 consumable = (class_10124)stack.method_58694(class_9334.field_53964);
         if (consumable == null) {
            return increment;
         } else {
            for(class_10134 effect : consumable.comp_3089()) {
               if (effect instanceof class_10132) {
                  class_10132 apply = (class_10132)effect;

                  for(class_1293 instance : apply.comp_3094()) {
                     if (instance.method_5579() == class_1294.field_5924) {
                        increment += (float)Math.floor((double)(instance.method_5584() / Math.max(50 >> instance.method_5578(), 1)));
                        break;
                     }
                  }
               }
            }

            return increment;
         }
      }
   }

   public static float estimatedHealthIncrement(int foodLevel, float saturationLevel, float exhaustionLevel) {
      float health = 0.0F;
      if (Float.isFinite(exhaustionLevel) && Float.isFinite(saturationLevel)) {
         while(foodLevel >= 18) {
            while(exhaustionLevel > 4.0F) {
               exhaustionLevel -= 4.0F;
               if (saturationLevel > 0.0F) {
                  saturationLevel = Math.max(saturationLevel - 1.0F, 0.0F);
               } else {
                  --foodLevel;
               }
            }

            if (foodLevel >= 20 && Float.compare(saturationLevel, Float.MIN_NORMAL) > 0) {
               float limitedSaturation = Math.min(saturationLevel, 6.0F);
               float exhaustionUntilAboveMax = Math.nextUp(4.0F) - exhaustionLevel;
               int iterations = Math.max(1, (int)Math.ceil((double)(exhaustionUntilAboveMax / limitedSaturation)));
               health += limitedSaturation / 6.0F * (float)iterations;
               exhaustionLevel += limitedSaturation * (float)iterations;
            } else if (foodLevel >= 18) {
               ++health;
               exhaustionLevel += 6.0F;
            }
         }

         return health;
      } else {
         return 0.0F;
      }
   }

   public static void afterHearts(class_332 graphics, class_1657 player, int left, int top, int guiTicks) {
      if (active() && anyOverlay()) {
         class_1799 held = heldFood(player);
         if (held.method_7960()) {
            resetFlash();
         } else if (showEstimatedHealth(player)) {
            float health = player.method_6032();
            float modifiedHealth = Math.min(health + estimatedHealthIncrement(player, held), player.method_6063());
            if (!(health >= modifiedHealth)) {
               float maxHealth = player.method_6063();
               float absorption = (float)Math.ceil((double)player.method_6067());
               int healthBars = (int)Math.ceil((double)((maxHealth + absorption) / 2.0F));
               if (healthBars >= 0 && healthBars <= 1000) {
                  int healthRows = (int)Math.ceil((double)((float)healthBars / 10.0F));
                  int rowHeight = Math.max(10 - (healthRows - 2), 3);
                  boolean shake = Math.ceil((double)health) <= (double)4.0F;
                  int[] offsetX = new int[healthBars];
                  int[] offsetY = new int[healthBars];
                  RANDOM.setSeed((long)(guiTicks * 312871));

                  for(int i = healthBars - 1; i >= 0; --i) {
                     int row = (int)Math.ceil((double)((float)(i + 1) / 10.0F)) - 1;
                     offsetX[i] = i % 10 * 8;
                     offsetY[i] = -(row * rowHeight) + (shake ? RANDOM.nextInt(2) : 0);
                  }

                  boolean hardcore = player.method_73183().method_8401().method_152();
                  int color = argb(flashAlpha);
                  int background = argb(flashAlpha * 0.25F);
                  int fixedModifiedHealth = (int)Math.ceil((double)modifiedHealth);
                  int start = (int)Math.max((double)0.0F, Math.ceil((double)health) / (double)2.0F);
                  int end = (int)Math.max((double)0.0F, Math.ceil((double)(modifiedHealth / 2.0F)));
                  class_2960 container = class_2960.method_60656(hardcore ? "hud/heart/container_hardcore" : "hud/heart/container");
                  class_2960 full = class_2960.method_60656(hardcore ? "hud/heart/hardcore_full" : "hud/heart/full");
                  class_2960 half = class_2960.method_60656(hardcore ? "hud/heart/hardcore_half" : "hud/heart/half");

                  for(int i = start; i < end && i < healthBars; ++i) {
                     int x = left + offsetX[i];
                     int y = top + offsetY[i];
                     Draw.sprite(graphics, container, x, y, 9, 9, background);
                     Draw.sprite(graphics, i * 2 + 1 == fixedModifiedHealth ? half : full, x, y, 9, 9, color);
                  }

               }
            }
         }
      }
   }
}
