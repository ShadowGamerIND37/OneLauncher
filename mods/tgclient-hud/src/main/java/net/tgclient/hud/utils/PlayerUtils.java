package net.tgclient.hud.utils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1297;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_746;

@Environment(EnvType.CLIENT)
public class PlayerUtils {
   private static final class_310 mc = class_310.method_1551();

   public static class_746 getPlayer() {
      return mc.field_1724;
   }

   public static boolean isInGame() {
      return mc.field_1724 != null && mc.field_1687 != null;
   }

   public static class_243 getPosition() {
      return mc.field_1724 == null ? class_243.field_1353 : mc.field_1724.method_73189();
   }

   public static double getX() {
      return mc.field_1724 == null ? (double)0.0F : mc.field_1724.method_23317();
   }

   public static double getY() {
      return mc.field_1724 == null ? (double)0.0F : mc.field_1724.method_23318();
   }

   public static double getZ() {
      return mc.field_1724 == null ? (double)0.0F : mc.field_1724.method_23321();
   }

   public static float getYaw() {
      return mc.field_1724 == null ? 0.0F : mc.field_1724.method_36454();
   }

   public static float getPitch() {
      return mc.field_1724 == null ? 0.0F : mc.field_1724.method_36455();
   }

   public static String getFacingDirection() {
      if (mc.field_1724 == null) {
         return "N/A";
      } else {
         float yaw = mc.field_1724.method_36454();
         yaw = (yaw % 360.0F + 360.0F) % 360.0F;
         if (!(yaw >= 315.0F) && !(yaw < 45.0F)) {
            if (yaw >= 45.0F && yaw < 135.0F) {
               return "West";
            } else if (yaw >= 135.0F && yaw < 225.0F) {
               return "North";
            } else {
               return yaw >= 225.0F && yaw < 315.0F ? "East" : "N/A";
            }
         } else {
            return "South";
         }
      }
   }

   public static double getSpeed() {
      if (mc.field_1724 == null) {
         return (double)0.0F;
      } else {
         class_243 velocity = mc.field_1724.method_18798();
         return Math.sqrt(velocity.field_1352 * velocity.field_1352 + velocity.field_1350 * velocity.field_1350) * (double)20.0F;
      }
   }

   public static double distanceTo(class_1297 entity) {
      return mc.field_1724 != null && entity != null ? (double)mc.field_1724.method_5739(entity) : (double)0.0F;
   }
}
