package net.tgclient.hud.modules.impl.hud;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.modules.settings.BooleanSetting;
import net.tgclient.hud.modules.settings.ColorSetting;
import net.tgclient.hud.modules.settings.ModeSetting;

@Environment(EnvType.CLIENT)
public class ChatTimestamps extends Module {
   private final ModeSetting format = (ModeSetting)this.register(new ModeSetting("format", "Timestamp format", "HH:mm", new String[]{"HH:mm", "HH:mm:ss", "hh:mm a", "hh:mm:ss a", "[HH:mm]", "[hh:mm a]"}));
   private final BooleanSetting brackets = (BooleanSetting)this.register(new BooleanSetting("brackets", "Wrap timestamp in brackets", true));
   private final BooleanSetting useCustomColor = (BooleanSetting)this.register(new BooleanSetting("custom_color", "Use custom timestamp color", true));
   private final ColorSetting timestampColor = (ColorSetting)this.register(new ColorSetting("color", "Timestamp text color", 170, 170, 170));
   private final BooleanSetting seconds = (BooleanSetting)this.register(new BooleanSetting("show_seconds", "Show seconds in timestamp", false));
   private static ChatTimestamps instance;

   public ChatTimestamps() {
      super("ChatTimestamps", "Add timestamps to chat messages", Category.HUD);
      ColorSetting var10000 = this.timestampColor;
      BooleanSetting var10001 = this.useCustomColor;
      Objects.requireNonNull(var10001);
      var10000.visibleWhen(var10001::isEnabled);
      instance = this;
   }

   public static ChatTimestamps getInstance() {
      return instance;
   }

   public String getTimestamp() {
      String formatStr = (String)this.format.getValue();
      if (this.seconds.isEnabled() && !formatStr.contains(":ss")) {
         formatStr = formatStr.replace(":mm", ":mm:ss");
      }

      SimpleDateFormat sdf = new SimpleDateFormat(formatStr);
      String time = sdf.format(new Date());
      if (this.brackets.isEnabled() && !formatStr.startsWith("[")) {
         time = "[" + time + "]";
      }

      return time + " ";
   }

   public String getColorPrefix() {
      if (!this.useCustomColor.isEnabled()) {
         return "§7";
      } else {
         int r = this.timestampColor.getRed();
         int g = this.timestampColor.getGreen();
         int b = this.timestampColor.getBlue();
         float brightness = (float)(r + g + b) / 3.0F / 255.0F;
         if (r > 200 && g < 100 && b < 100) {
            return "§c";
         } else if (r > 200 && g > 100 && g < 200 && b < 100) {
            return "§6";
         } else if (r > 200 && g > 200 && b < 100) {
            return "§e";
         } else if (r < 100 && g > 200 && b < 100) {
            return "§a";
         } else if (r < 100 && g > 200 && b > 200) {
            return "§b";
         } else if (r < 100 && g < 200 && b > 200) {
            return "§9";
         } else if (r > 200 && g < 100 && b > 200) {
            return "§d";
         } else if (r > 200 && g > 200 && b > 200) {
            return "§f";
         } else if ((double)brightness < 0.3) {
            return "§8";
         } else {
            return (double)brightness < 0.6 ? "§7" : "§7";
         }
      }
   }

   public String getFormattedTimestamp() {
      String var10000 = this.getColorPrefix();
      return var10000 + this.getTimestamp() + "§r";
   }

   public int getTimestampRGB() {
      return this.timestampColor.getRGB() | -16777216;
   }

   public boolean useCustomColorRendering() {
      return this.useCustomColor.isEnabled();
   }

   public boolean isHudVisible() {
      return false;
   }
}
