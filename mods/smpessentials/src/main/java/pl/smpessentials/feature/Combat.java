package pl.smpessentials.feature;

import net.minecraft.class_1297;
import net.minecraft.class_156;
import net.minecraft.class_1657;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_3966;

public class Combat {
   public static int pendingTarget = -1;
   public static double pendingReach;
   public static long pendingTime;
   public static double lastReach = (double)-1.0F;
   public static int combo;
   public static long lastHit;

   public static void attack(class_1657 player, class_1297 target) {
      class_310 minecraft = class_310.method_1551();
      if (player == minecraft.field_1724 && target != null) {
         if (target instanceof class_1657) {
            class_1657 other = (class_1657)target;
            if (other.method_7325()) {
               return;
            }
         }

         class_243 point;
         class_243 eye;
         label20: {
            eye = player.method_33571();
            class_239 var6 = minecraft.field_1765;
            if (var6 instanceof class_3966) {
               class_3966 hit = (class_3966)var6;
               if (hit.method_17782() == target) {
                  point = hit.method_17784();
                  break label20;
               }
            }

            class_238 box = target.method_5829();
            point = new class_243(class_3532.method_15350(eye.field_1352, box.field_1323, box.field_1320), class_3532.method_15350(eye.field_1351, box.field_1322, box.field_1325), class_3532.method_15350(eye.field_1350, box.field_1321, box.field_1324));
         }

         pendingTarget = target.method_5628();
         pendingReach = eye.method_1022(point);
         pendingTime = class_156.method_658();
      }
   }

   public static void damage(int entityId, int causeId) {
      class_310 minecraft = class_310.method_1551();
      if (minecraft.field_1724 != null) {
         int self = minecraft.field_1724.method_5628();
         long now = class_156.method_658();
         if (entityId == self) {
            combo = 0;
         } else if (causeId == self) {
            if (minecraft.field_1687 != null) {
               class_1297 var7 = minecraft.field_1687.method_8469(entityId);
               if (var7 instanceof class_1657) {
                  class_1657 other = (class_1657)var7;
                  if (other.method_7325()) {
                     return;
                  }
               }
            }

            if (entityId == pendingTarget && now - pendingTime < 1000L) {
               lastReach = pendingReach;
            }

            ++combo;
            lastHit = now;
         }
      }
   }

   public static void tick() {
      long comboTimeout = 2000L;
      if (combo > 0 && class_156.method_658() - lastHit > comboTimeout) {
         combo = 0;
      }

   }
}
