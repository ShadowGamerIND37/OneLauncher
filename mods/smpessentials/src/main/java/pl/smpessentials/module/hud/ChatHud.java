package pl.smpessentials.module.hud;

import net.minecraft.class_310;
import net.minecraft.class_315;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_338;
import org.joml.Matrix3x2f;
import pl.smpessentials.gui.Draw;
import pl.smpessentials.module.HudModule;
import pl.smpessentials.module.Setting;

public class ChatHud extends HudModule {
   public final Setting.BoolSetting heads = this.bool("heads", "Player Heads", true);
   public final Setting.BoolSetting search = this.bool("search", "Search Bar", true);

   public ChatHud() {
      super("custom_chat", "Custom Chat", "Movable chat with player heads and a search bar", false, 0, 0);
   }

   public static double chatScale() {
      return (Double)class_310.method_1551().field_1690.method_42554().method_41753();
   }

   public boolean visible() {
      return false;
   }

   public int width(boolean editing) {
      class_315 options = class_310.method_1551().field_1690;
      return (int)Math.ceil((double)class_338.method_1806((Double)options.method_42556().method_41753()) * chatScale()) + 8;
   }

   public int height(boolean editing) {
      class_315 options = class_310.method_1551().field_1690;
      return (int)Math.ceil((double)class_338.method_1818((Double)options.method_41801().method_41753()) * chatScale());
   }

   public int defaultLeft(int screenWidth, int scaledWidth) {
      return 0;
   }

   public int defaultTop(int screenHeight, int scaledHeight) {
      return screenHeight - 40 - this.height(false);
   }

   public boolean moved() {
      return this.enabled && (this.x >= (double)0.0F || this.y >= (double)0.0F || this.scale != (double)1.0F);
   }

   public void transform(Matrix3x2f pose, int screenWidth, int screenHeight) {
      if (this.moved()) {
         pose.translate((float)this.left(screenWidth, false), (float)this.top(screenHeight, false));
         pose.scale((float)this.scale, (float)this.scale);
         pose.translate(0.0F, (float)(-this.defaultTop(screenHeight, 0)));
      }
   }

   public double[] toVanilla(double mouseX, double mouseY, int screenWidth, int screenHeight) {
      if (!this.moved()) {
         return new double[]{mouseX, mouseY};
      } else {
         double vx = (mouseX - (double)this.left(screenWidth, false)) / this.scale;
         double vy = (mouseY - (double)this.top(screenHeight, false)) / this.scale + (double)this.defaultTop(screenHeight, 0);
         return new double[]{vx, vy};
      }
   }

   public void render(class_332 graphics, boolean editing) {
      if (editing) {
         class_327 font = class_310.method_1551().field_1772;
         int w = this.width(true);
         int h = this.height(true);
         graphics.method_25294(0, 0, w, h, 1342177280);

         for(int i = 0; i < 4; ++i) {
            Draw.text(graphics, font, (String)(i == 0 ? "<Steve> gg" : (i == 1 ? "<Alex> nice fight" : (i == 2 ? "Welcome to the server!" : "<Steve> rematch?"))), 2, h - 10 - i * 10, -1, true);
         }

      }
   }
}
