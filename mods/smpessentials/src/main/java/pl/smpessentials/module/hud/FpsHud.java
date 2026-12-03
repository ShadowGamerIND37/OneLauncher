package pl.smpessentials.module.hud;

import java.util.List;
import net.minecraft.class_310;
import pl.smpessentials.module.TextHudModule;

public class FpsHud extends TextHudModule {
   public FpsHud() {
      super("fps", "FPS", "Shows your frames per second", true, 2, 2);
   }

   public List<String> lines(class_310 minecraft) {
      return List.of("FPS: " + minecraft.method_47599());
   }

   public List<String> preview() {
      return List.of("FPS: 144");
   }
}
