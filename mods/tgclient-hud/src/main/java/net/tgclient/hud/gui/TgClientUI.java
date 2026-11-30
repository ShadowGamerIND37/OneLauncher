package net.tgclient.hud.gui;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.layout.HudAlignment;
import net.tgclient.hud.layout.HudControls;
import net.tgclient.hud.layout.HudEditorLabel;
import net.tgclient.hud.layout.HudPanel;
import net.tgclient.hud.layout.HudTextFormat;
import net.tgclient.hud.layout.SquarePanel;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.render.Theme;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_5481;

@Environment(EnvType.CLIENT)
public final class TgClientUI {
   public static final int OVERLAY = -1207959552;
   public static final int PANEL = -234025715;
   public static final int PANEL_SOFT = -434760170;
   public static final int CARD = -652863978;
   public static final int CARD_HOVER = -434233826;
   public static final int BUTTON = -434760170;
   public static final int BUTTON_HOVER = -265935322;
   public static final int RED = -11633665;
   public static final int RED_HOVER = -4426718;
   public static final int GREEN = -15511009;
   public static final int GREEN_HOVER = -15243738;
   public static final int GREEN_TEXT = -8658034;
   public static final int BORDER = -13421773;
   public static final int TEXT = -723724;
   public static final int TEXT_SOFT = -4671304;
   public static final int TEXT_MUTED = -7303024;
   public static final int TEXT_DIM = -9934744;
   public static final int WHITE_ICON = -1;
   public static final int HUD_SURFACE = -1726605802;
   public static final int HUD_SURFACE_STRONG = -1726605802;
   public static final int HUD_BORDER = 1725422816;
   public static final int HUD_BORDER_SOFT = 1154997472;
   public static final int HUD_TEXT = -1;
   public static final int HUD_TEXT_MUTED = -1;
   private static final Map<String, String> ICONS = new HashMap();

   private TgClientUI() {
   }

   private static void put(String moduleName, String fileName) {
      ICONS.put(moduleName, fileName);
   }

   public static class_2960 icon(Module module) {
      String file = (String)ICONS.getOrDefault(module.getName().toLowerCase(Locale.ROOT), "ui-scaling.png");
      return DisplaySpace.texture(class_2960.method_60655("tgclient-hud", "textures/gui/icons/" + file));
   }

   public static int withAlpha(int color, int alpha) {
      return color & 16777215 | (alpha & 255) << 24;
   }

   public static class_5481 hudTextColor(class_5481 text, int color) {
      return (sink) -> text.accept((index, style, codePoint) -> sink.accept(index, style.method_36139(color & 16777215), codePoint));
   }

   public static int blend(int a, int b, float t) {
      t = Math.max(0.0F, Math.min(1.0F, t));
      int aa = a >> 24 & 255;
      int ar = a >> 16 & 255;
      int ag = a >> 8 & 255;
      int ab = a & 255;
      int ba = b >> 24 & 255;
      int br = b >> 16 & 255;
      int bg = b >> 8 & 255;
      int bb = b & 255;
      return (int)((float)aa + (float)(ba - aa) * t) << 24 | (int)((float)ar + (float)(br - ar) * t) << 16 | (int)((float)ag + (float)(bg - ag) * t) << 8 | (int)((float)ab + (float)(bb - ab) * t);
   }

   public static void rect(class_332 graphics, int x, int y, int w, int h, int color) {
      graphics.method_25294(x, y, x + w, y + h, color);
   }

   public static void primaryButton(class_332 graphics, int x, int y, int w, int h, boolean hovered) {
      Theme.primaryButton((rx, ry, rw, rh, color) -> rect(graphics, rx, ry, rw, rh, color), x, y, w, h, hovered);
   }

   public static void button(class_332 graphics, int x, int y, int w, int h, boolean primary, boolean hovered) {
      if (primary) {
         primaryButton(graphics, x, y, w, h, hovered);
      } else {
         roundedRect(graphics, x, y, w, h, 4, hovered ? -265935322 : -434760170);
         roundedOutline(graphics, x, y, w, h, 4, hovered ? 1716419583 : -13421773);
      }

   }

   public static void squareRect(class_332 graphics, int x, int y, int w, int h, int legacyInset, int color) {
      SquarePanel.fill((rx, ry, rw, rh, c) -> rect(graphics, rx, ry, rw, rh, c), x, y, w, h, legacyInset, color);
   }

   public static void borderedSquareRect(class_332 graphics, int x, int y, int w, int h, int legacyInset, int fillColor, int borderColor) {
      squareRect(graphics, x, y, w, h, legacyInset, borderColor);
      if (w > 2 && h > 2) {
         squareRect(graphics, x + 1, y + 1, w - 2, h - 2, Math.max(0, legacyInset - 1), fillColor);
      }

   }

   public static void roundedRect(class_332 graphics, int x, int y, int w, int h, int radius, int color) {
      int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));
      graphics.method_25294(x + r, y, x + w - r, y + h, color);
      graphics.method_25294(x, y + r, x + w, y + h - r, color);

      for(int i = 0; i < r; ++i) {
         int dx = r - i;
         graphics.method_25294(x + dx, y + i, x + w - dx, y + i + 1, color);
         graphics.method_25294(x + dx, y + h - i - 1, x + w - dx, y + h - i, color);
      }

   }

   public static void outline(class_332 graphics, int x, int y, int w, int h, int color) {
      graphics.method_25294(x, y, x + w, y + 1, color);
      graphics.method_25294(x, y + h - 1, x + w, y + h, color);
      graphics.method_25294(x, y, x + 1, y + h, color);
      graphics.method_25294(x + w - 1, y, x + w, y + h, color);
   }

   public static void roundedOutline(class_332 graphics, int x, int y, int w, int h, int radius, int color) {
      int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));
      graphics.method_25294(x + r, y, x + w - r, y + 1, color);
      graphics.method_25294(x + r, y + h - 1, x + w - r, y + h, color);
      graphics.method_25294(x, y + r, x + 1, y + h - r, color);
      graphics.method_25294(x + w - 1, y + r, x + w, y + h - r, color);

      for(int i = 0; i < r; ++i) {
         int dx = r - i;
         graphics.method_25294(x + dx, y + i, x + dx + 1, y + i + 1, color);
         graphics.method_25294(x + w - dx - 1, y + i, x + w - dx, y + i + 1, color);
         graphics.method_25294(x + dx, y + h - i - 1, x + dx + 1, y + h - i, color);
         graphics.method_25294(x + w - dx - 1, y + h - i - 1, x + w - dx, y + h - i, color);
      }

   }

   public static void borderedRoundedRect(class_332 graphics, int x, int y, int w, int h, int radius, int fillColor, int borderColor) {
      roundedRect(graphics, x, y, w, h, radius, borderColor);
      if (w > 2 && h > 2) {
         roundedRect(graphics, x + 1, y + 1, w - 2, h - 2, Math.max(0, radius - 1), fillColor);
      }

   }

   public static void hudPanel(class_332 graphics, int x, int y, int w, int h) {
      hudPanel(graphics, x, y, w, h, 153);
   }

   public static void hudPanel(class_332 graphics, int x, int y, int w, int h, int opacity) {
      hudPanelColored(graphics, x, y, w, h, withAlpha(-1726605802, opacity));
   }

   public static void hudPanelColored(class_332 graphics, int x, int y, int w, int h, int color) {
      float guiScale = (float)class_310.method_1551().method_22683().method_4495();
      float pixels = graphics.method_51448().m00() * guiScale;
      float originX = graphics.method_51448().m20() * guiScale;
      float originY = graphics.method_51448().m21() * guiScale;
      int[] bounds = HudPanel.pixelBounds(x, y, w, h, pixels, originX, originY, DisplaySpace.pixelScale());
      graphics.method_51448().pushMatrix();
      graphics.method_51448().identity().scale(1.0F / guiScale, 1.0F / guiScale);
      HudPanel.draw((rx, ry, rw, rh, c) -> rect(graphics, rx, ry, rw, rh, c), bounds[0], bounds[1], bounds[2], bounds[3], color, HudPanel.thinStroke(withAlpha(1440210144, Math.min(85, color >>> 24))), Math.round(3.0F * pixels));
      graphics.method_51448().popMatrix();
   }

   public static void hudSelection(class_332 graphics, int[] bounds, boolean selected, boolean hovered) {
      float pixels = graphics.method_51448().m00() * (float)class_310.method_1551().method_22683().method_4495();
      graphics.method_51448().pushMatrix();
      graphics.method_51448().scale(1.0F / pixels, 1.0F / pixels);
      int[] physical = new int[]{Math.round((float)bounds[0] * pixels), Math.round((float)bounds[1] * pixels), Math.round((float)bounds[2] * pixels), Math.round((float)bounds[3] * pixels)};
      HudControls.selectionOutline((x, y, w, h, c) -> rect(graphics, x, y, w, h, c), physical, selected, hovered);
      graphics.method_51448().popMatrix();
      if (selected) {
         HudControls.selectionHandles((x, y, w, h, c) -> rect(graphics, x, y, w, h, c), bounds);
      }

   }

   public static void hudGuide(class_332 graphics, int position, boolean vertical, int extent) {
      float pixels = graphics.method_51448().m00() * (float)class_310.method_1551().method_22683().method_4495();
      graphics.method_51448().pushMatrix();
      graphics.method_51448().scale(1.0F / pixels, 1.0F / pixels);
      int p = Math.round((float)position * pixels);
      int length = Math.round((float)extent * pixels);
      HudAlignment.drawGuide((x, y, w, h, c) -> rect(graphics, x, y, w, h, c), p, vertical, length);
      graphics.method_51448().popMatrix();
   }

   public static void hudEditorLabel(class_332 graphics, class_327 font, String name, HudEditorLabel label, int[] bounds, int[]... obstacles) {
      float scale = 1.5F;
      int var10001 = Math.max(1, (int)((float)bounds[2] / scale));
      Objects.requireNonNull(font);
      List<String> lines = HudEditorLabel.lines(name, var10001, font::method_1727);
      int textWidth = 0;

      for(String line : lines) {
         textWidth = Math.max(textWidth, font.method_1727(line));
      }

      int var10002 = (int)Math.ceil((double)((float)(textWidth + 1) * scale));
      Objects.requireNonNull(font);
      int[] position = label.place(bounds, var10002, (int)Math.ceil((double)((float)(9 * lines.size()) * scale)), obstacles);
      if (position != null) {
         graphics.method_51448().pushMatrix();
         graphics.method_51448().translate((float)position[0], (float)position[1]);
         graphics.method_51448().scale(scale, scale);

         for(int i = 0; i < lines.size(); ++i) {
            String var13 = (String)lines.get(i);
            Objects.requireNonNull(font);
            graphics.method_51433(font, var13, 0, i * 9, -1, true);
         }

         graphics.method_51448().popMatrix();
      }
   }

   public static void hudPanelStrong(class_332 graphics, int x, int y, int w, int h) {
      hudPanel(graphics, x, y, w, h);
   }

   public static void hudText(class_332 graphics, class_327 font, String text, int x, int y, int color, boolean shadow) {
      hudText(graphics, font, text, x, y, color, shadow, 153);
   }

   public static void hudText(class_332 graphics, class_327 font, String text, int x, int y, int color, boolean shadow, int opacity) {
      int cleanWidth = font.method_1727(text.replaceAll("§.", ""));
      hudPanel(graphics, x - 5, y - 4, cleanWidth + 10, 17, opacity);
      graphics.method_51433(font, HudTextFormat.white(text), x, y, color, shadow);
   }

   public static void hudTwoLine(class_332 graphics, class_327 font, String primary, String secondary, int x, int y, int primaryColor, int secondaryColor) {
      hudTwoLine(graphics, font, primary, secondary, x, y, primaryColor, secondaryColor, 153);
   }

   public static void hudTwoLine(class_332 graphics, class_327 font, String primary, String secondary, int x, int y, int primaryColor, int secondaryColor, int opacity) {
      int width = Math.max(font.method_1727(primary), font.method_1727(secondary));
      hudPanel(graphics, x - 5, y - 4, width + 10, 28, opacity);
      graphics.method_51433(font, HudTextFormat.white(primary), x, y, primaryColor, true);
      graphics.method_51433(font, HudTextFormat.white(secondary), x, y + 11, secondaryColor, true);
   }

   static {
      put("armorhud", "armor-status.png");
      put("arraylist", "tablist.png");
      put("autogg", "toast-cpmtrpl.png");
      put("autotext", "autotext.png");
      put("biome", "horses.png");
      put("block overlay", "block-overlay-.png");
      put("chattimestamps", "custom-chat.png");
      put("clock", "stopwatch.png");
      put("combocounter", "combo-display.png");
      put("cosmetics", "playermodel.png");
      put("coordinates", "coordinates.png");
      put("cpscounter", "cps.png");
      put("crosshair", "crosshair.png");
      put("damageindicator", "damage-indicator.png");
      put("daycounter", "playtime.png");
      put("directionhud", "direction-.png");
      put("fps", "fps.png");
      put("fullbright", "brightness.png");
      put("guisettings", "ui-scaling.png");
      put("hitbox", "hitbox.png");
      put("keystrokes", "keystokes.png");
      put("memory", "system-resources.png");
      put("motion blur", "motion-blur.png");
      put("nametagicon", "playermodel.png");
      put("nobossbar", "hearts.png");
      put("nohurtcam", "hit-indicator.png");
      put("notifications", "toast-cpmtrpl.png");
      put("packdisplay", "pack-display.png");
      put("particles", "color-saturarion.png");
      put("pingdisplay", "ping.png");
      put("servertps", "server-adress.png");
      put("pingoverlay", "ping.png");
      put("potionhud", "potion.png");
      put("saturation", "saturation.png");
      put("scoreboardmod", "scoreboard.png");
      put("serverinfo", "server-adress.png");
      put("speedhud", "speed-meter.png");
      put("sprint", "toggle-sprint.png");
      put("timechanger", "nightmode.png");
      put("togglesneak", "toggle-sprint.png");
      put("toolwarning", "tooltips.png");
      put("waypoints", "direction-.png");
      put("zoom", "fov.png");
   }
}
