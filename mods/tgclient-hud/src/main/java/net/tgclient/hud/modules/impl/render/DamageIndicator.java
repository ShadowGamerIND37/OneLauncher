package net.tgclient.hud.modules.impl.render;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.accessor.EntityRenderStateAccessor;
import net.tgclient.hud.gui.DisplaySpace;
import net.tgclient.hud.gui.TgClientUI;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.modules.settings.BooleanSetting;
import net.tgclient.hud.modules.settings.ColorSetting;
import net.tgclient.hud.modules.settings.ModeSetting;
import net.tgclient.hud.modules.settings.NumberSetting;
import net.minecraft.class_10017;
import net.minecraft.class_12249;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1429;
import net.minecraft.class_1531;
import net.minecraft.class_1588;
import net.minecraft.class_1657;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_332;
import net.minecraft.class_3966;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_239.class_240;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

@Environment(EnvType.CLIENT)
public class DamageIndicator extends Module {
   private final ModeSetting displayMode = (ModeSetting)this.register(new ModeSetting("mode", "Display mode", "Crosshair", new String[]{"Crosshair", "World", "Panel", "Both"}));
   private final BooleanSetting showPlayers = (BooleanSetting)this.register(new BooleanSetting("show_players", "Show for players", true));
   private final BooleanSetting showHostile = (BooleanSetting)this.register(new BooleanSetting("show_hostile", "Show for hostile mobs", true));
   private final BooleanSetting showPassive = (BooleanSetting)this.register(new BooleanSetting("show_passive", "Show for passive mobs", true));
   private final NumberSetting worldRange = (NumberSetting)this.register(new NumberSetting("world_range", "Range for world health bars", (double)24.0F, (double)8.0F, (double)64.0F, (double)4.0F));
   private final NumberSetting worldBarWidth = (NumberSetting)this.register(new NumberSetting("world_bar_width", "World health bar width", (double)1.5F, (double)0.5F, (double)3.0F, 0.1));
   private final NumberSetting worldBarHeight = (NumberSetting)this.register(new NumberSetting("world_bar_height", "World health bar height", 0.1, 0.05, 0.3, 0.01));
   private final BooleanSetting worldShowName = (BooleanSetting)this.register(new BooleanSetting("world_show_name", "Show name in world", false));
   private final BooleanSetting worldOnlyDamaged = (BooleanSetting)this.register(new BooleanSetting("world_only_damaged", "Only show when damaged", false));
   private final BooleanSetting showName = (BooleanSetting)this.register(new BooleanSetting("show_name", "Show entity name", true));
   private final BooleanSetting showHealthText = (BooleanSetting)this.register(new BooleanSetting("health_text", "Show health as text", true));
   private final BooleanSetting showPercent = (BooleanSetting)this.register(new BooleanSetting("show_percent", "Show as percentage", false));
   private final NumberSetting barWidth = (NumberSetting)this.register(new NumberSetting("bar_width", "Health bar width", (double)80.0F, (double)40.0F, (double)150.0F, (double)5.0F));
   private final NumberSetting verticalOffset = (NumberSetting)this.register(new NumberSetting("offset", "Vertical offset from crosshair", (double)50.0F, (double)20.0F, (double)100.0F, (double)5.0F));
   private final ColorSetting healthyColor = (ColorSetting)this.register(new ColorSetting("healthy_color", "Color when health is high", 100, 255, 100));
   private final ColorSetting damagedColor = (ColorSetting)this.register(new ColorSetting("damaged_color", "Color when health is low", 255, 80, 80));
   private static final int PANEL_WIDTH = 130;
   private static final int PANEL_HEIGHT = 38;
   private float displayedHealth = 0.0F;
   private float animatedHealthLag = 0.0F;
   private class_1309 targetEntity = null;
   private long lastTargetTime = 0L;
   private float fadeAlpha = 0.0F;
   private final Map<Integer, Float> entityDisplayedHealth = new HashMap();
   private final Map<Integer, Float> entityLagHealth = new HashMap();

   public DamageIndicator() {
      super("DamageIndicator", "Shows health of entities", Category.HUD);
      BooleanSetting var10000 = this.showPercent;
      BooleanSetting var10001 = this.showHealthText;
      Objects.requireNonNull(var10001);
      var10000.visibleWhen(var10001::isEnabled);
      this.worldRange.visibleWhen(() -> ((String)this.displayMode.getValue()).equals("World"));
      this.worldBarWidth.visibleWhen(() -> ((String)this.displayMode.getValue()).equals("World"));
      this.worldBarHeight.visibleWhen(() -> ((String)this.displayMode.getValue()).equals("World"));
      this.worldShowName.visibleWhen(() -> ((String)this.displayMode.getValue()).equals("World"));
      this.worldOnlyDamaged.visibleWhen(() -> ((String)this.displayMode.getValue()).equals("World"));
      this.verticalOffset.visibleWhen(() -> {
         String m = (String)this.displayMode.getValue();
         return m.equals("Crosshair") || m.equals("Both");
      });
      this.barWidth.visibleWhen(() -> {
         String m = (String)this.displayMode.getValue();
         return m.equals("Crosshair") || m.equals("Both");
      });
      this.showName.visibleWhen(() -> !((String)this.displayMode.getValue()).equals("World"));
      this.showHealthText.visibleWhen(() -> !((String)this.displayMode.getValue()).equals("World"));
   }

   public int getHudWidth() {
      return 130;
   }

   public int getHudHeight() {
      return 38;
   }

   public boolean isHudVisible() {
      String mode = (String)this.displayMode.getValue();
      return mode.equals("Panel") || mode.equals("Both");
   }

   public void onTick() {
      if (!this.isInGame()) {
         this.targetEntity = null;
      } else {
         class_239 hitResult = mc.field_1765;
         if (hitResult != null && hitResult.method_17783() == class_240.field_1331) {
            class_3966 entityHit = (class_3966)hitResult;
            class_1297 entity = entityHit.method_17782();
            if (entity instanceof class_1309) {
               class_1309 living = (class_1309)entity;
               if (this.shouldShowFor(entity)) {
                  if (this.targetEntity != living) {
                     this.displayedHealth = living.method_6032();
                     this.animatedHealthLag = living.method_6032();
                  }

                  this.targetEntity = living;
                  this.lastTargetTime = System.currentTimeMillis();
                  return;
               }
            }
         }

         if (System.currentTimeMillis() - this.lastTargetTime > 500L) {
            this.targetEntity = null;
         }

      }
   }

   public void onRender(class_332 graphics, float tickDelta) {
      if (this.isHudPreview()) {
         this.renderPanel(graphics);
      } else if (this.isInGame() && mc.field_1687 != null && mc.field_1724 != null) {
         String mode = (String)this.displayMode.getValue();
         if (!mode.equals("World")) {
            float targetAlpha = this.targetEntity != null && !this.targetEntity.method_29504() ? 1.0F : 0.0F;
            this.fadeAlpha += (targetAlpha - this.fadeAlpha) * 0.3F;
            if (!(this.fadeAlpha < 0.02F)) {
               if (this.targetEntity != null) {
                  float currentHealth = this.targetEntity.method_6032();
                  this.displayedHealth += (currentHealth - this.displayedHealth) * 0.5F;
                  this.animatedHealthLag += (currentHealth - this.animatedHealthLag) * 0.1F;
               }

               if (mode.equals("Crosshair") || mode.equals("Both")) {
                  this.renderCrosshairIndicator(graphics);
               }

               if (mode.equals("Panel") || mode.equals("Both")) {
                  this.renderPanel(graphics);
               }

            }
         }
      }
   }

   private void renderCrosshairIndicator(class_332 graphics) {
      if (this.targetEntity != null) {
         int screenWidth = DisplaySpace.width();
         int screenHeight = DisplaySpace.height();
         int centerX = screenWidth / 2;
         int centerY = screenHeight / 2;
         float maxHealth = this.targetEntity.method_6063();
         float healthPercent = Math.min(1.0F, Math.max(0.0F, this.displayedHealth / maxHealth));
         float lagPercent = Math.min(1.0F, Math.max(0.0F, this.animatedHealthLag / maxHealth));
         int barW = this.barWidth.getIntValue();
         int barH = 4;
         int yOffset = this.verticalOffset.getIntValue();
         int alpha = (int)(this.fadeAlpha * 255.0F);
         int indicatorX = centerX - barW / 2;
         int indicatorY = centerY - yOffset;
         if (this.showName.isEnabled()) {
            String name = this.targetEntity.method_5476().getString();
            int nameWidth = mc.field_1772.method_1727(name);
            int nameX = centerX - nameWidth / 2;
            int nameY = indicatorY - 12;
            graphics.method_51433(mc.field_1772, name, nameX, nameY, TgClientUI.withAlpha(this.getHudAppearance().textColor(), alpha), this.getHudAppearance().shadow());
            indicatorY += 2;
         }

         if ((Boolean)this.getHudAppearance().background.getValue()) {
            TgClientUI.hudPanelColored(graphics, indicatorX - 2, indicatorY - 2, barW + 4, barH + 4, TgClientUI.withAlpha(this.getHudAppearance().backgroundColor(), (int)(this.fadeAlpha * (float)this.getHudAppearance().opacity.getIntValue())));
         }

         if (lagPercent > healthPercent) {
            int lagWidth = (int)((float)barW * lagPercent);
            int damageColor = alpha << 24 | 16724787;
            graphics.method_25294(indicatorX, indicatorY, indicatorX + lagWidth, indicatorY + barH, damageColor);
         }

         int healthColor = this.interpolateColor(healthPercent);
         int filledWidth = Math.max(0, (int)((float)barW * healthPercent));
         if (filledWidth > 0) {
            graphics.method_25294(indicatorX, indicatorY, indicatorX + filledWidth, indicatorY + barH, alpha << 24 | healthColor);
            int highlight = this.brightenColor(healthColor, 1.4F);
            graphics.method_25294(indicatorX, indicatorY, indicatorX + filledWidth, indicatorY + 1, alpha << 24 | highlight);
         }

         if (this.showHealthText.isEnabled()) {
            String healthText = this.formatHealth(this.displayedHealth, maxHealth, healthPercent);
            int textWidth = mc.field_1772.method_1727(healthText);
            int textX = centerX - textWidth / 2;
            int textY = indicatorY + barH + 3;
            graphics.method_51433(mc.field_1772, healthText, textX, textY, TgClientUI.withAlpha(this.getHudAppearance().textColor(), alpha), this.getHudAppearance().shadow());
         }

      }
   }

   private void renderPanel(class_332 graphics) {
      if (this.isHudPreview() || this.targetEntity != null) {
         float maxHealth = this.isHudPreview() ? 20.0F : this.targetEntity.method_6063();
         float health = this.isHudPreview() ? 16.0F : this.displayedHealth;
         float healthPercent = Math.min(1.0F, Math.max(0.0F, health / maxHealth));
         int healthColor = this.interpolateColor(healthPercent);
         double distance = this.isHudPreview() ? (double)3.5F : (double)mc.field_1724.method_5739(this.targetEntity);
         int x = this.getHudX();
         int y = this.getHudY();
         float scale = this.getHudScale();
         int panelW = 130;
         int panelH = 38;
         int padding = 6;
         int alpha = this.isHudPreview() ? 240 : (int)(this.fadeAlpha * 240.0F);
         int bgAlpha = (int)(this.fadeAlpha * 220.0F);
         graphics.method_51448().pushMatrix();
         graphics.method_51448().translate((float)x, (float)y);
         graphics.method_51448().scale(scale, scale);
         graphics.method_51448().translate((float)(-x), (float)(-y));
         this.drawHudPanel(graphics, x, y, panelW, panelH);
         graphics.method_25294(x, y, x + 2, y + panelH, alpha << 24 | healthColor);
         int contentX = x + padding + 2;
         int contentY = y + padding;
         int barW = panelW - padding * 2 - 2;
         String name = this.isHudPreview() ? "Player" : this.targetEntity.method_5476().getString();
         if (name.length() > 14) {
            name = name.substring(0, 14) + "...";
         }

         String distText = String.format("%.1fm", distance);
         if ((Boolean)this.showName.getValue()) {
            graphics.method_51433(mc.field_1772, name, contentX, contentY, this.getHudAppearance().textColor(), this.getHudAppearance().shadow());
         }

         int distWidth = mc.field_1772.method_1727(distText);
         graphics.method_51433(mc.field_1772, distText, x + panelW - padding - distWidth, contentY, this.getHudAppearance().textColor(), this.getHudAppearance().shadow());
         contentY += 11;
         int barH = 4;
         graphics.method_25294(contentX, contentY, contentX + barW, contentY + barH, bgAlpha << 24 | 2236962);
         int filledW = Math.max(0, (int)((float)barW * healthPercent));
         if (filledW > 0) {
            graphics.method_25294(contentX, contentY, contentX + filledW, contentY + barH, alpha << 24 | healthColor);
            graphics.method_25294(contentX, contentY, contentX + filledW, contentY + 1, alpha << 24 | this.brightenColor(healthColor, 1.3F));
         }

         contentY += 7;
         String healthStr = this.formatHealth(health, maxHealth, healthPercent);
         if ((Boolean)this.showHealthText.getValue()) {
            graphics.method_51433(mc.field_1772, healthStr, contentX, contentY, this.getHudAppearance().textColor(), this.getHudAppearance().shadow());
         }

         graphics.method_51448().popMatrix();
      }
   }

   public void renderWorldHealthBars(class_4587 poseStack, class_4597 bufferSource, class_4184 camera, float partialTicks) {
      if (this.isEnabled() && ((String)this.displayMode.getValue()).equals("World")) {
         if (mc.field_1687 != null && mc.field_1724 != null) {
            class_243 cameraPos = camera.method_71156();
            double range = (Double)this.worldRange.getValue();

            for(class_1297 entity : mc.field_1687.method_18112()) {
               if (entity instanceof class_1309) {
                  class_1309 living = (class_1309)entity;
                  if (this.shouldShowFor(entity) && !living.method_29504()) {
                     double dist = (double)mc.field_1724.method_5739(living);
                     if (!(dist > range) && (!this.worldOnlyDamaged.isEnabled() || !(living.method_6032() >= living.method_6063()))) {
                        this.renderEntityHealthBar(poseStack, bufferSource, living, cameraPos, partialTicks);
                     }
                  }
               }
            }

         }
      }
   }

   private void renderEntityHealthBar(class_4587 poseStack, class_4597 bufferSource, class_1309 entity, class_243 cameraPos, float partialTicks) {
      double x = entity.field_6038 + (entity.method_23317() - entity.field_6038) * (double)partialTicks;
      double y = entity.field_5971 + (entity.method_23318() - entity.field_5971) * (double)partialTicks;
      double z = entity.field_5989 + (entity.method_23321() - entity.field_5989) * (double)partialTicks;
      float height = entity.method_17682() + 0.5F;
      double offsetX = x - cameraPos.field_1352;
      double offsetY = y - cameraPos.field_1351 + (double)height;
      double offsetZ = z - cameraPos.field_1350;
      poseStack.method_22903();
      poseStack.method_22904(offsetX, offsetY, offsetZ);
      float yaw = mc.field_1724.method_36454();
      float pitch = mc.field_1724.method_36455();
      Quaternionf rotation = (new Quaternionf()).rotationY((float)Math.toRadians((double)(yaw + 180.0F))).rotateX((float)Math.toRadians((double)(-pitch)));
      poseStack.method_22907(rotation);
      float barScale = 0.025F;
      poseStack.method_22905(-barScale, -barScale, barScale);
      int entityId = entity.method_5628();
      float currentHealth = entity.method_6032();
      float maxHealth = entity.method_6063();
      float displayHealth = (Float)this.entityDisplayedHealth.getOrDefault(entityId, currentHealth);
      float lagHealth = (Float)this.entityLagHealth.getOrDefault(entityId, currentHealth);
      displayHealth += (currentHealth - displayHealth) * 0.3F;
      lagHealth += (currentHealth - lagHealth) * 0.08F;
      this.entityDisplayedHealth.put(entityId, displayHealth);
      this.entityLagHealth.put(entityId, lagHealth);
      float healthPercent = Math.min(1.0F, Math.max(0.0F, displayHealth / maxHealth));
      float lagPercent = Math.min(1.0F, Math.max(0.0F, lagHealth / maxHealth));
      float barW = (float)((Double)this.worldBarWidth.getValue() * (double)40.0F);
      float barH = (float)((Double)this.worldBarHeight.getValue() * (double)40.0F);
      class_4588 consumer = bufferSource.method_73477(class_12249.method_76023());
      Matrix4f matrix = poseStack.method_23760().method_23761();
      float halfW = barW / 2.0F;
      float yOffset = this.worldShowName.isEnabled() ? 10.0F : 0.0F;
      this.renderQuad(consumer, matrix, -halfW, yOffset, halfW, yOffset + barH, 0.1F, 0.1F, 0.1F, 0.8F);
      if (lagPercent > healthPercent) {
         float lagWidth = barW * lagPercent;
         this.renderQuad(consumer, matrix, -halfW, yOffset, -halfW + lagWidth, yOffset + barH, 0.8F, 0.2F, 0.2F, 0.9F);
      }

      int healthColor = this.interpolateColor(healthPercent);
      float r = (float)(healthColor >> 16 & 255) / 255.0F;
      float g = (float)(healthColor >> 8 & 255) / 255.0F;
      float b = (float)(healthColor & 255) / 255.0F;
      float healthWidth = barW * healthPercent;
      if (healthWidth > 0.0F) {
         this.renderQuad(consumer, matrix, -halfW, yOffset, -halfW + healthWidth, yOffset + barH, r, g, b, 1.0F);
         float hr = Math.min(1.0F, r * 1.4F);
         float hg = Math.min(1.0F, g * 1.4F);
         float hb = Math.min(1.0F, b * 1.4F);
         this.renderQuad(consumer, matrix, -halfW, yOffset, -halfW + healthWidth, yOffset + barH * 0.3F, hr, hg, hb, 0.8F);
      }

      float borderSize = 0.5F;
      this.renderQuad(consumer, matrix, -halfW - borderSize, yOffset - borderSize, halfW + borderSize, yOffset, 0.2F, 0.2F, 0.2F, 0.6F);
      this.renderQuad(consumer, matrix, -halfW - borderSize, yOffset + barH, halfW + borderSize, yOffset + barH + borderSize, 0.2F, 0.2F, 0.2F, 0.6F);
      this.renderQuad(consumer, matrix, -halfW - borderSize, yOffset, -halfW, yOffset + barH, 0.2F, 0.2F, 0.2F, 0.6F);
      this.renderQuad(consumer, matrix, halfW, yOffset, halfW + borderSize, yOffset + barH, 0.2F, 0.2F, 0.2F, 0.6F);
      poseStack.method_22909();
   }

   private void renderQuad(class_4588 consumer, Matrix4f matrix, float x1, float y1, float x2, float y2, float r, float g, float b, float a) {
      consumer.method_22918(matrix, x1, y1, 0.0F).method_22915(r, g, b, a);
      consumer.method_22918(matrix, x1, y2, 0.0F).method_22915(r, g, b, a);
      consumer.method_22918(matrix, x2, y2, 0.0F).method_22915(r, g, b, a);
      consumer.method_22918(matrix, x2, y1, 0.0F).method_22915(r, g, b, a);
   }

   public boolean isWorldMode() {
      return ((String)this.displayMode.getValue()).equals("World");
   }

   public double getWorldRange() {
      return (Double)this.worldRange.getValue();
   }

   public boolean isOnlyDamaged() {
      return this.worldOnlyDamaged.isEnabled();
   }

   public boolean shouldShowWorldName() {
      return this.worldShowName.isEnabled();
   }

   public float getWorldBarWidth() {
      return ((Double)this.worldBarWidth.getValue()).floatValue();
   }

   public float getWorldBarHeight() {
      return ((Double)this.worldBarHeight.getValue()).floatValue();
   }

   public float getEntityHealth(class_10017 state) {
      if (state instanceof EntityRenderStateAccessor accessor) {
         class_1297 entity = accessor.tgclient$getEntity();
         if (entity instanceof class_1309 living) {
            if (this.shouldShowFor(entity)) {
               return living.method_6032();
            }
         }
      }

      return -1.0F;
   }

   public float getEntityMaxHealth(class_10017 state) {
      if (state instanceof EntityRenderStateAccessor accessor) {
         class_1297 entity = accessor.tgclient$getEntity();
         if (entity instanceof class_1309 living) {
            if (this.shouldShowFor(entity)) {
               return living.method_6063();
            }
         }
      }

      return 0.0F;
   }

   public int getHealthColor(float healthPercent) {
      return this.interpolateColor(healthPercent);
   }

   public boolean shouldShowPlayers() {
      return this.showPlayers.isEnabled();
   }

   public boolean shouldShowHostile() {
      return this.showHostile.isEnabled();
   }

   public boolean shouldShowPassive() {
      return this.showPassive.isEnabled();
   }

   public boolean shouldRenderWorldHealthBar(class_1309 entity) {
      if (!this.shouldShowFor(entity)) {
         return false;
      } else if (entity.method_29504()) {
         return false;
      } else {
         return !this.worldOnlyDamaged.isEnabled() || !(entity.method_6032() >= entity.method_6063());
      }
   }

   private String formatHealth(float health, float maxHealth, float healthPercent) {
      if (this.showPercent.isEnabled()) {
         return String.format("%.0f%%", healthPercent * 100.0F);
      } else {
         return (double)health == Math.floor((double)health) && (double)maxHealth == Math.floor((double)maxHealth) ? String.format("%.0f / %.0f ❤", health, maxHealth) : String.format("%.1f / %.0f ❤", health, maxHealth);
      }
   }

   private boolean shouldShowFor(class_1297 entity) {
      if (entity instanceof class_1531) {
         return false;
      } else if (entity == mc.field_1724) {
         return false;
      } else if (entity instanceof class_1657) {
         return this.showPlayers.isEnabled();
      } else if (entity instanceof class_1588) {
         return this.showHostile.isEnabled();
      } else {
         return entity instanceof class_1429 ? this.showPassive.isEnabled() : true;
      }
   }

   private int interpolateColor(float percent) {
      int r1 = this.damagedColor.getRed();
      int g1 = this.damagedColor.getGreen();
      int b1 = this.damagedColor.getBlue();
      int r2 = this.healthyColor.getRed();
      int g2 = this.healthyColor.getGreen();
      int b2 = this.healthyColor.getBlue();
      float t = percent * percent * (3.0F - 2.0F * percent);
      int r = (int)((float)r1 + (float)(r2 - r1) * t);
      int g = (int)((float)g1 + (float)(g2 - g1) * t);
      int b = (int)((float)b1 + (float)(b2 - b1) * t);
      return r << 16 | g << 8 | b;
   }

   private int brightenColor(int color, float factor) {
      int r = Math.min(255, (int)((float)(color >> 16 & 255) * factor));
      int g = Math.min(255, (int)((float)(color >> 8 & 255) * factor));
      int b = Math.min(255, (int)((float)(color & 255) * factor));
      return r << 16 | g << 8 | b;
   }
}
