package net.tgclient.hud.layout;

public final class ReadableHudLayout {
   private ReadableHudLayout() {
   }

   public static float referenceScale(String name) {
      switch (name) {
         case "FPS":
         case "PingDisplay":
         case "ServerTPS":
            return 3.6F;
         case "PotionHUD":
            return 3.5F;
         case "SpeedHUD":
            return 3.4F;
         case "ScoreboardMod":
            return 3.3F;
         case "ArmorHUD":
         case "CPSCounter":
         case "ComboCounter":
         case "Sprint":
            return 3.2F;
         case "Clock":
         case "ToggleSneak":
            return 3.0F;
         case "Coordinates":
         case "Biome":
         case "DayCounter":
            return 2.8F;
         case "DirectionHUD":
         case "Memory":
         case "Saturation":
            return 2.6F;
         case "Keystrokes":
            return 2.5F;
         case "ServerInfo":
         case "Block Overlay":
            return 2.4F;
         case "ToolWarning":
         case "ArrayList":
            return 2.3F;
         case "PackDisplay":
            return 2.0F;
         case "DamageIndicator":
            return 1.8F;
         case "Notifications":
            return 1.5F;
         default:
            return 2.0F;
      }
   }

   public static float viewportScale(int width, int height) {
      return Math.min((float)width / 1920.0F, (float)height / 1080.0F);
   }

   public static float scale(String name, int width, int height, int elementWidth, int elementHeight, float guiScale) {
      int[] slot = slot(name, width, height, guiScale);
      return Math.min(referenceScale(name) * viewportScale(width, height), Math.min((float)slot[2] / (float)Math.max(1, elementWidth), (float)slot[3] / (float)Math.max(1, elementHeight)));
   }

   public static int[] position(String name, int width, int height, int elementWidth, int elementHeight, float guiScale) {
      int[] slot = slot(name, width, height, guiScale);
      int x = slot[0];
      int y = slot[1];
      if ("DirectionHUD".equals(name)) {
         x = (width - elementWidth) / 2;
      } else if ((float)slot[0] > (float)width * 0.65F) {
         x += slot[2] - elementWidth;
      }

      if ("ArmorHUD".equals(name) || "ToolWarning".equals(name)) {
         y += slot[3] - elementHeight;
      }

      return new int[]{Math.max(0, Math.min(x, width - elementWidth)), Math.max(0, Math.min(y, height - elementHeight))};
   }

   private static int[] slot(String name, int width, int height, float guiScale) {
      int[] rect;
      switch (name) {
         case "FPS" -> rect = new int[]{18, 18, 590, 70};
         case "PingDisplay" -> rect = new int[]{1660, 18, 242, 70};
         case "ServerTPS" -> rect = new int[]{1350, 18, 290, 70};
         case "DirectionHUD" -> rect = new int[]{630, 18, 660, 90};
         case "ComboCounter" -> rect = new int[]{18, 105, 320, 55};
         case "Saturation" -> rect = new int[]{355, 105, 255, 55};
         case "Memory" -> rect = new int[]{1340, 105, 270, 55};
         case "PotionHUD" -> rect = new int[]{18, 180, 475, 470};
         case "Keystrokes" -> rect = new int[]{515, 180, 240, 320};
         case "CPSCounter" -> rect = new int[]{515, 520, 240, 70};
         case "DamageIndicator" -> rect = new int[]{515, 615, 240, 140};
         case "Notifications" -> rect = new int[]{515, 780, 240, 282};
         case "ArrayList" -> rect = new int[]{780, 180, 525, 305};
         case "SpeedHUD" -> rect = new int[]{1630, 105, 272, 55};
         case "Sprint" -> rect = new int[]{780, 590, 250, 55};
         case "ToggleSneak" -> rect = new int[]{1045, 590, 260, 55};
         case "Coordinates" -> rect = new int[]{780, 665, 525, 90};
         case "Biome" -> rect = new int[]{780, 775, 525, 40};
         case "Block Overlay" -> rect = new int[]{18, 675, 475, 215};
         case "ToolWarning" -> rect = new int[]{18, 915, 475, 147};
         case "ScoreboardMod" -> rect = new int[]{1340, 180, 562, 440};
         case "ArmorHUD" -> rect = new int[]{1690, 645, 212, 417};
         case "PackDisplay" -> rect = new int[]{1340, 645, 325, 417};
         case "ServerInfo" -> rect = new int[]{1340, 755, 325, 110};
         case "Clock" -> rect = new int[]{1340, 885, 325, 60};
         case "DayCounter" -> rect = new int[]{1340, 965, 325, 90};
         default -> rect = new int[]{18, 18, 1884, 1044};
      }

      float ratio = viewportScale(width, height);
      int left = Math.round(((float)width - 1920.0F * ratio) / 2.0F);

      for(int i = 0; i < 4; ++i) {
         rect[i] = Math.max(1, Math.round((float)rect[i] * ratio));
      }

      rect[0] += left;
      int compassTop = DefaultHudLayout.topCenterY(height, guiScale, Math.round(18.0F * ratio), Math.round(6.0F * ratio));
      if ("DirectionHUD".equals(name)) {
         rect[1] = compassTop;
      } else if (rect[0] >= left + Math.round(780.0F * ratio) && rect[0] <= left + Math.round(1305.0F * ratio)) {
         boolean upper = (float)rect[1] < 500.0F * ratio;
         float origin = (float)(upper ? 180 : 590) * ratio;
         float start = upper ? Math.max(origin, (float)compassTop + 100.0F * ratio) : Math.max(origin, (float)height / 2.0F + 50.0F * ratio);
         float end = upper ? Math.min(485.0F * ratio, (float)height / 2.0F - 40.0F * ratio) : Math.min(815.0F * ratio, (float)height - 64.0F * guiScale - 6.0F * ratio);
         float space = Math.max(1.0F, end - start) / ((float)(upper ? 305 : 225) * ratio);
         rect[1] = Math.round(start + ((float)rect[1] - origin) * space);
         rect[3] = Math.max(1, (int)((float)rect[3] * space));
      }

      return rect;
   }
}
