package net.tgclient.hud.gui;

import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.client.account.FriendsScreen;
import net.tgclient.hud.gui.screens.ClickGUIScreen;
import net.tgclient.hud.input.ClientPreferences;
import net.tgclient.hud.launcher.LauncherRenderer;
import net.tgclient.hud.layout.HudControls;
import net.tgclient.hud.layout.MenuPanelLayout;
import net.tgclient.hud.layout.ModPreviewLayout;
import net.tgclient.hud.layout.SettingsText;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;

@Environment(EnvType.CLIENT)
public final class MenuScreenChrome {
   public static void panel(class_332 graphics, int x, int y, int w, int h, int alpha) {
      int shadow = TgClientUI.withAlpha(0, alpha * 90 / 255);
      TgClientUI.roundedRect(graphics, x + 3, y + 5, w, h, 10, shadow);
      TgClientUI.roundedRect(graphics, x, y, w, h, 10, TgClientUI.withAlpha(-234025715, alpha * 242 / 255));
      TgClientUI.roundedOutline(graphics, x, y, w, h, 10, TgClientUI.withAlpha(-13421773, alpha));
   }

   public static void pushSocial(class_332 graphics) {
      DisplaySpace.push(graphics);
      float scale = FriendsScreen.contentScale();
      graphics.method_51448().scale(scale, scale);
   }

   private MenuScreenChrome() {
   }

   public static int[] bounds() {
      return ModPreviewLayout.menuBounds(DisplaySpace.width(), DisplaySpace.height(), ClickGUIScreen.minimumPanelWidthForControls());
   }

   public static int[] guiBounds() {
      return MenuPanelLayout.toGui(bounds(), DisplaySpace.nativeTextCompensationScale());
   }

   public static int[] guiCloseBounds() {
      return MenuPanelLayout.toGui(MenuPanelLayout.closeBounds(bounds()), DisplaySpace.nativeTextCompensationScale());
   }

   public static void paint(class_332 graphics, String label, String symbol, int mouseX, int mouseY) {
      int[] frame = bounds();
      DisplaySpace.push(graphics);
      panel(graphics, frame[0], frame[1], frame[2], frame[3], 255);
      header(graphics, frame[0], frame[1], frame[2], label, symbol, 255, DisplaySpace.mouseX((double)mouseX), DisplaySpace.mouseY((double)mouseY));
      DisplaySpace.pop(graphics);
   }

   public static void header(class_332 graphics, int x, int panelY, int width, String label, String symbol, int alpha, int mouseX, int mouseY) {
      class_327 font = class_310.method_1551().field_1772;
      int y = MenuPanelLayout.headerY(panelY);
      int w = 144;
      int h = 52;
      boolean navigation = label.equals("MOD MENU") || label.equals("PRESETS") || label.equals("SOCIAL") || label.equals("SETTINGS");
      MenuPanelLayout.tab((rx, ry, rw, rh, colorx) -> TgClientUI.rect(graphics, rx, ry, rw, rh, colorx), MenuPanelLayout.modulesBounds(x, panelY), !navigation || label.equals("MOD MENU"), mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h);
      if (navigation) {
         int[][] tabs = new int[][]{MenuPanelLayout.settingsBounds(x, panelY), MenuPanelLayout.presetsBounds(x, panelY), MenuPanelLayout.socialsBounds(x, panelY)};
         String[] symbols = new String[]{"\ue8b8", "\ue66b", "\ue8af"};
         String[] labels = new String[]{"SETTINGS", "PRESETS", "SOCIAL"};

         for(int i = 0; i < tabs.length; ++i) {
            int[] tab = tabs[i];
            boolean hover = HudControls.contains(tab, (double)mouseX, (double)mouseY);
            MenuPanelLayout.tab((rx, ry, rw, rh, colorx) -> TgClientUI.rect(graphics, rx, ry, rw, rh, colorx), tab, label.equals(labels[i]), hover);
            centered(graphics, TgClientFonts.filledMaterialSymbol(symbols[i]), tab[0] + tab[2] / 2, tab[1] + tab[3] / 2 + 2, 2.0F, -723724);
         }
      }

      class_2561 icon = TgClientFonts.filledMaterialSymbol(!navigation && !label.equals("MODULE SETTINGS") ? symbol : "\ue871");
      class_2561 text = TgClientFonts.strong(!navigation && !label.equals("MODULE SETTINGS") ? label : "MOD MENU");
      int iconWidth = Math.max(1, Math.round((float)font.method_27525(icon) * 1.5F));
      float labelScale = TgClientFonts.strongScale();
      int labelWidth = Math.round((float)font.method_27525(text) * labelScale);
      int contentX = x + (w - iconWidth - 8 - labelWidth) / 2;
      int color = TgClientUI.withAlpha(-723724, alpha);
      centered(graphics, icon, contentX + iconWidth / 2, y + h / 2 + 3, 1.5F, color);
      centered(graphics, text, contentX + iconWidth + 8 + labelWidth / 2, y + h / 2, labelScale, color);
      int[] close = MenuPanelLayout.closeBounds(new int[]{x, panelY, width, 0});
      boolean hover = mouseX >= close[0] && mouseX <= close[0] + close[2] && mouseY >= close[1] && mouseY <= close[1] + close[3];
      TgClientUI.button(graphics, close[0], close[1], close[2], close[3], false, hover);
      centered(graphics, TgClientFonts.strong("×"), close[0] + close[2] / 2, close[1] + close[3] / 2, 2.0F, color);
   }

   public static void tooltip(class_332 graphics, int x, int y, int mouseX, int mouseY) {
      if (ClientPreferences.flag("tooltips", true)) {
         int[][] tabs = new int[][]{MenuPanelLayout.settingsBounds(x, y), MenuPanelLayout.presetsBounds(x, y), MenuPanelLayout.socialsBounds(x, y)};
         String[] labels = new String[]{"Settings", "Presets", "Socials"};

         for(int i = 0; i < tabs.length; ++i) {
            if (HudControls.contains(tabs[i], (double)mouseX, (double)mouseY)) {
               LauncherRenderer.renderTopBarTooltip(graphics, class_310.method_1551().field_1772, labels[i], tabs[i][0] + tabs[i][2] / 2, tabs[i][1] + tabs[i][3] + 6);
            }
         }

      }
   }

   public static void pageHeader(class_332 graphics, int x, int y, int width, String title, String subtitle, String symbol) {
      pageHeader(graphics, x, y, width, title, subtitle, symbol, 0);
   }

   public static void pageHeader(class_332 graphics, int x, int y, int width, String title, String subtitle, String symbol, int reservedRight) {
      centered(graphics, TgClientFonts.filledMaterialSymbol(symbol), x + 36, y + 31, 1.8F, -723724);
      class_327 font = class_310.method_1551().field_1772;
      float scale = TgClientFonts.bodyScale();
      drawHeaderText(graphics, title, x + 60, y + 18, scale, -723724);
      String fitted = SettingsText.fit(subtitle, Math.max(1, width - 84 - reservedRight), (text) -> Math.round((float)font.method_27525(TgClientFonts.body(text)) * scale));
      drawHeaderText(graphics, fitted, x + 60, y + 46, scale, -7303024);
      graphics.method_25294(x + 1, y + 75, x + width - 1, y + 76, -13421773);
   }

   private static void drawHeaderText(class_332 graphics, String text, int x, int y, float scale, int color) {
      graphics.method_51448().pushMatrix();
      graphics.method_51448().translate((float)x, (float)y);
      graphics.method_51448().scale(scale, scale);
      graphics.method_51448().translate((float)(-x), (float)(-y));
      graphics.method_51439(class_310.method_1551().field_1772, TgClientFonts.body(text), x, y, color, false);
      graphics.method_51448().popMatrix();
   }

   private static void centered(class_332 graphics, class_2561 text, int centerX, int centerY, float scale, int color) {
      class_327 font = class_310.method_1551().field_1772;
      float x = (float)centerX - (float)font.method_27525(text) * scale / 2.0F;
      float var10000 = (float)centerY;
      Objects.requireNonNull(font);
      float y = var10000 - 9.0F * scale / 2.0F;
      graphics.method_51448().pushMatrix();
      graphics.method_51448().translate(x, y);
      graphics.method_51448().scale(scale, scale);
      graphics.method_51448().translate(-x, -y);
      graphics.method_51439(font, text, Math.round(x), Math.round(y), color, false);
      graphics.method_51448().popMatrix();
   }
}
