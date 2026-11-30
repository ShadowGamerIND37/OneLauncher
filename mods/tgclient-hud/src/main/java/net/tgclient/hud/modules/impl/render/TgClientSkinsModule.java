package net.tgclient.hud.modules.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.appearance.PlayerAppearanceService;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;

@Environment(EnvType.CLIENT)
public final class TgClientSkinsModule extends Module {
   private static TgClientSkinsModule instance;

   public TgClientSkinsModule() {
      super("TgClientSkins", "Skins", "Show TgClient skins on TgClient players", Category.RENDER);
      instance = this;
      this.setEnabled(true);
   }

   public static boolean isActive() {
      return instance != null && instance.isEnabled();
   }

   protected void onEnable() {
      PlayerAppearanceService.getInstance().setEnabled(true);
   }

   protected void onDisable() {
      PlayerAppearanceService.getInstance().setEnabled(false);
   }
}
