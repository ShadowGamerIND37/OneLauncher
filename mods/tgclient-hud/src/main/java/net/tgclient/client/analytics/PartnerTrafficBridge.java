package net.tgclient.client.analytics;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.client.TgClientCoreClient;
import net.tgclient.core.analytics.PartnerTraffic;
import net.minecraft.class_310;
import net.minecraft.class_639;
import net.minecraft.class_642;

@Environment(EnvType.CLIENT)
public final class PartnerTrafficBridge {
   private static PartnerTraffic tracker;

   private PartnerTrafficBridge() {
   }

   private static PartnerTraffic tracker() {
      String url = TgClientCoreClient.storefrontApiBaseUrl();
      if (tracker == null && url != null) {
         tracker = new PartnerTraffic(url);
      }

      return tracker;
   }

   public static void click(class_642 server) {
      PartnerTraffic traffic = tracker();
      if (traffic != null && server != null) {
         class_639 address = class_639.method_2950(server.field_3761);
         traffic.click(address.method_2952(), address.method_2954(), server.field_3752, class_310.method_1551().method_1548().method_44717());
      }
   }

   public static void attempt(class_639 address) {
      PartnerTraffic traffic = tracker();
      if (traffic != null) {
         traffic.attempt(address.method_2952(), address.method_2954(), class_310.method_1551().method_1548().method_44717());
      }

   }

   public static void joined() {
      class_310 client = class_310.method_1551();
      class_642 server = client.method_1558();
      PartnerTraffic traffic = tracker();
      if (server != null && traffic != null) {
         class_639 address = class_639.method_2950(server.field_3761);
         traffic.joined(address.method_2952(), address.method_2954(), client.method_1548().method_44717());
      }
   }
}
