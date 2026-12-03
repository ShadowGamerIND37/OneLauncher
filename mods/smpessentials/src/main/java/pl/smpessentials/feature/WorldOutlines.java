package pl.smpessentials.feature;

import net.minecraft.class_11659;
import net.minecraft.class_12249;
import net.minecraft.class_1657;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_259;
import net.minecraft.class_265;
import net.minecraft.class_310;
import net.minecraft.class_3966;
import net.minecraft.class_4587;
import net.minecraft.class_746;
import net.minecraft.class_9974;
import pl.smpessentials.module.Modules;

public class WorldOutlines {
   public static void submit(class_4587 pose, class_11659 collector, class_243 camera) {
      class_310 minecraft = class_310.method_1551();
      class_746 self = minecraft.field_1724;
      if (self != null && minecraft.field_1687 != null) {
         if (Modules.PLAYER_HITBOX.enabled && PlayerHitboxes.shown()) {
            float partialTick = minecraft.method_61966().method_60637(true);

            for(class_1657 player : minecraft.field_1687.method_18456()) {
               if (player != self && !player.method_7325() && !player.method_5767()) {
                  class_238 box;
                  boolean var10000;
                  label37: {
                     class_243 offset = player.method_30950(partialTick).method_1020(player.method_73189());
                     box = player.method_5829().method_997(offset);
                     class_239 var12 = minecraft.field_1765;
                     if (var12 instanceof class_3966) {
                        class_3966 hit = (class_3966)var12;
                        if (hit.method_17782() == player) {
                           var10000 = true;
                           break label37;
                        }
                     }

                     var10000 = false;
                  }

                  boolean inRange = var10000;
                  int color = inRange ? Modules.PLAYER_HITBOX_RANGE_COLOR.argb() : Modules.PLAYER_HITBOX_COLOR.argb();
                  float lineWidth = inRange ? 5.0F : 2.0F;
                  class_265 shape = class_259.method_1078(box.method_997(camera.method_1021((double)-1.0F)));
                  collector.method_73483(pose, class_12249.method_76668(), (matrix, consumer) -> {
                     class_4587 stack = new class_4587();
                     stack.method_23760().method_66521(matrix);
                     class_9974.method_62296(stack, consumer, shape, (double)0.0F, (double)0.0F, (double)0.0F, color, lineWidth);
                  });
               }
            }
         }

      }
   }
}
