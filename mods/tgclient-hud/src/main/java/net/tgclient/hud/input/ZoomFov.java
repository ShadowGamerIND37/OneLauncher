package net.tgclient.hud.input;

public final class ZoomFov {
   private double factor = (double)1.0F;
   private long lastFrame;
   private double target = (double)1.0F;
   private double start = (double)1.0F;
   private long started;
   private double duration;

   public double apply(double fov, boolean active, double level, boolean smooth, long now) {
      return this.apply(fov, active, level, smooth, (double)200.0F, (double)200.0F, now);
   }

   public double apply(double fov, boolean active, double level, boolean smooth, double inMillis, double outMillis, long now) {
      double next = active ? (double)1.0F / Math.max((double)1.0F, level) : (double)1.0F;
      if (next != this.target) {
         this.start = this.factor;
         this.target = next;
         this.started = this.lastFrame == 0L ? now - 16666667L : now;
         this.duration = next < this.factor ? inMillis : outMillis;
      }

      this.lastFrame = now;
      if (smooth && !(this.duration <= (double)0.0F)) {
         double t = Math.max((double)0.0F, Math.min((double)1.0F, (double)(now - this.started) / (this.duration * (double)1000000.0F)));
         this.factor = this.start + (this.target - this.start) * t * t * ((double)3.0F - (double)2.0F * t);
      } else {
         this.factor = this.target;
      }

      return fov * this.factor;
   }

   public double factor() {
      return this.factor;
   }

   public double sensitivityFactor(boolean reduce) {
      return reduce ? this.factor : (double)1.0F;
   }

   public void reset() {
      this.factor = (double)1.0F;
      this.target = (double)1.0F;
      this.start = (double)1.0F;
      this.lastFrame = 0L;
   }
}
