package net.tgclient.core.presence;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.atomic.AtomicBoolean;
import net.tgclient.core.provider.CosmeticProvider;

public final class PresenceTracker {
   private static final long HEARTBEAT_MS = 60000L;
   private static final long HEARTBEAT_JITTER_MS = 10000L;
   private final CosmeticProvider provider;
   private final ScheduledExecutorService executor;
   private final AtomicBoolean heartbeatInFlight = new AtomicBoolean(false);
   private UUID activePlayer;
   private long nextHeartbeat;

   public PresenceTracker(CosmeticProvider provider) {
      this.provider = provider;
      this.executor = Executors.newSingleThreadScheduledExecutor((runnable) -> {
         Thread thread = new Thread(runnable, "TgClientCore-Presence");
         thread.setDaemon(true);
         return thread;
      });
   }

   public void tick(UUID self, String username, boolean onlineAccount, String server) {
      if (!this.executor.isShutdown()) {
         if (self == null) {
            this.activePlayer = null;
            this.nextHeartbeat = 0L;
         } else {
            if (!self.equals(this.activePlayer)) {
               this.activePlayer = self;
               this.nextHeartbeat = 0L;
            }

            long now = System.currentTimeMillis();
            if (now >= this.nextHeartbeat && this.heartbeatInFlight.compareAndSet(false, true)) {
               long jitter = Math.floorMod(self.getMostSignificantBits() ^ self.getLeastSignificantBits(), 20001L) - 10000L;
               this.nextHeartbeat = now + 60000L + jitter;
               this.executor.execute(() -> {
                  try {
                     this.provider.heartbeat(self, username, onlineAccount, server);
                  } finally {
                     this.heartbeatInFlight.set(false);
                  }

               });
            }

         }
      }
   }

   public List<OnlinePlayer> online() {
      return List.of();
   }

   public void close() {
      this.activePlayer = null;
      this.executor.shutdownNow();
   }
}
