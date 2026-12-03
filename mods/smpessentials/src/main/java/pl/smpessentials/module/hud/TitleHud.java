package pl.smpessentials.module.hud;

import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import pl.smpessentials.gui.Draw;
import pl.smpessentials.module.HudModule;

public class TitleHud extends HudModule {
   public static final String TITLE_PREVIEW = "Title";
   public static final String SUBTITLE_PREVIEW = "Subtitle text";

   public TitleHud() {
      super("title", "Title Mover", "Move and resize titles and subtitles", true, 0, 0);
   }

   public boolean visible() {
      return false;
   }

   public int width(boolean editing) {
      class_327 font = class_310.method_1551().field_1772;
      return Math.max(font.method_1727("Title") * 4, font.method_1727("Subtitle text") * 2) + 8;
   }

   public int height(boolean editing) {
      return 72;
   }

   public int defaultLeft(int screenWidth, int scaledWidth) {
      return screenWidth / 2 - scaledWidth / 2;
   }

   public int defaultTop(int screenHeight, int scaledHeight) {
      return screenHeight / 2 - (int)Math.round((double)42.0F * this.scale);
   }

   public boolean moved() {
      return this.enabled && (this.x >= (double)0.0F || this.y >= (double)0.0F || this.scale != (double)1.0F);
   }

   public float anchorX(int screenWidth) {
      return (float)this.left(screenWidth, false) + (float)this.scaledWidth(false) / 2.0F;
   }

   public float anchorY(int screenHeight) {
      return (float)this.top(screenHeight, false) + (float)((double)42.0F * this.scale);
   }

   public void render(class_332 graphics, boolean editing) {
      class_327 font = class_310.method_1551().field_1772;
      int width = this.width(editing);
      graphics.method_25294(0, 0, width, 72, 1879048192);
      Draw.push(graphics);
      Draw.translate(graphics, (float)width / 2.0F, 42.0F);
      Draw.push(graphics);
      Draw.scale(graphics, 4.0F, 4.0F);
      Draw.text(graphics, font, (String)"Title", -font.method_1727("Title") / 2, -10, -1, true);
      Draw.pop(graphics);
      Draw.push(graphics);
      Draw.scale(graphics, 2.0F, 2.0F);
      Draw.text(graphics, font, (String)"Subtitle text", -font.method_1727("Subtitle text") / 2, 5, -1, true);
      Draw.pop(graphics);
      Draw.pop(graphics);
   }
}
