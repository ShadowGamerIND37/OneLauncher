package net.tgclient.hud.modules.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;

@Environment(EnvType.CLIENT)
public class NoHurtCam extends Module {
   public NoHurtCam() {
      super("NoHurtCam", "Disables camera shake when taking damage", Category.RENDER);
   }
}
