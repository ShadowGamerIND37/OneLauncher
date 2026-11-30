package net.tgclient.hud.core;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.input.GameplayInputGate;
import net.tgclient.hud.modules.Module;
import net.minecraft.class_310;
import org.lwjgl.glfw.GLFW;

@Environment(EnvType.CLIENT)
public final class GameplayInput {
   private static final GameplayInputGate GATE = new GameplayInputGate(512);

   private GameplayInput() {
   }

   public static boolean eligible() {
      class_310 mc = class_310.method_1551();
      return GameplayInputGate.eligible(mc.field_1724 != null && mc.field_1687 != null, mc.field_1755 != null, mc.method_1569());
   }

   public static void suspend() {
      GATE.suspend();
      ModuleManager manager = ModuleManager.getInstance();
      if (manager != null) {
         for(Module module : manager.getModules()) {
            module.onInputSuppressed();
            if (module.isKeyHeld() && module.isEnabled()) {
               module.setEnabled(false);
            }
         }
      }

   }

   public static boolean isKeyDown(int key) {
      if (!eligible()) {
         suspend();
         return false;
      } else if (key >= 32 && key < 349) {
         class_310 mc = class_310.method_1551();
         return GATE.keyDown(key, GLFW.glfwGetKey(mc.method_22683().method_4490(), key) == 1);
      } else {
         return false;
      }
   }
}
