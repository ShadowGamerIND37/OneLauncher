package net.tgclient.hud.modules.impl.player;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.core.equip.CosmeticsAvailability;
import net.tgclient.hud.core.ModuleManager;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;

@Environment(EnvType.CLIENT)
public final class CosmeticsModule extends Module {
   public CosmeticsModule() {
      super("Cosmetics", "Manage equipped cosmetics and try complete looks in the Dress Room", Category.PLAYER);
      this.setKeyBinding(75);
      this.setEnabled(true);
   }

   public static boolean isCosmeticsEnabled() {
      if (!CosmeticsAvailability.AVAILABLE) {
         return false;
      } else {
         ModuleManager manager = ModuleManager.getInstance();
         Module module = manager == null ? null : manager.getModule("Cosmetics");
         return module != null && module.isEnabled();
      }
   }
}
