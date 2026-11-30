package net.tgclient.hud.modules.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;

@Environment(EnvType.CLIENT)
public class NoBossBar extends Module {
   public NoBossBar() {
      super("NoBossBar", "Hides the boss bar", Category.RENDER);
   }
}
