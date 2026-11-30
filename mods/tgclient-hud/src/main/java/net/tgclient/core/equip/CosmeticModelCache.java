package net.tgclient.core.equip;

import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;
import java.util.function.ToLongFunction;

public final class CosmeticModelCache<T> {
   private static final long DEFAULT_BUDGET = 67108864L;
   private final long budget;
   private final ToLongFunction<T> weigh;
   private final Map<String, Entry<T>> ready;
   private final Set<String> pending;
   private final Map<String, Long> failed;
   private final AtomicLong accesses;
   private long weight;

   public CosmeticModelCache() {
      this(67108864L, (value) -> 131072L);
   }

   public CosmeticModelCache(long budget, ToLongFunction<T> weigh) {
      this.ready = new ConcurrentHashMap();
      this.pending = ConcurrentHashMap.newKeySet();
      this.failed = new ConcurrentHashMap();
      this.accesses = new AtomicLong();
      if (budget <= 0L) {
         throw new IllegalArgumentException("Positive cache budget required");
      } else {
         this.budget = budget;
         this.weigh = (ToLongFunction)Objects.requireNonNull(weigh);
      }
   }

   public T get(String key, Supplier<T> parse) {
      Entry<T> hit = (Entry)this.ready.get(key);
      if (hit != null) {
         hit.access = this.accesses.incrementAndGet();
         return hit.value;
      } else {
         Long until = (Long)this.failed.get(key);
         if (until != null && until > System.nanoTime()) {
            return null;
         } else {
            if (this.pending.add(key) && !CosmeticAssetWork.submit(() -> {
               try {
                  T result = (T)parse.get();
                  if (result != null) {
                     long bytes = Math.max(256L, this.weigh.applyAsLong(result));
                     if (bytes > this.budget) {
                        this.fail(key);
                        return;
                     }

                     this.admit(key, result, bytes);
                     return;
                  }

                  this.fail(key);
               } catch (RuntimeException var9) {
                  this.fail(key);
                  return;
               } finally {
                  this.pending.remove(key);
               }

            })) {
               this.pending.remove(key);
            }

            return null;
         }
      }
   }

   private synchronized void fail(String key) {
      if (this.failed.size() >= 512) {
         this.failed.remove(this.failed.keySet().iterator().next());
      }

      this.failed.put(key, System.nanoTime() + TimeUnit.SECONDS.toNanos(30L));
   }

   private synchronized void admit(String key, T value, long bytes) {
      while(true) {
         if (this.weight + bytes > this.budget) {
            Map.Entry<String, Entry<T>> oldest = null;

            for(Map.Entry<String, Entry<T>> candidate : this.ready.entrySet()) {
               if (oldest == null || ((Entry)candidate.getValue()).access < ((Entry)oldest.getValue()).access) {
                  oldest = candidate;
               }
            }

            if (oldest != null) {
               if (this.ready.remove(oldest.getKey(), oldest.getValue())) {
                  this.weight -= ((Entry)oldest.getValue()).weight;
               }
               continue;
            }
         }

         Entry<T> previous = (Entry)this.ready.put(key, new Entry(value, bytes, this.accesses.incrementAndGet()));
         this.weight += bytes - (previous == null ? 0L : previous.weight);
         this.failed.remove(key);
         return;
      }
   }

   private static final class Entry<T> {
      final T value;
      final long weight;
      volatile long access;

      Entry(T value, long weight, long access) {
         this.value = value;
         this.weight = weight;
         this.access = access;
      }
   }
}
