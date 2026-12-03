package pl.smpessentials.feature;

import java.util.List;
import java.util.Optional;
import net.minecraft.class_1011;
import net.minecraft.class_1079;
import net.minecraft.class_1080;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import pl.smpessentials.module.Modules;

public class TextureTweaks {
   public static final int[][] DEBRIS_SIDE = new int[][]{{6108204, 2341334}, {6637376, 6796229}, {4860963, 1870250}, {4267541, 32157}, {3348496, 24186}, {8282201, 11522264}, {9799294, 16382971}};
   public static final int[][] DEBRIS_TOP = new int[][]{{4267541, 29841}, {8282201, 10405583}, {9799294, 15133677}, {6637376, 5876927}, {4860963, 1736862}, {3348496, 22641}, {6108204, 2207175}};
   public static final int[][] BUCKET_WATER = new int[][]{{2314188, 5537717}, {3037395, 6129340}, {4485097, 7445456}, {3432410, 6524354}, {5931763, 8628955}};
   public static final int[][] TOTEM_HALF = new int[][]{{5, 4, -1385596}, {6, 4, -1385596}, {8, 4, -463195}, {9, 4, -1385596}, {10, 4, -1385596}, {5, 5, -3037347}, {6, 5, -3037347}, {9, 5, -3037347}, {10, 5, -3037347}};
   public static final int[][] TOTEM_CLOSED = new int[][]{{5, 4, -1385596}, {6, 4, -1385596}, {8, 4, -463195}, {9, 4, -1385596}, {10, 4, -1385596}, {5, 5, -463195}, {6, 5, -463195}, {9, 5, -463195}, {10, 5, -463195}, {5, 6, -3037347}, {6, 6, -3037347}, {9, 6, -3037347}, {10, 6, -3037347}};
   public static final int[][] STRING = new int[][]{{16250871, 65535}, {14408667, 59367}, {3097927, 2845551}};
   public static final int[][] STRING_DARK = new int[][]{{6, 7}, {14, 8}, {12, 9}, {14, 10}};
   public static String applied = "";

   public static String snapshot() {
      boolean var10000 = Modules.CLEAR_WATER.enabled;
      return var10000 + ":" + Modules.CLEAR_WATER_TEXTURE.value + ":" + Modules.CLEAR_WATER_OPACITY.value + "|" + Modules.POWDER_SNOW.enabled + ":" + Modules.POWDER_SNOW_BLUE.value + "|" + Modules.BLUE_DEBRIS.enabled + ":" + Modules.BLUE_DEBRIS_GLOW.value + "|" + Modules.COBWEB_OUTLINE.enabled + ":" + Modules.COBWEB_OUTLINE_STYLE.index + ":" + Modules.COBWEB_OUTLINE_COLOR.argb() + "|" + Modules.SMALL_TOTEM.enabled + "|" + (Modules.SHIELD_STATUS.enabled && Modules.SHIELD_STATUS_GRAY.value) + "|" + Modules.OBVIOUS_STRING.enabled + ":" + Modules.OBVIOUS_STRING_GLOW.value;
   }

   public static void reloadIfChanged() {
      String now = snapshot();
      if (!now.equals(applied)) {
         applied = now;
         class_310.method_1551().method_1521();
      }
   }

   public static void apply(class_2960 name, class_1011 image) {
      if (name.method_12836().equals("smpessentials")) {
         if (name.method_12832().equals("block/cobweb_outline_thick")) {
            outline(image, 0);
         }

         if (name.method_12832().equals("block/cobweb_outline_lite")) {
            outline(image, 1);
         }

      } else if (name.method_12836().equals("minecraft")) {
         if (name.method_12832().contains("shield_base") && Modules.SHIELD_STATUS.enabled && Modules.SHIELD_STATUS_GRAY.value) {
            gray(image);
         }

         switch (name.method_12832()) {
            case "block/water_still":
            case "block/water_flow":
               if (Modules.CLEAR_WATER.enabled && Modules.CLEAR_WATER_TEXTURE.value) {
                  water(image, Modules.CLEAR_WATER_OPACITY.value / (double)100.0F, (double)1.0F);
               }
               break;
            case "block/water_overlay":
               if (Modules.CLEAR_WATER.enabled && Modules.CLEAR_WATER_TEXTURE.value) {
                  water(image, Modules.CLEAR_WATER_OPACITY.value / (double)100.0F, 0.780952380952381);
               }
               break;
            case "item/water_bucket":
               if (Modules.CLEAR_WATER.enabled && Modules.CLEAR_WATER_TEXTURE.value) {
                  exact(image, BUCKET_WATER);
               }
               break;
            case "item/string":
               if (Modules.OBVIOUS_STRING.enabled) {
                  string(image);
               }
               break;
            case "block/tripwire":
               if (Modules.OBVIOUS_STRING.enabled) {
                  fill(image, -14680321);
               }
               break;
            case "block/powder_snow":
               if (Modules.POWDER_SNOW.enabled) {
                  snow(image, Modules.POWDER_SNOW_BLUE.value / (double)100.0F);
               }
               break;
            case "block/ancient_debris_side":
               if (Modules.BLUE_DEBRIS.enabled) {
                  palette(image, DEBRIS_SIDE);
               }
               break;
            case "block/ancient_debris_top":
               if (Modules.BLUE_DEBRIS.enabled) {
                  palette(image, DEBRIS_TOP);
               }
         }

      }
   }

   public static void gray(class_1011 image) {
      for(int y = 0; y < image.method_4323(); ++y) {
         for(int x = 0; x < image.method_4307(); ++x) {
            int argb = image.method_61940(x, y);
            int v = Math.round((float)(argb >> 16 & 255) * 0.299F + (float)(argb >> 8 & 255) * 0.587F + (float)(argb & 255) * 0.114F);
            image.method_61941(x, y, argb & -16777216 | v << 16 | v << 8 | v);
         }
      }

   }

   public static void outline(class_1011 image, int style) {
      boolean shown = Modules.COBWEB_OUTLINE.enabled && Modules.COBWEB_OUTLINE_STYLE.index == style;
      int color = Modules.COBWEB_OUTLINE_COLOR.argb();

      for(int y = 0; y < image.method_4323(); ++y) {
         for(int x = 0; x < image.method_4307(); ++x) {
            int argb = image.method_61940(x, y);
            if (shown && argb >>> 24 != 0) {
               int r = (argb >> 16 & 255) * (color >> 16 & 255) / 255;
               int g = (argb >> 8 & 255) * (color >> 8 & 255) / 255;
               int b = (argb & 255) * (color & 255) / 255;
               image.method_61941(x, y, -16777216 | r << 16 | g << 8 | b);
            } else {
               image.method_61941(x, y, 0);
            }
         }
      }

   }

   public static void water(class_1011 image, double opacity, double shade) {
      for(int y = 0; y < image.method_4323(); ++y) {
         for(int x = 0; x < image.method_4307(); ++x) {
            int argb = image.method_61940(x, y);
            int a = (int)Math.round((double)(argb >>> 24) * opacity);
            int r = (int)Math.round((double)(argb >> 16 & 255) * shade);
            int g = (int)Math.round((double)(argb >> 8 & 255) * shade);
            int b = (int)Math.round((double)(argb & 255) * shade);
            image.method_61941(x, y, a << 24 | r << 16 | g << 8 | b);
         }
      }

   }

   public static void snow(class_1011 image, double strength) {
      double red = Math.max((double)0.0F, (double)1.0F - 0.0588 * strength);
      double green = Math.max((double)0.0F, (double)1.0F - 0.01176 * strength);

      for(int y = 0; y < image.method_4323(); ++y) {
         for(int x = 0; x < image.method_4307(); ++x) {
            int argb = image.method_61940(x, y);
            int r = (int)Math.round((double)(argb >> 16 & 255) * red);
            int g = (int)Math.round((double)(argb >> 8 & 255) * green);
            image.method_61941(x, y, argb & -16776961 | r << 16 | g << 8);
         }
      }

   }

   public static void string(class_1011 image) {
      boolean vanilla = image.method_4307() == 16 && image.method_4323() == 16;
      exact(image, STRING);
      if (vanilla) {
         for(int[] pixel : STRING_DARK) {
            int argb = image.method_61940(pixel[0], pixel[1]);
            if ((argb & 16777215) == 59367) {
               image.method_61941(pixel[0], pixel[1], argb & -16777216 | '쳌');
            }
         }

      }
   }

   public static void fill(class_1011 image, int argb) {
      for(int y = 0; y < image.method_4323(); ++y) {
         for(int x = 0; x < image.method_4307(); ++x) {
            image.method_61941(x, y, argb);
         }
      }

   }

   public static void exact(class_1011 image, int[][] table) {
      for(int y = 0; y < image.method_4323(); ++y) {
         for(int x = 0; x < image.method_4307(); ++x) {
            int argb = image.method_61940(x, y);

            for(int[] entry : table) {
               if ((argb & 16777215) == entry[0]) {
                  image.method_61941(x, y, argb & -16777216 | entry[1]);
                  break;
               }
            }
         }
      }

   }

   public static boolean isTotem(class_2960 name, class_1011 image) {
      return Modules.SMALL_TOTEM.enabled && name.method_12836().equals("minecraft") && name.method_12832().equals("item/totem_of_undying") && image.method_4307() == 16 && image.method_4323() == 16;
   }

   public static class_1011 totemFrames(class_1011 base) {
      class_1011 frames = new class_1011(16, 48, true);

      for(int frame = 0; frame < 3; ++frame) {
         for(int y = 0; y < 16; ++y) {
            for(int x = 0; x < 16; ++x) {
               frames.method_61941(x, frame * 16 + y, base.method_61940(x, y));
            }
         }
      }

      for(int[] p : TOTEM_HALF) {
         frames.method_61941(p[0], 16 + p[1], p[2]);
      }

      for(int[] p : TOTEM_CLOSED) {
         frames.method_61941(p[0], 32 + p[1], p[2]);
      }

      return frames;
   }

   public static class_1079 totemAnimation() {
      List<class_1080> frames = List.of(new class_1080(0, Optional.of(60)), new class_1080(1), new class_1080(2, Optional.of(5)), new class_1080(1));
      return new class_1079(Optional.of(frames), Optional.empty(), Optional.empty(), 1, false);
   }

   public static void palette(class_1011 image, int[][] table) {
      for(int y = 0; y < image.method_4323(); ++y) {
         for(int x = 0; x < image.method_4307(); ++x) {
            int argb = image.method_61940(x, y);
            int rgb = argb & 16777215;
            int best = 0;
            long bestDistance = Long.MAX_VALUE;

            for(int i = 0; i < table.length; ++i) {
               int from = table[i][0];
               long dr = (long)((from >> 16 & 255) - (rgb >> 16 & 255));
               long dg = (long)((from >> 8 & 255) - (rgb >> 8 & 255));
               long db = (long)((from & 255) - (rgb & 255));
               long distance = dr * dr + dg * dg + db * db;
               if (distance < bestDistance) {
                  bestDistance = distance;
                  best = i;
               }
            }

            image.method_61941(x, y, argb & -16777216 | table[best][1]);
         }
      }

   }
}
