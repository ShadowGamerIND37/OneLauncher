package net.tgclient.hud.modules.impl.render;

import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.modules.settings.BooleanSetting;
import net.tgclient.hud.modules.settings.ColorSetting;
import net.tgclient.hud.modules.settings.NumberSetting;

@Environment(EnvType.CLIENT)
public class Particles extends Module {
   private final NumberSetting multiplier = (NumberSetting)this.register(new NumberSetting("multiplier", "Particle spawn multiplier (1 = normal)", (double)1.0F, (double)0.0F, (double)5.0F, (double)0.5F));
   private final BooleanSetting weather = (BooleanSetting)this.register(new BooleanSetting("weather", "Show rain/snow weather effects", true));
   private final BooleanSetting criticals = (BooleanSetting)this.register(new BooleanSetting("criticals", "Show critical hit particles", true));
   private final BooleanSetting enchanted = (BooleanSetting)this.register(new BooleanSetting("enchanted", "Show enchanted hit particles", true));
   private final BooleanSetting explosion = (BooleanSetting)this.register(new BooleanSetting("explosion", "Show explosion particles", true));
   private final BooleanSetting potion = (BooleanSetting)this.register(new BooleanSetting("potion", "Show potion/effect particles", true));
   private final BooleanSetting firework = (BooleanSetting)this.register(new BooleanSetting("firework", "Show firework particles", true));
   private final BooleanSetting totem = (BooleanSetting)this.register(new BooleanSetting("totem", "Show totem of undying particles", true));
   private final BooleanSetting smoke = (BooleanSetting)this.register(new BooleanSetting("smoke", "Show smoke particles", true));
   private final BooleanSetting flame = (BooleanSetting)this.register(new BooleanSetting("flame", "Show flame particles", true));
   private final BooleanSetting waterSplash = (BooleanSetting)this.register(new BooleanSetting("water_splash", "Show water splash particles", true));
   private final BooleanSetting useCustomColor = (BooleanSetting)this.register(new BooleanSetting("custom_crit_color", "Use custom color for crit particles", false));
   private final ColorSetting critColor = (ColorSetting)this.register(new ColorSetting("crit_color", "Custom crit particle color", 255, 215, 0));
   private static Particles instance;

   public Particles() {
      super("Particles", "Control particle effects and weather", Category.RENDER);
      ColorSetting var10000 = this.critColor;
      BooleanSetting var10001 = this.useCustomColor;
      Objects.requireNonNull(var10001);
      var10000.visibleWhen(var10001::isEnabled);
      instance = this;
   }

   public static Particles getInstance() {
      return instance;
   }

   public float getMultiplier() {
      return this.multiplier.getFloatValue();
   }

   public boolean shouldShowWeather() {
      return this.weather.isEnabled();
   }

   public boolean shouldShowCriticals() {
      return this.criticals.isEnabled();
   }

   public boolean shouldShowEnchanted() {
      return this.enchanted.isEnabled();
   }

   public boolean shouldShowExplosion() {
      return this.explosion.isEnabled();
   }

   public boolean shouldShowPotion() {
      return this.potion.isEnabled();
   }

   public boolean shouldShowFirework() {
      return this.firework.isEnabled();
   }

   public boolean shouldShowTotem() {
      return this.totem.isEnabled();
   }

   public boolean shouldShowSmoke() {
      return this.smoke.isEnabled();
   }

   public boolean shouldShowFlame() {
      return this.flame.isEnabled();
   }

   public boolean shouldShowWaterSplash() {
      return this.waterSplash.isEnabled();
   }

   public boolean useCustomCritColor() {
      return this.useCustomColor.isEnabled();
   }

   public int getCritColor() {
      return this.critColor.getRGB() | -16777216;
   }
}
