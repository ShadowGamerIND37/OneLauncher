package net.tgclient.hud.web;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;

public final class StorefrontUrl {
   private StorefrontUrl() {
   }

   public static URI current(String apiBaseUrl) {
      return resolve(apiBaseUrl, System.getenv("TGCLIENT_WEB_URL"));
   }

   public static URI resolve(String apiBaseUrl, String webOverride) {
      if (webOverride != null && !webOverride.trim().isEmpty()) {
         URI web = publicOrigin(webOverride);
         String path = web.getRawPath();
         if (path != null && !path.isEmpty() && !"/".equals(path) && !"/store".equals(path) && !"/store/".equals(path)) {
            throw invalid();
         } else {
            try {
               return new URI(web.getScheme().toLowerCase(Locale.ROOT), (String)null, web.getHost().toLowerCase(Locale.ROOT), web.getPort(), "/store", (String)null, (String)null);
            } catch (URISyntaxException var5) {
               throw invalid();
            }
         }
      } else {
         URI api = publicOrigin(apiBaseUrl);
         if ("https".equalsIgnoreCase(api.getScheme()) && (api.getPort() == -1 || api.getPort() == 443)) {
            String host = api.getHost().toLowerCase(Locale.ROOT);
            if ("api.fastclient.net".equals(host)) {
               return URI.create("https://fastclient.net/store");
            } else if ("api.staging.singlecore.dev".equals(host)) {
               return URI.create("https://staging.singlecore.dev/store");
            } else if ("api.singlecore.dev".equals(host)) {
               return URI.create("https://singlecore.dev/store");
            } else {
               throw invalid();
            }
         } else {
            throw invalid();
         }
      }
   }

   private static URI publicOrigin(String value) {
      try {
         if (value == null) {
            throw invalid();
         } else {
            URI uri = new URI(value.trim());
            String host = uri.getHost();
            if (host != null && uri.getRawUserInfo() == null && uri.getRawQuery() == null && uri.getRawFragment() == null && uri.getPort() != 0 && uri.getPort() <= 65535) {
               if ("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme()) && isLoopback(host)) {
                  return uri;
               } else {
                  throw invalid();
               }
            } else {
               throw invalid();
            }
         }
      } catch (URISyntaxException var3) {
         throw invalid();
      }
   }

   private static boolean isLoopback(String host) {
      if (!"localhost".equalsIgnoreCase(host) && !"[::1]".equals(host) && !"[0:0:0:0:0:0:0:1]".equals(host)) {
         String[] octets = host.split("\\.", -1);
         if (octets.length == 4 && "127".equals(octets[0])) {
            for(String octet : octets) {
               if (!octet.matches("0|[1-9][0-9]{0,2}") || Integer.parseInt(octet) > 255) {
                  return false;
               }
            }

            return true;
         } else {
            return false;
         }
      } else {
         return true;
      }
   }

   private static IllegalArgumentException invalid() {
      return new IllegalArgumentException("Store URL unavailable. Set TGCLIENT_WEB_URL to a public HTTPS website or loopback HTTP origin.");
   }
}
