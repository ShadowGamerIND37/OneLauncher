package net.tgclient.hud.gui.screens;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.TgClientHUDClient;
import net.tgclient.hud.gui.DisplaySpace;
import net.tgclient.hud.gui.TgClientUI;
import net.tgclient.hud.gui.HudEditorSupport;
import net.tgclient.hud.input.ClientPreferences;
import net.tgclient.hud.layout.HudAlignment;
import net.tgclient.hud.layout.HudControls;
import net.tgclient.hud.layout.HudEditorLabel;
import net.tgclient.hud.layout.HudPosition;
import net.tgclient.hud.layout.HudResize;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.render.AnimationUtils;
import net.tgclient.hud.render.Theme;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;
import org.lwjgl.glfw.GLFW;

@Environment(EnvType.CLIENT)
public class HudEditorScreen extends class_437 {
   private final List<DraggableModule> draggables = new ArrayList();
   private final HudEditorSupport editor = new HudEditorSupport(() -> this.draggables.stream().map((dm) -> dm.module).toList());
   private DraggableModule dragging = null;
   private DraggableModule selected = null;
   private DraggableModule configTarget = null;
   private int dragOffsetX;
   private int dragOffsetY;
   private DraggableModule resizing = null;
   private HudResize resizeGesture;
   private boolean gridEnabled = true;
   private boolean snapToGrid = ClientPreferences.snap();
   private boolean showGuides = ClientPreferences.guides();
   private int gridSize = ClientPreferences.snapDistance();
   private final Set<Integer> activeGuidesX = new HashSet();
   private final Set<Integer> activeGuidesY = new HashSet();
   private boolean configPanelOpen = false;
   private AnimationUtils.Animation configPanelAnimation;
   private static final int CONFIG_PANEL_WIDTH = 160;
   private boolean toolbarExpanded = true;
   private AnimationUtils.Animation toolbarAnimation;
   private static final int TOOLBAR_HEIGHT_COLLAPSED = 28;
   private static final int TOOLBAR_HEIGHT_EXPANDED = 66;
   private static final int NUDGE_AMOUNT = 1;
   private static final int NUDGE_AMOUNT_FAST = 10;
   private static final float SCALE_STEP = 0.1F;
   private static final float MIN_SCALE = 0.5F;
   private static final float MAX_SCALE = 10.0F;

   private int screenWidth() {
      return DisplaySpace.width();
   }

   private int screenHeight() {
      return DisplaySpace.height();
   }

   public HudEditorScreen() {
      super(class_2561.method_43470("HUD Editor"));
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
      if (this.toolbarAnimation == null) {
         this.toolbarAnimation = new AnimationUtils.Animation(1.0F, 150L);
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
      graphics.method_25294(0, 0, this.screenWidth(), this.screenHeight(), 1342177280);
   }

   public void method_25394(class_332 graphics, int mouseX, int mouseY, float delta) {
      mouseX = DisplaySpace.mouseX((double)mouseX);
      mouseY = DisplaySpace.mouseY((double)mouseY);
      DisplaySpace.push(graphics);
      this.selected = (DraggableModule)this.draggables.stream().filter((dmx) -> dmx.module == this.editor.primary()).findFirst().orElse((Object)null);

      try {
         if (this.dragging == null) {
            this.method_25420(graphics, mouseX, mouseY, delta);
            if (this.gridEnabled) {
               this.renderGrid(graphics);
            }
         }

         if (this.dragging != null && this.showGuides) {
            this.renderAlignmentGuides(graphics);
         }

         for(DraggableModule dm : this.draggables) {
            this.renderDraggableModule(graphics, dm, mouseX, mouseY);
         }

         for(DraggableModule dm : this.draggables) {
            TgClientUI.hudEditorLabel(graphics, this.field_22793, dm.module.getDisplayName(), dm.label, dm.module.getHudBounds(), (int[][])this.draggables.stream().filter((other) -> other != dm).map((other) -> other.module.getHudBounds()).toArray((x$0) -> new int[x$0][]));
         }

         if (this.resizing != null) {
            this.renderPositionInfo(graphics, this.resizing);
         }

         if (this.dragging == null) {
            this.renderToolbar(graphics, mouseX, mouseY);
            if (this.configPanelOpen && this.configTarget != null) {
               this.renderConfigPanel(graphics, mouseX, mouseY);
            }
         }

         super.method_25394(graphics, mouseX, mouseY, delta);
         this.editor.render(graphics, mouseX, mouseY);
      } finally {
         DisplaySpace.pop(graphics);
      }

   }

   private void renderGrid(class_332 graphics) {
      int width = this.screenWidth();
      int height = this.screenHeight();
      int lineColor = Theme.withAlpha(-12961222, 20);

      for(int x = 0; x <= width; x += this.gridSize) {
         graphics.method_25294(x, 0, x + 1, height, lineColor);
      }

      for(int y = 0; y <= height; y += this.gridSize) {
         graphics.method_25294(0, y, width, y + 1, lineColor);
      }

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
   }

   private void renderToolbar(class_332 graphics, int mouseX, int mouseY) {
      int width = this.screenWidth();
      float animVal = this.toolbarAnimation.getValue();
      int toolbarWidth = 320;
      int toolbarX = (width - toolbarWidth) / 2;
      int toolbarY = 6;
      int currentHeight = (int)(28.0F + 38.0F * animVal);
      graphics.method_25294(toolbarX, toolbarY, toolbarX + toolbarWidth, toolbarY + currentHeight, Theme.withAlpha(-1341321971, 160));
      graphics.method_25294(toolbarX, toolbarY, toolbarX + toolbarWidth, toolbarY + 1, Theme.withAlpha(-1471970, 120));
      graphics.method_51433(this.field_22793, "HUD Editor", toolbarX + 8, toolbarY + 6, Theme.withAlpha(-1, 180), false);
      int var10000 = this.gridSize;
      String gridInfo = var10000 + "px";
      graphics.method_51433(this.field_22793, gridInfo, toolbarX + toolbarWidth - this.field_22793.method_1727(gridInfo) - 30, toolbarY + 6, Theme.withAlpha(-6052957, 150), false);
      String collapseIcon = this.toolbarExpanded ? "▲" : "▼";
      graphics.method_51433(this.field_22793, collapseIcon, toolbarX + toolbarWidth - 16, toolbarY + 6, Theme.withAlpha(-2236963, 150), false);
      if (animVal > 0.5F) {
         int btnY = toolbarY + 22;
         int btnHeight = 18;
         int btnSpacing = 8;
         int btnX = toolbarX + 12;
         int gridStartX = btnX;
         String gridText = this.gridEnabled ? "⊞ Grid" : "⊟ Grid";
         int gridBtnWidth = this.field_22793.method_1727(gridText) + 12;
         TgClientUI.button(graphics, btnX, btnY, gridBtnWidth, btnHeight, this.gridEnabled, false);
         graphics.method_51433(this.field_22793, gridText, btnX + 6, btnY + 5, this.gridEnabled ? -1 : -2236963, false);
         btnX += gridBtnWidth + btnSpacing;
         int snapStartX = btnX;
         String snapText = this.snapToGrid ? "◉ Snap" : "○ Snap";
         int snapBtnWidth = this.field_22793.method_1727(snapText) + 12;
         TgClientUI.button(graphics, btnX, btnY, snapBtnWidth, btnHeight, this.snapToGrid, false);
         graphics.method_51433(this.field_22793, snapText, btnX + 6, btnY + 5, this.snapToGrid ? -1 : -2236963, false);
         btnX += snapBtnWidth + btnSpacing;
         String guidesText = this.showGuides ? "◈ Guides" : "◇ Guides";
         int guidesBtnWidth = this.field_22793.method_1727(guidesText) + 12;
         TgClientUI.button(graphics, btnX, btnY, guidesBtnWidth, btnHeight, this.showGuides, false);
         graphics.method_51433(this.field_22793, guidesText, btnX + 6, btnY + 5, this.showGuides ? -1 : -2236963, false);
         int infoY = btnY + btnHeight + 4;
         int infoOn = Theme.withAlpha(-6052957, 140);
         int infoOff = Theme.withAlpha(-6052957, 70);
         graphics.method_51433(this.field_22793, "G · overlay", gridStartX + 2, infoY, this.gridEnabled ? infoOn : infoOff, false);
         graphics.method_51433(this.field_22793, "S · snap", snapStartX + 2, infoY, this.snapToGrid ? infoOn : infoOff, false);
         graphics.method_51433(this.field_22793, "A · align", btnX + 2, infoY, this.showGuides ? infoOn : infoOff, false);
      }

   }

   private void renderConfigPanel(class_332 graphics, int mouseX, int mouseY) {
      int width = this.screenWidth();
      int height = this.screenHeight();
      float panelAnim = this.configPanelAnimation.getValue();
      if (!(panelAnim < 0.01F)) {
         int panelX = Math.min(this.configTarget.x + this.configTarget.width + 10, width - 160 - 10);
         int panelY = Math.max(10, Math.min(this.configTarget.y, height - 200));
         int panelHeight = 150;
         int currentWidth = (int)(160.0F * panelAnim);
         graphics.method_25294(panelX, panelY, panelX + currentWidth, panelY + panelHeight, Theme.withAlpha(-1341321971, 240));
         graphics.method_25294(panelX, panelY, panelX + currentWidth, panelY + 2, -1471970);
         if (panelAnim > 0.5F) {
            String title = this.configTarget.module.getDisplayName();
            graphics.method_51433(this.field_22793, title, panelX + 8, panelY + 10, -1, true);
            graphics.method_51433(this.field_22793, "Quick Actions", panelX + 8, panelY + 26, -6052957, false);
            int actionY = panelY + 45;
            graphics.method_51433(this.field_22793, "↺ Reset Position", panelX + 8, actionY, -2236963, false);
            actionY += 22;
            graphics.method_51433(this.field_22793, "↔ Center Horizontal", panelX + 8, actionY, -2236963, false);
            actionY += 22;
            graphics.method_51433(this.field_22793, "↕ Center Vertical", panelX + 8, actionY, -2236963, false);
            actionY += 28;
            graphics.method_51433(this.field_22793, "⚙ Full Settings...", panelX + 8, actionY, -1471970, false);
         }

      }
   }

   private void renderPositionInfo(class_332 graphics, DraggableModule dm) {
      String posText;
      if (this.resizing != null && dm == this.resizing) {
         posText = String.format("%d, %d  %.0f%%", dm.x, dm.y, dm.scale * 100.0F);
      } else {
         posText = String.format("%d, %d", dm.x, dm.y);
      }

      int posWidth = this.field_22793.method_1727(posText);
      int infoX = Math.max(4, (this.screenWidth() - posWidth) / 2);
      int infoY = this.screenHeight() - 34;
      graphics.method_25294(infoX - 3, infoY - 1, infoX + posWidth + 3, infoY + 9, Theme.withAlpha(-16777216, 120));
      graphics.method_51433(this.field_22793, posText, infoX, infoY, Theme.withAlpha(-2236963, 180), false);
   }

   private boolean isHovered(DraggableModule dm, int mouseX, int mouseY) {
      return HudControls.contains(this.getEditBounds(dm), (double)mouseX, (double)mouseY);
   }

   private boolean isResizeHandleHovered(DraggableModule dm, int mouseX, int mouseY) {
      return dm == this.selected && HudControls.cornerAt(this.getEditBounds(dm), (double)mouseX, (double)mouseY) >= 0;
   }

   private int[] getEditBounds(DraggableModule dm) {
      dm.x = dm.module.getHudX();
      dm.y = dm.module.getHudY();
      dm.scale = dm.module.getHudScale();
      int[] bounds = dm.module.getHudBounds();
      dm.width = bounds[2];
      dm.height = bounds[3];
      return bounds;
   }

   public boolean method_25402(class_11909 event, boolean bl) {
      double mouseX = (double)DisplaySpace.mouseX(event.comp_4798());
      double mouseY = (double)DisplaySpace.mouseY(event.comp_4799());
      int width = this.screenWidth();
      int height = this.screenHeight();
      int button = event.method_74245();
      this.editor.layout();
      if (this.editor.input.help.contains(mouseX, mouseY)) {
         return this.editor.input.click(mouseX, mouseY, button);
      } else if (this.configPanelOpen && this.configTarget != null && this.configPanelAnimation.getValue() > 0.5F) {
         int panelX = Math.min(this.configTarget.x + this.configTarget.width + 10, width - 160 - 10);
         int panelY = Math.max(10, Math.min(this.configTarget.y, height - 200));
         int panelHeight = 150;
         int currentWidth = (int)(160.0F * this.configPanelAnimation.getValue());
         if (mouseX >= (double)panelX && mouseX <= (double)(panelX + currentWidth) && mouseY >= (double)panelY && mouseY <= (double)(panelY + panelHeight)) {
            return this.handleConfigPanelClick((int)mouseX, (int)mouseY, panelX, panelY);
         } else {
            this.configPanelAnimation.animateTo(0.0F);
            this.configPanelOpen = false;
            return true;
         }
      } else if (this.editor.input.click(mouseX, mouseY, button)) {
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
         }

         if (this.toolbarExpanded && this.toolbarAnimation.getValue() > 0.5F) {
            int toolbarWidth = 360;
            int toolbarX = (width - toolbarWidth) / 2;
            int toolbarY = 10;
            int currentHeight = (int)(66.0F * this.toolbarAnimation.getValue());
            if (mouseX >= (double)toolbarX && mouseX <= (double)(toolbarX + toolbarWidth) && mouseY >= (double)toolbarY && mouseY <= (double)(toolbarY + currentHeight)) {
               return this.handleToolbarClick((int)mouseX, (int)mouseY, toolbarX, toolbarY);
            }
         }

         if (button == 0) {
            this.selected = null;
         }

         return super.method_25402(event, bl);
      }
   }

   private boolean handleToolbarClick(int mouseX, int mouseY, int toolbarX, int toolbarY) {
      int btnY = toolbarY + 22;
      int btnHeight = 18;
      int btnSpacing = 8;
      int btnX = toolbarX + 12;
      String gridText = this.gridEnabled ? "⊞ Grid" : "⊟ Grid";
      int gridBtnWidth = this.field_22793.method_1727(gridText) + 12;
      if (mouseX >= btnX && mouseX <= btnX + gridBtnWidth && mouseY >= btnY && mouseY <= btnY + btnHeight) {
         this.gridEnabled = !this.gridEnabled;
         return true;
      } else {
         btnX += gridBtnWidth + btnSpacing;
         String snapText = this.snapToGrid ? "◉ Snap" : "○ Snap";
         int snapBtnWidth = this.field_22793.method_1727(snapText) + 12;
         if (mouseX >= btnX && mouseX <= btnX + snapBtnWidth && mouseY >= btnY && mouseY <= btnY + btnHeight) {
            this.snapToGrid = !this.snapToGrid;
            ClientPreferences.set("snapping", this.snapToGrid);
            ClientPreferences.save();
            return true;
         } else {
            btnX += snapBtnWidth + btnSpacing;
            String guidesText = this.showGuides ? "◈ Guides" : "◇ Guides";
            int guidesBtnWidth = this.field_22793.method_1727(guidesText) + 12;
            if (mouseX >= btnX && mouseX <= btnX + guidesBtnWidth && mouseY >= btnY && mouseY <= btnY + btnHeight) {
               this.showGuides = !this.showGuides;
               ClientPreferences.set("alignment_guides", this.showGuides);
               ClientPreferences.save();
               return true;
            } else {
               return true;
            }
         }
      }
   }

   private boolean handleConfigPanelClick(int mouseX, int mouseY, int panelX, int panelY) {
      int width = this.screenWidth();
      int height = this.screenHeight();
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
               this.configTarget.x = (width - this.configTarget.width) / 2;
               this.configTarget.module.setHudPosition(this.configTarget.x, this.configTarget.y);
               return true;
            } else {
               actionY += 22;
               if (mouseY >= actionY && mouseY <= actionY + actionHeight) {
                  this.configTarget.y = (height - this.configTarget.height) / 2;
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
            this.configTarget = (DraggableModule)this.draggables.stream().filter((dm) -> dm.module == target).findFirst().orElse((Object)null);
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
      } else {
         mouseX = (double)DisplaySpace.mouseX(mouseX);
         mouseY = (double)DisplaySpace.mouseY(mouseY);
         int width = this.screenWidth();
         if (this.toolbarExpanded && this.toolbarAnimation.getValue() > 0.5F) {
            int toolbarWidth = 360;
            int toolbarX = (width - toolbarWidth) / 2;
            int toolbarY = 10;
            int currentHeight = (int)(66.0F * this.toolbarAnimation.getValue());
            if (mouseX >= (double)toolbarX && mouseX <= (double)(toolbarX + toolbarWidth) && mouseY >= (double)toolbarY && mouseY <= (double)(toolbarY + currentHeight)) {
               this.gridSize = vertAmount > (double)0.0F ? Math.min(50, this.gridSize + 5) : Math.max(5, this.gridSize - 5);
               ClientPreferences.set("snap_distance", this.gridSize);
               ClientPreferences.save();
               return true;
            }
         }

         if (this.isShiftKeyDown()) {
            this.gridSize = vertAmount > (double)0.0F ? Math.min(50, this.gridSize + 5) : Math.max(5, this.gridSize - 5);
            ClientPreferences.set("snap_distance", this.gridSize);
            ClientPreferences.save();
            return true;
         } else {
            return super.method_25401(mouseX, mouseY, horizAmount, vertAmount);
         }
      }
   }

   public boolean method_25404(class_11908 event) {
      if (this.editor.key(event.comp_4795(), event.comp_4797())) {
         return true;
      } else {
         int width = this.screenWidth();
         int height = this.screenHeight();
         int keyCode = event.comp_4795();
         if (keyCode == 84) {
            this.toolbarExpanded = !this.toolbarExpanded;
            this.toolbarAnimation.animateTo(this.toolbarExpanded ? 1.0F : 0.0F);
            return true;
         } else if (keyCode == 71) {
            this.gridEnabled = !this.gridEnabled;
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
                     this.selected.x = Math.min(width - this.selected.width, this.selected.x + nudge);
                     moved = true;
                     break;
                  case 263:
                     this.selected.x = Math.max(0, this.selected.x - nudge);
                     moved = true;
                     break;
                  case 264:
                     this.selected.y = Math.min(height - this.selected.height, this.selected.y + nudge);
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
