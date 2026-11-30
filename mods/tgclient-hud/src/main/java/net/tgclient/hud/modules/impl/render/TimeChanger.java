package net.tgclient.hud.modules.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.modules.settings.ModeSetting;
import net.tgclient.hud.modules.settings.NumberSetting;

@Environment(EnvType.CLIENT)
public class TimeChanger extends Module {
   private final ModeSetting mode = (ModeSetting)this.register(new ModeSetting("mode", "Time preset", "custom", new String[]{"day", "night", "sunset", "custom"}));
   private final NumberSetting customTime = (NumberSetting)this.register(new NumberSetting("custom_time", "Custom time value", (double)6000.0F, (double)0.0F, (double)24000.0F, (double)100.0F));

   public TimeChanger() {
      super("TimeChanger", "Changes the visual time of day", Category.RENDER);
      this.customTime.visibleWhen(() -> this.mode.is("custom"));
   }

   public long getCustomTime() {
      if (this.mode.is("day")) {
         return 6000L;
      } else if (this.mode.is("night")) {
         return 18000L;
      } else {
         return this.mode.is("sunset") ? 12000L : ((Double)this.customTime.getValue()).longValue();
      }
   }
}
