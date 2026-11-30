package net.tgclient.core.data;

import java.util.Locale;

public enum Attach {
   HEAD,
   BODY,
   LEFT_ARM,
   RIGHT_ARM,
   LEFT_LEG,
   RIGHT_LEG,
   BOTH_LEGS;

   public static Attach of(String value, Attach fallback) {
      if (value == null) {
         return fallback;
      } else {
         try {
            return valueOf(value.trim().toUpperCase(Locale.ROOT));
         } catch (IllegalArgumentException var3) {
            return fallback;
         }
      }
   }

   // $FF: synthetic method
   private static Attach[] $values() {
      return new Attach[]{HEAD, BODY, LEFT_ARM, RIGHT_ARM, LEFT_LEG, RIGHT_LEG, BOTH_LEGS};
   }
}
