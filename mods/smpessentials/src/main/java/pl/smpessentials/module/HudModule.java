package pl.smpessentials.module;

import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3532;

public abstract class HudModule extends Module {
   public static final double MIN_SCALE = (double)0.5F;
   public static final double MAX_SCALE = (double)3.0F;
   public final int defaultX;
   public final int defaultY;
   public double x = (double)-1.0F;
   public double y = (double)-1.0F;
   public double scale = (double)1.0F;

   public HudModule(String id, String name, String description, boolean enabled, int defaultX, int defaultY) {
      super(id, name, description, enabled);
      this.defaultX = defaultX;
      this.defaultY = defaultY;
   }

   public abstract int width(boolean var1);

   public abstract int height(boolean var1);

   public abstract void render(class_332 var1, boolean var2);

   public boolean visible() {
      return true;
   }

   public boolean locked() {
      return false;
   }

   public boolean stacked() {
      return false;
   }

   public boolean customPlaced() {
      return this.x >= (double)0.0F || this.y >= (double)0.0F;
   }

   public int stackTop(int screenHeight) {
      int top = 2;

      for(HudModule module : Modules.HUD) {
         if (module == this) {
            break;
         }

         if (module.enabled && module.stacked() && !module.customPlaced()) {
            top += module.scaledHeight(false) + 2;
         }
      }

      int width = this.scaledWidth(false);
      int height = this.scaledHeight(false);
      int screenWidth = class_310.method_1551().method_22683().method_4486();

      for(int pass = 0; pass < 16; ++pass) {
         boolean moved = false;

         for(HudModule module : Modules.HUD) {
            if (module != this && module.enabled && module.customPlaced()) {
               int otherLeft = module.left(screenWidth, false);
               int otherTop = module.top(screenHeight, false);
               int otherRight = otherLeft + module.scaledWidth(false);
               int otherBottom = otherTop + module.scaledHeight(false);
               boolean overlap = 2 < otherRight && 2 + width > otherLeft && top < otherBottom && top + height > otherTop;
               if (overlap) {
                  top = otherBottom + 2;
                  moved = true;
               }
            }
         }

         if (!moved) {
            break;
         }
      }

      return top;
   }

   public int defaultLeft(int screenWidth, int scaledWidth) {
      return this.defaultX >= 0 ? this.defaultX : screenWidth + this.defaultX - scaledWidth;
   }

   public int defaultTop(int screenHeight, int scaledHeight) {
      return this.defaultY >= 0 ? this.defaultY : screenHeight + this.defaultY - scaledHeight;
   }

   public int scaledWidth(boolean editing) {
      return (int)Math.ceil((double)this.width(editing) * this.scale);
   }

   public int scaledHeight(boolean editing) {
      return (int)Math.ceil((double)this.height(editing) * this.scale);
   }

   public int left(int screenWidth, boolean editing) {
      int scaledWidth = this.scaledWidth(editing);
      int room = Math.max(0, screenWidth - scaledWidth);
      return !(this.x < (double)0.0F) && !this.locked() ? (int)Math.round(class_3532.method_15350(this.x, (double)0.0F, (double)1.0F) * (double)room) : class_3532.method_15340(this.defaultLeft(screenWidth, scaledWidth), 0, room);
   }

   public int top(int screenHeight, boolean editing) {
      int scaledHeight = this.scaledHeight(editing);
      int room = Math.max(0, screenHeight - scaledHeight);
      return !(this.y < (double)0.0F) && !this.locked() ? (int)Math.round(class_3532.method_15350(this.y, (double)0.0F, (double)1.0F) * (double)room) : class_3532.method_15340(this.defaultTop(screenHeight, scaledHeight), 0, room);
   }

   public void moveTo(int left, int top, int screenWidth, int screenHeight, boolean editing) {
      int roomX = Math.max(1, screenWidth - this.scaledWidth(editing));
      int roomY = Math.max(1, screenHeight - this.scaledHeight(editing));
      this.x = class_3532.method_15350((double)left / (double)roomX, (double)0.0F, (double)1.0F);
      this.y = class_3532.method_15350((double)top / (double)roomY, (double)0.0F, (double)1.0F);
   }

   public void resetPosition() {
      this.x = (double)-1.0F;
      this.y = (double)-1.0F;
      this.scale = (double)1.0F;
   }
}
