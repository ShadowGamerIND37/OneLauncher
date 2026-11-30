package net.tgclient.hud.modules.impl.hud;

import java.util.LinkedList;
import java.util.Queue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;
import net.minecraft.class_332;
import org.lwjgl.glfw.GLFW;

@Environment(EnvType.CLIENT)
public class CPSCounter extends Module {
   private final Queue<Long> leftClicks = new LinkedList();
   private final Queue<Long> rightClicks = new LinkedList();
   private boolean wasLeftPressed = false;
   private boolean wasRightPressed = false;

   public CPSCounter() {
      super("CPSCounter", "Clicks per second counter", Category.HUD);
   }

   public void onTick() {
      if (this.isInGame()) {
         long now = System.currentTimeMillis();

         while(!this.leftClicks.isEmpty() && now - (Long)this.leftClicks.peek() > 1000L) {
            this.leftClicks.poll();
         }

         while(!this.rightClicks.isEmpty() && now - (Long)this.rightClicks.peek() > 1000L) {
            this.rightClicks.poll();
         }

         long windowHandle = mc.method_22683().method_4490();
         boolean leftPressed = GLFW.glfwGetMouseButton(windowHandle, 0) == 1;
         boolean rightPressed = GLFW.glfwGetMouseButton(windowHandle, 1) == 1;
         if (leftPressed && !this.wasLeftPressed) {
            this.leftClicks.add(now);
         }

         if (rightPressed && !this.wasRightPressed) {
            this.rightClicks.add(now);
         }

         this.wasLeftPressed = leftPressed;
         this.wasRightPressed = rightPressed;
      }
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
         String text = this.isHudPreview() ? "6 L | 0 R CPS" : String.format("%d L | %d R CPS", this.leftClicks.size(), this.rightClicks.size());
         this.drawHudText(graphics, text, x, y, this.getHudAppearance().textColor());
         graphics.method_51448().popMatrix();
      }
   }

   public int getHudWidth() {
      String text = this.isHudPreview() ? "6 L | 0 R CPS" : String.format("%d L | %d R CPS", this.leftClicks.size(), this.rightClicks.size());
      return mc.field_1772.method_1727(text) + 10;
   }

   public int getHudHeight() {
      return 17;
   }
}
