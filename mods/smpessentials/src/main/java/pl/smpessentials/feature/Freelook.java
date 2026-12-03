package pl.smpessentials.feature;

import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_5498;
import net.minecraft.class_746;
import pl.smpessentials.Compat;
import pl.smpessentials.SMPEssentials;
import pl.smpessentials.module.Modules;

public class Freelook {
   public static boolean active;
   public static float yaw;
   public static float pitch;
   public static class_5498 previous;

   public static void tick(class_310 minecraft) {
      class_746 player = minecraft.field_1724;
      boolean want;
      if (Modules.FREELOOK.enabled && player != null) {
         if (Modules.FREELOOK_MODE.index == 1) {
            for(want = active; SMPEssentials.freelookKey.method_1436(); want = !want) {
            }
         } else {
            want = SMPEssentials.freelookKey.method_1434() && Compat.screen() == null;
         }
      } else {
         want = false;

         while(SMPEssentials.freelookKey.method_1436()) {
         }
      }

      if (want != active) {
         active = want;
         if (active) {
            yaw = player.method_36454();
            pitch = player.method_36455();
            previous = minecraft.field_1690.method_31044();
            if (Modules.FREELOOK_THIRD_PERSON.value && previous.method_31034()) {
               minecraft.field_1690.method_31043(class_5498.field_26665);
            }
         } else if (previous != null) {
            minecraft.field_1690.method_31043(previous);
            previous = null;
         }

      }
   }

   public static boolean turn(double yawDelta, double pitchDelta) {
      if (!active) {
         return false;
      } else {
         yaw += (float)yawDelta * 0.15F;
         pitch = class_3532.method_15363(pitch + (float)pitchDelta * 0.15F, -90.0F, 90.0F);
         return true;
      }
   }
}
