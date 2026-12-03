package pl.smpessentials.module.hud;

import java.util.List;
import java.util.Locale;
import net.minecraft.class_310;
import net.minecraft.class_746;
import pl.smpessentials.module.TextHudModule;

public class SpeedHud extends TextHudModule {
   public SpeedHud() {
      super("speed", "Speed Meter", "Shows how fast you are moving horizontally", false, 2, 120);
   }

   public List<String> lines(class_310 minecraft) {
      class_746 player = minecraft.field_1724;
      double dx = player.method_23317() - player.field_6014;
      double dz = player.method_23321() - player.field_5969;
      double blocksPerSecond = Math.sqrt(dx * dx + dz * dz) * (double)20.0F;
      return List.of(String.format(Locale.ROOT, "Speed: %.2f m/s", blocksPerSecond));
   }

   public List<String> preview() {
      return List.of("Speed: 5.61 m/s");
   }
}
