package net.tgclient.hud.layout;

public final class MenuIconButton {
   public static final int SIZE = Math.round(41.6F);

   private MenuIconButton() {
   }

   public static void draw(SquarePanel.Fill renderer, int x, int y, int size, boolean hovered, boolean pressed) {
      int border = pressed ? -9211021 : (hovered ? 1716419583 : -12961222);
      int fill = pressed ? -15724528 : (hovered ? -14998989 : -15329770);
      int r = Math.max(2, Math.min(size / 3, 12));
      int[] ci = cornerInsets(r);
      for(int i = 0; i < r; ++i) {
         renderer.rect(x + ci[i], y + i, size - ci[i] * 2, 1, border);
         renderer.rect(x + ci[i], y + size - 1 - i, size - ci[i] * 2, 1, border);
      }

      renderer.rect(x, y + r, size, 1, border);
      renderer.rect(x, y + size - r - 1, size, 1, border);
      renderer.rect(x, y + r, 1, size - r * 2, border);
      renderer.rect(x + size - 1, y + r, 1, size - r * 2, border);
      int inset = 1;
      int[] cj = cornerInsets(Math.max(1, r - inset));
      for(int i = 0; i < r - inset; ++i) {
         renderer.rect(x + inset + cj[i], y + inset + i, size - inset * 2 - cj[i] * 2, 1, fill);
         renderer.rect(x + inset + cj[i], y + size - inset - 1 - i, size - inset * 2 - cj[i] * 2, 1, fill);
      }

      renderer.rect(x + inset, y + inset + (r - inset), size - inset * 2, size - inset * 2 - (r - inset) * 2, fill);
   }

   private static int[] cornerInsets(int r) {
      int[] ci = new int[r];
      for(int i = 0; i < r; ++i) {
         int d = r - i;
         int sqrt = (int)Math.ceil(Math.sqrt((double)r * (double)r - (double)d * (double)d));
         ci[i] = Math.max(0, r - sqrt);
      }

      return ci;
   }

   public static int iconColor(boolean hovered) {
      return hovered ? -460552 : -5592406;
   }
}
