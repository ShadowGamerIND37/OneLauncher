package pl.smpessentials.module.hud;

import java.util.List;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_746;
import pl.smpessentials.module.Setting;
import pl.smpessentials.module.TextHudModule;

public class CoordinatesHud extends TextHudModule {
   public final Setting.ModeSetting layout = this.mode("layout", "Layout", 0, new String[]{"Vertical", "Horizontal"});

   public CoordinatesHud() {
      super("coordinates", "Coordinates", "Shows your X, Y and Z position", true, 2, 50);
   }

   public List<String> lines(class_310 minecraft) {
      class_746 player = minecraft.field_1724;
      String x = "X: " + class_3532.method_15357(player.method_23317());
      String y = "Y: " + class_3532.method_15357(player.method_23318());
      String z = "Z: " + class_3532.method_15357(player.method_23321());
      return this.layout.index == 1 ? List.of(x + "  " + y + "  " + z) : List.of(x, y, z);
   }

   public List<String> preview() {
      return this.layout.index == 1 ? List.of("X: 128  Y: 64  Z: -305") : List.of("X: 128", "Y: 64", "Z: -305");
   }
}
