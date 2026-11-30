package net.tgclient.hud.modules.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.modules.settings.NumberSetting;

@Environment(EnvType.CLIENT)
public class FullbrightModule extends Module {
   private final NumberSetting strength = (NumberSetting)this.register(new NumberSetting("strength", "Brightness level (10 = maximum)", (double)10.0F, (double)1.0F, (double)10.0F, (double)1.0F));

   public FullbrightModule() {
      super("Fullbright", "See in the dark like it's daytime", Category.RENDER);
      this.setKeyBinding(66);
   }

   protected void onEnable() {
   }

   protected void onDisable() {
   }

   public float getStrength() {
      return this.strength.getFloatValue();
   }
}
