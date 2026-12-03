package pl.smpessentials.feature;

import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1753;
import net.minecraft.class_1764;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_310;
import net.minecraft.class_746;
import net.minecraft.class_9276;
import net.minecraft.class_9288;
import net.minecraft.class_9334;
import pl.smpessentials.Compat;
import pl.smpessentials.module.Modules;

public class AttackIndicator {
   public static boolean renderFullness;

   public static float progress(float weaponProgress) {
      class_310 minecraft = class_310.method_1551();
      class_746 player = minecraft.field_1724;
      if (player == null) {
         return weaponProgress;
      } else {
         class_1799 mainHand;
         class_1799 offHand;
         boolean var10000;
         label190: {
            mainHand = player.method_6047();
            offHand = player.method_6079();
            if (!(weaponProgress < 1.0F)) {
               label179: {
                  class_1297 var7 = minecraft.field_1692;
                  if (var7 instanceof class_1309) {
                     class_1309 living = (class_1309)var7;
                     if (living.method_5805() && player.method_7279() > 5.0F) {
                        break label179;
                     }
                  }

                  var10000 = false;
                  break label190;
               }
            }

            var10000 = true;
         }

         boolean weaponShouldShow = var10000;
         int priority = Modules.ATTACK_INDICATOR_PRIORITY.index;
         if (priority == 0 && weaponShouldShow) {
            return weaponCooldown(mainHand.method_7909(), weaponProgress);
         } else {
            if (Modules.ATTACK_INDICATOR_SLEEP.value) {
               int sleep = player.method_7297();
               if (sleep > 0 && sleep <= 100) {
                  return sleep == 100 ? 2.0F : (float)sleep / 100.0F;
               }
            }

            if (Modules.ATTACK_INDICATOR_BREAKING.value && minecraft.field_1761 != null) {
               float breaking = (float)minecraft.field_1761.method_51888();
               if (breaking > 0.0F) {
                  return breaking / 10.0F;
               }
            }

            if (Modules.ATTACK_INDICATOR_RANGED.value) {
               class_1799 using = player.method_6030();
               if (using.method_31574(class_1802.field_8102)) {
                  float power = class_1753.method_7722(player.method_6048());
                  return power == 1.0F ? 2.0F : power;
               }

               if (using.method_31574(class_1802.field_8399)) {
                  float power = (float)player.method_6048() / (float)class_1764.method_7775(using, player);
                  return power >= 1.0F ? 2.0F : power;
               }

               if (using.method_31574(class_1802.field_8547)) {
                  float power = (float)player.method_6048() / 10.0F;
                  return power >= 1.0F ? 2.0F : power;
               }
            }

            if (Modules.ATTACK_INDICATOR_EATING.value) {
               class_1799 using = player.method_6030();
               if (!using.method_7960() && (using.method_57826(class_9334.field_50075) || using.method_31574(class_1802.field_8574))) {
                  float eaten = (float)player.method_6048() / (float)using.method_7935(player);
                  return eaten == 0.0F ? 1.0F : eaten;
               }
            }

            if (Modules.ATTACK_INDICATOR_FULLNESS.value) {
               class_9288 container = (class_9288)mainHand.method_58694(class_9334.field_49622);
               if (container != null) {
                  int total = 0;
                  int count = 0;
                  int maxTotal = 0;

                  for(class_1799 item : Compat.filled(container)) {
                     total += item.method_7947();
                     maxTotal += item.method_7914();
                     ++count;
                  }

                  maxTotal += 64 * (27 - count);
                  float result = (float)total / (float)maxTotal;
                  return result == 1.0F ? 2.0F : result;
               }

               class_9276 bundle = (class_9276)mainHand.method_58694(class_9334.field_49650);
               if (bundle != null) {
                  int total = 0;

                  for(class_1799 item : Compat.bundle(bundle)) {
                     total += item.method_7947();
                  }

                  return (float)total / 64.0F;
               }
            }

            if (priority == 1 && weaponShouldShow) {
               return weaponCooldown(mainHand.method_7909(), weaponProgress);
            } else {
               if (Modules.ATTACK_INDICATOR_COOLDOWNS.value) {
                  float cooldown = player.method_7357().method_7905(offHand, 0.0F);
                  if (cooldown != 0.0F) {
                     return cooldown;
                  }

                  cooldown = player.method_7357().method_7905(mainHand, 0.0F);
                  if (cooldown != 0.0F) {
                     return cooldown;
                  }
               }

               if (!Modules.ATTACK_INDICATOR_RANGED.value || (!mainHand.method_31574(class_1802.field_8399) || !class_1764.method_7781(mainHand)) && (!offHand.method_31574(class_1802.field_8399) || !class_1764.method_7781(mainHand))) {
                  if (priority == 2 && weaponShouldShow) {
                     return weaponCooldown(mainHand.method_7909(), weaponProgress);
                  } else {
                     return 1.0F;
                  }
               } else {
                  return 2.0F;
               }
            }
         }
      }
   }

   public static float weaponCooldown(class_1792 item, float weaponProgress) {
      String key = item.method_7876();
      if (!Modules.ATTACK_INDICATOR_NO_TOOLS.value || !key.contains("pickaxe") && !key.contains("shovel")) {
         if (Modules.ATTACK_INDICATOR_NO_AXES.value && key.contains("axe") && !key.contains("pickaxe")) {
            return 1.0F;
         } else {
            return weaponProgress == 1.0F ? 2.0F : weaponProgress;
         }
      } else {
         return 1.0F;
      }
   }

   public static float crosshair(float vanilla) {
      if (!Modules.ATTACK_INDICATOR.enabled) {
         return vanilla;
      } else {
         float value = progress(vanilla);
         if (value == 2.0F) {
            renderFullness = true;
         }

         return value == 2.0F ? 1.0F : value;
      }
   }

   public static float hotbar(float vanilla) {
      if (!Modules.ATTACK_INDICATOR.enabled) {
         return vanilla;
      } else {
         float value = progress(vanilla);
         return value == 2.0F ? 0.99F : value;
      }
   }
}
