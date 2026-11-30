package net.tgclient.hud.gui.screens;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.client.gui.CosmeticsScreen;
import net.tgclient.hud.TgClientHUDClient;
import net.tgclient.hud.gui.DisplaySpace;
import net.tgclient.hud.gui.TgClientFonts;
import net.tgclient.hud.gui.TgClientUI;
import net.tgclient.hud.gui.HudEditorSupport;
import net.tgclient.hud.input.ClientPreferences;
import net.tgclient.hud.launcher.OptionalMenuIntegrations;
import net.tgclient.hud.layout.HudAlignment;
import net.tgclient.hud.layout.HudControls;
import net.tgclient.hud.layout.HudEditorLabel;
import net.tgclient.hud.layout.HudPosition;
import net.tgclient.hud.layout.HudResize;
import net.tgclient.hud.layout.MenuIconButton;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.render.AnimationUtils;
import net.minecraft.class_10799;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;
import org.lwjgl.glfw.GLFW;

@Environment(EnvType.CLIENT)
public class HudOverlayScreen extends class_437 {
   private static final class_2960 LOGO_TEXTURE = class_2960.method_60655("tgclient-hud", "textures/gui/logo.png");
   private static final class_2960 FAST_SETTINGS_ICON = class_2960.method_60655("tgclient-hud", "textures/gui/fasticon_white.png");
   private static final int FAST_SETTINGS_ICON_TEXTURE_SIZE = 96;
   private static final int LOGO_SIZE = 58;
   private static final int BUTTON_WIDTH = 180;
   private static final int BUTTON_HEIGHT = 30;
   private static final int BUTTON_SPACING = 14;
   private static final int QUICK_ICON_GAP = 12;
   private static final float CENTER_UI_SCALE = 1.3F;
   private static final int MODULE_ACTION_ICON_Y_OFFSET = 4;
   private static final int CENTER_BUTTON_BG = -15329770;
   private static final int CENTER_BUTTON_BORDER = -13421773;
   private static final int CENTER_BUTTON_HOVER_LEFT = -265935322;
   private static final int CENTER_BUTTON_HOVER_RIGHT = -15329770;
   private static final int CENTER_BUTTON_HOVER_BORDER = -11711155;
   private static final float MATERIAL_SYMBOL_VISUAL_Y_OFFSET = 2.0F;
   private static final String[][] QUICK_BUTTONS = new String[][]{{"overlay_store", "\uea12", "Store"}, {"overlay_cosmetics", "\uf19e", "Cosmetics"}, {"overlay_social", "\ue8af", "Social"}};
   private final List<DraggableModule> draggables = new ArrayList();
   private final HudEditorSupport editor = new HudEditorSupport(() -> this.draggables.stream().map((dm) -> dm.module).toList());
   private DraggableModule dragging = null;
   private DraggableModule selected = null;
   private DraggableModule configTarget = null;
   private int dragOffsetX;
   private int dragOffsetY;
   private DraggableModule resizing = null;
   private HudResize resizeGesture;
   private boolean snapToGrid = ClientPreferences.snap();
   private boolean showGuides = ClientPreferences.guides();
   private int gridSize = ClientPreferences.snapDistance();
   private final Set<Integer> activeGuidesX = new HashSet();
   private final Set<Integer> activeGuidesY = new HashSet();
   private boolean configPanelOpen = false;
   private AnimationUtils.Animation configPanelAnimation;
   private static final int CONFIG_PANEL_WIDTH = 160;
   private AnimationUtils.Animation openAnimation;
   private AnimationUtils.Animation buttonHoverAnimation;
   private static final int NUDGE_AMOUNT = 1;
   private static final int NUDGE_AMOUNT_FAST = 10;
   private static final float SCALE_STEP = 0.1F;
   private static final float MIN_SCALE = 0.5F;
   private static final float MAX_SCALE = 10.0F;
   private boolean settingsButtonHovered = false;

   public HudOverlayScreen() {
      super(class_2561.method_43470("TgClient HUD"));
   }

   private int screenWidth() {
      return DisplaySpace.width();
   }

   private int screenHeight() {
      return DisplaySpace.height();
   }

   private boolean isShiftKeyDown() {
      long handle = class_310.method_1551().method_22683().method_4490();
      return GLFW.glfwGetKey(handle, 340) == 1 || GLFW.glfwGetKey(handle, 344) == 1;
   }

   protected void method_25426() {
      this.snapToGrid = ClientPreferences.snap();
      this.showGuides = ClientPreferences.guides();
      this.gridSize = ClientPreferences.snapDistance();
      this.draggables.clear();
      this.editor.input.clear();
      this.editor.layout();
      this.dragging = this.resizing = this.selected = this.configTarget = null;
      this.resizeGesture = null;
      this.activeGuidesX.clear();
      this.activeGuidesY.clear();
      this.configPanelOpen = false;
      if (this.openAnimation == null) {
         this.openAnimation = new AnimationUtils.Animation(0.0F, 250L);
         this.openAnimation.setEasing(AnimationUtils::easeOutCubic);
      }

      this.openAnimation.animateTo(1.0F);
      if (this.buttonHoverAnimation == null) {
         this.buttonHoverAnimation = new AnimationUtils.Animation(0.0F, 120L);
      }

      if (this.configPanelAnimation == null) {
         this.configPanelAnimation = new AnimationUtils.Animation(0.0F, 150L);
      }

      for(Module module : TgClientHUDClient.getInstance().getModuleManager().getModules()) {
         if (module.isEnabled() && module.isHudVisible()) {
            this.draggables.add(new DraggableModule(module, module.getHudX(), module.getHudY()));
         }
      }

   }

   public void method_25420(class_332 graphics, int mouseX, int mouseY, float delta) {
      if (this.dragging == null) {
         graphics.method_25294(0, 0, this.screenWidth(), this.screenHeight(), 637534208);
      }

   }

   public void method_25394(class_332 graphics, int mouseX, int mouseY, float delta) {
      int pxMouseX = DisplaySpace.mouseX((double)mouseX);
      int pxMouseY = DisplaySpace.mouseY((double)mouseY);
      DisplaySpace.push(graphics);
      this.selected = (DraggableModule)this.draggables.stream().filter((dmx) -> dmx.module == this.editor.primary()).findFirst().orElse(null);
      if (this.dragging == null) {
         this.method_25420(graphics, pxMouseX, pxMouseY, delta);
      }

      float animProgress = this.openAnimation.getValue();
      if (this.dragging != null && this.showGuides) {
         this.renderAlignmentGuides(graphics);
      }

      if (this.dragging == null) {
         this.renderCenterBranding(graphics, pxMouseX, pxMouseY, animProgress);
      }

      for(DraggableModule dm : this.draggables) {
         if (dm != this.selected) {
            this.renderDraggableModule(graphics, dm, pxMouseX, pxMouseY);
         }
      }

      if (this.selected != null) {
         this.renderDraggableModule(graphics, this.selected, pxMouseX, pxMouseY);
      }

      for(DraggableModule dm : this.draggables) {
         TgClientUI.hudEditorLabel(graphics, this.field_22793, dm.module.getDisplayName(), dm.label, dm.module.getHudBounds(), (int[][])this.draggables.stream().filter((other) -> other != dm).map((other) -> other.module.getHudBounds()).toArray((x$0) -> new int[x$0][]));
      }

      if (this.resizing != null) {
         this.renderPositionInfo(graphics, this.resizing);
      }

      if (this.dragging == null && this.configPanelOpen && this.configTarget != null) {
         this.renderConfigPanel(graphics, pxMouseX, pxMouseY);
      }

      super.method_25394(graphics, mouseX, mouseY, delta);
      this.editor.render(graphics, pxMouseX, pxMouseY);
      DisplaySpace.pop(graphics);
   }

   private void renderCenterBranding(class_332 graphics, int mouseX, int mouseY, float animProgress) {
      int centerX = this.screenWidth() / 2;
      int centerY = this.screenHeight() / 2;
      int animOffsetY = (int)((1.0F - animProgress) * 30.0F);
      int alpha = (int)(animProgress * 255.0F);
      int logoSize = centerLogoSize();
      int buttonWidth = centerButtonWidth();
      int buttonHeight = centerButtonHeight();
      int buttonSpacing = centerButtonSpacing();
      int logoX = centerX - logoSize / 2;
      int logoY = centerY - scaledCenter(86) + animOffsetY;
      int logoColor = (int)(animProgress * 255.0F) << 24 | 16777215;
      graphics.method_25291(class_10799.field_56883, DisplaySpace.texture(LOGO_TEXTURE), logoX, logoY, 0.0F, 0.0F, logoSize, logoSize, logoSize, logoSize, logoColor);
      int btnX = centerX - buttonWidth / 2;
      int btnY = logoY + logoSize + buttonSpacing;
      this.settingsButtonHovered = mouseX >= btnX && mouseX <= btnX + buttonWidth && mouseY >= btnY && mouseY <= btnY + buttonHeight;
      this.buttonHoverAnimation.animateTo(this.settingsButtonHovered ? 1.0F : 0.0F);
      float hoverProgress = this.buttonHoverAnimation.getValue();
      this.drawFastSettingsButton(graphics, btnX, btnY, buttonWidth, buttonHeight, hoverProgress, alpha);
      int quickY = btnY + buttonHeight + scaledCenter(9);
      int iconSize = centerQuickButtonSize();
      int iconGap = scaledCenter(12);
      int totalW = iconSize * QUICK_BUTTONS.length + iconGap * (QUICK_BUTTONS.length - 1);
      int groupX = centerX - totalW / 2;

      for(int i = 0; i < QUICK_BUTTONS.length; ++i) {
         int qx = groupX + i * (iconSize + iconGap);
         String symbol = QUICK_BUTTONS[i][1];
         String hoverLabel = QUICK_BUTTONS[i][2];
         this.drawOverlayQuickButton(graphics, qx, quickY, iconSize, symbol, hoverLabel, alpha, mouseX, mouseY);
      }

   }

   private void drawOverlayQuickButton(class_332 graphics, int x, int y, int size, String symbol, String hoverLabel, int alpha, int mouseX, int mouseY) {
      boolean hovered = mouseX >= x && mouseX <= x + size && mouseY >= y && mouseY <= y + size;
      if ("\uea12".equals(symbol)) {
         alpha = Math.round((float)alpha * 0.6F);
         hoverLabel = "Store - coming soon";
      }

      this.drawChromeIconButtonSurface(graphics, x, y, size, hovered, alpha);
      this.drawScaledText(graphics, TgClientFonts.filledMaterialSymbol(symbol), x + size / 2, y + size / 2 + Math.round(3.3F), 1.65F, TgClientUI.withAlpha(hovered ? -723724 : -7303024, alpha), false);
      if (hovered) {
         this.drawQuickButtonTooltip(graphics, hoverLabel, x + size / 2, y + size + 10, alpha);
      }

   }

   private void drawChromeIconButtonSurface(class_332 graphics, int x, int y, int size, boolean hovered, int alpha) {
      MenuIconButton.draw((rx, ry, w, h, color) -> TgClientUI.rect(graphics, rx, ry, w, h, TgClientUI.withAlpha(color, alpha)), x, y, size, hovered, false);
   }

   private void drawFastSettingsButton(class_332 graphics, int x, int y, int width, int height, float hoverProgress, int alpha) {
      int radius = 0;
      TgClientUI.squareRect(graphics, x, y + Math.max(1, height / 30), width, height, Math.max(3, Math.round((float)height * 0.09F)), TgClientUI.withAlpha(-16777216, Math.round((float)alpha * 0.22F)));
      int border = TgClientUI.blend(-13421773, -11711155, hoverProgress);
      TgClientUI.squareRect(graphics, x, y, width, height, Math.max(3, Math.round((float)height * 0.09F)), TgClientUI.withAlpha(border, alpha));
      int inset = Math.max(1, Math.round((float)height / 69.0F));
      int left = TgClientUI.blend(-15329770, -265935322, hoverProgress);
      int right = TgClientUI.blend(-15329770, -15329770, hoverProgress);
      drawRoundedHorizontalGradient(graphics, x + inset, y + inset, width - inset * 2, height - inset * 2, radius, TgClientUI.withAlpha(left, alpha), TgClientUI.withAlpha(right, alpha));
      class_2561 label = TgClientFonts.body("Fast Settings");
      float scale = TgClientFonts.bodyScale();
      int iconWidth = centerFastSettingsIconSize();
      int labelWidth = Math.max(1, Math.round((float)this.field_22793.method_27525(label) * scale));
      int gap = Math.max(5, Math.round((float)height * 0.08F));
      int contentWidth = iconWidth + gap + labelWidth;
      int contentX = x + (width - contentWidth) / 2;
      int centerY = y + height / 2;
      int color = TgClientUI.withAlpha(-723724, alpha);
      int iconY = centerY - iconWidth / 2;
      graphics.method_25293(class_10799.field_56883, DisplaySpace.texture(FAST_SETTINGS_ICON), contentX, iconY, 0.0F, 0.0F, iconWidth, iconWidth, 96, 96, 96, 96, color);
      this.drawScaledText(graphics, label, contentX + iconWidth + gap + labelWidth / 2, centerY, scale, color, false);
   }

   private void drawQuickButtonTooltip(class_332 graphics, String labelText, int centerX, int y, int alpha) {
      class_2561 label = TgClientFonts.body(labelText);
      float scale = TgClientFonts.bodyScale();
      int textWidth = Math.round((float)this.field_22793.method_27525(label) * scale);
      Objects.requireNonNull(this.field_22793);
      int textHeight = Math.round(9.0F * scale);
      int padX = Math.max(12, Math.round(scale * 4.0F));
      int padY = Math.max(6, Math.round(scale * 2.0F));
      int width = textWidth + padX * 2;
      int height = textHeight + padY * 2;
      int x = centerX - width / 2;
      TgClientUI.squareRect(graphics, x, y, width, height, Math.max(3, height / 8), TgClientUI.withAlpha(-15921133, Math.round((float)alpha * 0.95F)));
      TgClientUI.outline(graphics, x, y, width, height, TgClientUI.withAlpha(-12300198, Math.round((float)alpha * 0.63F)));
      this.drawScaledText(graphics, label, centerX, y + height / 2, scale, TgClientUI.withAlpha(-723724, alpha), false);
   }

   private static void drawRoundedHorizontalGradient(class_332 graphics, int x, int y, int width, int height, int radius, int leftColor, int rightColor) {
      if (width > 0 && height > 0) {
         int r = Math.max(0, Math.min(radius, Math.min(width, height) / 2));

         for(int column = 0; column < width; ++column) {
            float position = width <= 1 ? 1.0F : (float)column / (float)(width - 1);
            float blend = Math.max(0.0F, Math.min(1.0F, (position - 0.14F) / 0.6F));
            int verticalInset = roundedColumnInset(column, width, r);
            graphics.method_25294(x + column, y + verticalInset, x + column + 1, y + height - verticalInset, TgClientUI.blend(leftColor, rightColor, blend));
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

   private void drawScaledText(class_332 graphics, class_2561 text, int centerX, int centerY, float scale, int color, boolean shadow) {
      float textX = (float)centerX - (float)this.field_22793.method_27525(text) * scale / 2.0F;
      float var10000 = (float)centerY;
      Objects.requireNonNull(this.field_22793);
      float textY = var10000 - 9.0F * scale / 2.0F;
      graphics.method_51448().pushMatrix();
      graphics.method_51448().translate(textX, textY);
      graphics.method_51448().scale(scale, scale);
      graphics.method_51448().translate(-textX, -textY);
      graphics.method_51439(this.field_22793, text, (int)textX, (int)textY, color, shadow);
      graphics.method_51448().popMatrix();
   }

   private void renderAlignmentGuides(class_332 graphics) {
      for(int x : this.activeGuidesX) {
         TgClientUI.hudGuide(graphics, x, true, this.screenHeight());
      }

      for(int y : this.activeGuidesY) {
         TgClientUI.hudGuide(graphics, y, false, this.screenWidth());
      }

   }

   private void renderDraggableModule(class_332 graphics, DraggableModule dm, int mouseX, int mouseY) {
      dm.module.onRender(graphics, 0.0F);
      int[] bounds = this.getEditBounds(dm);
      TgClientUI.hudSelection(graphics, bounds, this.editor.selected(dm.module), this.isHovered(dm, mouseX, mouseY));
      if (dm == this.selected && this.dragging == null && this.resizing == null) {
         int chipSize = 20;
         int removeSize = 20;
         int[] settingsBounds = HudControls.settings(bounds, this.screenWidth(), this.screenHeight());
         int[] deleteBounds = HudControls.delete(bounds, this.screenWidth(), this.screenHeight());
         int leftX = settingsBounds[0];
         int chipY = settingsBounds[1];
         int rightX = deleteBounds[0];
         int removeY = deleteBounds[1];
         boolean hasSettings = this.hasSettings(dm);
         boolean settingsHovered = hasSettings && this.isSettingsActionHovered(dm, mouseX, mouseY);
         boolean disableHovered = this.isDisableActionHovered(dm, mouseX, mouseY);
         if (hasSettings) {
            TgClientUI.squareRect(graphics, leftX, chipY, chipSize, chipSize, 3, TgClientUI.withAlpha(settingsHovered ? -265935322 : -434760170, 210));
            this.drawScaledText(graphics, TgClientFonts.filledMaterialSymbol("\ue8b8"), leftX + chipSize / 2, chipY + chipSize / 2 + 4, 1.35F, TgClientUI.withAlpha(settingsHovered ? -723724 : -7303024, 235), false);
         }

         TgClientUI.primaryButton(graphics, rightX, removeY, removeSize, removeSize, disableHovered);
         this.drawScaledText(graphics, TgClientFonts.filledMaterialSymbol("\ue872"), rightX + removeSize / 2, removeY + removeSize / 2 + 4, 1.25F, TgClientUI.withAlpha(-723724, 245), false);
      }
   }

   private void renderConfigPanel(class_332 graphics, int mouseX, int mouseY) {
      float panelAnim = this.configPanelAnimation.getValue();
      if (!(panelAnim < 0.01F)) {
         int panelX = Math.min(this.configTarget.x + this.configTarget.width + 10, this.screenWidth() - 160 - 10);
         int panelY = Math.max(10, Math.min(this.configTarget.y, this.screenHeight() - 200));
         int panelHeight = 150;
         int currentWidth = (int)(160.0F * panelAnim);
         TgClientUI.squareRect(graphics, panelX, panelY, currentWidth, panelHeight, 5, -234025715);
         TgClientUI.outline(graphics, panelX, panelY, currentWidth, panelHeight, -13421773);
         graphics.method_25294(panelX, panelY, panelX + currentWidth, panelY + 2, -1471970);
         if (panelAnim > 0.5F) {
            class_2561 title = TgClientFonts.moduleName(this.configTarget.module.getDisplayName());
            graphics.method_51439(this.field_22793, title, panelX + 10, panelY + 10, -723724, false);
            graphics.method_51433(this.field_22793, "Quick Actions", panelX + 10, panelY + 25, -9934744, false);
            int actionY = panelY + 45;
            graphics.method_51439(this.field_22793, TgClientFonts.filledMaterialSymbolLabel("\uf053", "Reset Position"), panelX + 10, actionY, -7303024, false);
            actionY += 22;
            graphics.method_51439(this.field_22793, TgClientFonts.filledMaterialSymbolLabel("\ue00f", "Center Horizontal"), panelX + 10, actionY, -7303024, false);
            actionY += 22;
            graphics.method_51439(this.field_22793, TgClientFonts.filledMaterialSymbolLabel("\ue011", "Center Vertical"), panelX + 10, actionY, -7303024, false);
            actionY += 28;
            graphics.method_51439(this.field_22793, TgClientFonts.filledMaterialSymbolLabel("\ue8b8", "Full Settings..."), panelX + 10, actionY, -1471970, false);
         }

      }
   }

   private void renderPositionInfo(class_332 graphics, DraggableModule dm) {
      String posText = String.format("%.0f%%", dm.scale * 100.0F);
      int textWidth = this.field_22793.method_1727(posText);
      int infoX = Math.max(4, (this.screenWidth() - textWidth) / 2);
      int infoY = this.screenHeight() - 34;
      TgClientUI.squareRect(graphics, infoX - 5, infoY - 3, textWidth + 10, 14, 3, -434760170);
      graphics.method_51433(this.field_22793, posText, infoX, infoY, -1471970, false);
   }

   private boolean isHovered(DraggableModule dm, int mouseX, int mouseY) {
      return HudControls.contains(this.getEditBounds(dm), (double)mouseX, (double)mouseY) || this.isSettingsActionHovered(dm, mouseX, mouseY) || this.isDisableActionHovered(dm, mouseX, mouseY);
   }

   private boolean isResizeHandleHovered(DraggableModule dm, int mouseX, int mouseY) {
      return dm == this.selected && HudControls.cornerAt(this.getEditBounds(dm), (double)mouseX, (double)mouseY) >= 0;
   }

   private boolean isSettingsActionHovered(DraggableModule dm, int mouseX, int mouseY) {
      return dm == this.selected && this.hasSettings(dm) ? HudControls.contains(HudControls.settings(this.getEditBounds(dm), this.screenWidth(), this.screenHeight()), (double)mouseX, (double)mouseY) : false;
   }

   private boolean isDisableActionHovered(DraggableModule dm, int mouseX, int mouseY) {
      return dm == this.selected && HudControls.contains(HudControls.delete(this.getEditBounds(dm), this.screenWidth(), this.screenHeight()), (double)mouseX, (double)mouseY);
   }

   private int[] getEditBounds(DraggableModule dm) {
      dm.scale = dm.module.getHudScale();
      dm.x = dm.module.getHudX();
      dm.y = dm.module.getHudY();
      int[] bounds = dm.module.getHudBounds();
      dm.width = bounds[2];
      dm.height = bounds[3];
      return bounds;
   }

   private boolean hasSettings(DraggableModule dm) {
      return !dm.module.getSettings().isEmpty();
   }

   private int getEditOffsetX(DraggableModule dm) {
      return (int)Math.ceil((double)((float)dm.module.getHudOffsetX() * dm.scale));
   }

   private int getEditOffsetY(DraggableModule dm) {
      return (int)Math.ceil((double)((float)dm.module.getHudOffsetY() * dm.scale));
   }

   private boolean isInsideBranding(double mouseX, double mouseY) {
      int centerX = this.screenWidth() / 2;
      int centerY = this.screenHeight() / 2;
      int logoY = centerY - scaledCenter(86);
      int btnY = logoY + centerLogoSize() + centerButtonSpacing();
      int btnX = centerX - centerButtonWidth() / 2;
      return mouseX >= (double)btnX && mouseX <= (double)(btnX + centerButtonWidth()) && mouseY >= (double)btnY && mouseY <= (double)(btnY + centerButtonHeight());
   }

   private String getQuickButtonClicked(double mouseX, double mouseY) {
      int centerX = this.screenWidth() / 2;
      int centerY = this.screenHeight() / 2;
      int logoY = centerY - scaledCenter(86);
      int btnY = logoY + centerLogoSize() + centerButtonSpacing();
      int quickY = btnY + centerButtonHeight() + scaledCenter(9);
      int iconSize = centerQuickButtonSize();
      int iconGap = scaledCenter(12);
      int totalW = iconSize * QUICK_BUTTONS.length + iconGap * (QUICK_BUTTONS.length - 1);
      int groupX = centerX - totalW / 2;

      for(int i = 0; i < QUICK_BUTTONS.length; ++i) {
         int qx = groupX + i * (iconSize + iconGap);
         if (mouseX >= (double)qx && mouseX <= (double)(qx + iconSize) && mouseY >= (double)quickY && mouseY <= (double)(quickY + iconSize)) {
            return QUICK_BUTTONS[i][0];
         }
      }

      return null;
   }

   private static int scaledCenter(int value) {
      return Math.round((float)value * 1.3F);
   }

   private static int centerLogoSize() {
      return scaledCenter(58);
   }

   private static int centerButtonWidth() {
      class_310 mc = class_310.method_1551();
      float scale = TgClientFonts.bodyScale();
      class_2561 label = TgClientFonts.body("Fast Settings");
      int contentWidth = centerFastSettingsIconSize() + Math.round((float)mc.field_1772.method_27525(label) * scale) + Math.max(5, Math.round((float)centerButtonHeight() * 0.08F));
      return Math.max(scaledCenter(180), contentWidth + scaledCenter(24));
   }

   private static int centerFastSettingsIconSize() {
      return Math.max(18, Math.round((float)centerButtonHeight() * 0.5F));
   }

   private static int centerButtonHeight() {
      return scaledCenter(30);
   }

   private static int centerButtonSpacing() {
      return scaledCenter(14);
   }

   private static int centerQuickButtonSize() {
      return MenuIconButton.SIZE;
   }

   public boolean method_25402(class_11909 event, boolean bl) {
      double mouseX = (double)DisplaySpace.mouseX(event.comp_4798());
      double mouseY = (double)DisplaySpace.mouseY(event.comp_4799());
      int button = event.method_74245();
      this.editor.layout();
      if (this.editor.input.help.contains(mouseX, mouseY)) {
         return this.editor.input.click(mouseX, mouseY, button);
      } else if (this.configPanelOpen && this.configTarget != null && this.configPanelAnimation.getValue() > 0.5F) {
         int panelX = Math.min(this.configTarget.x + this.configTarget.width + 10, this.screenWidth() - 160 - 10);
         int panelY = Math.max(10, Math.min(this.configTarget.y, this.screenHeight() - 200));
         int panelHeight = 150;
         int currentWidth = (int)(160.0F * this.configPanelAnimation.getValue());
         if (mouseX >= (double)panelX && mouseX <= (double)(panelX + currentWidth) && mouseY >= (double)panelY && mouseY <= (double)(panelY + panelHeight)) {
            return this.handleConfigPanelClick((int)mouseX, (int)mouseY, panelX, panelY);
         } else {
            this.configPanelAnimation.animateTo(0.0F);
            this.configPanelOpen = false;
            return true;
         }
      } else {
         if (button == 0 && (this.selected == null || !this.isHovered(this.selected, (int)mouseX, (int)mouseY) && !this.isResizeHandleHovered(this.selected, (int)mouseX, (int)mouseY))) {
            String quickBtn = this.getQuickButtonClicked(mouseX, mouseY);
            if ("overlay_store".equals(quickBtn)) {
               OptionalMenuIntegrations.openMenuAction("store", this);
               return true;
            }

            if ("overlay_cosmetics".equals(quickBtn)) {
               class_310.method_1551().method_1507(new CosmeticsScreen());
               return true;
            }

            if ("overlay_social".equals(quickBtn)) {
               OptionalMenuIntegrations.openMenuAction("chat", this);
               return true;
            }

            if (quickBtn != null) {
               return true;
            }

            if (this.isInsideBranding(mouseX, mouseY)) {
               class_310.method_1551().method_1507(ClickGUIScreen.getInstance());
               return true;
            }
         }

         if (this.editor.input.click(mouseX, mouseY, button)) {
            return true;
         } else {
            if (button == 1) {
               for(DraggableModule dm : this.draggables) {
                  if (dm.module == this.editor.primary() && this.isHovered(dm, (int)mouseX, (int)mouseY)) {
                     this.configTarget = dm;
                     this.configPanelOpen = true;
                     this.configPanelAnimation.animateTo(1.0F);
                     return true;
                  }
               }
            }

            if (button == 0) {
               if (this.configPanelOpen) {
                  this.configPanelAnimation.animateTo(0.0F);
                  this.configPanelOpen = false;
               }

               for(DraggableModule dm : new ArrayList<DraggableModule>(this.draggables)) {
                  if (this.hasSettings(dm) && this.isSettingsActionHovered(dm, (int)mouseX, (int)mouseY)) {
                     this.selected = dm;
                     class_310.method_1551().method_1507(new ModuleConfigScreen(dm.module, this));
                     return true;
                  }

                  if (this.isDisableActionHovered(dm, (int)mouseX, (int)mouseY)) {
                     dm.module.setEnabled(false);
                     TgClientHUDClient.getInstance().getModuleManager().saveConfig();
                     this.draggables.remove(dm);
                     this.selected = null;
                     return true;
                  }
               }

               for(DraggableModule dm : this.draggables) {
                  if (this.isResizeHandleHovered(dm, (int)mouseX, (int)mouseY)) {
                     this.resizing = dm;
                     this.selected = dm;
                     this.resizeGesture = new HudResize(dm.module, HudControls.cornerAt(this.getEditBounds(dm), mouseX, mouseY), mouseX, mouseY);
                     return true;
                  }
               }

               for(int i = this.draggables.size() - 1; i >= 0; --i) {
                  DraggableModule dm = (DraggableModule)this.draggables.get(i);
                  if (dm.module == this.editor.primary() && this.isHovered(dm, (int)mouseX, (int)mouseY)) {
                     this.dragging = dm;
                     this.selected = dm;
                     this.dragOffsetX = (int)mouseX - dm.x;
                     this.dragOffsetY = (int)mouseY - dm.y;
                     return true;
                  }
               }

               this.selected = null;
            }

            return super.method_25402(event, bl);
         }
      }
   }

   private boolean handleConfigPanelClick(int mouseX, int mouseY, int panelX, int panelY) {
      if (this.configTarget == null) {
         return false;
      } else {
         int actionY = panelY + 45;
         int actionHeight = 16;
         if (mouseY >= actionY && mouseY <= actionY + actionHeight) {
            this.configTarget.module.resetHudPosition();
            this.configTarget.x = this.configTarget.module.getHudX();
            this.configTarget.y = this.configTarget.module.getHudY();
            this.configTarget.scale = this.configTarget.module.getHudScale();
            return true;
         } else {
            actionY += 22;
            if (mouseY >= actionY && mouseY <= actionY + actionHeight) {
               this.configTarget.x = (this.screenWidth() - this.configTarget.width) / 2;
               this.configTarget.module.setHudPosition(this.configTarget.x, this.configTarget.y);
               return true;
            } else {
               actionY += 22;
               if (mouseY >= actionY && mouseY <= actionY + actionHeight) {
                  this.configTarget.y = (this.screenHeight() - this.configTarget.height) / 2;
                  this.configTarget.module.setHudPosition(this.configTarget.x, this.configTarget.y);
                  return true;
               } else {
                  actionY += 28;
                  if (mouseY >= actionY && mouseY <= actionY + actionHeight) {
                     class_310.method_1551().method_1507(new ModuleConfigScreen(this.configTarget.module, this));
                     return true;
                  } else {
                     return true;
                  }
               }
            }
         }
      }
   }

   public boolean method_25406(class_11909 event) {
      int button = event.method_74245();
      if (this.editor.input.release(button)) {
         HudPosition target = this.editor.input.takeContextTarget();
         if (target != null) {
            this.configTarget = (DraggableModule)this.draggables.stream().filter((dm) -> dm.module == target).findFirst().orElse(null);
            this.configPanelOpen = this.configTarget != null;
            this.configPanelAnimation.animateTo(this.configPanelOpen ? 1.0F : 0.0F);
         }

         return true;
      } else {
         if (button == 0) {
            if (this.resizing != null) {
               this.resizing = null;
               this.resizeGesture = null;
               TgClientHUDClient.getInstance().getModuleManager().saveConfig();
               return true;
            }

            if (this.dragging != null) {
               this.dragging = null;
               TgClientHUDClient.getInstance().getModuleManager().saveConfig();
               this.activeGuidesX.clear();
               this.activeGuidesY.clear();
               return true;
            }
         }

         return super.method_25406(event);
      }
   }

   public boolean method_25403(class_11909 event, double deltaX, double deltaY) {
      double mouseX = (double)DisplaySpace.mouseX(event.comp_4798());
      double mouseY = (double)DisplaySpace.mouseY(event.comp_4799());
      if (this.editor.input.drag(mouseX, mouseY)) {
         return true;
      } else if (this.resizing != null) {
         this.resizeGesture.drag(mouseX, mouseY, this.screenWidth(), this.screenHeight());
         this.getEditBounds(this.resizing);
         return true;
      } else if (this.dragging == null) {
         return super.method_25403(event, deltaX, deltaY);
      } else {
         int newX = (int)mouseX - this.dragOffsetX;
         int newY = (int)mouseY - this.dragOffsetY;
         List<Module> targets = new ArrayList();

         for(DraggableModule other : this.draggables) {
            targets.add(other.module);
         }

         HudAlignment.move(this.dragging.module, newX, newY, targets, this.screenWidth(), this.screenHeight(), DisplaySpace.pixelScale(), this.showGuides, this.activeGuidesX, this.activeGuidesY, this.snapToGrid ? this.gridSize : 0);
         this.getEditBounds(this.dragging);
         return true;
      }
   }

   public boolean method_25401(double mouseX, double mouseY, double horizAmount, double vertAmount) {
      if (this.editor.input.scroll((double)DisplaySpace.mouseX(mouseX), (double)DisplaySpace.mouseY(mouseY), vertAmount)) {
         return true;
      } else if (this.isShiftKeyDown()) {
         this.gridSize = vertAmount > (double)0.0F ? Math.min(50, this.gridSize + 5) : Math.max(5, this.gridSize - 5);
         ClientPreferences.set("snap_distance", this.gridSize);
         ClientPreferences.save();
         return true;
      } else {
         return super.method_25401(mouseX, mouseY, horizAmount, vertAmount);
      }
   }

   public boolean method_25404(class_11908 event) {
      if (this.editor.key(event.comp_4795(), event.comp_4797())) {
         return true;
      } else {
         int keyCode = event.comp_4795();
         if (keyCode == 344) {
            this.method_25419();
            return true;
         } else if (keyCode == 256) {
            this.method_25419();
            return true;
         } else if (keyCode == 83) {
            this.snapToGrid = !this.snapToGrid;
            ClientPreferences.set("snapping", this.snapToGrid);
            ClientPreferences.save();
            return true;
         } else if (keyCode == 65) {
            this.showGuides = !this.showGuides;
            ClientPreferences.set("alignment_guides", this.showGuides);
            ClientPreferences.save();
            return true;
         } else if ((keyCode == 61 || keyCode == 334) && this.selected != null) {
            float step = this.isShiftKeyDown() ? 0.5F : 0.1F;
            this.selected.setScale(this.selected.scale + step);
            this.selected.module.resizeHud(this.selected.scale, this.screenWidth(), this.screenHeight());
            return true;
         } else if ((keyCode == 45 || keyCode == 333) && this.selected != null) {
            float step = this.isShiftKeyDown() ? 0.5F : 0.1F;
            this.selected.setScale(this.selected.scale - step);
            this.selected.module.resizeHud(this.selected.scale, this.screenWidth(), this.screenHeight());
            return true;
         } else if ((keyCode == 48 || keyCode == 320) && this.selected != null) {
            this.selected.module.resetHudScale();
            this.getEditBounds(this.selected);
            TgClientHUDClient.getInstance().getModuleManager().saveConfig();
            return true;
         } else {
            if (this.selected != null) {
               int nudge = this.isShiftKeyDown() ? 10 : 1;
               boolean moved = false;
               switch (keyCode) {
                  case 262:
                     this.selected.x = Math.min(this.screenWidth() - this.selected.width, this.selected.x + nudge);
                     moved = true;
                     break;
                  case 263:
                     this.selected.x = Math.max(0, this.selected.x - nudge);
                     moved = true;
                     break;
                  case 264:
                     this.selected.y = Math.min(this.screenHeight() - this.selected.height, this.selected.y + nudge);
                     moved = true;
                     break;
                  case 265:
                     this.selected.y = Math.max(0, this.selected.y - nudge);
                     moved = true;
               }

               if (moved) {
                  if (this.snapToGrid) {
                     this.selected.x = Math.round((float)this.selected.x / (float)this.gridSize) * this.gridSize;
                     this.selected.y = Math.round((float)this.selected.y / (float)this.gridSize) * this.gridSize;
                  }

                  this.selected.module.setHudPosition(this.selected.x, this.selected.y);
                  return true;
               }
            }

            return super.method_25404(event);
         }
      }
   }

   public void method_25419() {
      TgClientHUDClient.getInstance().getModuleManager().saveConfig();
      super.method_25419();
   }

   public void method_25432() {
      TgClientHUDClient.getInstance().getModuleManager().saveConfig();
      super.method_25432();
   }

   public boolean method_25421() {
      return false;
   }

   @Environment(EnvType.CLIENT)
   private static class DraggableModule {
      final HudEditorLabel label = new HudEditorLabel();
      Module module;
      int x;
      int y;
      int width;
      int height;
      float scale;

      DraggableModule(Module module, int x, int y) {
         this.module = module;
         this.x = x;
         this.y = y;
         this.scale = module.getHudScale();
         this.updateDimensions();
      }

      void updateDimensions() {
         this.width = (int)((float)this.module.getHudWidth() * this.scale);
         this.height = (int)((float)this.module.getHudHeight() * this.scale);
      }

      void setScale(float newScale) {
         this.scale = Math.max(0.5F, Math.min(10.0F, newScale));
         this.updateDimensions();
      }
   }
}
