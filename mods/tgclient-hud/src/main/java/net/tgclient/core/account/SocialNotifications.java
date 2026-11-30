package net.tgclient.core.account;

import com.google.gson.JsonObject;

public final class SocialNotifications {
   private static boolean started;
   private static volatile int count;

   private SocialNotifications() {
   }

   public static synchronized int count() {
      if (!started) {
         started = true;
         Thread thread = new Thread(SocialNotifications::listen, "TgClient-Social-Summary");
         thread.setDaemon(true);
         thread.start();
      }

      return count;
   }

   public static String label() {
      int value = count();
      return value == 0 ? "Social" : "Social (" + value + ")";
   }

   public static void start() {
      count();
   }

   private static void listen() {
      SocialModel.Transport transport = LauncherAccounts.socialTransport();
      String revision = null;
      int failures = 0;

      try {
         while(!Thread.currentThread().isInterrupted()) {
            try {
               JsonObject update = transport.request(SocialModel.operation("updates", "since", revision));
               String next = SocialModel.text(update, "revision");
               if (!next.matches("[0-9]{1,30}")) {
                  throw new IllegalArgumentException("Invalid revision");
               }

               if (revision == null || update.get("changed").getAsBoolean()) {
                  JsonObject summary = transport.request(SocialModel.operation("summary"));
                  count = Math.max(0, summary.get("unread").getAsInt()) + Math.max(0, summary.get("invitations").getAsInt());
               }

               revision = next;
               failures = 0;
            } catch (LauncherAccounts.SocialSessionExpired var11) {
               count = 0;
               return;
            } catch (Exception unavailable) {
               if (unavailable instanceof IllegalStateException) {
                  return;
               }

               Thread.sleep(Math.min(30000L, 2000L << Math.min(failures++, 4)));
            }
         }

      } catch (InterruptedException var13) {
         Thread.currentThread().interrupt();
      } finally {
         transport.cancel();
      }
   }
}
