package net.tgclient.hud.layout;

public final class HudControls {
   public static final int SIZE = 20;
   public static final int GAP = 4;
   public static final int HANDLE_SIZE = 10;
   public static final int SELECTION = -11633665;

   private HudControls() {
   }

   public static int[] settings(int[] bounds, int screenWidth, int screenHeight) {
      return new int[]{bounds[0], actionY(bounds, screenHeight), 20, 20};
   }

   public static int[] delete(int[] bounds, int screenWidth, int screenHeight) {
      int left = settings(bounds, screenWidth, screenHeight)[0];
      return new int[]{Math.max(left + 20 + 4, bounds[0] + bounds[2] - 20), actionY(bounds, screenHeight), 20, 20};
   }

   private static int actionY(int[] bounds, int screenHeight) {
      return bounds[1] + bounds[3] + 5 + 4;
   }

   public static int[] handle(int[] bounds, int corner) {
      int size = Math.max(1, Math.min(10, Math.min(bounds[2], bounds[3]) / 2));
      return new int[]{bounds[0] + ((corner & 1) == 0 ? 0 : bounds[2] - size), bounds[1] + ((corner & 2) == 0 ? 0 : bounds[3] - size), size, size};
   }

   public static int cornerAt(int[] bounds, double x, double y) {
      for(int corner = 0; corner < 4; ++corner) {
         if (contains(handle(bounds, corner), x, y)) {
            return corner;
         }
      }

      return -1;
   }

   public static void selection(SquarePanel.Fill renderer, int[] bounds, boolean selected, boolean hovered) {
      selectionOutline(renderer, bounds, selected, hovered);
      if (selected) {
         selectionHandles(renderer, bounds);
      }

   }

   public static void selectionHandles(SquarePanel.Fill renderer, int[] bounds) {
      for(int corner = 0; corner < 4; ++corner) {
         int[] handle = handle(bounds, corner);
         renderer.rect(handle[0], handle[1], handle[2], handle[3], -11633665);
      }

   }

   public static void selectionOutline(SquarePanel.Fill renderer, int[] bounds, boolean selected, boolean hovered) {
      int x = bounds[0];
      int y = bounds[1];
      int w = bounds[2];
      int h = bounds[3];
      int color = HudPanel.thinStroke(selected ? -11633665 : (hovered ? -1595307490 : 1440210144));
      renderer.rect(x, y, w, 1, color);
      renderer.rect(x, y + h - 1, w, 1, color);
      renderer.rect(x, y + 1, 1, Math.max(0, h - 2), color);
      renderer.rect(x + w - 1, y + 1, 1, Math.max(0, h - 2), color);
   }

   public static boolean contains(int[] bounds, double x, double y) {
      return x >= (double)bounds[0] && x < (double)(bounds[0] + bounds[2]) && y >= (double)bounds[1] && y < (double)(bounds[1] + bounds[3]);
   }

   public static int[] bounds(int x, int y, int width, int height, float scale, int offsetX, int offsetY) {
      int left = floorPixel((double)x - (double)offsetX * (double)scale);
      int top = floorPixel((double)y - (double)offsetY * (double)scale);
      int right = ceilPixel((double)x + (double)(width - offsetX) * (double)scale);
      int bottom = ceilPixel((double)y + (double)(height - offsetY) * (double)scale);
      return new int[]{left, top, right - left, bottom - top};
   }

   static int floorPixel(double value) {
      return (int)Math.floor(value + 0.001);
   }

   static int ceilPixel(double value) {
      return (int)Math.ceil(value - 0.001);
   }
}
