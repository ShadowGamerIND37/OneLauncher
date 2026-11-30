package net.tgclient.client.render;

import java.util.concurrent.atomic.AtomicLong;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class CosmeticTextureQuality {
   private static final long MAX_ASSET_BYTES = 8388608L;
   private static final long PRESSURE_ASSET_BYTES = 262144L;

   private CosmeticTextureQuality() {
   }

   public static Allocation reserve(AtomicLong used, long limit, int width, int height, int frames) {
      if (width >= 1 && height >= 1 && frames >= 1) {
         long minimum = (long)frames * 4L;

         long current;
         int w;
         int h;
         long bytes;
         do {
            current = used.get();
            long free = limit - current;
            if (free < minimum) {
               return null;
            }

            long fallback = Math.max(minimum, Math.min(262144L, free / 16L));
            long budget = Math.min(free, Math.max(fallback, Math.min(8388608L, limit / 2L - current)));
            w = width;

            for(h = height; (long)w * (long)h * (long)frames * 4L > budget; h = Math.max(1, h / 2)) {
               w = Math.max(1, w / 2);
            }

            bytes = (long)w * (long)h * (long)frames * 4L;
         } while(!used.compareAndSet(current, current + bytes));

         return new Allocation(w, h, bytes);
      } else {
         throw new IllegalArgumentException("Invalid texture dimensions");
      }
   }

   public static int sample(Pixels source, int x, int y, int width, int height, int targetWidth, int targetHeight) {
      if (width == targetWidth && height == targetHeight) {
         return source.get(x, y);
      } else {
         int x0 = x * width / targetWidth;
         int x1 = (x + 1) * width / targetWidth;
         int y0 = y * height / targetHeight;
         int y1 = (y + 1) * height / targetHeight;
         long alpha = 0L;
         long red = 0L;
         long green = 0L;
         long blue = 0L;

         for(int sy = y0; sy < y1; ++sy) {
            for(int sx = x0; sx < x1; ++sx) {
               int pixel = source.get(sx, sy);
               int a = pixel >>> 24;
               alpha += (long)a;
               red += (long)(pixel >>> 16 & 255) * (long)a;
               green += (long)(pixel >>> 8 & 255) * (long)a;
               blue += (long)(pixel & 255) * (long)a;
            }
         }

         if (alpha == 0L) {
            return 0;
         } else {
            long area = (long)(x1 - x0) * (long)(y1 - y0);
            int a = (int)Math.max(1L, (alpha + area / 2L) / area);
            return a << 24 | (int)((red + alpha / 2L) / alpha) << 16 | (int)((green + alpha / 2L) / alpha) << 8 | (int)((blue + alpha / 2L) / alpha);
         }
      }
   }

   @Environment(EnvType.CLIENT)
   public static final class Allocation {
      public final int width;
      public final int height;
      public final long bytes;

      private Allocation(int width, int height, long bytes) {
         this.width = width;
         this.height = height;
         this.bytes = bytes;
      }
   }

   @Environment(EnvType.CLIENT)
   public interface Pixels {
      int get(int var1, int var2);
   }
}
