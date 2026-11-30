package net.tgclient.hud.modules.impl.movement;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;

@Environment(EnvType.CLIENT)
public class SprintModule extends Module {
   public SprintModule() {
      super("Sprint", "Auto sprint when moving forward", Category.MOVEMENT);
   }

   public void onTick() {
      if (this.isInGame()) {
         if (mc.field_1724.field_3913.method_20622() && !mc.field_1724.method_18276()) {
            mc.field_1724.method_5728(true);
         }

      }
   }
}
