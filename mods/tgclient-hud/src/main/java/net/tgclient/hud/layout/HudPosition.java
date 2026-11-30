package net.tgclient.hud.layout;

public abstract class HudPosition {
   private int hudX = 5;
   private int hudY = 5;
   private float hudScale = 2.0F;
   private boolean defaultPosition = true;
   private boolean defaultScale = true;
   private int edgeX;
   private int edgeY;
   private boolean preview;
   private int previewX;
   private int previewY;
   private float previewScale;

   public final int getHudEdgeX() {
      return this.edgeX;
   }

   public final int getHudEdgeY() {
      return this.edgeY;
   }

   public final void setHudEdges(int horizontal, int vertical) {
      this.edgeX = Integer.signum(horizontal);
      this.edgeY = Integer.signum(vertical);
   }

   public final boolean isHudPreview() {
      return this.preview || this.isHudEditing();
   }

   protected boolean isHudEditing() {
      return false;
   }

   protected final boolean isHudPreviewPanel() {
      return this.preview;
   }

   public final void withHudPreview(int x, int y, int width, int height, Runnable render) {
      if (this.preview) {
         throw new IllegalStateException("Nested HUD preview");
      } else {
         float scale = this.getHudScale();
         this.preview = true;

         try {
            double fit = Math.min((double)Math.max(1, width - 32) / (double)this.getHudVisibleWidth(), (double)Math.max(1, height - 32) / (double)this.getHudVisibleHeight());
            this.previewScale = (float)Math.min((double)scale, fit);
            this.previewX = x + (width - (int)Math.ceil((double)((float)this.getHudVisibleWidth() * this.previewScale))) / 2 + (int)Math.ceil((double)((float)this.getHudOffsetX() * this.previewScale));
            this.previewY = y + (height - (int)Math.ceil((double)((float)this.getHudVisibleHeight() * this.previewScale))) / 2 + (int)Math.ceil((double)((float)this.getHudOffsetY() * this.previewScale));
            render.run();
         } finally {
            this.preview = false;
         }

      }
   }

   public final void clampHudPosition(int width, int height) {
      int[] bounds = this.getHudBounds();
      int left = Math.max(0, Math.min(bounds[0], Math.max(0, width - bounds[2])));
      int top = Math.max(0, Math.min(bounds[1], Math.max(0, height - bounds[3])));
      if (left != bounds[0] || top != bounds[1]) {
         this.setHudPosition(this.getHudX() + left - bounds[0], this.getHudY() + top - bounds[1]);
      }

   }

   public final void resizeHud(float scale, int width, int height) {
      int[] before = this.getHudBounds();
      double limit = Math.min((double)width / (double)this.getHudVisibleWidth(), (double)height / (double)this.getHudVisibleHeight());
      float fitted = (float)Math.min((double)scale, limit);
      int[] box = HudControls.bounds(0, 0, this.getHudVisibleWidth(), this.getHudVisibleHeight(), fitted, this.getHudOffsetX(), this.getHudOffsetY());
      if (box[2] > width || box[3] > height) {
         float low = 0.01F;
         float high = fitted;

         for(int i = 0; i < 32; ++i) {
            float middle = (low + high) / 2.0F;
            box = HudControls.bounds(0, 0, this.getHudVisibleWidth(), this.getHudVisibleHeight(), middle, this.getHudOffsetX(), this.getHudOffsetY());
            if (box[2] <= width && box[3] <= height) {
               low = middle;
            } else {
               high = middle;
            }
         }

         fitted = low;
      }

      this.setHudScale(fitted);
      int[] after = this.getHudBounds();
      int dx = before[0] == 0 ? -after[0] : (before[0] + before[2] == width ? width - after[0] - after[2] : 0);
      int dy = before[1] == 0 ? -after[1] : (before[1] + before[3] == height ? height - after[1] - after[3] : 0);
      this.setHudPosition(this.getHudX() + dx, this.getHudY() + dy);
      this.clampHudPosition(width, height);
   }

   protected abstract boolean hasViewport();

   protected abstract int viewportWidth();

   protected abstract int viewportHeight();

   protected abstract float vanillaScale();

   public abstract String getName();

   public abstract int getHudWidth();

   public abstract int getHudHeight();

   protected boolean hasHudBackground() {
      return true;
   }

   private int hudPanelOffsetX() {
      return !"Keystrokes".equals(this.getName()) && !"ScoreboardMod".equals(this.getName()) && !"Block Overlay".equals(this.getName()) && !"Notifications".equals(this.getName()) && !"DamageIndicator".equals(this.getName()) ? 5 : 0;
   }

   public int getHudOffsetX() {
      return this.hasHudBackground() ? this.hudPanelOffsetX() : 0;
   }

   public int getHudOffsetY() {
      return this.getHudOffsetX() == 0 ? 0 : 4;
   }

   public final int getHudVisibleWidth() {
      return Math.max(1, this.getHudWidth() - (!this.hasHudBackground() && this.hudPanelOffsetX() != 0 ? 10 : 0));
   }

   public final int getHudVisibleHeight() {
      return Math.max(1, this.getHudHeight() - (!this.hasHudBackground() && this.hudPanelOffsetX() != 0 ? 8 : 0));
   }

   public final int[] getHudBounds() {
      return HudControls.bounds(this.getHudX(), this.getHudY(), this.getHudVisibleWidth(), this.getHudVisibleHeight(), this.getHudScale(), this.getHudOffsetX(), this.getHudOffsetY());
   }

   public final boolean usesDefaultHudPosition() {
      return this.defaultPosition;
   }

   public final void resetHudPosition() {
      this.defaultPosition = true;
      this.edgeX = this.edgeY = 0;
   }

   public final float getStoredHudScale() {
      return this.hudScale;
   }

   public final boolean usesDefaultHudScale() {
      return this.defaultScale;
   }

   public final void resetHudScale() {
      this.defaultScale = true;
   }

   protected final int hudListRows() {
      if (!this.hasViewport()) {
         return Integer.MAX_VALUE;
      } else {
         float scale = DefaultHudLayout.scale(this.viewportWidth(), this.viewportHeight());
         int gap = Math.max(4, Math.round(6.0F * DefaultHudLayout.scale(this.viewportWidth(), this.viewportHeight())));
         int top = gap * 5 + Math.round(34.0F * scale);
         return Math.max(1, (int)(((float)this.viewportHeight() * 0.38F - (float)top - (float)gap) / (17.0F * scale)));
      }
   }

   public int getHudX() {
      if (this.preview) {
         return this.previewX;
      } else if (!this.defaultPosition && this.edgeX != 0 && this.hasViewport()) {
         return this.edgeX < 0 ? HudControls.ceilPixel((double)this.getHudOffsetX() * (double)this.getHudScale()) : this.viewportWidth() - HudControls.ceilPixel((double)(this.getHudVisibleWidth() - this.getHudOffsetX()) * (double)this.getHudScale());
      } else {
         return this.defaultPosition && DefaultHudLayout.hasPosition(this.getName()) && this.hasViewport() ? this.defaultPoint()[0] : this.hudX;
      }
   }

   public int getHudY() {
      if (this.preview) {
         return this.previewY;
      } else if (!this.defaultPosition && this.edgeY != 0 && this.hasViewport()) {
         return this.edgeY < 0 ? HudControls.ceilPixel((double)this.getHudOffsetY() * (double)this.getHudScale()) : this.viewportHeight() - HudControls.ceilPixel((double)(this.getHudVisibleHeight() - this.getHudOffsetY()) * (double)this.getHudScale());
      } else {
         return this.defaultPosition && DefaultHudLayout.hasPosition(this.getName()) && this.hasViewport() ? this.defaultPoint()[1] : this.hudY;
      }
   }

   public float getHudScale() {
      if (this.preview) {
         return this.previewScale;
      } else if (this.defaultScale && DefaultHudLayout.hasPosition(this.getName()) && this.hasViewport()) {
         float scale = ReadableHudLayout.scale(this.getName(), this.viewportWidth(), this.viewportHeight(), this.getHudWidth(), this.getHudHeight(), this.vanillaScale());
         if (!this.defaultPosition && this.hudX >= 0 && this.hudY >= 0 && this.hudX < this.viewportWidth() && this.hudY < this.viewportHeight()) {
            double limit = (double)scale;
            if (this.edgeX == 0 && this.getHudOffsetX() > 0) {
               limit = Math.min(limit, (double)this.hudX / (double)this.getHudOffsetX());
            }

            if (this.edgeY == 0 && this.getHudOffsetY() > 0) {
               limit = Math.min(limit, (double)this.hudY / (double)this.getHudOffsetY());
            }

            limit = Math.min(limit, this.edgeX == 0 ? (double)(this.viewportWidth() - this.hudX) / (double)Math.max(1, this.getHudVisibleWidth() - this.getHudOffsetX()) : (double)this.viewportWidth() / (double)this.getHudVisibleWidth());
            limit = Math.min(limit, this.edgeY == 0 ? (double)(this.viewportHeight() - this.hudY) / (double)Math.max(1, this.getHudVisibleHeight() - this.getHudOffsetY()) : (double)this.viewportHeight() / (double)this.getHudVisibleHeight());
            scale = (float)limit;
            if ((double)scale > limit) {
               scale = Math.nextDown(scale);
            }
         }

         return Math.max(0.01F, scale);
      } else {
         return this.defaultPosition && DefaultHudLayout.hasPosition(this.getName()) && this.hasViewport() ? this.hudScale * DefaultHudLayout.scale(this.viewportWidth(), this.viewportHeight()) / 2.0F : this.hudScale;
      }
   }

   protected int[] defaultPoint() {
      int width = this.defaultScale ? (int)Math.ceil((double)((float)this.getHudVisibleWidth() * this.getHudScale())) : Math.round((float)this.getHudVisibleWidth() * this.getHudScale());
      int height = this.defaultScale ? (int)Math.ceil((double)((float)this.getHudVisibleHeight() * this.getHudScale())) : Math.round((float)this.getHudVisibleHeight() * this.getHudScale());
      int[] point = this.defaultScale ? ReadableHudLayout.position(this.getName(), this.viewportWidth(), this.viewportHeight(), width, height, this.vanillaScale()) : DefaultHudLayout.position(this.getName(), this.viewportWidth(), this.viewportHeight(), width, height, this.vanillaScale());
      point[0] += (int)Math.ceil((double)((float)this.getHudOffsetX() * this.getHudScale()));
      point[1] += (int)Math.ceil((double)((float)this.getHudOffsetY() * this.getHudScale()));
      return point;
   }

   public void setHudX(int x) {
      this.setHudPosition(x, this.getHudY());
   }

   public void setHudY(int y) {
      this.setHudPosition(this.getHudX(), y);
   }

   public void setHudPosition(int x, int y) {
      if (this.defaultPosition || this.defaultScale) {
         this.hudScale = this.getHudScale();
      }

      this.hudX = x;
      this.hudY = y;
      this.defaultPosition = false;
      this.defaultScale = false;
      this.edgeX = this.edgeY = 0;
      if (this.hasViewport()) {
         int[] bounds = HudControls.bounds(x, y, this.getHudVisibleWidth(), this.getHudVisibleHeight(), this.hudScale, this.getHudOffsetX(), this.getHudOffsetY());
         this.edgeX = bounds[0] == 0 ? -1 : (bounds[0] + bounds[2] == this.viewportWidth() ? 1 : 0);
         this.edgeY = bounds[1] == 0 ? -1 : (bounds[1] + bounds[3] == this.viewportHeight() ? 1 : 0);
      }

   }

   public void setHudScale(float scale) {
      if (this.defaultPosition && this.hasViewport()) {
         int[] point = this.defaultPoint();
         this.setHudPosition(point[0], point[1]);
      }

      this.setStoredHudScale(scale);
   }

   public final void setStoredHudScale(float scale) {
      this.hudScale = Math.max(0.01F, Math.min(10.0F, scale));
      this.defaultScale = false;
   }
}
