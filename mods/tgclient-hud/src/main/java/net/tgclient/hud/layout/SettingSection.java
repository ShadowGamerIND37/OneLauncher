package net.tgclient.hud.layout;

import java.util.Locale;
import net.tgclient.hud.modules.settings.ColorSetting;
import net.tgclient.hud.modules.settings.KeybindSetting;
import net.tgclient.hud.modules.settings.Setting;

public enum SettingSection {
   GENERAL("General"),
   STYLE("Style"),
   CONTENT("Content"),
   OWN_NAMETAG("Own Nametag"),
   INTERFACE("Interface"),
   VISIBILITY("HUD Visibility"),
   EDITOR("HUD Editor"),
   KEYBINDS("Keybinds"),
   PERFORMANCE("Background Performance");

   public final String title;

   private SettingSection(String title) {
      this.title = title;
   }

   public static SettingSection of(Setting<?> setting) {
      String name = setting.getName();
      if (name.startsWith("background_fps")) {
         return PERFORMANCE;
      } else if (!name.equals("menu_scale") && !name.equals("tooltips") && !name.equals("show_discord_banner")) {
         if (!name.equals("show_in_chat") && !name.equals("show_in_inventory")) {
            if (!name.equals("alignment_guides") && !name.equals("snapping") && !name.equals("snap_distance")) {
               if (name.startsWith("client_shortcut_")) {
                  return KEYBINDS;
               } else if (setting.getName().startsWith("own_")) {
                  return OWN_NAMETAG;
               } else if (setting instanceof KeybindSetting) {
                  return GENERAL;
               } else {
                  String key = setting.getName().toLowerCase(Locale.ROOT);
                  return !(setting instanceof ColorSetting) && !key.contains("color") && !key.contains("background") && !key.contains("opacity") && !key.contains("shadow") && !key.contains("rainbow") && !key.contains("font") && !key.contains("scale") && !key.equals("rounded") ? CONTENT : STYLE;
               }
            } else {
               return EDITOR;
            }
         } else {
            return VISIBILITY;
         }
      } else {
         return INTERFACE;
      }
   }

   // $FF: synthetic method
   private static SettingSection[] $values() {
      return new SettingSection[]{GENERAL, STYLE, CONTENT, OWN_NAMETAG, INTERFACE, VISIBILITY, EDITOR, KEYBINDS, PERFORMANCE};
   }
}
