package net.tgclient.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class CosmeticDetail {
   private CosmeticDetail() {
   }

   public static boolean smallDetails(double distanceSquared, int viewportHeight, double fovDegrees, boolean fullDetail) {
      if (!fullDetail && !(distanceSquared <= (double)2304.0F) && viewportHeight > 0) {
         double fov = Math.max((double)30.0F, Math.min((double)110.0F, fovDegrees));
         double projectedPixels = 0.35 * (double)viewportHeight / ((double)2.0F * Math.sqrt(distanceSquared) * Math.tan(Math.toRadians(fov) / (double)2.0F));
         return projectedPixels >= (double)3.0F;
      } else {
         return true;
      }
   }

   public static float animationAge(float age, double distanceSquared, boolean fullDetail) {
      if (!fullDetail && !(distanceSquared <= (double)1024.0F)) {
         int step = distanceSquared <= (double)4096.0F ? 2 : 4;
         return (float)Math.floor((double)(age / (float)step)) * (float)step;
      } else {
         return age;
      }
   }
}
