package net.tgclient.hud.network;

import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.client.TgClientCoreClient;

@Environment(EnvType.CLIENT)
public final class TgClientUserCache {
   private static final TgClientUserCache INSTANCE = new TgClientUserCache();

   private TgClientUserCache() {
   }

   public static TgClientUserCache getInstance() {
      return INSTANCE;
   }

   public boolean isTgClientUser(String username) {
      return TgClientCoreClient.isActiveName(username);
   }

   public boolean isTgClientUser(UUID uuid, String username) {
      return TgClientCoreClient.isActive(uuid, username);
   }

   public void pingServer(String username) {
   }

   public void onDisconnect() {
   }
}
