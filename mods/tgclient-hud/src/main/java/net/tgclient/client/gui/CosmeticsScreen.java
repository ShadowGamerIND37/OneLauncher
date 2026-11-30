package net.tgclient.client.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.client.TgClientCoreClient;
import net.tgclient.core.data.CatalogEntry;
import net.tgclient.core.data.PlayerCosmetics;
import net.tgclient.core.equip.CosmeticsAvailability;
import net.tgclient.hud.gui.MenuScreenChrome;
import net.minecraft.class_10017;
import net.minecraft.class_10042;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_1304;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_4184;
import net.minecraft.class_437;
import net.minecraft.class_898;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class CosmeticsScreen extends class_437 {
   private static final int DIM = -1207959552;
   private static final int PANEL = -234025715;
   private static final int LINE = -13421773;
   private static final int ROW = -15329770;
   private static final int ROW_HOVER = -14277082;
   private static final int TEXT = -1;
   private static final int MUTED = -6052957;
   private static final int ACCENT = -11633665;
   private static final int GREEN = -11751570;
   private static final int HEADER_H = 32;
   private static final int MODE_H = 32;
   private static final int ROW_H = 20;
   private static final int PAD = 10;
   private static final int TAB_H = 24;
   private static final int TAB_PAD = 8;
   private static final int TAB_GAP = 2;
   private static final int TAB_SCROLL_H = 3;
   private static final List<Cat> CATS = List.of(new Cat("cape", "Capes"), new Cat("hats", "Hats"), new Cat("face", "Face"), new Cat("arm", "Arm"), new Cat("boots", "Boots"), new Cat("back", "Back"), new Cat("shields", "Shields"), new Cat("wings", "Wings"), new Cat("pets", "Pets"), new Cat("auras", "Auras"), new Cat("emotes", "Emotes"));
   private final List<int[]> catRects = new ArrayList();
   private final List<Object[]> rowRects = new ArrayList();
   private int[] searchRect = new int[4];
   private int[] previewRect = new int[4];
   private int[] closeRect = new int[4];
   private int[] tabsRect = new int[4];
   private int[] wardrobeRect = new int[4];
   private int[] dressRect = new int[4];
   private int[] clearRect = new int[4];
   private int selected = 0;
   private String searchText = "";
   private boolean searchFocused = false;
   private Mode mode;
   private int scroll;
   private int maxScroll;
   private int tabScroll;
   private int tabMaxScroll;
   private boolean previewDragging;
   private float previewYaw;
   private float previewPitch;
   private float previewZoom;
   private CosmeticPreviewPlayer previewPlayer;

   public CosmeticsScreen() {
      super(class_2561.method_43470("Cosmetics"));
      this.mode = CosmeticsScreen.Mode.WARDROBE;
      this.scroll = 0;
      this.maxScroll = 0;
      this.tabScroll = 0;
      this.tabMaxScroll = 0;
      this.previewDragging = false;
      this.previewYaw = 0.0F;
      this.previewPitch = 0.0F;
      this.previewZoom = 1.0F;
   }

   private static boolean in(int[] r, double mx, double my) {
      return mx >= (double)r[0] && mx < (double)(r[0] + r[2]) && my >= (double)r[1] && my < (double)(r[1] + r[3]);
   }

   private void drawText(class_332 g, String s, int x, int y, int color) {
      g.method_51433(this.field_22793, s, x, y, color, false);
   }

   private void drawOutline(class_332 g, int x, int y, int w, int h, int color) {
      g.method_25294(x, y, x + w, y + 1, color);
      g.method_25294(x, y + h - 1, x + w, y + h, color);
      g.method_25294(x, y + 1, x + 1, y + h - 1, color);
      g.method_25294(x + w - 1, y + 1, x + w, y + h - 1, color);
   }

   public void method_25394(class_332 g, int mouseX, int mouseY, float partial) {
      g.method_25294(0, 0, this.field_22789, this.field_22790, -1207959552);
      if (!CosmeticsAvailability.AVAILABLE) {
         this.drawText(g, "Cosmetics are disabled by tgclient.cosmetics.disabled.", 20, this.field_22790 / 2, -1);
         this.drawText(g, "Press Esc to return.", 20, this.field_22790 / 2 + 16, -1);
      } else {
         int[] frame = MenuScreenChrome.guiBounds();
         int x0 = frame[0];
         int y0 = frame[1];
         int panelW = frame[2];
         int panelH = frame[3];
         MenuScreenChrome.paint(g, "COSMETICS", "\uf19e", mouseX, mouseY);
         this.closeRect = MenuScreenChrome.guiCloseBounds();
         int modesY = y0 + 1;
         this.renderModes(g, mouseX, mouseY, x0 + 10, modesY, panelW - 20);
         int tabsY = modesY + 32;
         this.renderTabs(g, mouseX, mouseY, x0 + 10, tabsY, panelW - 20);
         int bodyY = tabsY + 24 + 3 + 1;
         int bodyH = y0 + panelH - bodyY;
         g.method_25294(x0, bodyY - 1, x0 + panelW, bodyY, -13421773);
         int listX = x0 + 10;
         int listW = Math.max(145, Math.min(310, Math.round((float)panelW * 0.36F)));
         int previewX = listX + listW + 10;
         int previewW = x0 + panelW - 10 - previewX;
         this.renderControls(g, mouseX, mouseY, listX, bodyY + 10, listW);
         this.renderList(g, mouseX, mouseY, listX, bodyY + 10 + 26, listW, bodyH - 10 - 26 - 10);
         g.method_25294(previewX - 1, bodyY, previewX, y0 + panelH, -13421773);
         this.renderPreview(g, mouseX, mouseY, previewX, bodyY, previewW, bodyH);
      }
   }

   private void renderModes(class_332 g, int mouseX, int mouseY, int x, int y, int w) {
      int buttonY = y + 5;
      int wardrobeW = this.field_22793.method_1727("Wardrobe") + 20;
      int dressW = this.field_22793.method_1727("Dress Room") + 20;
      this.wardrobeRect = new int[]{x, buttonY, wardrobeW, 22};
      this.dressRect = new int[]{x + wardrobeW + 5, buttonY, dressW, 22};
      this.renderModeButton(g, mouseX, mouseY, this.wardrobeRect, "Wardrobe", this.mode == CosmeticsScreen.Mode.WARDROBE);
      this.renderModeButton(g, mouseX, mouseY, this.dressRect, "Dress Room", this.mode == CosmeticsScreen.Mode.DRESS);
      String help = this.mode == CosmeticsScreen.Mode.DRESS ? "Try anything. Your preview is private and temporary." : "Equip cosmetics you own. Changes are saved to your account.";
      int helpX = x + w - this.field_22793.method_1727(help);
      if (helpX > this.dressRect[0] + this.dressRect[2] + 10) {
         this.drawText(g, help, helpX, y + 12, -6052957);
      }

   }

   private void renderModeButton(class_332 g, int mouseX, int mouseY, int[] rect, String label, boolean active) {
      boolean hover = in(rect, (double)mouseX, (double)mouseY);
      g.method_25294(rect[0], rect[1], rect[0] + rect[2], rect[1] + rect[3], active ? -11633665 : (hover ? -14277082 : -15329770));
      this.drawText(g, label, rect[0] + (rect[2] - this.field_22793.method_1727(label)) / 2, rect[1] + 7, !active && !hover ? -6052957 : -1);
   }

   private void renderTabs(class_332 g, int mouseX, int mouseY, int x, int y, int w) {
      this.catRects.clear();
      this.tabsRect = new int[]{x, y, w, 27};
      int[] tabW = new int[CATS.size()];
      int total = 0;

      for(int i = 0; i < CATS.size(); ++i) {
         tabW[i] = this.field_22793.method_1727(((Cat)CATS.get(i)).label()) + 16;
         total += tabW[i] + (i == 0 ? 0 : 2);
      }

      this.tabMaxScroll = Math.max(0, total - w);
      this.tabScroll = Math.min(this.tabScroll, this.tabMaxScroll);
      g.method_44379(x, y, x + w, y + 24);
      int tx = x - this.tabScroll;

      for(int i = 0; i < CATS.size(); ++i) {
         if (tx + tabW[i] > x && tx < x + w) {
            int hitX = Math.max(tx, x);
            int hitW = Math.min(tx + tabW[i], x + w) - hitX;
            boolean sel = i == this.selected;
            boolean hover = mouseX >= hitX && mouseX < hitX + hitW && mouseY >= y && mouseY < y + 24;
            if (sel) {
               g.method_25294(tx, y, tx + tabW[i], y + 24, -14277082);
               g.method_25294(tx, y + 24 - 2, tx + tabW[i], y + 24, -11633665);
            } else if (hover) {
               g.method_25294(tx, y, tx + tabW[i], y + 24, -15329770);
            }

            this.drawText(g, ((Cat)CATS.get(i)).label(), tx + 8, y + 8, !sel && !hover ? -6052957 : -1);
            this.catRects.add(new int[]{hitX, y, hitW, 24, i});
         }

         tx += tabW[i] + 2;
      }

      g.method_44380();
      if (this.tabMaxScroll > 0) {
         int barW = Math.max(12, Math.round((float)w * ((float)w / (float)total)));
         int barX = x + Math.round((float)(w - barW) * ((float)this.tabScroll / (float)this.tabMaxScroll));
         int barY = y + 24 + 1;
         g.method_25294(x, barY, x + w, barY + 2, -15329770);
         g.method_25294(barX, barY, barX + barW, barY + 2, -13421773);
      }

   }

   private void renderControls(class_332 g, int mouseX, int mouseY, int x, int y, int w) {
      int h = 18;
      g.method_25294(x, y, x + w, y + h, -15329770);
      if (this.searchFocused) {
         this.drawOutline(g, x, y, w, h, -11633665);
      }

      boolean placeholder = this.searchText.isEmpty() && !this.searchFocused;
      this.drawText(g, placeholder ? "Search..." : this.searchText, x + 6, y + (h - 8) / 2, placeholder ? -6052957 : -1);
      if (this.searchFocused) {
         int caretX = x + 6 + this.field_22793.method_1727(this.searchText);
         g.method_25294(caretX + 1, y + 4, caretX + 2, y + h - 4, -1);
      }

      this.searchRect = new int[]{x, y, w, h};
   }

   private void renderList(class_332 g, int mouseX, int mouseY, int x, int y, int w, int h) {
      this.rowRects.clear();
      Cat cat = (Cat)CATS.get(this.selected);
      List<Entry> entries = this.visibleEntries(cat);
      if (entries.isEmpty()) {
         this.drawText(g, this.catalogStatus(), x, y + 4, -6052957);
         this.maxScroll = 0;
      } else {
         int step = 22;
         this.maxScroll = Math.max(0, entries.size() * step - h);
         this.scroll = Math.min(this.scroll, this.maxScroll);
         boolean overflow = this.maxScroll > 0;
         int rowW = overflow ? w - 4 : w;
         g.method_44379(x, y, x + w, y + h);

         for(int i = 0; i < entries.size(); ++i) {
            Entry e = (Entry)entries.get(i);
            int ry = y + i * step - this.scroll;
            if (ry + 20 >= y && ry <= y + h) {
               boolean actionable = this.mode == CosmeticsScreen.Mode.DRESS || e.owned() && TgClientCoreClient.canEquipOwn();
               boolean hover = actionable && mouseX >= x && mouseX < x + rowW && mouseY >= ry && mouseY < ry + 20 && mouseY >= y && mouseY < y + h;
               boolean active = this.mode == CosmeticsScreen.Mode.DRESS ? TgClientCoreClient.localEquip().isPreviewActive(cat.key(), e.entry().id()) : TgClientCoreClient.localEquip().isActive(cat.key(), e.entry().id());
               g.method_25294(x, ry, x + rowW, ry + 20, hover ? -14277082 : -15329770);
               if (active) {
                  g.method_25294(x, ry, x + 2, ry + 20, this.mode == CosmeticsScreen.Mode.DRESS ? -11633665 : -11751570);
               }

               this.drawText(g, e.entry().label(), x + 10, ry + 6, !actionable ? -6052957 : (active ? (this.mode == CosmeticsScreen.Mode.DRESS ? -11633665 : -11751570) : -1));
               String status = this.mode == CosmeticsScreen.Mode.DRESS ? (active ? "trying on" : (e.owned() ? "owned" : "preview")) : (active ? "equipped" : (TgClientCoreClient.canEquipOwn() ? "" : "sign in"));
               if (!status.isEmpty()) {
                  this.drawText(g, status, x + rowW - 6 - this.field_22793.method_1727(status), ry + 6, active ? (this.mode == CosmeticsScreen.Mode.DRESS ? -11633665 : -11751570) : -6052957);
               }

               this.rowRects.add(new Object[]{x, ry, rowW, 20, e});
            }
         }

         g.method_44380();
         if (overflow) {
            int barH = Math.max(12, Math.round((float)h * ((float)h / (float)(entries.size() * step))));
            int barY = y + Math.round((float)(h - barH) * ((float)this.scroll / (float)this.maxScroll));
            g.method_25294(x + w - 2, y, x + w, y + h, -15329770);
            g.method_25294(x + w - 2, barY, x + w, barY + barH, -13421773);
         }

      }
   }

   private List<Entry> visibleEntries(Cat cat) {
      Set<String> owned = TgClientCoreClient.cache().owned(this.field_22787.method_1548().method_44717());
      String q = this.searchText.trim().toLowerCase(Locale.ROOT);
      List<Entry> out = new ArrayList();

      for(CatalogEntry e : this.mode == CosmeticsScreen.Mode.WARDROBE ? TgClientCoreClient.cache().wardrobe(this.field_22787.method_1548().method_44717()) : TgClientCoreClient.cache().catalog()) {
         if (cat.key().equals(e.category())) {
            boolean isOwned = e.defaultOwned() || owned.contains(e.id());
            if ((this.mode != CosmeticsScreen.Mode.WARDROBE || isOwned) && (q.isEmpty() || e.label().toLowerCase(Locale.ROOT).contains(q) || e.id().toLowerCase(Locale.ROOT).contains(q))) {
               out.add(new Entry(e, isOwned));
            }
         }
      }

      return out;
   }

   private String catalogStatus() {
      if (TgClientCoreClient.cache().isCatalogUnavailable()) {
         return "Catalog unavailable. Retrying...";
      } else if (TgClientCoreClient.cache().isCatalogLoaded()) {
         return this.mode == CosmeticsScreen.Mode.DRESS ? "No catalog items in this category." : "No owned items in this category.";
      } else {
         return "Loading...";
      }
   }

   private void renderPreview(class_332 g, int mouseX, int mouseY, int x, int bodyY, int w, int bodyH) {
      int top = bodyY + 10;
      int bottom = bodyY + bodyH - 10;
      this.previewRect = new int[]{x, top, w, bottom - top};
      String title = this.mode == CosmeticsScreen.Mode.DRESS ? "Dress Room" : "Your equipped look";
      String subtitle = this.mode == CosmeticsScreen.Mode.DRESS ? "Preview owned and unowned items together" : "This is what other TgClient users can see";
      this.drawText(g, title, x + (w - this.field_22793.method_1727(title)) / 2, top + 3, -1);
      if (this.field_22793.method_1727(subtitle) + 20 < w) {
         this.drawText(g, subtitle, x + (w - this.field_22793.method_1727(subtitle)) / 2, top + 17, -6052957);
      }

      String clearLabel = this.mode == CosmeticsScreen.Mode.DRESS ? "Clear preview" : "Unequip all";
      int clearW = this.field_22793.method_1727(clearLabel) + 18;
      this.clearRect = new int[]{x + (w - clearW) / 2, bottom - 23, clearW, 20};
      boolean clearEnabled = this.mode == CosmeticsScreen.Mode.DRESS ? TgClientCoreClient.localEquip().hasPreview() : TgClientCoreClient.canEquipOwn();
      boolean clearHover = clearEnabled && in(this.clearRect, (double)mouseX, (double)mouseY);
      g.method_25294(this.clearRect[0], this.clearRect[1], this.clearRect[0] + this.clearRect[2], this.clearRect[1] + this.clearRect[3], clearHover ? -14277082 : -15329770);
      this.drawText(g, clearLabel, this.clearRect[0] + 9, this.clearRect[1] + 6, clearEnabled ? -1 : -6052957);
      int modelTop = top + 30;
      int modelBottom = bottom - 28;
      int size = Math.max(10, Math.round(Math.min((float)(modelBottom - modelTop) * 0.43F, (float)w * 0.46F) * this.previewZoom));
      Quaternionf pose = (new Quaternionf()).rotateZ((float)Math.PI);
      Quaternionf tilt = (new Quaternionf()).rotateX(this.previewPitch * ((float)Math.PI / 180F));
      pose.mul(tilt);
      if (this.previewPlayer == null) {
         this.previewPlayer = CosmeticPreviewPlayer.create(this.field_22787);
      }

      if (this.previewPlayer == null) {
         this.drawText(g, CosmeticPreviewPlayer.preparationFailed() ? "Preview unavailable" : "Preparing preview...", x + 10, modelTop + 10, -6052957);
      } else {
         CosmeticPreviewPlayer player = this.previewPlayer;
         player.advancePreviewTime();
         if (TgClientCoreClient.localEquip().isAssetUnavailable()) {
            this.drawText(g, "Asset unavailable. Select again to retry.", x + 10, modelTop, -6052957);
         }

         for(class_1304 slot : class_1304.values()) {
            player.method_5673(slot, this.field_22787.field_1724 == null ? class_1799.field_8037 : this.field_22787.field_1724.method_6118(slot).method_7972());
         }

         PlayerCosmetics look = this.mode == CosmeticsScreen.Mode.DRESS ? TgClientCoreClient.localEquip().forPreview() : TgClientCoreClient.localEquip().forRender();
         if (!look.shields().isEmpty() && !player.method_6047().method_31574(class_1802.field_8255) && !player.method_6079().method_31574(class_1802.field_8255)) {
            player.method_5673(class_1304.field_6171, new class_1799(class_1802.field_8255));
         }

         if (this.mode == CosmeticsScreen.Mode.DRESS) {
            TgClientCoreClient.beginCosmeticPreviewRender();
         }

         class_898 dispatcher = this.field_22787.method_1561();
         class_4184 previousCamera = dispatcher.field_4686;
         if (previousCamera == null) {
            dispatcher.field_4686 = new class_4184();
         }

         class_10017 state;
         try {
            state = this.field_22787.method_1561().method_72977(player, 1.0F);
         } finally {
            dispatcher.field_4686 = previousCamera;
            if (this.mode == CosmeticsScreen.Mode.DRESS) {
               TgClientCoreClient.endCosmeticPreviewRender();
            }

         }

         state.field_61820 = 15728880;
         state.field_61823.clear();
         state.field_61821 = 0;
         if (state instanceof class_10042) {
            class_10042 living = (class_10042)state;
            living.field_53446 = 180.0F + this.previewYaw;
            living.field_53447 = 0.0F;
            living.field_53448 = 0.0F;
            living.field_53329 /= living.field_53453;
            living.field_53330 /= living.field_53453;
            living.field_53453 = 1.0F;
         }

         Vector3f translation = new Vector3f(0.0F, state.field_53330 / 2.0F + 0.0625F, 0.0F);
         g.method_70856(state, (float)size, translation, pose, tilt, x, modelTop, x + w, modelBottom);
      }
   }

   public boolean method_25402(class_11909 event, boolean doubled) {
      if (event.method_74245() == 0) {
         double mx = event.comp_4798();
         double my = event.comp_4799();
         if (in(this.closeRect, mx, my)) {
            this.method_25419();
            return true;
         }

         if (in(this.wardrobeRect, mx, my) || in(this.dressRect, mx, my)) {
            this.mode = in(this.dressRect, mx, my) ? CosmeticsScreen.Mode.DRESS : CosmeticsScreen.Mode.WARDROBE;
            this.scroll = 0;
            this.searchFocused = false;
            return true;
         }

         for(int[] r : this.catRects) {
            if (in(r, mx, my)) {
               if (this.selected != r[4]) {
                  this.selected = r[4];
                  this.scroll = 0;
               }

               this.searchFocused = false;
               return true;
            }
         }

         this.searchFocused = in(this.searchRect, mx, my);
         if (this.searchFocused) {
            return true;
         }

         for(Object[] r : this.rowRects) {
            if (in(new int[]{(Integer)r[0], (Integer)r[1], (Integer)r[2], (Integer)r[3]}, mx, my)) {
               Entry entry = (Entry)r[4];
               if (this.mode == CosmeticsScreen.Mode.DRESS) {
                  TgClientCoreClient.localEquip().togglePreview(entry.entry());
               } else if (entry.owned() && TgClientCoreClient.canEquipOwn()) {
                  TgClientCoreClient.localEquip().toggle(entry.entry());
               }

               return true;
            }
         }

         if (in(this.clearRect, mx, my)) {
            if (this.mode == CosmeticsScreen.Mode.DRESS) {
               TgClientCoreClient.localEquip().clearPreview();
            } else if (TgClientCoreClient.canEquipOwn()) {
               TgClientCoreClient.localEquip().clear();
            }

            return true;
         }

         if (in(this.previewRect, mx, my)) {
            this.previewDragging = true;
            return true;
         }
      }

      return super.method_25402(event, doubled);
   }

   public boolean method_25403(class_11909 event, double dragX, double dragY) {
      if (this.previewDragging) {
         this.previewYaw = (this.previewYaw - (float)dragX * 1.2F) % 360.0F;
         this.previewPitch = Math.max(-35.0F, Math.min(35.0F, this.previewPitch + (float)dragY * 0.8F));
         return true;
      } else {
         return super.method_25403(event, dragX, dragY);
      }
   }

   public boolean method_25406(class_11909 event) {
      if (this.previewDragging && event.method_74245() == 0) {
         this.previewDragging = false;
         return true;
      } else {
         return super.method_25406(event);
      }
   }

   public boolean method_25401(double mouseX, double mouseY, double scrollX, double scrollY) {
      if (in(this.tabsRect, mouseX, mouseY)) {
         if (this.tabMaxScroll > 0) {
            double d = scrollX != (double)0.0F ? -scrollX : scrollY;
            this.tabScroll = Math.max(0, Math.min(this.tabMaxScroll, this.tabScroll - (int)Math.round(d * (double)24.0F)));
         }

         return true;
      } else if (in(this.previewRect, mouseX, mouseY)) {
         this.previewZoom = Math.max(0.6F, Math.min(2.5F, this.previewZoom + (float)scrollY * 0.12F));
         return true;
      } else if (this.maxScroll > 0) {
         this.scroll = Math.max(0, Math.min(this.maxScroll, this.scroll - (int)Math.round(scrollY * (double)20.0F)));
         return true;
      } else {
         return super.method_25401(mouseX, mouseY, scrollX, scrollY);
      }
   }

   public boolean method_25400(class_11905 event) {
      if (this.searchFocused) {
         int cp = event.comp_4793();
         if (cp >= 32 && cp != 127 && this.searchText.length() < 32) {
            String var10001 = this.searchText;
            this.searchText = var10001 + event.method_74226();
            this.scroll = 0;
            return true;
         }
      }

      return super.method_25400(event);
   }

   public boolean method_25404(class_11908 event) {
      if (this.searchFocused) {
         int key = event.comp_4795();
         if (key == 259) {
            if (!this.searchText.isEmpty()) {
               this.searchText = this.searchText.substring(0, this.searchText.length() - 1);
            }

            this.scroll = 0;
            return true;
         }

         if (key == 256 || key == 257 || key == 335) {
            this.searchFocused = false;
            return true;
         }
      }

      return super.method_25404(event);
   }

   public boolean method_25421() {
      return false;
   }

   public void method_25432() {
      this.previewPlayer = null;
      TgClientCoreClient.localEquip().clearPreview();
      super.method_25432();
   }

   @Environment(EnvType.CLIENT)
   private static enum Mode {
      WARDROBE,
      DRESS;

      // $FF: synthetic method
      private static Mode[] $values() {
         return new Mode[]{WARDROBE, DRESS};
      }
   }

   @Environment(EnvType.CLIENT)
   private static record Cat(String key, String label) {
   }

   @Environment(EnvType.CLIENT)
   private static record Entry(CatalogEntry entry, boolean owned) {
   }
}
