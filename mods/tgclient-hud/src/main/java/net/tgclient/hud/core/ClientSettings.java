package net.tgclient.hud.core;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.tgclient.hud.input.ClientPreferences;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.modules.settings.BooleanSetting;
import net.tgclient.hud.modules.settings.KeybindSetting;
import net.tgclient.hud.modules.settings.NumberSetting;
import net.tgclient.hud.modules.settings.Setting;
import net.minecraft.class_1074;
import net.minecraft.class_304;
import net.minecraft.class_3675.class_307;

@Environment(EnvType.CLIENT)
public final class ClientSettings extends Module {
   private int keyboardIndex = -1;
   private boolean capturingKey;

   public ClientSettings() {
      super("ClientSettings", "Client Settings", "Preferences independent of module presets", Category.UTILITY);
      this.number("menu_scale", "Scale of TgClient menus; HUD widget sizes stay unchanged.", (double)1.0F, (double)0.75F, (double)1.5F, 0.05);
      this.flag("tooltips", "Show descriptions when hovering TgClient settings and navigation.", true);
      this.flag("show_discord_banner", "Show the Discord invitation banner in main and pause menus.", true);
      this.flag("show_in_chat", "Display widgets while chat is open. Gameplay shortcuts remain disabled.", true);
      this.flag("show_in_inventory", "Display widgets while an inventory is open.", true);
      this.flag("alignment_guides", "Show and align to nearby module edges and centers while dragging.", true);
      this.flag("snapping", "Snap dragged widgets to the editor grid.", false);
      this.number("snap_distance", "Editor grid spacing in display pixels.", (double)10.0F, (double)5.0F, (double)50.0F, (double)5.0F);
      class_304[] shortcuts = KeybindManager.getInstance().clientShortcuts();
      String[] labels = new String[]{"HUD Editor", "Toggle FPS", "Toggle Fullbright"};

      for(int i = 0; i < shortcuts.length; ++i) {
         class_304 binding = shortcuts[i];
         KeybindSetting setting = (KeybindSetting)this.register(new KeybindSetting("client_shortcut_" + i, "Client shortcut. Conflicts are shown below; module bindings remain in module settings.", binding.method_1429().method_1444()));
         setting.setDisplayName(labels[i]);
         setting.setKey(Math.max(0, KeyBindingHelper.getBoundKeyOf(binding).method_1444()));
      }

      this.flag("background_fps", "Limit rendering while the game window is unfocused. Minecraft may use a lower limit.", false);
      this.number("background_fps_limit", "Maximum frames per second while unfocused.", (double)30.0F, (double)5.0F, (double)120.0F, (double)5.0F);
   }

   private void flag(String name, String description, boolean fallback) {
      BooleanSetting setting = (BooleanSetting)this.register(new BooleanSetting(name, description, fallback));
      setting.setValue(ClientPreferences.flag(name, fallback));
      if (name.equals("show_discord_banner")) {
         setting.setDisplayName("Show Discord Banner");
      }

   }

   private void number(String name, String description, double fallback, double min, double max, double step) {
      NumberSetting setting = (NumberSetting)this.register(new NumberSetting(name, description, fallback, min, max, step));
      setting.setValue(ClientPreferences.number(name, fallback, min, max));
   }

   public void savePreferences() {
      class_304[] shortcuts = KeybindManager.getInstance().clientShortcuts();

      for(Setting<?> setting : this.getSettings()) {
         if (setting instanceof KeybindSetting) {
            int i = Integer.parseInt(setting.getName().substring("client_shortcut_".length()));
            int key = ((KeybindSetting)setting).getKey();
            if (Math.max(0, KeyBindingHelper.getBoundKeyOf(shortcuts[i]).method_1444()) != key) {
               shortcuts[i].method_1422(class_307.field_1668.method_1447(key == 0 ? -1 : key));
            }
         } else {
            ClientPreferences.set(setting.getName(), setting.getValue());
         }
      }

      class_304.method_1426();
      mc.field_1690.method_1640();
      ClientPreferences.save();
   }

   public String conflicts() {
      for(class_304 binding : KeybindManager.getInstance().clientShortcuts()) {
         if (KeyBindingHelper.getBoundKeyOf(binding).method_1444() > 0) {
            for(class_304 other : mc.field_1690.field_1839) {
               if (other != binding && KeyBindingHelper.getBoundKeyOf(binding).equals(KeyBindingHelper.getBoundKeyOf(other))) {
                  String var10000 = class_1074.method_4662(binding.method_1431(), new Object[0]);
                  return "Shortcut conflict: " + var10000 + " / " + class_1074.method_4662(other.method_1431(), new Object[0]);
               }
            }
         }
      }

      return "No client shortcut conflicts";
   }

   public int keyboardIndex() {
      return this.keyboardIndex;
   }

   public boolean keyboard(int key, String action, boolean shift) {
      if (this.capturingKey) {
         if (!action.equals("cancel")) {
            ((KeybindSetting)this.getSettings().get(this.keyboardIndex)).setKey(key);
         }

         this.capturingKey = false;
         this.savePreferences();
         return true;
      } else if (!action.equals("next") && !action.equals("previous")) {
         if (this.keyboardIndex < 0) {
            return false;
         } else {
            Setting<?> setting = (Setting)this.getSettings().get(this.keyboardIndex);
            if (action.equals("activate") && setting instanceof KeybindSetting) {
               this.capturingKey = true;
               return true;
            } else if (!action.equals("activate") && !action.equals("increase") && !action.equals("decrease")) {
               return false;
            } else {
               if (setting instanceof BooleanSetting) {
                  BooleanSetting value = (BooleanSetting)setting;
                  value.setValue(!(Boolean)value.getValue());
               } else if (setting instanceof NumberSetting) {
                  NumberSetting value = (NumberSetting)setting;
                  value.setValue((Double)value.getValue() + (double)(action.equals("decrease") ? -1 : 1) * value.getStep());
               }

               this.savePreferences();
               return true;
            }
         }
      } else {
         int direction = !action.equals("previous") && !shift ? 1 : -1;
         this.keyboardIndex = Math.floorMod(this.keyboardIndex + direction, this.getSettings().size());
         return true;
      }
   }

   public String keyboardHint() {
      return this.capturingKey ? "Press a key (Escape cancels)" : "Tab: select / Enter: edit / Left-Right: adjust / R: reset";
   }
}
