package net.tgclient.hud.modules;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.gui.DisplaySpace;
import net.tgclient.hud.gui.TgClientUI;
import net.tgclient.hud.gui.screens.HudEditorScreen;
import net.tgclient.hud.gui.screens.HudOverlayScreen;
import net.tgclient.hud.layout.HudAppearance;
import net.tgclient.hud.layout.HudPosition;
import net.tgclient.hud.modules.settings.BooleanSetting;
import net.tgclient.hud.modules.settings.Setting;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Environment(EnvType.CLIENT)
public abstract class Module extends HudPosition {
   private static final Logger LOGGER = LoggerFactory.getLogger("TgClientHUD");
   protected static final class_310 mc = class_310.method_1551();
   private final String name;
   private final String displayName;
   private final String description;
   private final Category category;
   private boolean enabled;
   private int keyBinding;
   private int keyModifiers;
   private boolean keyHeld;
   private final List<Setting<?>> settings;
   private HudAppearance hudAppearance;
   private boolean appearanceInitialized;
   public static final float MIN_SCALE = 0.5F;
   public static final float DEFAULT_SCALE = 2.0F;
   public static final float MAX_SCALE = 10.0F;

   public Module(String name, String description, Category category) {
      this(name, readableName(name), description, category);
   }

   public Module(String name, String displayName, String description, Category category) {
      this.settings = new ArrayList();
      this.name = name;
      this.displayName = displayName;
      this.description = description;
      this.category = category;
      this.enabled = false;
      this.keyBinding = 0;
      this.keyModifiers = 0;
   }

   public void toggle() {
      this.setEnabled(!this.enabled);
   }

   public void setEnabled(boolean enabled) {
      if (this.enabled != enabled) {
         this.enabled = enabled;
         if (enabled) {
            this.onEnable();
            LOGGER.info("[{}] enabled", this.name);
         } else {
            this.onDisable();
            LOGGER.info("[{}] disabled", this.name);
         }
      }

   }

   protected void onEnable() {
   }

   protected void onDisable() {
   }

   protected <T extends Setting<?>> T register(T setting) {
      this.settings.add(setting);
      return setting;
   }

   public void onInputSuppressed() {
   }

   public void onTick() {
   }

   public void onRender(class_332 graphics, float tickDelta) {
   }

   protected void sendMessage(String message) {
      if (mc.field_1724 != null) {
         mc.field_1724.method_7353(class_2561.method_43470("§7[§bTgClientHUD§7] §f" + message), false);
      }

   }

   protected boolean isInGame() {
      return mc.field_1724 != null && mc.field_1687 != null;
   }

   protected boolean hasHudBackground() {
      if (this.getHudAppearance() != null) {
         return (Boolean)this.hudAppearance.background.getValue();
      } else {
         Setting<?> setting = this.getSetting("background");
         boolean var10000;
         if (setting instanceof BooleanSetting) {
            BooleanSetting background = (BooleanSetting)setting;
            if (!background.isEnabled()) {
               var10000 = false;
               return var10000;
            }
         }

         var10000 = true;
         return var10000;
      }
   }

   protected boolean isHudEditing() {
      return this.isHudVisible() && (mc.field_1755 instanceof HudEditorScreen || mc.field_1755 instanceof HudOverlayScreen);
   }

   public String getName() {
      return this.name;
   }

   public String getDisplayName() {
      return this.displayName;
   }

   public String getDescription() {
      return this.description;
   }

   public Category getCategory() {
      return this.category;
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public int getKeyBinding() {
      return this.keyBinding;
   }

   public int getKeyModifiers() {
      return this.keyModifiers;
   }

   public boolean isKeyHeld() {
      return this.keyHeld;
   }

   public List<Setting<?>> getSettings() {
      this.getHudAppearance();
      return Collections.unmodifiableList(this.settings);
   }

   public final HudAppearance getHudAppearance() {
      if (!this.appearanceInitialized) {
         this.hudAppearance = HudAppearance.forModule(this.name, this.settings);
         this.appearanceInitialized = true;
      }

      return this.hudAppearance;
   }

   protected final void drawHudPanel(class_332 graphics, int x, int y, int width, int height) {
      if ((Boolean)this.getHudAppearance().background.getValue()) {
         TgClientUI.hudPanelColored(graphics, x, y, width, height, this.hudAppearance.backgroundColor());
      }

   }

   protected final void drawHudText(class_332 graphics, String text, int x, int y, int color) {
      this.drawHudPanel(graphics, x - 5, y - 4, mc.field_1772.method_1727(text) + 10, 17);
      graphics.method_51433(mc.field_1772, text, x, y, color, this.getHudAppearance().shadow());
   }

   protected boolean hasViewport() {
      return mc != null && mc.method_22683() != null && mc.field_1772 != null;
   }

   protected int viewportWidth() {
      return DisplaySpace.width();
   }

   protected int viewportHeight() {
      return DisplaySpace.height();
   }

   protected float vanillaScale() {
      return (float)this.viewportHeight() / (float)mc.method_22683().method_4502();
   }

   public int getHudWidth() {
      return 80;
   }

   public int getHudHeight() {
      return 12;
   }

   public boolean isHudVisible() {
      return this.category == Category.HUD || this.getName().equals("ToolWarning") || this.getName().equals("Notifications");
   }

   public boolean isHotkeyOnly() {
      return false;
   }

   public void setKeyBinding(int keyBinding) {
      this.keyBinding = keyBinding;
   }

   public void setKeyBinding(int keyBinding, int modifiers) {
      this.keyBinding = keyBinding;
      this.keyModifiers = modifiers;
   }

   public void setKeyHeld(boolean keyHeld) {
      this.keyHeld = keyHeld;
   }

   private static String readableName(String name) {
      String var10000;
      switch (name) {
         case "ArmorHUD" -> var10000 = "Armor Status";
         case "ArrayList" -> var10000 = "Active Modules";
         case "CPSCounter" -> var10000 = "CPS Counter";
         case "ChatTimestamps" -> var10000 = "Chat Timestamps";
         case "ComboCounter" -> var10000 = "Combo Counter";
         case "DirectionHUD" -> var10000 = "Direction";
         case "Memory" -> var10000 = "Memory Usage";
         case "PackDisplay" -> var10000 = "Resource Packs";
         case "PingDisplay" -> var10000 = "Ping";
         case "ServerTPS" -> var10000 = "Server TPS";
         case "PotionHUD" -> var10000 = "Potion Effects";
         case "ServerInfo" -> var10000 = "Server Address";
         case "SpeedHUD" -> var10000 = "Speed";
         case "ToggleSneak" -> var10000 = "Toggle Sneak";
         case "Crosshair" -> var10000 = "Crosshair";
         case "DamageIndicator" -> var10000 = "Damage Indicator";
         case "Fullbright" -> var10000 = "Full Bright";
         case "Hitbox" -> var10000 = "Hitboxes";
         case "NametagIcon" -> var10000 = "Nametags";
         case "NoBossBar" -> var10000 = "Hide Boss Bar";
         case "NoHurtCam" -> var10000 = "Remove Hurt Shake";
         case "Particles" -> var10000 = "Particle Effects";
         case "PingOverlay" -> var10000 = "Tab Ping";
         case "ScoreboardMod" -> var10000 = "Scoreboard";
         case "TimeChanger" -> var10000 = "Time Changer";
         case "Sprint" -> var10000 = "Auto Sprint";
         case "AutoGG" -> var10000 = "Auto GG";
         case "AutoText" -> var10000 = "Quick Messages";
         case "GUISettings" -> var10000 = "Interface Settings";
         case "ToolWarning" -> var10000 = "Durability Warning";
         default -> var10000 = splitCamelCase(name);
      }

      return var10000;
   }

   private static String splitCamelCase(String name) {
      String spaced = name.replace('_', ' ').replace('-', ' ').replaceAll("(?<=[a-z0-9])(?=[A-Z])", " ");
      return spaced.trim().isEmpty() ? name : spaced.trim();
   }

   public <T extends Setting<?>> T getSetting(String name) {
      for(Setting<?> setting : this.settings) {
         if (setting.getName().equalsIgnoreCase(name)) {
            return (T)setting;
         }
      }

      return null;
   }
}
