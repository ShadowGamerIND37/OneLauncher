package net.tgclient.hud.layout;

public final class DefaultHudLayout {
   private static final String[] TOP_RIGHT = new String[]{"Memory", "Clock", "DayCounter", "ServerInfo", "Block Overlay"};
   private static int bossRows;

   public static void setBossRows(int rows) {
      bossRows = Math.max(0, rows);
   }

   private DefaultHudLayout() {
   }

   public static boolean hasPosition(String name) {
      switch (name) {
         case "FPS":
         case "PingDisplay":
         case "Memory":
         case "Coordinates":
         case "Biome":
         case "SpeedHUD":
         case "DirectionHUD":
         case "Clock":
         case "DayCounter":
         case "ServerInfo":
         case "ServerTPS":
         case "PackDisplay":
         case "Keystrokes":
         case "CPSCounter":
         case "ComboCounter":
         case "ArmorHUD":
         case "Saturation":
         case "PotionHUD":
         case "ArrayList":
         case "ScoreboardMod":
         case "Notifications":
         case "ToolWarning":
         case "Sprint":
         case "ToggleSneak":
         case "Block Overlay":
         case "DamageIndicator":
            return true;
         default:
            return false;
      }
   }

   public static float scale(int width, int height) {
      return Math.max(0.5F, Math.min(1.5F, Math.min((float)width / 1280.0F, (float)height / 720.0F)));
   }

   public static int[] position(String name, int width, int height, int elementWidth, int elementHeight, float guiScale) {
      float scale = scale(width, height);
      int gap = Math.max(4, Math.round(6.0F * scale));
      int margin = gap * 2;
      int x = margin;
      int y = margin;
      int row = Math.round(17.0F * scale);
      int counterBottom = margin + row * 2 + gap;
      int bottomSafe = height - Math.round(64.0F * guiScale) - gap;
      if (!"FPS".equals(name) && !"ComboCounter".equals(name)) {
         if (!"ServerTPS".equals(name) && !"PingDisplay".equals(name)) {
            if ("DirectionHUD".equals(name)) {
               x = (width - elementWidth) / 2;
               y = topCenterY(height, guiScale, margin, gap);
            } else if ("PotionHUD".equals(name)) {
               y = counterBottom + gap * 2;
            } else if ("ArrayList".equals(name)) {
               x = margin + Math.round(180.0F * scale) + gap * 2;
               y = counterBottom + gap * 2;
            } else if ("ScoreboardMod".equals(name)) {
               x = width - margin - elementWidth;
               y = height / 2 - elementHeight * 2 / 3;
            } else if (!"Keystrokes".equals(name) && !"CPSCounter".equals(name)) {
               if (!"Coordinates".equals(name) && !"Biome".equals(name) && !"SpeedHUD".equals(name) && !"Sprint".equals(name) && !"ToggleSneak".equals(name)) {
                  if (!"PackDisplay".equals(name) && !"Notifications".equals(name)) {
                     if ("ArmorHUD".equals(name)) {
                        x = width - margin - elementWidth;
                        y = height - margin - elementHeight;
                     } else if ("Saturation".equals(name)) {
                        x = width / 2 + Math.round(10.0F * guiScale);
                        y = bottomSafe - Math.round(56.0F * scale) - gap * 3 - elementHeight;
                     } else if ("ToolWarning".equals(name)) {
                        x = width - margin - Math.round(180.0F * scale) - gap - elementWidth;
                        y = height - margin - elementHeight;
                     } else if ("DamageIndicator".equals(name)) {
                        x = margin;
                        y = counterBottom + gap * 3 + Math.round(86.0F * scale);
                     } else {
                        for(String previous : TOP_RIGHT) {
                           if (previous.equals(name)) {
                              break;
                           }

                           y += Math.round((float)("ServerInfo".equals(previous) ? 28 : 17) * scale) + gap;
                        }

                        x = width - margin - elementWidth;
                     }
                  } else {
                     x = width - margin - elementWidth;
                     y = height - margin - Math.round(86.0F * scale) - gap - elementHeight;
                     if ("Notifications".equals(name)) {
                        x -= Math.round(180.0F * scale) + gap;
                     }
                  }
               } else {
                  x = width / 2 + Math.round(40.0F * scale) - elementWidth;
                  y = bottomSafe - row - gap - elementHeight;
                  if ("Biome".equals(name)) {
                     y = bottomSafe - elementHeight;
                  }

                  if ("SpeedHUD".equals(name) || "Sprint".equals(name) || "ToggleSneak".equals(name)) {
                     x = width / 2 + Math.round(40.0F * scale) + gap;
                     y = bottomSafe - row - gap - Math.round(39.0F * scale);
                     if (!"SpeedHUD".equals(name)) {
                        y += row + gap;
                     }

                     if ("ToggleSneak".equals(name)) {
                        y += row + gap;
                     }
                  }
               }
            } else {
               int chatHeight = Math.round(130.0F * guiScale);
               y = height - chatHeight - margin - row;
               if ("Keystrokes".equals(name)) {
                  y -= elementHeight + gap;
               }
            }
         } else {
            x = margin + Math.round(164.0F * scale) + gap;
            if ("ServerTPS".equals(name)) {
               y = margin + row + gap;
            }
         }
      } else if ("ComboCounter".equals(name)) {
         y = margin + row + gap;
      }

      return point(x, y, width, height, elementWidth, elementHeight, margin);
   }

   private static int[] point(int x, int y, int width, int height, int w, int h, int margin) {
      return new int[]{Math.max(margin, Math.min(x, width - margin - w)), Math.max(margin, Math.min(y, height - margin - h))};
   }

   static int topCenterY(int height, float guiScale, int margin, int gap) {
      return bossRows == 0 ? margin : Math.min(height / 3, Math.round((float)(12 + bossRows * 19) * guiScale)) + gap;
   }
}
