package net.tgclient.core.session;

import com.google.gson.Gson;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class HudSession {
   private static final Logger LOGGER = LoggerFactory.getLogger("tgclientcore");
   private static final Gson GSON = new Gson();
   private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10L)).build();
   private final String apiBaseUrl;
   private final Clock clock;
   private final ScheduledExecutorService renewal;
   private volatile String token;
   private volatile Instant expiresAt;
   private volatile UUID minecraftUuid;
   private volatile boolean canEquipOwn;

   public static HudSession guest(String baseUrl, UUID identity) {
      ScheduledExecutorService renewal = Executors.newSingleThreadScheduledExecutor();
      renewal.shutdown();
      HudSession result = new HudSession(baseUrl, Clock.systemUTC(), renewal);
      result.minecraftUuid = (UUID)Objects.requireNonNull(identity);
      return result;
   }

   public boolean matchesAccount(UUID identity) {
      return identity != null && identity.equals(this.minecraftUuid);
   }

   public static HudSession forAccount(String baseUrl, String bootstrapToken, UUID expectedUuid) {
      return forAccount(baseUrl, bootstrapToken, expectedUuid, Clock.systemUTC(), Executors.newSingleThreadScheduledExecutor((task) -> {
         Thread thread = new Thread(task, "TgClientCore-Session");
         thread.setDaemon(true);
         return thread;
      }));
   }

   static HudSession forAccount(String baseUrl, String bootstrapToken, UUID expectedUuid, Clock clock, ScheduledExecutorService renewal) {
      HudSession session = new HudSession(baseUrl, clock, renewal);
      session.exchange(bootstrapToken);
      if (session.authenticated()) {
         Optional var10000 = session.minecraftUuid();
         Objects.requireNonNull(expectedUuid);
         if (var10000.filter(expectedUuid::equals).isPresent()) {
            Objects.requireNonNull(session);
            renewal.scheduleWithFixedDelay(session::refreshIfNeeded, 30L, 30L, TimeUnit.SECONDS);
            return session;
         }
      }

      session.clear();
      throw new IllegalStateException("HUD session does not belong to the selected account");
   }

   private HudSession(String apiBaseUrl, Clock clock, ScheduledExecutorService renewal) {
      this.apiBaseUrl = trimSlash(apiBaseUrl);
      this.clock = clock;
      this.renewal = renewal;
   }

   public static HudSession open(Path gameDirectory, String fallbackBaseUrl) {
      return open(gameDirectory, fallbackBaseUrl, Clock.systemUTC(), Executors.newSingleThreadScheduledExecutor((task) -> {
         Thread thread = new Thread(task, "TgClientCore-Session");
         thread.setDaemon(true);
         return thread;
      }));
   }

   static HudSession open(Path gameDirectory, String fallbackBaseUrl, Clock clock, ScheduledExecutorService renewal) {
      Path handoff = gameDirectory.resolve(".tgclient").resolve("hud-session.json");
      LaunchHandoff launch = null;
      if (Files.isRegularFile(handoff, new LinkOption[0])) {
         try {
            launch = (LaunchHandoff)GSON.fromJson(Files.readString(handoff), LaunchHandoff.class);
         } catch (Exception var10) {
            LOGGER.warn("Ignoring an invalid TgClient HUD handoff");
         }
      }

      String baseUrl = launch != null && launch.apiBaseUrl != null && !launch.apiBaseUrl.isBlank() ? launch.apiBaseUrl : fallbackBaseUrl;
      HudSession session = new HudSession(baseUrl, clock, renewal);
      if (launch != null && launch.bootstrapToken != null && !launch.bootstrapToken.isBlank()) {
         session.exchange(launch.bootstrapToken);

         try {
            Files.deleteIfExists(handoff);
         } catch (IOException var9) {
         }
      }

      if (session.authenticated()) {
         Objects.requireNonNull(session);
         renewal.scheduleWithFixedDelay(session::refreshIfNeeded, 30L, 30L, TimeUnit.SECONDS);
      } else {
         renewal.shutdown();
      }

      return session;
   }

   public String apiBaseUrl() {
      return this.apiBaseUrl;
   }

   public boolean authenticated() {
      return this.token != null && this.expiresAt != null && this.expiresAt.isAfter(this.clock.instant());
   }

   public Optional<UUID> minecraftUuid() {
      return this.authenticated() ? Optional.ofNullable(this.minecraftUuid) : Optional.empty();
   }

   public boolean canEquipOwn() {
      return this.authenticated() && this.canEquipOwn;
   }

   public HttpRequest.Builder authorize(HttpRequest.Builder builder) {
      this.refreshIfNeeded();
      String current = this.authenticated() ? this.token : null;
      return current == null ? builder : builder.header("Authorization", "Bearer " + current);
   }

   private synchronized void exchange(String bootstrapToken) {
      try {
         String body = GSON.toJson(new BootstrapRequest(bootstrapToken));
         HttpRequest request = HttpRequest.newBuilder(URI.create(this.apiBaseUrl + "/api/v1/hud-sessions/exchange")).timeout(Duration.ofSeconds(10L)).header("Content-Type", "application/json").POST(BodyPublishers.ofString(body, StandardCharsets.UTF_8)).build();
         HttpResponse<String> response = this.http.send(request, BodyHandlers.ofString(StandardCharsets.UTF_8));
         if (response.statusCode() / 100 != 2) {
            LOGGER.info("Starting TgClient cosmetics in guest mode (HUD bootstrap rejected)");
            return;
         }

         SessionResponse value = (SessionResponse)GSON.fromJson((String)response.body(), SessionResponse.class);
         if (value == null || value.sessionToken == null || value.uuid == null) {
            LOGGER.warn("Starting TgClient cosmetics in guest mode (invalid HUD session response)");
            return;
         }

         Instant expiry = Instant.parse(value.expiresAt);
         UUID identity = UUID.fromString(value.uuid);
         if (value.sessionToken.isBlank() || !expiry.isAfter(this.clock.instant())) {
            return;
         }

         this.expiresAt = expiry;
         this.minecraftUuid = identity;
         this.token = value.sessionToken;
         this.canEquipOwn = Boolean.TRUE.equals(value.canEquipOwn);
      } catch (Exception var8) {
         LOGGER.info("Starting TgClient cosmetics in guest mode (session service unavailable)");
      }

   }

   private synchronized void refreshIfNeeded() {
      if (this.expiresAt != null && !this.expiresAt.isAfter(this.clock.instant())) {
         this.clear();
      } else if (this.token != null && this.expiresAt != null && !this.expiresAt.isAfter(this.clock.instant().plusSeconds(60L))) {
         try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(this.apiBaseUrl + "/api/v1/hud-sessions/refresh")).timeout(Duration.ofSeconds(10L)).header("Authorization", "Bearer " + this.token).POST(BodyPublishers.noBody()).build();
            HttpResponse<String> response = this.http.send(request, BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() / 100 != 2) {
               if (response.statusCode() == 401 || response.statusCode() == 403 || !this.expiresAt.isAfter(this.clock.instant())) {
                  this.clear();
               }

               return;
            }

            SessionResponse value = (SessionResponse)GSON.fromJson((String)response.body(), SessionResponse.class);
            if (value == null || value.sessionToken == null || value.sessionToken.isBlank() || value.uuid != null && !this.minecraftUuid.equals(UUID.fromString(value.uuid)) || !Instant.parse(value.expiresAt).isAfter(this.clock.instant())) {
               this.clear();
               return;
            }

            this.token = value.sessionToken;
            this.expiresAt = Instant.parse(value.expiresAt);
         } catch (Exception var4) {
            if (!this.expiresAt.isAfter(this.clock.instant())) {
               this.clear();
            }
         }

      }
   }

   public synchronized void clear() {
      this.renewal.shutdown();
      this.token = null;
      this.expiresAt = null;
      this.minecraftUuid = null;
      this.canEquipOwn = false;
   }

   private static String trimSlash(String value) {
      String result;
      for(result = value == null ? "" : value.trim(); result.endsWith("/"); result = result.substring(0, result.length() - 1)) {
      }

      return result;
   }

   private static record BootstrapRequest(String bootstrapToken) {
   }

   private static final class LaunchHandoff {
      String apiBaseUrl;
      String bootstrapToken;
   }

   private static final class SessionResponse {
      String sessionToken;
      String expiresAt;
      String uuid;
      Boolean canEquipOwn;
   }
}
