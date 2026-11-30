package net.tgclient.hud.layout;

public final class PagedScrollbar {
   private final Scrollbar scrollbar = new Scrollbar();
   private int x;
   private int y;
   private int width;
   private int height;
   private int rows;
   private int count;
   private int page;

   public void layout(int x, int y, int width, int height, int rows, int count, int page) {
      this.x = x;
      this.y = y;
      this.width = width;
      this.height = height;
      this.rows = Math.max(1, rows);
      this.count = Math.max(0, count);
      this.page = Math.max(0, Math.min(this.lastPage(), page));
      if (this.maximum() == (double)0.0F) {
         this.scrollbar.release();
      }

   }

   public void layoutScaled(int x, int y, int width, int height, int rows, int count, int page, float scale) {
      this.layout(Math.round((float)x * scale), Math.round((float)y * scale), Math.round((float)width * scale), Math.round((float)height * scale), rows, count, page);
   }

   private int lastPage() {
      return Math.max(0, (this.count - 1) / this.rows);
   }

   private double maximum() {
      return Math.max((double)0.0F, (double)this.count * (double)this.height / (double)this.rows - (double)this.height);
   }

   private double offset() {
      return this.lastPage() == 0 ? (double)0.0F : this.maximum() * (double)this.page / (double)this.lastPage();
   }

   public void paint(Scrollbar.Painter painter, double mouseX, double mouseY) {
      this.scrollbar.paint(painter, this.x, this.y, this.width, this.height, this.maximum(), this.offset(), mouseX, mouseY);
   }

   public int press(double mouseX, double mouseY) {
      return !(this.maximum() <= (double)0.0F) && Scrollbar.hit(mouseX, mouseY, this.x, this.y, this.width, this.height) ? this.toPage(this.scrollbar.press(mouseY, this.y, this.height, this.maximum(), this.offset())) : -1;
   }

   public int drag(double mouseY) {
      return this.scrollbar.isDragging() ? this.toPage(this.scrollbar.drag(mouseY, this.y, this.height, this.maximum())) : -1;
   }

   private int toPage(double offset) {
      return this.maximum() <= (double)0.0F ? 0 : (int)Math.round(offset * (double)this.lastPage() / this.maximum());
   }

   public boolean release() {
      return this.scrollbar.release();
   }
}
