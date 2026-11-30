package net.tgclient.core.account;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class LauncherAccounts implements SocialModel.Transport {
   private static final Gson GSON = new Gson();
   private final int port;
   private final String capability;
   private final Set<HttpURLConnection> socialConnections = Collections.newSetFromMap(new ConcurrentHashMap());
   private volatile boolean socialClosed;
   private final String socialScope = UUID.randomUUID().toString();

   public static String switchFailureMessage(Throwable failure) {
      return failure instanceof AccountRequestFailure ? failure.getMessage() : "Account switch failed - check the launcher and retry";
   }

   private static String accountFailureMessage(String code) {
      if ("MICROSOFT_REAUTH_REQUIRED".equals(code)) {
         return "Sign in to this Microsoft account again in the launcher";
      } else if ("MICROSOFT_OWNERSHIP_MISMATCH".equals(code)) {
         return "Microsoft profile mismatch - sign in again in the launcher";
      } else if ("MICROSOFT_PROFILE_UNAVAILABLE".equals(code)) {
         return "Microsoft profile unavailable - check connection and retry";
      } else {
         return "ACCOUNT_REQUEST_TIMEOUT".equals(code) ? "Account verification timed out - check connection and retry" : "Account request rejected - check the launcher";
      }
   }

   LauncherAccounts(int port, String capability) {
      this.port = port;
      this.capability = capability;
   }

   public static LauncherAccounts fromEnvironment() {
      String port = System.getenv("TGCLIENT_ACCOUNT_PORT");
      String capability = System.getenv("TGCLIENT_ACCOUNT_CAPABILITY");
      if (port != null && port.matches("[0-9]{1,5}") && capability != null && capability.matches("[A-Za-z0-9_-]{43}")) {
         int number = Integer.parseInt(port);
         if (number >= 1 && number <= 65535) {
            return new LauncherAccounts(number, capability);
         } else {
            throw new IllegalStateException("Invalid launcher account endpoint");
         }
      } else {
         throw new IllegalStateException("Launch this game from TgClient to switch accounts");
      }
   }

   public static SocialModel.Transport socialTransport() {
      return new SocialModel.Transport() {
         private LauncherAccounts accounts;
         private boolean closed;

         private synchronized LauncherAccounts accounts() throws IOException {
            if (this.closed) {
               throw new IOException("Social screen closed");
            } else {
               if (this.accounts == null) {
                  this.accounts = LauncherAccounts.fromEnvironment();
               }

               return this.accounts;
            }
         }

         public JsonObject request(JsonObject operation) throws IOException {
            return this.accounts().social(operation);
         }

         public synchronized void cancel() {
            this.closed = true;
            if (this.accounts != null) {
               this.accounts.cancel();
            }

         }
      };
   }

   public List<Account> list() throws IOException {
      AccountList response = (AccountList)this.request("/v1/accounts", AccountList.class);
      if (response != null && response.accounts != null && response.accounts.size() <= 256) {
         for(Account account : response.accounts) {
            if (account == null || !validId(account.id) || account.username == null || account.uuid == null) {
               throw new IOException("Invalid launcher account list");
            }
         }

         return Collections.unmodifiableList(new ArrayList(response.accounts));
      } else {
         throw new IOException("Invalid launcher account list");
      }
   }

   public Grant select(Account account) throws IOException {
      if (account != null && validId(account.id)) {
         Grant grant = (Grant)this.request("/v1/select/" + account.id, Grant.class);

         try {
            if (grant != null && account.id.equals(grant.accountId) && account.accountType.equals(grant.accountType) && UUID.fromString(account.uuid).equals(UUID.fromString(grant.uuid)) && grant.username != null && grant.username.matches("[A-Za-z0-9_]{1,16}") && grant.accessToken != null && !grant.accessToken.trim().isEmpty() && grant.expiresAt > Instant.now().getEpochSecond() + 30L && grant.switchTicket != null && UUID.fromString(grant.switchTicket).toString().equals(grant.switchTicket)) {
               if ("OFFLINE".equals(grant.accountType)) {
                  UUID offline = UUID.nameUUIDFromBytes(("OfflinePlayer:" + grant.username).getBytes(StandardCharsets.UTF_8));
                  if (!offline.toString().equals(grant.uuid) || !offline.toString().replace("-", "").equals(grant.accessToken)) {
                     throw new IllegalArgumentException();
                  }
               } else if (!"MICROSOFT".equals(grant.accountType)) {
                  throw new IllegalArgumentException();
               }

               URL base = URI.create(grant.apiBaseUrl).toURL();
               if (("https".equals(base.getProtocol()) || "http".equals(base.getProtocol()) && "127.0.0.1".equals(base.getHost())) && base.getUserInfo() == null && base.getQuery() == null && base.getRef() == null) {
                  return grant;
               } else {
                  throw new IllegalArgumentException();
               }
            } else {
               throw new IllegalArgumentException();
            }
         } catch (Exception var4) {
            throw new IOException("Launcher returned an invalid or expired account grant");
         }
      } else {
         throw new IOException("Invalid saved account ID");
      }
   }

   public void installLocalIdentity(Grant grant, Runnable install) {
      synchronized(grant) {
         if (!grant.consumed && !grant.localCommitted) {
            install.run();
            grant.localCommitted = true;
         } else {
            throw new IllegalStateException("Switch already consumed");
         }
      }
   }

   public HudGrant commit(Grant grant) throws IOException {
      synchronized(grant) {
         if (!grant.localCommitted || grant.consumed) {
            throw new IOException("Local identity has not committed");
         }

         grant.consumed = true;
      }

      HudGrant hud = (HudGrant)this.request("/v1/commit", HudGrant.class, grant.switchTicket);

      try {
         if (hud != null && grant.uuid.equals(hud.uuid) && grant.apiBaseUrl.equals(hud.apiBaseUrl)) {
            if ("bootstrap".equals(hud.state)) {
               if (hud.bootstrapToken == null || hud.bootstrapToken.trim().isEmpty() || !Instant.parse(hud.bootstrapExpiresAt).isAfter(Instant.now())) {
                  throw new IllegalArgumentException();
               }
            } else if (!"guest".equals(hud.state)) {
               throw new IllegalArgumentException();
            }

            return hud;
         } else {
            throw new IllegalArgumentException();
         }
      } catch (RuntimeException var4) {
         throw new IOException("Invalid committed HUD grant");
      }
   }

   public void cancel(Grant grant) throws IOException {
      synchronized(grant) {
         if (grant.consumed || grant.localCommitted) {
            return;
         }

         grant.consumed = true;
      }

      this.request("/v1/cancel", Object.class, grant.switchTicket);
   }

   private static boolean validId(String value) {
      return value != null && value.matches("[A-Za-z0-9_-]{1,128}");
   }

   private <T> T request(String path, Class<T> type) throws IOException {
      return (T)this.request(path, type, (String)null);
   }

   private <T> T request(String path, Class<T> type, String ticket) throws IOException {
      return (T)this.request(path, type, ticket, (String)null);
   }

   public JsonObject social(JsonObject operation) throws IOException {
      if (this.socialClosed) {
         throw new IOException("Social screen closed");
      } else {
         String encoded = Base64.getUrlEncoder().withoutPadding().encodeToString(GSON.toJson(operation).getBytes(StandardCharsets.UTF_8));
         if (encoded.length() > 12000) {
            throw new IOException("Social request too large");
         } else {
            return (JsonObject)this.request("/v1/social", JsonObject.class, (String)null, encoded, "updates".equals(SocialModel.text(operation, "operation")) ? '鱀' : 15000);
         }
      }
   }

   public JsonObject request(JsonObject operation) throws IOException {
      return this.social(operation);
   }

   public void cancel() {
      this.socialClosed = true;
      Thread cancel = new Thread(() -> {
         try {
            this.request("/v1/social/cancel", JsonObject.class, (String)null, (String)null, 3000);
         } catch (IOException var3) {
         }

         for(HttpURLConnection connection : this.socialConnections) {
            connection.disconnect();
         }

         this.socialConnections.clear();
      }, "TgClient-Social-Cancel");
      cancel.setDaemon(true);
      cancel.start();
   }

   private <T> T request(String path, Class<T> type, String ticket, String social) throws IOException {
      return (T)this.request(path, type, ticket, social, 95000);
   }

   private <T> T request(String path, Class<T> type, String ticket, String social, int readTimeout) throws IOException {
      HttpURLConnection connection = (HttpURLConnection)URI.create("http://127.0.0.1:" + this.port + path).toURL().openConnection(Proxy.NO_PROXY);

      Object body;
      try {
         if (social != null) {
            this.socialConnections.add(connection);
            if (this.socialClosed) {
               throw new IOException("Social screen closed");
            }
         }

         connection.setConnectTimeout(3000);
         connection.setReadTimeout(readTimeout);
         connection.setInstanceFollowRedirects(false);
         connection.setUseCaches(false);
         connection.setRequestMethod("POST");
         connection.setRequestProperty("Authorization", "Bearer " + this.capability);
         if (path.startsWith("/v1/social")) {
            connection.setRequestProperty("X-TgClient-Social-Scope", this.socialScope);
         }

         if (ticket != null) {
            connection.setRequestProperty("X-TgClient-Switch", ticket);
         }

         if (social != null) {
            connection.setRequestProperty("X-TgClient-Social", social);
         }

         connection.setDoOutput(true);
         connection.setFixedLengthStreamingMode(0);
         connection.getOutputStream().close();
         int status = connection.getResponseCode();
         if (social != null && status == 401) {
            throw new SocialSessionExpired();
         }

         if (social != null && status == 403 && connection.getErrorStream() != null) {
            try {
               InputStream input = connection.getErrorStream();

               try {
                  ByteArrayOutputStream error = new ByteArrayOutputStream();
                  byte[] buffer = new byte[256];

                  int count;
                  while((count = input.read(buffer)) != -1 && error.size() + count <= 1024) {
                     error.write(buffer, 0, count);
                  }

                  JsonObject bodyErr = (JsonObject)GSON.fromJson(new String(error.toByteArray(), StandardCharsets.UTF_8), JsonObject.class);
                  if (bodyErr != null && "SOCIAL_CAPABILITY_EXPIRED".equals(SocialModel.text(bodyErr, "code"))) {
                     throw new SocialSessionExpired();
                  }
               } catch (Throwable var29) {
                  if (input != null) {
                     try {
                        input.close();
                     } catch (Throwable var26) {
                        var29.addSuppressed(var26);
                     }
                  }

                  throw var29;
               }

               if (input != null) {
                  input.close();
               }
            } catch (RuntimeException var30) {
            }
         }

         if (status != 200) {
            if (social == null && status == 403 && connection.getErrorStream() != null) {
               try {
                  InputStream input = connection.getErrorStream();

                  try {
                     ByteArrayOutputStream error = new ByteArrayOutputStream();
                     byte[] buffer = new byte[256];

                     int count;
                     while((count = input.read(buffer)) != -1) {
                        if (error.size() + count > 2048) {
                           throw new IOException("Invalid account error response");
                        }

                        error.write(buffer, 0, count);
                     }

                     JsonObject body2 = (JsonObject)GSON.fromJson(new String(error.toByteArray(), StandardCharsets.UTF_8), JsonObject.class);
                     throw new AccountRequestFailure(accountFailureMessage(SocialModel.text(body2, "code")));
                  } catch (Throwable var27) {
                     if (input != null) {
                        try {
                           input.close();
                        } catch (Throwable var25) {
                           var27.addSuppressed(var25);
                        }
                     }

                     throw var27;
                  }
               } catch (RuntimeException var28) {
               }
            }

            throw new IOException("Account request rejected; check the launcher");
         }

         try {
            InputStream input = connection.getInputStream();

            try {
               ByteArrayOutputStream output = new ByteArrayOutputStream();
               byte[] buffer = new byte[4096];

               int count;
               while((count = input.read(buffer)) != -1) {
                  if (output.size() + count > (social == null ? 262144 : 524288)) {
                     throw new IOException("Launcher response is too large");
                  }

                  output.write(buffer, 0, count);
               }

               body = GSON.fromJson(new String(output.toByteArray(), StandardCharsets.UTF_8), type);
            } catch (Throwable var31) {
               if (input != null) {
                  try {
                     input.close();
                  } catch (Throwable var24) {
                     var31.addSuppressed(var24);
                  }
               }

               throw var31;
            }

            if (input != null) {
               input.close();
            }
         } catch (RuntimeException var32) {
            throw new IOException("Invalid launcher response");
         }
      } finally {
         this.socialConnections.remove(connection);
         connection.disconnect();
      }

      return (T)body;
   }

   public static final class SocialSessionExpired extends IOException {
      private static final long serialVersionUID = 1L;

      public SocialSessionExpired() {
         super("Social login changed; restart Minecraft");
      }
   }

   private static final class AccountRequestFailure extends IOException {
      private static final long serialVersionUID = 1L;

      AccountRequestFailure(String message) {
         super(message);
      }
   }

   private static final class AccountList {
      List<Account> accounts;
   }

   public static final class Account {
      public String id;
      public String username;
      public String uuid;
      public String accountType;
   }

   public static final class Grant {
      public String accountId;
      public String accountType;
      public String username;
      public String uuid;
      public String accessToken;
      public long expiresAt;
      public String apiBaseUrl;
      public String switchTicket;
      private transient boolean localCommitted;
      private transient boolean consumed;
   }

   public static final class HudGrant {
      public String state;
      public String uuid;
      public String apiBaseUrl;
      public String reason;
      public String bootstrapToken;
      public String bootstrapExpiresAt;
   }
}
