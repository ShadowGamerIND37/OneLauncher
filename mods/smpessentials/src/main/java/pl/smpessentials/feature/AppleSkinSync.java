package pl.smpessentials.feature;

import java.text.DecimalFormat;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_11630;
import net.minecraft.class_11631;
import net.minecraft.class_11632;
import net.minecraft.class_1702;
import net.minecraft.class_1937;
import net.minecraft.class_2540;
import net.minecraft.class_2818;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_8710;
import net.minecraft.class_9139;
import pl.smpessentials.SMPEssentials;
import pl.smpessentials.mixin.FoodDataAccessor;
import pl.smpessentials.module.Modules;

public class AppleSkinSync {
   public static void register() {
      registerFoodStatsPayload();
      if (!FabricLoader.getInstance().isModLoaded("appleskin")) {
         PayloadTypeRegistry.playS2C().register(AppleSkinSync.Exhaustion.TYPE, AppleSkinSync.Exhaustion.CODEC);
         PayloadTypeRegistry.playS2C().register(AppleSkinSync.Saturation.TYPE, AppleSkinSync.Saturation.CODEC);
         PayloadTypeRegistry.playS2C().register(AppleSkinSync.NaturalRegeneration.TYPE, AppleSkinSync.NaturalRegeneration.CODEC);
         ClientPlayNetworking.registerGlobalReceiver(AppleSkinSync.Exhaustion.TYPE, (payload, context) -> context.client().execute(() -> {
               if (context.client().field_1724 != null) {
                  ((FoodDataAccessor)context.client().field_1724.method_7344()).smpe$setExhaustionLevel(payload.exhaustion());
               }

            }));
         ClientPlayNetworking.registerGlobalReceiver(AppleSkinSync.Saturation.TYPE, (payload, context) -> context.client().execute(() -> {
               if (context.client().field_1724 != null) {
                  context.client().field_1724.method_7344().method_7581(payload.saturation());
               }

            }));
         ClientPlayNetworking.registerGlobalReceiver(AppleSkinSync.NaturalRegeneration.TYPE, (payload, context) -> AppleSkin.naturalRegeneration = payload.enabled());
      }
   }

   public static record Exhaustion(float exhaustion) implements class_8710 {
      public static final class_8710.class_9154<Exhaustion> TYPE = new class_8710.class_9154(class_2960.method_60655("appleskin", "exhaustion"));
      public static final class_9139<class_2540, Exhaustion> CODEC = class_9139.method_56437((buf, payload) -> buf.method_52941(payload.exhaustion()), (buf) -> new Exhaustion(buf.readFloat()));

      public class_8710.class_9154<? extends class_8710> method_56479() {
         return TYPE;
      }
   }

   public static record Saturation(float saturation) implements class_8710 {
      public static final class_8710.class_9154<Saturation> TYPE = new class_8710.class_9154(class_2960.method_60655("appleskin", "saturation"));
      public static final class_9139<class_2540, Saturation> CODEC = class_9139.method_56437((buf, payload) -> buf.method_52941(payload.saturation()), (buf) -> new Saturation(buf.readFloat()));

      public class_8710.class_9154<? extends class_8710> method_56479() {
         return TYPE;
      }
   }

   public static record NaturalRegeneration(boolean enabled) implements class_8710 {
      public static final class_8710.class_9154<NaturalRegeneration> TYPE = new class_8710.class_9154(class_2960.method_60655("appleskin", "natural_regeneration"));
      public static final class_9139<class_2540, NaturalRegeneration> CODEC = class_9139.method_56437((buf, payload) -> buf.method_52964(payload.enabled()), (buf) -> new NaturalRegeneration(buf.readBoolean()));

      public class_8710.class_9154<? extends class_8710> method_56479() {
         return TYPE;
      }
   }

   public static class FoodStatsEntry implements class_11632 {
      public void method_72751(class_11630 lines, class_1937 level, class_2818 clientChunk, class_2818 chunk) {
         class_310 minecraft = class_310.method_1551();
         if (level != null && minecraft.field_1724 != null && Modules.SATURATION.enabled) {
            class_1702 stats = minecraft.field_1724.method_7344();
            DecimalFormat saturationFormat = new DecimalFormat("#.##");
            DecimalFormat exhaustionFormat = new DecimalFormat("0.00");
            class_2960 var10001 = class_2960.method_60655("smpessentials", "food_stats");
            int var10002 = stats.method_7586();
            lines.method_72743(var10001, "hunger: " + var10002 + ", sat: " + saturationFormat.format((double)stats.method_7589()) + ", exh: " + exhaustionFormat.format((double)AppleSkin.exhaustion(minecraft.field_1724)) + "/" + saturationFormat.format((double)4.0F));
         }
      }
   }

   /**
    * PayloadTypeRegistry's id+codec registration helper is package-private upstream and
    * Fabric API is not part of the Minecraft jar the access widener applies to, so the
    * "food_stats" payload id is registered reflectively.
    */
   private static void registerFoodStatsPayload() {
      try {
         java.lang.reflect.Method register = class_11631.class.getDeclaredMethod(
            "method_72763", class_2960.class, class_11632.class);
         register.setAccessible(true);
         register.invoke(null, class_2960.method_60655("smpessentials", "food_stats"), new FoodStatsEntry());
      } catch (ReflectiveOperationException | RuntimeException error) {
         SMPEssentials.LOGGER.warn("Could not register the food stats payload", error);
      }
   }
}
