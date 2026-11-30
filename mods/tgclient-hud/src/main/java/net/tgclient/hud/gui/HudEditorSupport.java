package net.tgclient.hud.gui;

import java.util.List;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.TgClientHUDClient;
import net.tgclient.hud.layout.HudEditorHelp;
import net.tgclient.hud.layout.HudEditorInteraction;
import net.tgclient.hud.layout.HudPosition;
import net.tgclient.hud.layout.MenuIconButton;
import net.tgclient.hud.modules.Module;
import net.minecraft.class_310;
import net.minecraft.class_332;

@Environment(EnvType.CLIENT)
public final class HudEditorSupport {
   public final HudEditorInteraction input;

   public HudEditorSupport(Supplier<List<Module>> modules) {
      this.input = new HudEditorInteraction(modules, () -> TgClientHUDClient.getInstance().getModuleManager().saveConfig());
   }

   public void layout() {
      this.input.layout(DisplaySpace.width(), DisplaySpace.height());
   }

   public boolean selected(Module module) {
      return this.input.selection.contains(module);
   }

   public HudPosition primary() {
      return this.input.selection.first();
   }

   public boolean key(int key, int modifiers) {
      HudEditorInteraction.Key var10000;
      switch (key) {
         case 32 -> var10000 = HudEditorInteraction.Key.SPACE;
         case 258 -> var10000 = HudEditorInteraction.Key.TAB;
         case 262 -> var10000 = HudEditorInteraction.Key.RIGHT;
         case 263 -> var10000 = HudEditorInteraction.Key.LEFT;
         case 264 -> var10000 = HudEditorInteraction.Key.DOWN;
         case 265 -> var10000 = HudEditorInteraction.Key.UP;
         default -> var10000 = HudEditorInteraction.Key.OTHER;
      }

      HudEditorInteraction.Key action = var10000;
      return this.input.key(action, (modifiers & 2) != 0, (modifiers & 1) != 0);
   }

   public void render(final class_332 graphics, int mouseX, int mouseY) {
      this.layout();
      if (this.input.selection.isSelecting() && this.input.selection.wasDragged()) {
         int[] rect = this.input.selection.rectangle();
         graphics.method_25294(rect[0], rect[1], rect[0] + rect[2], rect[1] + rect[3], 820611614);
         TgClientUI.outline(graphics, rect[0], rect[1], rect[2], rect[3], -11633665);
      }

      this.input.help.render(new HudEditorHelp.Canvas() {
         public void button(int x, int y, int size, boolean hovered, boolean pressed) {
            MenuIconButton.draw((rx, ry, w, h, c) -> TgClientUI.rect(graphics, rx, ry, w, h, c), x, y, size, hovered, pressed);
            float scale = 1.65F;
            this.text("?", Math.round((float)x + ((float)size - (float)class_310.method_1551().field_1772.method_1727("?") * scale) / 2.0F), Math.round((float)y + ((float)size - 7.0F * scale) / 2.0F - scale), scale, MenuIconButton.iconColor(hovered));
         }

         public void box(int x, int y, int width, int height, int radius, int color) {
            TgClientUI.roundedRect(graphics, x, y, width, height, radius, color);
         }

         public void text(String value, int x, int y, float scale, int color) {
            graphics.method_51448().pushMatrix();
            graphics.method_51448().translate((float)x, (float)y);
            graphics.method_51448().scale(scale, scale);
            graphics.method_51433(class_310.method_1551().field_1772, value, 0, 0, color, false);
            graphics.method_51448().popMatrix();
         }
      }, (double)mouseX, (double)mouseY);
   }
}
