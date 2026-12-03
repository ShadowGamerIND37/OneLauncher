package pl.smpessentials.feature;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_3489;
import net.minecraft.class_638;
import net.minecraft.class_746;
import net.minecraft.class_7923;

public class ShieldState {
   public static final Map<UUID, Integer> USE_TICKS = new HashMap();
   public static final Map<UUID, Integer> COOLDOWNS = new HashMap();
   public static final Map<UUID, Integer> AXE_HITS = new HashMap();
   public static int tick;

   public static void clear() {
      USE_TICKS.clear();
      COOLDOWNS.clear();
      AXE_HITS.clear();
      tick = 0;
   }

   public static void tick(class_310 minecraft) {
      class_638 level = minecraft.field_1687;
      if (level == null) {
         if (tick != 0) {
            clear();
         }

      } else {
         ++tick;
         Set<UUID> present = new HashSet();

         for(class_1657 player : level.method_18456()) {
            UUID uuid = player.method_5667();
            present.add(uuid);
            if (holdingUsableShield(player) && player.method_6115()) {
               USE_TICKS.merge(uuid, 1, Integer::sum);
            } else {
               USE_TICKS.remove(uuid);
            }
         }

         USE_TICKS.keySet().retainAll(present);
         COOLDOWNS.replaceAll((uuidx, ticks) -> ticks - 1);
         COOLDOWNS.values().removeIf((ticks) -> ticks <= 0);
         AXE_HITS.values().removeIf((created) -> tick - created > 20);
      }
   }

   public static boolean holdingUsableShield(class_1657 player) {
      class_1799 main = player.method_6047();
      boolean holding = main.method_31574(class_1802.field_8255) || player.method_6079().method_31574(class_1802.field_8255);
      return holding && (main.method_31574(class_1802.field_8255) || main.method_7935(player) == 0);
   }

   public static int useTicks(class_1657 player) {
      return (Integer)USE_TICKS.getOrDefault(player.method_5667(), 0);
   }

   public static boolean usingShield(class_1657 player, boolean delay) {
      if (delay) {
         return useTicks(player) >= 5;
      } else {
         return player.method_6115() && holdingUsableShield(player);
      }
   }

   public static boolean usingShield(class_1657 player, class_243 source, boolean delay) {
      if (!usingShield(player, delay)) {
         return false;
      } else if (source == null) {
         return true;
      } else {
         class_243 view = player.method_5828(1.0F);
         class_243 to = source.method_1035(player.method_73189()).method_1029();
         return (new class_243(to.field_1352, (double)0.0F, to.field_1350)).method_1026(view) < (double)0.0F;
      }
   }

   public static boolean disablesShield(class_1657 player) {
      return player.method_59958().method_31573(class_3489.field_42612);
   }

   public static boolean coolingDown(class_1657 player) {
      if (player == null) {
         return false;
      } else if (player instanceof class_746) {
         class_746 local = (class_746)player;
         return local.method_7357().method_7904(new class_1799(class_1802.field_8255));
      } else {
         return COOLDOWNS.containsKey(player.method_5667());
      }
   }

   public static float cooldownProgress(class_1657 player) {
      if (player == null) {
         return 0.0F;
      } else if (player instanceof class_746) {
         class_746 local = (class_746)player;
         return local.method_7357().method_7905(new class_1799(class_1802.field_8255), 0.0F);
      } else {
         return Math.max(0.0F, Math.min(1.0F, (float)(Integer)COOLDOWNS.getOrDefault(player.method_5667(), 0) / 100.0F));
      }
   }

   public static boolean rising(class_1657 player) {
      return holdingUsableShield(player) && player.method_6115() && !usingShield(player, true) && !coolingDown(player);
   }

   public static void disable(class_1297 entity) {
      if (entity instanceof class_1657 player) {
         if (!(player instanceof class_746)) {
            COOLDOWNS.put(player.method_5667(), 100);
         }
      }

   }

   public static void onAttack(class_1657 target) {
      class_746 local = class_310.method_1551().field_1724;
      if (local != null && disablesShield(local) && useTicks(target) >= 3) {
         AXE_HITS.put(target.method_5667(), tick);
      }
   }

   public static void onSound(class_3414 sound, double x, double y, double z) {
      class_310 minecraft = class_310.method_1551();
      if (minecraft.field_1687 != null && !AXE_HITS.isEmpty()) {
         String id = String.valueOf(class_7923.field_41172.method_10221(sound));
         if (id.contains("shield.break")) {
            class_243 at = new class_243(x, y, z);
            class_1657 nearest = null;
            double best = (double)36.0F;

            for(class_1657 player : minecraft.field_1687.method_18456()) {
               if (player != minecraft.field_1724 && AXE_HITS.containsKey(player.method_5667())) {
                  double distance = player.method_73189().method_1025(at);
                  if (distance < best) {
                     best = distance;
                     nearest = player;
                  }
               }
            }

            if (nearest != null) {
               AXE_HITS.remove(nearest.method_5667());
               COOLDOWNS.putIfAbsent(nearest.method_5667(), 100);
            }
         }
      }
   }
}
