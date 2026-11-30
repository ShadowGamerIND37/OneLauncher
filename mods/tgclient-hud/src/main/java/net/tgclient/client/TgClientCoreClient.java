package net.tgclient.client;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.UUID;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.tgclient.client.emote.EmoteManager;
import net.tgclient.client.gui.CosmeticsScreen;
import net.tgclient.client.render.CosmeticTextures;
import net.tgclient.core.account.SocialNotifications;
import net.tgclient.core.cache.PlayerCosmeticCache;
import net.tgclient.core.data.EmoteCosmetic;
import net.tgclient.core.data.PlayerCosmetics;
import net.tgclient.core.equip.LocalCosmetics;
import net.tgclient.core.presence.PresenceTracker;
import net.tgclient.core.provider.HttpProvider;
import net.tgclient.core.session.HudSession;
import net.tgclient.hud.core.GameplayInput;
import net.tgclient.hud.modules.impl.player.CosmeticsModule;
import net.minecraft.class_310;
import net.minecraft.class_642;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Environment(EnvType.CLIENT)
public final class TgClientCoreClient implements ClientModInitializer {
   public static final String MOD_ID = "tgclientcore";
   public static final Logger LOGGER = LoggerFactory.getLogger("tgclientcore");
   // No remote backend by default: the mod runs fully local (no network calls).
   // A self-hosted backend is opt-in via -Dtgclient.backend.url=... or
   // config/tgclientcore/backend_url.txt in the game directory.
   private static final String DEFAULT_BACKEND_URL = "";
   private static final int EMOTE_KEY = 71;
   private static HttpProvider provider;
   private static PlayerCosmeticCache cache;
   private static LocalCosmetics localEquip;
   private static PresenceTracker presence;
   private static HudSession hudSession;
   private static boolean cosmeticsWereEnabled;
   private static final PlayerCosmetics EMPTY_COSMETICS = PlayerCosmetics.emptyInstance();
   private static boolean emoteKeyWasDown;
   private static final ThreadLocal<Boolean> COSMETIC_PREVIEW_RENDER = ThreadLocal.withInitial(() -> false);

   public static boolean isCosmeticsEnabled() {
      return CosmeticsModule.isCosmeticsEnabled();
   }

   private static boolean shouldRunCosmetics() {
      class_310 client = class_310.method_1551();
      return isCosmeticsEnabled() && (client.field_1687 != null || client.field_1755 instanceof CosmeticsScreen);
   }

   public static String storefrontApiBaseUrl() {
      if (hudSession == null || hudSession.apiBaseUrl() == null || hudSession.apiBaseUrl().isBlank()) {
         return null;
      } else {
         return hudSession.apiBaseUrl();
      }
   }

   private static String resolveBackendUrl(Path modConfigDir) {
      String property = System.getProperty("tgclient.backend.url");
      if (property != null && !property.isBlank()) {
         return property.trim();
      } else {
         Path file = modConfigDir.resolve("backend_url.txt");
         if (Files.isRegularFile(file, new LinkOption[0])) {
            try {
               String url = Files.readString(file).trim();
               if (!url.isBlank()) {
                  return url;
               }
            } catch (IOException e) {
               LOGGER.warn("Failed to read backend URL from {}", file, e);
            }
         }

         return "";
      }
   }

   public static boolean isBackendEnabled() {
      return hudSession != null && hudSession.apiBaseUrl() != null && !hudSession.apiBaseUrl().isBlank();
   }

   public static PlayerCosmeticCache cache() {
      updateCosmeticsRuntime();
      return cache;
   }

   public static LocalCosmetics localEquip() {
      updateCosmeticsRuntime();
      return localEquip;
   }

   public static PlayerCosmetics localCosmeticsForRender() {
      if (isCosmeticsEnabled() && localEquip != null) {
         return Boolean.TRUE.equals(COSMETIC_PREVIEW_RENDER.get()) ? localEquip.forPreview() : localEquip.forRender();
      } else {
         return EMPTY_COSMETICS;
      }
   }

   public static void beginCosmeticPreviewRender() {
      COSMETIC_PREVIEW_RENDER.set(true);
   }

   public static boolean isCosmeticPreviewRendering() {
      return isCosmeticsEnabled() && Boolean.TRUE.equals(COSMETIC_PREVIEW_RENDER.get());
   }

   private static void clearCosmeticRendering() {
      CosmeticTextures.clear();
      EmoteManager.clear();
      COSMETIC_PREVIEW_RENDER.remove();
      emoteKeyWasDown = false;
   }

   public static void endCosmeticPreviewRender() {
      COSMETIC_PREVIEW_RENDER.remove();
   }

   public static PresenceTracker presence() {
      return presence;
   }

   public static boolean canEquipOwn() {
      return isCosmeticsEnabled() && hudSession != null && hudSession.canEquipOwn();
   }

   public static void replaceAccountSession(HudSession replacement) {
      class_310 client = class_310.method_1551();
      if (client.method_18854() && client.field_1687 == null && replacement.matchesAccount(client.method_1548().method_44717())) {
         hudSession.clear();
         cache.close();
         localEquip.close();
         presence.close();
         provider.close();
         clearCosmeticRendering();
         hudSession = replacement;
         Path assets = FabricLoader.getInstance().getConfigDir().resolve("tgclientcore").resolve("asset-cache");
         cosmeticsWereEnabled = shouldRunCosmetics();
         provider = new HttpProvider(replacement.apiBaseUrl(), assets, replacement, cosmeticsWereEnabled);
         cache = new PlayerCosmeticCache(provider);
         localEquip = new LocalCosmetics(provider, cosmeticsWereEnabled);
         presence = new PresenceTracker(provider);
         cache.get(client.method_1548().method_44717(), client.method_1548().method_1676());
         if (cosmeticsWereEnabled) {
            cache.owned(client.method_1548().method_44717());
         }

      } else {
         throw new IllegalStateException("HUD account replacement requires the selected disconnected identity");
      }
   }

   public static boolean usesAccountSession(HudSession expected) {
      return hudSession == expected;
   }

   public static boolean canRenderOwnAppearance() {
      return hudSession != null && hudSession.authenticated();
   }

   public static boolean isActiveName(String name) {
      if (cache != null && cache.isActiveName(name)) {
         return true;
      } else if (!isBackendEnabled()) {
         // Local mode (no backend): the local player runs this mod, so their
         // tab-list / nametag badge always shows even without a backend.
         class_310 client = class_310.method_1551();
         return client != null && client.field_1724 != null && name != null && name.equalsIgnoreCase(client.field_1724.method_5477().getString());
      } else {
         return false;
      }
   }

   public static boolean isActive(UUID uuid, String name) {
      if (cache != null && uuid != null) {
         cache.observeMetadata(uuid, name);
         if (cache.isActive(uuid)) {
            return true;
         }
      }

      if (!isBackendEnabled()) {
         // Local mode (no backend): the local player runs this mod, so their
         // tab-list / nametag badge always shows even without a backend.
         class_310 client = class_310.method_1551();
         return client != null && client.field_1724 != null && uuid != null && uuid.equals(client.field_1724.method_5667());
      } else {
         return false;
      }
   }

   public static PlayerCosmeticCache.AppearanceUrls appearance(String name) {
      return cache == null ? PlayerCosmeticCache.AppearanceUrls.empty() : cache.appearance(name);
   }

   public static PlayerCosmeticCache.AppearanceUrls appearance(UUID uuid, String name) {
      if (cache != null && uuid != null) {
         cache.observeMetadata(uuid, name);
         return cache.appearance(uuid);
      } else {
         return PlayerCosmeticCache.AppearanceUrls.empty();
      }
   }

   private static void updateCosmeticsRuntime() {
      if (provider != null && class_310.method_1551().method_18854()) {
         boolean enabled = shouldRunCosmetics();
         if (enabled != cosmeticsWereEnabled) {
            cosmeticsWereEnabled = enabled;
            provider.setCosmeticsEnabled(enabled);
            cache.invalidateCosmetics();
            localEquip.close();
            localEquip = new LocalCosmetics(provider, enabled);
            clearCosmeticRendering();
         }
      }
   }

   public void onInitializeClient() {
      SocialNotifications.start();
      Path modConfigDir = FabricLoader.getInstance().getConfigDir().resolve("tgclientcore");
      String configuredBackendUrl = resolveBackendUrl(modConfigDir);
      hudSession = HudSession.open(FabricLoader.getInstance().getGameDir(), configuredBackendUrl);
      String backendUrl = hudSession.apiBaseUrl();
      provider = new HttpProvider(backendUrl, modConfigDir.resolve("asset-cache"), hudSession, false);
      cache = new PlayerCosmeticCache(provider);
      localEquip = new LocalCosmetics(provider, false);
      presence = new PresenceTracker(provider);
      ClientLifecycleEvents.CLIENT_STOPPING.register((ClientLifecycleEvents.ClientStopping)(client) -> {
         cache.close();
         localEquip.close();
         presence.close();
         provider.close();
         clearCosmeticRendering();
      });
      ClientPlayConnectionEvents.DISCONNECT.register((ClientPlayConnectionEvents.Disconnect)(handler, client) -> {
         provider.setCosmeticsEnabled(false);
         cosmeticsWereEnabled = false;
         cache.setWatching(false);
         cache.invalidateAll();
         localEquip.close();
         localEquip = new LocalCosmetics(provider, false);
         clearCosmeticRendering();
      });
      ClientTickEvents.END_CLIENT_TICK.register((ClientTickEvents.EndTick)(client) -> {
         updateCosmeticsRuntime();
         cache.setWatching(client.field_1687 != null && client.method_1569());
         if (client.field_1724 == null) {
            presence.tick((UUID)null, (String)null, false, (String)null);
         } else {
            class_642 server = client.method_1558();
            presence.tick(client.field_1724.method_5667(), client.method_1548().method_1676(), client.method_1548().method_44717().version() == 4, server != null ? server.field_3761 : null);
            if (isCosmeticsEnabled() && (!hudSession.canEquipOwn() || !cache.isActive(client.field_1724.method_5667()))) {
               localEquip.resetForGuest();
            }
         }

         if (!isCosmeticsEnabled()) {
            emoteKeyWasDown = false;
         } else {
            EmoteManager.tick();
            CosmeticTextures.tick();
            boolean down = GameplayInput.isKeyDown(71);
            if (down && !emoteKeyWasDown && client.field_1724 != null && client.field_1729.method_1613()) {
               UUID self = client.field_1724.method_5667();
               PlayerCosmetics cosmetics = (PlayerCosmetics)cache.get(self, client.field_1724.method_5477().getString()).orElse(null);
               if (cosmetics != null && !cosmetics.emotes().isEmpty()) {
                  EmoteCosmetic emote = (EmoteCosmetic)cosmetics.emotes().get(0);
                  EmoteManager.start(self, emote.id(), emote.animationJson());
               }
            }

            emoteKeyWasDown = down;
         }
      });
      LOGGER.info("TgClientCore initialised for 1.21.11 — cosmetics served from backend {}", backendUrl);
   }
}
