package net.tgclient.hud.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import java.awt.Color;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import net.tgclient.hud.gui.DisplaySpace;
import net.tgclient.hud.input.ClientPreferences;
import net.tgclient.hud.input.OwnNametagMigration;
import net.tgclient.hud.layout.HudPosition;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.modules.impl.hud.ArmorHUD;
import net.tgclient.hud.modules.impl.hud.ArrayListModule;
import net.tgclient.hud.modules.impl.hud.BiomeHUD;
import net.tgclient.hud.modules.impl.hud.CPSCounter;
import net.tgclient.hud.modules.impl.hud.ChatTimestamps;
import net.tgclient.hud.modules.impl.hud.ClockHUD;
import net.tgclient.hud.modules.impl.hud.ComboCounter;
import net.tgclient.hud.modules.impl.hud.CoordinatesModule;
import net.tgclient.hud.modules.impl.hud.DayCounter;
import net.tgclient.hud.modules.impl.hud.DirectionHUD;
import net.tgclient.hud.modules.impl.hud.FPSModule;
import net.tgclient.hud.modules.impl.hud.Keystrokes;
import net.tgclient.hud.modules.impl.hud.MemoryHUD;
import net.tgclient.hud.modules.impl.hud.PackDisplay;
import net.tgclient.hud.modules.impl.hud.PingDisplay;
import net.tgclient.hud.modules.impl.hud.PotionHUD;
import net.tgclient.hud.modules.impl.hud.SaturationHUD;
import net.tgclient.hud.modules.impl.hud.ServerInfoHUD;
import net.tgclient.hud.modules.impl.hud.ServerTPS;
import net.tgclient.hud.modules.impl.hud.SpeedHUD;
import net.tgclient.hud.modules.impl.movement.SprintModule;
import net.tgclient.hud.modules.impl.player.CosmeticsModule;
import net.tgclient.hud.modules.impl.player.ToggleSneak;
import net.tgclient.hud.modules.impl.render.BlockOverlayModule;
import net.tgclient.hud.modules.impl.render.Crosshair;
import net.tgclient.hud.modules.impl.render.DamageIndicator;
import net.tgclient.hud.modules.impl.render.TgClientSkinsModule;
import net.tgclient.hud.modules.impl.render.FullbrightModule;
import net.tgclient.hud.modules.impl.render.HitboxModule;
import net.tgclient.hud.modules.impl.render.MotionBlurModule;
import net.tgclient.hud.modules.impl.render.NametagIconModule;
import net.tgclient.hud.modules.impl.render.NoBossBar;
import net.tgclient.hud.modules.impl.render.NoHurtCam;
import net.tgclient.hud.modules.impl.render.Particles;
import net.tgclient.hud.modules.impl.render.PingOverlay;
import net.tgclient.hud.modules.impl.render.ScoreboardMod;
import net.tgclient.hud.modules.impl.render.TimeChanger;
import net.tgclient.hud.modules.impl.render.WaypointsModule;
import net.tgclient.hud.modules.impl.utility.AutoGG;
import net.tgclient.hud.modules.impl.utility.AutoText;
import net.tgclient.hud.modules.impl.utility.Notifications;
import net.tgclient.hud.modules.impl.utility.ToolWarning;
import net.tgclient.hud.modules.impl.utility.ZoomModule;
import net.tgclient.hud.modules.settings.BooleanSetting;
import net.tgclient.hud.modules.settings.ColorSetting;
import net.tgclient.hud.modules.settings.KeybindSetting;
import net.tgclient.hud.modules.settings.ModeSetting;
import net.tgclient.hud.modules.settings.NumberSetting;
import net.tgclient.hud.modules.settings.Setting;
import net.tgclient.hud.modules.settings.TextSetting;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Environment(EnvType.CLIENT)
public class ModuleManager {
   private static final Logger LOGGER = LoggerFactory.getLogger("TgClientHUD");
   private static ModuleManager instance;
   private final List<Module> modules = new ArrayList();
   private final Map<String, Module> modulesByName = new HashMap();
   private final Map<Category, List<Module>> modulesByCategory = new HashMap();
   private final Map<String, ModuleSnapshot> defaultSnapshots = new HashMap();
   private final Path configPath;
   private final Gson gson;
   private static final List<HudPreset> HUD_PRESETS = List.of(new HudPreset("pvp", "PvP Focus", "Essential combat stats."), new HudPreset("stream", "Stream Clean", "Clean layout for streaming."), new HudPreset("survival", "Survival Scout", "Navigation and survival stats."), new HudPreset("performance", "Performance", "FPS, memory and ping."), new HudPreset("builder", "Builder Utility", "Essential building tools."), new HudPreset("minimal", "Minimal Vanilla", "Only the essentials."));

   public ModuleManager() {
      instance = this;
      this.configPath = FabricLoader.getInstance().getConfigDir().resolve("tg-client-hud").resolve("modules.json");
      ClientPreferences.initialize(this.configPath.resolveSibling("client.properties"));
      this.gson = (new GsonBuilder()).setPrettyPrinting().create();

      for(Category category : Category.values()) {
         this.modulesByCategory.put(category, new ArrayList());
      }

      LOGGER.info("[ModuleManager] Initialized");
   }

   public static ModuleManager getInstance() {
      return instance;
   }

   public void register(Module module) {
      this.modules.add(module);
      this.modulesByName.put(module.getName().toLowerCase(Locale.ROOT), module);
      ((List)this.modulesByCategory.get(module.getCategory())).add(module);
      LOGGER.debug("[ModuleManager] Registered: {}", module.getName());
   }

   public void registerModules() {
      LOGGER.info("[ModuleManager] Registering modules...");
      this.register(new FPSModule());
      this.register(new CoordinatesModule());
      this.register(new DirectionHUD());
      this.register(new ClockHUD());
      this.register(new MemoryHUD());
      this.register(new BiomeHUD());
      this.register(new PackDisplay());
      this.register(new ServerInfoHUD());
      this.register(new PingDisplay());
      this.register(new ServerTPS());
      this.register(new DayCounter());
      this.register(new SpeedHUD());
      this.register(new SaturationHUD());
      this.register(new ArmorHUD());
      this.register(new PotionHUD());
      this.register(new Keystrokes());
      this.register(new CPSCounter());
      this.register(new ArrayListModule());
      this.register(new ComboCounter());
      this.register(new ChatTimestamps());
      this.register(new FullbrightModule());
      this.register(new BlockOverlayModule());
      this.register(new HitboxModule());
      this.register(new NoHurtCam());
      this.register(new NoBossBar());
      this.register(new TimeChanger());
      this.register(new Crosshair());
      this.register(new ScoreboardMod());
      this.register(new DamageIndicator());
      this.register(new Particles());
      this.register(new MotionBlurModule());
      this.register(new NametagIconModule());
      this.register(new TgClientSkinsModule());
      this.register(new PingOverlay());
      this.register(new WaypointsModule());
      this.register(new SprintModule());
      this.register(new CosmeticsModule());
      this.register(new ToggleSneak());
      this.register(new ZoomModule());
      this.register(new AutoGG());
      this.register(new AutoText());
      this.register(new Notifications());
      this.register(new ToolWarning());
      this.modules.forEach(HudPosition::resetHudPosition);
      this.captureDefaults();
      ((ZoomModule)this.getModule(ZoomModule.class)).importLegacyOptions();
      LOGGER.info("[ModuleManager] {} modules registered", this.modules.size());
      this.loadConfig();
   }

   public void onTick() {
      for(Module module : this.modules) {
         if (module.isEnabled()) {
            try {
               module.onTick();
            } catch (Exception e) {
               LOGGER.error("[{}] Error in tick: {}", module.getName(), e.getMessage());
            }
         }
      }

   }

   public Module getModule(String name) {
      return (Module)this.modulesByName.get(name.toLowerCase(Locale.ROOT));
   }

   public <T extends Module> T getModule(Class<T> clazz) {
      for(Module module : this.modules) {
         if (clazz.isInstance(module)) {
            return (T)module;
         }
      }

      return null;
   }

   public List<Module> getModulesByCategory(Category category) {
      return (List)this.modulesByCategory.getOrDefault(category, Collections.emptyList());
   }

   public List<Module> getEnabledModules() {
      return (List)this.modules.stream().filter(Module::isEnabled).collect(Collectors.toList());
   }

   public List<Module> getModules() {
      return this.modules;
   }

   public void toggleModule(Module module) {
      if (module != null) {
         if (module.isEnabled()) {
            module.setEnabled(false);
            this.notifyModuleToggle(module, false);
         } else {
            module.setEnabled(true);
            this.notifyModuleToggle(module, true);
         }
      }
   }

   private void notifyModuleToggle(Module module, boolean enabled) {
      Notifications notifications = (Notifications)this.getModule(Notifications.class);
      if (notifications != null) {
         notifications.onModuleToggle(module.getDisplayName(), enabled);
      }

   }

   public void ensureSmartHudPlacement(Module module) {
      if (module != null && module.isHudVisible()) {
         module.setHudScale(Math.max(2.0F, module.getHudScale()));
         int screenWidth = Math.max(1, DisplaySpace.width());
         int screenHeight = Math.max(1, DisplaySpace.height());
         int width = Math.max(24, Math.round((float)module.getHudWidth() * module.getHudScale()));
         int height = Math.max(18, Math.round((float)module.getHudHeight() * module.getHudScale()));
         int margin = Math.max(24, Math.min(screenWidth, screenHeight) / 32);
         int contentTop = Math.max(84, margin * 3);
         int maxX = Math.max(margin, screenWidth - margin - width);
         int maxY = Math.max(contentTop, screenHeight - margin - height);
         List<HudRect> occupied = new ArrayList();

         for(Module other : this.modules) {
            if (other != module && other.isEnabled() && other.isHudVisible()) {
               occupied.add(ModuleManager.HudRect.of(other).inflate(12));
            }
         }

         HudRect current = new HudRect(module.getHudX(), module.getHudY(), width, height);
         boolean safelyOnScreen = current.x >= margin && current.y >= contentTop && current.right() <= screenWidth - margin && current.bottom() <= screenHeight - margin;
         if (safelyOnScreen) {
            Stream<HudRect> var10000 = occupied.stream();
            Objects.requireNonNull(current);
            if (var10000.noneMatch(current::intersects)) {
               return;
            }
         }

         int scanStep = 16;
         HudRect best = null;
         long bestOverlap = Long.MAX_VALUE;

         for(int y = contentTop; y <= maxY; y += scanStep) {
            for(int x = margin; x <= maxX; x += scanStep) {
               HudRect candidate = new HudRect(x, y, width, height);
               Stream<HudRect> var24 = occupied.stream();
               Objects.requireNonNull(candidate);
               long overlap = var24.mapToLong(candidate::overlapArea).sum();
               if (overlap == 0L) {
                  module.setHudPosition(x, y);
                  return;
               }

               if (overlap < bestOverlap) {
                  bestOverlap = overlap;
                  best = candidate;
               }
            }
         }

         if (best != null) {
            module.setHudPosition(best.x, best.y);
         } else {
            module.setHudPosition(Math.min(margin, maxX), Math.min(contentTop, maxY));
         }

      }
   }

   public List<HudPreset> getHudPresets() {
      return HUD_PRESETS;
   }

   public void resetToDefaults() {
      for(Module module : this.modules) {
         ModuleSnapshot snapshot = (ModuleSnapshot)this.defaultSnapshots.get(module.getName());
         if (snapshot != null) {
            this.applySnapshot(module, snapshot);
         }
      }

      this.saveConfig();
   }

   public void resetAllRemoved() {
      for(Module module : this.modules) {
         module.setEnabled(false);
         ModuleSnapshot snapshot = (ModuleSnapshot)this.defaultSnapshots.get(module.getName());
         if (snapshot != null) {
            module.setKeyBinding(snapshot.keyBinding, snapshot.keyModifiers);
            module.resetHudPosition();
            module.setStoredHudScale(snapshot.hudScale);
            module.resetHudScale();
            this.applySettingSnapshot(module, snapshot.settings);
         }
      }

      this.saveConfig();
   }

   public void applyHudPreset(String presetId) {
      this.resetAllRemoved();
      int screenW = Math.max(1, DisplaySpace.width());
      int screenH = Math.max(1, DisplaySpace.height());
      int left = 24;
      int top = 22;
      int centerX = screenW / 2;
      int rightWide = Math.max(left, screenW - 360);
      int rightMedium = Math.max(left, screenW - 280);
      int lowHud = Math.max(140, screenH - 180);
      int lowerCluster = Math.max(180, screenH - 300);
      int bottomLeft = Math.max(180, screenH - 250);
      switch (presetId) {
         case "pvp":
            this.enable("PingDisplay", left, top, 1.35F);
            this.setting("PingDisplay", "opacity", (double)95.0F);
            this.enable("FPS", left, top + 30, 1.35F);
            this.setting("FPS", "show_average", false);
            this.setting("FPS", "show_min", false);
            this.enable("SpeedHUD", left, top + 60, 1.35F);
            this.enable("Keystrokes", left, lowerCluster, 1.75F);
            this.setting("Keystrokes", "key_size", (double)24.0F);
            this.setting("Keystrokes", "spacing", (double)3.0F);
            this.setting("Keystrokes", "pressed_color", new Color(-11633665, true));
            this.setting("Keystrokes", "normal_color", new Color(16, 21, 24));
            this.enable("CPSCounter", left, lowerCluster + 166, 1.55F);
            this.enable("ArmorHUD", Math.max(left, centerX - 210), lowHud, 1.5F);
            this.setting("ArmorHUD", "horizontal", true);
            this.setting("ArmorHUD", "display_mode", "percentage");
            this.enable("ComboCounter", Math.max(left, centerX - 82), Math.max(110, screenH - 330), 1.7F);
            this.setting("ComboCounter", "mid_color", new Color(-11633665, true));
            this.setting("ComboCounter", "high_color", new Color(-11633665, true));
            this.enable("PotionHUD", rightWide, top + 44, 1.45F);
            this.setting("PotionHUD", "opacity", (double)95.0F);
            this.enable("DamageIndicator", 0, 0, 1.0F);
            this.enable("Crosshair", 0, 0, 1.0F);
            this.setting("Crosshair", "style", "cross");
            this.setting("Crosshair", "size", (double)7.0F);
            this.setting("Crosshair", "gap", (double)3.0F);
            this.enable("Sprint", 0, 0, 1.0F);
            break;
         case "stream":
            this.enable("FPS", left, top, 1.25F);
            this.setting("FPS", "show_average", true);
            this.setting("FPS", "show_min", false);
            this.enable("Coordinates", left, top + 34, 1.25F);
            this.setting("Coordinates", "display_mode", "minimal");
            this.setting("Coordinates", "show_direction", false);
            this.setting("Coordinates", "show_dimension", false);
            this.setting("Coordinates", "color", new Color(245, 245, 245));
            this.enable("Clock", rightMedium, top, 1.25F);
            this.setting("Clock", "format", "12h");
            this.enable("ArmorHUD", Math.max(left, centerX - 190), lowHud, 1.35F);
            this.setting("ArmorHUD", "horizontal", true);
            this.enable("PotionHUD", rightWide, top + 42, 1.2F);
            this.enable("ChatTimestamps", 0, 0, 1.0F);
            this.enable("Notifications", 0, 0, 1.0F);
            this.setting("Notifications", "duration", (double)2.0F);
            break;
         case "survival":
            this.enable("Coordinates", left, top, 1.55F);
            this.setting("Coordinates", "display_mode", "detailed");
            this.setting("Coordinates", "show_biome", true);
            this.setting("Coordinates", "color_mode", "axis");
            this.enable("Biome", left, top + 148, 1.35F);
            this.setting("Biome", "color", new Color(100, 220, 150));
            this.enable("DirectionHUD", Math.max(left, centerX - 86), top, 1.55F);
            this.enable("DayCounter", rightMedium, top, 1.35F);
            this.setting("DayCounter", "show_time", true);
            this.enable("Clock", rightMedium, top + 36, 1.25F);
            this.setting("Clock", "format", "24h");
            this.enable("PotionHUD", rightWide, top + 78, 1.35F);
            this.enable("ArmorHUD", left, bottomLeft, 1.35F);
            this.setting("ArmorHUD", "horizontal", false);
            this.enable("Saturation", left, Math.max(140, screenH - 76), 1.25F);
            this.enable("ToolWarning", rightWide, Math.max(140, screenH - 176), 1.25F);
            break;
         case "performance":
            this.enable("FPS", left, top, 1.45F);
            this.setting("FPS", "show_average", true);
            this.setting("FPS", "show_min", true);
            this.setting("FPS", "color_mode", "dynamic");
            this.enable("Memory", left, top + 40, 1.35F);
            this.setting("Memory", "display", "both");
            this.enable("PingDisplay", left, top + 76, 1.35F);
            this.enable("ServerInfo", rightWide, top, 1.25F);
            this.enable("PackDisplay", rightWide, top + 34, 1.1F);
            this.enable("Particles", 0, 0, 1.0F);
            this.setting("Particles", "multiplier", (double)0.5F);
            this.setting("Particles", "weather", false);
            this.setting("Particles", "smoke", false);
            this.enable("Fullbright", 0, 0, 1.0F);
            this.enable("NoBossBar", 0, 0, 1.0F);
            this.enable("PingOverlay", 0, 0, 1.0F);
            break;
         case "builder":
            this.enable("Coordinates", left, top, 1.45F);
            this.setting("Coordinates", "display_mode", "detailed");
            this.setting("Coordinates", "color_mode", "axis");
            this.setting("Coordinates", "show_biome", false);
            this.enable("DirectionHUD", Math.max(left, centerX - 86), top, 1.45F);
            this.enable("Block Overlay", 0, 0, 1.0F);
            this.setting("Block Overlay", "show_hud", true);
            this.setting("Block Overlay", "show_coords", true);
            this.setting("Block Overlay", "hud_position", "Top Center");
            this.setting("Block Overlay", "hud_offset_y", (double)58.0F);
            this.setting("Block Overlay", "hud_mod_color", new Color(-11633665, true));
            this.setting("Block Overlay", "fill_transparency", (double)36.0F);
            this.setting("Block Overlay", "outline_transparency", (double)220.0F);
            this.enable("Clock", rightMedium, top, 1.25F);
            this.setting("Clock", "format", "24h");
            this.enable("ToolWarning", rightWide, Math.max(140, screenH - 160), 1.2F);
            this.enable("PackDisplay", left, Math.max(120, screenH - 82), 1.1F);
            this.enable("ToggleSneak", 0, 0, 1.0F);
            this.enable("Crosshair", 0, 0, 1.0F);
            this.setting("Crosshair", "style", "square");
            this.setting("Crosshair", "size", (double)5.0F);
            break;
         case "minimal":
            this.enable("FPS", left, top, 1.1F);
            this.setting("FPS", "show_average", false);
            this.setting("FPS", "show_min", false);
            this.setting("FPS", "background", false);
            this.enable("Coordinates", left, top + 26, 1.1F);
            this.setting("Coordinates", "display_mode", "minimal");
            this.setting("Coordinates", "show_direction", false);
            this.setting("Coordinates", "show_dimension", false);
            this.setting("Coordinates", "background", false);
            this.enable("DirectionHUD", Math.max(left, centerX - 70), top, 1.1F);
            this.setting("DirectionHUD", "background", false);
            break;
         default:
            return;
      }

      for(String name : new String[]{"NametagIcon", "TgClientSkins", "Cosmetics", "Zoom"}) {
         this.getModule(name).setEnabled(true);
      }

      Module scoreboard = this.getModule("ScoreboardMod");
      scoreboard.setEnabled(true);
      scoreboard.resetHudPosition();
      scoreboard.resetHudScale();
      this.saveConfig();
   }

   public void saveConfig() {
      try {
         JsonObject root = new JsonObject();

         for(Module module : this.modules) {
            JsonObject moduleObj = new JsonObject();
            moduleObj.addProperty("enabled", module.isEnabled());
            moduleObj.addProperty("keyBinding", module.getKeyBinding());
            moduleObj.addProperty("keyModifiers", module.getKeyModifiers());
            moduleObj.addProperty("hudX", module.getHudX());
            moduleObj.addProperty("hudY", module.getHudY());
            moduleObj.addProperty("hudScale", module.getStoredHudScale());
            moduleObj.addProperty("defaultHudPosition", module.usesDefaultHudPosition());
            moduleObj.addProperty("defaultHudScale", module.usesDefaultHudScale());
            moduleObj.addProperty("hudEdgeX", module.getHudEdgeX());
            moduleObj.addProperty("hudEdgeY", module.getHudEdgeY());
            JsonObject settingsObj = new JsonObject();

            for(Setting<?> setting : module.getSettings()) {
               Object value = setting.getValue();
               if (value instanceof Boolean) {
                  settingsObj.addProperty(setting.getName(), (Boolean)value);
               } else if (value instanceof Number) {
                  settingsObj.addProperty(setting.getName(), (Number)value);
               } else if (value instanceof String) {
                  settingsObj.addProperty(setting.getName(), (String)value);
               } else if (value instanceof Color) {
                  Color color = (Color)value;
                  JsonObject colorObj = new JsonObject();
                  colorObj.addProperty("r", color.getRed());
                  colorObj.addProperty("g", color.getGreen());
                  colorObj.addProperty("b", color.getBlue());
                  colorObj.addProperty("a", color.getAlpha());
                  settingsObj.add(setting.getName(), colorObj);
               }
            }

            moduleObj.add("settings", settingsObj);
            root.add(module.getName(), moduleObj);
         }

         Files.createDirectories(this.configPath.getParent());
         Files.writeString(this.configPath, this.gson.toJson(root));
         LOGGER.info("[ModuleManager] Config saved");
      } catch (Exception e) {
         LOGGER.error("[ModuleManager] Failed to save config: {}", e.getMessage());
      }

   }

   public void loadConfig() {
      if (!Files.exists(this.configPath, new LinkOption[0])) {
         LOGGER.info("[ModuleManager] No config file found, using defaults");
      } else {
         try {
            String json = Files.readString(this.configPath);
            JsonObject root = (JsonObject)this.gson.fromJson(json, JsonObject.class);
            OwnNametagMigration.apply(root, false);

            for(Module module : this.modules) {
               if (root.has(module.getName())) {
                  JsonObject moduleObj = root.getAsJsonObject(module.getName());
                  if (moduleObj.has("enabled") && !module.isHotkeyOnly()) {
                     module.setEnabled(moduleObj.get("enabled").getAsBoolean());
                  }

                  if (moduleObj.has("keyBinding")) {
                     module.setKeyBinding(moduleObj.get("keyBinding").getAsInt());
                  }

                  if (moduleObj.has("keyModifiers")) {
                     module.setKeyBinding(module.getKeyBinding(), moduleObj.get("keyModifiers").getAsInt());
                  }

                  if (moduleObj.has("hudX") || moduleObj.has("hudY")) {
                     module.setHudPosition(moduleObj.has("hudX") ? moduleObj.get("hudX").getAsInt() : module.getHudX(), moduleObj.has("hudY") ? moduleObj.get("hudY").getAsInt() : module.getHudY());
                  }

                  if (moduleObj.has("defaultHudPosition") && moduleObj.get("defaultHudPosition").getAsBoolean()) {
                     module.resetHudPosition();
                  }

                  if (moduleObj.has("hudScale")) {
                     module.setStoredHudScale(moduleObj.get("hudScale").getAsFloat());
                  }

                  if (moduleObj.has("defaultHudScale") && moduleObj.get("defaultHudScale").getAsBoolean()) {
                     module.resetHudScale();
                  }

                  module.setHudEdges(moduleObj.has("hudEdgeX") ? moduleObj.get("hudEdgeX").getAsInt() : 0, moduleObj.has("hudEdgeY") ? moduleObj.get("hudEdgeY").getAsInt() : 0);
                  if (module instanceof ZoomModule) {
                     ZoomModule zoom = (ZoomModule)module;
                     if (!moduleObj.has("settings") || !moduleObj.getAsJsonObject("settings").has("activation_key")) {
                        zoom.migrateLegacyBinding();
                     }
                  }

                  if (moduleObj.has("settings")) {
                     JsonObject settingsObj = moduleObj.getAsJsonObject("settings");

                     for(Setting<?> setting : module.getSettings()) {
                        if (settingsObj.has(setting.getName())) {
                           if (setting instanceof BooleanSetting) {
                              BooleanSetting bs = (BooleanSetting)setting;
                              bs.setValue(settingsObj.get(setting.getName()).getAsBoolean());
                           } else if (setting instanceof NumberSetting) {
                              NumberSetting ns = (NumberSetting)setting;
                              ns.setValue(settingsObj.get(setting.getName()).getAsDouble());
                           } else if (setting instanceof ModeSetting) {
                              ModeSetting ms = (ModeSetting)setting;
                              ms.setValue(settingsObj.get(setting.getName()).getAsString());
                           } else if (setting instanceof ColorSetting) {
                              ColorSetting cs = (ColorSetting)setting;
                              JsonObject colorObj = settingsObj.getAsJsonObject(setting.getName());
                              cs.setRGBA(colorObj.get("r").getAsInt(), colorObj.get("g").getAsInt(), colorObj.get("b").getAsInt(), colorObj.get("a").getAsInt());
                           } else if (setting instanceof TextSetting) {
                              TextSetting ts = (TextSetting)setting;
                              ts.setValue(settingsObj.get(setting.getName()).getAsString());
                           } else if (setting instanceof KeybindSetting) {
                              KeybindSetting ks = (KeybindSetting)setting;
                              ks.setKey(settingsObj.get(setting.getName()).getAsInt());
                           }
                        }
                     }
                  }
               }
            }

            LOGGER.info("[ModuleManager] Config loaded");
         } catch (Exception e) {
            LOGGER.error("[ModuleManager] Failed to load config: {}", e.getMessage());
         }

      }
   }

   private void captureDefaults() {
      this.defaultSnapshots.clear();

      for(Module module : this.modules) {
         this.defaultSnapshots.put(module.getName(), ModuleManager.ModuleSnapshot.from(module));
      }

   }

   private void applySnapshot(Module module, ModuleSnapshot snapshot) {
      module.setEnabled(snapshot.enabled && !module.isHotkeyOnly());
      module.setKeyBinding(snapshot.keyBinding, snapshot.keyModifiers);
      module.resetHudPosition();
      module.setStoredHudScale(snapshot.hudScale);
      module.resetHudScale();
      this.applySettingSnapshot(module, snapshot.settings);
   }

   private void applySettingSnapshot(Module module, Map<String, Object> settings) {
      for(Setting<?> setting : module.getSettings()) {
         if (settings.containsKey(setting.getName())) {
            this.setSettingValue(setting, settings.get(setting.getName()));
         }
      }

   }

   private void enable(String moduleName, int x, int y, float scale) {
      Module module = this.getModule(moduleName);
      if (module != null) {
         module.setEnabled(true);
         module.setHudPosition(x, y);
         module.setHudScale(scale);
      }
   }

   private void setting(String moduleName, String settingName, Object value) {
      Module module = this.getModule(moduleName);
      if (module != null) {
         Setting<?> setting = module.getSetting(settingName);
         if (setting != null) {
            this.setSettingValue(setting, value);
         }
      }
   }

   private void setSettingValue(Setting<?> setting, Object value) {
      if (setting instanceof BooleanSetting bs) {
         if (value instanceof Boolean bool) {
            bs.setValue(bool);
            return;
         }
      }

      if (setting instanceof NumberSetting ns) {
         if (value instanceof Number number) {
            ns.setValue(number.doubleValue());
            return;
         }
      }

      if (setting instanceof ModeSetting ms) {
         if (value instanceof String str) {
            ms.setValue(str);
            return;
         }
      }

      if (setting instanceof TextSetting ts) {
         if (value instanceof String str) {
            ts.setValue(str);
            return;
         }
      }

      if (setting instanceof KeybindSetting ks) {
         if (value instanceof Number number) {
            ks.setValue(number.intValue());
            return;
         }
      }

      if (setting instanceof ColorSetting cs) {
         if (value instanceof Color color) {
            cs.setRGBA(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
            return;
         }
      }

      ((Setting)setting).setValue(value);
   }

   @Environment(EnvType.CLIENT)
   public static final class HudPreset {
      private final String id;
      private final String name;
      private final String description;

      public HudPreset(String id, String name, String description) {
         this.id = id;
         this.name = name;
         this.description = description;
      }

      public String id() {
         return this.id;
      }

      public String name() {
         return this.name;
      }

      public String description() {
         return this.description;
      }
   }

   @Environment(EnvType.CLIENT)
   private static final class ModuleSnapshot {
      private final boolean enabled;
      private final int keyBinding;
      private final int keyModifiers;
      private final float hudScale;
      private final Map<String, Object> settings;

      private ModuleSnapshot(boolean enabled, int keyBinding, int keyModifiers, float hudScale, Map<String, Object> settings) {
         this.enabled = enabled;
         this.keyBinding = keyBinding;
         this.keyModifiers = keyModifiers;
         this.hudScale = hudScale;
         this.settings = settings;
      }

      private static ModuleSnapshot from(Module module) {
         Map<String, Object> settings = new HashMap();

         for(Setting<?> setting : module.getSettings()) {
            Object value = setting.getValue();
            if (value instanceof Color color) {
               value = new Color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
            }

            settings.put(setting.getName(), value);
         }

         return new ModuleSnapshot(module.isEnabled(), module.getKeyBinding(), module.getKeyModifiers(), module.getStoredHudScale(), settings);
      }
   }

   @Environment(EnvType.CLIENT)
   private static record HudRect(int x, int y, int width, int height) {
      private static HudRect of(Module module) {
         return new HudRect(module.getHudX(), module.getHudY(), Math.max(24, Math.round((float)module.getHudWidth() * module.getHudScale())), Math.max(18, Math.round((float)module.getHudHeight() * module.getHudScale())));
      }

      private int right() {
         return this.x + this.width;
      }

      private int bottom() {
         return this.y + this.height;
      }

      private boolean intersects(HudRect other) {
         return this.x < other.right() && this.right() > other.x && this.y < other.bottom() && this.bottom() > other.y;
      }

      private long overlapArea(HudRect other) {
         int overlapWidth = Math.max(0, Math.min(this.right(), other.right()) - Math.max(this.x, other.x));
         int overlapHeight = Math.max(0, Math.min(this.bottom(), other.bottom()) - Math.max(this.y, other.y));
         return (long)overlapWidth * (long)overlapHeight;
      }

      private HudRect inflate(int amount) {
         return new HudRect(this.x - amount, this.y - amount, this.width + amount * 2, this.height + amount * 2);
      }
   }
}
