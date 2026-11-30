package net.tgclient.hud.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.core.ModuleManager;
import net.tgclient.hud.gui.DisplaySpace;
import net.tgclient.hud.input.ClientPreferences;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_408;
import net.minecraft.class_437;
import net.minecraft.class_465;
import net.minecraft.class_9779;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Environment(EnvType.CLIENT)
public class RenderManager {
   private static final Logger LOGGER = LoggerFactory.getLogger("TgClientHUD");
   private static RenderManager instance;

   public RenderManager() {
      instance = this;
   }

   public static RenderManager getInstance() {
      return instance;
   }

   public void init() {
      LOGGER.info("[RenderManager] Initialized");
   }

   public void onRenderHudDirect(class_332 graphics, class_9779 deltaTracker) {
      this.renderAllModules(graphics, deltaTracker);
   }

   private void renderAllModules(class_332 graphics, class_9779 deltaTracker) {
      ModuleManager mm = ModuleManager.getInstance();
      if (mm != null) {
         class_437 screen = class_310.method_1551().field_1755;
         if (!(screen instanceof class_408) || ClientPreferences.flag("show_in_chat", true)) {
            if (!(screen instanceof class_465) || ClientPreferences.flag("show_in_inventory", true)) {
               float tickDelta = deltaTracker.method_60637(true);
               DisplaySpace.push(graphics);

               try {
                  for(Module module : mm.getModulesByCategory(Category.HUD)) {
                     if (module.isEnabled() && !module.isHudPreview()) {
                        try {
                           module.onRender(graphics, tickDelta);
                        } catch (Exception e) {
                           LOGGER.error("[{}] Error in render: {}", module.getName(), e.getMessage());
                        }
                     }
                  }

                  for(Module module : mm.getModulesByCategory(Category.RENDER)) {
                     if (module.isEnabled() && !module.isHudPreview()) {
                        try {
                           module.onRender(graphics, tickDelta);
                        } catch (Exception e) {
                           LOGGER.error("[{}] Error in render: {}", module.getName(), e.getMessage());
                        }
                     }
                  }

                  for(Module module : mm.getModulesByCategory(Category.UTILITY)) {
                     if (module.isEnabled() && !module.isHudPreview()) {
                        try {
                           module.onRender(graphics, tickDelta);
                        } catch (Exception e) {
                           LOGGER.error("[{}] Error in render: {}", module.getName(), e.getMessage());
                        }
                     }
                  }
               } finally {
                  DisplaySpace.pop(graphics);
               }

            }
         }
      }
   }
}
