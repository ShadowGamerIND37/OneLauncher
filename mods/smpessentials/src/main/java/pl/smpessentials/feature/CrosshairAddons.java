package pl.smpessentials.feature;

import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1657;
import net.minecraft.class_1802;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_746;
import pl.smpessentials.gui.Draw;
import pl.smpessentials.module.Modules;

public class CrosshairAddons {
   public static final class_2960 PIXEL = class_2960.method_60655("smpessentials", "hud/pixel");
   public static final int[][] ENTITY = new int[][]{{4, 4}, {5, 4}, {9, 4}, {10, 4}, {4, 5}, {10, 5}, {4, 10}, {5, 10}, {9, 10}, {10, 10}, {4, 9}, {10, 9}};
   public static final int[][] ELYTRA = new int[][]{{1, 4}, {1, 5}, {1, 6}, {1, 7}, {2, 3}, {2, 8}, {2, 9}, {3, 3}, {3, 10}, {3, 11}, {4, 2}, {4, 11}, {5, 2}, {5, 10}, {6, 2}, {6, 3}, {6, 4}, {6, 5}, {6, 6}, {6, 7}, {6, 8}, {6, 9}, {7, 2}, {7, 3}, {8, 2}, {8, 3}, {8, 4}, {8, 5}, {8, 6}, {8, 7}, {8, 8}, {8, 9}, {9, 2}, {9, 10}, {10, 2}, {10, 11}, {11, 3}, {11, 10}, {11, 11}, {12, 3}, {12, 8}, {12, 9}, {13, 4}, {13, 5}, {13, 6}, {13, 7}};
   public static final int[][] HITMARKER = new int[][]{{3, 3}, {11, 3}, {4, 4}, {10, 4}, {5, 5}, {9, 5}, {5, 9}, {9, 9}, {4, 10}, {10, 10}, {3, 11}, {11, 11}};
   public static final int[][] SHIELD = new int[][]{{4, 5}, {5, 5}, {6, 5}, {7, 5}, {8, 5}, {9, 5}, {10, 5}, {4, 6}, {10, 6}, {4, 7}, {10, 7}, {4, 8}, {10, 8}, {4, 9}, {10, 9}, {4, 10}, {10, 10}, {5, 11}, {9, 11}, {6, 12}, {7, 12}, {8, 12}};
   public static final int[][][] SHIELD_BREAK;
   public static final float SHIELD_OFFSET = 8.5F;
   public static final float ELYTRA_OFFSET = 11.0F;
   public static final long SINGLE_FRAME_MS = 300L;
   public static final long SHIELD_FRAME_MS = 58L;
   public static int hitmarkerTime;
   public static int shieldBreakTime;
   public static long hitmarkerStart;
   public static long shieldBreakStart;
   public static int lastTargetId;
   public static long lastAttack;

   public static void tick() {
      if (hitmarkerTime > 0) {
         --hitmarkerTime;
      }

      if (shieldBreakTime > 0) {
         --shieldBreakTime;
      }

   }

   public static void onArrowHit() {
      hitmarkerTime = (int)Modules.CROSSHAIR_HITMARKER_TIME.value;
      hitmarkerStart = System.currentTimeMillis();
   }

   public static void onAttack(class_1297 target) {
      lastTargetId = target.method_5628();
      lastAttack = System.currentTimeMillis();
      if (target instanceof class_1657 && Modules.CROSSHAIR_HITMARKER_ATTACK.value) {
         onArrowHit();
      }

   }

   public static void onShieldDisabled(class_1297 entity) {
      if (entity.method_5628() == lastTargetId && System.currentTimeMillis() - lastAttack <= 1500L) {
         shieldBreakTime = (int)Modules.CROSSHAIR_SHIELD_BREAK_TIME.value;
         shieldBreakStart = System.currentTimeMillis();
      }
   }

   public static boolean visible() {
      if (!Modules.CROSSHAIR_ADDONS.enabled) {
         return false;
      } else {
         return class_310.method_1551().field_1690.method_31044().method_31034() || Modules.CROSSHAIR_THIRD_PERSON.value;
      }
   }

   public static boolean elytra(class_746 player) {
      return Modules.CROSSHAIR_ELYTRA.value && player.method_6118(class_1304.field_6174).method_31574(class_1802.field_8833);
   }

   public static boolean hitmarker() {
      if (Modules.CROSSHAIR_HITMARKER.value && hitmarkerStart != 0L) {
         if (Modules.CROSSHAIR_HITMARKER_END.value) {
            return System.currentTimeMillis() - hitmarkerStart < 300L;
         } else {
            return hitmarkerTime > 0;
         }
      } else {
         return false;
      }
   }

   public static boolean shieldBreak() {
      if (Modules.CROSSHAIR_SHIELD_BREAK.value && shieldBreakStart != 0L) {
         if (Modules.CROSSHAIR_SHIELD_BREAK_END.value) {
            return System.currentTimeMillis() - shieldBreakStart < 58L * (long)SHIELD_BREAK.length;
         } else {
            return shieldBreakTime > 0;
         }
      } else {
         return false;
      }
   }

   public static boolean shieldIndicator(class_1297 target) {
      boolean var10000;
      if (Modules.CROSSHAIR_SHIELD.value && target instanceof class_1657 player) {
         if (player.method_6039()) {
            var10000 = true;
            return var10000;
         }
      }

      var10000 = false;
      return var10000;
   }

   public static boolean entityIndicator(class_1297 target) {
      if (Modules.CROSSHAIR_ENTITY.value && target != null) {
         return Modules.CROSSHAIR_ALL_ENTITIES.value || target instanceof class_1657;
      } else {
         return false;
      }
   }

   public static int iconBottom(int screenHeight) {
      class_310 minecraft = class_310.method_1551();
      class_746 player = minecraft.field_1724;
      if (player != null && visible()) {
         int top = (screenHeight - 15) / 2;
         int bottom = Integer.MIN_VALUE;
         class_1297 target = minecraft.field_1692;
         if (entityIndicator(target) || hitmarker()) {
            bottom = Math.max(bottom, top + 15);
         }

         if (elytra(player)) {
            bottom = Math.max(bottom, top + Math.round(11.0F) + 15);
         }

         if (shieldIndicator(target) || shieldBreak()) {
            bottom = Math.max(bottom, top + Math.round(8.5F) + 15);
         }

         return bottom;
      } else {
         return Integer.MIN_VALUE;
      }
   }

   public static int attackIndicatorY(int screenHeight, int vanillaY) {
      int bottom = iconBottom(screenHeight);
      if (bottom == Integer.MIN_VALUE) {
         return vanillaY;
      } else {
         int candidate = bottom + (int)Modules.CROSSHAIR_GAP.value;
         return Math.max(vanillaY, candidate);
      }
   }

   public static void render(class_332 graphics) {
      class_310 minecraft = class_310.method_1551();
      class_746 player = minecraft.field_1724;
      if (player != null && visible()) {
         int left = (graphics.method_51421() - 15) / 2;
         int top = (graphics.method_51443() - 15) / 2;
         class_1297 target = minecraft.field_1692;
         if (entityIndicator(target)) {
            grid(graphics, ENTITY, left, top, 0.0F);
         }

         if (hitmarker()) {
            grid(graphics, HITMARKER, left, top, 0.0F);
         }

         if (elytra(player)) {
            grid(graphics, ELYTRA, left, top, 11.0F);
         }

         if (shieldBreak()) {
            long elapsed = System.currentTimeMillis() - shieldBreakStart;
            int frame = (int)Math.min((long)(SHIELD_BREAK.length - 1), elapsed / 58L);
            if (!Modules.CROSSHAIR_SHIELD_BREAK_END.value) {
               frame = (int)(elapsed / 58L % (long)SHIELD_BREAK.length);
            }

            grid(graphics, SHIELD_BREAK[frame], left, top, 8.5F);
         } else if (shieldIndicator(target)) {
            grid(graphics, SHIELD, left, top, 8.5F);
         }

      }
   }

   public static void grid(class_332 graphics, int[][] pixels, int left, int top, float offsetY) {
      Draw.push(graphics);
      Draw.translate(graphics, (float)left, (float)top + offsetY);
      boolean blend = Modules.CROSSHAIR_BLEND.value;

      for(int[] pixel : pixels) {
         if (blend) {
            Draw.crosshairPixel(graphics, PIXEL, pixel[0], pixel[1]);
         } else {
            graphics.method_25294(pixel[0], pixel[1], pixel[0] + 1, pixel[1] + 1, -1);
         }
      }

      Draw.pop(graphics);
   }

   static {
      SHIELD_BREAK = new int[][][]{SHIELD, {{3, 5}, {4, 5}, {5, 5}, {9, 5}, {10, 5}, {11, 5}, {3, 6}, {11, 6}, {3, 7}, {11, 7}, {3, 8}, {11, 8}, {3, 9}, {11, 9}, {3, 10}, {11, 10}, {4, 11}, {10, 11}, {5, 12}, {9, 12}, {6, 12}, {8, 12}}, {{2, 5}, {4, 5}, {10, 5}, {11, 5}, {2, 6}, {12, 6}, {2, 7}, {12, 7}, {12, 8}, {2, 9}, {12, 9}, {2, 10}, {12, 10}, {3, 11}, {10, 12}}, {{1, 5}, {3, 5}, {11, 5}, {1, 7}, {13, 7}, {1, 9}, {13, 9}, {13, 10}, {2, 11}, {10, 12}}, {{2, 5}, {0, 7}, {14, 7}, {14, 9}, {1, 11}, {12, 12}}};
      lastTargetId = -1;
   }
}
