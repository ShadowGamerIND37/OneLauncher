package net.tgclient.hud.render;

import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.tgclient.hud.core.ModuleManager;
import net.tgclient.hud.input.FoodPreview;
import net.tgclient.hud.layout.FoodIcons;
import net.tgclient.hud.mixin.client.FoodDataAccessor;
import net.tgclient.hud.modules.impl.hud.SaturationHUD;
import net.minecraft.class_1132;
import net.minecraft.class_11719;
import net.minecraft.class_1702;
import net.minecraft.class_1928;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3222;
import net.minecraft.class_332;
import net.minecraft.class_4174;
import net.minecraft.class_9334;

@Environment(EnvType.CLIENT)
public final class SaturationOverlay {
   private static final class_310 MC = class_310.method_1551();
   private static final boolean APPLESKIN = FabricLoader.getInstance().isModLoaded("appleskin");
   private static volatile Snapshot snapshot;
   private static final AtomicBoolean pending = new AtomicBoolean();

   private SaturationOverlay() {
   }

   public static void tick() {
      class_1132 server = MC.method_1576();
      if (server != null && MC.field_1724 != null) {
         if (pending.compareAndSet(false, true)) {
            UUID id = MC.field_1724.method_5667();
            server.execute(() -> {
               try {
                  class_3222 player = server.method_3760().method_14602(id);
                  if (player != null) {
                     class_1702 food = player.method_7344();
                     snapshot = new Snapshot(server, id, food.method_7586(), food.method_7589(), ((FoodDataAccessor)food).tgclient$exhaustion(), (Boolean)player.method_51469().method_64395().method_76185(class_1928.field_19395));
                  }
               } finally {
                  pending.set(false);
               }

            });
         }
      } else {
         snapshot = null;
      }
   }

   private static Snapshot authoritative() {
      Snapshot value = snapshot;
      return value != null && MC.field_1724 != null && value.server == MC.method_1576() && value.player.equals(MC.field_1724.method_5667()) ? value : null;
   }

   public static boolean exact() {
      return authoritative() != null;
   }

   public static float saturation() {
      Snapshot value = authoritative();
      return value == null ? MC.field_1724.method_7344().method_7589() : value.saturation;
   }

   private static SaturationHUD module() {
      ModuleManager manager = ModuleManager.getInstance();
      return manager == null ? null : (SaturationHUD)manager.getModule(SaturationHUD.class);
   }

   private static class_4174 food() {
      if (MC.field_1724 == null) {
         return null;
      } else {
         class_4174 main = (class_4174)MC.field_1724.method_6047().method_58694(class_9334.field_50075);
         class_4174 value = main == null ? (class_4174)MC.field_1724.method_6079().method_58694(class_9334.field_50075) : main;
         return value == null || !MC.field_1724.method_7344().method_7587() && !value.comp_2493() ? null : value;
      }
   }

   public static void hunger(class_332 graphics, int y, int right) {
      SaturationHUD module = module();
      if (!APPLESKIN && module != null && module.overlay() && MC.field_1724 != null) {
         int hunger = MC.field_1724.method_7344().method_7586();
         float saturation = saturation();
         if (module.saturationOverlay() && exact()) {
            marks(graphics, right, y, 0.0F, saturation, -14515, true);
         }

         class_4174 food = food();
         if (module.foodPreview() && food != null) {
            marks(graphics, right, y, (float)hunger, (float)Math.min(20, hunger + food.comp_2491()), -1711276033, false);
            if (exact()) {
               marks(graphics, right, y, saturation, FoodPreview.saturationAfter(hunger, saturation, food.comp_2491(), food.comp_2492()), -1713978575, true);
            }
         }

         Snapshot value = authoritative();
         if (module.exhaustionIndicator() && value != null) {
            graphics.method_25294(right - 81, y + 10, right, y + 12, -2010897372);
            graphics.method_25294(right - 81, y + 10, right - 81 + Math.round(81.0F * Math.min(1.0F, value.exhaustion / 4.0F)), y + 12, -2004977599);
         }

      }
   }

   private static void marks(class_332 graphics, int right, int y, float from, float to, int color, boolean outline) {
      for(int i = 0; i < 10; ++i) {
         FoodIcons.draw((px, py, shade) -> graphics.method_25294(px, py, px + 1, py + 1, shade), right - i * 8 - 9, y, false, outline, from - (float)(i * 2), to - (float)(i * 2), color >>> 24);
      }

   }

   public static void health(class_332 graphics, int x, int y, int rowHeight) {
      SaturationHUD module = module();
      Snapshot value = authoritative();
      class_4174 food = food();
      if (!APPLESKIN && module != null && module.overlay() && module.healthPreview() && value != null && food != null) {
         float health = MC.field_1724.method_6032();
         float restored = FoodPreview.healthAfterEating(value.hunger, value.saturation, value.exhaustion, food.comp_2491(), food.comp_2492(), MC.field_1724.method_6063() - health, value.regen, false);

         for(int heart = 0; (double)heart < Math.ceil((double)((health + restored) / 2.0F)); ++heart) {
            FoodIcons.draw((px, py, shade) -> graphics.method_25294(px, py, px + 1, py + 1, shade), x + heart % 10 * 8, y - heart / 10 * rowHeight, true, false, health - (float)(heart * 2), health + restored - (float)(heart * 2), 128);
         }

      }
   }

   public static void debug(class_332 graphics) {
      SaturationHUD module = module();
      if (module != null && module.isEnabled() && module.debugInformation() && MC.field_1724 != null) {
         Snapshot value = authoritative();
         String text = value == null ? String.format(Locale.ROOT, "Hunger: %d | Saturation: ~%.1f | Exhaustion: unavailable (server support required)", MC.field_1724.method_7344().method_7586(), saturation()) : String.format(Locale.ROOT, "Hunger: %d | Saturation: %.1f | Exhaustion: %.2f (integrated server)", value.hunger, value.saturation, value.exhaustion);
         graphics.method_51433(MC.field_1772, text, 2, graphics.method_51443() - 12, -1, true);
      }
   }

   public static void initializeTooltips() {
      ItemTooltipCallback.EVENT.register((ItemTooltipCallback)(stack, context, type, lines) -> {
         SaturationHUD module = module();
         class_4174 food = (class_4174)stack.method_58694(class_9334.field_50075);
         if (!APPLESKIN && module != null && module.isEnabled() && module.foodTooltips() && food != null) {
            class_2583 style = class_2583.field_24360.method_27704(new class_11719.class_11721(class_2960.method_60655("tgclient-hud", "food")));
            lines.add(1, class_2561.method_43470(icons((float)food.comp_2491(), '\ue000', '\ue001')).method_27696(style));
            lines.add(2, class_2561.method_43470(icons(food.comp_2492(), '\ue002', '\ue003')).method_27696(style));
         }
      });
   }

   private static String icons(float value, char full, char half) {
      StringBuilder text = new StringBuilder();

      for(int i = 0; i < Math.min(20, (int)Math.ceil((double)(value / 2.0F))); ++i) {
         text.append(value - (float)(i * 2) >= 2.0F ? full : half);
      }

      return text.toString();
   }

   @Environment(EnvType.CLIENT)
   private static record Snapshot(Object server, UUID player, int hunger, float saturation, float exhaustion, boolean regen) {
   }
}
