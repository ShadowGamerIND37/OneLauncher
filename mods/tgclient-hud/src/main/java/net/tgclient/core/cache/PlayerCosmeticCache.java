package net.tgclient.core.cache;

import java.time.Clock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import net.tgclient.core.data.CatalogEntry;
import net.tgclient.core.data.PlayerCosmetics;
import net.tgclient.core.provider.CosmeticProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class PlayerCosmeticCache {
   private static final Logger LOGGER = LoggerFactory.getLogger("tgclientcore");
   static final int MAX_BATCH_SIZE = 100;
   static final int MAX_PLAYER_ENTRIES = 4096;
   static final long BATCH_WINDOW_MS = 25L;
   static final long MIN_REFRESH_MS = 30000L;
   static final long DEFAULT_REFRESH_MS = 120000L;
   static final long MAX_REFRESH_MS = 600000L;
   static final long EVICT_AFTER_MS = 600000L;
   static final long CATALOG_RETRY_MS = 30000L;
   static final long INITIAL_RETRY_MS = 5000L;
   static final long MAX_RETRY_MS = 120000L;
   static final long RENDER_DEMAND_MS = 5000L;
   static long APPEARANCE_POLL_MS = 30000L;
   private static final PlayerCosmetics LOADING = PlayerCosmetics.emptyInstance();
   private static final PlayerCosmetics NONE = PlayerCosmetics.emptyInstance();
   private final CosmeticProvider provider;
   private final Map<UUID, CompletableFuture<PlayerCosmetics>> pendingAssets;
   private final ConcurrentHashMap<UUID, CosmeticProvider.PlayerResult> descriptors;
   private final ConcurrentHashMap<UUID, CosmeticProvider.PlayerResult> preparing;
   private final ConcurrentHashMap<UUID, Long> renderAccess;
   private final Clock clock;
   private final ConcurrentHashMap<UUID, PlayerCosmetics> cache;
   private final ConcurrentHashMap<UUID, Long> revisions;
   private final ConcurrentHashMap<UUID, Long> fetchedAt;
   private final ConcurrentHashMap<UUID, Long> lastAccess;
   private final ConcurrentHashMap<UUID, Long> retryAfter;
   private final ConcurrentHashMap<UUID, Integer> failureCounts;
   private final ConcurrentHashMap<UUID, String> pending;
   private final ConcurrentHashMap<String, Boolean> activeNames;
   private final Set<UUID> activePlayers;
   private final ConcurrentHashMap<String, AppearanceUrls> appearanceByName;
   private final ConcurrentHashMap<UUID, AppearanceUrls> appearanceByUuid;
   private final ConcurrentHashMap<UUID, String> namesByUuid;
   private final Set<UUID> inFlight;
   private final ConcurrentHashMap<UUID, Long> playerEpochs;
   private final AtomicLong cacheEpoch;
   private final ConcurrentHashMap<UUID, CosmeticProvider.Ownership> owned;
   private final ConcurrentHashMap<UUID, Long> ownedFetchedAt;
   private final Set<UUID> ownedInFlight;
   private final AtomicBoolean catalogInFlight;
   private final AtomicBoolean batchScheduled;
   private final ScheduledExecutorService executor;
   private volatile List<CatalogEntry> catalog;
   private volatile boolean catalogLoaded;
   private volatile boolean catalogUnavailable;
   private volatile long catalogNextFetchAt;
   private volatile long refreshMs;
   private volatile boolean closed;
   private volatile boolean watching;
   private final Thread appearanceWatcher;
   private final Semaphore watchSignal;
   private final AtomicLong interestEpoch;
   private volatile Set<UUID> watched;

   public PlayerCosmeticCache(CosmeticProvider provider) {
      this(provider, true);
   }

   public PlayerCosmeticCache(CosmeticProvider provider, boolean enabled) {
      this(provider, Clock.systemUTC(), enabled);
   }

   PlayerCosmeticCache(CosmeticProvider provider, Clock clock) {
      this(provider, clock, true);
   }

   private PlayerCosmeticCache(CosmeticProvider provider, Clock clock, boolean enabled) {
      this.pendingAssets = new ConcurrentHashMap();
      this.descriptors = new ConcurrentHashMap();
      this.preparing = new ConcurrentHashMap();
      this.renderAccess = new ConcurrentHashMap();
      this.cache = new ConcurrentHashMap();
      this.revisions = new ConcurrentHashMap();
      this.fetchedAt = new ConcurrentHashMap();
      this.lastAccess = new ConcurrentHashMap();
      this.retryAfter = new ConcurrentHashMap();
      this.failureCounts = new ConcurrentHashMap();
      this.pending = new ConcurrentHashMap();
      this.activeNames = new ConcurrentHashMap();
      this.activePlayers = ConcurrentHashMap.newKeySet();
      this.appearanceByName = new ConcurrentHashMap();
      this.appearanceByUuid = new ConcurrentHashMap();
      this.namesByUuid = new ConcurrentHashMap();
      this.inFlight = ConcurrentHashMap.newKeySet();
      this.playerEpochs = new ConcurrentHashMap();
      this.cacheEpoch = new AtomicLong();
      this.owned = new ConcurrentHashMap();
      this.ownedFetchedAt = new ConcurrentHashMap();
      this.ownedInFlight = ConcurrentHashMap.newKeySet();
      this.catalogInFlight = new AtomicBoolean(false);
      this.batchScheduled = new AtomicBoolean(false);
      this.catalog = List.of();
      this.refreshMs = 120000L;
      this.watchSignal = new Semaphore(0);
      this.interestEpoch = new AtomicLong();
      this.watched = Set.of();
      this.provider = provider;
      this.clock = clock;
      this.closed = !enabled;
      AtomicInteger counter = new AtomicInteger(1);
      this.executor = Executors.newScheduledThreadPool(2, (runnable) -> {
         Thread thread = new Thread(runnable, "TgClientCore-Fetcher-" + counter.getAndIncrement());
         thread.setDaemon(true);
         return thread;
      });
      this.appearanceWatcher = new Thread(this::watchAppearance, "TgClient-Appearance-Updates");
      this.appearanceWatcher.setDaemon(true);
      if (!enabled) {
         this.executor.shutdownNow();
      } else if (provider.supportsAppearanceSnapshot()) {
         this.appearanceWatcher.start();
      }

   }

   public void setWatching(boolean enabled) {
      if (!this.closed && this.watching != enabled) {
         this.watching = enabled;
         this.interestEpoch.incrementAndGet();
         this.watchSignal.release();
      }
   }

   private void watchAppearance() {
      String etag = null;
      long etagEpoch = -1L;
      List<UUID> interest = List.of();
      int failures = 0;

      try {
         while(!this.closed) {
            if (!this.watching) {
               etag = null;
               interest = List.of();
               this.watchSignal.tryAcquire(500L, TimeUnit.MILLISECONDS);
            } else {
               long expectedCacheEpoch = this.cacheEpoch.get();
               long cutoff = this.clock.millis() - 2000L;
               List<UUID> nearby = this.lastAccess.entrySet().stream().filter((entry) -> (Long)entry.getValue() >= cutoff).sorted(Map.Entry.<UUID, Long>comparingByValue().reversed()).limit(64L).map(Map.Entry::getKey).sorted().toList();
               if (nearby.isEmpty()) {
                  etag = null;
                  interest = List.of();
                  this.watchSignal.tryAcquire(500L, TimeUnit.MILLISECONDS);
               } else {
                  if (!nearby.equals(interest)) {
                     etag = null;
                     interest = nearby;
                  }

                  this.watched = Set.copyOf(nearby);
                  long expectedInterest = this.interestEpoch.get();
                  if (etagEpoch != expectedCacheEpoch) {
                     etag = null;
                  }

                  CosmeticProvider.AppearanceSnapshot snapshot = this.provider.fetchAppearanceSnapshot(nearby, etag);
                  long waitMs;
                  synchronized(this) {
                     if (this.closed || !this.watching || expectedInterest != this.interestEpoch.get() || expectedCacheEpoch != this.cacheEpoch.get()) {
                        etag = null;
                        continue;
                     }

                     if (snapshot == null) {
                        waitMs = jittered(Math.min(30000L, 2000L << Math.min(failures++, 4)));
                     } else {
                        failures = 0;
                        if (snapshot.etag() != null && !snapshot.etag().isBlank()) {
                           etag = snapshot.etag();
                        }

                        etagEpoch = expectedCacheEpoch;
                        if (!snapshot.notModified()) {
                           this.applySnapshot(snapshot.players());
                        }

                        this.markValidated(nearby);
                        waitMs = jittered(APPEARANCE_POLL_MS);
                     }
                  }

                  this.watchSignal.tryAcquire(waitMs, TimeUnit.MILLISECONDS);
               }
            }
         }
      } catch (InterruptedException var19) {
         Thread.currentThread().interrupt();
      }

   }

   private void applySnapshot(List<CosmeticProvider.PlayerResult> players) {
      long now = this.clock.millis();
      synchronized(this) {
         if (!this.closed) {
            for(CosmeticProvider.PlayerResult result : players) {
               if (result != null && result.uuid() != null) {
                  UUID uuid = result.uuid();
                  this.rememberDescriptor(result);
                  if (!result.unchanged()) {
                     PlayerCosmetics cosmetics = result.cosmetics();
                     if (cosmetics != null) {
                        this.pendingAssets.remove(uuid);
                        this.cache.put(uuid, cosmetics.isEmpty() ? NONE : cosmetics);
                        this.revisions.put(uuid, result.revision());
                     }
                  }

                  AppearanceUrls appearance = new AppearanceUrls(result.skinUrl(), result.mojangCapeUrl(), result.appearanceRevision());
                  if (result.active()) {
                     this.activePlayers.add(uuid);
                     this.appearanceByUuid.put(uuid, appearance);
                  } else {
                     this.activePlayers.remove(uuid);
                     this.appearanceByUuid.remove(uuid);
                  }

                  String name = (String)this.namesByUuid.get(uuid);
                  if (name != null && !name.isBlank()) {
                     String nameKey = name.toLowerCase(Locale.ROOT);
                     if (result.active()) {
                        this.activeNames.put(nameKey, Boolean.TRUE);
                        this.appearanceByName.put(nameKey, appearance);
                     } else {
                        this.activeNames.remove(nameKey);
                        this.appearanceByName.remove(nameKey);
                     }
                  }

                  if (this.lastAccess.containsKey(uuid)) {
                     this.fetchedAt.put(uuid, now);
                  }

                  if (this.assetsResolved(result)) {
                     this.retryAfter.remove(uuid);
                     this.failureCounts.remove(uuid);
                  }

                  if (result.deferredCosmetics() == null && !result.unchanged()) {
                     this.awaitAssets(result);
                  } else {
                     this.requestPreparation(uuid);
                  }
               }
            }

         }
      }
   }

   private void rememberDescriptor(CosmeticProvider.PlayerResult result) {
      if (!result.unchanged()) {
         UUID uuid = result.uuid();
         if (result.deferredCosmetics() == null) {
            this.descriptors.remove(uuid);
         } else {
            CosmeticProvider.PlayerResult previous = (CosmeticProvider.PlayerResult)this.descriptors.get(uuid);
            if (previous == null || previous.revision() != result.revision()) {
               this.descriptors.put(uuid, result);
               this.pendingAssets.remove(uuid);
               this.preparing.remove(uuid);
            }

         }
      }
   }

   private boolean hasRenderDemand(UUID uuid) {
      Long at = (Long)this.renderAccess.get(uuid);
      return at != null && this.clock.millis() - at <= 5000L;
   }

   private boolean assetsResolved(CosmeticProvider.PlayerResult result) {
      CosmeticProvider.PlayerResult descriptor = (CosmeticProvider.PlayerResult)this.descriptors.get(result.uuid());
      return result.cosmetics() != null || result.unchanged() && (descriptor == null || Long.valueOf(descriptor.revision()).equals(this.revisions.get(result.uuid())));
   }

   private synchronized void requestPreparation(UUID uuid) {
      CosmeticProvider.PlayerResult descriptor = (CosmeticProvider.PlayerResult)this.descriptors.get(uuid);
      if (!this.closed && descriptor != null && this.hasRenderDemand(uuid) && !this.pendingAssets.containsKey(uuid) && (Long)this.retryAfter.getOrDefault(uuid, 0L) <= this.clock.millis() && !Long.valueOf(descriptor.revision()).equals(this.revisions.get(uuid)) && this.preparing.putIfAbsent(uuid, descriptor) == null) {
         long epoch = this.cacheEpoch.get();
         this.executor.execute(() -> {
            try {
               if (!this.closed && this.cacheEpoch.get() == epoch && this.descriptors.get(uuid) == descriptor && this.hasRenderDemand(uuid)) {
                  CompletableFuture<PlayerCosmetics> future;
                  try {
                     future = descriptor.prepareCosmetics();
                     if (future == null) {
                        future = CompletableFuture.completedFuture(null);
                     }
                  } catch (RuntimeException failure) {
                     future = CompletableFuture.failedFuture(failure);
                  }

                  synchronized(this) {
                     if (!this.closed && this.cacheEpoch.get() == epoch && this.descriptors.get(uuid) == descriptor && this.hasRenderDemand(uuid)) {
                        this.awaitAssets(new CosmeticProvider.PlayerResult(uuid, descriptor.revision(), descriptor.active(), false, descriptor.skinUrl(), descriptor.mojangCapeUrl(), descriptor.appearanceRevision(), (PlayerCosmetics)null, future));
                        return;
                     }

                     return;
                  }
               }
            } finally {
               this.preparing.remove(uuid, descriptor);
            }

         });
      }
   }

   private void awaitAssets(CosmeticProvider.PlayerResult result) {
      CompletableFuture<PlayerCosmetics> future = result.pendingCosmetics();
      if (future != null && !result.unchanged()) {
         UUID uuid = result.uuid();
         if (this.pendingAssets.put(uuid, future) != future) {
            long epoch = this.cacheEpoch.get();
            long playerEpoch = (Long)this.playerEpochs.getOrDefault(uuid, 0L);
            future.whenComplete((cosmetics, failure) -> {
               synchronized(this) {
                  if (!this.closed && this.cacheEpoch.get() == epoch && (Long)this.playerEpochs.getOrDefault(uuid, 0L) == playerEpoch && this.pendingAssets.get(uuid) == future) {
                     this.pendingAssets.remove(uuid);
                     if (this.descriptors.containsKey(uuid) && !this.hasRenderDemand(uuid)) {
                        this.cache.remove(uuid, LOADING);
                     } else if (failure == null && cosmetics != null) {
                        this.cache.put(uuid, cosmetics.isEmpty() ? NONE : cosmetics);
                        this.revisions.put(uuid, result.revision());
                        this.fetchedAt.put(uuid, this.clock.millis());
                        this.retryAfter.remove(uuid);
                        this.failureCounts.remove(uuid);
                     } else {
                        if (!this.descriptors.containsKey(uuid)) {
                           this.fetchedAt.remove(uuid);
                        }

                        this.fail(uuid);
                     }
                  }
               }
            });
         }
      }
   }

   private void markValidated(List<UUID> uuids) {
      long now = this.clock.millis();

      for(UUID uuid : uuids) {
         if (this.lastAccess.containsKey(uuid)) {
            this.fetchedAt.put(uuid, now);
         }
      }

   }

   private static long jittered(long base) {
      if (base <= 1L) {
         return base;
      } else {
         long half = base / 2L;
         return half + ThreadLocalRandom.current().nextLong(base - half + 1L);
      }
   }

   public Optional<PlayerCosmetics> get(UUID uuid, String name) {
      if (this.closed) {
         return Optional.empty();
      } else if (uuid.version() == 2) {
         return Optional.empty();
      } else {
         long now = this.clock.millis();
         this.renderAccess.put(uuid, now);
         this.observeMetadata(uuid, name);
         CosmeticProvider.PlayerResult descriptor = (CosmeticProvider.PlayerResult)this.descriptors.get(uuid);
         if (descriptor != null && !Long.valueOf(descriptor.revision()).equals(this.revisions.get(uuid))) {
            this.requestPreparation(uuid);
         }

         PlayerCosmetics existing = (PlayerCosmetics)this.cache.get(uuid);
         if (existing == null) {
            if ((Long)this.retryAfter.getOrDefault(uuid, 0L) > now) {
               return Optional.empty();
            } else {
               if (this.cache.putIfAbsent(uuid, LOADING) == null) {
                  if (!this.descriptors.containsKey(uuid)) {
                     this.queue(uuid, name);
                  }

                  if (this.watching && !this.watched.contains(uuid) && this.watched.size() < 64) {
                     this.interestEpoch.incrementAndGet();
                     if (this.watchSignal.availablePermits() == 0) {
                        this.watchSignal.release();
                     }
                  }
               }

               return Optional.empty();
            }
         } else if (existing == LOADING) {
            return Optional.empty();
         } else {
            long jitter = Math.floorMod(uuid.getLeastSignificantBits(), 30001L);
            Long loadedAt = (Long)this.fetchedAt.get(uuid);
            if (loadedAt == null || !this.descriptors.containsKey(uuid) && this.failureCounts.containsKey(uuid) || now - loadedAt >= this.refreshMs + jitter) {
               this.queue(uuid, name);
            }

            return Optional.of(existing);
         }
      }
   }

   public void observeMetadata(UUID uuid, String name) {
      if (!this.closed && uuid.version() != 2) {
         long now = this.clock.millis();
         this.lastAccess.put(uuid, now);
         Long loadedAt = (Long)this.fetchedAt.get(uuid);
         long jitter = Math.floorMod(uuid.getLeastSignificantBits(), 30001L);
         if (loadedAt == null || now - loadedAt >= this.refreshMs + jitter) {
            this.queue(uuid, name);
         }

      }
   }

   private void queue(UUID uuid, String name) {
      if ((Long)this.retryAfter.getOrDefault(uuid, 0L) <= this.clock.millis()) {
         if (this.inFlight.add(uuid)) {
            this.pending.put(uuid, name == null ? "" : name);
            this.scheduleBatch(25L);
         }
      }
   }

   private synchronized void scheduleBatch(long delayMs) {
      if (!this.closed) {
         if (this.batchScheduled.compareAndSet(false, true)) {
            this.executor.schedule(this::flushBatch, delayMs, TimeUnit.MILLISECONDS);
         }

      }
   }

   private void flushBatch() {
      this.batchScheduled.set(false);
      List<CosmeticProvider.PlayerRequest> requests = new ArrayList(100);

      for(Map.Entry<UUID, String> entry : this.pending.entrySet()) {
         if (requests.size() == 100) {
            break;
         }

         if (this.pending.remove(entry.getKey(), entry.getValue())) {
            CosmeticProvider.PlayerResult descriptor = (CosmeticProvider.PlayerResult)this.descriptors.get(entry.getKey());
            requests.add(new CosmeticProvider.PlayerRequest((UUID)entry.getKey(), (String)entry.getValue(), descriptor == null ? (Long)this.revisions.get(entry.getKey()) : descriptor.revision()));
         }
      }

      if (!requests.isEmpty()) {
         try {
            long expectedCacheEpoch = this.cacheEpoch.get();
            Map<UUID, Long> expectedPlayerEpochs = new HashMap();

            for(CosmeticProvider.PlayerRequest request : requests) {
               expectedPlayerEpochs.put(request.uuid(), (Long)this.playerEpochs.getOrDefault(request.uuid(), 0L));
            }

            CosmeticProvider.BatchResult response = this.provider.fetchBatch(requests);
            if (!this.closed) {
               if (response == null) {
                  this.failBatch(requests);
                  return;
               }

               this.updateRefreshInterval(response.refreshAfterSeconds());
               Map<UUID, CosmeticProvider.PlayerResult> byUuid = new HashMap();

               for(CosmeticProvider.PlayerResult result : response.players()) {
                  if (result != null && result.uuid() != null) {
                     byUuid.put(result.uuid(), result);
                  }
               }

               long now = this.clock.millis();

               for(CosmeticProvider.PlayerRequest request : requests) {
                  synchronized(this) {
                     if (this.closed) {
                        return;
                     }

                     if (this.cacheEpoch.get() == expectedCacheEpoch && ((Long)expectedPlayerEpochs.get(request.uuid())).equals(this.playerEpochs.getOrDefault(request.uuid(), 0L))) {
                        CosmeticProvider.PlayerResult result = (CosmeticProvider.PlayerResult)byUuid.get(request.uuid());
                        if (result == null) {
                           this.fail(request.uuid());
                        } else {
                           this.rememberDescriptor(result);
                           if (!result.unchanged()) {
                              PlayerCosmetics cosmetics = result.cosmetics();
                              if (cosmetics != null) {
                                 this.pendingAssets.remove(request.uuid());
                                 this.cache.put(request.uuid(), cosmetics.isEmpty() ? NONE : cosmetics);
                                 this.revisions.put(request.uuid(), result.revision());
                              }
                           }

                           String requestedName = request.name();
                           AppearanceUrls appearance = new AppearanceUrls(result.skinUrl(), result.mojangCapeUrl(), result.appearanceRevision());
                           if (result.active()) {
                              this.activePlayers.add(request.uuid());
                              this.appearanceByUuid.put(request.uuid(), appearance);
                           } else {
                              this.activePlayers.remove(request.uuid());
                              this.appearanceByUuid.remove(request.uuid());
                           }

                           if (requestedName != null && !requestedName.isBlank()) {
                              String previousName = (String)this.namesByUuid.put(request.uuid(), requestedName);
                              if (previousName != null && !previousName.equalsIgnoreCase(requestedName)) {
                                 String previousKey = previousName.toLowerCase(Locale.ROOT);
                                 this.activeNames.remove(previousKey);
                                 this.appearanceByName.remove(previousKey);
                              }

                              if (result.active()) {
                                 String nameKey = requestedName.toLowerCase(Locale.ROOT);
                                 this.activeNames.put(nameKey, Boolean.TRUE);
                                 this.appearanceByName.put(nameKey, appearance);
                              } else {
                                 String nameKey = requestedName.toLowerCase(Locale.ROOT);
                                 this.activeNames.remove(nameKey);
                                 this.appearanceByName.remove(nameKey);
                              }
                           }

                           this.fetchedAt.put(request.uuid(), now);
                           if (this.assetsResolved(result)) {
                              this.retryAfter.remove(request.uuid());
                              this.failureCounts.remove(request.uuid());
                           }

                           this.inFlight.remove(request.uuid());
                           if (result.deferredCosmetics() == null && !result.unchanged()) {
                              if (result.cosmetics() == null && result.pendingCosmetics() == null) {
                                 this.fail(request.uuid());
                              } else {
                                 this.awaitAssets(result);
                              }
                           } else {
                              this.requestPreparation(request.uuid());
                           }
                        }
                     } else {
                        this.inFlight.remove(request.uuid());
                        if (this.lastAccess.containsKey(request.uuid())) {
                           this.queue(request.uuid(), request.name());
                        }
                     }
                  }
               }

               return;
            }
         } catch (Exception failure) {
            LOGGER.warn("Cosmetic batch fetch failed for {} players", requests.size(), failure);
            this.failBatch(requests);
            return;
         } finally {
            this.evictUnused();
            if (!this.pending.isEmpty()) {
               this.scheduleBatch(0L);
            }

         }

      }
   }

   private void updateRefreshInterval(int refreshAfterSeconds) {
      if (refreshAfterSeconds > 0) {
         this.refreshMs = Math.max(30000L, Math.min(600000L, TimeUnit.SECONDS.toMillis((long)refreshAfterSeconds)));
      }
   }

   private void failBatch(List<CosmeticProvider.PlayerRequest> requests) {
      for(CosmeticProvider.PlayerRequest request : requests) {
         this.fail(request.uuid());
      }

   }

   private void fail(UUID uuid) {
      this.cache.remove(uuid, LOADING);
      int failures = (Integer)this.failureCounts.merge(uuid, 1, Integer::sum);
      long delay = Math.min(120000L, 5000L * (1L << Math.min(failures - 1, 5)));
      this.retryAfter.put(uuid, this.clock.millis() + delay);
      this.inFlight.remove(uuid);
   }

   private synchronized void evictUnused() {
      long cutoff = this.clock.millis() - 600000L;
      if (this.lastAccess.size() > 4096 || !this.lastAccess.values().stream().noneMatch((seen) -> seen < cutoff)) {
         List<Map.Entry<UUID, Long>> oldest = new ArrayList(this.lastAccess.entrySet());
         oldest.sort(Entry.comparingByValue());
         int target = Math.max(0, this.lastAccess.size() - 4096);
         int removed = 0;

         for(Map.Entry<UUID, Long> entry : oldest) {
            if ((Long)entry.getValue() >= cutoff && removed >= target) {
               break;
            }

            UUID uuid = (UUID)entry.getKey();
            if (!this.inFlight.contains(uuid)) {
               this.removePlayer(uuid, (Long)entry.getValue());
               ++removed;
            }
         }

      }
   }

   public Set<String> owned(UUID uuid) {
      if (this.closed) {
         return Set.of();
      } else if (uuid.version() == 2) {
         return Set.of();
      } else {
         Long ts = (Long)this.ownedFetchedAt.get(uuid);
         if (ts == null || this.clock.millis() - ts > 120000L) {
            this.scheduleOwnedFetch(uuid);
         }

         CosmeticProvider.Ownership snapshot = (CosmeticProvider.Ownership)this.owned.get(uuid);
         return snapshot == null ? Set.of() : snapshot.ids();
      }
   }

   public List<CatalogEntry> wardrobe(UUID uuid) {
      this.owned(uuid);
      Map<String, CatalogEntry> entries = new LinkedHashMap();
      CosmeticProvider.Ownership snapshot = (CosmeticProvider.Ownership)this.owned.get(uuid);
      Set<String> ids = snapshot == null ? Set.of() : snapshot.ids();

      for(CatalogEntry entry : this.catalog()) {
         if (entry.defaultOwned() || ids.contains(entry.id())) {
            entries.put(entry.id(), entry);
         }
      }

      if (!this.closed && this.provider.canEquipOwn() && snapshot != null) {
         for(CatalogEntry entry : snapshot.descriptors()) {
            if (ids.contains(entry.id())) {
               entries.put(entry.id(), entry);
            }
         }
      }

      return List.copyOf(entries.values());
   }

   private synchronized void scheduleOwnedFetch(UUID uuid) {
      if (!this.closed) {
         if (this.ownedInFlight.add(uuid)) {
            this.executor.execute(() -> {
               try {
                  CosmeticProvider.Ownership fetched = this.provider.ownership(uuid);
                  synchronized(this) {
                     if (!this.closed) {
                        if (fetched != null) {
                           this.owned.put(uuid, fetched);
                        }

                        this.ownedFetchedAt.put(uuid, this.clock.millis());
                        return;
                     }
                  }
               } catch (Exception e) {
                  LOGGER.warn("Owned fetch failed for {}", uuid, e);
                  return;
               } finally {
                  this.ownedInFlight.remove(uuid);
               }

            });
         }
      }
   }

   public synchronized List<CatalogEntry> catalog() {
      if (this.closed) {
         return List.of();
      } else {
         long now = this.clock.millis();
         if (now >= this.catalogNextFetchAt && this.catalogInFlight.compareAndSet(false, true)) {
            this.executor.execute(() -> {
               try {
                  List<CatalogEntry> fetched = this.provider.catalog();
                  if (!this.closed) {
                     if (fetched != null) {
                        this.catalog = List.copyOf(fetched);
                        this.catalogLoaded = true;
                        this.catalogUnavailable = false;
                        this.catalogNextFetchAt = this.clock.millis() + 120000L;
                     } else {
                        this.catalogUnavailable = true;
                        this.catalogNextFetchAt = this.clock.millis() + 30000L;
                     }

                     return;
                  }
               } catch (Exception e) {
                  LOGGER.warn("Catalog fetch failed", e);
                  this.catalogUnavailable = true;
                  this.catalogNextFetchAt = this.clock.millis() + 30000L;
                  return;
               } finally {
                  this.catalogInFlight.set(false);
               }

            });
         }

         return this.catalog;
      }
   }

   public boolean isCatalogLoaded() {
      return this.catalogLoaded;
   }

   public boolean isCatalogUnavailable() {
      return this.catalogUnavailable;
   }

   boolean isCatalogFetchInFlight() {
      return this.catalogInFlight.get();
   }

   public boolean isActiveName(String name) {
      return name != null && this.activeNames.containsKey(name.toLowerCase(Locale.ROOT));
   }

   public boolean isActive(UUID uuid) {
      return uuid != null && this.activePlayers.contains(uuid);
   }

   public AppearanceUrls appearance(String name) {
      return name == null ? PlayerCosmeticCache.AppearanceUrls.empty() : (AppearanceUrls)this.appearanceByName.getOrDefault(name.toLowerCase(Locale.ROOT), PlayerCosmeticCache.AppearanceUrls.empty());
   }

   public AppearanceUrls appearance(UUID uuid) {
      return uuid == null ? PlayerCosmeticCache.AppearanceUrls.empty() : (AppearanceUrls)this.appearanceByUuid.getOrDefault(uuid, PlayerCosmeticCache.AppearanceUrls.empty());
   }

   public synchronized void invalidateCosmetics() {
      this.cacheEpoch.incrementAndGet();
      this.cache.clear();
      this.revisions.clear();
      this.pendingAssets.clear();
      this.descriptors.clear();
      this.preparing.clear();
      this.fetchedAt.clear();
      this.retryAfter.clear();
      this.failureCounts.clear();
   }

   public synchronized void invalidateAll() {
      this.cacheEpoch.incrementAndGet();
      this.cache.clear();
      this.activeNames.clear();
      this.activePlayers.clear();
      this.appearanceByName.clear();
      this.appearanceByUuid.clear();
      this.namesByUuid.clear();
      this.revisions.clear();
      this.pendingAssets.clear();
      this.descriptors.clear();
      this.preparing.clear();
      this.renderAccess.clear();
      this.fetchedAt.clear();
      this.lastAccess.clear();
      this.retryAfter.clear();
      this.failureCounts.clear();
      this.owned.clear();
      this.ownedFetchedAt.clear();
   }

   public synchronized void close() {
      this.closed = true;
      this.appearanceWatcher.interrupt();
      this.pending.clear();
      this.inFlight.clear();
      this.executor.shutdownNow();
      this.invalidateAll();
      this.catalog = List.of();
      this.catalogLoaded = false;
   }

   public synchronized void invalidate(UUID uuid) {
      this.playerEpochs.merge(uuid, 1L, Long::sum);
      this.removePlayer(uuid, (Long)null);
      this.owned.remove(uuid);
      this.ownedFetchedAt.remove(uuid);
   }

   private synchronized void removePlayer(UUID uuid, Long expectedLastAccess) {
      this.cache.remove(uuid);
      this.revisions.remove(uuid);
      this.pendingAssets.remove(uuid);
      this.descriptors.remove(uuid);
      this.preparing.remove(uuid);
      this.renderAccess.remove(uuid);
      this.fetchedAt.remove(uuid);
      this.retryAfter.remove(uuid);
      this.failureCounts.remove(uuid);
      this.activePlayers.remove(uuid);
      this.appearanceByUuid.remove(uuid);
      String name = (String)this.namesByUuid.remove(uuid);
      if (name != null) {
         String nameKey = name.toLowerCase(Locale.ROOT);
         this.activeNames.remove(nameKey);
         this.appearanceByName.remove(nameKey);
      }

      if (expectedLastAccess == null) {
         this.lastAccess.remove(uuid);
      } else {
         this.lastAccess.remove(uuid, expectedLastAccess);
      }

   }

   public int size() {
      return this.cache.size();
   }

   public static record AppearanceUrls(String skinUrl, String capeUrl, long revision) {
      public static AppearanceUrls empty() {
         return new AppearanceUrls((String)null, (String)null, 0L);
      }
   }
}
