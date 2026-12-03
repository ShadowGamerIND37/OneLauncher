package pl.smpessentials.feature;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.class_11200;
import net.minecraft.class_11326;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_243;
import net.minecraft.class_268;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_408;
import net.minecraft.class_465;
import net.minecraft.class_634;
import net.minecraft.class_640;
import pl.smpessentials.Compat;
import pl.smpessentials.gui.Draw;
import pl.smpessentials.module.Modules;

public class LocatorHeads {
   public static final Map<String, Long> NAME_START = new HashMap();
   public static final Map<String, Boolean> NAME_FADE_IN = new HashMap();
   public static class_2960 skin;
   public static class_11200 waypoint;
   public static int teamColor = 16777215;
   public static String playerName;
   public static boolean hidden;

   public static boolean on() {
      return Modules.LOCATOR_HEADS.enabled;
   }

   public static void capture(class_1937 level, class_1297 camera, class_11200 tracked) {
      skin = null;
      playerName = null;
      teamColor = 16777215;
      hidden = false;
      waypoint = tracked;
      if (on()) {
         class_310 minecraft = class_310.method_1551();
         if (level != null && camera != null && minecraft.field_1687 != null) {
            class_634 connection = minecraft.method_1562();
            if (connection != null && !tracked.method_70763().left().isEmpty()) {
               class_640 info = connection.method_2871((UUID)tracked.method_70763().left().get());
               if (info != null) {
                  String name = info.method_2966().name();
                  if (!listed(name)) {
                     hidden = true;
                  } else if (Modules.LOCATOR_NEARBY.value && level.method_18470(info.method_2966().id()) == null) {
                     hidden = true;
                  } else {
                     playerName = name;
                     skin = info.method_52810().comp_1626().comp_3627();
                     class_268 team = level.method_8428().method_1164(name);
                     Integer color = team == null ? null : Compat.teamColor(team);
                     if (color != null) {
                        teamColor = color;
                     }

                  }
               }
            }
         } else {
            hidden = true;
         }
      }
   }

   public static boolean listed(String name) {
      int mode = Modules.LOCATOR_FILTER.index;
      if (mode == 0) {
         return true;
      } else {
         boolean inList = false;

         for(String entry : Modules.LOCATOR_PLAYERS.value.split("[,;:.]")) {
            if (entry.trim().equalsIgnoreCase(name)) {
               inList = true;
            }
         }

         return mode == 1 ? inList : !inList;
      }
   }

   public static boolean replaceIcon() {
      return on() && skin != null;
   }

   public static void drawHead(class_332 graphics, int x, int y, int width, int height) {
      class_310 minecraft = class_310.method_1551();
      class_1297 camera = minecraft.method_1560();
      if (waypoint != null && camera != null) {
         float distance = class_3532.method_15355((float)waypoint.method_70773(camera));
         class_11326 style = Compat.waypointStyles().method_71326(waypoint.method_70772().field_60166);
         float progress = 1.0F - class_3532.method_15355(class_3532.method_15363(distance / (float)style.comp_4192(), 0.0F, 1.0F));
         double size = Modules.LOCATOR_SIZE.value;
         int scaledWidth = (int)((double)class_3532.method_16439(progress, 500.0F, 1200.0F) * size);
         int scaledHeight = (int)((double)class_3532.method_16439(progress, 500.0F, 1200.0F) * size);
         Draw.push(graphics);
         Draw.scale(graphics, 0.01F, 0.01F);
         int left = x * 100 + 450 - scaledWidth / 2;
         int top = y * 100 + 450 - scaledHeight / 2;
         boolean hasTeam = teamColor != 16777215;
         boolean border = false;
         int borderColor = 16777215;
         if (Modules.LOCATOR_RENDER_HEADS.value && Modules.LOCATOR_BORDER.value) {
            if (Modules.LOCATOR_BORDER_STYLE.index == 0 && hasTeam) {
               border = true;
               borderColor = teamColor;
            } else if (Modules.LOCATOR_BORDER_STYLE.index == 1) {
               border = true;
               borderColor = Modules.LOCATOR_BORDER_COLOR.argb();
            }
         }

         if (Modules.LOCATOR_RENDER_HEADS.value) {
            if (border) {
               double[] thickness = new double[]{0.3, (double)0.5F, (double)1.0F, (double)2.0F};
               int bt = (int)(thickness[Modules.LOCATOR_BORDER_THICKNESS.index] * (double)100.0F);
               int color = borderColor | -16777216;
               graphics.method_25294(left - bt, top - bt, left + scaledWidth + bt, top, color);
               graphics.method_25294(left - bt, top + scaledHeight, left + scaledWidth + bt, top + scaledHeight + bt, color);
               graphics.method_25294(left - bt, top, left, top + scaledHeight, color);
               graphics.method_25294(left + scaledWidth, top, left + scaledWidth + bt, top + scaledHeight, color);
            }

            graphics.method_70845(skin, left, top, left + scaledWidth, top + scaledHeight, 0.125F, 0.25F, 0.125F, 0.25F);
            graphics.method_70845(skin, left, top, left + scaledWidth, top + scaledHeight, 0.625F, 0.75F, 0.125F, 0.25F);
         }

         Draw.pop(graphics);
         drawName(graphics, x, y, width, height, size, hasTeam);
         skin = null;
      }
   }

   public static void drawName(class_332 graphics, int x, int y, int width, int height, double size, boolean hasTeam) {
      String name = playerName;
      if (name != null) {
         int duration = 150;
         long now = System.currentTimeMillis();
         boolean show = showName();
         boolean animating = NAME_START.containsKey(name);
         if (show && !animating) {
            NAME_START.put(name, now);
            NAME_FADE_IN.put(name, true);
         } else if (!show && animating && Boolean.TRUE.equals(NAME_FADE_IN.get(name))) {
            float in = Math.min(1.0F, (float)(now - (Long)NAME_START.get(name)) / (float)duration);
            NAME_START.put(name, now - (long)((1.0F - in) * (float)duration));
            NAME_FADE_IN.put(name, false);
         }

         if (show || NAME_START.containsKey(name)) {
            float progress = Math.min(1.0F, (float)(now - (Long)NAME_START.getOrDefault(name, now)) / (float)duration);
            boolean fadeIn = (Boolean)NAME_FADE_IN.getOrDefault(name, true);
            float effective = fadeIn ? progress : 1.0F - progress;
            float eased = 1.0F - (float)Math.pow((double)(1.0F - effective), (double)3.0F);
            class_310 minecraft = class_310.method_1551();
            int var10000;
            if (Modules.LOCATOR_RENDER_HEADS.value) {
               var10000 = y - (int)((double)12.0F * size);
            } else {
               Objects.requireNonNull(minecraft.field_1772);
               var10000 = y + (height - 9) / 2;
            }

            int baseY = var10000;
            int textY = baseY + (int)(20.0F * (1.0F - eased));
            int textX = x + width / 2 - minecraft.field_1772.method_1727(name) / 2;
            int alpha = (int)(191.0F * eased);
            int rgb = 16777215;
            if (Modules.LOCATOR_BORDER.value) {
               if (Modules.LOCATOR_BORDER_STYLE.index == 0 && hasTeam) {
                  rgb = teamColor & 16777215;
               } else if (Modules.LOCATOR_BORDER_STYLE.index == 1) {
                  rgb = Modules.LOCATOR_BORDER_COLOR.argb() & 16777215;
               }
            }

            if (alpha > 0) {
               Draw.text(graphics, minecraft.field_1772, name, textX, textY, alpha << 24 | rgb, true);
            }

            if (!fadeIn && progress >= 1.0F) {
               NAME_START.remove(name);
               NAME_FADE_IN.remove(name);
            }

         }
      }
   }

   public static boolean showName() {
      boolean var10000;
      switch (Modules.LOCATOR_NAMES.index) {
         case 1 -> var10000 = true;
         case 2 -> var10000 = lookingAt();
         case 3 -> var10000 = class_310.method_1551().field_1690.field_1907.method_1434();
         default -> var10000 = false;
      }

      return var10000;
   }

   public static boolean lookingAt() {
      class_310 minecraft = class_310.method_1551();
      class_1297 camera = minecraft.method_1560();
      class_634 connection = minecraft.method_1562();
      if (waypoint != null && camera != null && connection != null && minecraft.field_1687 != null && !waypoint.method_70763().left().isEmpty()) {
         class_640 info = connection.method_2871((UUID)waypoint.method_70763().left().get());
         if (info == null) {
            return false;
         } else {
            class_1657 target = minecraft.field_1687.method_18470(info.method_2966().id());
            if (target == null) {
               return false;
            } else {
               class_243 direction = target.method_73189().method_1020(camera.method_73189()).method_1029();
               return camera.method_5828(1.0F).method_1026(direction) >= Math.cos(Math.toRadians((double)20.0F));
            }
         }
      } else {
         return false;
      }
   }

   public static void compass(class_332 graphics) {
      class_310 minecraft = class_310.method_1551();
      if (on() && Modules.LOCATOR_COMPASS.value && minecraft.field_1687 != null && minecraft.method_1560() != null) {
         if (Compat.screen() == null || Compat.screen() instanceof class_408 || Compat.screen() instanceof class_465) {
            float yaw = minecraft.method_1560().method_36454();
            int centerX = graphics.method_51421() / 2;
            int y = graphics.method_51443() - 31;
            boolean coordinates = Modules.LOCATOR_COMPASS_COORDS.value;
            direction(graphics, centerX, y, yaw, coordinates ? "+Z" : "S", 0.0F);
            direction(graphics, centerX, y, yaw, coordinates ? "-X" : "W", 90.0F);
            direction(graphics, centerX, y, yaw, coordinates ? "-Z" : "N", 180.0F);
            direction(graphics, centerX, y, yaw, coordinates ? "+X" : "E", 270.0F);
         }
      }
   }

   public static void direction(class_332 graphics, int centerX, int y, float yaw, String label, float angle) {
      float normalized = (yaw % 360.0F + 360.0F) % 360.0F;

      float diff;
      for(diff = angle - normalized; diff > 180.0F; diff -= 360.0F) {
      }

      while(diff < -180.0F) {
         diff += 360.0F;
      }

      float halfFov = 60.0F;
      if (!(Math.abs(diff) > halfFov)) {
         int x = centerX + (int)(diff / halfFov * 91.0F) - 2;
         int alpha = (int)((1.0F - Math.abs(diff) / halfFov * 0.5F) * 255.0F);
         int color = alpha << 24 | Modules.LOCATOR_COMPASS_COLOR.argb() & 16777215;
         class_327 font = class_310.method_1551().field_1772;
         if (Modules.LOCATOR_COMPASS_SHADOW.value) {
            int shadow = alpha << 24;
            Draw.text(graphics, font, label, x - 1, y, shadow, false);
            Draw.text(graphics, font, label, x + 1, y, shadow, false);
            Draw.text(graphics, font, label, x, y - 1, shadow, false);
            Draw.text(graphics, font, label, x, y + 1, shadow, false);
         }

         Draw.text(graphics, font, label, x, y, color, false);
      }
   }
}
