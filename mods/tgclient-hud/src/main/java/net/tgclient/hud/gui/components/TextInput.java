package net.tgclient.hud.gui.components;

import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.gui.TgClientUI;
import net.tgclient.hud.render.Theme;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_310;
import net.minecraft.class_332;

@Environment(EnvType.CLIENT)
public class TextInput extends UIComponent {
   private static final int MAX_LENGTH = 160;
   private final String label;
   private final Consumer<String> onChange;
   private String value;
   private boolean focused;

   public TextInput(int x, int y, int width, int height, String label, String value, Consumer<String> onChange) {
      super(x, y, width, height);
      this.label = label;
      this.value = value == null ? "" : value;
      this.onChange = onChange;
   }

   public void render(class_332 graphics, int mouseX, int mouseY, float delta) {
      this.hovered = this.isHovered((double)mouseX, (double)mouseY);
      class_310 mc = class_310.method_1551();
      String displayLabel = this.fitText(mc, Theme.formatSettingName(this.label), this.width / 2 - 24);
      this.drawUiText(graphics, mc, displayLabel, this.x + 12, this.centeredTextY(mc, this.y, this.height), !this.hovered && !this.focused ? -7303024 : -723724);
      int inputWidth = Math.min(260, this.width / 2);
      int inputX = this.x + this.width - inputWidth - 12;
      int inputY = this.y + 2;
      int inputHeight = this.height - 4;
      TgClientUI.squareRect(graphics, inputX, inputY, inputWidth, inputHeight, 4, this.focused ? -265935322 : -434760170);
      TgClientUI.outline(graphics, inputX, inputY, inputWidth, inputHeight, this.focused ? -11633665 : -13421773);
      String visibleValue = this.fitFromEnd(mc, this.value, inputWidth - 18);
      if (this.focused && System.currentTimeMillis() / 500L % 2L == 0L) {
         visibleValue = visibleValue + "|";
      }

      this.drawUiText(graphics, mc, visibleValue, inputX + 8, this.centeredTextY(mc, inputY, inputHeight), this.value.isEmpty() && !this.focused ? -9934744 : -723724);
   }

   public boolean mouseClicked(class_11909 event, boolean bl) {
      this.focused = event.method_74245() == 0 && this.isHovered(event.comp_4798(), event.comp_4799());
      return this.focused;
   }

   public boolean keyPressed(class_11908 event) {
      if (!this.focused) {
         return false;
      } else if (event.comp_4795() != 256 && event.comp_4795() != 257 && event.comp_4795() != 335) {
         if (event.comp_4795() == 259) {
            if (!this.value.isEmpty()) {
               this.value = this.value.substring(0, this.value.length() - 1);
               this.notifyChange();
            }

            return true;
         } else {
            return true;
         }
      } else {
         this.focused = false;
         return true;
      }
   }

   public boolean charTyped(class_11905 event) {
      if (!this.focused) {
         return false;
      } else {
         int codepoint = event.comp_4793();
         if (codepoint >= 32 && !Character.isISOControl(codepoint) && this.value.length() < 160) {
            String var10001 = this.value;
            this.value = var10001 + Character.toString(codepoint);
            this.notifyChange();
         }

         return true;
      }
   }

   private String fitFromEnd(class_310 mc, String text, int maxWidth) {
      String result;
      for(result = text; !result.isEmpty() && this.uiTextWidth(mc, result) > maxWidth; result = result.substring(1)) {
      }

      return result;
   }

   private void notifyChange() {
      if (this.onChange != null) {
         this.onChange.accept(this.value);
      }

   }

   public boolean isFocused() {
      return this.focused;
   }

   public void closeOverlay() {
      this.focused = false;
   }
}
