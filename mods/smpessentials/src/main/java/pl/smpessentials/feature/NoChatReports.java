package pl.smpessentials.feature;

import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_410;
import net.minecraft.class_437;
import net.minecraft.class_634;
import pl.smpessentials.Compat;
import pl.smpessentials.mixin.ClientPacketListenerAccessor;
import pl.smpessentials.module.Modules;

public class NoChatReports {
   public static boolean allowSigning;
   public static boolean asked;
   public static String lastMessage;

   public static boolean on() {
      return Modules.NO_CHAT_REPORTS.enabled;
   }

   public static boolean blockKeys() {
      return on() && !allowSigning && Modules.NCR_SIGNING.index != 2;
   }

   public static void reset() {
      allowSigning = false;
      asked = false;
      lastMessage = null;
   }

   public static boolean signingRequested() {
      if (on() && !allowSigning) {
         if (Modules.NCR_SIGNING.index == 1) {
            return true;
         } else if (asked) {
            return true;
         } else {
            asked = true;
            class_310 minecraft = class_310.method_1551();
            class_437 previous = Compat.screen();
            minecraft.execute(() -> minecraft.method_29970(new class_410((allow) -> {
                  minecraft.method_29970(previous);
                  if (allow) {
                     enableSigning(true);
                  }

               }, class_2561.method_43470("Chat Signing Required").method_27692(class_124.field_1067), class_2561.method_43470("This server requires chat signing, which lets your messages be reported to Mojang. Allow signing until you leave this server?"), class_2561.method_43470("Allow Signing"), class_2561.method_43470("Cancel"))));
            return true;
         }
      } else {
         return false;
      }
   }

   public static void enableSigning(boolean resend) {
      allowSigning = true;
      class_310 minecraft = class_310.method_1551();
      class_634 connection = minecraft.method_1562();
      if (connection != null && ((ClientPacketListenerAccessor)connection).smpe$chatSession() == null) {
         String message = lastMessage;
         minecraft.method_43590().method_46522().thenAcceptAsync((optional) -> optional.ifPresent((pair) -> {
               ((ClientPacketListenerAccessor)connection).smpe$setKeyPair(pair);
               if (resend && message != null && !message.isEmpty()) {
                  if (message.startsWith("/")) {
                     connection.method_45730(message.substring(1));
                  } else {
                     connection.method_45729(message);
                  }
               }

            }), minecraft);
      }
   }

   public static void onJoin() {
      if (on() && Modules.NCR_SIGNING.index == 2) {
         allowSigning = true;
      }

   }
}
