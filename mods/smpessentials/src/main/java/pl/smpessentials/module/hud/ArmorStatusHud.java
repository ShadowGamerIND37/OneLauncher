package pl.smpessentials.module.hud;

import java.awt.Color;
import net.minecraft.class_1304;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_746;
import pl.smpessentials.gui.Draw;
import pl.smpessentials.module.HudModule;
import pl.smpessentials.module.Setting;

public class ArmorStatusHud extends HudModule {
   public static final int ROW = 20;
   public static final int HOTBAR_HALF = 91;
   public static final int GAP = 4;
   public final Setting.BoolSetting unlocked = this.bool("unlocked", "Allow Moving", false);
   public final Setting.ModeSetting display = this.mode("display", "Durability", 0, new String[]{"Durability Left", "Percentage"});
   public final Setting.BoolSetting mainHand = this.bool("main_hand", "Main Hand", true);
   public final Setting.BoolSetting offHand = this.bool("off_hand", "Off Hand", true);
   public final Setting.BoolSetting shadow = this.bool("shadow", "Text Shadow", true);
   public final class_1799[] left = new class_1799[3];
   public final class_1799[] right = new class_1799[3];

   public ArmorStatusHud() {
      super("armor_status", "Armor Status", "Armor durability beside the hotbar like InventoryHUD+", false, 0, 0);
   }

   public boolean locked() {
      return !this.unlocked.value;
   }

   public void tick(class_310 minecraft) {
      class_746 player = minecraft.field_1724;
      if (player != null) {
         this.left[0] = this.mainHand.value ? player.method_6118(class_1304.field_6173) : class_1799.field_8037;
         this.left[1] = player.method_6118(class_1304.field_6169);
         this.left[2] = player.method_6118(class_1304.field_6174);
         this.right[0] = this.offHand.value ? player.method_6118(class_1304.field_6171) : class_1799.field_8037;
         this.right[1] = player.method_6118(class_1304.field_6172);
         this.right[2] = player.method_6118(class_1304.field_6166);
      }
   }

   public class_1799[] shownLeft(boolean editing) {
      return editing && this.empty() ? new class_1799[]{this.mainHand.value ? new class_1799(class_1802.field_8802) : class_1799.field_8037, new class_1799(class_1802.field_8743), new class_1799(class_1802.field_8058)} : this.left;
   }

   public class_1799[] shownRight(boolean editing) {
      return editing && this.empty() ? new class_1799[]{this.offHand.value ? new class_1799(class_1802.field_8288) : class_1799.field_8037, new class_1799(class_1802.field_8348), new class_1799(class_1802.field_8370)} : this.right;
   }

   public boolean empty() {
      for(int i = 0; i < 3; ++i) {
         if (this.left[i] != null && !this.left[i].method_7960() || this.right[i] != null && !this.right[i].method_7960()) {
            return false;
         }
      }

      return true;
   }

   public String label(class_1799 stack) {
      if (stack != null && !stack.method_7960()) {
         if (!stack.method_7963()) {
            return stack.method_7947() > 1 ? Integer.toString(stack.method_7947()) : "";
         } else {
            int max = stack.method_7936();
            int remaining = max - stack.method_7919();
            return this.display.index == 1 ? Math.round((float)remaining * 100.0F / (float)max) + "%" : Integer.toString(remaining);
         }
      } else {
         return "";
      }
   }

   public static int color(class_1799 stack) {
      if (!stack.method_7963()) {
         return -1;
      } else {
         float fraction = 1.0F - (float)stack.method_7919() / (float)stack.method_7936();
         return -16777216 | Color.HSBtoRGB(Math.max(0.0F, fraction) / 3.0F, 0.75F, 1.0F) & 16777215;
      }
   }

   public int sideWidth(class_1799[] stacks) {
      class_327 font = class_310.method_1551().field_1772;
      int widest = 0;

      for(class_1799 stack : stacks) {
         widest = Math.max(widest, font.method_1727(this.label(stack)));
      }

      return 18 + Math.max(widest, font.method_1727("100%"));
   }

   public int width(boolean editing) {
      return this.sideWidth(this.shownLeft(editing)) + 4 + 182 + 4 + this.sideWidth(this.shownRight(editing));
   }

   public int height(boolean editing) {
      return 60;
   }

   public int defaultLeft(int screenWidth, int scaledWidth) {
      return screenWidth / 2 - 91 - 4 - (int)Math.ceil((double)this.sideWidth(this.shownLeft(false)) * this.scale);
   }

   public int defaultTop(int screenHeight, int scaledHeight) {
      return screenHeight - 22 - scaledHeight;
   }

   public void render(class_332 graphics, boolean editing) {
      class_327 font = class_310.method_1551().field_1772;
      class_1799[] leftStacks = this.shownLeft(editing);
      class_1799[] rightStacks = this.shownRight(editing);
      int leftWidth = this.sideWidth(leftStacks);
      int rightStart = leftWidth + 4 + 182 + 4;

      for(int i = 0; i < 3; ++i) {
         int y = i * 20 + 2;
         class_1799 stack = leftStacks[i];
         if (stack != null && !stack.method_7960()) {
            Draw.item(graphics, stack, 0, y);
            Draw.text(graphics, font, (String)this.label(stack), 18, y + 4, color(stack), this.shadow.value);
         }

         stack = rightStacks[i];
         if (stack != null && !stack.method_7960()) {
            String text = this.label(stack);
            int iconX = rightStart + this.sideWidth(rightStacks) - 16;
            Draw.text(graphics, font, text, iconX - 2 - font.method_1727(text), y + 4, color(stack), this.shadow.value);
            Draw.item(graphics, stack, iconX, y);
         }
      }

   }
}
