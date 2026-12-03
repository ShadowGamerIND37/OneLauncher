package pl.smpessentials.gui;

import java.util.List;
import net.minecraft.class_1799;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_332;
import net.minecraft.class_437;

public class KitViewScreen extends class_437 {
   public static final class_2960 BACKGROUND = class_2960.method_60656("textures/gui/container/inventory.png");
   public final String name;
   public final List<class_1799> stacks;

   public KitViewScreen(String name, List<class_1799> stacks) {
      super(class_2561.method_43470("Kit: " + name));
      this.name = name;
      this.stacks = stacks;
   }

   public int left() {
      return (this.field_22789 - 176) / 2;
   }

   public int top() {
      return (this.field_22790 - 166) / 2;
   }

   public int[] position(int index) {
      int x = this.left();
      int y = this.top();
      if (index < 9) {
         return new int[]{x + 8 + index * 18, y + 142};
      } else if (index < 36) {
         return new int[]{x + 8 + (index - 9) % 9 * 18, y + 84 + (index - 9) / 9 * 18};
      } else {
         return index < 40 ? new int[]{x + 8, y + 8 + (index - 36) * 18} : new int[]{x + 77, y + 62};
      }
   }

   public boolean method_25421() {
      return false;
   }

   public void method_25420(class_332 graphics, int mouseX, int mouseY, float partialTick) {
      graphics.method_25294(0, 0, this.field_22789, this.field_22790, -1879048192);
      Draw.blit(graphics, BACKGROUND, this.left(), this.top(), 0.0F, 0.0F, 176, 166, 256, 256, -1);
      graphics.method_25294(this.left() + 26, this.top() + 8, this.left() + 75, this.top() + 78, -16777216);
      graphics.method_25294(this.left() + 97, this.top() + 17, this.left() + 170, this.top() + 70, -3750202);
   }

   public void method_25394(class_332 graphics, int mouseX, int mouseY, float partialTick) {
      super.method_25394(graphics, mouseX, mouseY, partialTick);
      Draw.text(graphics, this.field_22793, this.name, this.left() + 99, this.top() + 8, -12566464, false);
      Draw.text(graphics, this.field_22793, "Kit preview", this.left() + 99, this.top() + 20, -10461088, false);
      class_1799 hovered = class_1799.field_8037;

      for(int i = 0; i < this.stacks.size(); ++i) {
         class_1799 stack = (class_1799)this.stacks.get(i);
         int[] pos = this.position(i);
         if (mouseX >= pos[0] && mouseX < pos[0] + 16 && mouseY >= pos[1] && mouseY < pos[1] + 16) {
            graphics.method_25294(pos[0], pos[1], pos[0] + 16, pos[1] + 16, -2130706433);
            hovered = stack;
         }

         if (!stack.method_7960()) {
            Draw.realItem(graphics, stack, pos[0], pos[1]);
            Draw.decorations(graphics, this.field_22793, stack, pos[0], pos[1]);
         }
      }

      if (!hovered.method_7960()) {
         graphics.method_51446(this.field_22793, hovered, mouseX, mouseY);
      }

   }
}
