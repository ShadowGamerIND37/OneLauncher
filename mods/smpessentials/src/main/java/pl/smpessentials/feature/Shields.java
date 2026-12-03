package pl.smpessentials.feature;

import net.minecraft.class_1268;
import net.minecraft.class_1306;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_746;
import net.minecraft.class_9334;
import org.joml.Matrix4f;
import pl.smpessentials.module.Modules;

public class Shields {
   public static Matrix4f display(boolean leftHand, float rx, float ry, float rz, float tx, float ty, float tz) {
      float x = leftHand ? -tx : tx;
      float yaw = leftHand ? -ry : ry;
      float roll = leftHand ? -rz : rz;
      float degrees = ((float)Math.PI / 180F);
      return (new Matrix4f()).translate(x / 16.0F, ty / 16.0F, tz / 16.0F).rotateXYZ(rx * degrees, yaw * degrees, roll * degrees);
   }

   public static void apply(class_4587 pose, class_1268 hand, class_1799 stack) {
      class_746 player = class_310.method_1551().field_1724;
      if (player != null && stack.method_57826(class_9334.field_56396)) {
         boolean blocking = player.method_6115() && player.method_6058() == hand || Previews.shieldRaised();
         double height = blocking ? Modules.SHIELD_RAISE_BLOCK_HEIGHT.value : Modules.SHIELD_RAISE_HEIGHT.value;
         if (Modules.SHIELD_RAISE.enabled && height != (double)0.0F) {
            pose.method_46416(0.0F, (float)(height / (double)100.0F * 0.35), 0.0F);
         }

         class_1306 arm = hand == class_1268.field_5808 ? player.method_6068() : player.method_6068().method_5928();
         boolean leftHand = arm == class_1306.field_6182;
         if (Modules.SIDE_SHIELD.enabled && blocking) {
            float outward = (float)(Modules.SIDE_SHIELD_DISTANCE.value / (double)100.0F * 0.35) * (leftHand ? -1.0F : 1.0F);
            pose.method_46416(outward, -0.15625F, 0.0F);
         }

         if (Modules.SIDE_SHIELD.enabled && !blocking) {
            Matrix4f vanilla = leftHand ? display(true, 0.0F, 180.0F, 5.0F, 10.0F, 0.0F, -10.0F) : display(false, 0.0F, 180.0F, 5.0F, -10.0F, 1.75F, -10.0F);
            Matrix4f side = leftHand ? display(true, 0.0F, 90.0F, 90.0F, 15.0F, -20.0F, 10.0F) : display(false, 0.0F, 90.0F, 90.0F, 15.0F, 0.0F, 10.0F);
            pose.method_34425(side.mul(vanilla.invert()));
         }
      }
   }
}
