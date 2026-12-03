package pl.smpessentials.feature;

import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import pl.smpessentials.mixin.LivingEntityAccessor;
import pl.smpessentials.module.Modules;

public class ShieldFixes {
   public static boolean on() {
      return Modules.SHIELD_FIXES.enabled;
   }

   public static boolean delay() {
      return Modules.SHIELD_FIXES_DELAY.value;
   }

   public static boolean remote(Object entity) {
      return entity instanceof class_1657 && entity != class_310.method_1551().field_1724;
   }

   public static void tick(class_310 minecraft) {
      if (on() && minecraft.field_1687 != null) {
         for(class_1657 player : minecraft.field_1687.method_18456()) {
            if (player != minecraft.field_1724 && ShieldState.usingShield(player, false)) {
               LivingEntityAccessor access = (LivingEntityAccessor)player;
               access.smpe$setUseItem(player.method_5998(player.method_6058()));
               access.smpe$setUseItemRemaining(72000 - ShieldState.useTicks(player));
            }
         }

      }
   }

   public static void onDisable(class_1297 entity) {
      if (on() && entity instanceof class_1309 living) {
         sound(living, (class_3414)class_3417.field_15239.comp_349());
      }

   }

   public static void onAttack(class_1297 target) {
      class_310 minecraft = class_310.method_1551();
      if (on() && minecraft.field_1724 != null && target instanceof class_1657 player) {
         if (ShieldState.usingShield(player, minecraft.field_1724.method_73189(), true) && !ShieldState.disablesShield(minecraft.field_1724)) {
            sound(player, (class_3414)class_3417.field_15150.comp_349());
         }

      }
   }

   public static void onExplosion(class_243 center, float power) {
      class_310 minecraft = class_310.method_1551();
      if (on() && minecraft.field_1687 != null) {
         float max = power * 2.0F;
         class_238 box = new class_238(center.field_1352 - (double)max - (double)1.0F, center.field_1351 - (double)max - (double)1.0F, center.field_1350 - (double)max - (double)1.0F, center.field_1352 + (double)max + (double)1.0F, center.field_1351 + (double)max + (double)1.0F, center.field_1350 + (double)max + (double)1.0F);

         for(class_1657 player : minecraft.field_1687.method_8390(class_1657.class, box, (playerx) -> true)) {
            if (player.method_5805()) {
               double distance = Math.sqrt(player.method_5707(center));
               if (distance < (double)max && ShieldState.usingShield(player, center, delay())) {
                  sound(player, (class_3414)class_3417.field_15150.comp_349());
               }
            }
         }

      }
   }

   public static void sound(class_1309 entity, class_3414 sound) {
      class_310 minecraft = class_310.method_1551();
      if (minecraft.field_1687 != null) {
         minecraft.field_1687.method_43128(entity, entity.method_23317(), entity.method_23318(), entity.method_23321(), sound, entity.method_5634(), 1.0F, 0.8F + minecraft.field_1687.method_8409().method_43057() * 0.4F);
      }
   }
}
