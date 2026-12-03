package pl.smpessentials.feature;

import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import pl.smpessentials.Compat;
import pl.smpessentials.SMPEssentials;
import pl.smpessentials.module.Modules;

public class ShieldStatuses {
   public static class_1657 focused;

   public static void focus(int entityId) {
      class_310 minecraft = class_310.method_1551();
      class_1297 entity = minecraft.field_1687 == null ? null : minecraft.field_1687.method_8469(entityId);
      class_1657 var10000;
      if (entity instanceof class_1657 player) {
         var10000 = player;
      } else {
         var10000 = null;
      }

      focused = var10000;
   }

   public static boolean shows(class_1657 player) {
      boolean self = player == class_310.method_1551().field_1724;
      boolean var10000;
      switch (Modules.SHIELD_STATUS_SHOWN.index) {
         case 1 -> var10000 = self;
         case 2 -> var10000 = !self;
         default -> var10000 = true;
      }

      return var10000;
   }

   public static int tint(int original) {
      class_1657 player = focused;
      if (Modules.SHIELD_STATUS.enabled && player != null && shows(player)) {
         boolean cooling = ShieldState.coolingDown(player);
         if (Modules.SHIELD_STATUS_RISING.value && ShieldState.rising(player)) {
            return Modules.SHIELD_STATUS_RISING_COLOR.argb();
         } else if (Modules.SHIELD_STATUS_ACTIVE.value && ShieldState.usingShield(player, true)) {
            return Modules.SHIELD_STATUS_ACTIVE_COLOR.argb();
         } else {
            int enabled = Modules.SHIELD_STATUS_ENABLED.value ? Modules.SHIELD_STATUS_ENABLED_COLOR.argb() : -1;
            int disabled = Modules.SHIELD_STATUS_DISABLED.value ? Modules.SHIELD_STATUS_DISABLED_COLOR.argb() : -1;
            if (!Modules.SHIELD_STATUS_INTERPOLATE.value) {
               return cooling ? disabled : enabled;
            } else {
               return lerp(enabled, disabled, cooling ? ShieldState.cooldownProgress(player) : 0.0F);
            }
         }
      } else {
         return original;
      }
   }

   public static int lerp(int from, int to, float t) {
      int a = Math.round((float)(from >>> 24) + (float)((to >>> 24) - (from >>> 24)) * t);
      int r = Math.round((float)(from >> 16 & 255) + (float)((to >> 16 & 255) - (from >> 16 & 255)) * t);
      int g = Math.round((float)(from >> 8 & 255) + (float)((to >> 8 & 255) - (from >> 8 & 255)) * t);
      int b = Math.round((float)(from & 255) + (float)((to & 255) - (from & 255)) * t);
      return a << 24 | r << 16 | g << 8 | b;
   }

   public static void tick(class_310 minecraft) {
      if (minecraft.field_1724 != null && Compat.screen() == null) {
         while(SMPEssentials.shieldCycleKey.method_1436()) {
            Modules.SHIELD_STATUS_SHOWN.cycle(1);
            Compat.overlay(minecraft.field_1724, class_2561.method_43470("Shield Status: " + Modules.SHIELD_STATUS_SHOWN.current()));
         }

      }
   }
}
