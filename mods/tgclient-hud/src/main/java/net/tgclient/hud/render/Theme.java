package net.tgclient.hud.render;

import java.util.Locale;

public final class Theme {
   public static final int PRIMARY = -11633665;
   public static final int PRIMARY_LIGHT = -11633665;
   public static final int PRIMARY_DARK = -13938728;
   public static final int PRIMARY_GLOW = 1078885375;
   public static final int PRIMARY_BUTTON_START = -951157761;
   public static final int PRIMARY_BUTTON_END = -1115009537;
   public static final int PRIMARY_BUTTON_HOVER_START = -529624065;
   public static final int PRIMARY_BUTTON_HOVER_END = -694128641;
   public static final int PRIMARY_BUTTON_BORDER = -1884765953;
   public static final int PRIMARY_BUTTON_HOVER_BORDER = -943073025;
   public static final int PRIMARY_BUTTON_HIGHLIGHT = 788529151;
   public static final int PRIMARY_BUTTON_HOVER_HIGHLIGHT = 956301311;
   public static final int ACCENT = -11633665;
   public static final int ACCENT_CYAN = -16721409;
   public static final int BACKGROUND = -1609757427;
   public static final int BACKGROUND_LIGHT = -1609165290;
   public static final int BACKGROUND_DARK = -1341321971;
   public static final int BACKGROUND_PANEL = -1609165290;
   public static final int SURFACE = -15329770;
   public static final int SURFACE_LIGHT = -14803426;
   public static final int SURFACE_HOVER = -14277082;
   public static final int TEXT = -1;
   public static final int TEXT_SECONDARY = -2236963;
   public static final int TEXT_TERTIARY = -6052957;
   public static final int TEXT_DISABLED = -9934744;
   public static final int TEXT_HIGHLIGHT = -11633665;
   public static final int TEXT_SUCCESS = -11870592;
   public static final int TEXT_ERROR = -38037;
   public static final int SUCCESS = -11870592;
   public static final int WARNING = -11633665;
   public static final int ERROR = -38037;
   public static final int CARD_BACKGROUND = -1609165290;
   public static final int CARD_BACKGROUND_HOVER = -1340203490;
   public static final int BUTTON_NORMAL = -1609165290;
   public static final int BUTTON_HOVER = -1339677146;
   public static final int BUTTON_PRESSED = -1877074402;
   public static final int TOGGLE_OFF = -12961222;
   public static final int TOGGLE_OFF_HANDLE = -6052957;
   public static final int TOGGLE_ON = -11633665;
   public static final int TOGGLE_ON_HANDLE = -1;
   public static final int SLIDER_TRACK = -434760170;
   public static final int SLIDER_FILL = -11633665;
   public static final int SLIDER_HANDLE = -1;
   public static final int BORDER = -12961222;
   public static final int BORDER_LIGHT = -11908534;
   public static final int SCROLLBAR = -12961222;
   public static final int SCROLLBAR_THUMB = -9934744;
   public static final int SCROLLBAR_THUMB_HOVER = -11633665;
   public static final int CATEGORY_HUD = -11633665;
   public static final int CATEGORY_RENDER = -7643914;
   public static final int CATEGORY_UTILITY = -11633665;

   private Theme() {
   }

   public static int sliderTrack(RectangleRenderer renderer, int x, int y, int width, int height, double progress) {
      renderer.fill(x, y, width, height, -434760170);
      int filledWidth = (int)((double)width * Math.max((double)0.0F, Math.min((double)1.0F, progress)));
      if (filledWidth > 0) {
         renderer.fill(x, y, filledWidth, height, -11633665);
      }

      return filledWidth;
   }

   public static void primaryButton(RectangleRenderer renderer, int x, int y, int w, int h, boolean hovered) {
      if (w >= 3 && h >= 3) {
         int start = hovered ? -529624065 : -951157761;
         int end = hovered ? -694128641 : -1115009537;
         int border = hovered ? -943073025 : -1884765953;
         renderer.fill(x + 1, y + h, w - 2, 2, hovered ? 943545064 : 641555176);
         int stepX = Math.max(1, (w - 2 + 31) / 32);
         int stepY = Math.max(1, (h - 2 + 15) / 16);

         for(int dy = 1; dy < h - 1; dy += stepY) {
            for(int dx = 1; dx < w - 1; dx += stepX) {
               float t = (float)(dx + dy - 2) / (float)Math.max(1, w + h - 6);
               renderer.fill(x + dx, y + dy, Math.min(stepX, w - 1 - dx), Math.min(stepY, h - 1 - dy), blend(start, end, t));
            }
         }

         renderer.fill(x, y, w, 1, border);
         renderer.fill(x, y + h - 1, w, 1, border);
         renderer.fill(x, y + 1, 1, h - 2, border);
         renderer.fill(x + w - 1, y + 1, 1, h - 2, border);
         renderer.fill(x + 1, y + 1, w - 2, 1, hovered ? 956301311 : 788529151);
      }
   }

   public static int withAlpha(int color, int alpha) {
      return color & 16777215 | Math.max(0, Math.min(255, alpha)) << 24;
   }

   public static int blend(int color1, int color2, float ratio) {
      ratio = Math.max(0.0F, Math.min(1.0F, ratio));
      int a1 = color1 >> 24 & 255;
      int r1 = color1 >> 16 & 255;
      int g1 = color1 >> 8 & 255;
      int b1 = color1 & 255;
      int a2 = color2 >> 24 & 255;
      int r2 = color2 >> 16 & 255;
      int g2 = color2 >> 8 & 255;
      int b2 = color2 & 255;
      int a = (int)((float)a1 + (float)(a2 - a1) * ratio);
      int r = (int)((float)r1 + (float)(r2 - r1) * ratio);
      int g = (int)((float)g1 + (float)(g2 - g1) * ratio);
      int b = (int)((float)b1 + (float)(b2 - b1) * ratio);
      return a << 24 | r << 16 | g << 8 | b;
   }

   public static int lighten(int color, float amount) {
      return blend(color, -1, amount);
   }

   public static int darken(int color, float amount) {
      return blend(color, -16777216, amount);
   }

   public static int getCategoryColor(String categoryId) {
      int var10000;
      switch (categoryId.toLowerCase(Locale.ROOT)) {
         case "hud" -> var10000 = -11633665;
         case "render" -> var10000 = -7643914;
         case "utility" -> var10000 = -11633665;
         default -> var10000 = -11633665;
      }

      return var10000;
   }

   public static String formatSettingName(String name) {
      if (name != null && !name.isEmpty()) {
         String result = name.replace("_", " ");
         StringBuilder formatted = new StringBuilder();

         for(int i = 0; i < result.length(); ++i) {
            char c = result.charAt(i);
            if (i > 0 && Character.isUpperCase(c) && !Character.isSpaceChar(result.charAt(i - 1)) && (Character.isLowerCase(result.charAt(i - 1)) || i + 1 < result.length() && Character.isLowerCase(result.charAt(i + 1)))) {
               formatted.append(' ');
            }

            formatted.append(c);
         }

         String[] words = formatted.toString().trim().split("\\s+");
         StringBuilder titleCase = new StringBuilder();

         for(int i = 0; i < words.length; ++i) {
            if (i > 0) {
               titleCase.append(" ");
            }

            String word = words[i];
            if (!word.isEmpty()) {
               titleCase.append(Character.toUpperCase(word.charAt(0)));
               if (word.length() > 1) {
                  titleCase.append(word.substring(1));
               }
            }
         }

         return titleCase.toString();
      } else {
         return name;
      }
   }

   @FunctionalInterface
   public interface RectangleRenderer {
      void fill(int var1, int var2, int var3, int var4, int var5);
   }
}
