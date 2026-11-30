package net.tgclient.hud.input;

public final class ZoomMouseDelta {
   private double remainder;

   public int scale(int delta, double factor) {
      if (factor == (double)1.0F) {
         this.remainder = (double)0.0F;
         return delta;
      } else {
         double scaled = (double)delta * factor + this.remainder;
         int whole = (int)scaled;
         this.remainder = scaled - (double)whole;
         return whole;
      }
   }

   public void reset() {
      this.remainder = (double)0.0F;
   }
}
