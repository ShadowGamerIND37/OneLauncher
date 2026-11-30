package net.tgclient.hud.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.tgclient.hud.accessor.EntityRenderStateAccessor;
import net.tgclient.hud.core.ModuleManager;
import net.tgclient.hud.modules.impl.render.DamageIndicator;
import net.minecraft.class_10017;
import net.minecraft.class_11658;
import net.minecraft.class_12075;
import net.minecraft.class_12249;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_327.class_6415;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class WorldHealthBarRenderer {
   private static final float BORDER_SIZE = 0.015F;
   private static final float HEIGHT_OFFSET = 0.3F;
   private static final float TEXT_SCALE = 0.006F;

   public static void onAfterEntities(WorldRenderContext context) {
      ModuleManager mm = ModuleManager.getInstance();
      if (mm != null) {
         DamageIndicator module = (DamageIndicator)mm.getModule(DamageIndicator.class);
         if (module != null && module.isEnabled()) {
            if (module.isWorldMode()) {
               class_4587 poseStack = context.matrices();
               class_4597 consumers = context.consumers();
               class_11658 worldState = context.worldState();
               if (poseStack != null && consumers != null && worldState != null) {
                  class_12075 cameraState = worldState.field_63082;
                  class_243 cameraPos = cameraState.field_63078;
                  class_310 mc = class_310.method_1551();
                  class_327 font = mc.field_1772;

                  for(class_10017 entityState : worldState.field_61735) {
                     if (entityState instanceof EntityRenderStateAccessor) {
                        EntityRenderStateAccessor accessor = (EntityRenderStateAccessor)entityState;
                        class_1297 var14 = accessor.tgclient$getEntity();
                        if (var14 instanceof class_1309) {
                           class_1309 living = (class_1309)var14;
                           if (living != mc.field_1724 && !living.method_29504()) {
                              float health = living.method_6032();
                              float maxHealth = living.method_6063();
                              if (!(maxHealth <= 0.0F)) {
                                 double barY = entityState.field_53326 + (double)entityState.field_53330 + (double)0.3F;
                                 renderHealthBar(poseStack, consumers, cameraState, cameraPos, font, entityState.field_53325, barY, entityState.field_53327, living, health, maxHealth, module);
                              }
                           }
                        }
                     }
                  }

               }
            }
         }
      }
   }

   private static void renderHealthBar(class_4587 poseStack, class_4597 consumers, class_12075 cameraState, class_243 cameraPos, class_327 font, double worldX, double worldY, double worldZ, class_1309 entity, float health, float maxHealth, DamageIndicator module) {
      poseStack.method_22903();
      poseStack.method_22904(worldX - cameraPos.field_1352, worldY - cameraPos.field_1351, worldZ - cameraPos.field_1350);
      poseStack.method_22907(cameraState.field_63081);
      float barWidth = module.getWorldBarWidth();
      float barHeight = module.getWorldBarHeight();
      float halfWidth = barWidth / 2.0F;
      float healthPercent = Math.max(0.0F, Math.min(1.0F, health / maxHealth));
      int healthColor = module.getHealthColor(healthPercent);
      Matrix4f matrix = poseStack.method_23760().method_23761();
      class_4588 buffer = consumers.method_73477(class_12249.method_76023());
      float filledWidth = barWidth * healthPercent;
      float filledRight = -halfWidth + filledWidth;
      int background = module.getHudAppearance().backgroundColor();
      if ((Boolean)module.getHudAppearance().background.getValue() && background >>> 24 > 0) {
         addQuad(buffer, matrix, -halfWidth - 0.015F, -0.015F, halfWidth + 0.015F, 0.0F, background);
         addQuad(buffer, matrix, -halfWidth - 0.015F, barHeight, halfWidth + 0.015F, barHeight + 0.015F, background);
         addQuad(buffer, matrix, -halfWidth - 0.015F, 0.0F, -halfWidth, barHeight, background);
         addQuad(buffer, matrix, filledRight, 0.0F, halfWidth + 0.015F, barHeight, background);
      }

      addQuad(buffer, matrix, -halfWidth, 0.0F, filledRight, barHeight, healthColor | -16777216);
      if (module.shouldShowWorldName()) {
         poseStack.method_22903();
         poseStack.method_46416(0.0F, barHeight + 0.015F + 0.05F, 0.0F);
         poseStack.method_22905(0.006F, -0.006F, 0.006F);
         String name = entity.method_5476().getString();
         int nameWidth = font.method_1727(name);
         font.method_27522(class_2561.method_43470(name), (float)(-nameWidth) / 2.0F, 0.0F, module.getHudAppearance().textColor(), module.getHudAppearance().shadow(), poseStack.method_23760().method_23761(), consumers, class_6415.field_33993, 0, 15728880);
         poseStack.method_22909();
      }

      poseStack.method_22903();
      poseStack.method_46416(0.0F, -0.035F, 0.0F);
      poseStack.method_22905(0.006F, -0.006F, 0.006F);
      String healthText = formatHealth(health, maxHealth);
      int textWidth = font.method_1727(healthText);
      int textColor = module.getHudAppearance().textColor();
      font.method_27522(class_2561.method_43470(healthText), (float)(-textWidth) / 2.0F, 0.0F, textColor, module.getHudAppearance().shadow(), poseStack.method_23760().method_23761(), consumers, class_6415.field_33993, 0, 15728880);
      poseStack.method_22909();
      poseStack.method_22909();
   }

   private static void addQuad(class_4588 buffer, Matrix4f matrix, float minX, float minY, float maxX, float maxY, int color) {
      buffer.method_22918(matrix, minX, minY, 0.0F).method_39415(color);
      buffer.method_22918(matrix, maxX, minY, 0.0F).method_39415(color);
      buffer.method_22918(matrix, maxX, maxY, 0.0F).method_39415(color);
      buffer.method_22918(matrix, minX, maxY, 0.0F).method_39415(color);
   }

   private static String formatHealth(float health, float maxHealth) {
      return (double)health == Math.floor((double)health) && (double)maxHealth == Math.floor((double)maxHealth) ? String.format("%.0f / %.0f", health, maxHealth) : String.format("%.1f / %.0f", health, maxHealth);
   }
}
