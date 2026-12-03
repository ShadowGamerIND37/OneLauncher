package pl.smpessentials.module.hud;

import java.util.List;
import net.minecraft.class_310;
import pl.smpessentials.feature.Combat;
import pl.smpessentials.module.TextHudModule;

public class ComboHud extends TextHudModule {
   public ComboHud() {
      super("combo", "Combo Display", "Counts hits landed in a row without getting hit", false, 2, 104);
   }

   public List<String> lines(class_310 minecraft) {
      return List.of("Combo: " + Combat.combo);
   }

   public List<String> preview() {
      return List.of("Combo: 3");
   }
}
