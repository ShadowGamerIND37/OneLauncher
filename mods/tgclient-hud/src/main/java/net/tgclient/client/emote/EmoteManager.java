package net.tgclient.client.emote;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.client.TgClientCoreClient;
import net.tgclient.core.data.EmoteCosmetic;
import net.tgclient.core.data.PlayerCosmetics;
import net.tgclient.core.emote.EmoteClip;
import net.tgclient.core.equip.CosmeticModelCache;
import org.jetbrains.annotations.Nullable;

@Environment(EnvType.CLIENT)
public final class EmoteManager {
   private static final Map<UUID, Active> ACTIVE = new ConcurrentHashMap();
   private static volatile CosmeticModelCache<EmoteClip> parsed = new CosmeticModelCache<EmoteClip>();
   private static final Map<UUID, Request> REQUESTED = new ConcurrentHashMap();

   private EmoteManager() {
   }

   public static void start(UUID player, String emoteId, String animationJson) {
      if (animationJson != null) {
         EmoteClip ready = clip(emoteId, animationJson);
         if (ready != null) {
            REQUESTED.remove(player);
            ACTIVE.put(player, new Active(ready));
         } else {
            ACTIVE.remove(player);
            REQUESTED.put(player, new Request(emoteId, animationJson));
         }

      }
   }

   public static void prepare(String emoteId, String animationJson) {
      if (animationJson != null) {
         clip(emoteId, animationJson);
      }

   }

   private static EmoteClip clip(String id, String json) {
      return parsed.get(id + "#" + json, () -> EmoteClip.parse(json));
   }

   public static void clear() {
      ACTIVE.clear();
      REQUESTED.clear();
      parsed = new CosmeticModelCache<EmoteClip>();
   }

   public static void tick() {
      PlayerCosmetics equipped = TgClientCoreClient.localCosmeticsForRender();
      if (equipped != null) {
         for(EmoteCosmetic emote : equipped.emotes()) {
            prepare(emote.id(), emote.animationJson());
         }
      }

      REQUESTED.entrySet().removeIf((entry) -> {
         Request request = (Request)entry.getValue();
         EmoteClip clip = clip(request.id, request.json);
         if (clip != null) {
            ACTIVE.put((UUID)entry.getKey(), new Active(clip));
            return true;
         } else {
            return ++request.waitTicks > 100;
         }
      });
      ACTIVE.entrySet().removeIf((entry) -> {
         Active active = (Active)entry.getValue();
         ++active.ticks;
         return active.ticks > active.clip.duration();
      });
   }

   public static @Nullable Active get(UUID player) {
      return (Active)ACTIVE.get(player);
   }

   @Environment(EnvType.CLIENT)
   public static final class Active {
      private final EmoteClip clip;
      private float ticks;

      private Active(EmoteClip clip) {
         this.clip = clip;
      }

      public Map<String, float[]> pose(float partialTick) {
         return this.clip.pose(this.ticks + partialTick);
      }
   }

   @Environment(EnvType.CLIENT)
   private static final class Request {
      final String id;
      final String json;
      int waitTicks;

      Request(String id, String json) {
         this.id = id;
         this.json = json;
      }
   }
}
