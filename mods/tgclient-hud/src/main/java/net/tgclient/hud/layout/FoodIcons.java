package net.tgclient.hud.layout;

public final class FoodIcons {
   private static final String[] FOOD = new String[]{"  ###    ", " #rrr#   ", "#rwwrr#  ", "#rrrrr#  ", " #rrr#b# ", "  ###bb# ", "     #b# ", "      #  ", "         "};
   private static final String[] HEART = new String[]{" ## ##   ", "#rr#rr#  ", "#rwrrr#  ", "#rrrrr#  ", " #rrr#   ", "  #r#    ", "   #     ", "         ", "         "};

   private FoodIcons() {
   }

   public static void draw(Pixel output, int x, int y, boolean heart, boolean saturation, float from, float to, int alpha) {
      String[] rows = heart ? HEART : FOOD;
      int left = Math.round(Math.max(0.0F, Math.min(2.0F, from)) * 4.5F);
      int right = Math.round(Math.max(0.0F, Math.min(2.0F, to)) * 4.5F);

      for(int py = 0; py < 9; ++py) {
         for(int px = left; px < right; ++px) {
            char c = rows[py].charAt(px);
            if (c != ' ' && (!saturation || c == '#')) {
               int rgb = saturation ? 14074673 : (c == '#' ? 2101260 : (c == 'w' ? 16767151 : (c == 'b' ? 14206621 : (heart ? 15606841 : 12142384))));
               output.draw(x + px, y + py, alpha << 24 | rgb);
            }
         }
      }

   }

   public interface Pixel {
      void draw(int var1, int var2, int var3);
   }
}
