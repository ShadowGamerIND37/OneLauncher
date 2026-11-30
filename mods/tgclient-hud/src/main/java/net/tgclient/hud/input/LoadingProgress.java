package net.tgclient.hud.input;

public final class LoadingProgress {
   private float displayed;
   private long previous;

   public float update(float actual, boolean done, long now) {
      float target = done ? 1.0F : Math.max(0.0F, Math.min(0.99F, actual));
      double seconds = this.previous == 0L ? 0.016666666666666666 : Math.max((double)0.0F, (double)(now - this.previous) / (double)1.0E9F);
      this.previous = now;
      if (done) {
         this.displayed = 1.0F;
      } else {
         this.displayed += (target - this.displayed) * (float)((double)1.0F - Math.exp((double)-12.0F * seconds));
      }

      this.displayed = Math.max(0.0F, Math.min(target, this.displayed));
      return this.displayed;
   }
}
