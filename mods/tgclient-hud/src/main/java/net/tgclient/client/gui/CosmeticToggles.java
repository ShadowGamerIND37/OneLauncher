package net.tgclient.client.gui;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.core.data.CapeCosmetic;
import net.tgclient.core.data.PlayerCosmetics;

@Environment(EnvType.CLIENT)
public final class CosmeticToggles {
   private static final Set<String> HIDDEN = ConcurrentHashMap.newKeySet();

   private CosmeticToggles() {
   }

   public static String key(String category, String id) {
      return category + ":" + id;
   }

   public static boolean isHidden(String category, String id) {
      return HIDDEN.contains(key(category, id));
   }

   public static boolean toggle(String category, String id) {
      String k = key(category, id);
      if (HIDDEN.remove(k)) {
         return false;
      } else {
         HIDDEN.add(k);
         return true;
      }
   }

   public static PlayerCosmetics filter(PlayerCosmetics src) {
      if (src != null && !HIDDEN.isEmpty()) {
         CapeCosmetic cape = src.cape();
         if (cape != null && isHidden("cape", cape.id())) {
            cape = null;
         }

         return new PlayerCosmetics(keep(src.hats(), "hats", (m) -> m.id()), keep(src.face(), "face", (m) -> m.id()), keep(src.arm(), "arm", (m) -> m.id()), keep(src.boots(), "boots", (m) -> m.id()), keep(src.back(), "back", (m) -> m.id()), keep(src.shields(), "shields", (s) -> s.id()), keep(src.wings(), "wings", (w) -> w.id()), cape, keep(src.pets(), "pets", (p) -> p.id()), keep(src.auras(), "auras", (a) -> a.id()), keep(src.emotes(), "emotes", (e) -> e.id()));
      } else {
         return src;
      }
   }

   private static <T> List<T> keep(List<T> list, String category, IdOf<T> idOf) {
      Predicate<T> visible = (t) -> !isHidden(category, idOf.id(t));
      return list.stream().filter(visible).toList();
   }

   @Environment(EnvType.CLIENT)
   private interface IdOf<T> {
      String id(T var1);
   }
}
