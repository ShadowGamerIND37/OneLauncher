package net.tgclient.hud;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.tgclient.client.TgClientCoreClient;
import net.tgclient.hud.core.KeybindManager;
import net.tgclient.hud.core.ModuleManager;
import net.tgclient.hud.network.TgClientUserCache;
import net.tgclient.hud.render.BlockOverlayRenderer;
import net.tgclient.hud.render.RenderManager;
import net.tgclient.hud.render.SaturationOverlay;
import net.tgclient.hud.render.WaypointWorldRenderer;
import net.tgclient.hud.render.WorldHealthBarRenderer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Environment(EnvType.CLIENT)
public class TgClientHUDClient implements ClientModInitializer {
   public static final Logger LOGGER = LoggerFactory.getLogger("TgClientHUD");
   public static final String MOD_ID = "tgclient-hud";
   public static final String MC_VERSION = "1.21.11";
   public static final String RELEASE_ID = "a4a3d8df";
   public static final String VERSION_LABEL = "TgClient HUD 1.0.72 | MC 1.21.11 | a4a3d8df";
   private static TgClientHUDClient instance;
   private ModuleManager moduleManager;
   private KeybindManager keybindManager;
   private RenderManager renderManager;

   public static String getModVersion() {
      return (String)FabricLoader.getInstance().getModContainer("tgclient-hud").map((container) -> container.getMetadata().getVersion().getFriendlyString()).orElse("1.0.0");
   }

   public void onInitializeClient() {
      instance = this;
      LOGGER.info("TgClientHUD initializing...");
      this.moduleManager = new ModuleManager();
      this.keybindManager = new KeybindManager();
      this.renderManager = new RenderManager();
      (new TgClientCoreClient()).onInitializeClient();
      this.keybindManager.init();
      this.renderManager.init();
      SaturationOverlay.initializeTooltips();
      this.moduleManager.registerModules();
      ClientTickEvents.END_CLIENT_TICK.register((ClientTickEvents.EndTick)(client) -> {
         if (client.field_1724 != null) {
            this.moduleManager.onTick();
         }

      });
      WorldRenderEvents.AFTER_ENTITIES.register(WorldHealthBarRenderer::onAfterEntities);
      WorldRenderEvents.AFTER_ENTITIES.register(BlockOverlayRenderer::onAfterEntities);
      WorldRenderEvents.BEFORE_ENTITIES.register(WaypointWorldRenderer::onBeforeEntities);
      TgClientUserCache.getInstance();
      ClientPlayConnectionEvents.JOIN.register((ClientPlayConnectionEvents.Join)(handler, sender, client) -> {
         if (client.field_1724 != null) {
            String localUsername = client.field_1724.method_7334().name();
            TgClientUserCache cache = TgClientUserCache.getInstance();
            cache.pingServer(localUsername);
         }
      });
      ClientPlayConnectionEvents.DISCONNECT.register((ClientPlayConnectionEvents.Disconnect)(_handler, _client) -> TgClientUserCache.getInstance().onDisconnect());
      LOGGER.info("TgClientHUD initialized!");
   }

   public static TgClientHUDClient getInstance() {
      return instance;
   }

   public ModuleManager getModuleManager() {
      return this.moduleManager;
   }

   public RenderManager getRenderManager() {
      return this.renderManager;
   }
}
