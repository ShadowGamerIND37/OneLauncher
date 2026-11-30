package net.tgclient.hud.layout;

import java.util.Objects;
import net.tgclient.hud.render.Theme;

public final class MenuPanelLayout {
   public static final int CONTENT_PAD = 24;
   public static final int HEADER_WIDTH = 144;
   public static final int HEADER_HEIGHT = 52;
   public static final int HEADER_GAP = 12;
   public static final int CLOSE_SIZE = 48;

   private MenuPanelLayout() {
   }

   public static int headerY(int panelY) {
      return panelY - 12 - 52;
   }

   public static int[] presetsBounds(int x, int panelY) {
      return new int[]{x + 144 + 24 + 52, headerY(panelY), 52, 52};
   }

   public static int[] settingsBounds(int x, int panelY) {
      return new int[]{x + 144 + 12, headerY(panelY), 52, 52};
   }

   public static int[] modulesBounds(int x, int panelY) {
      return new int[]{x, headerY(panelY), 144, 52};
   }

   public static void tab(SquarePanel.Fill fill, int[] bounds, boolean active, boolean hovered) {
      int x = bounds[0];
      int y = bounds[1];
      int w = bounds[2];
      int h = bounds[3];
      if (active) {
         Objects.requireNonNull(fill);
         Theme.primaryButton(fill::rect, x, y, w, h, hovered);
      } else {
         int r = Math.max(0, Math.min(4, Math.min(w, h) / 2));
         fill.rect(x + r, y, w - r * 2, h, hovered ? -265935322 : -434760170);
         fill.rect(x, y + r, w, h - r * 2, hovered ? -265935322 : -434760170);
         int border = hovered ? 1716419583 : -13421773;
         for(int i = 0; i < r; ++i) {
            int dx = r - i;
            fill.rect(x + dx, y + i, w - dx * 2, 1, border);
            fill.rect(x + dx, y + h - 1 - i, w - dx * 2, 1, border);
         }

         fill.rect(x + r, y, w - r * 2, 1, border);
         fill.rect(x + r, y + h - 1, w - r * 2, 1, border);
         fill.rect(x, y + r, 1, h - r * 2, border);
         fill.rect(x + w - 1, y + r, 1, h - r * 2, border);
      }
   }

   public static int presetRowHeight(int panelHeight, int count, int lineHeight) {
      return Math.max(Math.max(70, lineHeight * 2 + 28), (panelHeight - 88 - 24 - Math.max(0, count - 1) * 10) / Math.max(1, count));
   }

   public static int[] socialsBounds(int x, int panelY) {
      return new int[]{x + 144 + 36 + 104, headerY(panelY), 52, 52};
   }

   public static int[] closeBounds(int[] panel) {
      return new int[]{panel[0] + panel[2] - 48, headerY(panel[1]) + 2, 48, 48};
   }

   public static int[] toGui(int[] bounds, float scale) {
      int x = Math.round((float)bounds[0] / scale);
      int y = Math.round((float)bounds[1] / scale);
      return new int[]{x, y, Math.round((float)(bounds[0] + bounds[2]) / scale) - x, Math.round((float)(bounds[1] + bounds[3]) / scale) - y};
   }
}
