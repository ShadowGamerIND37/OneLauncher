package pl.smpessentials.feature;

import net.minecraft.class_2561;
import net.minecraft.class_310;
import pl.smpessentials.Compat;
import pl.smpessentials.module.Modules;

public class DropConfirm {
   public static long lastPress;
   public static boolean holding;

   public static void tick(class_310 minecraft) {
      if (holding && !minecraft.field_1690.field_1869.method_1434()) {
         holding = false;
      }

   }

   public static boolean allow(boolean inGui) {
      if (!Modules.DROP_CONFIRM.enabled) {
         return true;
      } else if (inGui && !Modules.DROP_CONFIRM_GUI.value) {
         return true;
      } else if (!inGui && holding) {
         return true;
      } else {
         long now = System.currentTimeMillis();
         if ((double)(now - lastPress) <= Modules.DROP_CONFIRM_TIME.value) {
            lastPress = 0L;
            holding = !inGui;
            return true;
         } else {
            lastPress = now;
            class_310 minecraft = class_310.method_1551();
            if (minecraft.field_1724 != null && !inGui) {
               Compat.overlay(minecraft.field_1724, class_2561.method_43470("Press " + minecraft.field_1690.field_1869.method_16007().getString() + " again to drop"));
            }

            return false;
         }
      }
   }
}
