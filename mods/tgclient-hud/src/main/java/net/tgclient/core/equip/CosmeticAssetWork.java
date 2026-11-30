package net.tgclient.core.equip;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.MemoryCacheImageInputStream;

public final class CosmeticAssetWork {
   private static final Map<String, Long> FAILURES = new LinkedHashMap();
   private static final Semaphore ADMISSION = new Semaphore(10);
   private static final ThreadPoolExecutor WORKERS;

   public static synchronized boolean isCoolingDown(String key) {
      Long until = (Long)FAILURES.get(key);
      if (until == null) {
         return false;
      } else if (until > System.currentTimeMillis()) {
         return true;
      } else {
         FAILURES.remove(key);
         return false;
      }
   }

   public static synchronized void failed(String key) {
      if (FAILURES.size() >= 128) {
         FAILURES.remove(FAILURES.keySet().iterator().next());
      }

      FAILURES.put(key, System.currentTimeMillis() + 30000L);
   }

   private CosmeticAssetWork() {
   }

   public static boolean submit(Runnable task) {
      return submitUntilComplete((done) -> {
         try {
            task.run();
         } finally {
            done.run();
         }

      });
   }

   public static boolean submitUntilComplete(Consumer<Runnable> task) {
      if (!ADMISSION.tryAcquire()) {
         return false;
      } else {
         AtomicBoolean completed = new AtomicBoolean();
         Runnable done = () -> {
            if (completed.compareAndSet(false, true)) {
               ADMISSION.release();
            }

         };
         WORKERS.execute(() -> {
            try {
               task.accept(done);
            } catch (Throwable failure) {
               done.run();
               throw failure;
            }
         });
         return true;
      }
   }

   public static void validatePng(byte[] png) throws IOException {
      if (png.length > 1048576) {
         throw new IOException("Cosmetic image exceeds byte limit");
      } else {
         ImageReader reader = (ImageReader)ImageIO.getImageReadersByFormatName("png").next();

         try {
            MemoryCacheImageInputStream input = new MemoryCacheImageInputStream(new ByteArrayInputStream(png));

            try {
               reader.setInput(input);
               int width = reader.getWidth(0);
               int height = reader.getHeight(0);
               if (width < 1 || height < 1 || width > 4096 || height > 16384 || (long)width * (long)height > 16777216L) {
                  throw new IOException("Cosmetic image exceeds pixel limit");
               }
            } catch (Throwable var10) {
               try {
                  input.close();
               } catch (Throwable var9) {
                  var10.addSuppressed(var9);
               }

               throw var10;
            }

            input.close();
         } finally {
            reader.dispose();
         }

      }
   }

   static {
      WORKERS = new ThreadPoolExecutor(2, 2, 30L, TimeUnit.SECONDS, new ArrayBlockingQueue(10), (task) -> {
         Thread thread = new Thread(task, "TgClient-CosmeticDecode");
         thread.setDaemon(true);
         return thread;
      });
   }
}
