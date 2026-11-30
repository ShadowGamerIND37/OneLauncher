package net.tgclient.client.account;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;

@Environment(EnvType.CLIENT)
abstract class ChatInputScreen extends AccountScreenBase {
   private boolean enterDown;

   protected ChatInputScreen(class_2561 title) {
      super(title);
   }

   protected abstract boolean submitEditor(boolean var1);

   protected abstract boolean pressScrollbar(double var1, double var3);

   protected abstract boolean dragScrollbar(double var1);

   protected abstract boolean releaseScrollbars();

   private class_11909 socialMouse(class_11909 event) {
      return new class_11909((double)FriendsScreen.mouseX(event.comp_4798()), (double)FriendsScreen.mouseY(event.comp_4799()), event.comp_4800());
   }

   public boolean method_25402(class_11909 event, boolean doubled) {
      return event.method_74245() == 0 && this.pressScrollbar((double)FriendsScreen.mouseX(event.comp_4798()), (double)FriendsScreen.mouseY(event.comp_4799())) ? true : super.method_25402(this.socialMouse(event), doubled);
   }

   public boolean method_25406(class_11909 event) {
      return event.method_74245() == 0 && this.releaseScrollbars() ? true : super.method_25406(this.socialMouse(event));
   }

   public boolean method_25403(class_11909 event, double dx, double dy) {
      return event.method_74245() == 0 && this.dragScrollbar((double)FriendsScreen.mouseY(event.comp_4799())) ? true : super.method_25403(this.socialMouse(event), (double)FriendsScreen.mouseX(dx), (double)FriendsScreen.mouseY(dy));
   }

   public boolean method_25404(class_11908 event) {
      if (event.comp_4795() == 257 || event.comp_4795() == 335) {
         if (this.enterDown) {
            return true;
         }

         this.enterDown = true;
         if (this.submitEditor((event.comp_4797() & 1) != 0)) {
            return true;
         }
      }

      return super.method_25404(event);
   }

   public boolean method_16803(class_11908 event) {
      if (event.comp_4795() == 257 || event.comp_4795() == 335) {
         this.enterDown = false;
      }

      return super.method_16803(event);
   }
}
