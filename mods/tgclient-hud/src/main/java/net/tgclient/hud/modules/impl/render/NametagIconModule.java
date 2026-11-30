package net.tgclient.hud.modules.impl.render;

import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.core.GameplayInput;
import net.tgclient.hud.core.ModuleManager;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.modules.settings.BooleanSetting;
import net.tgclient.hud.modules.settings.KeybindSetting;
import net.tgclient.hud.modules.settings.NumberSetting;
import net.minecraft.class_1657;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_310;
import net.minecraft.class_640;
import org.lwjgl.glfw.GLFW;

@Environment(EnvType.CLIENT)
public class NametagIconModule extends Module {
   private static NametagIconModule instance;
   public static boolean inventoryPreview;
   private final BooleanSetting showPing = (BooleanSetting)this.register(new BooleanSetting("show_ping", "Show latency beside names", true));
   private final BooleanSetting ownPing = (BooleanSetting)this.register(new BooleanSetting("own_ping", "Show your latency", true));
   private final BooleanSetting otherPing = (BooleanSetting)this.register(new BooleanSetting("other_ping", "Show other players' latency", true));
   private final BooleanSetting showAboveHead = (BooleanSetting)this.register(new BooleanSetting("show_above_head", "Show icon above players' heads", true));
   private final BooleanSetting showInTabList = (BooleanSetting)this.register(new BooleanSetting("show_in_tab_list", "Show icon in the TAB player list", true));
   private final BooleanSetting ownEnabled = (BooleanSetting)this.register(new BooleanSetting("own_enabled", "Show your own nametag", true));
   private final BooleanSetting ownThirdPerson = (BooleanSetting)this.register(new BooleanSetting("own_third_person", "Show your nametag in both F5 views", true));
   private final BooleanSetting ownInventory = (BooleanSetting)this.register(new BooleanSetting("own_inventory", "Show your nametag above the inventory preview", true));
   private final BooleanSetting ownMenus = (BooleanSetting)this.register(new BooleanSetting("own_menus", "Keep your world nametag visible behind menus", true));
   private final KeybindSetting ownKey = (KeybindSetting)this.register(new KeybindSetting("own_key", "Toggle your own nametag independently", 0));
   private final NumberSetting ownModifiers = (NumberSetting)this.register(new NumberSetting("own_modifiers", "Migrated binding modifiers", (double)0.0F, (double)0.0F, (double)7.0F, (double)1.0F));
   private boolean ownKeyDown;

   public static class_2561 withPing(class_2561 name, class_1657 player) {
      if (name != null && player != null && instance != null && instance.isEnabled() && (Boolean)instance.showPing.getValue()) {
         class_310 client = class_310.method_1551();
         if ((Boolean)(player == client.field_1724 ? instance.ownPing : instance.otherPing).getValue() && client.method_1562() != null) {
            class_640 info = client.method_1562().method_2871(player.method_5667());
            return (class_2561)(info != null && info.method_2959() >= 0 ? name.method_27661().method_10852(class_2561.method_43470(" [" + info.method_2959() + "ms]").method_27696(class_2583.field_24360.method_36139(16737843))) : name);
         } else {
            return name;
         }
      } else {
         return name;
      }
   }

   public static boolean showInThirdPerson() {
      return !inventoryPreview && instance != null && instance.isEnabled() && (Boolean)instance.ownEnabled.getValue() && (Boolean)instance.ownThirdPerson.getValue();
   }

   public static boolean showInInventory() {
      return instance != null && instance.isEnabled() && (Boolean)instance.ownEnabled.getValue() && (Boolean)instance.ownInventory.getValue();
   }

   public static boolean showWhileMenusOpen() {
      return instance != null && (Boolean)instance.ownMenus.getValue();
   }

   public void onTick() {
      boolean down = GameplayInput.isKeyDown(this.ownKey.getKey());
      long window = mc.method_22683().method_4490();
      int mods = 0;
      if (GLFW.glfwGetKey(window, 340) == 1 || GLFW.glfwGetKey(window, 344) == 1) {
         mods |= 1;
      }

      if (GLFW.glfwGetKey(window, 341) == 1 || GLFW.glfwGetKey(window, 345) == 1) {
         mods |= 2;
      }

      if (GLFW.glfwGetKey(window, 342) == 1 || GLFW.glfwGetKey(window, 346) == 1) {
         mods |= 4;
      }

      down &= mods == this.ownModifiers.getIntValue();
      if (down && !this.ownKeyDown) {
         this.ownEnabled.setValue(!(Boolean)this.ownEnabled.getValue());
         ModuleManager.getInstance().saveConfig();
      }

      this.ownKeyDown = down;
   }

   public NametagIconModule() {
      super("NametagIcon", "Show TgClient logo next to TgClient players", Category.RENDER);
      instance = this;
      this.showPing.setDisplayName("Show Ping");
      this.ownPing.setDisplayName("Show Own Ping");
      this.otherPing.setDisplayName("Show Other Players' Ping");
      BooleanSetting var10000 = this.ownPing;
      BooleanSetting var10001 = this.showPing;
      Objects.requireNonNull(var10001);
      var10000.visibleWhen(var10001::getValue);
      var10000 = this.otherPing;
      var10001 = this.showPing;
      Objects.requireNonNull(var10001);
      var10000.visibleWhen(var10001::getValue);
      this.ownEnabled.setDisplayName("Show Own Nametag");
      this.ownThirdPerson.setDisplayName("Show In Third Person");
      this.ownInventory.setDisplayName("Show In Inventory");
      this.ownMenus.setDisplayName("Show While Menus Are Open");
      this.ownKey.setDisplayName("Toggle Own Nametag Keybind");
      this.ownModifiers.visibleWhen(() -> false);
      this.setEnabled(true);
   }

   public static boolean shouldShowAboveHead() {
      return instance != null && instance.isEnabled() && instance.showAboveHead.isEnabled();
   }

   public static boolean shouldShowInTabList() {
      return instance != null && instance.isEnabled() && instance.showInTabList.isEnabled();
   }
}
