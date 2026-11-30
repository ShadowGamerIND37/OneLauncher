package net.tgclient.hud.layout;

public final class Scrollbar {
   public static final int CONTENT_PADDING = 10;
   public static final int GUTTER = 12;
   private boolean dragging;
   private double grabOffset;

   public void paint(Painter painter, int x, int y, int width, int height, double maxScroll, double offset, double mouseX, double mouseY) {
      if (!(maxScroll <= (double)0.0F) && height > 12 && width >= 20) {
         int trackX = x + width - 12;
         painter.fill(trackX, y + 6, 8, height - 12, 1880760099);
         int color = this.dragging ? -939538560 : (mouseX >= (double)(trackX - 4) && mouseX <= (double)(x + width) && mouseY >= (double)y && mouseY <= (double)(y + height) ? -520577486 : -940535517);
         painter.fill(trackX, thumbY(y, height, maxScroll, offset), 8, thumbHeight(height, maxScroll), color);
      }
   }

   public static int thumbHeight(int height, double maxScroll) {
      int track = Math.max(1, height - 12);
      return Math.min(track, Math.max(24, (int)((double)(track * height) / ((double)height + maxScroll))));
   }

   public static int thumbY(int y, int height, double maxScroll, double offset) {
      return y + 6 + (maxScroll <= (double)0.0F ? 0 : (int)(Math.max((double)0.0F, Math.min(maxScroll, offset)) / maxScroll * (double)travel(height, maxScroll)));
   }

   private static int travel(int height, double maxScroll) {
      return Math.max(0, height - 12 - thumbHeight(height, maxScroll));
   }

   public static boolean hit(double mouseX, double mouseY, int x, int y, int width, int height) {
      return mouseX >= (double)(x + width - 20) && mouseX <= (double)(x + width) && mouseY >= (double)y && mouseY <= (double)(y + height);
   }

   public double press(double mouseY, int y, int height, double maxScroll, double offset) {
      int thumb = thumbY(y, height, maxScroll, offset);
      int size = thumbHeight(height, maxScroll);
      this.dragging = maxScroll > (double)0.0F;
      this.grabOffset = mouseY >= (double)thumb && mouseY <= (double)(thumb + size) && maxScroll > (double)0.0F ? mouseY - ((double)(y + 6) + offset / maxScroll * (double)travel(height, maxScroll)) : (double)size / (double)2.0F;
      return this.drag(mouseY, y, height, maxScroll);
   }

   public double drag(double mouseY, int y, int height, double maxScroll) {
      int travel = travel(height, maxScroll);
      return travel == 0 ? (double)0.0F : Math.max((double)0.0F, Math.min(maxScroll, (mouseY - (double)y - (double)6.0F - this.grabOffset) * maxScroll / (double)travel));
   }

   public boolean isDragging() {
      return this.dragging;
   }

   public boolean release() {
      boolean captured = this.dragging;
      this.dragging = false;
      return captured;
   }

   @FunctionalInterface
   public interface Painter {
      void fill(int var1, int var2, int var3, int var4, int var5);
   }
}
