package net.tgclient.core.account;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Local, offline fallback for the launcher account bridge.
 *
 * The launcher keeps its signed-in accounts in {@code <config>/TG/auth.json}
 * ({@code users} map + {@code default_user}). When the game was not started
 * from the launcher (no TGCLIENT_ACCOUNT_PORT/CAPABILITY env), the mod reads
 * that file directly - no network involved - so the in-game account switcher
 * still lists and activates saved accounts.
 */
public final class LocalAuthStore {
   private LocalAuthStore() {
   }

   public static Path locateAuthFile() {
      String override = System.getProperty("tgclient.auth.file");
      if (override == null || override.isBlank()) {
         override = System.getenv("TGCLIENT_AUTH_FILE");
      }

      if (override != null && !override.isBlank()) {
         return Path.of(override.trim());
      } else {
         String os = System.getProperty("os.name", "").toLowerCase();
         String home = System.getProperty("user.home", "");
         if (os.contains("win")) {
            String appData = System.getenv("APPDATA");
            Path base = appData != null && !appData.isBlank() ? Path.of(appData) : Path.of(home, "AppData", "Roaming");
            return base.resolve("TG").resolve("auth.json");
         } else if (os.contains("mac")) {
            return Path.of(home, "Library", "Application Support", "TG", "auth.json");
         } else {
            String xdg = System.getenv("XDG_CONFIG_HOME");
            Path base = xdg != null && !xdg.isBlank() ? Path.of(xdg) : Path.of(home, ".config");
            return base.resolve("TG").resolve("auth.json");
         }
      }
   }

   private static JsonObject readStore() throws IOException {
      Path file = locateAuthFile();
      if (!Files.isRegularFile(file)) {
         throw new IOException("Launcher auth file not found at " + file);
      } else {
         String text = Files.readString(file, StandardCharsets.UTF_8);
         JsonObject root = JsonParser.parseString(text).getAsJsonObject();
         return root;
      }
   }

   public static List<LauncherAccounts.Account> listAccounts() throws IOException {
      JsonObject root = readStore();
      JsonObject users = root.has("users") && root.get("users").isJsonObject() ? root.getAsJsonObject("users") : null;
      if (users == null) {
         return List.of();
      } else {
         String defaultUser = root.has("default_user") && root.get("default_user").isJsonPrimitive() ? root.get("default_user").getAsString() : null;
         List<LauncherAccounts.Account> out = new ArrayList();

         for (Map.Entry<String, JsonElement> entry : users.entrySet()) {
            if (entry.getValue().isJsonObject()) {
               JsonObject a = entry.getValue().getAsJsonObject();
               String id = a.has("id") && a.get("id").isJsonPrimitive() ? a.get("id").getAsString() : entry.getKey();
               String username = a.has("username") && a.get("username").isJsonPrimitive() ? a.get("username").getAsString() : null;
               String kind = a.has("kind") && a.get("kind").isJsonPrimitive() ? a.get("kind").getAsString() : "microsoft";
               if (id != null && username != null && username.matches("[A-Za-z0-9_]{1,16}")) {
                  LauncherAccounts.Account account = new LauncherAccounts.Account();
                  account.id = id;
                  account.username = username;
                  account.uuid = id;
                  account.accountType = kind.toUpperCase(java.util.Locale.ROOT);
                  out.add(account);
               }
            }
         }

         out.sort(Comparator.comparing((LauncherAccounts.Account a) -> a.id.equals(defaultUser) ? 0 : 1).thenComparing((a) -> a.username, String.CASE_INSENSITIVE_ORDER));
         return List.copyOf(out);
      }
   }

   public static LauncherAccounts.Grant grantFor(LauncherAccounts.Account account) throws IOException {
      if (account == null || account.id == null) {
         throw new IOException("Invalid saved account ID");
      } else {
         JsonObject root = readStore();
         JsonObject users = root.has("users") && root.get("users").isJsonObject() ? root.getAsJsonObject("users") : null;
         if (users == null) {
            throw new IOException("Launcher auth file has no accounts");
         } else {
            JsonObject a = null;

            for (Map.Entry<String, JsonElement> entry : users.entrySet()) {
               if (entry.getKey().equals(account.id) && entry.getValue().isJsonObject()) {
                  a = entry.getValue().getAsJsonObject();
                  break;
               }
            }

            if (a == null && users.has(account.id) && users.get(account.id).isJsonObject()) {
               a = users.getAsJsonObject(account.id);
            }

            if (a == null) {
               throw new IOException("Account is no longer saved in the launcher");
            } else {
               String username = a.has("username") && a.get("username").isJsonPrimitive() ? a.get("username").getAsString() : account.username;
               String kind = a.has("kind") && a.get("kind").isJsonPrimitive() ? a.get("kind").getAsString() : "microsoft";
               boolean signedOut = a.has("signed_out") && a.get("signed_out").isJsonPrimitive() && a.get("signed_out").getAsBoolean();
               LauncherAccounts.Grant grant = new LauncherAccounts.Grant();
               grant.accountId = account.id;
               grant.username = username;
               grant.apiBaseUrl = "";
               grant.switchTicket = UUID.randomUUID().toString();

               try {
                  if ("offline".equalsIgnoreCase(kind)) {
                     UUID offline = UUID.nameUUIDFromBytes(("OfflinePlayer:" + username).getBytes(StandardCharsets.UTF_8));
                     grant.accountType = "OFFLINE";
                     grant.uuid = offline.toString();
                     grant.accessToken = offline.toString().replace("-", "");
                     grant.expiresAt = Instant.now().getEpochSecond() + 86400L;
                     return grant;
                  } else {
                     grant.accountType = kind.toUpperCase(java.util.Locale.ROOT);
                     String token = a.has("access_token") && a.get("access_token").isJsonPrimitive() ? a.get("access_token").getAsString() : "";
                     if (signedOut) {
                        throw new IOException("Sign in to this account again in the launcher");
                     } else if (token == null || token.isBlank()) {
                        throw new IOException("Account has no usable token - sign in again in the launcher");
                     } else {
                        long expiresAt = Instant.now().getEpochSecond() + 86400L;
                        if (a.has("expires") && a.get("expires").isJsonPrimitive()) {
                           try {
                              expiresAt = OffsetDateTime.parse(a.get("expires").getAsString()).toEpochSecond();
                           } catch (DateTimeParseException var9) {
                              try {
                                 expiresAt = Instant.parse(a.get("expires").getAsString()).getEpochSecond();
                              } catch (DateTimeParseException var8) {
                                 throw new IOException("Account expiry unreadable - sign in again in the launcher");
                              }
                           }
                        }

                        if (expiresAt <= Instant.now().getEpochSecond() + 30L) {
                           throw new IOException("Account token expired - sign in again in the launcher");
                        } else {
                           grant.uuid = account.id;
                           grant.accessToken = token;
                           grant.expiresAt = expiresAt;
                           return grant;
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
