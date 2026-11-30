package net.tgclient.hud.gui.components;

import java.util.Objects;
import java.util.function.BooleanSupplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.gui.TgClientFonts;
import net.tgclient.hud.input.ValueEditor;
import net.tgclient.hud.layout.SettingsText;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_310;
import net.minecraft.class_332;

@Environment(EnvType.CLIENT)
public abstract class UIComponent {
   protected ValueEditor valueEditor;
   protected static final int CONTENT_INSET = 12;
   protected int x;
   protected int y;
   protected int width;
   protected int height;
   protected boolean visible = true;
   protected boolean hovered = false;
   protected int popupTop;
   protected int popupBottom = Integer.MAX_VALUE;
   protected BooleanSupplier visibilityCheck = () -> true;

   public UIComponent(int x, int y, int width, int height) {
      this.x = x;
      this.y = y;
      this.width = width;
      this.height = height;
   }

   public abstract void render(class_332 var1, int var2, int var3, float var4);

   public boolean mouseClicked(class_11909 event, boolean bl) {
      return this.isHovered(event.comp_4798(), event.comp_4799());
   }

   public boolean mouseReleased(class_11909 event) {
      return false;
   }

   public boolean mouseDragged(class_11909 event, double deltaX, double deltaY) {
      return false;
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double horizAmount, double vertAmount) {
      return false;
   }

   public boolean keyPressed(class_11908 event) {
      return this.valueEditor != null && this.valueEditor.key(event.comp_4795(), (event.comp_4797() & 10) != 0, () -> class_310.method_1551().field_1774.method_1460(), (value) -> class_310.method_1551().field_1774.method_1455(value));
   }

   public boolean charTyped(class_11905 event) {
      return this.valueEditor != null && this.valueEditor.character(event.comp_4793());
   }

   protected boolean isHovered(double mouseX, double mouseY) {
      return mouseX >= (double)this.x && mouseX <= (double)(this.x + this.width) && mouseY >= (double)this.y && mouseY <= (double)(this.y + this.height);
   }

   protected void drawUiText(class_332 graphics, class_310 mc, String text, int textX, int textY, int color) {
      float scale = TgClientFonts.bodyScale();
      graphics.method_51448().pushMatrix();
      graphics.method_51448().translate((float)textX, (float)textY);
      graphics.method_51448().scale(scale, scale);
      graphics.method_51448().translate((float)(-textX), (float)(-textY));
      graphics.method_51439(mc.field_1772, TgClientFonts.body(text), textX, textY, color, false);
      graphics.method_51448().popMatrix();
   }

   protected int uiTextWidth(class_310 mc, String text) {
      return Math.round((float)mc.field_1772.method_27525(TgClientFonts.body(text)) * TgClientFonts.bodyScale());
   }

   protected int centeredTextY(class_310 mc, int boxY, int boxHeight) {
      Objects.requireNonNull(mc.field_1772);
      int lineHeight = Math.round(9.0F * TgClientFonts.bodyScale());
      return boxY + (boxHeight - lineHeight) / 2 + 1;
   }

   public void setPopupBounds(int top, int bottom) {
      this.popupTop = top;
      this.popupBottom = bottom;
   }

   protected int popupY(int popupHeight) {
      return Math.max(this.popupTop + 4, Math.min(this.y + this.height + 4, this.popupBottom - popupHeight - 4));
   }

   public void closeOverlay() {
      if (this.valueEditor != null) {
         this.valueEditor.commit();
      }

   }

   protected String fitText(class_310 mc, String text, int maxWidth) {
      return SettingsText.fit(text, maxWidth, (value) -> this.uiTextWidth(mc, value));
   }

   public int getX() {
      return this.x;
   }

   public int getY() {
      return this.y;
   }

   public int getWidth() {
      return this.width;
   }

   public int getHeight() {
      return this.height;
   }

   public boolean isVisible() {
      return this.visible && this.visibilityCheck.getAsBoolean();
   }

   public void setX(int x) {
      this.x = x;
   }

   public void setY(int y) {
      this.y = y;
   }

   public void setPosition(int x, int y) {
      this.x = x;
      this.y = y;
   }

   public void setVisible(boolean visible) {
      this.visible = visible;
   }

   public void setVisibilityCheck(BooleanSupplier check) {
      this.visibilityCheck = check;
   }
}
