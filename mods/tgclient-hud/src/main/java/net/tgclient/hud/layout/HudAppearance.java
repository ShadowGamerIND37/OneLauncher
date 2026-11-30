package net.tgclient.hud.layout;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import net.tgclient.hud.modules.settings.BooleanSetting;
import net.tgclient.hud.modules.settings.ColorSetting;
import net.tgclient.hud.modules.settings.NumberSetting;
import net.tgclient.hud.modules.settings.Setting;

public final class HudAppearance {
   public final BooleanSetting background;
   public final ColorSetting backgroundColor;
   public final NumberSetting opacity;
   public final ColorSetting textColor;
   public final BooleanSetting textShadow;

   public static HudAppearance forModule(String name, List<Setting<?>> settings) {
      switch (name) {
         case "FPS":
         case "Coordinates":
         case "Clock":
         case "Memory":
         case "Biome":
         case "DayCounter":
            return new HudAppearance(settings, "color", "background", "background_color", "opacity", true);
         case "Block Overlay":
            return new HudAppearance(settings, "hud_text_color", "hud_background", "hud_bg_color", "hud_bg_opacity", true);
         case "Waypoints":
            return new HudAppearance(settings, "text_color", "background", "background_color", "opacity", false, -1073741824);
         case "Keystrokes":
            return new HudAppearance(settings, "text_color", "background", "normal_color", "opacity", true);
         case "ScoreboardMod":
            return new HudAppearance(settings, "text_color", "background", "background_color", "background_opacity", false);
         case "ArrayList":
         case "DirectionHUD":
         case "DamageIndicator":
            return new HudAppearance(settings, "text_color", "background", "background_color", "opacity", false);
         case "PackDisplay":
         case "ServerInfo":
         case "PingDisplay":
         case "ServerTPS":
         case "SpeedHUD":
         case "Saturation":
         case "ArmorHUD":
         case "PotionHUD":
         case "CPSCounter":
         case "ComboCounter":
         case "Notifications":
         case "ToolWarning":
            return new HudAppearance(settings, "text_color", "background", "background_color", "opacity", true);
         default:
            return null;
      }
   }

   public HudAppearance(List<Setting<?>> settings, String textKey, String backgroundKey, String colorKey, String opacityKey, boolean shadow) {
      this(settings, textKey, backgroundKey, colorKey, opacityKey, shadow, -1726605802);
   }

   private HudAppearance(List<Setting<?>> settings, String textKey, String backgroundKey, String colorKey, String opacityKey, boolean shadow, int fill) {
      this.background = (BooleanSetting)setting(settings, new BooleanSetting(backgroundKey, "Show the HUD background", true));
      this.backgroundColor = (ColorSetting)setting(settings, new ColorSetting(colorKey, "HUD background color", fill >> 16 & 255, fill >> 8 & 255, fill & 255));
      this.opacity = (NumberSetting)setting(settings, new NumberSetting(opacityKey, "Background opacity (0 = transparent, 255 = opaque)", (double)(fill >>> 24), (double)0.0F, (double)255.0F, (double)1.0F));
      this.textColor = (ColorSetting)setting(settings, new ColorSetting(textKey, "HUD text color", 255, 255, 255));
      this.textShadow = (BooleanSetting)setting(settings, new BooleanSetting("text_shadow", "Draw a shadow behind HUD text", shadow));
      this.background.setDisplayName("Background");
      this.backgroundColor.setDisplayName("Background Color");
      this.opacity.setDisplayName("Background Opacity");
      this.textColor.setDisplayName("Text Color");
      this.textShadow.setDisplayName("Text Shadow");
      List<Setting<?>> appearance = Arrays.asList(this.background, this.backgroundColor, this.opacity, this.textColor, this.textShadow);
      settings.removeAll(appearance);
      settings.addAll(0, appearance);
      this.visibleWhen(() -> true);
      if ("hud_background".equals(backgroundKey)) {
         this.visibleWhen(() -> enabled(settings, "show_hud"));
      } else if ("background_opacity".equals(opacityKey)) {
         this.visibleWhen(() -> !enabled(settings, "hide_scoreboard"));
         this.backgroundColor.visibleWhen(() -> !enabled(settings, "hide_scoreboard") && (Boolean)this.background.getValue() && enabled(settings, "custom_background"));
         NumberSetting var10000 = this.opacity;
         ColorSetting var10001 = this.backgroundColor;
         Objects.requireNonNull(var10001);
         var10000.visibleWhen(var10001::isVisible);
         this.textColor.visibleWhen(() -> !enabled(settings, "hide_scoreboard") && !enabled(settings, "preserve_server_colors"));
         Setting<?> custom = find(settings, "custom_background");
         if (custom != null) {
            custom.visibleWhen(() -> this.background.isVisible() && (Boolean)this.background.getValue());
         }

         Setting<?> server = find(settings, "preserve_server_colors");
         if (server != null) {
            BooleanSetting var15 = this.background;
            Objects.requireNonNull(var15);
            server.visibleWhen(var15::isVisible);
         }
      } else if (find(settings, "color_by_usage") != null) {
         this.textColor.visibleWhen(() -> !enabled(settings, "color_by_usage"));
      } else if (find(settings, "color_by_combo") != null) {
         this.textColor.visibleWhen(() -> !enabled(settings, "color_by_combo"));
      } else if (find(settings, "color_by_durability") != null) {
         this.textColor.visibleWhen(() -> !enabled(settings, "color_by_durability"));
      } else if (find(settings, "horizontal") != null && find(settings, "show_durability") != null) {
         this.textColor.visibleWhen(() -> enabled(settings, "show_durability"));
         BooleanSetting var14 = this.textShadow;
         ColorSetting var16 = this.textColor;
         Objects.requireNonNull(var16);
         var14.visibleWhen(var16::isVisible);
      }

      Setting<?> barColor = find(settings, "saturation_color");
      if (barColor != null) {
         barColor.visibleWhen(() -> enabled(settings, "show_bar"));
      }

      Setting<?> percent = find(settings, "show_percent");
      Setting<?> health = find(settings, "health_text");
      if (percent != null && health != null) {
         percent.visibleWhen(() -> health.isVisible() && enabled(settings, "health_text"));
      }

   }

   private static Setting<?> find(List<Setting<?>> settings, String key) {
      for(Setting<?> setting : settings) {
         if (setting.getName().equals(key)) {
            return setting;
         }
      }

      return null;
   }

   private static boolean enabled(List<Setting<?>> settings, String key) {
      Setting<?> setting = find(settings, key);
      return setting instanceof BooleanSetting && (Boolean)((BooleanSetting)setting).getValue();
   }

   private static <T extends Setting<?>> T setting(List<Setting<?>> settings, T fallback) {
      for(Setting<?> existing : settings) {
         if (existing.getName().equals(fallback.getName())) {
            if (!fallback.getClass().isInstance(existing)) {
               throw new IllegalArgumentException("Incompatible appearance setting: " + fallback.getName());
            }

            return (T)existing;
         }
      }

      settings.add(fallback);
      return fallback;
   }

   public void visibleWhen(BooleanSupplier visible) {
      this.background.visibleWhen(visible);
      this.backgroundColor.visibleWhen(() -> visible.getAsBoolean() && (Boolean)this.background.getValue());
      this.opacity.visibleWhen(() -> visible.getAsBoolean() && (Boolean)this.background.getValue());
      this.textColor.visibleWhen(visible);
      this.textShadow.visibleWhen(visible);
   }

   public int textColor() {
      return this.textColor.getRGB() | -16777216;
   }

   public int backgroundColor() {
      return Math.max(0, Math.min(255, ((Double)this.opacity.getValue()).intValue())) << 24 | this.backgroundColor.getRGB() & 16777215;
   }

   public boolean shadow() {
      return (Boolean)this.textShadow.getValue();
   }
}
