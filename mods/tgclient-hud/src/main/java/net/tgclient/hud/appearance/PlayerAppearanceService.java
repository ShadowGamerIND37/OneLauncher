package net.tgclient.hud.appearance;

import java.nio.file.Path;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import net.tgclient.client.TgClientCoreClient;
import net.tgclient.core.cache.PlayerCosmeticCache;
import net.tgclient.hud.network.TgClientUserCache;
import net.minecraft.class_10538;
import net.minecraft.class_12079;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_7920;
import net.minecraft.class_8685;

@Environment(EnvType.CLIENT)
public final class PlayerAppearanceService {
   private static final PlayerAppearanceService INSTANCE = new PlayerAppearanceService();
   private final PlayerAppearanceCache<class_12079.class_12081> cache;

   public static PlayerAppearanceService getInstance() {
      return INSTANCE;
   }

   private PlayerAppearanceService() {
      Path cacheDirectory = FabricLoader.getInstance().getGameDir().resolve("tgclient-appearance-cache");
      this.cache = new PlayerAppearanceCache<class_12079.class_12081>(cacheDirectory, (uuid, username) -> TgClientUserCache.getInstance().isTgClientUser(uuid, username), this::registerTexture, (uuid, username) -> {
         PlayerCosmeticCache.AppearanceUrls urls = TgClientCoreClient.appearance(uuid, username);
         return new PlayerAppearanceCache.AppearanceRefs(urls.skinUrl(), urls.capeUrl(), urls.revision());
      }, this::releaseTexture);
   }

   public class_8685 resolve(class_8685 mojang, UUID uuid, String exactUsername) {
      PlayerAppearanceCache.Appearance<class_12079.class_12081> appearance = this.cache.resolve(uuid, exactUsername);
      if (appearance.skin() == null && appearance.cape() == null) {
         return mojang;
      } else {
         class_12079.class_12081 skin = appearance.skin() != null ? (class_12079.class_12081)appearance.skin() : mojang.comp_1626();
         class_12079.class_12081 cape = appearance.cape() != null ? (class_12079.class_12081)appearance.cape() : mojang.comp_1627();
         class_12079.class_12081 elytra = appearance.cape() != null ? (class_12079.class_12081)appearance.cape() : mojang.comp_1628();
         class_7920 model = appearance.skin() == null ? mojang.comp_1629() : (appearance.slim() ? class_7920.field_41122 : class_7920.field_41123);
         return new class_8685(skin, cape, elytra, model, mojang.comp_1630());
      }
   }

   public void setEnabled(boolean enabled) {
      this.cache.setEnabled(enabled);
   }

   private CompletableFuture<class_12079.class_12081> registerTexture(PlayerAppearanceCache.TextureKind kind, String cacheKey, Path file, String sourceUrl) {
      class_310 minecraft = class_310.method_1551();
      String var10001 = kind.name().toLowerCase(Locale.ROOT);
      class_2960 id = class_2960.method_60655("tgclient-hud", "appearance/" + var10001 + "/" + cacheKey);
      class_10538 downloader = new class_10538(minecraft.method_1487(), minecraft.method_1531(), minecraft);
      return downloader.method_65861(id, file, sourceUrl, kind == PlayerAppearanceCache.TextureKind.SKIN);
   }

   private void releaseTexture(PlayerAppearanceCache.TextureKind kind, String cacheKey) {
      class_310 minecraft = class_310.method_1551();
      String var10001 = kind.name().toLowerCase(Locale.ROOT);
      class_2960 id = class_2960.method_60655("tgclient-hud", "appearance/" + var10001 + "/" + cacheKey);
      minecraft.execute(() -> minecraft.method_1531().method_4615(id));
   }
}
