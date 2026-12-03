package pl.smpessentials.feature;

import net.minecraft.class_11631;
import net.minecraft.class_310;
import pl.smpessentials.module.Modules;

public class PlayerHitboxes {
   public static boolean lastSetting;

   public static boolean shown() {
      return class_310.method_1551().field_61504.method_72772(class_11631.field_61581);
   }

   public static void tick(class_310 minecraft) {
      if (Modules.PLAYER_HITBOX.enabled) {
         boolean vanilla = shown();
         if (Modules.PLAYER_HITBOX_SHOW.value != lastSetting) {
            if (vanilla != Modules.PLAYER_HITBOX_SHOW.value) {
               minecraft.field_61504.method_72775(class_11631.field_61581);
            }
         } else if (vanilla != Modules.PLAYER_HITBOX_SHOW.value) {
            Modules.PLAYER_HITBOX_SHOW.value = vanilla;
         }

         lastSetting = Modules.PLAYER_HITBOX_SHOW.value;
      }
   }
}
