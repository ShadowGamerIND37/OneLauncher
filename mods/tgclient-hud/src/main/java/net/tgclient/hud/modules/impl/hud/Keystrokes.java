package net.tgclient.hud.modules.impl.hud;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.gui.TgClientUI;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.modules.settings.BooleanSetting;
import net.tgclient.hud.modules.settings.ColorSetting;
import net.tgclient.hud.modules.settings.NumberSetting;
import net.minecraft.class_304;
import net.minecraft.class_332;
import org.lwjgl.glfw.GLFW;

@Environment(EnvType.CLIENT)
public class Keystrokes extends Module {
   private final NumberSetting keySize = (NumberSetting)this.register(new NumberSetting("key_size", "Size of each key", (double)22.0F, (double)16.0F, (double)40.0F, (double)2.0F));
   private final NumberSetting spacing = (NumberSetting)this.register(new NumberSetting("spacing", "Gap between keys", (double)2.0F, (double)0.0F, (double)10.0F, (double)1.0F));
   private final BooleanSetting showMouse = (BooleanSetting)this.register(new BooleanSetting("show_mouse", "Show mouse buttons", true));
   private final BooleanSetting showSpace = (BooleanSetting)this.register(new BooleanSetting("show_space", "Show spacebar", true));
   private final ColorSetting pressedColor = (ColorSetting)this.register(new ColorSetting("pressed_color", "Pressed key background color", -11633665));

   public Keystrokes() {
      super("Keystrokes", "Shows pressed keys visually", Category.HUD);
   }

   public void onRender(class_332 graphics, float tickDelta) {
      if (this.isHudPreview() || this.isInGame()) {
         int x = this.getHudX();
         int y = this.getHudY();
         float scale = this.getHudScale();
         graphics.method_51448().pushMatrix();
         graphics.method_51448().translate((float)x, (float)y);
         graphics.method_51448().scale(scale, scale);
         graphics.method_51448().translate((float)(-x), (float)(-y));
         int size = this.keySize.getIntValue();
         int gap = this.spacing.getIntValue();
         this.drawKey(graphics, x + size + gap, y, size, "W", mc.field_1690.field_1894);
         this.drawKey(graphics, x, y + size + gap, size, "A", mc.field_1690.field_1913);
         this.drawKey(graphics, x + size + gap, y + size + gap, size, "S", mc.field_1690.field_1881);
         this.drawKey(graphics, x + (size + gap) * 2, y + size + gap, size, "D", mc.field_1690.field_1849);
         int currentY = y + (size + gap) * 2;
         if ((Boolean)this.showMouse.getValue()) {
            int mouseWidth = (size * 3 + gap * 2 - gap) / 2;
            long windowHandle = mc.method_22683().method_4490();
            boolean lmb = GLFW.glfwGetMouseButton(windowHandle, 0) == 1;
            boolean rmb = GLFW.glfwGetMouseButton(windowHandle, 1) == 1;
            this.drawKeyRect(graphics, x, currentY, mouseWidth, size, "LMB", lmb);
            this.drawKeyRect(graphics, x + mouseWidth + gap, currentY, mouseWidth, size, "RMB", rmb);
            currentY += size + gap;
         }

         if ((Boolean)this.showSpace.getValue()) {
            int spaceWidth = size * 3 + gap * 2;
            this.drawKeyRect(graphics, x, currentY, spaceWidth, size / 2, "—", mc.field_1690.field_1903.method_1434());
         }

         graphics.method_51448().popMatrix();
      }
   }

   private void drawKey(class_332 graphics, int x, int y, int size, String text, class_304 key) {
      boolean pressed = this.isHudPreview() ? "W".equals(text) : key.method_1434();
      if (pressed) {
         TgClientUI.hudPanelColored(graphics, x, y, size, size, this.pressedColor.getRGB());
      } else {
         this.drawHudPanel(graphics, x, y, size, size);
      }

      int textX = x + (size - mc.field_1772.method_1727(text)) / 2;
      int textY = y + (size - 8) / 2;
      graphics.method_51433(mc.field_1772, text, textX, textY, this.getHudAppearance().textColor(), this.getHudAppearance().shadow());
   }

   private void drawKeyRect(class_332 graphics, int x, int y, int width, int height, String text, boolean pressed) {
      if (this.isHudPreview()) {
         pressed = "W".equals(text);
      }

      if (pressed) {
         TgClientUI.hudPanelColored(graphics, x, y, width, height, this.pressedColor.getRGB());
      } else {
         this.drawHudPanel(graphics, x, y, width, height);
      }

      int textX = x + (width - mc.field_1772.method_1727(text)) / 2;
      int textY = y + (height - 8) / 2;
      graphics.method_51433(mc.field_1772, text, textX, textY, this.getHudAppearance().textColor(), this.getHudAppearance().shadow());
   }

   public int getHudWidth() {
      int size = this.keySize.getIntValue();
      int gap = this.spacing.getIntValue();
      return size * 3 + gap * 2;
   }

   public int getHudHeight() {
      int size = this.keySize.getIntValue();
      int gap = this.spacing.getIntValue();
      int height = (size + gap) * 2;
      if ((Boolean)this.showMouse.getValue()) {
         height += size + gap;
      }

      if ((Boolean)this.showSpace.getValue()) {
         height += size / 2;
      } else {
         height -= gap;
      }

      return height;
   }
}
