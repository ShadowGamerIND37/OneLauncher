package net.tgclient.core.analytics;

import com.google.gson.Gson;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public final class PartnerTraffic {
   private static final Gson JSON = new Gson();
   private final String baseUrl;
   private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5L)).build();
   private final ThreadPoolExecutor worker;
   private List<Partner> partners;
   private long catalogExpires;
   private Attempt pending;
   private boolean launchConsumed;

   public PartnerTraffic(String baseUrl) {
      this.worker = new ThreadPoolExecutor(1, 1, 30L, TimeUnit.SECONDS, new ArrayBlockingQueue(32), (task) -> {
         Thread thread = new Thread(task, "TgClient-PartnerTraffic");
         thread.setDaemon(true);
         return thread;
      }, new ThreadPoolExecutor.DiscardPolicy());
      this.partners = List.of();
      this.baseUrl = baseUrl.replaceAll("/+$", "");
      this.worker.allowCoreThreadTimeOut(true);
   }

   public synchronized void click(String host, int port, String name, UUID player) {
      this.launchConsumed = true;
      this.pending = null;
      if (player != null && name != null && name.startsWith("§6★ §f")) {
         this.pending = new Attempt(host, port, player, "multiplayer", 0);
         this.submit(this.pending, "click");
      }
   }

   public synchronized void attempt(String host, int port, UUID player) {
      Attempt selected = this.pending;
      this.pending = null;
      if (selected != null && !selected.attempted && selected.matches(host, port, player)) {
         this.pending = selected;
      } else if (!this.launchConsumed && player != null && host.equalsIgnoreCase(System.getProperty("tgclient.partner.address", "")) && port == Integer.getInteger("tgclient.partner.port", 25565)) {
         int id = Integer.getInteger("tgclient.partner.id", 0);
         if (id > 0) {
            this.pending = new Attempt(host, port, player, "launcher", id);
         }
      }

      this.launchConsumed = true;
      if (this.pending != null) {
         this.pending.attempted = true;
         this.submit(this.pending, "attempt");
      }

   }

   public synchronized void joined(String host, int port, UUID player) {
      Attempt selected = this.pending;
      this.pending = null;
      if (selected != null && selected.attempted && selected.matches(host, port, player)) {
         this.submit(selected, "join");
      }

   }

   private void submit(Attempt attempt, String kind) {
      this.worker.execute(() -> {
         try {
            if (attempt.partnerId == 0) {
               if (System.nanoTime() >= this.catalogExpires) {
                  HttpRequest request = HttpRequest.newBuilder(URI.create(this.baseUrl + "/api/partners/multiplayer")).timeout(Duration.ofSeconds(5L)).GET().build();
                  HttpResponse<String> response = this.http.send(request, BodyHandlers.ofString());
                  if (response.statusCode() != 200) {
                     return;
                  }

                  Catalog catalog = (Catalog)JSON.fromJson((String)response.body(), Catalog.class);
                  if (catalog == null || catalog.data == null) {
                     return;
                  }

                  this.partners = catalog.data;
                  this.catalogExpires = System.nanoTime() + TimeUnit.MINUTES.toNanos(10L);
               }

               attempt.partnerId = this.partners.stream().filter((partner) -> partner.serverIp != null && partner.serverIp.equalsIgnoreCase(attempt.host) && partner.serverPort == attempt.port).mapToInt((partner) -> partner.id).findFirst().orElse(0);
            }

            if (attempt.partnerId <= 0) {
               return;
            }

            String body = JSON.toJson(new Batch(List.of(new Event(attempt.id, attempt.partnerId, attempt.placement, kind, attempt.player.toString()))));
            HttpRequest request = HttpRequest.newBuilder(URI.create(this.baseUrl + "/api/partners/traffic/events")).timeout(Duration.ofSeconds(5L)).header("Content-Type", "application/json").POST(BodyPublishers.ofString(body)).build();

            for(int retry = 0; retry < 2; ++retry) {
               try {
                  int status = this.http.send(request, BodyHandlers.discarding()).statusCode();
                  if (status < 500) {
                     return;
                  }
               } catch (IOException var7) {
               }
            }
         } catch (InterruptedException var8) {
            Thread.currentThread().interrupt();
         } catch (Exception var9) {
         }

      });
   }

   private static final class Attempt {
      final String id = UUID.randomUUID().toString();
      final String host;
      final int port;
      final UUID player;
      final String placement;
      final long started = System.nanoTime();
      volatile int partnerId;
      boolean attempted;

      Attempt(String host, int port, UUID player, String placement, int partnerId) {
         this.host = host;
         this.port = port;
         this.player = player;
         this.placement = placement;
         this.partnerId = partnerId;
      }

      boolean matches(String host, int port, UUID player) {
         return this.host.equalsIgnoreCase(host) && this.port == port && this.player.equals(player) && System.nanoTime() - this.started < TimeUnit.MINUTES.toNanos(2L);
      }
   }

   private static record Partner(int id, String serverIp, int serverPort) {
   }

   private static record Catalog(List<Partner> data) {
   }

   private static record Event(String attemptId, int partnerId, String placement, String kind, String playerUuid) {
   }

   private static record Batch(List<Event> events) {
   }
}
