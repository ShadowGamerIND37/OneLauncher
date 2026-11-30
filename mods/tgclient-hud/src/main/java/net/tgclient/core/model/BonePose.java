package net.tgclient.core.model;

import java.util.HashMap;
import java.util.Map;

public record BonePose(float rotX, float rotY, float rotZ, float posX, float posY, float posZ, float scaleX, float scaleY, float scaleZ, Order order) {
   public static BonePose rotation(float xDeg, float yDeg, float zDeg) {
      return new BonePose(xDeg, yDeg, zDeg, 0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F, BonePose.Order.XYZ);
   }

   public static Map<String, BonePose> ofDegrees(Map<String, float[]> rotations) {
      Map<String, BonePose> out = new HashMap(rotations.size());

      for(Map.Entry<String, float[]> entry : rotations.entrySet()) {
         float[] r = (float[])entry.getValue();
         out.put((String)entry.getKey(), rotation(r[0], r[1], r[2]));
      }

      return out;
   }

   public static BonePose identity(Order order) {
      return new BonePose(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F, order);
   }

   public boolean isIdentity() {
      return this.rotX == 0.0F && this.rotY == 0.0F && this.rotZ == 0.0F && this.posX == 0.0F && this.posY == 0.0F && this.posZ == 0.0F && this.scaleX == 1.0F && this.scaleY == 1.0F && this.scaleZ == 1.0F;
   }

   public static enum Order {
      XYZ,
      ZYX;

      // $FF: synthetic method
      private static Order[] $values() {
         return new Order[]{XYZ, ZYX};
      }
   }
}
