package pl.smpessentials.feature;

import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_310;
import net.minecraft.class_437;
import net.minecraft.class_746;
import net.minecraft.class_9334;
import pl.smpessentials.Compat;
import pl.smpessentials.gui.ModulesScreen;
import pl.smpessentials.module.Module;
import pl.smpessentials.module.Modules;
import pl.smpessentials.module.Setting;

public class Previews {
   public static boolean raised;
   public static Module raisedModule;

   public static Module active() {
      class_437 var1 = Compat.screen();
      if (var1 instanceof ModulesScreen screen) {
         return screen.selected;
      } else {
         return null;
      }
   }

   public static boolean any() {
      Module module = active();
      return module == Modules.LOW_FIRE || module == Modules.SHIELD_RAISE || module == Modules.SIDE_SHIELD || module == Modules.PUMPKIN_BLUR;
   }

   public static boolean fire() {
      return active() == Modules.LOW_FIRE;
   }

   public static boolean shieldPreview() {
      Module module = active();
      return module == Modules.SHIELD_RAISE || module == Modules.SIDE_SHIELD;
   }

   public static void hover(Setting setting) {
      raisedModule = active();
      raised = setting == Modules.SHIELD_RAISE_BLOCK_HEIGHT || setting == Modules.SIDE_SHIELD_DISTANCE;
   }

   public static boolean shieldRaised() {
      return shieldPreview() && raised && raisedModule == active();
   }

   public static class_1799 offhand(class_1799 original) {
      if (!shieldPreview()) {
         return original;
      } else {
         class_746 player = class_310.method_1551().field_1724;
         return player != null && !original.method_57826(class_9334.field_56396) && !player.method_6047().method_57826(class_9334.field_56396) ? new class_1799(class_1802.field_8255) : original;
      }
   }
}
