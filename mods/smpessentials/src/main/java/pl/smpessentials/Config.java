package pl.smpessentials;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import pl.smpessentials.module.HudModule;
import pl.smpessentials.module.Module;
import pl.smpessentials.module.Modules;
import pl.smpessentials.module.Setting;

public class Config {
   public static Path file() {
      return FabricLoader.getInstance().getConfigDir().resolve("smpessentials.json");
   }

   public static void load() {
      Path path = file();
      if (!Files.exists(path, new LinkOption[0])) {
         save();
      } else {
         try {
            JsonElement parsed = JsonParser.parseString(Files.readString(path, StandardCharsets.UTF_8));
            if (!parsed.isJsonObject()) {
               return;
            }

            JsonObject root = parsed.getAsJsonObject();
            JsonObject modules = root.has("modules") && root.get("modules").isJsonObject() ? root.getAsJsonObject("modules") : new JsonObject();

            for(Module module : Modules.ALL) {
               if (modules.has(module.id) && modules.get(module.id).isJsonObject()) {
                  JsonObject data = modules.getAsJsonObject(module.id);
                  if (data.has("enabled")) {
                     module.enabled = data.get("enabled").getAsBoolean();
                  }

                  if (module instanceof HudModule) {
                     HudModule hud = (HudModule)module;
                     if (data.has("x")) {
                        hud.x = data.get("x").getAsDouble();
                     }

                     if (data.has("y")) {
                        hud.y = data.get("y").getAsDouble();
                     }

                     if (data.has("scale")) {
                        hud.scale = Math.max((double)0.5F, Math.min((double)3.0F, data.get("scale").getAsDouble()));
                     }
                  }

                  JsonObject settings = data.has("settings") && data.get("settings").isJsonObject() ? data.getAsJsonObject("settings") : new JsonObject();

                  for(Setting setting : module.settings) {
                     setting.load(settings.get(setting.id));
                  }
               }
            }
         } catch (RuntimeException | IOException exception) {
            SMPEssentials.LOGGER.warn("Could not read {}, using defaults", path, exception);
         }

      }
   }

   public static void save() {
      JsonObject modules = new JsonObject();

      for(Module module : Modules.ALL) {
         JsonObject data = new JsonObject();
         data.addProperty("enabled", module.enabled);
         if (module instanceof HudModule hud) {
            data.addProperty("x", hud.x);
            data.addProperty("y", hud.y);
            data.addProperty("scale", hud.scale);
         }

         JsonObject settings = new JsonObject();

         for(Setting setting : module.settings) {
            JsonElement value = setting.save();
            if (value != null) {
               settings.add(setting.id, value);
            }
         }

         data.add("settings", settings);
         modules.add(module.id, data);
      }

      JsonObject root = new JsonObject();
      root.add("modules", modules);
      Gson gson = (new GsonBuilder()).setPrettyPrinting().create();
      Path path = file();

      try {
         Files.createDirectories(path.getParent());
         Files.writeString(path, gson.toJson(root), StandardCharsets.UTF_8);
      } catch (IOException exception) {
         SMPEssentials.LOGGER.warn("Could not save {}", path, exception);
      }

   }
}
