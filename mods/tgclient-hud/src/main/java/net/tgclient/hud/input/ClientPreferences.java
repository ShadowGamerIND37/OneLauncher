package net.tgclient.hud.input;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

public final class ClientPreferences {
   private static final Properties VALUES = new Properties();
   private static Path file;

   private ClientPreferences() {
   }

   public static void initialize(Path path) {
      file = path;
      VALUES.clear();
      if (Files.exists(path, new LinkOption[0])) {
         try {
            InputStream in = Files.newInputStream(path);

            try {
               VALUES.load(in);
            } catch (Throwable var5) {
               if (in != null) {
                  try {
                     in.close();
                  } catch (Throwable var4) {
                     var5.addSuppressed(var4);
                  }
               }

               throw var5;
            }

            if (in != null) {
               in.close();
            }
         } catch (IOException e) {
            throw new IllegalStateException("Cannot load client preferences", e);
         }
      }

   }

   public static boolean flag(String key, boolean fallback) {
      return Boolean.parseBoolean(VALUES.getProperty(key, Boolean.toString(fallback)));
   }

   public static double number(String key, double fallback, double min, double max) {
      try {
         double value = Double.parseDouble(VALUES.getProperty(key, Double.toString(fallback)));
         return !Double.isNaN(value) && !Double.isInfinite(value) ? Math.max(min, Math.min(max, value)) : fallback;
      } catch (NumberFormatException var9) {
         return fallback;
      }
   }

   public static void set(String key, Object value) {
      VALUES.setProperty(key, String.valueOf(value));
   }

   public static void save() {
      if (file != null) {
         try {
            Files.createDirectories(file.getParent());
            Path temp = Files.createTempFile(file.getParent(), "preferences-", ".tmp");

            try {
               OutputStream out = Files.newOutputStream(temp);

               try {
                  VALUES.store(out, "TgClient client settings");
               } catch (Throwable var10) {
                  if (out != null) {
                     try {
                        out.close();
                     } catch (Throwable var9) {
                        var10.addSuppressed(var9);
                     }
                  }

                  throw var10;
               }

               if (out != null) {
                  out.close();
               }

               Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            } finally {
               Files.deleteIfExists(temp);
            }

         } catch (IOException e) {
            throw new IllegalStateException("Cannot save client preferences", e);
         }
      }
   }

   public static boolean guides() {
      return flag("alignment_guides", true);
   }

   public static boolean togglePauseTheme(boolean fastClientEnabled) {
      boolean enabled = !fastClientEnabled || flag("vanilla_pause_menu", false);
      set("vanilla_pause_menu", !enabled);
      save();
      return enabled;
   }

   public static boolean snap() {
      return flag("snapping", false);
   }

   public static int snapDistance() {
      return (int)number("snap_distance", (double)10.0F, (double)5.0F, (double)50.0F);
   }

   public static int backgroundLimit(int vanilla, boolean focused) {
      if (!focused && flag("background_fps", false)) {
         int limit = (int)number("background_fps_limit", (double)30.0F, (double)5.0F, (double)120.0F);
         return vanilla <= 0 ? limit : Math.min(vanilla, limit);
      } else {
         return vanilla;
      }
   }
}
