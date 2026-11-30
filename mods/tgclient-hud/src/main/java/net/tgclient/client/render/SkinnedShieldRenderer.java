package net.tgclient.client.render;

import java.util.Map;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.core.model.BonePose;
import net.minecraft.class_10509;
import net.minecraft.class_10515;
import net.minecraft.class_11659;
import net.minecraft.class_11683;
import net.minecraft.class_12249;
import net.minecraft.class_1799;
import net.minecraft.class_2960;
import net.minecraft.class_3902;
import net.minecraft.class_4587;
import net.minecraft.class_600;
import net.minecraft.class_811;
import net.minecraft.class_9323;
import org.joml.Vector3fc;

@Environment(EnvType.CLIENT)
public final class SkinnedShieldRenderer implements class_10515<class_9323> {
   private static final CosmeticRendererCache<ShieldSkins.Skin, SkinnedShieldRenderer> CACHE = new CosmeticRendererCache<ShieldSkins.Skin, SkinnedShieldRenderer>(256);
   private static final int MS_PER_TICK = 50;
   private final class_10509 delegate;
   private final class_600 vanillaModel;
   private final ShieldSkins.Skin skin;

   static void retire(class_2960 texture) {
      CACHE.retire((skin) -> skin.texture().equals(texture));
   }

   static void clear() {
      CACHE.clear();
   }

   private SkinnedShieldRenderer(class_10509 delegate, class_600 vanillaModel, ShieldSkins.Skin skin) {
      this.delegate = delegate;
      this.vanillaModel = vanillaModel;
      this.skin = skin;
   }

   public static SkinnedShieldRenderer of(class_10509 delegate, class_600 vanillaModel, ShieldSkins.Skin skin) {
      SkinnedShieldRenderer cached = CACHE.get(skin);
      if (cached != null && cached.delegate == delegate) {
         return cached;
      } else {
         SkinnedShieldRenderer fresh = new SkinnedShieldRenderer(delegate, vanillaModel, skin);
         CACHE.put(skin, fresh);
         return fresh;
      }
   }

   private static float loopedTick(float durationTicks) {
      long periodMs = (long)(durationTicks * 50.0F);
      return periodMs <= 0L ? 0.0F : (float)(System.nanoTime() / 1000000L % periodMs) / 50.0F;
   }

   @Override
   public void method_65694(class_9323 data, class_811 displayContext, class_4587 poseStack, class_11659 collector, int light, int overlay, boolean hasFoil, int outlineColor) {
      CosmeticModel model = this.skin.model();
      if (model == null) {
         poseStack.method_22903();
         poseStack.method_22905(1.0F, -1.0F, -1.0F);
         collector.method_73489(this.vanillaModel, class_3902.field_17274, poseStack, class_12249.method_75990(this.skin.texture()), light, overlay, outlineColor, (class_11683.class_11792)null);
         poseStack.method_22909();
      } else {
         Map<String, BonePose> groupPose = this.skin.clip() == null ? null : BonePose.ofDegrees(this.skin.clip().pose(loopedTick(this.skin.clip().duration())));
         collector.method_73483(poseStack, class_12249.method_76000(this.skin.texture()), (pose, vertexConsumer) -> model.render(pose, vertexConsumer, light, groupPose));
      }
   }

   @Override
   public class_9323 method_65695(class_1799 stack) {
      return class_9323.field_49584;
   }

   public void method_72175(Consumer<Vector3fc> consumer) {
      this.delegate.method_72175(consumer);
   }

   public class_9323 extractArgument(class_1799 stack) {
      return this.delegate.method_65706(stack);
   }
}
