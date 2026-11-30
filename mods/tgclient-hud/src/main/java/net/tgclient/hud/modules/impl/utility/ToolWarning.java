package net.tgclient.hud.modules.impl.utility;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.modules.settings.BooleanSetting;
import net.tgclient.hud.modules.settings.ColorSetting;
import net.tgclient.hud.modules.settings.ModeSetting;
import net.tgclient.hud.modules.settings.NumberSetting;
import net.minecraft.class_1304;
import net.minecraft.class_1799;
import net.minecraft.class_332;
import net.minecraft.class_3414;
import net.minecraft.class_3417;

@Environment(EnvType.CLIENT)
public class ToolWarning extends Module {
   private final ModeSetting thresholdMode = (ModeSetting)this.register(new ModeSetting("threshold_mode", "How to calculate low durability", "percentage", new String[]{"percentage", "absolute"}));
   private final NumberSetting percentThreshold = (NumberSetting)this.register(new NumberSetting("percent_threshold", "Durability percentage threshold", (double)10.0F, (double)1.0F, (double)50.0F, (double)1.0F));
   private final NumberSetting absoluteThreshold = (NumberSetting)this.register(new NumberSetting("absolute_threshold", "Absolute durability threshold", (double)10.0F, (double)1.0F, (double)100.0F, (double)1.0F));
   private final BooleanSetting showMainHand = (BooleanSetting)this.register(new BooleanSetting("show_main_hand", "Warn for main hand item", true));
   private final BooleanSetting showOffHand = (BooleanSetting)this.register(new BooleanSetting("show_off_hand", "Warn for off hand item", true));
   private final BooleanSetting showHelmet = (BooleanSetting)this.register(new BooleanSetting("show_helmet", "Warn for helmet", true));
   private final BooleanSetting showChestplate = (BooleanSetting)this.register(new BooleanSetting("show_chestplate", "Warn for chestplate", true));
   private final BooleanSetting showLeggings = (BooleanSetting)this.register(new BooleanSetting("show_leggings", "Warn for leggings", true));
   private final BooleanSetting showBoots = (BooleanSetting)this.register(new BooleanSetting("show_boots", "Warn for boots", true));
   private final BooleanSetting showIcon = (BooleanSetting)this.register(new BooleanSetting("show_icon", "Show warning icon", true));
   private final BooleanSetting showItemName = (BooleanSetting)this.register(new BooleanSetting("show_item_name", "Show item name", true));
   private final BooleanSetting showDurability = (BooleanSetting)this.register(new BooleanSetting("show_durability", "Show remaining durability", true));
   private final BooleanSetting background = (BooleanSetting)this.register(new BooleanSetting("background", "Show background", true));
   private final BooleanSetting colorByDurability = (BooleanSetting)this.register(new BooleanSetting("color_by_durability", "Use warning and critical durability colors", false));
   private final ColorSetting warningColor = (ColorSetting)this.register(new ColorSetting("warning_color", "Warning text color", 255, 85, 85));
   private final ColorSetting criticalColor = (ColorSetting)this.register(new ColorSetting("critical_color", "Critical text color (< 5%)", 255, 0, 0));
   private final BooleanSetting soundAlert = (BooleanSetting)this.register(new BooleanSetting("sound_alert", "Play sound alert", true));
   private final NumberSetting soundCooldown = (NumberSetting)this.register(new NumberSetting("sound_cooldown", "Seconds between sounds", (double)3.0F, (double)1.0F, (double)10.0F, (double)0.5F));
   private long lastSoundTime = 0L;
   private List<WarningEntry> cachedWarnings = new ArrayList();

   private List<WarningEntry> displayedWarnings() {
      if (!this.isHudPreview()) {
         return this.cachedWarnings;
      } else {
         List<WarningEntry> samples = new ArrayList();
         if (this.showMainHand.isEnabled()) {
            samples.add(new WarningEntry("Diamond Sword", 1, 0.1F));
         }

         if (this.showOffHand.isEnabled()) {
            samples.add(new WarningEntry("Shield", 1, 0.3F));
         }

         if (this.showHelmet.isEnabled()) {
            samples.add(new WarningEntry("Diamond Helmet", 1, 0.3F));
         }

         if (this.showChestplate.isEnabled()) {
            samples.add(new WarningEntry("Diamond Chestplate", 1, 0.2F));
         }

         if (this.showLeggings.isEnabled()) {
            samples.add(new WarningEntry("Diamond Leggings", 1, 0.2F));
         }

         if (this.showBoots.isEnabled()) {
            samples.add(new WarningEntry("Diamond Boots", 1, 0.2F));
         }

         return samples;
      }
   }

   public ToolWarning() {
      super("ToolWarning", "Warns when tools/armor are low durability", Category.HUD);
      this.percentThreshold.visibleWhen(() -> this.thresholdMode.is("percentage"));
      this.absoluteThreshold.visibleWhen(() -> this.thresholdMode.is("absolute"));
      ColorSetting var10000 = this.warningColor;
      BooleanSetting var10001 = this.colorByDurability;
      Objects.requireNonNull(var10001);
      var10000.visibleWhen(var10001::isEnabled);
      var10000 = this.criticalColor;
      var10001 = this.colorByDurability;
      Objects.requireNonNull(var10001);
      var10000.visibleWhen(var10001::isEnabled);
      NumberSetting var2 = this.soundCooldown;
      var10001 = this.soundAlert;
      Objects.requireNonNull(var10001);
      var2.visibleWhen(var10001::isEnabled);
   }

   public void onRender(class_332 graphics, float tickDelta) {
      if (this.isHudPreview() || this.isInGame() && mc.field_1724 != null) {
         if (!this.isHudPreview()) {
            this.updateWarnings();
         }

         if (!this.displayedWarnings().isEmpty()) {
            int x = this.getHudX();
            int y = this.getHudY();
            float scale = this.getHudScale();
            graphics.method_51448().pushMatrix();
            graphics.method_51448().translate((float)x, (float)y);
            graphics.method_51448().scale(scale, scale);
            graphics.method_51448().translate((float)(-x), (float)(-y));
            int lineY = y;
            int maxWidth = this.getContentWidth();
            if (this.background.isEnabled()) {
               int height = this.displayedWarnings().size() * 12 + 6;
               this.drawHudPanel(graphics, x - 5, y - 4, maxWidth + 10, height);
            }

            for(WarningEntry entry : this.displayedWarnings()) {
               StringBuilder text = new StringBuilder();
               if (this.showIcon.isEnabled()) {
                  text.append("⚠ ");
               }

               if (this.showItemName.isEnabled()) {
                  text.append(entry.name);
               }

               if (this.showDurability.isEnabled()) {
                  if (this.showItemName.isEnabled()) {
                     text.append(": ");
                  }

                  text.append(entry.durability);
                  if (this.thresholdMode.is("percentage")) {
                     text.append(" (").append(String.format("%.0f%%", entry.percent)).append(")");
                  }
               }

               int color = (Boolean)this.colorByDurability.getValue() ? (entry.percent <= 5.0F ? this.criticalColor : this.warningColor).getRGB() : this.getHudAppearance().textColor();
               graphics.method_51433(mc.field_1772, text.toString(), x, lineY, color, this.getHudAppearance().shadow());
               lineY += 12;
            }

            graphics.method_51448().popMatrix();
            if (!this.isHudPreview() && this.soundAlert.isEnabled() && !this.cachedWarnings.isEmpty()) {
               long now = System.currentTimeMillis();
               if ((double)(now - this.lastSoundTime) > (Double)this.soundCooldown.getValue() * (double)1000.0F) {
                  mc.field_1724.method_5783((class_3414)class_3417.field_14622.comp_349(), 0.5F, 0.5F);
                  this.lastSoundTime = now;
               }
            }

         }
      }
   }

   private void updateWarnings() {
      this.cachedWarnings.clear();
      if (mc.field_1724 != null) {
         if (this.showMainHand.isEnabled()) {
            this.checkItem(mc.field_1724.method_6047());
         }

         if (this.showOffHand.isEnabled()) {
            this.checkItem(mc.field_1724.method_6079());
         }

         if (this.showHelmet.isEnabled()) {
            this.checkItem(mc.field_1724.method_6118(class_1304.field_6169));
         }

         if (this.showChestplate.isEnabled()) {
            this.checkItem(mc.field_1724.method_6118(class_1304.field_6174));
         }

         if (this.showLeggings.isEnabled()) {
            this.checkItem(mc.field_1724.method_6118(class_1304.field_6172));
         }

         if (this.showBoots.isEnabled()) {
            this.checkItem(mc.field_1724.method_6118(class_1304.field_6166));
         }

      }
   }

   private void checkItem(class_1799 stack) {
      if (!stack.method_7960() && stack.method_7963()) {
         int remaining = stack.method_7936() - stack.method_7919();
         float percent = (float)remaining / (float)stack.method_7936() * 100.0F;
         boolean isLow;
         if (this.thresholdMode.is("percentage")) {
            isLow = (double)percent <= (Double)this.percentThreshold.getValue();
         } else {
            isLow = remaining <= this.absoluteThreshold.getIntValue();
         }

         if (isLow) {
            this.cachedWarnings.add(new WarningEntry(stack.method_7964().getString(), remaining, percent));
         }

      }
   }

   private int getContentWidth() {
      int maxWidth = 0;

      for(WarningEntry entry : this.displayedWarnings()) {
         StringBuilder text = new StringBuilder();
         if (this.showIcon.isEnabled()) {
            text.append("⚠ ");
         }

         if (this.showItemName.isEnabled()) {
            text.append(entry.name);
         }

         if (this.showDurability.isEnabled()) {
            if (this.showItemName.isEnabled()) {
               text.append(": ");
            }

            text.append(entry.durability);
            if (this.thresholdMode.is("percentage")) {
               text.append(" (").append(String.format("%.0f%%", entry.percent)).append(")");
            }
         }

         maxWidth = Math.max(maxWidth, mc.field_1772.method_1727(text.toString()));
      }

      return maxWidth;
   }

   public int getHudWidth() {
      int width = this.getContentWidth();
      return width > 0 ? width + 10 : 100;
   }

   public int getHudHeight() {
      int count = this.displayedWarnings().size();
      return count > 0 ? count * 12 + 6 : 18;
   }

   @Environment(EnvType.CLIENT)
   private static class WarningEntry {
      final String name;
      final int durability;
      final float percent;

      WarningEntry(String name, int durability, float percent) {
         this.name = name;
         this.durability = durability;
         this.percent = percent;
      }
   }
}
