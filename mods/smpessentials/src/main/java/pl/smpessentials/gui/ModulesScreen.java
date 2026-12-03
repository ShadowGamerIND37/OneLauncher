package pl.smpessentials.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_304;
import net.minecraft.class_332;
import net.minecraft.class_342;
import net.minecraft.class_3532;
import net.minecraft.class_3675;
import net.minecraft.class_437;
import net.minecraft.class_3675.class_307;
import pl.smpessentials.Compat;
import pl.smpessentials.Config;
import pl.smpessentials.SMPEssentials;
import pl.smpessentials.feature.FramePreview;
import pl.smpessentials.feature.Previews;
import pl.smpessentials.feature.PumpkinBlur;
import pl.smpessentials.feature.TextureTweaks;
import pl.smpessentials.module.HudModule;
import pl.smpessentials.module.Module;
import pl.smpessentials.module.Modules;
import pl.smpessentials.module.Setting;

public class ModulesScreen extends class_437 {
   public static final int CARD_HEIGHT = 48;
   public static final int GAP = 6;
   public static final int ROW_HEIGHT = 24;
   public static final int ROW_INFO = 0;
   public static final int ROW_ENABLED = 1;
   public static final int ROW_SETTING = 2;
   public static final int ROW_SCALE = 3;
   public static final int ROW_RESET = 4;
   public static final int ROW_COLOR_HUE = 5;
   public static final int ROW_COLOR_SATURATION = 6;
   public static final int ROW_COLOR_BRIGHTNESS = 7;
   public static final int ROW_COLOR_ALPHA = 8;
   public final class_437 parent;
   public Module selected;
   public double scroll;
   public Setting.NumberSetting draggingNumber;
   public boolean draggingScale;
   public Setting.ColorSetting draggingColor;
   public int draggingChannel;
   public ColorPicker picker;
   public class_342 search;
   public String query = "";
   public Setting.KeySetting listening;
   public class_342 textBox;

   public static float channel(Setting.ColorSetting color, int type) {
      float var10000;
      switch (type) {
         case 5 -> var10000 = color.hue;
         case 6 -> var10000 = color.saturation;
         case 7 -> var10000 = color.brightness;
         default -> var10000 = color.alpha;
      }

      return var10000;
   }

   public static void setChannel(Setting.ColorSetting color, int type, float value) {
      switch (type) {
         case 5 -> color.hue = value;
         case 6 -> color.saturation = value;
         case 7 -> color.brightness = value;
         default -> color.alpha = value;
      }

   }

   public ModulesScreen(class_437 parent, Module selected) {
      super(class_2561.method_43470("SMP Essentials"));
      this.parent = parent;
      this.selected = selected;
   }

   protected void method_25426() {
      this.search = new class_342(this.field_22793, this.panelX() + this.panelWidth() - 200, this.panelY() + 4, 124, 16, class_2561.method_43470("Search"));
      this.search.method_1880(40);
      this.search.method_1852(this.query);
      this.search.method_1863((text) -> {
         this.query = text;
         this.scroll = (double)0.0F;
      });
      this.method_37063(this.search);
   }

   public List<Module> filtered() {
      String needle = this.query.trim().toLowerCase(Locale.ROOT);
      if (needle.isEmpty()) {
         return Modules.ALL;
      } else {
         List<Module> list = new ArrayList();

         for(Module module : Modules.ALL) {
            if (module.name.toLowerCase(Locale.ROOT).contains(needle) || module.description.toLowerCase(Locale.ROOT).contains(needle)) {
               list.add(module);
            }
         }

         return list;
      }
   }

   public int previewWidth() {
      return Previews.any() && this.field_22787 != null && this.field_22787.field_1687 != null ? class_3532.method_15340(this.field_22789 / 4, 120, 220) : 0;
   }

   public int previewHeight() {
      return this.previewWidth() * this.field_22790 / Math.max(1, this.field_22789);
   }

   public int previewSpace() {
      int preview = this.previewWidth();
      return preview > 0 ? preview + 8 : 0;
   }

   public int panelWidth() {
      return Math.min(460, this.field_22789 - 20 - this.previewSpace());
   }

   public int panelHeight() {
      return Math.min(300, this.field_22790 - 20);
   }

   public int panelX() {
      return (this.field_22789 - this.panelWidth() - this.previewSpace()) / 2;
   }

   public int panelY() {
      return (this.field_22790 - this.panelHeight()) / 2;
   }

   public int previewX() {
      return this.panelX() + this.panelWidth() + 8;
   }

   public int previewY() {
      return this.panelY();
   }

   public int contentX() {
      return this.panelX() + 6;
   }

   public int contentY() {
      return this.panelY() + 30;
   }

   public int contentWidth() {
      return this.panelWidth() - 12;
   }

   public int contentHeight() {
      return this.panelHeight() - 36;
   }

   public int columns() {
      return Math.max(1, Math.min(3, this.contentWidth() / 140));
   }

   public int cardWidth() {
      int columns = this.columns();
      return (this.contentWidth() - (columns - 1) * 6) / columns;
   }

   public int cardX(int index) {
      return this.contentX() + index % this.columns() * (this.cardWidth() + 6);
   }

   public int cardY(int index) {
      return this.contentY() + index / this.columns() * 54 - (int)this.scroll;
   }

   public List<Row> rows() {
      List<Row> rows = new ArrayList();
      rows.add(new Row(0, (Setting)null, this.selected.description));
      rows.add(new Row(1, (Setting)null, "Enabled"));

      for(Setting setting : this.selected.settings) {
         rows.add(new Row(2, setting, setting.name));
      }

      if (this.selected instanceof HudModule) {
         rows.add(new Row(3, (Setting)null, "Size"));
         rows.add(new Row(4, (Setting)null, "Position"));
      }

      return rows;
   }

   public int rowY(int index) {
      return this.contentY() + index * 24 - (int)this.scroll;
   }

   public int contentTotalHeight() {
      if (this.selected != null) {
         return this.rows().size() * 24;
      } else {
         int rowsCount = (this.filtered().size() + this.columns() - 1) / this.columns();
         return rowsCount * 54 - 6;
      }
   }

   public double maxScroll() {
      return (double)Math.max(0, this.contentTotalHeight() - this.contentHeight());
   }

   public int controlRight() {
      return this.contentX() + this.contentWidth() - 8;
   }

   public int sliderX() {
      return this.controlRight() - 160;
   }

   public int sliderWidth() {
      return 112;
   }

   public boolean method_25421() {
      return false;
   }

   public void method_25420(class_332 graphics, int mouseX, int mouseY, float partialTick) {
      graphics.method_25294(0, 0, this.field_22789, this.field_22790, -1879048192);
   }

   public void method_25394(class_332 graphics, int mouseX, int mouseY, float partialTick) {
      int x = this.panelX();
      int y = this.panelY();
      int w = this.panelWidth();
      int h = this.panelHeight();
      if (this.search != null) {
         this.search.field_22764 = this.selected == null;
         this.search.method_46421(x + w - 200);
         this.search.method_46419(y + 4);
      }

      int preview = this.previewWidth();
      if (preview > 0) {
         int px = this.previewX();
         int py = this.previewY();
         int ph = this.previewHeight();
         Theme.panel(graphics, px - 2, py - 2, preview + 4, ph + 4, -267250407, -13880515);
         FramePreview.draw(graphics, px, py, preview, ph);
         if (this.selected == Modules.PUMPKIN_BLUR) {
            PumpkinBlur.preview(graphics, px, py, preview, ph);
         }
      }

      Theme.panel(graphics, x, y, w, h, -267250407, -13880515);
      graphics.method_25294(x + 1, y + 1, x + w - 1, y + 24, -15065306);
      graphics.method_25294(x + 1, y + 24, x + w - 1, y + 25, -13880515);
      if (this.selected == null) {
         Draw.text(graphics, this.field_22793, "SMP Essentials", x + 8, y + 8, -854793, false);
         int enabled = 0;
         int total = 0;

         for(Module module : Modules.ALL) {
            if (!module.menu) {
               ++total;
               if (module.enabled) {
                  ++enabled;
               }
            }
         }

         Draw.text(graphics, this.field_22793, enabled + "/" + total + " enabled", x + 14 + this.field_22793.method_1727("SMP Essentials"), y + 8, -7497819, false);
      } else {
         Theme.button(graphics, this.field_22793, x + 4, y + 4, 44, 16, "< Back", Theme.inside((double)mouseX, (double)mouseY, x + 4, y + 4, 44, 16));
         Theme.icon(graphics, this.selected, x + 54, y + 4);
         Draw.text(graphics, this.field_22793, this.selected.name, x + 74, y + 8, -854793, false);
      }

      Theme.button(graphics, this.field_22793, x + w - 70, y + 4, 64, 16, "Edit HUD", Theme.inside((double)mouseX, (double)mouseY, x + w - 70, y + 4, 64, 16));
      int cx = this.contentX();
      int cy = this.contentY();
      graphics.method_44379(cx, cy, cx + this.contentWidth(), cy + this.contentHeight());
      boolean insideContent = Theme.inside((double)mouseX, (double)mouseY, cx, cy, this.contentWidth(), this.contentHeight());
      if (this.selected == null) {
         this.extractModules(graphics, mouseX, mouseY, insideContent);
      } else {
         this.extractSettings(graphics, mouseX, mouseY, insideContent);
      }

      graphics.method_44380();
      double max = this.maxScroll();
      if (max > (double)0.0F) {
         int trackHeight = this.contentHeight();
         int thumbHeight = Math.max(16, (int)((double)trackHeight * ((double)trackHeight / (double)this.contentTotalHeight())));
         int thumbY = cy + (int)((double)(trackHeight - thumbHeight) * (this.scroll / max));
         graphics.method_25294(x + w - 4, cy, x + w - 2, cy + trackHeight, -12959155);
         graphics.method_25294(x + w - 4, thumbY, x + w - 2, thumbY + thumbHeight, -7497819);
      }

      if (this.picker != null) {
         Draw.stratum(graphics);
         this.picker.render(graphics, this.field_22793, mouseX, mouseY);
      }

      super.method_25394(graphics, mouseX, mouseY, partialTick);
   }

   public void openText(Setting.TextSetting text, int x, int y) {
      this.closeText();
      this.textBox = new class_342(this.field_22793, x, y, 160, 14, class_2561.method_43470(text.name));
      this.textBox.method_1880(256);
      this.textBox.method_1852(text.value);
      this.textBox.method_47404(class_2561.method_43470(text.hint));
      this.textBox.method_1863((value) -> text.value = value);
      this.method_37063(this.textBox);
      this.method_25395(this.textBox);
      this.textBox.method_25365(true);
   }

   public void closeText() {
      if (this.textBox != null) {
         this.method_37066(this.textBox);
         this.textBox = null;
         Config.save();
      }
   }

   public void openPicker(Setting.ColorSetting color) {
      this.closePicker();
      this.picker = new ColorPicker(color, this.field_22793, this.field_22789, this.field_22790);

      for(class_342 box : this.picker.boxes) {
         this.method_37063(box);
      }

   }

   public void closePicker() {
      if (this.picker != null) {
         for(class_342 box : this.picker.boxes) {
            this.method_37066(box);
         }

         this.picker = null;
         Config.save();
      }
   }

   public void method_25432() {
      super.method_25432();
      TextureTweaks.reloadIfChanged();
   }

   public void extractModules(class_332 graphics, int mouseX, int mouseY, boolean insideContent) {
      int cardWidth = this.cardWidth();
      List<Module> shown = this.filtered();
      if (shown.isEmpty()) {
         Draw.text(graphics, this.field_22793, "No modules match \"" + this.query + "\"", this.contentX() + 8, this.contentY() + 8, -7497819, false);
      }

      for(int i = 0; i < shown.size(); ++i) {
         Module module = (Module)shown.get(i);
         int x = this.cardX(i);
         int y = this.cardY(i);
         if (y + 48 >= this.contentY() && y <= this.contentY() + this.contentHeight()) {
            boolean hover = insideContent && Theme.inside((double)mouseX, (double)mouseY, x, y, cardWidth, 48);
            Theme.panel(graphics, x, y, cardWidth, 48, hover ? -14340810 : -14933463, module.enabled ? -13733935 : -13880515);
            Theme.icon(graphics, module, x + 6, y + 4);
            Draw.text(graphics, this.field_22793, Theme.trim(this.field_22793, module.name, cardWidth - 60), x + 27, y + 9, -854793, false);
            List<String> description = Theme.wrap(this.field_22793, module.description, cardWidth - 14, 2);

            for(int line = 0; line < description.size(); ++line) {
               Draw.text(graphics, this.field_22793, (String)description.get(line), x + 7, y + 25 + line * 10, -7497819, false);
            }

            int toggleX = x + cardWidth - 28;
            int toggleY = y + 7;
            if (module.menu) {
               Draw.text(graphics, this.field_22793, "Open >", x + cardWidth - 8 - this.field_22793.method_1727("Open >"), toggleY + 1, hover ? -11559425 : -7497819, false);
            } else {
               boolean toggleHover = hover && Theme.inside((double)mouseX, (double)mouseY, toggleX - 2, toggleY - 2, 24, 14);
               Theme.toggle(graphics, toggleX, toggleY, module.enabled, toggleHover);
            }
         }
      }

   }

   public void extractSettings(class_332 graphics, int mouseX, int mouseY, boolean insideContent) {
      if (this.draggingNumber != null) {
         Previews.hover(this.draggingNumber);
      }

      List<Row> rows = this.rows();
      int x = this.contentX();
      int w = this.contentWidth();
      int right = this.controlRight();

      for(int i = 0; i < rows.size(); ++i) {
         Row row = (Row)rows.get(i);
         int y = this.rowY(i);
         if (this.draggingNumber == null && insideContent && mouseY >= y && mouseY < y + 24) {
            Previews.hover(row.setting);
         }

         if (y + 24 >= this.contentY() && y <= this.contentY() + this.contentHeight()) {
            if (row.type == 0) {
               Draw.text(graphics, this.field_22793, Theme.trim(this.field_22793, row.label, w - 16), x + 8, y + 8, -7497819, false);
            } else {
               boolean hover = insideContent && Theme.inside((double)mouseX, (double)mouseY, x, y, w, 22);
               graphics.method_25294(x, y, x + w, y + 24 - 2, hover ? -14340810 : -14933463);
               Draw.text(graphics, this.field_22793, row.label, x + 8, y + 7, -854793, false);
               if (row.type == 1) {
                  Theme.toggle(graphics, right - 20, y + 6, this.selected.enabled, hover);
               } else {
                  if (row.type == 2) {
                     Setting var21 = row.setting;
                     if (var21 instanceof Setting.BoolSetting) {
                        Setting.BoolSetting bool = (Setting.BoolSetting)var21;
                        Theme.toggle(graphics, right - 20, y + 6, bool.value, hover);
                        continue;
                     }
                  }

                  if (row.type == 2) {
                     Setting var24 = row.setting;
                     if (var24 instanceof Setting.NumberSetting) {
                        Setting.NumberSetting number = (Setting.NumberSetting)var24;
                        Theme.slider(graphics, this.sliderX(), y + 7, this.sliderWidth(), number.progress(), hover || this.draggingNumber == number);
                        String value = number.display();
                        Draw.text(graphics, this.field_22793, value, right - this.field_22793.method_1727(value), y + 7, -854793, false);
                        continue;
                     }
                  }

                  if (row.type == 2) {
                     Setting mapping = row.setting;
                     if (mapping instanceof Setting.ColorSetting) {
                        Setting.ColorSetting color = (Setting.ColorSetting)mapping;
                        Theme.panel(graphics, right - 46, y + 4, 30, 14, -16777216, -13880515);
                        graphics.method_25294(right - 45, y + 5, right - 17, y + 17, color.argb());
                        Draw.text(graphics, this.field_22793, "...", right - 10, y + 7, -7497819, false);
                        continue;
                     }
                  }

                  if (row.type == 2) {
                     Setting value = row.setting;
                     if (value instanceof Setting.TextSetting) {
                        Setting.TextSetting text = (Setting.TextSetting)value;
                        if (this.textBox == null || this.textBox.method_46427() != y + 4) {
                           Theme.panel(graphics, right - 160, y + 4, 160, 14, -15723496, -13880515);
                           String shown = text.value.isEmpty() ? text.hint : text.value;
                           Draw.text(graphics, this.field_22793, Theme.trim(this.field_22793, shown, 152), right - 156, y + 7, text.value.isEmpty() ? -7497819 : -854793, false);
                        }
                        continue;
                     }
                  }

                  if (row.type == 2) {
                     Setting buttonHover = row.setting;
                     if (buttonHover instanceof Setting.KeySetting) {
                        Setting.KeySetting key = (Setting.KeySetting)buttonHover;
                        class_304 mapping = (class_304)key.mapping.get();
                        String label = this.listening == key ? "> Press a key <" : (mapping == null ? "-" : mapping.method_16007().getString());
                        boolean buttonHover = hover && Theme.inside((double)mouseX, (double)mouseY, right - 130, y + 3, 130, 16);
                        Theme.button(graphics, this.field_22793, right - 130, y + 3, 130, 16, label, buttonHover || this.listening == key);
                        continue;
                     }
                  }

                  if (row.type >= 5) {
                     Setting progress = row.setting;
                     if (progress instanceof Setting.ColorSetting) {
                        Setting.ColorSetting color = (Setting.ColorSetting)progress;
                        float value = channel(color, row.type);
                        Theme.slider(graphics, this.sliderX(), y + 7, this.sliderWidth(), (double)value, hover || this.draggingColor == color && this.draggingChannel == row.type);
                        int var10000 = Math.round(value * (float)(row.type == 5 ? 360 : 100));
                        String text = var10000 + (row.type == 5 ? "°" : "%");
                        Draw.text(graphics, this.field_22793, text, right - this.field_22793.method_1727(text), y + 7, -854793, false);
                        continue;
                     }
                  }

                  if (row.type == 2) {
                     Setting buttonHover = row.setting;
                     if (buttonHover instanceof Setting.ModeSetting) {
                        Setting.ModeSetting mode = (Setting.ModeSetting)buttonHover;
                        boolean buttonHover = hover && Theme.inside((double)mouseX, (double)mouseY, right - 130, y + 3, 130, 16);
                        Theme.button(graphics, this.field_22793, right - 130, y + 3, 130, 16, "< " + mode.current() + " >", buttonHover);
                        continue;
                     }
                  }

                  if (row.type == 3) {
                     Module var30 = this.selected;
                     if (var30 instanceof HudModule) {
                        HudModule hud = (HudModule)var30;
                        double progress = (hud.scale - (double)0.5F) / (double)2.5F;
                        Theme.slider(graphics, this.sliderX(), y + 7, this.sliderWidth(), progress, hover || this.draggingScale);
                        String value = Math.round(hud.scale * (double)100.0F) + "%";
                        Draw.text(graphics, this.field_22793, value, right - this.field_22793.method_1727(value), y + 7, -854793, false);
                        continue;
                     }
                  }

                  if (row.type == 4) {
                     boolean buttonHover = hover && Theme.inside((double)mouseX, (double)mouseY, right - 100, y + 3, 100, 16);
                     Theme.button(graphics, this.field_22793, right - 100, y + 3, 100, 16, "Reset", buttonHover);
                  }
               }
            }
         }
      }

   }

   public void applySlider(double mouseX) {
      double progress = class_3532.method_15350((mouseX - (double)this.sliderX()) / (double)this.sliderWidth(), (double)0.0F, (double)1.0F);
      if (this.draggingColor != null) {
         setChannel(this.draggingColor, this.draggingChannel, (float)progress);
      } else if (this.draggingNumber != null) {
         this.draggingNumber.set(this.draggingNumber.min + progress * (this.draggingNumber.max - this.draggingNumber.min));
      } else if (this.draggingScale) {
         Module var6 = this.selected;
         if (var6 instanceof HudModule) {
            HudModule hud = (HudModule)var6;
            int screenWidth = this.field_22787.method_22683().method_4486();
            int screenHeight = this.field_22787.method_22683().method_4502();
            int left = hud.left(screenWidth, true);
            int top = hud.top(screenHeight, true);
            double scale = (double)0.5F + progress * (double)2.5F;
            hud.scale = (double)Math.round(scale * (double)20.0F) / (double)20.0F;
            hud.moveTo(left, top, screenWidth, screenHeight, true);
         }
      }

   }

   public void openEditor() {
      Config.save();
      this.field_22787.method_29970((class_437)(this.parent instanceof EditorScreen ? this.parent : new EditorScreen()));
   }

   public boolean method_25402(class_11909 event, boolean doubleClick) {
      double mouseX = event.comp_4798();
      double mouseY = event.comp_4799();
      if (this.listening != null) {
         this.bind(class_307.field_1672.method_1447(event.method_74245()));
         return true;
      } else {
         if (this.textBox != null) {
            if (this.textBox.method_25405(mouseX, mouseY)) {
               return super.method_25402(event, doubleClick);
            }

            this.closeText();
         }

         if (this.picker != null) {
            if (!this.picker.closeClicked(mouseX, mouseY) && this.picker.inside(mouseX, mouseY)) {
               if (this.picker.press(mouseX, mouseY)) {
                  return true;
               } else {
                  super.method_25402(event, doubleClick);
                  return true;
               }
            } else {
               Sounds.click();
               this.closePicker();
               return true;
            }
         } else {
            int x = this.panelX();
            int y = this.panelY();
            int w = this.panelWidth();
            if (Theme.inside(mouseX, mouseY, x + w - 70, y + 4, 64, 16)) {
               Sounds.click();
               this.openEditor();
               return true;
            } else if (this.selected != null && Theme.inside(mouseX, mouseY, x + 4, y + 4, 44, 16)) {
               Sounds.click();
               this.selected = null;
               this.scroll = (double)0.0F;
               return true;
            } else if (!Theme.inside(mouseX, mouseY, this.contentX(), this.contentY(), this.contentWidth(), this.contentHeight())) {
               return super.method_25402(event, doubleClick);
            } else {
               return this.selected == null ? this.clickModules(mouseX, mouseY, event.method_74245()) : this.clickSettings(mouseX, mouseY, event.method_74245());
            }
         }
      }
   }

   public boolean clickModules(double mouseX, double mouseY, int button) {
      int cardWidth = this.cardWidth();
      List<Module> shown = this.filtered();

      for(int i = 0; i < shown.size(); ++i) {
         int x = this.cardX(i);
         int y = this.cardY(i);
         if (Theme.inside(mouseX, mouseY, x, y, cardWidth, 48)) {
            Module module = (Module)shown.get(i);
            int toggleX = x + cardWidth - 28;
            int toggleY = y + 7;
            if (module.menu) {
               Sounds.click();
               if (module == Modules.SETTING_TWEAKS) {
                  this.field_22787.method_29970(new SettingTweaksScreen(this));
               }

               if (module == Modules.BIND_COMMANDS) {
                  this.field_22787.method_29970(new BindCommandsScreen(this));
               }

               return true;
            }

            if (button == 0 && Theme.inside(mouseX, mouseY, toggleX - 2, toggleY - 2, 24, 14)) {
               module.enabled = !module.enabled;
               Sounds.toggle(module.enabled);
               return true;
            }

            if (button == 0 || button == 1) {
               Sounds.click();
               this.selected = module;
               this.scroll = (double)0.0F;
               return true;
            }
         }
      }

      return false;
   }

   public boolean clickSettings(double mouseX, double mouseY, int button) {
      List<Row> rows = this.rows();
      int x = this.contentX();
      int w = this.contentWidth();
      int right = this.controlRight();

      for(int i = 0; i < rows.size(); ++i) {
         Row row = (Row)rows.get(i);
         int y = this.rowY(i);
         if (row.type != 0 && Theme.inside(mouseX, mouseY, x, y, w, 22)) {
            if (row.type == 1) {
               this.selected.enabled = !this.selected.enabled;
               Sounds.toggle(this.selected.enabled);
               return true;
            }

            if (row.type == 2) {
               Setting var14 = row.setting;
               if (var14 instanceof Setting.BoolSetting) {
                  Setting.BoolSetting bool = (Setting.BoolSetting)var14;
                  bool.value = !bool.value;
                  Sounds.toggle(bool.value);
                  return true;
               }
            }

            if (row.type == 2) {
               Setting var22 = row.setting;
               if (var22 instanceof Setting.NumberSetting) {
                  Setting.NumberSetting number = (Setting.NumberSetting)var22;
                  if (Theme.inside(mouseX, mouseY, this.sliderX() - 4, y, this.sliderWidth() + 8, 24)) {
                     this.draggingNumber = number;
                     this.applySlider(mouseX);
                  }

                  return true;
               }
            }

            if (row.type == 2) {
               Setting var23 = row.setting;
               if (var23 instanceof Setting.ColorSetting) {
                  Setting.ColorSetting color = (Setting.ColorSetting)var23;
                  Sounds.click();
                  this.openPicker(color);
                  return true;
               }
            }

            if (row.type == 2) {
               Setting var24 = row.setting;
               if (var24 instanceof Setting.KeySetting) {
                  Setting.KeySetting key = (Setting.KeySetting)var24;
                  Sounds.click();
                  this.listening = key;
                  return true;
               }
            }

            if (row.type == 2) {
               Setting var25 = row.setting;
               if (var25 instanceof Setting.TextSetting) {
                  Setting.TextSetting text = (Setting.TextSetting)var25;
                  this.openText(text, right - 160, y + 4);
                  return true;
               }
            }

            if (row.type >= 5) {
               Setting var26 = row.setting;
               if (var26 instanceof Setting.ColorSetting) {
                  Setting.ColorSetting color = (Setting.ColorSetting)var26;
                  if (Theme.inside(mouseX, mouseY, this.sliderX() - 4, y, this.sliderWidth() + 8, 24)) {
                     this.draggingColor = color;
                     this.draggingChannel = row.type;
                     this.applySlider(mouseX);
                  }

                  return true;
               }
            }

            if (row.type == 2) {
               Setting var27 = row.setting;
               if (var27 instanceof Setting.ModeSetting) {
                  Setting.ModeSetting mode = (Setting.ModeSetting)var27;
                  mode.cycle(button == 1 ? -1 : 1);
                  Sounds.click();
                  return true;
               }
            }

            if (row.type == 3) {
               if (Theme.inside(mouseX, mouseY, this.sliderX() - 4, y, this.sliderWidth() + 8, 24)) {
                  this.draggingScale = true;
                  this.applySlider(mouseX);
               }

               return true;
            }

            if (row.type == 4) {
               Module var28 = this.selected;
               if (var28 instanceof HudModule) {
                  HudModule hud = (HudModule)var28;
                  if (Theme.inside(mouseX, mouseY, right - 100, y + 3, 100, 16)) {
                     hud.resetPosition();
                     Sounds.click();
                     return true;
                  }
               }
            }

            return true;
         }
      }

      return false;
   }

   public boolean method_25403(class_11909 event, double dragX, double dragY) {
      if (this.picker != null) {
         if (this.picker.dragging != 0) {
            this.picker.drag(event.comp_4798(), event.comp_4799());
            return true;
         } else {
            return super.method_25403(event, dragX, dragY);
         }
      } else if (this.draggingNumber == null && !this.draggingScale && this.draggingColor == null) {
         return super.method_25403(event, dragX, dragY);
      } else {
         this.applySlider(event.comp_4798());
         return true;
      }
   }

   public boolean method_25406(class_11909 event) {
      if (this.picker != null && this.picker.dragging != 0) {
         this.picker.dragging = 0;
         Sounds.tick();
         return true;
      } else if (this.draggingNumber == null && !this.draggingScale && this.draggingColor == null) {
         return super.method_25406(event);
      } else {
         this.draggingNumber = null;
         this.draggingScale = false;
         this.draggingColor = null;
         Sounds.tick();
         return true;
      }
   }

   public boolean method_25401(double mouseX, double mouseY, double scrollX, double scrollY) {
      if (this.picker != null) {
         return true;
      } else {
         this.closeText();
         this.scroll = class_3532.method_15350(this.scroll - scrollY * (double)20.0F, (double)0.0F, this.maxScroll());
         return true;
      }
   }

   public boolean method_25404(class_11908 event) {
      if (this.listening != null) {
         this.bind(event.method_74231() ? class_3675.field_16237 : class_3675.method_15985(event));
         return true;
      } else if (this.picker != null) {
         if (event.method_74231()) {
            this.closePicker();
            return true;
         } else {
            return super.method_25404(event);
         }
      } else if (this.textBox != null) {
         if (!event.method_74231() && event.comp_4795() != 257) {
            return super.method_25404(event);
         } else {
            this.closeText();
            return true;
         }
      } else if (event.method_74231() && this.selected != null) {
         this.selected = null;
         this.scroll = (double)0.0F;
         return true;
      } else if (this.search != null && this.search.method_25370() && !event.method_74231()) {
         return super.method_25404(event);
      } else if (SMPEssentials.openKey.method_1417(event)) {
         Config.save();
         Compat.closeScreen();
         return true;
      } else {
         return super.method_25404(event);
      }
   }

   public void bind(class_3675.class_306 key) {
      class_304 mapping = (class_304)this.listening.mapping.get();
      this.listening = null;
      if (mapping != null) {
         mapping.method_1422(key);
         class_304.method_1426();
         this.field_22787.field_1690.method_1640();
         Sounds.click();
      }
   }

   public void method_25410(int width, int height) {
      this.closePicker();
      super.method_25410(width, height);
      this.scroll = class_3532.method_15350(this.scroll, (double)0.0F, this.maxScroll());
   }

   public void method_25419() {
      Config.save();
      this.field_22787.method_29970(this.parent);
   }

   public static class Row {
      public final int type;
      public final Setting setting;
      public final String label;

      public Row(int type, Setting setting, String label) {
         this.type = type;
         this.setting = setting;
         this.label = label;
      }
   }
}
