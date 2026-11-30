package net.tgclient.hud.launcher;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import net.tgclient.hud.TgClientHUDClient;
import net.tgclient.hud.input.ClientPreferences;

@Environment(EnvType.CLIENT)
public final class LauncherSkinPreference {
   private static final String CONFIG_KEY = "fastClientSkinEnabled";
   private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("tg-client-hud").resolve("launcher.json");
   private static final Gson GSON = (new GsonBuilder()).setPrettyPrinting().create();
   private static boolean loaded;
   private static boolean fastClientSkinEnabled = true;

   private LauncherSkinPreference() {
   }

   public static synchronized boolean isTgClientSkinEnabled() {
      load();
      return fastClientSkinEnabled;
   }

   public static synchronized boolean toggle() {
      load();
      fastClientSkinEnabled = !fastClientSkinEnabled;
      save();
      return fastClientSkinEnabled;
   }

   public static synchronized boolean togglePause() {
      load();
      fastClientSkinEnabled = ClientPreferences.togglePauseTheme(fastClientSkinEnabled);
      save();
      return fastClientSkinEnabled;
   }

   private static void load() {
      if (!loaded) {
         loaded = true;
         if (Files.exists(CONFIG_PATH, new LinkOption[0])) {
            try {
               JsonObject root = JsonParser.parseString(Files.readString(CONFIG_PATH)).getAsJsonObject();
               if (root.has("fastClientSkinEnabled") && root.get("fastClientSkinEnabled").isJsonPrimitive()) {
                  fastClientSkinEnabled = root.get("fastClientSkinEnabled").getAsBoolean();
               }
            } catch (Exception e) {
               TgClientHUDClient.LOGGER.warn("Failed to load launcher skin preference; using TgClient skin", e);
               fastClientSkinEnabled = true;
            }

         }
      }
   }

   private static void save() {
      JsonObject root = new JsonObject();
      root.addProperty("fastClientSkinEnabled", fastClientSkinEnabled);

      try {
         Files.createDirectories(CONFIG_PATH.getParent());
         Files.writeString(CONFIG_PATH, GSON.toJson(root));
      } catch (Exception e) {
         TgClientHUDClient.LOGGER.warn("Failed to save launcher skin preference", e);
      }

   }
}
