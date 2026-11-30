package net.tgclient.hud.modules.impl.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.modules.settings.BooleanSetting;
import net.tgclient.hud.modules.settings.ColorSetting;

@Environment(EnvType.CLIENT)
public class PingOverlay extends Module {
   private final BooleanSetting colorCoded = (BooleanSetting)this.register(new BooleanSetting("color_coded", "Color code by ping quality", true));
   private final BooleanSetting showMs = (BooleanSetting)this.register(new BooleanSetting("show_ms", "Show 'ms' suffix", true));
   private final ColorSetting textColor = (ColorSetting)this.register(new ColorSetting("text_color", "Static ping text color", 255, 255, 255));
   private final BooleanSetting textShadow = (BooleanSetting)this.register(new BooleanSetting("text_shadow", "Draw a shadow behind ping text", true));

   public PingOverlay() {
      super("PingOverlay", "Show numeric ping on the player list", Category.RENDER);
      this.textColor.visibleWhen(() -> !(Boolean)this.colorCoded.getValue());
   }

   public String formatPing(int latency) {
      if (latency <= 0) {
         return "?";
      } else {
         return this.showMs.isEnabled() ? latency + "ms" : String.valueOf(latency);
      }
   }

   public int getPingColor(int latency) {
      if (!this.colorCoded.isEnabled()) {
         return this.textColor.getRGB();
      } else if (latency <= 0) {
         return -5592406;
      } else if (latency < 75) {
         return -16711936;
      } else if (latency < 150) {
         return -8323328;
      } else if (latency < 300) {
         return -11633665;
      } else {
         return latency < 600 ? -11633665 : -49088;
      }
   }

   public boolean hasTextShadow() {
      return (Boolean)this.textShadow.getValue();
   }
}
