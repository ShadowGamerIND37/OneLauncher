package net.tgclient.core.equip;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class CosmeticWorkQueue implements AutoCloseable {
   private final Map<String, Runnable> pending = new LinkedHashMap();
   private final ExecutorService worker;
   private final int capacity;
   private boolean running;
   private boolean closed;

   public CosmeticWorkQueue(String name, int capacity) {
      this.capacity = capacity;
      this.worker = Executors.newSingleThreadExecutor((task) -> {
         Thread thread = new Thread(task, name);
         thread.setDaemon(true);
         return thread;
      });
   }

   public synchronized boolean submit(String slot, Runnable task) {
      if (!this.closed && (this.pending.containsKey(slot) || this.pending.size() < this.capacity)) {
         this.pending.put(slot, task);
         if (!this.running) {
            this.running = true;
            this.worker.execute(this::drain);
         }

         return true;
      } else {
         return false;
      }
   }

   private void drain() {
      while(true) {
         Runnable task;
         synchronized(this) {
            if (this.closed || this.pending.isEmpty()) {
               this.running = false;
               return;
            }

            String slot = (String)this.pending.keySet().iterator().next();
            task = (Runnable)this.pending.remove(slot);
         }

         try {
            task.run();
         } catch (RuntimeException failure) {
            System.err.println("[TgClientHUD] Cosmetic work failed (" + failure.getClass().getSimpleName() + ")");
         }
      }
   }

   public synchronized void cancel(String slot) {
      this.pending.remove(slot);
   }

   public synchronized void close() {
      this.closed = true;
      this.pending.clear();
      this.worker.shutdownNow();
   }
}
