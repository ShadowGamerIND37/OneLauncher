package net.tgclient.hud.core;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.tgclient.client.gui.CosmeticsScreen;
import net.tgclient.hud.gui.screens.HudOverlayScreen;
import net.tgclient.hud.gui.screens.WaypointsScreen;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.modules.impl.player.CosmeticsModule;
import net.tgclient.hud.modules.impl.render.WaypointsModule;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_304.class_11900;
import net.minecraft.class_3675.class_307;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Environment(EnvType.CLIENT)
public class KeybindManager {
   private static final Logger LOGGER = LoggerFactory.getLogger("TgClientHUD");
   private static KeybindManager instance;
   private class_304 fpsToggleKey;
   private class_304 fullbrightToggleKey;
   private class_304 clickGuiKey;
   private boolean fpsKeyWasDown = false;
   private boolean fullbrightKeyWasDown = false;
   private boolean clickGuiKeyWasDown = false;
   private final Map<String, Boolean> customKeyStates = new HashMap();

   public KeybindManager() {
      instance = this;
   }

   public static KeybindManager getInstance() {
      return instance;
   }

   public class_304[] clientShortcuts() {
      return new class_304[]{this.clickGuiKey, this.fpsToggleKey, this.fullbrightToggleKey};
   }

   public void init() {
      this.fpsToggleKey = KeyBindingHelper.registerKeyBinding(new class_304("key.tg-client-hud.fps_toggle", class_307.field_1668, 295, class_11900.field_62556));
      this.fullbrightToggleKey = KeyBindingHelper.registerKeyBinding(new class_304("key.tg-client-hud.fullbright_toggle", class_307.field_1668, 296, class_11900.field_62556));
      this.clickGuiKey = KeyBindingHelper.registerKeyBinding(new class_304("key.tg-client-hud.click_gui", class_307.field_1668, 344, class_11900.field_62556));
      ClientTickEvents.END_CLIENT_TICK.register((ClientTickEvents.EndTick)(client) -> this.handleKeybinds());
      LOGGER.info("[KeybindManager] Initialized");
   }

   private void handleKeybinds() {
      class_310 mc = class_310.method_1551();
      ModuleManager mm = ModuleManager.getInstance();
      if (mm != null) {
         if (!GameplayInput.eligible()) {
            GameplayInput.suspend();
         }

         long windowHandle = mc.method_22683().method_4490();
         Module fpsModule = mm.getModule("fps");
         if (fpsModule != null) {
            boolean fpsKeyDown = GameplayInput.isKeyDown(KeyBindingHelper.getBoundKeyOf(this.fpsToggleKey).method_1444()) || this.isCustomKeyDownWithModifiers(fpsModule, windowHandle);
            if (fpsKeyDown && !this.fpsKeyWasDown) {
               mm.toggleModule(fpsModule);
            }

            this.fpsKeyWasDown = fpsKeyDown;
         }

         Module fullbrightModule = mm.getModule("fullbright");
         if (fullbrightModule != null) {
            boolean fullbrightKeyDown = GameplayInput.isKeyDown(KeyBindingHelper.getBoundKeyOf(this.fullbrightToggleKey).method_1444()) || this.isCustomKeyDownWithModifiers(fullbrightModule, windowHandle);
            if (fullbrightKeyDown && !this.fullbrightKeyWasDown) {
               mm.toggleModule(fullbrightModule);
            }

            this.fullbrightKeyWasDown = fullbrightKeyDown;
         }

         boolean clickGuiKeyDown = GameplayInput.isKeyDown(KeyBindingHelper.getBoundKeyOf(this.clickGuiKey).method_1444());
         if (clickGuiKeyDown && !this.clickGuiKeyWasDown && mc.field_1755 == null) {
            mc.method_1507(new HudOverlayScreen());
         }

         this.clickGuiKeyWasDown = clickGuiKeyDown;
         this.handleCustomModuleKeybinds(mm, mc, windowHandle);
      }
   }

   private boolean isCustomKeyDownWithModifiers(Module module, long windowHandle) {
      int keyCode = module.getKeyBinding();
      if (keyCode == 0) {
         return false;
      } else if (!GameplayInput.isKeyDown(keyCode)) {
         return false;
      } else {
         int requiredMods = module.getKeyModifiers();
         return this.areModifiersMatching(windowHandle, requiredMods);
      }
   }

   private boolean areModifiersMatching(long windowHandle, int requiredMods) {
      boolean shiftRequired = (requiredMods & 1) != 0;
      boolean ctrlRequired = (requiredMods & 2) != 0;
      boolean altRequired = (requiredMods & 4) != 0;
      boolean shiftDown = GLFW.glfwGetKey(windowHandle, 340) == 1 || GLFW.glfwGetKey(windowHandle, 344) == 1;
      boolean ctrlDown = GLFW.glfwGetKey(windowHandle, 341) == 1 || GLFW.glfwGetKey(windowHandle, 345) == 1;
      boolean altDown = GLFW.glfwGetKey(windowHandle, 342) == 1 || GLFW.glfwGetKey(windowHandle, 346) == 1;
      return shiftDown == shiftRequired && ctrlDown == ctrlRequired && altDown == altRequired;
   }

   private void handleCustomModuleKeybinds(ModuleManager mm, class_310 mc, long windowHandle) {
      boolean screenOpen = mc.field_1755 != null;

      for(Module module : mm.getModules()) {
         int keyCode = module.getKeyBinding();
         if (keyCode != 0) {
            String moduleName = module.getName().toLowerCase(Locale.ROOT);
            if (!moduleName.equals("fps") && !moduleName.equals("fullbright")) {
               boolean keyDown = GameplayInput.isKeyDown(keyCode);
               boolean modifiersMatch = this.areModifiersMatching(windowHandle, module.getKeyModifiers());
               boolean fullMatch = keyDown && modifiersMatch;
               boolean wasDown = (Boolean)this.customKeyStates.getOrDefault(moduleName, false);
               if (module instanceof CosmeticsModule) {
                  if (!screenOpen && module.isEnabled() && fullMatch && !wasDown && mc.field_1724 != null) {
                     mc.method_1507(new CosmeticsScreen());
                  }

                  this.customKeyStates.put(moduleName, fullMatch);
               } else if (module instanceof WaypointsModule) {
                  WaypointsModule waypoints = (WaypointsModule)module;
                  if (!screenOpen && waypoints.isEnabled() && fullMatch && !wasDown) {
                     mc.method_1507(new WaypointsScreen(waypoints));
                  }

                  this.customKeyStates.put(moduleName, fullMatch);
               } else {
                  if (module.isKeyHeld()) {
                     if (fullMatch && !module.isEnabled()) {
                        module.setEnabled(true);
                     } else if (!fullMatch && module.isEnabled()) {
                        module.setEnabled(false);
                     }
                  } else if (!screenOpen && fullMatch && !wasDown) {
                     mm.toggleModule(module);
                  }

                  this.customKeyStates.put(moduleName, fullMatch);
               }
            }
         }
      }

   }
}
