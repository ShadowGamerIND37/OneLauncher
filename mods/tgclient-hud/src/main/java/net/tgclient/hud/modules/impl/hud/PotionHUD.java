package net.tgclient.hud.modules.impl.hud;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.layout.HudTextFormat;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.modules.settings.BooleanSetting;
import net.tgclient.hud.modules.settings.ColorSetting;
import net.minecraft.class_10799;
import net.minecraft.class_1291;
import net.minecraft.class_1293;
import net.minecraft.class_1294;
import net.minecraft.class_329;
import net.minecraft.class_332;

@Environment(EnvType.CLIENT)
public class PotionHUD extends Module {
   private final BooleanSetting showIcon = (BooleanSetting)this.register(new BooleanSetting("show_icon", "Show effect icon", true));
   private final BooleanSetting showDuration = (BooleanSetting)this.register(new BooleanSetting("show_duration", "Show remaining duration", true));
   private final BooleanSetting showAmplifier = (BooleanSetting)this.register(new BooleanSetting("show_amplifier", "Show effect level", true));
   private final BooleanSetting showName = (BooleanSetting)this.register(new BooleanSetting("show_name", "Show effect name", true));
   private final BooleanSetting background = (BooleanSetting)this.register(new BooleanSetting("background", "Show background", true));
   private final ColorSetting durationColor = (ColorSetting)this.register(new ColorSetting("duration_color", "Effect duration color", 255, 255, 255));
   private static final int ICON_SIZE = 18;
   private List<class_1293> preview;

   public PotionHUD() {
      super("PotionHUD", "Shows active potion effects", Category.HUD);
      ColorSetting var10000 = this.durationColor;
      BooleanSetting var10001 = this.showDuration;
      Objects.requireNonNull(var10001);
      var10000.visibleWhen(var10001::isEnabled);
   }

   private Collection<class_1293> effects() {
      if (this.isHudPreview()) {
         if (this.preview == null) {
            this.preview = List.of(new class_1293(class_1294.field_5909, 1000, 1), new class_1293(class_1294.field_5917, 2440, 6), new class_1293(class_1294.field_5901, 8440, 12), new class_1293(class_1294.field_5910, 12440, 6), new class_1293(class_1294.field_5915, 45440, 17));
         }

         return this.preview;
      } else {
         return (Collection<class_1293>)(mc.field_1724 == null ? List.of() : mc.field_1724.method_6026());
      }
   }

   private int rowHeight() {
      return Math.max((Boolean)this.showIcon.getValue() ? 18 : 0, (Boolean)this.showDuration.getValue() ? 20 : 9) + 4;
   }

   private String name(class_1293 effect) {
      String name = (Boolean)this.showName.getValue() ? ((class_1291)effect.method_5579().comp_349()).method_5560().getString() : "";
      if ((Boolean)this.showAmplifier.getValue()) {
         name = name + (name.isEmpty() ? "" : " ") + HudTextFormat.roman(effect.method_5578() + 1);
      }

      return name;
   }

   public void onRender(class_332 graphics, float tickDelta) {
      Collection<class_1293> effects = this.effects();
      if (!effects.isEmpty()) {
         int x = this.getHudX();
         int y = this.getHudY();
         float scale = this.getHudScale();
         graphics.method_51448().pushMatrix();
         graphics.method_51448().translate((float)x, (float)y);
         graphics.method_51448().scale(scale, scale);
         graphics.method_51448().translate((float)(-x), (float)(-y));
         if ((Boolean)this.background.getValue()) {
            this.drawHudPanel(graphics, x - 5, y - 4, this.getHudWidth(), this.getHudHeight());
         }

         int rowY = y;
         int textX = x + ((Boolean)this.showIcon.getValue() ? 22 : 0);

         for(class_1293 effect : effects) {
            if ((Boolean)this.showIcon.getValue()) {
               graphics.method_52706(class_10799.field_56883, class_329.method_71644(effect.method_5579()), x, rowY + (this.rowHeight() - 4 - 18) / 2, 18, 18);
            }

            graphics.method_51433(mc.field_1772, this.name(effect), textX, rowY, this.getHudAppearance().textColor(), this.getHudAppearance().shadow());
            if ((Boolean)this.showDuration.getValue()) {
               graphics.method_51433(mc.field_1772, HudTextFormat.duration(effect.method_5584()), textX, rowY + 11, this.durationColor.getRGB(), this.getHudAppearance().shadow());
            }

            rowY += this.rowHeight();
         }

         graphics.method_51448().popMatrix();
      }
   }

   public int getHudWidth() {
      int width = 0;

      for(class_1293 effect : this.effects()) {
         width = Math.max(width, mc.field_1772.method_1727(this.name(effect)));
         if ((Boolean)this.showDuration.getValue()) {
            width = Math.max(width, mc.field_1772.method_1727(HudTextFormat.duration(effect.method_5584())));
         }
      }

      return width + ((Boolean)this.showIcon.getValue() ? 22 : 0) + 10;
   }

   public int getHudHeight() {
      return Math.max(1, this.effects().size()) * this.rowHeight() + 4;
   }
}
