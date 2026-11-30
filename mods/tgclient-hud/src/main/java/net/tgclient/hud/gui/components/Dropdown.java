package net.tgclient.hud.gui.components;

import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.gui.TgClientUI;
import net.tgclient.hud.render.AnimationUtils;
import net.tgclient.hud.render.Theme;
import net.minecraft.class_11909;
import net.minecraft.class_310;
import net.minecraft.class_332;

@Environment(EnvType.CLIENT)
public class Dropdown extends UIComponent {
   private final String label;
   private final String[] options;
   private int selectedIndex;
   private final Consumer<String> onChange;
   private boolean expanded = false;
   private int firstVisible;
   private float hoverProgress;
   private float expandProgress;
   private int hoveredOption = -1;
   private long lastUpdate = System.currentTimeMillis();

   public Dropdown(int x, int y, int width, int height, String label, String[] options, String selected, Consumer<String> onChange) {
      super(x, y, width, height);
      this.label = label;
      this.options = options;
      this.onChange = onChange;

      for(int i = 0; i < options.length; ++i) {
         if (options[i].equals(selected)) {
            this.selectedIndex = i;
            break;
         }
      }

   }

   public void render(class_332 graphics, int mouseX, int mouseY, float delta) {
      this.hovered = this.isHovered((double)mouseX, (double)mouseY);
      long now = System.currentTimeMillis();
      float dt = (float)(now - this.lastUpdate) / 1000.0F;
      this.lastUpdate = now;
      this.hoverProgress = AnimationUtils.smoothDelta(this.hoverProgress, this.hovered ? 1.0F : 0.0F, 0.4F, dt * 60.0F);
      this.expandProgress = AnimationUtils.smoothDelta(this.expandProgress, this.expanded ? 1.0F : 0.0F, 0.35F, dt * 60.0F);
      class_310 mc = class_310.method_1551();
      if (this.segmented()) {
         this.drawUiText(graphics, mc, this.fitText(mc, Theme.formatSettingName(this.label), this.width / 2 - 24), this.x + 12, this.centeredTextY(mc, this.y, this.height), -7303024);
         int segmentWidth = (this.width / 2 - 12) / this.options.length;

         for(int i = 0; i < this.options.length; ++i) {
            int sx = this.x + this.width / 2 + i * segmentWidth;
            boolean over = mouseX >= sx && mouseX < sx + segmentWidth && mouseY >= this.y && mouseY < this.y + this.height;
            TgClientUI.button(graphics, sx, this.y + 2, segmentWidth - 2, this.height - 4, i == this.selectedIndex, over);
            this.drawUiText(graphics, mc, this.options[i], sx + (segmentWidth - this.uiTextWidth(mc, this.options[i])) / 2, this.centeredTextY(mc, this.y, this.height), -723724);
         }

      } else {
         if (this.hoverProgress > 0.01F && !this.expanded) {
            int bgAlpha = (int)(15.0F * this.hoverProgress);
            TgClientUI.squareRect(graphics, this.x, this.y, this.width, this.height, 4, TgClientUI.withAlpha(-265935322, bgAlpha));
         }

         String displayLabel = this.fitText(mc, Theme.formatSettingName(this.label), this.width / 2 - 24);
         int labelColor = TgClientUI.blend(-7303024, -723724, this.hoverProgress);
         this.drawUiText(graphics, mc, displayLabel, this.x + 12, this.centeredTextY(mc, this.y, this.height), labelColor);
         int dropWidth = Math.min(this.width / 2, 180);
         int dropX = this.x + this.width - dropWidth - 12;
         int dropY = this.y + 2;
         int dropHeight = this.height - 4;
         TgClientUI.button(graphics, dropX, dropY, dropWidth, dropHeight, this.expanded, this.hovered);
         String selectedText = this.fitText(mc, this.options[this.selectedIndex], dropWidth - 30);
         int textX = dropX + (dropWidth - this.uiTextWidth(mc, selectedText)) / 2 - 6;
         this.drawUiText(graphics, mc, selectedText, textX, this.centeredTextY(mc, dropY, dropHeight), -723724);
         String arrow = this.expanded ? "▲" : "▼";
         this.drawUiText(graphics, mc, arrow, dropX + dropWidth - 14, this.centeredTextY(mc, dropY, dropHeight), -7303024);
         if (this.expandProgress > 0.01F) {
            int optionHeight = this.height;
            int totalOptionsHeight = this.visibleOptions() * optionHeight;
            int optionsY = this.popupY(totalOptionsHeight);
            TgClientUI.squareRect(graphics, dropX, optionsY, dropWidth, totalOptionsHeight, 4, -434760170);
            TgClientUI.outline(graphics, dropX, optionsY, dropWidth, totalOptionsHeight, -13421773);
            this.hoveredOption = -1;
            if (this.expandProgress > 0.9F) {
               for(int i = this.firstVisible; i < this.firstVisible + this.visibleOptions(); ++i) {
                  int optY = optionsY + (i - this.firstVisible) * optionHeight;
                  if (mouseX >= dropX && mouseX <= dropX + dropWidth && mouseY >= optY && mouseY < optY + optionHeight) {
                     this.hoveredOption = i;
                     break;
                  }
               }
            }

            for(int i = this.firstVisible; i < this.firstVisible + this.visibleOptions(); ++i) {
               int optY = optionsY + (i - this.firstVisible) * optionHeight;
               if (optY + optionHeight > optionsY && optY < optionsY + totalOptionsHeight) {
                  int optBgColor;
                  if (i == this.selectedIndex) {
                     optBgColor = TgClientUI.withAlpha(-11633665, 60);
                  } else if (i == this.hoveredOption) {
                     optBgColor = -265935322;
                  } else {
                     optBgColor = -434760170;
                  }

                  graphics.method_25294(dropX + 1, optY, dropX + dropWidth - 1, optY + optionHeight, optBgColor);
                  if (i == this.selectedIndex) {
                     this.drawUiText(graphics, mc, "✓", dropX + 6, this.centeredTextY(mc, optY, optionHeight), -11633665);
                  }

                  int optTextX = dropX + (i == this.selectedIndex ? 18 : 8);
                  int optTextColor = i == this.selectedIndex ? -11633665 : -723724;
                  this.drawUiText(graphics, mc, this.fitText(mc, this.options[i], dropWidth - 28), optTextX, this.centeredTextY(mc, optY, optionHeight), optTextColor);
               }
            }
         }

      }
   }

   public boolean mouseClicked(class_11909 event, boolean bl) {
      if (event.method_74245() != 0) {
         return false;
      } else {
         double mouseX = event.comp_4798();
         double mouseY = event.comp_4799();
         if (this.segmented()) {
            int segmentWidth = (this.width / 2 - 12) / this.options.length;
            if (mouseX >= (double)(this.x + this.width / 2) && mouseX < (double)(this.x + this.width / 2 + segmentWidth * this.options.length) && mouseY >= (double)this.y && mouseY < (double)(this.y + this.height)) {
               this.selectedIndex = ((int)mouseX - (this.x + this.width / 2)) / segmentWidth;
               if (this.onChange != null) {
                  this.onChange.accept(this.options[this.selectedIndex]);
               }

               return true;
            } else {
               return false;
            }
         } else {
            int dropWidth = Math.min(this.width / 2, 180);
            int dropX = this.x + this.width - dropWidth - 12;
            if (this.expanded && this.expandProgress > 0.9F) {
               int optionHeight = this.height;
               int optionsY = this.popupY(this.visibleOptions() * optionHeight);

               for(int i = this.firstVisible; i < this.firstVisible + this.visibleOptions(); ++i) {
                  int optY = optionsY + (i - this.firstVisible) * optionHeight;
                  if (mouseX >= (double)dropX && mouseX <= (double)(dropX + dropWidth) && mouseY >= (double)optY && mouseY < (double)(optY + optionHeight)) {
                     this.selectedIndex = i;
                     if (this.onChange != null) {
                        this.onChange.accept(this.options[this.selectedIndex]);
                     }

                     this.expanded = false;
                     return true;
                  }
               }

               this.expanded = false;
               return true;
            } else if (mouseX >= (double)dropX && mouseX <= (double)(dropX + dropWidth) && mouseY >= (double)this.y && mouseY <= (double)(this.y + this.height)) {
               this.expanded = !this.expanded;
               this.firstVisible = Math.max(0, Math.min(this.selectedIndex, this.options.length - this.visibleOptions()));
               return true;
            } else {
               return false;
            }
         }
      }
   }

   public String getSelected() {
      return this.options[this.selectedIndex];
   }

   public boolean isExpanded() {
      return this.expanded;
   }

   private boolean segmented() {
      if (this.options.length >= 2 && this.options.length <= 3) {
         class_310 mc = class_310.method_1551();
         int segment = (this.width / 2 - 12) / this.options.length;

         for(String option : this.options) {
            if (this.uiTextWidth(mc, option) + 16 > segment) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private int visibleOptions() {
      return Math.min(this.options.length, Math.max(1, Math.min(8, (this.popupBottom - this.popupTop - 8) / this.height)));
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double horizAmount, double vertAmount) {
      if (!this.expanded) {
         return false;
      } else {
         this.firstVisible = Math.max(0, Math.min(this.options.length - this.visibleOptions(), this.firstVisible - (int)Math.signum(vertAmount)));
         return true;
      }
   }

   public void closeOverlay() {
      this.expanded = false;
      this.expandProgress = 0.0F;
   }

   public int getHeight() {
      return this.expanded && this.expandProgress > 0.5F ? this.height + this.options.length * this.height + 4 : this.height;
   }
}
