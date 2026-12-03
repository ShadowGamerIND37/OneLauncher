package pl.smpessentials.module.hud;

import java.util.List;
import java.util.Locale;
import net.minecraft.class_310;
import pl.smpessentials.feature.Combat;
import pl.smpessentials.module.TextHudModule;

public class ReachHud extends TextHudModule {
   public ReachHud() {
      super("reach", "Reach Display", "Shows the distance of your last hit", false, 2, 88);
   }

   public List<String> lines(class_310 minecraft) {
      String reach = Combat.lastReach < (double)0.0F ? "--" : String.format(Locale.ROOT, "%.2f", Combat.lastReach);
      return List.of("Reach: " + reach);
   }

   public List<String> preview() {
      return List.of("Reach: 2.94");
   }
}
