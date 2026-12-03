package pl.smpessentials.module.hud;

import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import pl.smpessentials.gui.Draw;
import pl.smpessentials.module.HudModule;

public class ActionBarHud extends HudModule {
   public static final String PREVIEW = "Action Bar Message";

   public ActionBarHud() {
      super("action_bar", "Action Bar Mover", "Move and resize the action bar text", true, 0, 0);
   }

   public boolean visible() {
      return false;
   }

   public int width(boolean editing) {
      return class_310.method_1551().field_1772.method_1727("Action Bar Message") + 8;
   }

   public int height(boolean editing) {
      return 13;
   }

   public int defaultLeft(int screenWidth, int scaledWidth) {
      return screenWidth / 2 - scaledWidth / 2;
   }

   public int defaultTop(int screenHeight, int scaledHeight) {
      return screenHeight - 68 - (int)Math.round((double)6.0F * this.scale);
   }

   public boolean moved() {
      return this.enabled && (this.x >= (double)0.0F || this.y >= (double)0.0F || this.scale != (double)1.0F);
   }

   public float anchorX(int screenWidth) {
      return (float)this.left(screenWidth, false) + (float)this.scaledWidth(false) / 2.0F;
   }

   public float anchorY(int screenHeight) {
      return (float)this.top(screenHeight, false) + (float)((double)6.0F * this.scale);
   }

   public void render(class_332 graphics, boolean editing) {
      class_327 font = class_310.method_1551().field_1772;
      int width = this.width(editing);
      graphics.method_25294(0, 0, width, 13, 1879048192);
      Draw.text(graphics, font, (String)"Action Bar Message", (width - font.method_1727("Action Bar Message")) / 2, 2, -1, true);
   }
}
