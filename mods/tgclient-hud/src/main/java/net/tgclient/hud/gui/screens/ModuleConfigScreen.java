package net.tgclient.hud.gui.screens;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.TgClientHUDClient;
import net.tgclient.hud.core.ClientSettings;
import net.tgclient.hud.gui.DisplaySpace;
import net.tgclient.hud.gui.TgClientFonts;
import net.tgclient.hud.gui.TgClientUI;
import net.tgclient.hud.gui.MenuScreenChrome;
import net.tgclient.hud.gui.components.ColorPicker;
import net.tgclient.hud.gui.components.Dropdown;
import net.tgclient.hud.gui.components.KeybindButton;
import net.tgclient.hud.gui.components.Slider;
import net.tgclient.hud.gui.components.TextInput;
import net.tgclient.hud.gui.components.ToggleButton;
import net.tgclient.hud.gui.components.UIComponent;
import net.tgclient.hud.input.ClientPreferences;
import net.tgclient.hud.input.ValueEditor;
import net.tgclient.hud.launcher.OptionalMenuIntegrations;
import net.tgclient.hud.layout.HudControls;
import net.tgclient.hud.layout.MenuPanelLayout;
import net.tgclient.hud.layout.ModPreviewLayout;
import net.tgclient.hud.layout.NumericSliderLayout;
import net.tgclient.hud.layout.Scrollbar;
import net.tgclient.hud.layout.SettingSection;
import net.tgclient.hud.layout.SettingsText;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.modules.impl.utility.ZoomModule;
import net.tgclient.hud.modules.settings.BooleanSetting;
import net.tgclient.hud.modules.settings.ColorSetting;
import net.tgclient.hud.modules.settings.KeybindSetting;
import net.tgclient.hud.modules.settings.ModeSetting;
import net.tgclient.hud.modules.settings.NumberSetting;
import net.tgclient.hud.modules.settings.Setting;
import net.tgclient.hud.modules.settings.TextSetting;
import net.tgclient.hud.render.AnimationUtils;
import net.tgclient.hud.render.Theme;
import net.minecraft.class_10799;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_437;

@Environment(EnvType.CLIENT)
public class ModuleConfigScreen extends class_437 {
   private int layoutWidth;
   private int layoutHeight;
   private boolean resetPending;
   private final Module module;
   private final class_437 parent;
   private final boolean previewSupported;
   private final ModPreviewLayout previewLayout = new ModPreviewLayout();
   private final List<UIComponent> components = new ArrayList();
   private final IdentityHashMap<UIComponent, SettingRow> rows = new IdentityHashMap();
   private final Map<String, Integer> sections = new LinkedHashMap();
   private final Scrollbar scrollbar = new Scrollbar();
   private double scrollOffset = (double)0.0F;
   private double targetScrollOffset = (double)0.0F;
   private double maxScroll = (double)0.0F;
   private int panelX;
   private int panelY;
   private int panelWidth;
   private int panelHeight;
   private AnimationUtils.Animation openAnimation;
   private long lastUpdate = System.currentTimeMillis();
   private int backBtnX;
   private int backBtnY;
   private int backBtnSize = 30;

   private boolean clientSettings() {
      return this.module instanceof ClientSettings;
   }

   public ModuleConfigScreen(Module module, class_437 parent) {
      super(TgClientFonts.moduleName(module.getDisplayName() + " Settings"));
      this.module = module;
      this.parent = parent;
      this.previewSupported = module.isHudVisible() || module.getName().equals("DamageIndicator") || module.getName().equals("Block Overlay");
   }

   protected void method_25426() {
      this.components.forEach(UIComponent::closeOverlay);
      this.components.clear();
      this.rows.clear();
      this.sections.clear();
      int displayWidth = DisplaySpace.width();
      int displayHeight = DisplaySpace.height();
      this.layoutWidth = displayWidth;
      this.layoutHeight = displayHeight;
      this.previewLayout.layout(displayWidth, displayHeight, this.previewSupported, ClickGUIScreen.minimumPanelWidthForControls());
      this.panelWidth = this.previewLayout.width;
      this.panelHeight = this.previewLayout.height;
      this.panelX = this.previewLayout.x;
      this.panelY = this.previewLayout.y;
      if (this.clientSettings()) {
         this.previewLayout.clientSettingsHeader();
      } else {
         this.previewLayout.moduleResetButton(this.uiTextWidth("Reset"));
      }

      if (this.openAnimation == null) {
         this.openAnimation = new AnimationUtils.Animation(1.0F, 200L);
         this.openAnimation.setEasing(AnimationUtils::easeOutCubic);
      }

      this.openAnimation.animateTo(1.0F);
      int settingWidth = this.previewLayout.rowWidth();
      int centerX = this.previewLayout.rowX();
      int y = this.panelY + this.previewLayout.contentTop + 10;
      if (!this.clientSettings()) {
         this.sections.put("General", y);
         y += 28;
      }

      int rowGap = 6;
      if (!this.clientSettings()) {
         KeybindButton moduleKeybind = new KeybindButton(centerX, y, settingWidth, 28, "toggle_keybind", this.module.getKeyBinding(), this.module.getKeyModifiers(), (keyCode, modifiers) -> {
            this.module.setKeyBinding(keyCode, modifiers);
            this.saveAndUpdate();
         });
         this.addRow(moduleKeybind, "Toggle Keybind", this.module.getName().equals("Waypoints") ? "Key used to open the waypoint manager while the module is enabled." : "Key used to enable or disable this module.", 28);
         y += this.rowHeight(28) + rowGap;
         if (this.previewSupported) {
            Slider scale = new Slider(centerX, y, settingWidth, 52, "hud_scale", (double)this.module.getHudScale(), 0.1, (double)10.0F, 0.1, (value) -> {
               this.module.resizeHud(value.floatValue(), DisplaySpace.width(), DisplaySpace.height());
               this.saveAndUpdate();
            });
            this.addRow(scale, "hud_scale", "Size of this module in the HUD. Range: 0.1 - 10.", scale.getHeight());
            y += this.rowHeight(scale.getHeight()) + rowGap;
         }
      }

      String shortcutConflicts = this.clientSettings() ? ((ClientSettings)this.module).conflicts() : "";

      for(SettingSection section : SettingSection.values()) {
         boolean sectionStarted = section == SettingSection.GENERAL;

         for(Setting<?> setting : this.module.getSettings()) {
            if (setting.isVisible() && SettingSection.of(setting) == section) {
               if (!sectionStarted) {
                  y += 10;
                  this.sections.put(section.title, y);
                  y += 28;
                  sectionStarted = true;
               }

               UIComponent component = null;
               int controlHeight = 28;
               if (setting instanceof BooleanSetting) {
                  BooleanSetting bs = (BooleanSetting)setting;
                  component = new ToggleButton(centerX, y, settingWidth, 28, bs.getDisplayName(), (Boolean)bs.getValue(), (v) -> {
                     bs.setValue(v);
                     this.saveAndUpdate();
                     this.rebuildComponents();
                  });
               } else if (setting instanceof NumberSetting) {
                  NumberSetting ns = (NumberSetting)setting;
                  controlHeight = 52;
                  component = new Slider(centerX, y, settingWidth, controlHeight, ns.getDisplayName(), (Double)ns.getValue(), ns.getMin(), ns.getMax(), ns.getStep(), (v) -> {
                     ns.setValue(v);
                     this.saveAndUpdate();
                  });
               } else if (setting instanceof ModeSetting) {
                  ModeSetting ms = (ModeSetting)setting;
                  String[] modes = ms.getModes();
                  component = new Dropdown(centerX, y, settingWidth, 28, ms.getDisplayName(), modes, (String)ms.getValue(), (v) -> {
                     ms.setValue(v);
                     this.saveAndUpdate();
                     this.rebuildComponents();
                  });
               } else if (setting instanceof ColorSetting) {
                  ColorSetting cs = (ColorSetting)setting;
                  component = new ColorPicker(centerX, y, settingWidth, 28, cs.getDisplayName(), (Color)cs.getValue(), (color) -> {
                     cs.setValue(color);
                     this.saveAndUpdate();
                  });
               } else if (setting instanceof TextSetting) {
                  TextSetting ts = (TextSetting)setting;
                  component = new TextInput(centerX, y, settingWidth, 28, ts.getDisplayName(), (String)ts.getValue(), (value) -> {
                     ts.setValue(value);
                     this.saveAndUpdate();
                  });
               } else if (setting instanceof KeybindSetting) {
                  label87: {
                     KeybindSetting ks = (KeybindSetting)setting;
                     Module var24 = this.module;
                     if (var24 instanceof ZoomModule) {
                        ZoomModule zoom = (ZoomModule)var24;
                        if (ks.getName().equals("activation_key")) {
                           component = new KeybindButton(centerX, y, settingWidth, 28, ks.getDisplayName(), ks.getKey(), zoom.getActivationModifiers(), (key, modifiers) -> {
                              zoom.setActivationKey(key, modifiers);
                              this.saveAndUpdate();
                           });
                           break label87;
                        }
                     }

                     component = new KeybindButton(centerX, y, settingWidth, 28, ks.getDisplayName(), ks.getKey(), (value) -> {
                        ks.setKey(value);
                        this.saveAndUpdate();
                        if (this.clientSettings()) {
                           this.rebuildComponents();
                        }

                     });
                  }
               }

               if (component != null) {
                  controlHeight = component.getHeight();
                  String description = setting.getDescription();
                  if (this.clientSettings() && setting instanceof KeybindSetting) {
                     description = description + " " + shortcutConflicts + " Tab: select; Enter: edit; arrows: adjust.";
                  }

                  if (setting instanceof NumberSetting) {
                     NumberSetting number = (NumberSetting)setting;
                     description = description + " Range: " + NumericSliderLayout.format(number.getMin()) + " - " + NumericSliderLayout.format(number.getMax()) + ".";
                  }

                  this.addRow(component, setting.getDisplayName(), description, controlHeight);
                  y += this.rowHeight(controlHeight) + rowGap;
               }
            }
         }
      }

      this.maxScroll = (double)Math.max(0, y - rowGap + 10 - (this.panelY + this.previewLayout.contentTop + this.previewLayout.viewportHeight()));
      this.targetScrollOffset = Math.min(this.targetScrollOffset, this.maxScroll);
      this.scrollOffset = Math.min(this.scrollOffset, this.maxScroll);
   }

   private void addRow(UIComponent component, String label, String description, int controlHeight) {
      if (component instanceof KeybindButton) {
         description = description + " Right-click to clear.";
      }

      this.components.add(component);
      this.rows.put(component, new SettingRow(Theme.formatSettingName(label), description == null ? "" : description, controlHeight));
   }

   private int rowHeight(int controlHeight) {
      return controlHeight;
   }

   private void rebuildComponents() {
      double savedScroll = this.targetScrollOffset;
      this.method_25426();
      this.targetScrollOffset = Math.min(savedScroll, this.maxScroll);
   }

   private void saveAndUpdate() {
      if (!ValueEditor.isPreviewing()) {
         if (this.clientSettings()) {
            ((ClientSettings)this.module).savePreferences();
         } else {
            TgClientHUDClient.getInstance().getModuleManager().saveConfig();
         }

      }
   }

   public void method_25420(class_332 graphics, int mouseX, int mouseY, float delta) {
      graphics.method_25294(0, 0, DisplaySpace.width(), DisplaySpace.height(), TgClientUI.withAlpha(-16777216, 55));
   }

   public void method_25394(class_332 graphics, int mouseX, int mouseY, float delta) {
      if (this.layoutWidth != DisplaySpace.width() || this.layoutHeight != DisplaySpace.height()) {
         this.method_25426();
      }

      int pxMouseX = DisplaySpace.mouseX((double)mouseX);
      int pxMouseY = DisplaySpace.mouseY((double)mouseY);
      DisplaySpace.push(graphics);
      this.method_25420(graphics, pxMouseX, pxMouseY, delta);
      long now = System.currentTimeMillis();
      float dt = (float)(now - this.lastUpdate) / 1000.0F;
      this.lastUpdate = now;
      this.scrollOffset = (double)AnimationUtils.smoothDelta((float)this.scrollOffset, (float)this.targetScrollOffset, 0.3F, dt * 60.0F);
      float animProgress = this.openAnimation.getValue();
      int animatedPanelY = this.panelY;
      int alpha = (int)(animProgress * 255.0F);
      this.drawPanelBackground(graphics, this.panelX, animatedPanelY, this.panelWidth, this.panelHeight, alpha);
      this.drawHeader(graphics, this.panelX, animatedPanelY, this.panelWidth, alpha);
      this.renderPreview(graphics, animatedPanelY - this.panelY, pxMouseX, pxMouseY, delta);
      int contentY = animatedPanelY + this.previewLayout.contentTop;
      int contentHeight = this.previewLayout.viewportHeight();
      DisplaySpace.enableScissor(graphics, this.previewLayout.viewportX(), contentY, this.previewLayout.rowX() + this.previewLayout.rowWidth(), contentY + contentHeight);

      for(Map.Entry<String, Integer> section : this.sections.entrySet()) {
         this.drawUiText(graphics, (String)section.getKey(), this.previewLayout.rowX() + 4, (Integer)section.getValue() - (int)this.scrollOffset + 4, -11633665);
      }

      for(UIComponent component : this.components) {
         if (component.isVisible()) {
            int originalY = component.getY();
            int adjustedY = originalY - (int)this.scrollOffset + (animatedPanelY - this.panelY);
            component.setY(adjustedY);
            component.setPopupBounds(contentY, contentY + contentHeight);
            boolean isExpandedOverlay = component instanceof Dropdown && ((Dropdown)component).isExpanded() || component instanceof ColorPicker && ((ColorPicker)component).isExpanded();
            if (!isExpandedOverlay && adjustedY + component.getHeight() > contentY - 10 && adjustedY < contentY + contentHeight + 10) {
               this.drawSettingRowBackground(graphics, component, adjustedY);
               component.render(graphics, pxMouseX, pxMouseY, delta);
               if (this.clientSettings() && this.components.indexOf(component) == ((ClientSettings)this.module).keyboardIndex()) {
                  TgClientUI.outline(graphics, component.getX(), component.getY(), component.getWidth(), component.getHeight(), -11633665);
               }
            }

            component.setY(originalY);
         }
      }

      DisplaySpace.disableScissor(graphics);

      for(UIComponent component : this.components) {
         if (component.isVisible()) {
            int originalY = component.getY();
            int adjustedY = originalY - (int)this.scrollOffset + (animatedPanelY - this.panelY);
            component.setY(adjustedY);
            boolean isExpandedOverlay = component instanceof Dropdown && ((Dropdown)component).isExpanded() || component instanceof ColorPicker && ((ColorPicker)component).isExpanded();
            if (isExpandedOverlay) {
               component.render(graphics, pxMouseX, pxMouseY, delta);
            }

            component.setY(originalY);
         }
      }

      if (this.maxScroll > (double)0.0F) {
         this.scrollbar.paint((rx, ry, rw, rh, color) -> graphics.method_25294(rx, ry, rx + rw, ry + rh, color), this.previewLayout.viewportX(), contentY, this.previewLayout.viewportWidth(), contentHeight, this.maxScroll, this.scrollOffset, (double)pxMouseX, (double)pxMouseY);
      }

      this.drawSettingTooltip(graphics, pxMouseX, pxMouseY);
      if (this.clientSettings()) {
         MenuScreenChrome.tooltip(graphics, this.panelX, this.panelY, pxMouseX, pxMouseY);
      }

      DisplaySpace.pop(graphics);
   }

   private void drawPanelBackground(class_332 graphics, int x, int y, int w, int h, int alpha) {
      MenuScreenChrome.panel(graphics, x, y, w, h, alpha);
   }

   private void renderPreview(class_332 graphics, int offsetY, int mouseX, int mouseY, float delta) {
      if (this.previewSupported) {
         this.previewButton(graphics, this.previewLayout.previewButton, offsetY, "Mod Preview", this.previewLayout.visible, mouseX, mouseY);
      }

      this.previewButton(graphics, this.previewLayout.resetButton, offsetY, this.resetPending ? "Confirm Reset" : (this.clientSettings() ? "Reset Settings" : "Reset"), false, mouseX, mouseY);
      if (this.previewLayout.visible && this.previewSupported) {
         int[] area = this.previewLayout.preview;
         int x = area[0];
         int y = area[1] + offsetY;
         int w = area[2];
         int h = area[3];
         this.drawUiText(graphics, "Mod Preview", x, y - 24, -7303024);
         TgClientUI.rect(graphics, x - 1, y - 1, w + 2, h + 2, -13421773);
         graphics.method_25290(class_10799.field_56883, class_2960.method_60656("textures/gui/title/background/panorama_0.png"), x, y, 0.0F, 0.0F, w, h, w, h);
         DisplaySpace.enableScissor(graphics, x, y, x + w, y + h);

         try {
            this.module.withHudPreview(x, y, w, h, () -> this.module.onRender(graphics, delta));
         } finally {
            DisplaySpace.disableScissor(graphics);
         }

      }
   }

   private void previewButton(class_332 graphics, int[] bounds, int offsetY, String text, boolean active, int mouseX, int mouseY) {
      int x = bounds[0];
      int y = bounds[1] + offsetY;
      int w = bounds[2];
      int h = bounds[3];
      TgClientUI.button(graphics, x, y, w, h, active, HudControls.contains(new int[]{x, y, w, h}, (double)mouseX, (double)mouseY));
      this.drawUiText(graphics, text, x + (w - this.uiTextWidth(text)) / 2, y + (h - this.uiLineHeight()) / 2, -723724);
   }

   private boolean previewClick(double mouseX, double mouseY) {
      if (this.previewSupported && HudControls.contains(this.previewLayout.previewButton, mouseX, mouseY)) {
         this.previewLayout.visible = !this.previewLayout.visible;
         this.rebuildComponents();
         return true;
      } else if (HudControls.contains(this.previewLayout.resetButton, mouseX, mouseY)) {
         if (this.clientSettings() && !this.resetPending) {
            this.resetPending = true;
            return true;
         } else {
            this.resetPending = false;
            this.module.getSettings().forEach(Setting::reset);
            if (this.previewSupported) {
               this.module.resetHudScale();
            }

            this.saveAndUpdate();
            this.rebuildComponents();
            return true;
         }
      } else {
         return false;
      }
   }

   private void drawHeader(class_332 graphics, int x, int y, int w, int alpha) {
      if (this.clientSettings()) {
         MenuScreenChrome.header(graphics, x, y, w, "SETTINGS", "\ue8b8", alpha, -1, -1);
         MenuScreenChrome.pageHeader(graphics, x, y, w, "SETTINGS", "Configure your TgClient preferences.", "\ue8b8", this.previewLayout.resetButton[2] + 24);
      } else {
         MenuScreenChrome.header(graphics, x, y, w, "MODULE SETTINGS", "\ue871", alpha, -1, -1);
         this.backBtnX = x + 14;
         this.backBtnY = y + 18;
         TgClientUI.squareRect(graphics, this.backBtnX, this.backBtnY, this.backBtnSize, this.backBtnSize, 5, TgClientUI.withAlpha(-434760170, alpha));
         String backLabel = "←";
         this.drawUiText(graphics, backLabel, this.backBtnX + (this.backBtnSize - this.uiTextWidth(backLabel)) / 2, this.backBtnY + (this.backBtnSize - this.uiLineHeight()) / 2 + 1, TgClientUI.withAlpha(-7303024, alpha));
         int iconSize = 32;
         int iconX = x + 56;
         int iconY = y + 17;
         TgClientUI.squareRect(graphics, iconX, iconY, iconSize, iconSize, 5, TgClientUI.withAlpha(-434760170, alpha));
         graphics.method_25291(class_10799.field_56883, TgClientUI.icon(this.module), iconX + 5, iconY + 5, 0.0F, 0.0F, 22, 22, 22, 22, TgClientUI.withAlpha(-1, alpha));
         String status;
         int statusColor;
         if (this.module.isHotkeyOnly()) {
            boolean hasKey = this.module.getKeyBinding() != 0;
            int dotColor = hasKey ? -15243738 : -1854655;
            status = hasKey ? "✓ Hotkey Set" : "⚠ Set a hotkey to use";
            statusColor = dotColor;
         } else {
            int dotColor = this.module.isEnabled() ? -15243738 : -9934744;
            status = this.module.isEnabled() ? "✓ Enabled" : "○ Disabled";
            statusColor = this.module.isEnabled() ? -8658034 : -7303024;
         }

         graphics.method_25294(x, y, x + w, y + 2, TgClientUI.withAlpha(this.module.isEnabled() ? -11633665 : -13421773, alpha));
         int titleWidth = this.panelWidth < 720 ? w - 116 : this.previewLayout.previewButton[0] - x - 116;
         this.drawTitleText(graphics, this.fitBodyText(this.module.getDisplayName(), titleWidth), x + 100, y + 14, TgClientUI.withAlpha(-723724, alpha));
         this.drawUiText(graphics, status, x + 100, y + 39, TgClientUI.withAlpha(statusColor, alpha));
         graphics.method_25294(x + 24, y + this.previewLayout.contentTop - 12, x + w - 24, y + this.previewLayout.contentTop - 11, TgClientUI.withAlpha(-13421773, alpha));
      }
   }

   private void drawSettingRowBackground(class_332 graphics, UIComponent component, int adjustedY) {
      SettingRow row = (SettingRow)this.rows.get(component);
      if (row != null) {
         TgClientUI.rect(graphics, component.getX(), adjustedY + row.controlHeight() + 2, component.getWidth(), 1, TgClientUI.withAlpha(-13421773, 70));
      }
   }

   private void drawSettingTooltip(class_332 graphics, int mouseX, int mouseY) {
      if (ClientPreferences.flag("tooltips", true)) {
         if (!this.components.stream().anyMatch((c) -> {
            boolean var10000;
            label26: {
               if (c instanceof Dropdown d) {
                  if (d.isExpanded()) {
                     break label26;
                  }
               }

               if (c instanceof ColorPicker p) {
                  if (p.isExpanded()) {
                     break label26;
                  }
               }

               var10000 = false;
               return var10000;
            }

            var10000 = true;
            return var10000;
         })) {
            String title = "";
            String description = "";
            if (mouseY >= this.panelY + this.previewLayout.contentTop && mouseY < this.panelY + this.previewLayout.contentTop + this.previewLayout.viewportHeight()) {
               for(UIComponent component : this.components) {
                  SettingRow row = (SettingRow)this.rows.get(component);
                  int rowY = component.getY() - (int)this.scrollOffset;
                  if (mouseX >= component.getX() && mouseX < component.getX() + component.getWidth() / 2 && mouseY >= rowY && mouseY < rowY + row.controlHeight()) {
                     title = row.label();
                     description = row.description();
                     break;
                  }
               }
            } else if (mouseX >= this.panelX + 56 && mouseX < this.panelX + this.panelWidth / 2 && mouseY >= this.panelY + 12 && mouseY < this.panelY + 60) {
               title = this.module.getDisplayName();
               description = this.module.getDescription();
            }

            if (!title.isEmpty()) {
               int maxWidth = Math.min(420, this.panelWidth - 32);
               List<String> lines = SettingsText.wrap(description == null ? "" : description, maxWidth - 20, this::uiTextWidth);
               int w = Math.min(maxWidth, Math.max(this.uiTextWidth(title), lines.stream().mapToInt(this::uiTextWidth).max().orElse(0)) + 20);
               int h = 16 + (lines.size() + 1) * (this.uiLineHeight() + 4);
               int x = Math.max(this.panelX + 8, Math.min(mouseX + 12, this.panelX + this.panelWidth - w - 8));
               int y = Math.max(this.panelY + 8, Math.min(mouseY + 18, this.panelY + this.panelHeight - h - 8));
               TgClientUI.rect(graphics, x, y, w, h, -434760170);
               TgClientUI.outline(graphics, x, y, w, h, -13421773);
               this.drawUiText(graphics, this.fitBodyText(title, w - 20), x + 10, y + 8, -723724);

               for(int i = 0; i < lines.size(); ++i) {
                  this.drawUiText(graphics, (String)lines.get(i), x + 10, y + 8 + (i + 1) * (this.uiLineHeight() + 4), -7303024);
               }

            }
         }
      }
   }

   private String fitBodyText(String text, int maxWidth) {
      if (this.uiTextWidth(text) <= maxWidth) {
         return text;
      } else {
         String result;
         for(result = text; result.length() > 1 && this.uiTextWidth(result + "...") > maxWidth; result = result.substring(0, result.length() - 1)) {
         }

         return result + "...";
      }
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

   private int uiTextWidth(String text) {
      return Math.round((float)this.field_22793.method_27525(TgClientFonts.body(text)) * TgClientFonts.bodyScale());
   }

   private int uiLineHeight() {
      Objects.requireNonNull(this.field_22793);
      return Math.round(9.0F * TgClientFonts.bodyScale());
   }

   private void drawTitleText(class_332 graphics, String text, int x, int y, int color) {
      float scale = TgClientFonts.titleScale();
      graphics.method_51448().pushMatrix();
      graphics.method_51448().translate((float)x, (float)y);
      graphics.method_51448().scale(scale, scale);
      graphics.method_51448().translate((float)(-x), (float)(-y));
      graphics.method_51439(this.field_22793, TgClientFonts.title(text), x, y, color, false);
      graphics.method_51448().popMatrix();
   }

   public boolean method_25402(class_11909 event, boolean bl) {
      double mouseX = (double)DisplaySpace.mouseX(event.comp_4798());
      double mouseY = (double)DisplaySpace.mouseY(event.comp_4799());
      if (event.method_74245() == 0 && HudControls.contains(MenuPanelLayout.modulesBounds(this.panelX, this.panelY), mouseX, mouseY)) {
         this.saveAndUpdate();
         this.field_22787.method_1507((this.parent instanceof ClickGUIScreen ? (ClickGUIScreen)this.parent : ClickGUIScreen.getInstance()).showPage(false));
         return true;
      } else if (event.method_74245() == 0 && HudControls.contains(MenuPanelLayout.closeBounds(new int[]{this.panelX, this.panelY, this.panelWidth, this.panelHeight}), mouseX, mouseY)) {
         this.closeToGame();
         return true;
      } else {
         if (this.clientSettings()) {
            if (HudControls.contains(MenuPanelLayout.settingsBounds(this.panelX, this.panelY), mouseX, mouseY)) {
               return true;
            }

            if (HudControls.contains(MenuPanelLayout.socialsBounds(this.panelX, this.panelY), mouseX, mouseY)) {
               OptionalMenuIntegrations.openMenuAction("chat", this);
               return true;
            }

            if (HudControls.contains(MenuPanelLayout.modulesBounds(this.panelX, this.panelY), mouseX, mouseY)) {
               this.field_22787.method_1507((this.parent instanceof ClickGUIScreen ? (ClickGUIScreen)this.parent : ClickGUIScreen.getInstance()).showPage(false));
               return true;
            }

            if (HudControls.contains(MenuPanelLayout.presetsBounds(this.panelX, this.panelY), mouseX, mouseY)) {
               this.field_22787.method_1507((this.parent instanceof ClickGUIScreen ? (ClickGUIScreen)this.parent : ClickGUIScreen.getInstance()).showPage(true));
               return true;
            }
         }

         if (event.method_74245() == 0 && this.previewClick(mouseX, mouseY)) {
            return true;
         } else if (mouseX >= (double)this.backBtnX && mouseX <= (double)(this.backBtnX + this.backBtnSize) && mouseY >= (double)this.backBtnY && mouseY <= (double)(this.backBtnY + this.backBtnSize)) {
            this.method_25419();
            return true;
         } else {
            int contentY = this.panelY + this.previewLayout.contentTop;
            int contentHeight = this.previewLayout.viewportHeight();
            if (event.method_74245() == 0 && this.maxScroll > (double)0.0F && Scrollbar.hit(mouseX, mouseY, this.previewLayout.viewportX(), contentY, this.previewLayout.viewportWidth(), contentHeight)) {
               this.components.forEach(UIComponent::closeOverlay);
               this.scrollOffset = this.targetScrollOffset = this.scrollbar.press(mouseY, contentY, contentHeight, this.maxScroll, this.scrollOffset);
               return true;
            } else {
               List<UIComponent> ordered = new ArrayList(this.components);
               ordered.sort(Comparator.comparingInt((c) -> {
                  byte var10000;
                  label26: {
                     if (c instanceof Dropdown d) {
                        if (d.isExpanded()) {
                           break label26;
                        }
                     }

                     if (c instanceof ColorPicker p) {
                        if (p.isExpanded()) {
                           break label26;
                        }
                     }

                     var10000 = 1;
                     return var10000;
                  }

                  var10000 = 0;
                  return var10000;
               }));

               for(UIComponent component : ordered) {
                  int originalY = component.getY();
                  int animationY = this.panelY;
                  boolean overlay = component instanceof Dropdown && ((Dropdown)component).isExpanded() || component instanceof ColorPicker && ((ColorPicker)component).isExpanded();
                  if (component.isVisible() && (overlay || !(mouseX < (double)this.previewLayout.viewportX()) && !(mouseX >= (double)(this.previewLayout.rowX() + this.previewLayout.rowWidth())) && !(mouseY < (double)(animationY + this.previewLayout.contentTop)) && !(mouseY >= (double)(animationY + this.previewLayout.contentTop + this.previewLayout.viewportHeight())))) {
                     component.setY(originalY - (int)this.scrollOffset + animationY - this.panelY);
                     boolean result = component.mouseClicked(new class_11909(mouseX, mouseY, event.comp_4800()), bl);
                     component.setY(originalY);
                     if (result) {
                        for(UIComponent other : this.components) {
                           if (other != component) {
                              other.closeOverlay();
                           }
                        }

                        return true;
                     }
                  }
               }

               this.components.forEach(UIComponent::closeOverlay);
               return super.method_25402(event, bl);
            }
         }
      }
   }

   public boolean method_25406(class_11909 event) {
      this.scrollbar.release();
      class_11909 pxEvent = new class_11909((double)DisplaySpace.mouseX(event.comp_4798()), (double)DisplaySpace.mouseY(event.comp_4799()), event.comp_4800());

      for(UIComponent component : this.components) {
         component.mouseReleased(pxEvent);
      }

      return super.method_25406(event);
   }

   public boolean method_25403(class_11909 event, double deltaX, double deltaY) {
      if (this.scrollbar.isDragging()) {
         this.scrollOffset = this.targetScrollOffset = this.scrollbar.drag((double)DisplaySpace.mouseY(event.comp_4799()), this.panelY + this.previewLayout.contentTop, this.previewLayout.viewportHeight(), this.maxScroll);
         return true;
      } else {
         class_11909 pxEvent = new class_11909((double)DisplaySpace.mouseX(event.comp_4798()), (double)DisplaySpace.mouseY(event.comp_4799()), event.comp_4800());

         for(UIComponent component : this.components) {
            int originalY = component.getY();
            component.setY(originalY - (int)this.scrollOffset);
            boolean result = component.mouseDragged(pxEvent, (double)DisplaySpace.mouseDelta(deltaX), (double)DisplaySpace.mouseDelta(deltaY));
            component.setY(originalY);
            if (result) {
               return true;
            }
         }

         return super.method_25403(event, deltaX, deltaY);
      }
   }

   public boolean method_25401(double mouseX, double mouseY, double horizAmount, double vertAmount) {
      mouseX = (double)DisplaySpace.mouseX(mouseX);
      mouseY = (double)DisplaySpace.mouseY(mouseY);
      if (!(mouseX < (double)this.previewLayout.viewportX()) && !(mouseX >= (double)(this.previewLayout.viewportX() + this.previewLayout.viewportWidth())) && !(mouseY < (double)(this.panelY + this.previewLayout.contentTop)) && !(mouseY >= (double)(this.panelY + this.previewLayout.contentTop + this.previewLayout.viewportHeight()))) {
         for(UIComponent component : this.components) {
            int originalY = component.getY();
            component.setY(originalY - (int)this.scrollOffset);
            boolean handled = component.mouseScrolled(mouseX, mouseY, horizAmount, vertAmount);
            component.setY(originalY);
            if (handled) {
               return true;
            }
         }

         this.components.forEach(UIComponent::closeOverlay);
         this.targetScrollOffset = Math.max((double)0.0F, Math.min(this.maxScroll, this.targetScrollOffset - vertAmount * (double)36.0F));
         return true;
      } else {
         return false;
      }
   }

   public boolean method_25404(class_11908 event) {
      for(UIComponent component : this.components) {
         if (component.keyPressed(event)) {
            return true;
         }
      }

      if (this.clientSettings()) {
         int key = event.comp_4795();
         String action = key != 258 && key != 264 ? (key == 265 ? "previous" : (key == 263 ? "decrease" : (key == 262 ? "increase" : (key != 257 && key != 32 ? (key == 256 ? "cancel" : "other") : "activate")))) : "next";
         ClientSettings settings = (ClientSettings)this.module;
         if (this.resetPending) {
            if (action.equals("activate")) {
               this.module.getSettings().forEach(Setting::reset);
               this.saveAndUpdate();
               this.rebuildComponents();
            }

            this.resetPending = false;
            return true;
         }

         if (settings.keyboard(key, action, (event.comp_4797() & 1) != 0)) {
            this.rebuildComponents();
            int focus = settings.keyboardIndex();
            if (focus >= 0 && focus < this.components.size()) {
               UIComponent component = (UIComponent)this.components.get(focus);
               this.targetScrollOffset = Math.max((double)0.0F, Math.min(this.maxScroll, (double)(component.getY() - this.panelY - this.previewLayout.contentTop - 30)));
            }

            return true;
         }

         if (key == 82) {
            this.resetPending = true;
            return true;
         }
      }

      if (event.comp_4795() == 344) {
         if (this.field_22787 != null) {
            this.field_22787.method_1507((class_437)null);
         }

         return true;
      } else {
         return super.method_25404(event);
      }
   }

   public boolean method_25400(class_11905 event) {
      for(UIComponent component : this.components) {
         if (component.charTyped(event)) {
            return true;
         }
      }

      return super.method_25400(event);
   }

   private void closeToGame() {
      this.components.forEach(UIComponent::closeOverlay);
      this.saveAndUpdate();
      this.field_22787.method_1507((class_437)null);
   }

   public void method_25419() {
      this.components.forEach(UIComponent::closeOverlay);
      this.field_22787.method_1507(this.parent);
   }

   public boolean method_25421() {
      return false;
   }

   @Environment(EnvType.CLIENT)
   private static record SettingRow(String label, String description, int controlHeight) {
   }
}
