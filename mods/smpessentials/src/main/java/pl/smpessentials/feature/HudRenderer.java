package pl.smpessentials.feature;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_9779;
import pl.smpessentials.Compat;
import pl.smpessentials.gui.Draw;
import pl.smpessentials.gui.EditorScreen;
import pl.smpessentials.module.HudModule;
import pl.smpessentials.module.Modules;

public class HudRenderer implements HudElement {
   public void render(class_332 graphics, class_9779 deltaTracker) {
      class_310 minecraft = class_310.method_1551();
      if (minecraft.field_1724 != null && !EditorScreen.open && !Compat.hudHidden()) {
         Modules.LOW_HEALTH.vignette(graphics);

         for(HudModule module : Modules.HUD) {
            if (module.enabled && module.visible()) {
               draw(graphics, module, false);
            }
         }

         LocatorHeads.compass(graphics);
      }
   }

   public static void draw(class_332 graphics, HudModule module, boolean editing) {
      float scale = (float)module.scale;
      Draw.push(graphics);
      Draw.translate(graphics, (float)module.left(graphics.method_51421(), editing), (float)module.top(graphics.method_51443(), editing));
      Draw.scale(graphics, scale, scale);
      module.render(graphics, editing);
      Draw.pop(graphics);
   }
}
