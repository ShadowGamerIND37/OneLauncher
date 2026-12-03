package pl.smpessentials.module.hud;

import java.util.List;
import net.minecraft.class_310;
import pl.smpessentials.feature.Cps;
import pl.smpessentials.module.TextHudModule;

public class CpsHud extends TextHudModule {
   public CpsHud() {
      super("cps", "CPS", "Shows your left and right clicks per second", true, 2, 34);
   }

   public List<String> lines(class_310 minecraft) {
      int var10000 = Cps.count(Cps.LEFT);
      return List.of("CPS: " + var10000 + " | " + Cps.count(Cps.RIGHT));
   }

   public List<String> preview() {
      return List.of("CPS: 8 | 2");
   }
}
