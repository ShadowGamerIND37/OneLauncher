package net.tgclient.hud.layout;

public final class LoadingBar {
   private LoadingBar() {
   }

   public static void draw(Pixel output, int x, int y, int width, int height, float progress, int opacity) {
      if (width > 0 && height > 0) {
         double radius = (double)height / (double)2.0F;
         double fill = (double)((float)width * Math.max(0.0F, Math.min(1.0F, progress)));

         for(int py = 0; py < height; ++py) {
            for(int px = 0; px < width; ++px) {
               int track = 0;
               int white = 0;

               for(int sy = 0; sy < 4; ++sy) {
                  for(int sx = 0; sx < 4; ++sx) {
                     double xx = (double)px + ((double)sx + (double)0.5F) / (double)4.0F;
                     double yy = (double)py + ((double)sy + (double)0.5F) / (double)4.0F;
                     if (inside(xx, yy, (double)width, radius)) {
                        ++track;
                        if (xx <= fill && inside(xx, yy, Math.max((double)height, fill), radius)) {
                           ++white;
                        }
                     }
                  }
               }

               if (track != 0) {
                  int shade = 36 + Math.round(219.0F * (float)white / (float)track);
                  int alpha = Math.round((float)(opacity * track) / 16.0F);
                  output.draw(x + px, y + py, alpha << 24 | shade << 16 | shade << 8 | shade);
               }
            }
         }

      }
   }

   private static boolean inside(double x, double y, double width, double radius) {
      double center = Math.max(radius, Math.min(width - radius, x));
      return (x - center) * (x - center) + (y - radius) * (y - radius) <= radius * radius;
   }

   public interface Pixel {
      void draw(int var1, int var2, int var3);
   }
}
