package net.tgclient.hud.layout;

public final class LoadingBar {
   private LoadingBar() {
   }

   public static void draw(Pixel output, int x, int y, int width, int height, float progress, int opacity) {
      draw(output, x, y, width, height, progress, opacity, -14342875, -1, -1);
   }

   public static void draw(Pixel output, int x, int y, int width, int height, float progress, int opacity, int trackColor, int fillStart, int fillEnd) {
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
                  int alpha = Math.round((float)(opacity * track) / 16.0F);
                  int color;
                  if (white > 0 && fillStart != 0 && fillEnd != 0) {
                     float t = width <= 1 ? 1.0F : (float)px / (float)(width - 1);
                     int fr = fillStart >> 16 & 255;
                     int fg = fillStart >> 8 & 255;
                     int fb = fillStart & 255;
                     int er = fillEnd >> 16 & 255;
                     int eg = fillEnd >> 8 & 255;
                     int eb = fillEnd & 255;
                     int r = Math.round((float)fr + ((float)er - (float)fr) * t);
                     int g = Math.round((float)fg + ((float)eg - (float)fg) * t);
                     int b = Math.round((float)fb + ((float)eb - (float)fb) * t);
                     color = alpha << 24 | r << 16 | g << 8 | b;
                  } else if (white > 0) {
                     int shade = 36 + Math.round(219.0F * (float)white / (float)track);
                     color = alpha << 24 | shade << 16 | shade << 8 | shade;
                  } else {
                     int tr = trackColor >> 16 & 255;
                     int tg = trackColor >> 8 & 255;
                     int tb = trackColor & 255;
                     color = alpha << 24 | tr << 16 | tg << 8 | tb;
                  }

                  output.draw(x + px, y + py, color);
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
