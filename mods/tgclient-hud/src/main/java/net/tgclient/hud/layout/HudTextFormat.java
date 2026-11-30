package net.tgclient.hud.layout;

import java.util.Locale;

public final class HudTextFormat {
   public static String white(String text) {
      return text.replaceAll("§[0-9a-fA-F]", "");
   }

   private HudTextFormat() {
   }

   public static String durability(int remaining, int maximum, String mode) {
      remaining = Math.max(0, Math.min(remaining, maximum));
      int percent = maximum <= 0 ? 0 : (int)Math.round((double)remaining * (double)100.0F / (double)maximum);
      if ("percentage".equals(mode)) {
         return percent + "%";
      } else {
         return "both".equals(mode) ? remaining + " (" + percent + "%)" : Integer.toString(remaining);
      }
   }

   public static String duration(int ticks) {
      if (ticks < 0) {
         return "∞";
      } else {
         int seconds = ticks / 20;
         return String.format(Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60);
      }
   }

   public static String roman(int level) {
      if (level >= 1 && level <= 3999) {
         int[] values = new int[]{1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1};
         String[] symbols = new String[]{"M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"};
         StringBuilder result = new StringBuilder();

         for(int i = 0; i < values.length; ++i) {
            while(level >= values[i]) {
               result.append(symbols[i]);
               level -= values[i];
            }
         }

         return result.toString();
      } else {
         return Integer.toString(level);
      }
   }
}
