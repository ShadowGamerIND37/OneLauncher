package pl.smpessentials;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.TooltipComponentCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.class_11515;
import net.minecraft.class_2960;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_3611;
import net.minecraft.class_3612;
import net.minecraft.class_3675;
import net.minecraft.class_304.class_11900;
import net.minecraft.class_3675.class_307;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.smpessentials.feature.AppleSkin;
import pl.smpessentials.feature.AppleSkinSync;
import pl.smpessentials.feature.BindCommands;
import pl.smpessentials.feature.ChatTweaks;
import pl.smpessentials.feature.ClientKits;
import pl.smpessentials.feature.Combat;
import pl.smpessentials.feature.Commands;
import pl.smpessentials.feature.CrosshairAddons;
import pl.smpessentials.feature.DropConfirm;
import pl.smpessentials.feature.FoodTooltip;
import pl.smpessentials.feature.Freelook;
import pl.smpessentials.feature.HudRenderer;
import pl.smpessentials.feature.NoChatReports;
import pl.smpessentials.feature.PlayerHitboxes;
import pl.smpessentials.feature.ServerListButton;
import pl.smpessentials.feature.ShieldFixes;
import pl.smpessentials.feature.ShieldState;
import pl.smpessentials.feature.ShieldStatuses;
import pl.smpessentials.feature.ShulkerPreview;
import pl.smpessentials.feature.TextureTweaks;
import pl.smpessentials.feature.Zoom;
import pl.smpessentials.gui.EditorScreen;
import pl.smpessentials.module.Module;
import pl.smpessentials.module.Modules;

public class SMPEssentials implements ClientModInitializer {
   public static final String MOD_ID = "smpessentials";
   public static final Logger LOGGER = LoggerFactory.getLogger("SMP Essentials");
   public static class_304 openKey;
   public static class_304 zoomKey;
   public static class_304 freelookKey;
   public static class_304 elytraToggleKey;
   public static class_304 elytraLockKey;
   public static class_304 elytraAscendKey;
   public static class_304 elytraDescendKey;
   public static class_304 elytraGlideKey;
   public static class_304 shieldCycleKey;

   public void onInitializeClient() {
      Config.load();
      TextureTweaks.applied = TextureTweaks.snapshot();
      class_304.class_11900 category = class_11900.method_74698(class_2960.method_60655("smpessentials", "main"));
      openKey = key("open", 344, category);
      zoomKey = key("zoom", 67, category);
      freelookKey = key("freelook", 342, category);
      elytraToggleKey = key("elytra_toggle", 72, category);
      elytraLockKey = key("elytra_lock", class_3675.field_16237.method_1444(), category);
      elytraAscendKey = key("elytra_ascend", class_3675.field_16237.method_1444(), category);
      elytraDescendKey = key("elytra_descend", class_3675.field_16237.method_1444(), category);
      elytraGlideKey = key("elytra_glide", class_3675.field_16237.method_1444(), category);
      shieldCycleKey = key("shield_cycle", class_3675.field_16237.method_1444(), category);
      ClientPlayConnectionEvents.JOIN.register((ClientPlayConnectionEvents.Join)(handler, sender, client) -> NoChatReports.onJoin());
      ClientPlayConnectionEvents.DISCONNECT.register((ClientPlayConnectionEvents.Disconnect)(handler, client) -> {
         NoChatReports.reset();
         ShieldState.clear();
      });
      BlockRenderLayerMap.putFluids(class_11515.field_60926, new class_3611[]{class_3612.field_15908, class_3612.field_15907});
      HudElementRegistry.addLast(class_2960.method_60655("smpessentials", "hud"), new HudRenderer());
      ClientTickEvents.END_CLIENT_TICK.register(SMPEssentials::tick);
      ScreenEvents.AFTER_INIT.register(ServerListButton::afterInit);
      ItemTooltipCallback.EVENT.register(FoodTooltip::onTooltip);
      ItemTooltipCallback.EVENT.register(ShulkerPreview::onTooltip);
      TooltipComponentCallback.EVENT.register((TooltipComponentCallback)(data) -> {
         ShulkerPreview.Client var10000;
         if (data instanceof ShulkerPreview.Data preview) {
            var10000 = new ShulkerPreview.Client(preview);
         } else {
            var10000 = null;
         }

         return var10000;
      });
      Commands.register();
      ClientReceiveMessageEvents.MODIFY_GAME.register((ClientReceiveMessageEvents.ModifyGame)(message, overlay) -> overlay ? message : ChatTweaks.withHeadFromText(message));
      AppleSkinSync.register();
      ClientLifecycleEvents.CLIENT_STOPPING.register((ClientLifecycleEvents.ClientStopping)(minecraft) -> Config.save());
   }

   public static class_304 key(String name, int code, class_304.class_11900 category) {
      return KeyBindingHelper.registerKeyBinding(new class_304("key.smpessentials." + name, class_307.field_1668, code, category));
   }

   public static void tick(class_310 minecraft) {
      while(openKey.method_1436()) {
         if (Compat.screen() == null) {
            minecraft.method_29970(new EditorScreen());
         }
      }

      for(Module module : Modules.ALL) {
         if (module.enabled) {
            module.tick(minecraft);
         }
      }

      Combat.tick();
      CrosshairAddons.tick();
      Freelook.tick(minecraft);
      Zoom.tick();
      PlayerHitboxes.tick(minecraft);
      DropConfirm.tick(minecraft);
      ClientKits.tick(minecraft);
      BindCommands.tick(minecraft);
      ShieldState.tick(minecraft);
      ShieldFixes.tick(minecraft);
      ShieldStatuses.tick(minecraft);
      AppleSkin.tick(minecraft);
   }
}
