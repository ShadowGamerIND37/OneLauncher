package pl.smpessentials.module.hud;

import java.util.List;
import net.minecraft.class_310;
import net.minecraft.class_634;
import net.minecraft.class_640;
import pl.smpessentials.module.TextHudModule;

public class PingHud extends TextHudModule {
   public PingHud() {
      super("ping", "MS (Ping)", "Shows your connection latency", true, 2, 18);
   }

   public List<String> lines(class_310 minecraft) {
      class_634 connection = minecraft.method_1562();
      class_640 info = connection == null ? null : connection.method_2871(minecraft.field_1724.method_5667());
      int latency = info == null ? 0 : info.method_2959();
      return List.of(latency + " ms");
   }

   public List<String> preview() {
      return List.of("32 ms");
   }
}
