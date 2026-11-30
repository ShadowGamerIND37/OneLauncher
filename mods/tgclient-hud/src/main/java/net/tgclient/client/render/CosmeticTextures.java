package net.tgclient.client.render;

import java.io.ByteArrayInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicLong;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.core.equip.CosmeticAssetWork;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import org.slf4j.LoggerFactory;

@Environment(EnvType.CLIENT)
public final class CosmeticTextures {
   private static final long LIMIT = 134217728L;
   private static final long IDLE_NANOS = 30000000000L;
   private static final AtomicLong RESERVED = new AtomicLong();
   private static final Map<String, Entry> READY = new ConcurrentHashMap();
   private static final Set<String> PENDING = ConcurrentHashMap.newKeySet();
   private static final ConcurrentLinkedQueue<Entry> UPLOADS = new ConcurrentLinkedQueue();
   private static final Map<class_2960, Boolean> ALPHA = new ConcurrentHashMap();
   private static final Map<byte[], String> HASHES = new WeakHashMap();
   private static long ticks;
   private static volatile int generation;

   private CosmeticTextures() {
   }

   public static class_2960 get(String id, byte[] png) {
      return get(id, png, 1, 0);
   }

   public static class_2960 get(String id, byte[] png, int aspect, int delay) {
      if (png != null && png.length != 0) {
         int var10000 = generation;
         String key = var10000 + "-" + hash(png) + "-a" + Math.max(1, aspect) + "-d" + Math.max(0, delay);
         Entry ready = (Entry)READY.get(key);
         if (ready != null) {
            ready.lastUse = System.nanoTime();
            int frame = ready.delay == 0 ? 0 : (int)((ticks - ready.started) / (long)ready.delay % (long)ready.ids.length);
            return ready.ids[frame];
         } else {
            if (!CosmeticAssetWork.isCoolingDown(key) && PENDING.add(key)) {
               int epoch = generation;
               if (!CosmeticAssetWork.submitUntilComplete((done) -> prepare(key, png, Math.max(1, aspect), delay, epoch, done))) {
                  PENDING.remove(key);
               }
            }

            return null;
         }
      } else {
         return null;
      }
   }

   public static boolean isTranslucent(class_2960 id) {
      return (Boolean)ALPHA.getOrDefault(id, true);
   }

   private static void prepare(String key, byte[] png, int aspect, int delay, int epoch, Runnable done) {
      Entry entry = null;
      long reserved = 0L;

      try {
         CosmeticAssetWork.validatePng(png);
         class_1011 master = class_1011.method_4309(new ByteArrayInputStream(png));

         try {
            int width = master.method_4307();
            int count = Math.max(1, (int)((long)aspect * (long)master.method_4323() / (long)width));
            int height = master.method_4323() / count;
            if (height < 1) {
               throw new IllegalArgumentException("invalid film strip");
            }

            int frames = delay > 0 ? count : 1;
            CosmeticTextureQuality.Allocation allocation = CosmeticTextureQuality.reserve(RESERVED, 134217728L, width, height, frames);
            if (allocation == null) {
               throw new IllegalStateException("resident texture budget");
            }

            reserved = allocation.bytes;
            entry = new Entry(key, frames, reserved, delay, epoch, done);

            for(int frame = 0; frame < frames; ++frame) {
               class_1011 image = new class_1011(allocation.width, allocation.height, false);
               entry.images[frame] = image;
               int frameY = frame * height;
               CosmeticTextureQuality.Pixels source = (xx, yx) -> master.method_61940(xx, frameY + yx);

               for(int y = 0; y < allocation.height; ++y) {
                  for(int x = 0; x < allocation.width; ++x) {
                     int pixel = CosmeticTextureQuality.sample(source, x, y, width, height, allocation.width, allocation.height);
                     image.method_61941(x, y, pixel);
                     int alpha = pixel >>> 24;
                     entry.translucent |= alpha != 0 && alpha != 255;
                  }
               }
            }
         } catch (Throwable var26) {
            if (master != null) {
               try {
                  master.close();
               } catch (Throwable var24) {
                  var26.addSuppressed(var24);
               }
            }

            throw var26;
         }

         if (master != null) {
            master.close();
         }

         synchronized(CosmeticTextures.class) {
            if (epoch == generation) {
               UPLOADS.add(entry);
            } else {
               entry.closeImages();
               RESERVED.addAndGet(-reserved);
               done.run();
            }
         }
      } catch (Exception failure) {
         if (entry != null) {
            entry.closeImages();
         }

         RESERVED.addAndGet(-reserved);
         failed(key, failure);
         done.run();
      }

   }

   public static void tick() {
      ++ticks;
      long now = System.nanoTime();
      READY.values().removeIf((entryx) -> {
         if (now - entryx.lastUse <= 30000000000L) {
            return false;
         } else {
            release(entryx);
            return true;
         }
      });
      long uploaded = 0L;
      int frames = 0;

      while(frames < 4) {
         Entry entry = (Entry)UPLOADS.peek();
         if (entry == null) {
            break;
         }

         if (entry.epoch != generation) {
            UPLOADS.poll();
            release(entry);
         } else {
            class_1011 image = entry.images[entry.next];
            long size = (long)image.method_4307() * (long)image.method_4323() * 4L;
            if (frames > 0 && uploaded + size > 4194304L) {
               break;
            }

            try {
               class_2960 id = class_2960.method_60655("tgclientcore", "dynamic/" + entry.key + "/" + entry.next);
               class_1043 texture = new class_1043(() -> "tgclientcore/" + entry.key, image);
               entry.images[entry.next] = null;

               try {
                  class_310.method_1551().method_1531().method_4616(id, texture);
               } catch (Exception failure) {
                  texture.close();
                  throw failure;
               }

               entry.ids[entry.next++] = id;
               ALPHA.put(id, entry.translucent);
               uploaded += size;
               ++frames;
               if (entry.next == entry.ids.length) {
                  UPLOADS.poll();
                  entry.started = ticks;
                  entry.lastUse = now;
                  READY.put(entry.key, entry);
                  PENDING.remove(entry.key);
                  entry.done.run();
               }
            } catch (Exception failure) {
               UPLOADS.poll();
               release(entry);
               failed(entry.key, failure);
            }
         }
      }

   }

   public static synchronized void clear() {
      ++generation;
      SkinnedShieldRenderer.clear();

      for(Entry entry : READY.values()) {
         release(entry);
      }

      READY.clear();

      Entry entry;
      while((entry = (Entry)UPLOADS.poll()) != null) {
         release(entry);
      }

      PENDING.clear();
      HASHES.clear();
   }

   private static void release(Entry entry) {
      entry.closeImages();

      for(class_2960 id : entry.ids) {
         if (id != null) {
            class_310.method_1551().method_1531().method_4615(id);
            ALPHA.remove(id);
            SkinnedShieldRenderer.retire(id);
         }
      }

      RESERVED.addAndGet(-entry.bytes);
      entry.done.run();
   }

   private static void failed(String key, Exception failure) {
      CosmeticAssetWork.failed(key);
      PENDING.remove(key);
      LoggerFactory.getLogger("tgclientcore").warn("Cosmetic texture preparation failed ({})", failure.getClass().getSimpleName());
   }

   private static synchronized String hash(byte[] bytes) {
      return (String)HASHES.computeIfAbsent(bytes, (data) -> {
         try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data));
         } catch (NoSuchAlgorithmException failure) {
            throw new IllegalStateException(failure);
         }
      });
   }

   @Environment(EnvType.CLIENT)
   private static final class Entry {
      final String key;
      final class_1011[] images;
      final class_2960[] ids;
      final long bytes;
      final int delay;
      final int epoch;
      final Runnable done;
      boolean translucent;
      int next;
      long started;
      volatile long lastUse;

      Entry(String key, int frames, long bytes, int delay, int epoch, Runnable done) {
         this.key = key;
         this.images = new class_1011[frames];
         this.ids = new class_2960[frames];
         this.bytes = bytes;
         this.delay = delay <= 0 ? 0 : Math.max(1, Math.round((float)delay / 50.0F));
         this.epoch = epoch;
         this.done = done;
      }

      void closeImages() {
         for(int i = 0; i < this.images.length; ++i) {
            if (this.images[i] != null) {
               this.images[i].close();
               this.images[i] = null;
            }
         }

      }
   }
}
