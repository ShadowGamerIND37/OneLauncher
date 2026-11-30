package net.tgclient.hud.layout;

public final class HudResize {
   private final HudPosition module;
   private final double startX;
   private final double startY;
   private final double anchorX;
   private final double anchorY;
   private final int signX;
   private final int signY;
   private final int width;
   private final int height;
   private final float startScale;
   private boolean moved;

   public HudResize(HudPosition module, int corner, double mouseX, double mouseY) {
      this.module = module;
      this.startX = mouseX;
      this.startY = mouseY;
      this.signX = (corner & 1) == 0 ? -1 : 1;
      this.signY = (corner & 2) == 0 ? -1 : 1;
      this.width = module.getHudVisibleWidth();
      this.height = module.getHudVisibleHeight();
      this.startScale = module.getHudScale();
      int[] bounds = module.getHudBounds();
      this.anchorX = (double)(bounds[0] + (this.signX < 0 ? bounds[2] : 0));
      this.anchorY = (double)(bounds[1] + (this.signY < 0 ? bounds[3] : 0));
   }

   public void drag(double mouseX, double mouseY, int screenWidth, int screenHeight) {
      if (this.moved || mouseX != this.startX || mouseY != this.startY) {
         this.moved = true;
         double delta = ((mouseX - this.startX) * (double)this.signX * (double)this.width + (mouseY - this.startY) * (double)this.signY * (double)this.height) / ((double)this.width * (double)this.width + (double)this.height * (double)this.height);
         int currentWidth = this.module.getHudVisibleWidth();
         int currentHeight = this.module.getHudVisibleHeight();
         double availableX = this.signX < 0 ? this.anchorX : (double)screenWidth - this.anchorX;
         double availableY = this.signY < 0 ? this.anchorY : (double)screenHeight - this.anchorY;
         double limit = Math.min((double)10.0F, Math.min(availableX / (double)currentWidth, availableY / (double)currentHeight));
         float scale = (float)Math.min(limit, Math.max(Math.min((double)0.5F, limit), (double)this.startScale + delta));
         if ((double)scale > limit) {
            scale = Math.nextDown(scale);
         }

         if (!this.fits(scale, currentWidth, currentHeight, screenWidth, screenHeight)) {
            float low = 0.01F;
            float high = scale;

            for(int i = 0; i < 32; ++i) {
               float middle = (low + high) / 2.0F;
               if (this.fits(middle, currentWidth, currentHeight, screenWidth, screenHeight)) {
                  low = middle;
               } else {
                  high = middle;
               }
            }

            scale = low;
         }

         this.module.setHudScale(scale);
         scale = this.module.getHudScale();
         this.module.setHudPosition(origin(this.anchorX, this.signX, currentWidth, this.module.getHudOffsetX(), scale), origin(this.anchorY, this.signY, currentHeight, this.module.getHudOffsetY(), scale));
      }
   }

   private boolean fits(float scale, int width, int height, int screenWidth, int screenHeight) {
      int x = origin(this.anchorX, this.signX, width, this.module.getHudOffsetX(), scale);
      int y = origin(this.anchorY, this.signY, height, this.module.getHudOffsetY(), scale);
      int[] bounds = HudControls.bounds(x, y, width, height, scale, this.module.getHudOffsetX(), this.module.getHudOffsetY());
      return bounds[0] >= 0 && bounds[1] >= 0 && bounds[0] + bounds[2] <= screenWidth && bounds[1] + bounds[3] <= screenHeight;
   }

   private static int origin(double anchor, int sign, int size, int offset, float scale) {
      return (int)anchor + (sign < 0 ? -HudControls.ceilPixel((double)(size - offset) * (double)scale) : HudControls.ceilPixel((double)offset * (double)scale));
   }
}
