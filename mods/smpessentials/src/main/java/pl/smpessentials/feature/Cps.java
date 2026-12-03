package pl.smpessentials.feature;

import java.util.ArrayDeque;
import net.minecraft.class_156;

public class Cps {
   public static final ArrayDeque<Long> LEFT = new ArrayDeque();
   public static final ArrayDeque<Long> RIGHT = new ArrayDeque();

   public static void click(int button) {
      long now = class_156.method_658();
      if (button == 0) {
         LEFT.addLast(now);
      } else if (button == 1) {
         RIGHT.addLast(now);
      }

   }

   public static int count(ArrayDeque<Long> clicks) {
      long cutoff = class_156.method_658() - 1000L;

      while(!clicks.isEmpty() && (Long)clicks.peekFirst() < cutoff) {
         clicks.pollFirst();
      }

      return clicks.size();
   }
}
