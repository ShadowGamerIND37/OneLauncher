package net.tgclient.client.account;

import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ForkJoinPool;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.core.account.LauncherAccounts;
import net.tgclient.core.account.SocialModel;
import net.tgclient.hud.core.ClientSettings;
import net.tgclient.hud.gui.DisplaySpace;
import net.tgclient.hud.gui.TgClientFonts;
import net.tgclient.hud.gui.MenuScreenChrome;
import net.tgclient.hud.gui.screens.ClickGUIScreen;
import net.tgclient.hud.gui.screens.ModuleConfigScreen;
import net.tgclient.hud.layout.MenuPanelLayout;
import net.tgclient.hud.layout.PagedScrollbar;
import net.tgclient.hud.layout.Scrollbar;
import net.tgclient.hud.layout.SocialPanelLayout;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_342;
import net.minecraft.class_4185;
import net.minecraft.class_437;

@Environment(EnvType.CLIENT)
public final class FriendsScreen extends ChatInputScreen {
   private final class_437 parent;
   private final SocialModel model;
   private class_342 input;
   private class_342 search;
   private String draft = "";
   private String query = "";
   private int friendPage;
   private final PagedScrollbar friendScrollbar = new PagedScrollbar();
   private final PagedScrollbar messageScrollbar = new PagedScrollbar();
   private int page = Integer.MAX_VALUE;
   private int revision = -1;
   private boolean tailVisible;
   private class_4185 send;
   private class_4185 counter;
   private class_4185 avatar;

   static int[] bounds() {
      return MenuPanelLayout.toGui(MenuScreenChrome.bounds(), contentScale());
   }

   public static float contentScale() {
      int[] frame = MenuScreenChrome.bounds();
      return SocialPanelLayout.scale(frame[2], frame[3], TgClientFonts.bodyScale());
   }

   static int mouseX(double value) {
      return Math.round((float)DisplaySpace.mouseX(value) / contentScale());
   }

   static int mouseY(double value) {
      return Math.round((float)DisplaySpace.mouseY(value) / contentScale());
   }

   public void paintScrollbars(Scrollbar.Painter painter, double mouseX, double mouseY) {
      this.friendScrollbar.paint(painter, mouseX, mouseY);
      this.messageScrollbar.paint(painter, mouseX, mouseY);
   }

   protected boolean pressScrollbar(double x, double y) {
      int friend = this.friendScrollbar.press(x * (double)contentScale(), y * (double)contentScale());
      int message = this.messageScrollbar.press(x * (double)contentScale(), y * (double)contentScale());
      return this.updateScrollbars(friend, message);
   }

   protected boolean dragScrollbar(double y) {
      return this.updateScrollbars(this.friendScrollbar.drag(y * (double)contentScale()), this.messageScrollbar.drag(y * (double)contentScale()));
   }

   protected boolean releaseScrollbars() {
      boolean friend = this.friendScrollbar.release();
      return this.messageScrollbar.release() || friend;
   }

   private boolean updateScrollbars(int friend, int message) {
      if (friend < 0 && message < 0) {
         return false;
      } else {
         if (friend >= 0) {
            this.friendPage = friend;
         }

         if (message >= 0) {
            this.page = message;
         }

         this.method_41843();
         return true;
      }
   }

   boolean isAvatar(class_4185 button) {
      return button == this.avatar;
   }

   private FriendsScreen(class_437 parent) {
      super(class_2561.method_43470("TgClient Chat"));
      this.parent = parent;
      this.model = new SocialModel(LauncherAccounts.socialTransport(), ForkJoinPool.commonPool(), (task) -> class_310.method_1551().execute(task));
   }

   public static void open(class_437 parent) {
      VersionAccountServices.showScreen(class_310.method_1551(), new FriendsScreen(parent));
   }

   protected String heading() {
      return "TgClient Chat";
   }

   protected int panelWidth() {
      return bounds()[2];
   }

   protected int panelHeight() {
      return bounds()[3];
   }

   protected int panelTop() {
      return bounds()[1];
   }

   protected int accountRows() {
      return Math.max(1, (this.panelHeight() - 148) / 22);
   }

   private class_4185 button(String label, Runnable action, int x, int y, int w) {
      return this.accountButton(class_2561.method_43470(label), (ignored) -> action.run(), x, y, w, 20);
   }

   private void label(String text, int x, int y, int w) {
      this.button(text, () -> {
      }, x, y, w).field_22763 = false;
   }

   protected void method_25426() {
      int x = bounds()[0] + 8;
      int y = this.panelTop() + 44;
      int left = (this.panelWidth() - 24) / 3;
      int scrollSpace = (int)Math.ceil((double)(20.0F / contentScale()));
      int cx = x + left + 8;
      int cw = this.panelWidth() - left - 24;
      int rows = this.accountRows();
      int bottom = this.panelTop() + this.panelHeight() - 74;
      int friendRows = Math.max(1, (bottom - y - 76) / 22);
      this.closeButton();
      int[] frame = MenuScreenChrome.bounds();
      int[][] tabs = new int[][]{MenuPanelLayout.modulesBounds(frame[0], frame[1]), MenuPanelLayout.presetsBounds(frame[0], frame[1])};

      for(int i = 0; i < tabs.length; ++i) {
         boolean presets = i == 1;
         int[] bounds = MenuPanelLayout.toGui(tabs[i], contentScale());
         this.navigationButton(class_2561.method_43470(presets ? "Presets" : "MOD MENU"), (ignored) -> VersionAccountServices.showScreen(class_310.method_1551(), ClickGUIScreen.getInstance().showPage(presets)), bounds[0], bounds[1], bounds[2], bounds[3]);
      }

      int[] settingsTab = MenuPanelLayout.toGui(MenuPanelLayout.settingsBounds(frame[0], frame[1]), contentScale());
      this.navigationButton(class_2561.method_43470("Settings"), (ignored) -> VersionAccountServices.showScreen(class_310.method_1551(), new ModuleConfigScreen(new ClientSettings(), ClickGUIScreen.getInstance())), settingsTab[0], settingsTab[1], settingsTab[2], settingsTab[3]);
      this.label("Friends", x, y + 52, left);
      this.avatar = null;
      if (this.model.selected == null) {
         this.label("Conversation", cx, y, cw);
         class_4185 empty = this.button("Select a conversation to start chatting", () -> {
         }, cx, y + 24 + Math.max(0, (bottom - y - 84) / 2), cw);
         empty.method_53533(60);
         empty.field_22763 = false;
      } else {
         this.avatar = this.button(initials(this.model.peerName), () -> {
         }, cx, y, 18);
         this.avatar.field_22763 = false;
         this.label(this.model.peerName, cx + 22, y, cw - 22);
      }

      List<JsonObject> list = this.model.results.isEmpty() ? this.model.friends : this.model.results;
      int friendPages = Math.max(1, (list.size() + friendRows - 1) / friendRows);
      this.friendPage = Math.min(this.friendPage, friendPages - 1);
      this.friendScrollbar.layoutScaled(x, y + 76, left, bottom - y - 76, friendRows, list.size(), this.friendPage, contentScale());

      for(int i = this.friendPage * friendRows; i < Math.min(list.size(), (this.friendPage + 1) * friendRows); ++i) {
         JsonObject entry = (JsonObject)list.get(i);
         int ry = y + 76 + i % friendRows * 22;
         if (!this.model.results.isEmpty()) {
            this.button("Invite " + SocialModel.name(entry), () -> this.model.invite(entry), x, ry, left - scrollSpace);
         } else if ("ACCEPTED".equals(SocialModel.text(entry, "status"))) {
            String name = SocialModel.name(entry.getAsJsonObject("user"));
            String unread = SocialModel.text(entry, "unread");
            this.button(("0".equals(unread) ? "" : unread + " • ") + name, () -> {
               this.page = Integer.MAX_VALUE;
               this.draft = "";
               this.model.select(entry);
            }, x, ry, left - scrollSpace);
         } else {
            boolean incoming = entry.get("incoming").getAsBoolean();
            this.button((incoming ? "Accept " : "Pending • ") + SocialModel.name(entry.getAsJsonObject("user")), () -> this.model.respond(entry, "accept"), x, ry, left - scrollSpace - 22).field_22763 = incoming;
            this.button("×", () -> this.model.respond(entry, incoming ? "decline" : "remove"), x + left - scrollSpace - 20, ry, 20);
         }
      }

      List<String> lines = new ArrayList();

      for(JsonObject message : this.model.messages) {
         String sender = SocialModel.text(message, "senderId").equals(this.model.owner) ? "You" : initials(this.model.peerName);
         String text = sender + ": " + SocialModel.text(message, "text").replace('§', '?');

         for(String line : text.split("\\R", -1)) {
            if (line.isEmpty()) {
               lines.add(" ");
            }

            while(!line.isEmpty()) {
               String part = this.field_22793.method_27523(line, Math.max(1, cw - 12 - scrollSpace));
               if (part.isEmpty()) {
                  part = line.substring(0, Character.charCount(line.codePointAt(0)));
               }

               lines.add(part);
               line = line.substring(part.length());
            }
         }
      }

      int pages = Math.max(1, (lines.size() + rows - 1) / rows);
      this.page = Math.min(this.page, pages - 1);
      this.messageScrollbar.layoutScaled(cx, y + 24, cw, bottom - y - 24, rows, lines.size(), this.page, contentScale());
      this.tailVisible = this.model.selected != null && this.page == pages - 1;

      for(int i = this.page * rows; i < Math.min(lines.size(), (this.page + 1) * rows); ++i) {
         this.label((String)lines.get(i), cx, y + 24 + i % rows * 22, cw - scrollSpace);
      }

      this.button("<", () -> {
         this.friendPage = Math.max(0, this.friendPage - 1);
         this.method_41843();
      }, x, bottom, 20);
      this.button("More", () -> {
         if (this.friendPage + 1 < friendPages) {
            ++this.friendPage;
            this.method_41843();
         } else {
            this.friendPage = 0;
            this.model.nextFriends();
         }

      }, x + 24, bottom, left - 24);
      this.button("Older", () -> {
         this.page = 0;
         this.tailVisible = false;
         this.model.older();
      }, cx, bottom, 44);
      this.button("<", () -> {
         this.page = Math.max(0, this.page - 1);
         this.method_41843();
      }, cx + 48, bottom, 20);
      this.button("Latest", () -> {
         this.page = Integer.MAX_VALUE;
         this.method_41843();
      }, cx + 72, bottom, 48);
      this.button(">", () -> {
         this.page = Math.min(pages - 1, this.page + 1);
         this.method_41843();
      }, cx + 124, bottom, 20);
      if (this.search == null) {
         this.search = new class_342(this.field_22793, x, y, left, 20, class_2561.method_43470("Exact email or Minecraft name"));
         this.search.method_1880(254);
         this.search.method_47404(class_2561.method_43470("Exact email / name"));
         this.search.method_1863((value) -> this.query = value);
      }

      this.search.method_46421(x);
      this.search.method_46419(y);
      this.search.method_25358(left);
      if (!this.search.method_1882().equals(this.query)) {
         this.search.method_1852(this.query);
      }

      this.method_37063(this.search);
      this.button(this.model.results.isEmpty() ? "Find / invite" : "Friends", () -> {
         if (this.model.results.isEmpty()) {
            this.model.search(this.query);
         } else {
            this.model.results.clear();
            this.query = "";
            this.friendPage = 0;
            this.method_41843();
         }

      }, x, y + 24, left);
      if (this.input == null) {
         this.input = new class_342(this.field_22793, cx, bottom + 24, cw - 52, 20, class_2561.method_43470("Message, 500 Unicode characters"));
         this.input.method_1880(2048);
         this.input.method_47404(class_2561.method_43470("Write a message…"));
         this.input.method_1863((value) -> {
            String limited = SocialModel.limitDraft(value);
            if (!limited.equals(value)) {
               this.input.method_1852(limited);
            } else {
               this.draft = value;
               this.updateComposer();
            }
         });
      }

      this.input.method_46421(cx);
      this.input.method_46419(bottom + 24);
      this.input.method_25358(cw - 52);
      if (!this.input.method_1882().equals(this.draft)) {
         this.input.method_1852(this.draft);
      }

      this.method_37063(this.input);
      this.send = this.button("Send", () -> this.model.send(this.draft), cx + cw - 48, bottom + 24, 48);
      this.counter = this.button("", () -> {
      }, cx + cw - 62, bottom + 46, 62);
      this.counter.field_22763 = false;
      this.label(this.model.status, cx, bottom + 46, Math.max(1, cw - 66));
      this.updateComposer();
   }

   private static String initials(String name) {
      return name.isEmpty() ? "?" : name.substring(0, Character.charCount(name.codePointAt(0))).toUpperCase(Locale.ROOT);
   }

   private void updateComposer() {
      if (this.send != null) {
         this.send.field_22763 = this.model.selected != null && !this.model.busy() && SocialModel.validMessage(this.draft);
      }

      if (this.counter != null) {
         String text = SocialModel.trimMessage(this.draft);
         this.counter.method_25355(class_2561.method_43470(text.codePointCount(0, text.length()) + "/500"));
      }

   }

   protected boolean submitEditor(boolean newline) {
      if (this.search != null && this.search.method_25370()) {
         this.model.search(this.query);
         return true;
      } else if (this.input != null && this.input.method_25370()) {
         if (newline) {
            int cursor = this.input.method_1881();
            String value = this.input.method_1882();
            class_342 var10000 = this.input;
            String var10001 = value.substring(0, cursor);
            var10000.method_1852(SocialModel.limitDraft(var10001 + "\n" + value.substring(cursor)));
            this.input.method_1875(Math.min(cursor + 1, this.input.method_1882().length()));
         } else {
            this.model.send(this.draft);
         }

         return true;
      } else {
         return false;
      }
   }

   public void method_25393() {
      this.model.tick();
      if (this.revision != this.model.revision) {
         if (this.tailVisible) {
            this.page = Integer.MAX_VALUE;
         }

         this.revision = this.model.revision;
         boolean focus = this.input != null && this.input.method_25370();
         boolean searchFocus = this.search != null && this.search.method_25370();
         if (this.model.sessionExpired || SocialModel.trimMessage(this.draft).equals(this.model.sentText)) {
            this.draft = "";
            this.page = Integer.MAX_VALUE;
         }

         this.model.sentText = null;
         this.method_41843();
         if (focus) {
            this.method_25395(this.input);
         } else if (searchFocus) {
            this.method_25395(this.search);
         }
      }

      if (this.tailVisible && class_310.method_1551().method_1569()) {
         this.model.read();
      }

   }

   public void method_25419() {
      VersionAccountServices.showScreen(class_310.method_1551(), this.parent);
   }

   public void closeMenu() {
      VersionAccountServices.showScreen(class_310.method_1551(), (class_437)null);
   }

   public boolean method_25401(double mouseX, double mouseY, double horizontal, double vertical) {
      mouseX = (double)mouseX(mouseX);
      mouseY = (double)mouseY(mouseY);
      int x = bounds()[0] + 8;
      if (vertical != (double)0.0F && !(mouseX < (double)x) && !(mouseX > (double)(x + this.panelWidth() - 16)) && !(mouseY < (double)(this.panelTop() + 68)) && !(mouseY > (double)(this.panelTop() + this.panelHeight() - 76))) {
         int split = x + (this.panelWidth() - 24) / 3 + 8;
         if (mouseX >= (double)split && this.model.selected != null) {
            if (vertical > (double)0.0F && this.page == 0 && this.model.older && !this.model.busy()) {
               this.tailVisible = false;
               this.model.older();
            } else {
               this.page = Math.max(0, this.page + (vertical < (double)0.0F ? 1 : -1));
            }
         } else {
            this.friendPage = Math.max(0, this.friendPage + (vertical < (double)0.0F ? 1 : -1));
         }

         boolean inputFocus = this.input != null && this.input.method_25370();
         boolean searchFocus = this.search != null && this.search.method_25370();
         this.method_41843();
         if (inputFocus) {
            this.method_25395(this.input);
         } else if (searchFocus) {
            this.method_25395(this.search);
         }

         return true;
      } else {
         return false;
      }
   }

   public void method_25432() {
      this.model.close();
      this.draft = "";
      this.query = "";
      if (this.input != null) {
         this.input.method_1852("");
      }

      if (this.search != null) {
         this.search.method_1852("");
      }

   }

   public boolean method_25421() {
      return false;
   }
}
