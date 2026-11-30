package net.tgclient.hud.gui.screens;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.TgClientHUDClient;
import net.tgclient.hud.core.ClientSettings;
import net.tgclient.hud.core.ModuleManager;
import net.tgclient.hud.gui.DisplaySpace;
import net.tgclient.hud.gui.TgClientFonts;
import net.tgclient.hud.gui.TgClientUI;
import net.tgclient.hud.gui.MenuScreenChrome;
import net.tgclient.hud.gui.widgets.ModuleCard;
import net.tgclient.hud.gui.widgets.ScrollablePanel;
import net.tgclient.hud.launcher.LauncherRenderer;
import net.tgclient.hud.launcher.OptionalMenuIntegrations;
import net.tgclient.hud.layout.HudControls;
import net.tgclient.hud.layout.MenuIconButton;
import net.tgclient.hud.layout.MenuPanelLayout;
import net.tgclient.hud.layout.ModPreviewLayout;
import net.tgclient.hud.layout.PresetListLayout;
import net.tgclient.hud.layout.Scrollbar;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.render.AnimationUtils;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;

@Environment(EnvType.CLIENT)
public class ClickGUIScreen extends class_437 {
   private static ClickGUIScreen INSTANCE;
   private ScrollablePanel modulePanel;
   private static Category savedCategory = null;
   private static final Map<Category, Double> savedScrollPositions = new HashMap();
   private static double savedAllScrollPosition = (double)0.0F;
   private Category selectedCategory = null;
   private String searchQuery = "";
   private boolean searchFocused = false;
   private ActionDialog actionDialog;
   private int presetScroll;
   private final Scrollbar presetScrollbar;
   private int panelX;
   private int panelY;
   private int panelWidth;
   private int panelHeight;
   private int layoutDisplayWidth;
   private int layoutDisplayHeight;
   private float layoutTextScale;
   private static final int HEADER_ROW_GAP = 12;
   private static final int HEADER_PANEL_GAP = 12;
   private static final int NAV_BUTTON_H = 52;
   private static final int NAV_BUTTON_W = 58;
   private static final int CATEGORY_BAR_HEIGHT = 62;
   private static final int MODULE_GRID_TOP_GAP = 12;
   private static final int CONTENT_PAD = 24;
   private static final int CATEGORY_TAB_HEIGHT = 41;
   private static final int TAB_SPACING = 10;
   private static final int SEARCH_WIDTH = 320;
   private static final int CLOSE_BUTTON_SIZE = 48;
   private static final float MATERIAL_SYMBOL_Y_OFFSET = 2.0F;
   private int presetRowHeight;
   private static final int PRESET_ROW_GAP = 10;
   private static final int PRESET_CONTENT_TOP = 88;
   private String appliedPreset;
   private static final int RESET_DIALOG_W = 420;
   private static final int RESET_DIALOG_H = 156;
   private static final int RESET_DIALOG_PAD = 24;
   private static final int RESET_BUTTON_TOP = 76;
   private static final int RESET_BUTTON_H = 54;
   private static final int RESET_BUTTON_GAP = 18;
   private AnimationUtils.Animation openAnimation;
   private final float[] tabHoverProgress;
   private long lastUpdate;
   private long cursorBlinkTime;

   private PresetListLayout presetLayout() {
      return new PresetListLayout(this.panelX, this.panelY, this.panelWidth, this.panelHeight, 88);
   }

   private int presetMaximum() {
      return this.presetLayout().maximum(TgClientHUDClient.getInstance().getModuleManager().getHudPresets().size(), this.presetRowHeight, 10);
   }

   private boolean pressPresetScrollbar(double mouseX, double mouseY) {
      if (this.actionDialog == ClickGUIScreen.ActionDialog.PRESETS && this.presetMaximum() > 0 && Scrollbar.hit(mouseX, mouseY, this.presetLayout().x(), this.presetLayout().y(), this.presetLayout().width(), this.presetLayout().height())) {
         this.presetScroll = (int)this.presetScrollbar.press(mouseY, this.presetLayout().y(), this.presetLayout().height(), (double)this.presetMaximum(), (double)this.presetScroll);
         return true;
      } else {
         return false;
      }
   }

   private boolean dragPresetScrollbar(double mouseY) {
      if (!this.presetScrollbar.isDragging()) {
         return false;
      } else {
         this.presetScroll = (int)this.presetScrollbar.drag(mouseY, this.presetLayout().y(), this.presetLayout().height(), (double)this.presetMaximum());
         return true;
      }
   }

   public ClickGUIScreen showPage(boolean presets) {
      this.openAnimation = new AnimationUtils.Animation(1.0F, 200L);
      this.actionDialog = presets ? ClickGUIScreen.ActionDialog.PRESETS : ClickGUIScreen.ActionDialog.NONE;
      this.searchFocused = false;
      return this;
   }

   public ClickGUIScreen() {
      super(class_2561.method_43470("TgClientHUD"));
      this.actionDialog = ClickGUIScreen.ActionDialog.NONE;
      this.presetScrollbar = new Scrollbar();
      this.layoutDisplayWidth = -1;
      this.layoutDisplayHeight = -1;
      this.layoutTextScale = -1.0F;
      this.presetRowHeight = 70;
      this.tabHoverProgress = new float[Category.values().length + 1];
      this.lastUpdate = System.currentTimeMillis();
      this.cursorBlinkTime = 0L;
      INSTANCE = this;
   }

   public static ClickGUIScreen getInstance() {
      if (INSTANCE == null) {
         INSTANCE = new ClickGUIScreen();
      }

      return INSTANCE;
   }

   protected void method_25426() {
      this.selectedCategory = savedCategory;
      if (this.openAnimation == null) {
         this.openAnimation = new AnimationUtils.Animation(0.0F, 200L);
         this.openAnimation.setEasing(AnimationUtils::easeOutCubic);
      }

      this.openAnimation.animateTo(1.0F);
      this.rebuildPhysicalLayout(this.modulePanel == null);
   }

   private void rebuildPhysicalLayout(boolean restoreSavedScroll) {
      double currentScroll = this.modulePanel != null ? this.modulePanel.getScrollOffset() : (double)0.0F;
      int displayWidth = DisplaySpace.width();
      int displayHeight = DisplaySpace.height();
      int[] frame = ModPreviewLayout.menuBounds(displayWidth, displayHeight, minimumPanelWidthForControls());
      this.panelX = frame[0];
      this.panelY = frame[1];
      this.panelWidth = frame[2];
      this.panelHeight = frame[3];
      this.presetRowHeight = MenuPanelLayout.presetRowHeight(this.panelHeight, TgClientHUDClient.getInstance().getModuleManager().getHudPresets().size(), this.uiLineHeight());
      this.presetScroll = Math.max(0, Math.min(this.presetMaximum(), this.presetScroll));
      int modulePanelY = this.panelY + 62 + 12;
      int modulePanelHeight = this.panelHeight - 62 - 12 - 24;
      this.modulePanel = new ScrollablePanel(this.panelX + 24, modulePanelY, this.panelWidth - 48, modulePanelHeight);
      this.updateModuleList();
      if (!restoreSavedScroll) {
         this.modulePanel.setScrollOffset(currentScroll);
      } else if (this.selectedCategory == null) {
         this.modulePanel.setScrollOffset(savedAllScrollPosition);
      } else if (savedScrollPositions.containsKey(this.selectedCategory)) {
         this.modulePanel.setScrollOffset((Double)savedScrollPositions.get(this.selectedCategory));
      }

      this.layoutDisplayWidth = displayWidth;
      this.layoutDisplayHeight = displayHeight;
      this.layoutTextScale = TgClientFonts.bodyScale();
   }

   private void ensurePhysicalLayoutCurrent() {
      int displayWidth = DisplaySpace.width();
      int displayHeight = DisplaySpace.height();
      float textScale = TgClientFonts.bodyScale();
      if (displayWidth != this.layoutDisplayWidth || displayHeight != this.layoutDisplayHeight || Float.compare(textScale, this.layoutTextScale) != 0) {
         this.rebuildPhysicalLayout(false);
      }

   }

   private void selectCategory(Category category) {
      if (this.selectedCategory != category) {
         if (this.modulePanel != null) {
            if (this.selectedCategory == null) {
               savedAllScrollPosition = this.modulePanel.getScrollOffset();
            } else {
               savedScrollPositions.put(this.selectedCategory, this.modulePanel.getScrollOffset());
            }
         }

         this.selectedCategory = category;
         savedCategory = category;
         this.updateModuleList();
         if (this.modulePanel != null) {
            if (category == null && savedAllScrollPosition > (double)0.0F) {
               this.modulePanel.setScrollOffset(savedAllScrollPosition);
            } else if (category != null && savedScrollPositions.containsKey(category)) {
               this.modulePanel.setScrollOffset((Double)savedScrollPositions.get(category));
            } else {
               this.modulePanel.setScrollOffset((double)0.0F);
            }
         }
      }

   }

   private void updateModuleList() {
      List<ModuleCard> cards = new ArrayList();
      List<Module> modules;
      if (this.selectedCategory == null) {
         modules = TgClientHUDClient.getInstance().getModuleManager().getModules();
      } else {
         modules = TgClientHUDClient.getInstance().getModuleManager().getModulesByCategory(this.selectedCategory);
      }

      for(Module module : modules) {
         ModuleCard card = new ModuleCard(module, 0, 0, 232, 186, (m) -> {
            TgClientHUDClient.getInstance().getModuleManager().toggleModule(m);
            TgClientHUDClient.getInstance().getModuleManager().saveConfig();
         }, (m) -> this.field_22787.method_1507(new ModuleConfigScreen(m, this)));
         if (card.matchesSearch(this.searchQuery)) {
            cards.add(card);
         }
      }

      if (this.modulePanel != null) {
         this.modulePanel.setCards(cards);
      }

   }

   public void method_25420(class_332 graphics, int mouseX, int mouseY, float delta) {
      graphics.method_25294(0, 0, DisplaySpace.width(), DisplaySpace.height(), TgClientUI.withAlpha(-16777216, 55));
   }

   public void method_25394(class_332 graphics, int mouseX, int mouseY, float delta) {
      this.ensurePhysicalLayoutCurrent();
      int pxMouseX = DisplaySpace.mouseX((double)mouseX);
      int pxMouseY = DisplaySpace.mouseY((double)mouseY);
      DisplaySpace.push(graphics);
      this.method_25420(graphics, pxMouseX, pxMouseY, delta);
      long now = System.currentTimeMillis();
      float dt = (float)(now - this.lastUpdate) / 1000.0F;
      this.lastUpdate = now;
      float animProgress = this.openAnimation.getValue();
      int animatedPanelY = (int)((float)this.panelY + (1.0F - animProgress) * 18.0F);
      int alpha = (int)(animProgress * 255.0F);
      this.drawPanelBackground(graphics, this.panelX, animatedPanelY, this.panelWidth, this.panelHeight, alpha);
      if (this.actionDialog == ClickGUIScreen.ActionDialog.PRESETS) {
         this.drawHeader(graphics, alpha, pxMouseX, pxMouseY);
         this.drawActionDialog(graphics, pxMouseX, pxMouseY, alpha);
         this.drawHeaderTooltip(graphics, pxMouseX, pxMouseY);
         DisplaySpace.pop(graphics);
      } else {
         this.drawHeader(graphics, alpha, pxMouseX, pxMouseY);
         this.drawCategoryTabs(graphics, this.panelX, animatedPanelY, pxMouseX, pxMouseY, alpha, dt);
         this.drawSearchBar(graphics, this.panelX, animatedPanelY, this.panelWidth, pxMouseX, pxMouseY, alpha);
         if (this.modulePanel != null) {
            this.modulePanel.setY(animatedPanelY + 62 + 12);
            this.modulePanel.render(graphics, pxMouseX, pxMouseY);
         }

         if (this.actionDialog != ClickGUIScreen.ActionDialog.NONE) {
            this.drawActionDialog(graphics, pxMouseX, pxMouseY, alpha);
         }

         if (this.actionDialog != ClickGUIScreen.ActionDialog.RESET) {
            this.drawHeaderTooltip(graphics, pxMouseX, pxMouseY);
         }

         DisplaySpace.pop(graphics);
      }
   }

   private void drawPanelBackground(class_332 graphics, int x, int y, int w, int h, int alpha) {
      MenuScreenChrome.panel(graphics, x, y, w, h, alpha);
   }

   private void drawHeader(class_332 graphics, int alpha, int mouseX, int mouseY) {
      MenuScreenChrome.header(graphics, this.panelX, this.panelY, this.panelWidth, this.actionDialog == ClickGUIScreen.ActionDialog.PRESETS ? "PRESETS" : "MOD MENU", "\ue871", alpha, mouseX, mouseY);
   }

   private void drawHeaderTooltip(class_332 graphics, int mouseX, int mouseY) {
      int[][] buttons = new int[][]{MenuPanelLayout.settingsBounds(this.panelX, this.panelY), MenuPanelLayout.presetsBounds(this.panelX, this.panelY), MenuPanelLayout.socialsBounds(this.panelX, this.panelY)};
      String[] labels = new String[]{"Settings", "Presets", "Socials"};

      for(int i = 0; i < buttons.length; ++i) {
         int[] bounds = buttons[i];
         if (HudControls.contains(bounds, (double)mouseX, (double)mouseY)) {
            LauncherRenderer.renderTopBarTooltip(graphics, this.field_22787.field_1772, labels[i], bounds[0] + bounds[2] / 2, bounds[1] + bounds[3] + 6);
         }
      }

   }

   private void drawNavIcon(class_332 graphics, int x, int y, int width, int height, String symbol, int alpha, int mouseX, int mouseY) {
      boolean hovered = mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
      MenuIconButton.draw((rx, ry, w, h, color) -> TgClientUI.rect(graphics, rx, ry, w, h, TgClientUI.withAlpha(color, alpha)), x, y, width, hovered, hovered && this.field_22787.field_1729.method_1608());
      this.drawCenteredMaterialSymbol(graphics, symbol, x + width / 2, y + height / 2 + 2, 2.0F, TgClientUI.withAlpha(hovered ? -723724 : -7303024, alpha));
   }

   private void drawCategoryTabs(class_332 graphics, int x, int y, int mouseX, int mouseY, int alpha, float dt) {
      int tabX = x + 24;
      int tabY = y + 16;
      int tabSpacing = this.getTabSpacing();
      Category[] categories = Category.values();
      int totalTabs = categories.length + 1;

      for(int i = 0; i < totalTabs; ++i) {
         String label = categoryLabel(i, categories);
         int tabWidth = getCategoryTabWidth(label);
         boolean isSelected = i == 0 && this.selectedCategory == null || i > 0 && this.selectedCategory == categories[i - 1];
         boolean isHovered = mouseX >= tabX && mouseX <= tabX + tabWidth && mouseY >= tabY && mouseY <= tabY + 41;
         this.tabHoverProgress[i] = AnimationUtils.smoothDelta(this.tabHoverProgress[i], isHovered ? 1.0F : 0.0F, 0.4F, dt * 60.0F);
         TgClientUI.button(graphics, tabX, tabY, tabWidth, 41, isSelected, isHovered);
         int textColor = TgClientUI.withAlpha(isSelected ? -723724 : TgClientUI.blend(-7303024, -723724, this.tabHoverProgress[i]), alpha);
         this.drawUiText(graphics, label, tabX + (tabWidth - uiTextWidth(label)) / 2, tabY + (41 - this.uiLineHeight()) / 2 + 1, textColor);
         tabX += tabWidth + tabSpacing;
      }

   }

   private static String categoryLabel(int index, Category[] categories) {
      return index == 0 ? "All" : categories[index - 1].getDisplayName();
   }

   private static int getCategoryTabWidth(String label) {
      return Math.max(62, uiTextWidth(label) + 24);
   }

   private static int getActionButtonWidth(String label) {
      return Math.max(62, uiTextWidth(label) + 24);
   }

   private void drawSearchBar(class_332 graphics, int x, int y, int w, int mouseX, int mouseY, int alpha) {
      TopControlsLayout layout = this.getTopControlsLayout(x, y, w);
      int searchHeight = 41;
      this.drawActionButton(graphics, layout.resetX, layout.searchY, layout.resetW, searchHeight, "Reset", this.actionDialog == ClickGUIScreen.ActionDialog.RESET, mouseX, mouseY, alpha);
      int searchBg = this.searchFocused ? TgClientUI.withAlpha(-265935322, alpha) : TgClientUI.withAlpha(-434760170, alpha);
      TgClientUI.borderedSquareRect(graphics, layout.searchX, layout.searchY, layout.searchW, searchHeight, 3, searchBg, this.searchFocused ? TgClientUI.withAlpha(-11633665, alpha) : TgClientUI.withAlpha(-13421773, alpha));
      this.drawCenteredMaterialSymbol(graphics, "\uef7a", layout.searchX + 14, layout.searchY + searchHeight / 2, 1.0F, TgClientUI.withAlpha(-7303024, alpha));
      int textX = layout.searchX + 27;
      int textY = layout.searchY + (searchHeight - this.uiLineHeight()) / 2 + 1;
      if (this.searchQuery.isEmpty() && !this.searchFocused) {
         this.drawUiText(graphics, "Search", textX, textY, TgClientUI.withAlpha(-7303024, alpha));
      } else {
         String displayText = this.searchQuery;
         int maxTextWidth = layout.searchW - 38;
         if (uiTextWidth(displayText) > maxTextWidth) {
            while(uiTextWidth(displayText + "...") > maxTextWidth && displayText.length() > 0) {
               displayText = displayText.substring(1);
            }

            displayText = "..." + displayText;
         }

         this.drawUiText(graphics, displayText, textX, textY, TgClientUI.withAlpha(-723724, alpha));
         if (this.searchFocused) {
            long time = System.currentTimeMillis();
            if ((time - this.cursorBlinkTime) % 1000L < 500L) {
               int cursorX = textX + uiTextWidth(this.searchQuery);
               cursorX = Math.min(cursorX, layout.searchX + layout.searchW - 8);
               graphics.method_25294(cursorX, textY - 2, cursorX + 1, textY + this.uiLineHeight() + 2, TgClientUI.withAlpha(-723724, alpha));
            }
         }
      }

   }

   private void drawActionButton(class_332 graphics, int x, int y, int w, int h, String label, boolean selected, int mouseX, int mouseY, int alpha) {
      boolean hovered = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
      TgClientUI.button(graphics, x, y, w, h, selected, hovered);
      this.drawUiText(graphics, label, x + (w - uiTextWidth(label)) / 2, y + (h - this.uiLineHeight()) / 2 + 1, TgClientUI.withAlpha(-723724, alpha));
   }

   private void drawActionDialog(class_332 graphics, int mouseX, int mouseY, int alpha) {
      int dialogW = this.getActionDialogWidth();
      int dialogH = this.getActionDialogHeight();
      int x = this.getActionDialogX(dialogW);
      int y = this.getActionDialogY(dialogH);
      if (this.actionDialog == ClickGUIScreen.ActionDialog.RESET) {
         graphics.method_25294(this.panelX, this.panelY, this.panelX + this.panelWidth, this.panelY + this.panelHeight, TgClientUI.withAlpha(-16777216, 100));
         graphics.method_25294(x, y, x + dialogW, y + dialogH, TgClientUI.withAlpha(-234025715, alpha));
      }

      if (this.actionDialog == ClickGUIScreen.ActionDialog.RESET) {
         TgClientUI.outline(graphics, x, y, dialogW, dialogH, TgClientUI.withAlpha(-13421773, alpha));
      }

      if (this.actionDialog == ClickGUIScreen.ActionDialog.RESET) {
         this.drawUiText(graphics, "RESET ALL", x + 24, y + 20, -723724);
         String resetDescription = this.fitText("Choose how much of your HUD setup should be reset.", dialogW - 48);
         this.drawUiText(graphics, resetDescription, x + 24, y + 43, -7303024);
         int buttonW = (dialogW - 48 - 18) / 2;
         int leftX = x + 24;
         int rightX = leftX + buttonW + 18;
         this.drawDialogButton(graphics, leftX, y + 76, buttonW, 54, "DEFAULTS", "Restore original setup", mouseX, mouseY, alpha, false);
         this.drawDialogButton(graphics, rightX, y + 76, buttonW, 54, "REMOVE ALL", "Disable every module", mouseX, mouseY, alpha, true);
      } else {
         List<ModuleManager.HudPreset> presets = TgClientHUDClient.getInstance().getModuleManager().getHudPresets();
         MenuScreenChrome.pageHeader(graphics, x, y, dialogW, "PRESETS", this.appliedPreset == null ? "Choose a layout for your HUD" : "Last applied: " + this.appliedPreset, "\ue66b");
         this.presetScroll = Math.max(0, Math.min(this.presetMaximum(), this.presetScroll));
         DisplaySpace.enableScissor(graphics, this.presetLayout().x(), this.presetLayout().y(), this.presetLayout().x() + this.presetLayout().width(), this.presetLayout().y() + this.presetLayout().height());
         int rowY = y + 88 - this.presetScroll;
         int rowX = this.presetLayout().rowX();
         int rowW = this.presetLayout().rowWidth();

         for(int i = 0; i < presets.size(); ++i) {
            if (rowY + this.presetRowHeight >= y + 88 && rowY < this.presetLayout().y() + this.presetLayout().height()) {
               ModuleManager.HudPreset preset = (ModuleManager.HudPreset)presets.get(i);
               boolean hovered = mouseX >= rowX && mouseX <= rowX + rowW && mouseY >= rowY && mouseY <= rowY + this.presetRowHeight;
               int bg = hovered ? -265935322 : -434760170;
               graphics.method_25294(rowX, rowY, rowX + rowW, rowY + this.presetRowHeight, TgClientUI.withAlpha(bg, alpha));
               TgClientUI.outline(graphics, rowX, rowY, rowW, this.presetRowHeight, TgClientUI.withAlpha(hovered ? 1717331565 : -13421773, alpha));
               int accent = this.presetAccent(i);
               graphics.method_25294(rowX + 1, rowY + 1, rowX + 5, rowY + this.presetRowHeight - 1, TgClientUI.withAlpha(accent, alpha));
               String applyText = "Apply";
               int applyW = Math.max(88, uiTextWidth(applyText) + 28);
               int applyH = 32;
               int applyX = rowX + rowW - applyW - 14;
               int applyY = rowY + (this.presetRowHeight - applyH) / 2;
               int textX = rowX + 14;
               this.drawUiText(graphics, preset.name(), textX, rowY + this.presetRowHeight / 2 - this.uiLineHeight() - 3, TgClientUI.withAlpha(hovered ? -723724 : -7303024, alpha));
               String description = this.fitText(preset.description(), applyX - textX - 12);
               this.drawUiText(graphics, description, textX, rowY + this.presetRowHeight / 2 + 3, TgClientUI.withAlpha(-9934744, alpha));
               TgClientUI.button(graphics, applyX, applyY, applyW, applyH, true, hovered);
               this.drawUiText(graphics, applyText, applyX + (applyW - uiTextWidth(applyText)) / 2, applyY + (applyH - this.uiLineHeight()) / 2 + 1, TgClientUI.withAlpha(-723724, alpha));
               rowY += this.presetRowHeight + 10;
            } else {
               rowY += this.presetRowHeight + 10;
            }
         }

         graphics.method_44380();
         this.presetScrollbar.paint((rx, ry, rw, rh, color) -> graphics.method_25294(rx, ry, rx + rw, ry + rh, color), this.presetLayout().x(), this.presetLayout().y(), this.presetLayout().width(), this.presetLayout().height(), (double)this.presetMaximum(), (double)this.presetScroll, (double)mouseX, (double)mouseY);
      }

      if (this.actionDialog != ClickGUIScreen.ActionDialog.PRESETS) {
         int closeSize = 22;
         int closeMargin = this.actionDialog == ClickGUIScreen.ActionDialog.RESET ? 14 : 10;
         boolean closeHovered = mouseX >= x + dialogW - closeSize - closeMargin && mouseX <= x + dialogW - closeMargin && mouseY >= y + closeMargin && mouseY <= y + closeSize + closeMargin;
         TgClientUI.squareRect(graphics, x + dialogW - closeSize - closeMargin, y + closeMargin, closeSize, closeSize, 3, closeHovered ? -265935322 : -434760170);
         this.drawCenteredMaterialSymbol(graphics, "\ue5cd", x + dialogW - closeSize / 2 - closeMargin, y + closeMargin + closeSize / 2, 1.1F, closeHovered ? -723724 : -7303024);
      }
   }

   private int presetAccent(int index) {
      int[] accents = new int[]{-11633665, -11020659, -9193473, -11930, -3704321, -2564638};
      return accents[index % accents.length];
   }

   private void drawDialogButton(class_332 graphics, int x, int y, int w, int h, String title, String subtitle, int mouseX, int mouseY, int alpha, boolean danger) {
      boolean hovered = mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + h;
      TgClientUI.button(graphics, x, y, w, h, danger && hovered, hovered);
      int textPadding = 14;
      this.drawUiText(graphics, title, x + textPadding, y + 11, TgClientUI.withAlpha(-723724, alpha));
      this.drawUiText(graphics, this.fitText(subtitle, w - textPadding * 2), x + textPadding, y + 31, TgClientUI.withAlpha(danger ? -723724 : -9934744, alpha));
   }

   private int getSearchWidth(int availableWidth) {
      return Math.min(320, Math.max(88, availableWidth / 5));
   }

   private int getHeaderNavY() {
      return this.panelY - 12 - 52;
   }

   private int getTabSpacing() {
      return this.panelWidth < 1050 ? 5 : 10;
   }

   private int getNavButtonWidth() {
      return 58;
   }

   private int getNavGap() {
      return 12;
   }

   private int getTabsTotalWidth() {
      int tabSpacing = this.getTabSpacing();
      Category[] categories = Category.values();
      int total = tabSpacing * categories.length;

      for(int i = 0; i < categories.length + 1; ++i) {
         total += getCategoryTabWidth(categoryLabel(i, categories));
      }

      return total;
   }

   public static int minimumPanelWidthForControls() {
      int categoryCount = Category.values().length + 1;
      int tabsWidth = 0;
      Category[] categories = Category.values();

      for(int i = 0; i < categoryCount; ++i) {
         tabsWidth += getCategoryTabWidth(categoryLabel(i, categories));
      }

      tabsWidth += 10 * (categoryCount - 1);
      int actionsWidth = getActionButtonWidth("Reset") + 10;
      return 48 + tabsWidth + 12 + actionsWidth + 88;
   }

   private TopControlsLayout getTopControlsLayout(int x, int y, int w) {
      int contentPad = 24;
      int resetW = getActionButtonWidth("Reset");
      int actionGap = this.getTabSpacing();
      int rightEdge = x + w - contentPad;
      int searchWidth = this.getSearchWidth(w);
      int searchY = y + 16;
      int minActionX = x + contentPad + this.getTabsTotalWidth() + 12;
      int searchX = rightEdge - searchWidth;
      int resetX = searchX - resetW - actionGap;
      if (resetX < minActionX) {
         int shortage = minActionX - resetX;
         searchWidth = Math.max(88, searchWidth - shortage);
         searchX = rightEdge - searchWidth;
         resetX = searchX - resetW - actionGap;
      }

      return new TopControlsLayout(searchX, searchY, searchWidth, resetX, resetW);
   }

   private void drawCenteredComponent(class_332 graphics, class_2561 text, int centerX, int centerY, float scale, int color) {
      float textX = (float)centerX - (float)this.field_22793.method_27525(text) * scale / 2.0F;
      float var10000 = (float)centerY;
      Objects.requireNonNull(this.field_22793);
      float textY = var10000 - 9.0F * scale / 2.0F;
      graphics.method_51448().pushMatrix();
      graphics.method_51448().translate(textX, textY);
      graphics.method_51448().scale(scale, scale);
      graphics.method_51448().translate(-textX, -textY);
      graphics.method_51439(this.field_22793, text, Math.round(textX), Math.round(textY), color, false);
      graphics.method_51448().popMatrix();
   }

   private void drawIconLabelCentered(class_332 graphics, String symbol, String label, int x, int y, int w, int h, float iconScale, int gap, int color) {
      class_2561 icon = TgClientFonts.filledMaterialSymbol(symbol);
      class_2561 labelText = TgClientFonts.strong(label);
      int iconWidth = Math.max(1, Math.round((float)this.field_22793.method_27525(icon) * iconScale));
      float labelScale = TgClientFonts.strongScale();
      int labelWidth = Math.round((float)this.field_22793.method_27525(labelText) * labelScale);
      int contentWidth = iconWidth + gap + labelWidth;
      int contentX = x + (w - contentWidth) / 2;
      this.drawCenteredMaterialSymbol(graphics, symbol, contentX + iconWidth / 2, y + h / 2, iconScale, color);
      this.drawCenteredComponent(graphics, labelText, contentX + iconWidth + gap + labelWidth / 2, y + h / 2, labelScale, color);
   }

   private void drawCenteredMaterialSymbol(class_332 graphics, String symbol, int centerX, int centerY, float scale, int color) {
      int correctedCenterY = centerY + Math.round(2.0F * scale);
      this.drawCenteredComponent(graphics, TgClientFonts.filledMaterialSymbol(symbol), centerX, correctedCenterY, scale, color);
   }

   private void drawUiText(class_332 graphics, String text, int x, int y, int color) {
      float scale = TgClientFonts.bodyScale();
      graphics.method_51448().pushMatrix();
      graphics.method_51448().translate((float)x, (float)y);
      graphics.method_51448().scale(scale, scale);
      graphics.method_51448().translate((float)(-x), (float)(-y));
      graphics.method_51439(this.field_22793, TgClientFonts.body(text), x, y, color, false);
      graphics.method_51448().popMatrix();
   }

   private static int uiTextWidth(String text) {
      return Math.round((float)class_310.method_1551().field_1772.method_27525(TgClientFonts.body(text)) * TgClientFonts.bodyScale());
   }

   private int uiLineHeight() {
      Objects.requireNonNull(this.field_22793);
      return Math.round(9.0F * TgClientFonts.bodyScale());
   }

   private String fitText(String text, int maxWidth) {
      if (uiTextWidth(text) <= maxWidth) {
         return text;
      } else {
         String result;
         for(result = text; result.length() > 1 && uiTextWidth(result + "...") > maxWidth; result = result.substring(0, result.length() - 1)) {
         }

         return result + "...";
      }
   }

   private int getActionDialogWidth() {
      if (this.actionDialog == ClickGUIScreen.ActionDialog.PRESETS) {
         return this.panelWidth;
      } else {
         int widestText = Math.max(uiTextWidth("Restore original setup"), uiTextWidth("Disable every module"));
         int buttonW = widestText + 28;
         int requiredWidth = 66 + buttonW * 2;
         return Math.min(Math.max(420, requiredWidth), Math.max(320, this.panelWidth - 48));
      }
   }

   private int getActionDialogHeight() {
      return this.actionDialog == ClickGUIScreen.ActionDialog.PRESETS ? this.panelHeight : 156;
   }

   private int getActionDialogX(int dialogW) {
      return this.panelX + (this.panelWidth - dialogW) / 2;
   }

   private int getActionDialogY(int dialogH) {
      return this.actionDialog == ClickGUIScreen.ActionDialog.PRESETS ? this.panelY : Math.max(8, Math.min(this.panelY + (this.panelHeight - dialogH) / 2, DisplaySpace.height() - dialogH - 8));
   }

   public void openPresets() {
      this.actionDialog = ClickGUIScreen.ActionDialog.PRESETS;
      this.presetScroll = 0;
   }

   public boolean method_25402(class_11909 event, boolean bl) {
      this.ensurePhysicalLayoutCurrent();
      double mouseX = (double)DisplaySpace.mouseX(event.comp_4798());
      double mouseY = (double)DisplaySpace.mouseY(event.comp_4799());
      int button = event.method_74245();
      float animProgress = this.openAnimation.getValue();
      int animatedPanelY = (int)((float)this.panelY + (1.0F - animProgress) * 18.0F);
      int closeSize = 48;
      int closeX = this.panelX + this.panelWidth - closeSize;
      int closeY = this.getHeaderNavY() + (52 - closeSize) / 2;
      if (mouseX >= (double)closeX && mouseX <= (double)(closeX + closeSize) && mouseY >= (double)closeY && mouseY <= (double)(closeY + closeSize)) {
         this.closeToGame();
         return true;
      } else if (button == 0 && HudControls.contains(MenuPanelLayout.modulesBounds(this.panelX, this.panelY), mouseX, mouseY)) {
         this.showPage(false);
         return true;
      } else if (button == 0 && HudControls.contains(MenuPanelLayout.settingsBounds(this.panelX, this.panelY), mouseX, mouseY)) {
         this.field_22787.method_1507(new ModuleConfigScreen(new ClientSettings(), this));
         return true;
      } else {
         int[] preset = MenuPanelLayout.presetsBounds(this.panelX, this.panelY);
         if (button == 0 && HudControls.contains(preset, mouseX, mouseY)) {
            this.presetScroll = 0;
            this.actionDialog = ClickGUIScreen.ActionDialog.PRESETS;
            this.searchFocused = false;
            return true;
         } else if (button == 0 && HudControls.contains(MenuPanelLayout.socialsBounds(this.panelX, this.panelY), mouseX, mouseY)) {
            OptionalMenuIntegrations.openMenuAction("chat", this);
            return true;
         } else if (this.actionDialog != ClickGUIScreen.ActionDialog.NONE) {
            return button == 0 ? this.handleActionDialogClick(mouseX, mouseY) : true;
         } else {
            TopControlsLayout controls = this.getTopControlsLayout(this.panelX, animatedPanelY, this.panelWidth);
            if (button == 0 && mouseY >= (double)controls.searchY && mouseY <= (double)(controls.searchY + 41) && mouseX >= (double)controls.resetX && mouseX <= (double)(controls.resetX + controls.resetW)) {
               this.actionDialog = ClickGUIScreen.ActionDialog.RESET;
               this.searchFocused = false;
               return true;
            } else if (mouseX >= (double)controls.searchX && mouseX <= (double)(controls.searchX + controls.searchW) && mouseY >= (double)controls.searchY && mouseY <= (double)(controls.searchY + 41)) {
               this.searchFocused = true;
               this.cursorBlinkTime = System.currentTimeMillis();
               return true;
            } else {
               this.searchFocused = false;
               if (button == 0) {
                  int tabX = this.panelX + 24;
                  int tabY = animatedPanelY + 16;
                  Category[] categories = Category.values();
                  int tabSpacing = this.getTabSpacing();

                  for(int i = 0; i < categories.length + 1; ++i) {
                     int tabWidth = getCategoryTabWidth(categoryLabel(i, categories));
                     if (mouseX >= (double)tabX && mouseX <= (double)(tabX + tabWidth) && mouseY >= (double)tabY && mouseY <= (double)(tabY + 41)) {
                        if (i == 0) {
                           this.selectCategory((Category)null);
                        } else {
                           this.selectCategory(categories[i - 1]);
                        }

                        return true;
                     }

                     tabX += tabWidth + tabSpacing;
                  }
               }

               return this.modulePanel != null && this.modulePanel.mouseClicked(new class_11909(mouseX, mouseY, event.comp_4800()), bl) ? true : super.method_25402(event, bl);
            }
         }
      }
   }

   private boolean handleActionDialogClick(double mouseX, double mouseY) {
      int dialogW = this.getActionDialogWidth();
      int dialogH = this.getActionDialogHeight();
      int x = this.getActionDialogX(dialogW);
      int y = this.getActionDialogY(dialogH);
      int closeSize = 22;
      int closeMargin = this.actionDialog == ClickGUIScreen.ActionDialog.RESET ? 14 : 10;
      if (this.actionDialog == ClickGUIScreen.ActionDialog.RESET && mouseX >= (double)(x + dialogW - closeSize - closeMargin) && mouseX <= (double)(x + dialogW - closeMargin) && mouseY >= (double)(y + closeMargin) && mouseY <= (double)(y + closeSize + closeMargin)) {
         this.actionDialog = ClickGUIScreen.ActionDialog.NONE;
         return true;
      } else {
         ModuleManager manager = TgClientHUDClient.getInstance().getModuleManager();
         if (this.actionDialog == ClickGUIScreen.ActionDialog.RESET) {
            int buttonW = (dialogW - 48 - 18) / 2;
            int leftX = x + 24;
            int rightX = leftX + buttonW + 18;
            if (mouseY >= (double)(y + 76) && mouseY <= (double)(y + 76 + 54)) {
               if (mouseX >= (double)leftX && mouseX <= (double)(leftX + buttonW)) {
                  manager.resetToDefaults();
                  this.actionDialog = ClickGUIScreen.ActionDialog.NONE;
                  this.updateModuleList();
                  return true;
               }

               if (mouseX >= (double)rightX && mouseX <= (double)(rightX + buttonW)) {
                  manager.resetAllRemoved();
                  this.actionDialog = ClickGUIScreen.ActionDialog.NONE;
                  this.updateModuleList();
                  return true;
               }
            }
         } else if (this.actionDialog == ClickGUIScreen.ActionDialog.PRESETS) {
            if (this.pressPresetScrollbar(mouseX, mouseY)) {
               return true;
            }

            if (!this.presetLayout().contains(mouseX, mouseY)) {
               return true;
            }

            int rowY = y + 88 - this.presetScroll;

            for(ModuleManager.HudPreset preset : manager.getHudPresets()) {
               if (this.presetLayout().applyHit(mouseX, mouseY, rowY, this.presetRowHeight, Math.max(88, uiTextWidth("Apply") + 28))) {
                  manager.applyHudPreset(preset.id());
                  this.appliedPreset = preset.name();
                  this.updateModuleList();
                  return true;
               }

               rowY += this.presetRowHeight + 10;
            }
         }

         if (this.actionDialog == ClickGUIScreen.ActionDialog.RESET && (mouseX < (double)x || mouseX > (double)(x + dialogW) || mouseY < (double)y || mouseY > (double)(y + dialogH))) {
            this.actionDialog = ClickGUIScreen.ActionDialog.NONE;
         }

         return true;
      }
   }

   public boolean method_25403(class_11909 event, double deltaX, double deltaY) {
      if (event.method_74245() == 0 && this.dragPresetScrollbar((double)DisplaySpace.mouseY(event.comp_4799()))) {
         return true;
      } else {
         return this.actionDialog == ClickGUIScreen.ActionDialog.NONE && this.modulePanel != null && this.modulePanel.mouseDragged(new class_11909((double)DisplaySpace.mouseX(event.comp_4798()), (double)DisplaySpace.mouseY(event.comp_4799()), event.comp_4800()), (double)0.0F, (double)0.0F);
      }
   }

   public boolean method_25406(class_11909 event) {
      if (event.method_74245() == 0 && this.presetScrollbar.release()) {
         return true;
      } else {
         return this.modulePanel != null && this.modulePanel.mouseReleased(event);
      }
   }

   public boolean method_25401(double mouseX, double mouseY, double horizAmount, double vertAmount) {
      if (this.actionDialog == ClickGUIScreen.ActionDialog.PRESETS) {
         if (!this.presetLayout().contains((double)DisplaySpace.mouseX(mouseX), (double)DisplaySpace.mouseY(mouseY))) {
            return true;
         } else {
            int maxScroll = this.presetMaximum();
            this.presetScroll = Math.max(0, Math.min(maxScroll, this.presetScroll - (int)(vertAmount * (double)32.0F)));
            return true;
         }
      } else if (this.actionDialog != ClickGUIScreen.ActionDialog.NONE) {
         return true;
      } else {
         this.ensurePhysicalLayoutCurrent();
         return this.modulePanel != null && this.modulePanel.mouseScrolled((double)DisplaySpace.mouseX(mouseX), (double)DisplaySpace.mouseY(mouseY), horizAmount, vertAmount) ? true : super.method_25401(mouseX, mouseY, horizAmount, vertAmount);
      }
   }

   public boolean method_25404(class_11908 event) {
      int keyCode = event.comp_4795();
      if (this.actionDialog != ClickGUIScreen.ActionDialog.NONE && keyCode == 256) {
         this.actionDialog = ClickGUIScreen.ActionDialog.NONE;
         return true;
      } else if (keyCode == 344) {
         class_310.method_1551().method_1507(new HudOverlayScreen());
         return true;
      } else if (this.searchFocused) {
         if (keyCode == 256) {
            if (!this.searchQuery.isEmpty()) {
               this.searchQuery = "";
               this.updateModuleList();
            } else {
               this.searchFocused = false;
            }

            return true;
         } else if (keyCode == 259) {
            if (!this.searchQuery.isEmpty()) {
               this.searchQuery = this.searchQuery.substring(0, this.searchQuery.length() - 1);
               this.updateModuleList();
            }

            return true;
         } else if (keyCode == 257) {
            this.searchFocused = false;
            return true;
         } else {
            return true;
         }
      } else if (keyCode == 256) {
         class_310.method_1551().method_1507(new HudOverlayScreen());
         return true;
      } else {
         return super.method_25404(event);
      }
   }

   public boolean method_25400(class_11905 event) {
      if (this.searchFocused) {
         char c = (char)event.comp_4793();
         if (c >= ' ') {
            this.searchQuery = this.searchQuery + c;
            this.cursorBlinkTime = System.currentTimeMillis();
            this.updateModuleList();
            return true;
         }
      }

      return super.method_25400(event);
   }

   public boolean method_25421() {
      return false;
   }

   public void method_25419() {
      this.saveScrollState();
      super.method_25419();
   }

   private void closeToGame() {
      this.saveScrollState();
      class_310.method_1551().method_1507((class_437)null);
   }

   private void saveScrollState() {
      if (this.modulePanel != null) {
         if (this.selectedCategory == null) {
            savedAllScrollPosition = this.modulePanel.getScrollOffset();
         } else {
            savedScrollPositions.put(this.selectedCategory, this.modulePanel.getScrollOffset());
         }
      }

   }

   @Environment(EnvType.CLIENT)
   private static enum ActionDialog {
      NONE,
      RESET,
      PRESETS;

      // $FF: synthetic method
      private static ActionDialog[] $values() {
         return new ActionDialog[]{NONE, RESET, PRESETS};
      }
   }

   @Environment(EnvType.CLIENT)
   private static final class TopControlsLayout {
      final int searchX;
      final int searchY;
      final int searchW;
      final int resetX;
      final int resetW;

      TopControlsLayout(int searchX, int searchY, int searchW, int resetX, int resetW) {
         this.searchX = searchX;
         this.searchY = searchY;
         this.searchW = searchW;
         this.resetX = resetX;
         this.resetW = resetW;
      }
   }
}
