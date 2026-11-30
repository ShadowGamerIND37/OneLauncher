package net.tgclient.hud.network;

import java.lang.ref.WeakReference;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public final class TpsTracker {
   public static final TpsTracker SERVER = new TpsTracker();
   public static final long STALE_NANOS = 10000000000L;
   private WeakReference<Object> connection = new WeakReference((Object)null);
   private long ticks;
   private long received;
   private double estimate = Double.NaN;

   public synchronized String text(Object source) {
      double tps = this.value(source, System.nanoTime());
      return Double.isNaN(tps) ? "-- TPS" : (new DecimalFormat("0.#", DecimalFormatSymbols.getInstance(Locale.ROOT))).format(tps) + " TPS";
   }

   public synchronized void sample(Object source, long gameTime, long now) {
      long elapsed = now - this.received;
      long advanced = gameTime - this.ticks;
      if (source == this.connection.get() && elapsed > 0L && elapsed <= 10000000000L && advanced > 0L) {
         this.estimate = Math.max((double)0.0F, Math.min((double)20.0F, (double)advanced * (double)1.0E9F / (double)elapsed));
      } else {
         this.estimate = Double.NaN;
      }

      this.connection = new WeakReference(source);
      this.ticks = gameTime;
      this.received = now;
   }

   public synchronized double value(Object source, long now) {
      if (source == null || source != this.connection.get() || now < this.received || now - this.received > 10000000000L) {
         this.reset();
      }

      return this.estimate;
   }

   public synchronized void reset() {
      this.connection.clear();
      this.ticks = 0L;
      this.received = 0L;
      this.estimate = Double.NaN;
   }
}
