package net.tgclient.hud.layout;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class HudAlignment {
   public static final int ACTIVATE_PIXELS = 10;
   public static final int RELEASE_PIXELS = 15;

   private HudAlignment() {
   }

   public static void move(HudPosition moving, int x, int y, Iterable<? extends HudPosition> modules, int width, int height, float pixelsPerUnit, boolean guides, Set<Integer> guideX, Set<Integer> guideY) {
      move(moving, x, y, modules, width, height, pixelsPerUnit, guides, guideX, guideY, 0);
   }

   public static void move(HudPosition moving, int x, int y, Iterable<? extends HudPosition> modules, int width, int height, float pixelsPerUnit, boolean guides, Set<Integer> guideX, Set<Integer> guideY, int gridSize) {
      int[] previous = moving.getHudBounds();
      int[] bounds = HudControls.bounds(x, y, moving.getHudVisibleWidth(), moving.getHudVisibleHeight(), moving.getHudScale(), moving.getHudOffsetX(), moving.getHudOffsetY());
      int offsetX = x - bounds[0];
      int offsetY = y - bounds[1];
      int left = clamp(bounds[0], width - bounds[2]);
      int top = clamp(bounds[1], height - bounds[3]);
      if (gridSize > 0) {
         if (left > 0 && left < width - bounds[2]) {
            left = clamp(Math.round((float)x / (float)gridSize) * gridSize - offsetX, width - bounds[2]);
         }

         if (top > 0 && top < height - bounds[3]) {
            top = clamp(Math.round((float)y / (float)gridSize) * gridSize - offsetY, height - bounds[3]);
         }
      }

      if (guides) {
         List<Integer> xs = new ArrayList();
         List<Integer> ys = new ArrayList();
         anchors(xs, 0, width);
         anchors(ys, 0, height);

         for(HudPosition other : modules) {
            if (other != moving) {
               int[] b = other.getHudBounds();
               anchors(xs, b[0], b[2]);
               anchors(ys, b[1], b[3]);
            }
         }

         double pixels = (double)Math.max(1.0F, pixelsPerUnit);
         left = snap(left, previous[0], bounds[2], width, xs, pixels, guideX);
         top = snap(top, previous[1], bounds[3], height, ys, pixels, guideY);
      } else {
         guideX.clear();
         guideY.clear();
      }

      moving.setHudPosition(left + offsetX, top + offsetY);
   }

   private static void anchors(List<Integer> anchors, int start, int size) {
      anchors.add(start);
      anchors.add(start + size / 2);
      anchors.add(start + size);
   }

   private static int snap(int start, int previous, int size, int extent, List<Integer> targets, double pixels, Set<Integer> guides) {
      if (start != 0 && start != Math.max(0, extent - size)) {
         boolean held = false;
         if ((double)Math.abs(start - previous) * pixels <= (double)15.0F && previous >= 0 && previous <= Math.max(0, extent - size)) {
            for(int target : guides) {
               if (targets.contains(target) && (target == previous || target == previous + size / 2 || target == previous + size)) {
                  held = true;
               }
            }
         }

         guides.clear();
         double threshold = (double)10.0F / pixels;
         int best = start;
         double distance = threshold + (double)1.0F;
         if (held) {
            best = previous;
         } else {
            for(int target : targets) {
               for(int offset : new int[]{0, size / 2, size}) {
                  int candidate = target - offset;
                  double delta = (double)Math.abs(candidate - start);
                  if (candidate >= 0 && candidate <= Math.max(0, extent - size) && !(delta > threshold) && (delta < distance || delta == distance && candidate < best)) {
                     best = candidate;
                     distance = delta;
                  }
               }
            }
         }

         for(int target : targets) {
            if (target == best || target == best + size / 2 || target == best + size) {
               guides.add(target);
            }
         }

         return best;
      } else {
         guides.clear();
         guides.add(start == 0 ? 0 : extent);
         return start;
      }
   }

   public static void drawGuide(SquarePanel.Fill renderer, int position, boolean vertical, int extent) {
      for(int offset = -1; offset <= 1; ++offset) {
         int color = 15305246 | (offset == 0 ? 180 : 135) << 24;
         renderer.rect(vertical ? position + offset : 0, vertical ? 0 : position + offset, vertical ? 1 : extent, vertical ? extent : 1, color);
      }

   }

   private static int clamp(int value, int maximum) {
      return Math.max(0, Math.min(value, Math.max(0, maximum)));
   }
}
