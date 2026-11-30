package net.tgclient.hud.launcher;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.core.account.SocialNotifications;
import net.tgclient.hud.gui.DisplaySpace;
import net.tgclient.hud.gui.TgClientFonts;
import net.tgclient.hud.gui.TgClientUI;
import net.tgclient.hud.input.ClientPreferences;
import net.tgclient.hud.layout.MenuIconButton;
import net.minecraft.class_10799;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;

@Environment(EnvType.CLIENT)
public final class LauncherRenderer {
   static final String DOMAIN = "tgclient-hud";
   static final String TITLE_DIR = "textures/gui/title/";
   private static final int TOP_Y = 32;
   private static final int TOP_RIGHT = 42;
   private static final int ICON_SQ = 52;
   private static final int GAP = 14;
   private static final int AVATAR_SZ = 34;
   private static final int PILL_PAD_L = 14;
   private static final int PILL_PAD_R = 18;
   private static final int AVATAR_TEXT_GAP = 14;
   private static final class_2960 TG_SETTINGS_ICON = class_2960.method_60655("tgclient-hud", "textures/gui/tgicon_white.png");
   private static final class_2960 MC_LOGO_ICON = class_2960.method_60655("tgclient-hud", "textures/gui/mc_logo.png");
   private static final int TG_SETTINGS_ICON_TEXTURE_SIZE = 96;
   private static final String SKIN_TOGGLE_ID = "launcher_skin_toggle";
   private static final int FLASHBACK_ICON_TEXTURE_SIZE = 16;
   private static final class_2960 FLASHBACK_REPLAYS_ICON = class_2960.method_60655("flashback", "icon_pixelated.png");
   private static final class_2960 FLASHBACK_START_ICON = class_2960.method_60655("flashback", "icon_pixelated_start.png");
   private static final class_2960 FLASHBACK_FINISH_ICON = class_2960.method_60655("flashback", "icon_pixelated_finish.png");
   private static final class_2960 FLASHBACK_PAUSE_ICON = class_2960.method_60655("flashback", "icon_pixelated_pause.png");
   private static final class_2960 FLASHBACK_CANCEL_ICON = class_2960.method_60655("flashback", "icon_pixelated_cancel.png");
   static final int MAIN_BTN_W = 120;
   static final int MAIN_BTN_H = 23;
   private static final int MAIN_SPACING_TIGHT = 25;
   private static final int LOGO_W = 108;
   private static final int LOGO_H = 36;
   private static final int QUIT_W = 90;
   private static final int QUIT_H = 23;
   private static final float PRIMARY_UI_SCALE = 3.0F;
   private static final float CHROME_UI_SCALE = 1.25F;
   private static final float USERNAME_TEXT_SCALE = 2.0F;
   private static final boolean SHOW_COIN_CHECK_IN = false;
   private static final float LAUNCHER_TEXT_SCALE = 2.0F;
   private static final int BUTTON_BG = -15329770;
   private static final int BUTTON_BORDER = -13421773;
   private static final int BUTTON_HOVER_LEFT = -533046564;
   private static final int BUTTON_HOVER_RIGHT = -15329770;
   private static final int BUTTON_HOVER_BORDER = 1716419583;
   private static final int BUTTON_TEXT = -460552;
   private static final float MATERIAL_SYMBOL_VISUAL_Y_OFFSET = 2.0F;
   private static final float TOP_BAR_ICON_SCALE = 2.35F;
   private static final Map<String, String> topBarLabels = new LinkedHashMap();
   private static final Map<String, String> topBarSymbols = new LinkedHashMap();
   private static final Map<String, int[]> regions;
   private static final int[][] CORNER_INSETS;

   private LauncherRenderer() {
   }

   public static String getClickedButton(int mx, int my) {
      for(Map.Entry<String, int[]> e : regions.entrySet()) {
         if (!((String)e.getKey()).equals("joindiscord1") || ClientPreferences.flag("show_discord_banner", true)) {
            int[] r = (int[])e.getValue();
            if (mx >= r[0] && mx <= r[0] + r[2] && my >= r[1] && my <= r[1] + r[3]) {
               return (String)e.getKey();
            }
         }
      }

      return null;
   }

   public static boolean isSkinToggleClicked(int screenW, int screenH, int mouseX, int mouseY) {
      int[] bounds = skinToggleBounds(screenW, screenH);
      return isHovered(bounds[0], bounds[1], bounds[2], bounds[3], mouseX, mouseY);
   }

   public static boolean isDiscordClicked(int screenW, int screenH, int mouseX, int mouseY) {
      if (!ClientPreferences.flag("show_discord_banner", true)) {
         return false;
      } else {
         int[] bounds = discordBounds(screenW, screenH);
         return isHovered(bounds[0], bounds[1], bounds[2], bounds[3], mouseX, mouseY);
      }
   }

   public static void render(class_332 g, class_327 font, int screenW, int screenH, int mouseX, int mouseY) {
      regions.clear();
      float s = launcherScale(screenW, screenH);
      float chrome = chromeScale(s);
      g.method_25294(0, 0, screenW, screenH, 1376389644);
      int centerX = screenW / 2;
      int centerY = screenH / 2;
      int sideW = sc(300, chrome);
      int sideCoinH = (int)((double)sideW * (double)374.0F / (double)1446.0F);
      int sideDiscH = (int)((double)sideW * (double)967.0F / (double)1446.0F);
      int sideGap = sc(14, chrome);
      int sideXu = screenW - sc(42, chrome) - sideW;
      int bottomY = screenH - sc(42, chrome);
      int discY = bottomY - sideDiscH;
      int coinY = discY - sideGap - sideCoinH;
      renderDiscordPanel(g, sideXu, discY, sideW, sideDiscH, mouseX, mouseY);
      class_2960 logoId = DisplaySpace.texture(class_2960.method_60655("tgclient-hud", "textures/gui/title-tgclient-logo.png"));
      int logoW = buttonDrawW(108, s);
      int logoH = buttonDrawH(36, s);
      drawLogoGlow(g, centerX - logoW / 2, centerY - buttonDrawH(95, s), logoW, logoH);
      g.method_25302(class_10799.field_56883, logoId, centerX - logoW / 2, centerY - buttonDrawH(95, s), 0.0F, 0.0F, logoW, logoH, 510, 161, 510, 161);
      int mainBtnW = buttonDrawW(120, s);
      int mainBtnH = buttonDrawH(23, s);
      int mainSpacing = buttonDrawH(25, s);
      int btnX = centerX - mainBtnW / 2;
      int startY = centerY - buttonDrawH(40, s);
      reg("singleplayer", btnX, startY, mainBtnW, mainBtnH);
      renderLauncherTextButton(g, font, btnX, startY, mainBtnW, mainBtnH, "Singleplayer", "\uf0d3", false, mouseX, mouseY);
      reg("multiplayer", btnX, startY + mainSpacing, mainBtnW, mainBtnH);
      renderLauncherTextButton(g, font, btnX, startY + mainSpacing, mainBtnW, mainBtnH, "Multiplayer", "\uea21", false, mouseX, mouseY);
      reg("skins", btnX, startY + mainSpacing * 2, mainBtnW, mainBtnH);
      renderLauncherTextButton(g, font, btnX, startY + mainSpacing * 2, mainBtnW, mainBtnH, "Cosmetics", "\uf19e", false, mouseX, mouseY);
      int storeIndex = 3;
      reg("modmenu", btnX, startY + mainSpacing * 3, mainBtnW, mainBtnH);
      renderLauncherTextButton(g, font, btnX, startY + mainSpacing * 3, mainBtnW, mainBtnH, "Mods", "\ue5c3", false, mouseX, mouseY);
      storeIndex = 4;
      reg("store", btnX, startY + mainSpacing * storeIndex, mainBtnW, mainBtnH);
      renderLauncherTextButton(g, font, btnX, startY + mainSpacing * storeIndex, mainBtnW, mainBtnH, "Store", "\uea12", true, mouseX, mouseY);
      if (OptionalMenuIntegrations.isFlashbackReplaysAvailable()) {
         int replayX = btnX + mainBtnW + buttonDrawW(4, s);
         int replayY = startY + mainSpacing * 2;
         renderExternalIconButton(g, font, "flashback_replays", "Open Replays", FLASHBACK_REPLAYS_ICON, replayX, replayY, mainBtnH, mouseX, mouseY);
      }

      int quitW = buttonDrawW(90, s);
      int quitH = buttonDrawH(23, s);
      int quitX = centerX - quitW / 2;
      int quitY = startY + mainSpacing * (storeIndex + 2);
      reg("quit", quitX, quitY, quitW, quitH);
      renderQuitButton(g, font, quitX, quitY, quitW, quitH, mouseX, mouseY);
      String ver = "TgClient HUD 1.0.72 | MC 1.21.11 | a4a3d8df";
      int verX = quitX + quitW / 2;
      int verY = quitY + quitH + buttonDrawH(6, s);
      int tw = font.method_1727(ver);
      g.method_51448().pushMatrix();
      g.method_51448().translate((float)verX, (float)verY);
      g.method_51448().scale(1.3F, 1.3F);
      g.method_51448().translate((float)(-verX), (float)(-verY));
      g.method_51433(font, ver, verX - tw / 2, verY, -7829368, false);
      g.method_51448().popMatrix();
      renderTopBar(g, font, screenW, chrome, mouseX, mouseY);
   }

   public static void renderPause(class_332 g, class_327 font, int screenW, int screenH, int mouseX, int mouseY) {
      regions.clear();
      float s = launcherScale(screenW, screenH);
      float chrome = chromeScale(s);
      g.method_25294(0, 0, screenW, screenH, -1375731712);
      drawMenuBackdrop(g, screenW, screenH);
      int centerX = screenW / 2;
      int centerY = screenH / 2;
      class_2960 logoId = DisplaySpace.texture(class_2960.method_60655("tgclient-hud", "textures/gui/title-tgclient-logo.png"));
      int logoW = buttonDrawW(108, s);
      int logoH = buttonDrawH(36, s);
      drawLogoGlow(g, centerX - logoW / 2, centerY - buttonDrawH(99, s), logoW, logoH);
      g.method_25302(class_10799.field_56883, logoId, centerX - logoW / 2, centerY - buttonDrawH(99, s), 0.0F, 0.0F, logoW, logoH, 510, 161, 510, 161);
      int mainBtnW = buttonDrawW(120, s);
      int mainBtnH = buttonDrawH(23, s);
      int mainSpacing = buttonDrawH(25, s);
      int btnX = centerX - mainBtnW / 2;
      int startY = centerY - buttonDrawH(52, s);
      pauseTextBtn(g, font, "pause_backtogame", "Back to Game", "\ue5c4", false, btnX, startY, mainBtnW, mainBtnH, mouseX, mouseY);
      pauseTextBtn(g, font, "pause_tgclient_settings", "Fast Settings", "\ue566", false, btnX, startY + mainSpacing, mainBtnW, mainBtnH, mouseX, mouseY);
      pauseTextBtn(g, font, "pause_store", "Store", "\uea12", true, btnX, startY + mainSpacing * 2, mainBtnW, mainBtnH, mouseX, mouseY);
      pauseTextBtn(g, font, "pause_options", "Options", "\ue8b8", false, btnX, startY + mainSpacing * 3, mainBtnW, mainBtnH, mouseX, mouseY);
      int nextButtonIndex = 4;
      if (canOpenToLan()) {
         pauseTextBtn(g, font, "pause_open_to_lan", "Open to LAN", "\uea21", false, btnX, startY + mainSpacing * nextButtonIndex++, mainBtnW, mainBtnH, mouseX, mouseY);
      }

      pauseTextBtn(g, font, "pause_modmenu", "Mods", "\ue5c3", false, btnX, startY + mainSpacing * nextButtonIndex++, mainBtnW, mainBtnH, mouseX, mouseY);
      pauseTextBtn(g, font, "pause_disconnect", "Disconnect", "\ue9ba", false, btnX, startY + mainSpacing * nextButtonIndex, mainBtnW, mainBtnH, mouseX, mouseY);
      renderFlashbackPauseControls(g, font, btnX + mainBtnW + buttonDrawW(4, s), startY + mainSpacing, mainBtnH, mouseX, mouseY);
      int brSq = sc(52, s);
      int brGap = sc(14, s);
      int brPad = sc(42, s) * 2;
      int brRight = screenW - brPad;
      int brY = screenH - brPad - brSq;
      int brX = pauseBottomBtn(g, font, "pause_minecraftfolder", "Minecraft Folder", "\ue2c8", brRight, brY, brSq, mouseX, mouseY) - brGap;
      brX = pauseBottomBtn(g, font, "pause_player_reporting", "Player Reporting", "\ue160", brX, brY, brSq, mouseX, mouseY) - brGap;
      brX = pauseBottomBtn(g, font, "pause_statistics", "Statistics", "\ue26b", brX, brY, brSq, mouseX, mouseY) - brGap;
      pauseBottomBtn(g, font, "pause_advancements", "Advancements", "\uea23", brX, brY, brSq, mouseX, mouseY);
      renderTopBar(g, font, screenW, chrome, mouseX, mouseY);
   }

   private static boolean canOpenToLan() {
      return class_310.method_1551().method_1576() != null && !class_310.method_1551().method_1576().method_3860();
   }

   private static void renderTopBar(class_332 g, class_327 font, int screenW, float s, int mouseX, int mouseY) {
      int y = sc(32, s);
      int sq = sc(52, s);
      int gap = sc(14, s);
      int rightEdge = screenW - sc(42, s);
      int toggleX = rightEdge - sq;
      renderSkinToggle(g, font, screenW, DisplaySpace.height(), mouseX, mouseY);
      int cx = toggleX - gap;
      cx = iconBtn(g, "box", cx, y, sq, mouseX, mouseY) - gap;
      cx = iconBtn(g, "diamond", cx, y, sq, mouseX, mouseY) - gap;
      cx = iconBtn(g, "settings", cx, y, sq, mouseX, mouseY) - gap;
      cx = iconBtn(g, "camera", cx, y, sq, mouseX, mouseY) - gap;
      cx = iconBtn(g, "chat", cx, y, sq, mouseX, mouseY) - gap;
      cx = iconBtn(g, "window", cx, y, sq, mouseX, mouseY) - gap;
      String user = getUserName();
      int avatarSz = sc(34, s);
      int padL = sc(14, s);
      int padR = sc(18, s);
      int textGap = sc(14, s);
      int userTextW = Math.round((float)font.method_1727(user) * 2.0F);
      Objects.requireNonNull(font);
      int userTextH = Math.round(9.0F * 2.0F);
      int profW = padL + avatarSz + textGap + userTextW + padR;
      int profX = cx - profW;
      reg("profile", profX, y, profW, sq);
      boolean ph = isHovered(profX, y, profW, sq, mouseX, mouseY);
      if (ph) {
         renderTopBarTooltip(g, font, "Accounts", profX + profW / 2, y + sq + 10);
      }

      renderButtonSurface(g, profX, y, profW, sq, ph, false);
      int ax = profX + padL;
      int ay = y + (sq - avatarSz) / 2;
      drawCenteredLauncherComponent(g, font, TgClientFonts.filledMaterialSymbol("\uf0d3"), ax + avatarSz / 2, ay + avatarSz / 2 + Math.round(4.4F), 2.2F, -460552, false);
      int tx = ax + avatarSz + textGap;
      int ty = y + (sq - userTextH) / 2 + 1;
      g.method_51448().pushMatrix();
      g.method_51448().translate((float)tx, (float)ty);
      g.method_51448().scale(2.0F, 2.0F);
      g.method_51448().translate((float)(-tx), (float)(-ty));
      g.method_51433(font, user, tx, ty, -1, true);
      g.method_51448().popMatrix();
   }

   public static void renderSkinToggle(class_332 g, class_327 font, int screenW, int screenH, int mouseX, int mouseY) {
      int[] bounds = skinToggleBounds(screenW, screenH);
      int x = bounds[0];
      int y = bounds[1];
      int size = bounds[2];
      boolean tgClientEnabled = LauncherSkinPreference.isTgClientSkinEnabled();
      boolean hover = isHovered(x, y, size, size, mouseX, mouseY);
      reg("launcher_skin_toggle", x, y, size, size);
      renderButtonSurface(g, x, y, size, size, hover, tgClientEnabled);
      int iconSize = Math.max(12, Math.round((float)size * 0.58F));
      int iconX = x + (size - iconSize) / 2;
      int iconY = y + (size - iconSize) / 2;
      class_2960 iconTexture = tgClientEnabled ? MC_LOGO_ICON : TG_SETTINGS_ICON;
      g.method_25302(class_10799.field_56883, DisplaySpace.texture(iconTexture), iconX, iconY, 0.0F, 0.0F, iconSize, iconSize, 96, 96, 96, 96);
      if (hover) {
         String tooltip = tgClientEnabled ? "Use Minecraft UI" : "Use TgClient UI";
         renderTopBarTooltip(g, font, tooltip, x + size / 2, y + size + Math.max(5, size / 5));
      }

   }

   public static void renderVanillaOverlay(class_332 g, class_327 font, int screenW, int screenH, int mouseX, int mouseY) {
      renderSkinToggle(g, font, screenW, screenH, mouseX, mouseY);
      int[] bounds = discordBounds(screenW, screenH);
      renderDiscordPanel(g, bounds[0], bounds[1], bounds[2], bounds[3], mouseX, mouseY);
   }

   private static void renderDiscordPanel(class_332 g, int x, int y, int width, int height, int mouseX, int mouseY) {
      if (!ClientPreferences.flag("show_discord_banner", true)) {
         regions.remove("joindiscord1");
      } else {
         reg("joindiscord1", x, y, width, height);
         boolean hover = isHovered(x, y, width, height, mouseX, mouseY);
         int cardR = Math.max(4, Math.min(19, Math.round((float)width * 0.085F)));
         fillRoundedRect(g, x + 4, y + 6, width, height, cardR + 4, 1073741824);
         fillRoundedRect(g, x, y, width, height, cardR, hover ? 340695039 : 268435456);
         g.method_25302(class_10799.field_56883, titleId(hover ? "joindiscord1_hover" : "joindiscord1"), x, y, 0.0F, 0.0F, width, height, width, height, width, height);
      }
   }

   private static void renderFlashbackPauseControls(class_332 g, class_327 font, int x, int y, int size, int mouseX, int mouseY) {
      OptionalMenuIntegrations.FlashbackRecordingState state = OptionalMenuIntegrations.getFlashbackRecordingState();
      if (state != OptionalMenuIntegrations.FlashbackRecordingState.HIDDEN) {
         int gap = Math.max(4, size / 10);
         if (state == OptionalMenuIntegrations.FlashbackRecordingState.READY) {
            renderExternalIconButton(g, font, "flashback_record_start", "Start Recording", FLASHBACK_START_ICON, x, y, size, mouseX, mouseY);
         } else {
            renderExternalIconButton(g, font, "flashback_record_finish", "Finish Recording", FLASHBACK_FINISH_ICON, x, y, size, mouseX, mouseY);
            x += size + gap;
            if (state == OptionalMenuIntegrations.FlashbackRecordingState.PAUSED) {
               renderExternalIconButton(g, font, "flashback_record_resume", "Resume Recording", FLASHBACK_START_ICON, x, y, size, mouseX, mouseY);
            } else {
               renderExternalIconButton(g, font, "flashback_record_pause", "Pause Recording", FLASHBACK_PAUSE_ICON, x, y, size, mouseX, mouseY);
            }

            x += size + gap;
            renderExternalIconButton(g, font, "flashback_record_cancel", "Cancel Recording", FLASHBACK_CANCEL_ICON, x, y, size, mouseX, mouseY);
         }
      }
   }

   private static void renderExternalIconButton(class_332 g, class_327 font, String id, String tooltip, class_2960 icon, int x, int y, int size, int mouseX, int mouseY) {
      reg(id, x, y, size, size);
      boolean hover = isHovered(x, y, size, size, mouseX, mouseY);
      renderButtonSurface(g, x, y, size, size, hover, false);
      int iconSize = Math.max(12, Math.round((float)size * 0.55F));
      int iconX = x + (size - iconSize) / 2;
      int iconY = y + (size - iconSize) / 2;
      g.method_25302(class_10799.field_56883, icon, iconX, iconY, 0.0F, 0.0F, iconSize, iconSize, 16, 16, 16, 16);
      if (hover) {
         renderTopBarTooltip(g, font, tooltip, x + size / 2, y + size + Math.max(5, size / 5));
      }

   }

   private static int iconBtn(class_332 g, String name, int x, int y, int sq, int mouseX, int mouseY) {
      int bx = x - sq;
      reg(name, bx, y, sq, sq);
      boolean hover = isHovered(bx, y, sq, sq, mouseX, mouseY);
      MenuIconButton.draw((rx, ry, w, h, c) -> TgClientUI.rect(g, rx, ry, w, h, c), bx, y, sq, hover, hover && class_310.method_1551().field_1729.method_1608());
      if ("chat".equals(name) && SocialNotifications.count() > 0) {
         g.method_25294(bx + sq - 9, y + 3, bx + sq - 3, y + 9, -11633665);
      }

      String symbol = (String)topBarSymbols.get(name);
      if (symbol != null) {
         drawCenteredLauncherComponent(g, class_310.method_1551().field_1772, TgClientFonts.filledMaterialSymbol(symbol), bx + sq / 2, y + sq / 2 + Math.round(4.7F), 2.35F, hover ? -460552 : -5592406, false);
      }

      if (hover) {
         renderTopBarTooltip(g, class_310.method_1551().field_1772, "chat".equals(name) ? SocialNotifications.label() : (String)topBarLabels.get(name), bx + sq / 2, y + sq + 10);
      }

      return bx;
   }

   private static int[] computeInsets(int r) {
      if (r == 0) {
         return new int[0];
      } else {
         int[] ci = new int[r];

         for(int i = 0; i < r; ++i) {
            int d = r - i;
            int sqrt = (int)Math.ceil(Math.sqrt((double)r * (double)r - (double)d * (double)d));
            ci[i] = Math.max(0, r - sqrt);
         }

         return ci;
      }
   }

   private static void drawLogoGlow(class_332 g, int x, int y, int w, int h) {
      int reachX = Math.max(18, w / 3);
      int reachY = Math.max(14, h / 2);
      int layers = 16;
      for(int i = 0; i < layers; ++i) {
         float t = (float)(i + 1) / (float)layers;
         int insetX = Math.round((float)reachX * (1.0F - t));
         int insetY = Math.round((float)reachY * (1.0F - t));
         int alpha = Math.round(58.0F * t * t);
         if (alpha <= 0) {
            continue;
         }

         int rx = x - insetX;
         int ry = y - insetY;
         int rw = w + insetX * 2;
         int rh = h + insetY * 2;
         int r = Math.min(Math.min(rw, rh) / 2, 19);
         fillRoundedRect(g, rx, ry, rw, rh, r, (alpha << 24) | 5150719);
      }

   }

   private static void drawMenuBackdrop(class_332 g, int screenW, int screenH) {
      int centerX = screenW / 2;
      int centerY = screenH / 2;
      int reach = Math.max(screenW, screenH) / 2;
      for(int dy = -reach; dy < reach; dy += 2) {
         double nx = (double)dy / (double)reach;
         if (nx <= -1.0 || nx >= 1.0) {
            continue;
         }

         double half = Math.sqrt(1.0 - nx * nx) * (double)reach * 1.15;
         float fade = 1.0F - Math.abs((float)nx);
         int alpha = Math.round(26.0F * fade * fade);
         if (alpha > 0) {
            g.method_25294(centerX - (int)half, centerY + dy, (int)(half * 2.0), 2, (alpha << 24) | 5150719);
         }
      }

   }

   private static void fillRoundedRect(class_332 g, int x, int y, int w, int h, int r, int color) {
      if (r > 0 && r < 20 && h >= r * 2) {
         int[] ci = CORNER_INSETS[r];
         int rr = r;

         for(int i = 0; i < rr; ++i) {
            g.method_25294(x + ci[i], y + i, x + w - ci[i], y + i + 1, color);
         }

         if (h > rr * 2) {
            g.method_25294(x, y + rr, x + w, y + h - rr, color);
         }

         for(int i = 0; i < rr; ++i) {
            g.method_25294(x + ci[rr - 1 - i], y + h - rr + i, x + w - ci[rr - 1 - i], y + h - rr + i + 1, color);
         }

      } else {
         g.method_25294(x, y, x + w, y + h, color);
      }
   }

   private static int sc(int val, float s) {
      return (int)((float)val * s);
   }

   private static float launcherScale(int screenW, int screenH) {
      return Math.min((float)screenW / 1920.0F, (float)screenH / 1080.0F);
   }

   private static float chromeScale(float s) {
      return s * 1.25F;
   }

   private static int[] skinToggleBounds(int screenW, int screenH) {
      float chrome = chromeScale(launcherScale(screenW, screenH));
      int size = sc(52, chrome);
      int x = screenW - sc(42, chrome) - size;
      int y = sc(32, chrome);
      return new int[]{x, y, size, size};
   }

   private static int[] discordBounds(int screenW, int screenH) {
      float chrome = chromeScale(launcherScale(screenW, screenH));
      int width = sc(300, chrome);
      int height = (int)((double)width * (double)967.0F / (double)1446.0F);
      int x = screenW - sc(42, chrome) - width;
      int y = screenH - sc(42, chrome) - height;
      return new int[]{x, y, width, height};
   }

   private static int buttonDrawW(int val, float s) {
      return Math.round((float)val * s * 3.0F);
   }

   private static int buttonDrawH(int val, float s) {
      return Math.round((float)val * s * 3.0F);
   }

   private static void renderLauncherTextButton(class_332 g, class_327 font, int x, int y, int w, int h, String labelText, String symbol, boolean accentButton, int mouseX, int mouseY) {
      boolean hover = isHovered(x, y, w, h, mouseX, mouseY);
      boolean storePaused = "\uea12".equals(symbol);
      int textColor = storePaused ? -7829368 : -460552;
      renderButtonSurface(g, x, y, w, h, hover && !storePaused, accentButton && !storePaused);
      boolean useTgIcon = "\ue566".equals(symbol);
      class_2561 icon = symbol != null && !useTgIcon ? TgClientFonts.filledMaterialSymbol(symbol) : null;
      class_2561 label = TgClientFonts.strong(labelText);
      float textScale = 2.0F;
      int iconWidth = useTgIcon ? Math.max(18, Math.round((float)h * 0.5F)) : (icon == null ? 0 : Math.max(1, Math.round((float)font.method_27525(icon) * textScale)));
      int labelWidth = Math.max(1, Math.round((float)font.method_27525(label) * textScale));
      int gap = iconWidth == 0 ? 0 : Math.max(5, Math.round((float)h * 0.08F));
      int contentWidth = iconWidth + gap + labelWidth;
      int contentX = x + (w - contentWidth) / 2;
      int centerY = y + h / 2;
      if (useTgIcon) {
         int iconY = centerY - iconWidth / 2;
         g.method_25302(class_10799.field_56883, DisplaySpace.texture(TG_SETTINGS_ICON), contentX, iconY, 0.0F, 0.0F, iconWidth, iconWidth, 96, 96, 96, 96);
      } else if (icon != null) {
         int iconVisualCenterY = centerY + Math.round(2.0F * textScale);
         drawCenteredLauncherComponent(g, font, icon, contentX + iconWidth / 2, iconVisualCenterY, textScale, textColor, false);
      }

      drawCenteredLauncherComponent(g, font, label, contentX + iconWidth + gap + labelWidth / 2, centerY, textScale, textColor, true);
   }

   private static void renderButtonSurface(class_332 g, int x, int y, int w, int h, boolean hover, boolean accentButton) {
      if (accentButton) {
         TgClientUI.primaryButton(g, x, y, w, h, hover);
      } else {
         int radius = Math.max(2, Math.min(Math.min(w, h) / 3, 14));
         int inset = Math.max(1, Math.round((float)h / 69.0F));
         int innerX = x + inset;
         int innerY = y + inset;
         int innerW = w - inset * 2;
         int innerH = h - inset * 2;
         int innerRadius = Math.max(1, radius - inset);
         fillRoundedRect(g, x, y + Math.max(1, h / 30), w, h - Math.max(1, h / 30), radius, 939524096);
         int border = hover ? 1716419583 : -13421773;
         fillRoundedRect(g, x, y, w, h, radius, border);
         if (hover) {
            fillRoundedHorizontalGradient(g, innerX, innerY, innerW, innerH, innerRadius, -533046564, -15329770);
         } else {
            fillRoundedRect(g, innerX, innerY, innerW, innerH, innerRadius, -15329770);
         }

      }
   }

   private static void renderQuitButton(class_332 g, class_327 font, int x, int y, int w, int h, int mouseX, int mouseY) {
      boolean hover = isHovered(x, y, w, h, mouseX, mouseY);
      TgClientUI.primaryButton(g, x, y, w, h, hover);
      class_2561 label = TgClientFonts.strong("Quit Game");
      float textScale = 2.0F;
      drawCenteredLauncherComponent(g, font, label, x + w / 2, y + h / 2, textScale, -460552, true);
   }

   public static void renderTopBarTooltip(class_332 g, class_327 font, String labelText, int centerX, int y) {
      if (ClientPreferences.flag("tooltips", true)) {
         if (labelText != null) {
            class_2561 label = TgClientFonts.strong(labelText);
            float scale = 2.0F;
            int textW = Math.round((float)font.method_27525(label) * scale);
            Objects.requireNonNull(font);
            int textH = Math.round(9.0F * scale);
            int padX = Math.max(12, Math.round(scale * 4.0F));
            int padY = Math.max(6, Math.round(scale * 2.0F));
            int tooltipW = textW + padX * 2;
            int tooltipH = textH + padY * 2;
            int tooltipX = Math.max(4, Math.min(centerX - tooltipW / 2, DisplaySpace.width() - tooltipW - 4));
            y = Math.max(4, Math.min(y, DisplaySpace.height() - tooltipH - 4));
            centerX = tooltipX + tooltipW / 2;
            g.method_71048();
            fillRoundedRect(g, tooltipX, y, tooltipW, tooltipH, 0, -15921133);
            drawRectOutline(g, tooltipX, y, tooltipW, tooltipH, -1606135718);
            drawCenteredLauncherComponent(g, font, label, centerX, y + tooltipH / 2, scale, -460552, true);
         }
      }
   }

   private static void drawCenteredLauncherComponent(class_332 g, class_327 font, class_2561 text, int centerX, int centerY, float scale, int color, boolean shadow) {
      int textX = Math.round((float)centerX - (float)font.method_27525(text) * scale / 2.0F);
      float var10000 = (float)centerY;
      Objects.requireNonNull(font);
      int textY = Math.round(var10000 - 9.0F * scale / 2.0F);
      g.method_51448().pushMatrix();
      g.method_51448().translate((float)textX, (float)textY);
      g.method_51448().scale(scale, scale);
      g.method_51448().translate((float)(-textX), (float)(-textY));
      g.method_51439(font, text, textX, textY, color, shadow);
      g.method_51448().popMatrix();
   }

   private static void fillRoundedHorizontalGradient(class_332 g, int x, int y, int w, int h, int radius, int leftColor, int rightColor) {
      if (w > 0 && h > 0) {
         int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));

         for(int column = 0; column < w; ++column) {
            float position = w <= 1 ? 1.0F : (float)column / (float)(w - 1);
            float blend = Math.max(0.0F, Math.min(1.0F, (position - 0.14F) / 0.6F));
            int verticalInset = roundedColumnInset(column, w, r);
            g.method_25294(x + column, y + verticalInset, x + column + 1, y + h - verticalInset, LauncherTheme.blend(leftColor, rightColor, blend));
         }

      }
   }

   private static int roundedColumnInset(int column, int width, int radius) {
      if (radius <= 0) {
         return 0;
      } else {
         int edgeDistance = Math.min(column, width - 1 - column);
         if (edgeDistance >= radius) {
            return 0;
         } else {
            double circleX = (double)(radius - edgeDistance) - (double)0.5F;
            return Math.max(0, (int)Math.ceil((double)radius - Math.sqrt(Math.max((double)0.0F, (double)(radius * radius) - circleX * circleX))));
         }
      }
   }

   private static void pauseTextBtn(class_332 g, class_327 font, String id, String label, String symbol, boolean accentButton, int x, int y, int w, int h, int mouseX, int mouseY) {
      reg(id, x, y, w, h);
      renderLauncherTextButton(g, font, x, y, w, h, label, symbol, accentButton, mouseX, mouseY);
   }

   private static int pauseBottomBtn(class_332 g, class_327 font, String name, String labelText, String symbol, int x, int y, int sqH, int mouseX, int mouseY) {
      class_2561 label = TgClientFonts.strong(labelText);
      class_2561 icon = TgClientFonts.filledMaterialSymbol(symbol);
      float scale = 2.0F;
      int textWidth = Math.round((float)font.method_27525(label) * scale);
      int iconWidth = Math.round((float)font.method_27525(icon) * scale);
      int gap = Math.max(7, Math.round(scale * 3.0F));
      int contentWidth = iconWidth + gap + textWidth;
      int btnW = Math.max(Math.round((float)sqH * 2.8347826F), contentWidth + Math.max(20, Math.round(scale * 8.0F)));
      int bx = x - btnW;
      reg(name, bx, y, btnW, sqH);
      boolean hover = isHovered(bx, y, btnW, sqH, mouseX, mouseY);
      renderButtonSurface(g, bx, y, btnW, sqH, hover, false);
      int contentX = bx + (btnW - contentWidth) / 2;
      int color = hover ? -460552 : -5592406;
      drawCenteredLauncherComponent(g, font, icon, contentX + iconWidth / 2, y + sqH / 2 + Math.round(2.0F * scale), scale, color, false);
      drawCenteredLauncherComponent(g, font, label, contentX + iconWidth + gap + textWidth / 2, y + sqH / 2, scale, color, true);
      return bx;
   }

   private static void drawRectOutline(class_332 g, int x, int y, int w, int h, int color) {
      g.method_25294(x, y, x + w, y + 1, color);
      g.method_25294(x, y + h - 1, x + w, y + h, color);
      g.method_25294(x, y, x + 1, y + h, color);
      g.method_25294(x + w - 1, y, x + w, y + h, color);
   }

   static class_2960 titleId(String name) {
      return DisplaySpace.texture(class_2960.method_60655("tgclient-hud", "textures/gui/title/" + name + ".png"));
   }

   private static void reg(String name, int x, int y, int w, int h) {
      regions.put(name, new int[]{x, y, w, h});
   }

   private static boolean isHovered(int x, int y, int w, int h, int mx, int my) {
      return mx >= x && mx <= x + w && my >= y && my <= y + h;
   }

   private static String getUserName() {
      class_310 mc = class_310.method_1551();
      return mc.method_1548() != null ? mc.method_1548().method_1676() : "Player";
   }

   static {
      topBarLabels.put("window", "Fast Mods");
      topBarLabels.put("chat", "Social");
      topBarLabels.put("camera", "Screenshots");
      topBarLabels.put("settings", "Minecraft Settings");
      topBarLabels.put("diamond", "Minecraft Realms");
      topBarLabels.put("box", "Resource Packs");
      topBarSymbols.put("window", "\ue99b");
      topBarSymbols.put("chat", "\ue8af");
      topBarSymbols.put("camera", "\ue412");
      topBarSymbols.put("settings", "\ue8b8");
      topBarSymbols.put("diamond", "\uead5");
      topBarSymbols.put("box", "\ue2c8");
      regions = new LinkedHashMap();
      CORNER_INSETS = new int[20][];

      for(int r = 0; r < 20; ++r) {
         CORNER_INSETS[r] = computeInsets(r);
      }

   }
}
