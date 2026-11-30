package net.tgclient.hud.modules.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.modules.settings.BooleanSetting;
import net.tgclient.hud.modules.settings.ModeSetting;
import net.tgclient.hud.modules.settings.NumberSetting;

@Environment(EnvType.CLIENT)
public class MotionBlurModule extends Module {
   private final NumberSetting strength = (NumberSetting)this.register(new NumberSetting("strength", "Blur intensity (1.0 = natural)", (double)1.0F, 0.1, (double)10.0F, 0.1));
   private final BooleanSetting refreshRateScaling = (BooleanSetting)this.register(new BooleanSetting("refresh_rate_scaling", "Scale blur based on FPS vs refresh rate", true));
   private final ModeSetting excludeEntities = (ModeSetting)this.register(new ModeSetting("exclude_entities", "Exclude entities from blur", "Third Person", new String[]{"Always", "Third Person", "Never"}));
   private final ModeSetting blurAlgorithm = (ModeSetting)this.register(new ModeSetting("blur_algorithm", "Blur direction algorithm", "Centered", new String[]{"Backwards", "Centered"}));

   public MotionBlurModule() {
      super("Motion Blur", "Velocity-based motion blur effect", Category.RENDER);
   }

   public float getStrength() {
      return this.strength.getFloatValue();
   }

   public boolean isRefreshRateScaling() {
      return this.refreshRateScaling.isEnabled();
   }

   public String getExcludeEntities() {
      return (String)this.excludeEntities.getValue();
   }

   public int getBlurAlgorithmOrdinal() {
      return this.blurAlgorithm.is("Backwards") ? 0 : 1;
   }
}
