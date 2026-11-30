package net.tgclient.hud.modules.impl.hud;

import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.modules.settings.BooleanSetting;
import net.tgclient.hud.modules.settings.ColorSetting;
import net.tgclient.hud.modules.settings.NumberSetting;
import net.minecraft.class_332;

@Environment(EnvType.CLIENT)
public class ComboCounter extends Module {
   private final NumberSetting timeout = (NumberSetting)this.register(new NumberSetting("timeout", "Seconds before combo resets", (double)2.0F, (double)1.0F, (double)5.0F, (double)0.5F));
   private final BooleanSetting resetOnHit = (BooleanSetting)this.register(new BooleanSetting("reset_on_damage", "Reset combo when taking damage", true));
   private final BooleanSetting showLabel = (BooleanSetting)this.register(new BooleanSetting("show_label", "Show 'Combo' text", true));
   private final BooleanSetting background = (BooleanSetting)this.register(new BooleanSetting("background", "Show background", true));
   private final BooleanSetting colorByCombo = (BooleanSetting)this.register(new BooleanSetting("color_by_combo", "Use colors for combo ranges", false));
   private final ColorSetting lowColor = (ColorSetting)this.register(new ColorSetting("low_color", "Color for low combos (1-4)", 255, 255, 255));
   private final ColorSetting midColor = (ColorSetting)this.register(new ColorSetting("mid_color", "Color for medium combos (5-9)", -11633665));
   private final ColorSetting highColor = (ColorSetting)this.register(new ColorSetting("high_color", "Color for high combos (10+)", -11633665));
   private int combo = 0;
   private long lastHitTime = 0L;
   private float lastPlayerHealth = 20.0F;
   private float animatedCombo = 0.0F;
   private static ComboCounter instance;

   public ComboCounter() {
      super("ComboCounter", "Displays consecutive hit combo", Category.HUD);
      instance = this;
      ColorSetting var10000 = this.lowColor;
      BooleanSetting var10001 = this.colorByCombo;
      Objects.requireNonNull(var10001);
      var10000.visibleWhen(var10001::isEnabled);
      var10000 = this.midColor;
      var10001 = this.colorByCombo;
      Objects.requireNonNull(var10001);
      var10000.visibleWhen(var10001::isEnabled);
      var10000 = this.highColor;
      var10001 = this.colorByCombo;
      Objects.requireNonNull(var10001);
      var10000.visibleWhen(var10001::isEnabled);
   }

   public static ComboCounter getInstance() {
      return instance;
   }

   public void onTick() {
      if (this.isInGame() && mc.field_1724 != null) {
         long timeoutMs = (long)((Double)this.timeout.getValue() * (double)1000.0F);
         if (System.currentTimeMillis() - this.lastHitTime > timeoutMs) {
            this.combo = 0;
         }

         if (this.resetOnHit.isEnabled()) {
            float currentHealth = mc.field_1724.method_6032();
            if (currentHealth < this.lastPlayerHealth) {
               this.combo = 0;
            }

            this.lastPlayerHealth = currentHealth;
         }

         this.animatedCombo += ((float)this.combo - this.animatedCombo) * 0.3F;
      }
   }

   public void onHit() {
      if (this.isEnabled() && this.isInGame()) {
         ++this.combo;
         this.lastHitTime = System.currentTimeMillis();
      }
   }

   public void onRender(class_332 graphics, float tickDelta) {
      if (this.isHudPreview() || this.isInGame() && this.combo != 0) {
         int x = this.getHudX();
         int y = this.getHudY();
         float scale = this.getHudScale();
         graphics.method_51448().pushMatrix();
         graphics.method_51448().translate((float)x, (float)y);
         graphics.method_51448().scale(scale, scale);
         graphics.method_51448().translate((float)(-x), (float)(-y));
         int displayed = this.isHudPreview() ? 10 : this.combo;
         String text = this.showLabel.isEnabled() ? displayed + " Combo" : String.valueOf(displayed);
         int textWidth = mc.field_1772.method_1727(text);
         if (this.background.isEnabled()) {
            int bgWidth = textWidth + 10;
            int bgHeight = 17;
            this.drawHudPanel(graphics, x - 5, y - 4, bgWidth, bgHeight);
         }

         int color = (Boolean)this.colorByCombo.getValue() ? (displayed >= 10 ? this.highColor : (displayed >= 5 ? this.midColor : this.lowColor)).getRGB() : this.getHudAppearance().textColor();
         graphics.method_51433(mc.field_1772, text, x, y, color, this.getHudAppearance().shadow());
         graphics.method_51448().popMatrix();
      }
   }

   public int getCombo() {
      return this.combo;
   }

   public void resetCombo() {
      this.combo = 0;
   }

   public int getHudWidth() {
      if (!this.isHudPreview() && this.combo == 0) {
         return 60;
      } else {
         int displayed = this.isHudPreview() ? 10 : this.combo;
         String text = this.showLabel.isEnabled() ? displayed + " Combo" : String.valueOf(displayed);
         return mc.field_1772.method_1727(text) + 10;
      }
   }

   public int getHudHeight() {
      return 17;
   }
}
