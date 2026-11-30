package net.tgclient.client.account;

import java.util.List;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.gui.DisplaySpace;
import net.tgclient.hud.gui.TgClientFonts;
import net.tgclient.hud.gui.TgClientUI;
import net.tgclient.hud.gui.MenuScreenChrome;
import net.tgclient.hud.layout.MenuPanelLayout;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_5481;

@Environment(EnvType.CLIENT)
abstract class AccountScreenBase extends class_437 {
   private boolean paintingSocialWidgets;
   private class_4185 menuClose;

   public void method_25394(class_332 graphics, int mouseX, int mouseY, float delta) {
      if (!(this instanceof FriendsScreen)) {
         super.method_25394(graphics, mouseX, mouseY, delta);
      } else {
         this.method_25420(graphics, mouseX, mouseY, delta);
         MenuScreenChrome.pushSocial(graphics);
         this.paintingSocialWidgets = true;

         try {
            super.method_25394(graphics, FriendsScreen.mouseX((double)mouseX), FriendsScreen.mouseY((double)mouseY), delta);
         } finally {
            this.paintingSocialWidgets = false;
            DisplaySpace.pop(graphics);
         }

         DisplaySpace.push(graphics);
         ((FriendsScreen)this).paintScrollbars((rx, ry, rw, rh, color) -> graphics.method_25294(rx, ry, rx + rw, ry + rh, color), (double)DisplaySpace.mouseX((double)mouseX), (double)DisplaySpace.mouseY((double)mouseY));
         int[] frame = MenuScreenChrome.bounds();
         MenuScreenChrome.tooltip(graphics, frame[0], frame[1], DisplaySpace.mouseX((double)mouseX), DisplaySpace.mouseY((double)mouseY));
         DisplaySpace.pop(graphics);
      }
   }

   protected AccountScreenBase(class_2561 title) {
      super(title);
   }

   protected int accountRows() {
      return Math.max(1, Math.min(5, (this.field_22790 - 112) / 25));
   }

   protected int panelWidth() {
      return Math.min(334, this.field_22789 - 12);
   }

   protected int panelTop() {
      return (this.field_22790 - this.panelHeight()) / 2;
   }

   protected int panelHeight() {
      return this.accountRows() * 25 + 110;
   }

   protected String heading() {
      return "TgClient Accounts";
   }

   public void method_25420(class_332 graphics, int mouseX, int mouseY, float partialTick) {
      if (!this.paintingSocialWidgets) {
         if (this instanceof FriendsScreen) {
            DisplaySpace.push(graphics);
            graphics.method_25294(0, 0, DisplaySpace.width(), DisplaySpace.height(), 922746880);
            DisplaySpace.pop(graphics);
            MenuScreenChrome.paint(graphics, "SOCIAL", "\ue8af", mouseX, mouseY);
            MenuScreenChrome.pushSocial(graphics);
            int x = FriendsScreen.bounds()[0];
            int y = this.panelTop();
            int w = this.panelWidth();
            graphics.method_51439(this.field_22793, TgClientFonts.filledMaterialSymbol("\ue8af"), x + 10, y + 11, -1, false);
            graphics.method_51439(this.field_22793, TgClientFonts.strong("SOCIALS"), x + 30, y + 9, -1, false);
            graphics.method_51433(this.field_22793, "Connect with friends and start a conversation", x + 30, y + 23, -7303024, false);
            graphics.method_25294(x + 1, y + 37, x + w - 1, y + 38, -13421773);
            int split = x + 16 + (w - 24) / 3;
            graphics.method_25294(split - 4, y + 44, split - 3, y + this.panelHeight() - 8, -13421773);
            DisplaySpace.pop(graphics);
         } else {
            int x = (this.field_22789 - this.panelWidth()) / 2;
            int y = this.panelTop();
            graphics.method_25294(0, 0, this.field_22789, this.field_22790, -1207959552);
            graphics.method_25294(x, y, x + this.panelWidth(), y + this.panelHeight(), -234025715);
            TgClientUI.outline(graphics, x, y, this.panelWidth(), this.panelHeight(), -13421773);
            graphics.method_25294(x, y + 32, x + this.panelWidth(), y + 33, -13421773);
            graphics.method_51433(this.field_22793, this.heading(), x + 10, y + 12, -1, false);
         }
      }
   }

   protected void closeButton() {
      if (this instanceof FriendsScreen) {
         int[] close = MenuPanelLayout.toGui(MenuPanelLayout.closeBounds(MenuScreenChrome.bounds()), FriendsScreen.contentScale());
         this.menuClose = this.navigationButton(class_2561.method_43470("Close"), (button) -> ((FriendsScreen)this).closeMenu(), close[0], close[1], close[2], close[3]);
      } else {
         this.accountButton(class_2561.method_43470("×"), (button) -> this.method_25419(), (this.field_22789 + this.panelWidth()) / 2 - 32, this.panelTop() + 5, 22, 22);
      }
   }

   protected class_4185 accountButton(class_2561 label, class_4185.class_4241 action, int x, int y, int w, int h) {
      return (class_4185)(Object)this.method_37063(new AccountButton(this, x, y, w, h, label, action));
   }

   protected class_4185 navigationButton(class_2561 label, class_4185.class_4241 action, int x, int y, int w, int h) {
      return (class_4185)(Object)this.method_25429(new AccountButton(this, x, y, w, h, label, action));
   }

   void paintButton(class_332 graphics, class_4185 button, int mouseX, int mouseY) {
      if (button != this.menuClose) {
         int x = button.method_46426();
         int y = button.method_46427();
         int w = button.method_25368();
         int h = button.method_25364();
         boolean hover = button.field_22763 && (button.method_25370() || mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h);
         String label = button.method_25369().getString();
         if (this instanceof FriendsScreen && label.equals("Select a conversation to start chatting")) {
            List<class_5481> lines = this.field_22793.method_1728(class_2561.method_43470(label), Math.max(1, w - 16));

            for(int i = 0; i < lines.size(); ++i) {
               class_5481 line = (class_5481)lines.get(i);
               graphics.method_51430(this.field_22793, line, x + (w - this.field_22793.method_30880(line)) / 2, y + (h - lines.size() * 12) / 2 + i * 12, -7303024, false);
            }

         } else {
            if (this instanceof FriendsScreen) {
               FriendsScreen chat = (FriendsScreen)this;
               if (chat.isAvatar(button)) {
                  graphics.method_25294(x, y, x + w, y + h, -11633665);
                  class_327 var22 = this.field_22793;
                  int var25 = x + (w - this.field_22793.method_1727(label)) / 2;
                  Objects.requireNonNull(this.field_22793);
                  graphics.method_51433(var22, label, var25, y + (h - 9) / 2, -1, false);
                  return;
               }
            }

            if (this instanceof FriendsScreen && !label.equals("×")) {
               if (button.field_22763) {
                  TgClientUI.button(graphics, x, y, w, h, button.field_22763 && (label.equals("Send") || label.equals("Accept")), hover);
               }

               class_327 var21 = this.field_22793;
               String var23 = this.field_22793.method_27523(label, w - 12);
               int var24 = x + 6;
               Objects.requireNonNull(this.field_22793);
               graphics.method_51433(var21, var23, var24, y + (h - 9) / 2, -1, false);
            } else {
               String current = class_310.method_1551().method_1548().method_1676();
               boolean selected = label.equals(current) || label.equals(current + " (Local)");
               TgClientUI.button(graphics, x, y, w, h, false, hover);
               if (selected) {
                  graphics.method_25294(x + 1, y + 1, x + 3, y + h - 1, -11633665);
               }

               if (button.method_25370() && button.field_22763) {
                  graphics.method_25294(x + 2, y + h - 3, x + w - 2, y + h - 2, -11633665);
               }

               List<class_5481> lines = this.field_22793.method_1728(TgClientFonts.body(label), Math.max(1, w - 16));
               int var10000 = lines.size();
               int var10002 = h - 2;
               Objects.requireNonNull(this.field_22793);
               int count = Math.min(var10000, Math.max(1, var10002 / 9));

               for(int line = 0; line < count; ++line) {
                  class_5481 text = (class_5481)lines.get(line);
                  class_327 var10001 = this.field_22793;
                  int var10003 = x + (w - this.field_22793.method_30880(text)) / 2;
                  Objects.requireNonNull(this.field_22793);
                  int var10004 = y + (h - count * 9) / 2;
                  Objects.requireNonNull(this.field_22793);
                  graphics.method_51430(var10001, text, var10003, var10004 + line * 9, !button.field_22763 && h != 24 ? -6052957 : -1, false);
               }

            }
         }
      }
   }
}
