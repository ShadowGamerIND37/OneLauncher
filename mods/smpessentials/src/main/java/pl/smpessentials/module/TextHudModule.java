package pl.smpessentials.module;

import java.util.List;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import pl.smpessentials.gui.Draw;

public abstract class TextHudModule extends HudModule {
   public final Setting.BoolSetting background = this.bool("background", "Background", true);
   public final Setting.BoolSetting shadow = this.bool("shadow", "Text Shadow", true);
   public final Setting.ColorSetting textColor = this.color("text_color", "Text Color", -1);
   public final Setting.ColorSetting backgroundColor = this.color("background_color", "Background Color", 1879048192);
   public List<String> lines = List.of();
   public int linesWidth;

   public TextHudModule(String id, String name, String description, boolean enabled, int defaultX, int defaultY) {
      super(id, name, description, enabled, defaultX, defaultY);
   }

   public boolean stacked() {
      return true;
   }

   public int defaultLeft(int screenWidth, int scaledWidth) {
      return 2;
   }

   public int defaultTop(int screenHeight, int scaledHeight) {
      return this.stackTop(screenHeight);
   }

   public abstract List<String> lines(class_310 var1);

   public abstract List<String> preview();

   public int color() {
      return this.textColor.argb();
   }

   public void tick(class_310 minecraft) {
      if (minecraft.field_1724 == null) {
         this.lines = List.of();
         this.linesWidth = 0;
      } else {
         List<String> updated = this.lines(minecraft);
         if (!updated.equals(this.lines)) {
            this.lines = updated;
            this.linesWidth = widthOf(minecraft.field_1772, updated);
         }

      }
   }

   public List<String> shown(boolean editing) {
      return !editing || !this.lines.isEmpty() && this.visible() ? this.lines : this.preview();
   }

   public int padding() {
      return this.background.value ? 3 : 0;
   }

   public static int widthOf(class_327 font, List<String> text) {
      int widest = 0;

      for(String line : text) {
         widest = Math.max(widest, font.method_1727(line));
      }

      return widest;
   }

   public int width(boolean editing) {
      List<String> text = this.shown(editing);
      int textWidth = text == this.lines ? this.linesWidth : widthOf(class_310.method_1551().field_1772, text);
      return Math.max(1, textWidth) + this.padding() * 2;
   }

   public int height(boolean editing) {
      return Math.max(1, this.shown(editing).size()) * 10 - 1 + this.padding() * 2;
   }

   public void render(class_332 graphics, boolean editing) {
      class_327 font = class_310.method_1551().field_1772;
      List<String> text = this.shown(editing);
      int pad = this.padding();
      if (this.background.value) {
         graphics.method_25294(0, 0, this.width(editing), this.height(editing), this.backgroundColor.argb());
      }

      int color = this.color();

      for(int i = 0; i < text.size(); ++i) {
         Draw.text(graphics, font, (String)text.get(i), pad, pad + i * 10, color, this.shadow.value);
      }

   }
}
