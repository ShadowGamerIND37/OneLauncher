package net.tgclient.core.provider;

import com.google.gson.Gson;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.function.Supplier;
import net.tgclient.core.data.Attach;
import net.tgclient.core.data.AuraCosmetic;
import net.tgclient.core.data.CapeCosmetic;
import net.tgclient.core.data.CatalogEntry;
import net.tgclient.core.data.EmoteCosmetic;
import net.tgclient.core.data.ModelCosmetic;
import net.tgclient.core.data.PetCosmetic;
import net.tgclient.core.data.PlayerCosmetics;
import net.tgclient.core.data.ShieldSkinCosmetic;
import net.tgclient.core.data.WingCosmetic;
import net.tgclient.core.session.HudSession;
import net.tgclient.model.AuraCosmeticDto;
import net.tgclient.model.CapeCosmeticDto;
import net.tgclient.model.EmoteCosmeticDto;
import net.tgclient.model.ModelCosmeticDto;
import net.tgclient.model.PetCosmeticDto;
import net.tgclient.model.PlayerCosmeticsBatchEntry;
import net.tgclient.model.PlayerCosmeticsBatchRequest;
import net.tgclient.model.PlayerCosmeticsBatchResponse;
import net.tgclient.model.PlayerCosmeticsDto;
import net.tgclient.model.PlayerCosmeticsLookupDto;
import net.tgclient.model.ShieldSkinDto;
import net.tgclient.model.WingCosmeticDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class HttpProvider implements CosmeticProvider {
   private static final Logger LOGGER = LoggerFactory.getLogger("tgclientcore");
   private static final int MAX_MEMORY_ASSETS = 512;
   private static final int MAX_ASSET_BYTES = 1048576;
   private final String baseUrl;
   private final boolean localMode;
   private final URI baseUri;
   private final HttpClient http;
   private final Semaphore assetAdmission;
   private volatile boolean closed;
   private final ExecutorService assetDownloads;
   private final Gson gson;
   private final ConcurrentHashMap<String, CompletableFuture<byte[]>> assetCache;
   private final ConcurrentHashMap<String, Long> assetRetryAfter;
   private final Map<PlayerCosmeticsDto, CompletableFuture<PlayerCosmetics>> resolved;
   private final Map<PlayerCosmeticsDto, Long> resolvedWeights;
   private final Map<String, String> assetTexts;
   private long textBytes;
   private final Path assetCacheDir;
   private final HudSession session;
   private volatile boolean cosmeticsEnabled;
   private volatile long assetEpoch;
   private final ThreadLocal<Long> resolutionEpoch;
   private final Set<CompletableFuture<?>> assetRequests;
   private final Set<InputStream> assetBodies;

   public synchronized void setCosmeticsEnabled(boolean enabled) {
      if (this.cosmeticsEnabled != enabled) {
         this.cosmeticsEnabled = enabled;
         ++this.assetEpoch;
         this.resolved.values().forEach((future) -> future.complete(null));
         this.resolved.clear();
         this.resolvedWeights.clear();
         this.assetCache.forEach((key, future) -> {
            if (!future.isDone() && this.assetCache.remove(key, future)) {
               future.complete(null);
            }

         });
         if (!enabled) {
            this.cancelAssetRequests();
         }

      }
   }

   private void cancelAssetRequests() {
      this.assetRequests.forEach((future) -> future.cancel(true));
      this.assetBodies.forEach((body) -> {
         try {
            body.close();
         } catch (IOException var2) {
         }

      });
   }

   public boolean supportsAppearanceSnapshot() {
      return true;
   }

   public CosmeticProvider.AppearanceSnapshot fetchAppearanceSnapshot(List<UUID> uuids, String etag) {
      if (uuids != null && !uuids.isEmpty()) {
         List<String> ids = new ArrayList(uuids.size());

         for(UUID uuid : uuids) {
            ids.add(uuid.toString());
         }

         List<String> var12 = ids.stream().distinct().sorted().toList();
         String var10000 = this.baseUrl;
         String url = var10000 + "/api/v1/cosmetics/snapshot?uuids=" + String.join(",", var12);
         HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(15L)).header("Accept", "application/json");
         if (etag != null && !etag.isBlank()) {
            builder.header("If-None-Match", etag);
         }

         try {
            HttpResponse<String> response = this.http.send(builder.GET().build(), BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() == 304) {
               return new CosmeticProvider.AppearanceSnapshot(true, etag, List.of(), 0);
            } else if (response.statusCode() / 100 != 2) {
               LOGGER.warn("HTTP {} polling appearance snapshot", response.statusCode());
               return null;
            } else {
               PlayerCosmeticsBatchResponse dto = (PlayerCosmeticsBatchResponse)this.gson.fromJson((String)response.body(), PlayerCosmeticsBatchResponse.class);
               if (dto != null && dto.players() != null) {
                  List<CosmeticProvider.PlayerResult> results = new ArrayList(dto.players().size());

                  for(PlayerCosmeticsBatchEntry entry : dto.players()) {
                     if (entry != null && entry.uuid() != null) {
                        results.add(this.playerResult(entry));
                     }
                  }

                  String newEtag = (String)response.headers().firstValue("etag").orElse(null);
                  return new CosmeticProvider.AppearanceSnapshot(false, newEtag, results, dto.refreshAfterSeconds());
               } else {
                  return null;
               }
            }
         } catch (Exception e) {
            LOGGER.warn("Failed to poll appearance snapshot from {}", url, e);
            return null;
         }
      } else {
         return null;
      }
   }

   public HttpProvider(String baseUrl) {
      this(baseUrl, (Path)null, (HudSession)null);
   }

   public HttpProvider(String baseUrl, Path assetCacheDir) {
      this(baseUrl, assetCacheDir, (HudSession)null);
   }

   public HttpProvider(String baseUrl, Path assetCacheDir, HudSession session) {
      this(baseUrl, assetCacheDir, session, true);
   }

   public HttpProvider(String baseUrl, Path assetCacheDir, HudSession session, boolean cosmeticsEnabled) {
      this.http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10L)).build();
      this.assetAdmission = new Semaphore(264);
      this.assetDownloads = new ThreadPoolExecutor(8, 8, 30L, TimeUnit.SECONDS, new ArrayBlockingQueue(264), (runnable) -> {
         Thread thread = new Thread(runnable, "TgClientCore-Asset");
         thread.setDaemon(true);
         return thread;
      });
      this.gson = new Gson();
      this.assetCache = new ConcurrentHashMap();
      this.assetRetryAfter = new ConcurrentHashMap();
      this.resolved = new LinkedHashMap(256, 0.75F, true);
      this.resolvedWeights = new HashMap();
      this.assetTexts = new LinkedHashMap(256, 0.75F, true);
      this.resolutionEpoch = new ThreadLocal();
      this.assetRequests = ConcurrentHashMap.newKeySet();
      this.assetBodies = ConcurrentHashMap.newKeySet();

      String b;
      for(b = baseUrl == null ? "" : baseUrl.trim(); b.endsWith("/"); b = b.substring(0, b.length() - 1)) {
      }

      URI parsed = b.isBlank() ? null : validateBackendUri(b);
      this.localMode = parsed == null;
      this.baseUrl = b;
      this.baseUri = parsed;
      if (this.localMode) {
         LOGGER.info("No TgClient backend configured - running in local mode (no network calls)");
      }
      this.assetCacheDir = assetCacheDir;
      this.session = session;
      this.cosmeticsEnabled = cosmeticsEnabled;
   }

   private static Attach attach(net.tgclient.model.Attach a) {
      return a == null ? Attach.BODY : Attach.of(a.name(), Attach.BODY);
   }

   private static <D, R> List<R> map(List<D> in, Function<D, R> parser) {
      if (in != null && !in.isEmpty()) {
         List<R> out = new ArrayList(in.size());

         for(D d : in) {
            try {
               out.add(parser.apply(d));
            } catch (Exception e) {
               LOGGER.warn("Skipping malformed cosmetic entry {}", d, e);
            }
         }

         return List.copyOf(out);
      } else {
         return List.of();
      }
   }

   public String baseUrl() {
      return this.baseUrl;
   }

   public PlayerCosmetics fetch(UUID uuid, String name) {
      if (!this.cosmeticsEnabled) {
         return PlayerCosmetics.emptyInstance();
      } else {
         String body = this.fetchEquippedJson(uuid);
         if (body == null) {
            return null;
         } else {
            PlayerCosmeticsDto dto = (PlayerCosmeticsDto)this.gson.fromJson(body, PlayerCosmeticsDto.class);
            return dto == null ? null : this.resolve(dto);
         }
      }
   }

   public CosmeticProvider.BatchResult fetchBatch(List<CosmeticProvider.PlayerRequest> players) {
      if (players != null && !players.isEmpty()) {
         if (players.size() > 100) {
            throw new IllegalArgumentException("Cosmetic resolve batches are limited to 100 players");
         } else if (this.localMode) {
            return new CosmeticProvider.BatchResult(List.of(), 120);
         } else {
            List<PlayerCosmeticsLookupDto> lookups = players.stream().map((playerx) -> new PlayerCosmeticsLookupDto(playerx.uuid(), playerx.knownRevision())).toList();
            PlayerCosmeticsBatchRequest payload = new PlayerCosmeticsBatchRequest(lookups);
            String url = this.baseUrl + "/api/v1/cosmetics/resolve";

            try {
               HttpRequest request = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(15L)).header("Accept", "application/json").header("Content-Type", "application/json").POST(BodyPublishers.ofString(this.gson.toJson(payload), StandardCharsets.UTF_8)).build();
               HttpResponse<String> response = this.http.send(request, BodyHandlers.ofString(StandardCharsets.UTF_8));
               LOGGER.debug("POST {} ({} players) -> HTTP {}", new Object[]{url, players.size(), response.statusCode()});
               if (response.statusCode() / 100 != 2) {
                  LOGGER.warn("HTTP {} resolving {} cosmetic snapshots", response.statusCode(), players.size());
                  return null;
               } else {
                  PlayerCosmeticsBatchResponse dto = (PlayerCosmeticsBatchResponse)this.gson.fromJson((String)response.body(), PlayerCosmeticsBatchResponse.class);
                  if (dto != null && dto.players() != null) {
                     Map<UUID, CosmeticProvider.PlayerRequest> requested = new HashMap();

                     for(CosmeticProvider.PlayerRequest player : players) {
                        requested.put(player.uuid(), player);
                     }

                     List<CosmeticProvider.PlayerResult> results = new ArrayList(dto.players().size());

                     for(PlayerCosmeticsBatchEntry entry : dto.players()) {
                        if (entry != null && entry.uuid() != null && requested.containsKey(entry.uuid())) {
                           results.add(this.playerResult(entry));
                        }
                     }

                     return new CosmeticProvider.BatchResult(results, dto.refreshAfterSeconds());
                  } else {
                     return null;
                  }
               }
            } catch (Exception e) {
               LOGGER.warn("Failed to resolve {} players from {}", new Object[]{players.size(), url, e});
               return null;
            }
         }
      } else {
         return new CosmeticProvider.BatchResult(List.of(), 120);
      }
   }

   private PlayerCosmetics resolve(PlayerCosmeticsDto dto) {
      return new PlayerCosmetics(map(dto.hats(), this::model), map(dto.face(), this::model), map(dto.arm(), this::model), map(dto.boots(), this::model), map(dto.back(), this::model), map(dto.shields(), this::shieldSkin), map(dto.wings(), this::wing), dto.cape() == null ? null : this.cape(dto.cape()), map(dto.pets(), this::pet), map(dto.auras(), this::aura), map(dto.emotes(), this::emote));
   }

   private CosmeticProvider.PlayerResult playerResult(PlayerCosmeticsBatchEntry entry) {
      Supplier<CompletableFuture<PlayerCosmetics>> deferred = !entry.unchanged() && this.cosmeticsEnabled && entry.cosmetics() != null ? () -> this.resolveAsync(entry.cosmetics()) : null;
      return new CosmeticProvider.PlayerResult(entry.uuid(), entry.revision(), entry.active(), entry.unchanged(), entry.skin(), entry.mojangCape(), entry.appearanceRevision(), !entry.unchanged() && !this.cosmeticsEnabled ? PlayerCosmetics.emptyInstance() : null, (CompletableFuture)null, deferred);
   }

   private synchronized CompletableFuture<PlayerCosmetics> resolveAsync(PlayerCosmeticsDto dto) {
      CompletableFuture<PlayerCosmetics> existing = (CompletableFuture)this.resolved.get(dto);
      if (existing != null) {
         return existing;
      } else if (!this.closed && this.cosmeticsEnabled && this.assetAdmission.tryAcquire()) {
         CompletableFuture<PlayerCosmetics> result = new CompletableFuture();
         this.resolved.put(dto, result);
         long epoch = this.assetEpoch;
         this.assetDownloads.execute(() -> {
            this.resolutionEpoch.set(epoch);
            boolean var38 = false;

            label579: {
               label580: {
                  try {
                     var38 = true;
                     Set<String> refs = new HashSet();
                     collectAssetRefs(dto, refs);
                     long weight = 512L + (long)this.gson.toJson(dto).length() * 2L;

                     for(String ref : refs) {
                        byte[] bytes = !this.closed && epoch == this.assetEpoch && this.cosmeticsEnabled ? this.fetchBytes(ref) : null;
                        if (bytes == null) {
                           result.complete(null);
                           var38 = false;
                           break label579;
                        }

                        weight += (long)bytes.length * 3L;
                     }

                     synchronized(this) {
                        if (this.resolved.get(dto) == result) {
                           this.resolvedWeights.put(dto, weight);
                        }
                     }

                     PlayerCosmetics cosmetics = !this.closed && epoch == this.assetEpoch && this.cosmeticsEnabled ? this.resolve(dto) : null;
                     result.complete(!this.closed && epoch == this.assetEpoch && this.cosmeticsEnabled ? cosmetics : null);
                     var38 = false;
                     break label580;
                  } catch (RuntimeException var44) {
                     result.complete(null);
                     var38 = false;
                  } finally {
                     if (var38) {
                        this.resolutionEpoch.remove();
                        synchronized(this) {
                           if (result.getNow(null) == null && this.resolved.remove(dto, result)) {
                              this.resolvedWeights.remove(dto);
                           }

                           long retained = this.resolvedWeights.values().stream().mapToLong(Long::longValue).sum();

                           while(this.resolved.size() > 256 || retained > 67108864L) {
                              Iterator<Map.Entry<PlayerCosmeticsDto, CompletableFuture<PlayerCosmetics>>> iterator = this.resolved.entrySet().iterator();
                              boolean removed = false;

                              while(iterator.hasNext()) {
                                 Map.Entry<PlayerCosmeticsDto, CompletableFuture<PlayerCosmetics>> entry = (Map.Entry)iterator.next();
                                 if (((CompletableFuture)entry.getValue()).isDone()) {
                                    Long removedWeight = (Long)this.resolvedWeights.remove(entry.getKey());
                                    retained -= removedWeight == null ? 0L : removedWeight;
                                    iterator.remove();
                                    removed = true;
                                    break;
                                 }
                              }

                              if (!removed) {
                                 break;
                              }
                           }
                        }

                        this.assetAdmission.release();
                     }
                  }

                  this.resolutionEpoch.remove();
                  synchronized(this) {
                     if (result.getNow(null) == null && this.resolved.remove(dto, result)) {
                        this.resolvedWeights.remove(dto);
                     }

                     long retained = this.resolvedWeights.values().stream().mapToLong(Long::longValue).sum();

                     while(this.resolved.size() > 256 || retained > 67108864L) {
                        Iterator<Map.Entry<PlayerCosmeticsDto, CompletableFuture<PlayerCosmetics>>> iterator = this.resolved.entrySet().iterator();
                        boolean removed = false;

                        while(iterator.hasNext()) {
                           Map.Entry<PlayerCosmeticsDto, CompletableFuture<PlayerCosmetics>> entry = (Map.Entry)iterator.next();
                           if (((CompletableFuture)entry.getValue()).isDone()) {
                              Long removedWeight = (Long)this.resolvedWeights.remove(entry.getKey());
                              retained -= removedWeight == null ? 0L : removedWeight;
                              iterator.remove();
                              removed = true;
                              break;
                           }
                        }

                        if (!removed) {
                           break;
                        }
                     }
                  }

                  this.assetAdmission.release();
                  return;
               }

               this.resolutionEpoch.remove();
               synchronized(this) {
                  if (result.getNow(null) == null && this.resolved.remove(dto, result)) {
                     this.resolvedWeights.remove(dto);
                  }

                  long retained = this.resolvedWeights.values().stream().mapToLong(Long::longValue).sum();

                  while(this.resolved.size() > 256 || retained > 67108864L) {
                     Iterator<Map.Entry<PlayerCosmeticsDto, CompletableFuture<PlayerCosmetics>>> iterator = this.resolved.entrySet().iterator();
                     boolean removed = false;

                     while(iterator.hasNext()) {
                        Map.Entry<PlayerCosmeticsDto, CompletableFuture<PlayerCosmetics>> entry = (Map.Entry)iterator.next();
                        if (((CompletableFuture)entry.getValue()).isDone()) {
                           Long removedWeight = (Long)this.resolvedWeights.remove(entry.getKey());
                           retained -= removedWeight == null ? 0L : removedWeight;
                           iterator.remove();
                           removed = true;
                           break;
                        }
                     }

                     if (!removed) {
                        break;
                     }
                  }
               }

               this.assetAdmission.release();
               return;
            }

            this.resolutionEpoch.remove();
            synchronized(this) {
               if (result.getNow(null) == null && this.resolved.remove(dto, result)) {
                  this.resolvedWeights.remove(dto);
               }

               long retained = this.resolvedWeights.values().stream().mapToLong(Long::longValue).sum();

               while(this.resolved.size() > 256 || retained > 67108864L) {
                  Iterator<Map.Entry<PlayerCosmeticsDto, CompletableFuture<PlayerCosmetics>>> iterator = this.resolved.entrySet().iterator();
                  boolean removed = false;

                  while(iterator.hasNext()) {
                     Map.Entry<PlayerCosmeticsDto, CompletableFuture<PlayerCosmetics>> entry = (Map.Entry)iterator.next();
                     if (((CompletableFuture)entry.getValue()).isDone()) {
                        Long removedWeight = (Long)this.resolvedWeights.remove(entry.getKey());
                        retained -= removedWeight == null ? 0L : removedWeight;
                        iterator.remove();
                        removed = true;
                        break;
                     }
                  }

                  if (!removed) {
                     break;
                  }
               }
            }

            this.assetAdmission.release();
         });
         return result;
      } else {
         return CompletableFuture.completedFuture(null);
      }
   }

   public synchronized void close() {
      this.closed = true;
      this.cancelAssetRequests();
      this.resolved.values().forEach((future) -> future.complete(null));
      this.resolved.clear();
      this.resolvedWeights.clear();
      this.assetTexts.clear();
      this.textBytes = 0L;
      this.assetDownloads.shutdownNow();
      this.http.shutdownNow();
      this.assetCache.clear();
      this.assetRetryAfter.clear();
   }

   private static void collectAssetRefs(PlayerCosmeticsDto dto, Set<String> refs) {
      collectModels(dto.hats(), refs);
      collectModels(dto.face(), refs);
      collectModels(dto.arm(), refs);
      collectModels(dto.boots(), refs);
      collectModels(dto.back(), refs);
      if (dto.shields() != null) {
         dto.shields().forEach((value) -> add(refs, value.model(), value.texture(), value.animation()));
      }

      if (dto.wings() != null) {
         dto.wings().forEach((value) -> add(refs, value.model(), value.texture(), value.animation()));
      }

      if (dto.cape() != null) {
         add(refs, dto.cape().texture());
      }

      if (dto.pets() != null) {
         dto.pets().forEach((value) -> add(refs, value.model(), value.texture(), value.animation()));
      }

      if (dto.auras() != null) {
         dto.auras().forEach((value) -> add(refs, value.model(), value.texture(), value.animation()));
      }

      if (dto.emotes() != null) {
         dto.emotes().forEach((value) -> add(refs, value.animation()));
      }

   }

   private static void collectModels(List<ModelCosmeticDto> values, Set<String> refs) {
      if (values != null) {
         values.forEach((value) -> add(refs, value.model(), value.texture()));
      }

   }

   private static void add(Set<String> refs, String... values) {
      for(String value : values) {
         if (value != null && !value.isBlank() && !value.trim().startsWith("{")) {
            refs.add(value.trim());
         }
      }

   }

   public void heartbeat(UUID uuid, String username, boolean onlineAccount, String server) {
      if (uuid != null && username != null && !this.localMode) {
         String badgeUrl = this.baseUrl + "/api/tgclient/presence";

         try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(badgeUrl)).timeout(Duration.ofSeconds(10L)).header("Content-Type", "application/json").POST(BodyPublishers.ofString(this.gson.toJson(Map.of("uuid", uuid.toString(), "username", username)), StandardCharsets.UTF_8)).build();
            HttpResponse<Void> response = this.http.send(request, BodyHandlers.discarding());
            LOGGER.debug("POST {} -> HTTP {}", badgeUrl, response.statusCode());
         } catch (Exception e) {
            LOGGER.warn("Failed to send badge presence to {}", badgeUrl, e);
         }

         if (this.session != null && this.session.authenticated()) {
            Optional var10000 = this.session.minecraftUuid();
            Objects.requireNonNull(uuid);
            if (!var10000.filter(uuid::equals).isEmpty()) {
               String url = this.baseUrl + "/api/v1/hud-sessions/heartbeat";
               String body = this.gson.toJson(new HeartbeatDto(server));

               try {
                  HttpRequest request = this.session.authorize(HttpRequest.newBuilder(URI.create(url))).timeout(Duration.ofSeconds(10L)).header("Content-Type", "application/json").POST(BodyPublishers.ofString(body, StandardCharsets.UTF_8)).build();
                  HttpResponse<Void> response = this.http.send(request, BodyHandlers.discarding());
                  LOGGER.debug("POST {} -> HTTP {}", url, response.statusCode());
               } catch (Exception e) {
                  LOGGER.warn("Failed to send heartbeat to {}", url, e);
               }

               return;
            }
         }

      }
   }

   public List<CatalogEntry> catalog() {
      if (!this.cosmeticsEnabled || this.localMode) {
         return List.of();
      } else {
         String url = this.baseUrl + "/api/v1/store/catalog";

         try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(15L)).header("Accept", "application/json").GET().build();
            HttpResponse<String> response = this.http.send(request, BodyHandlers.ofString(StandardCharsets.UTF_8));
            LOGGER.debug("GET {} -> HTTP {} : {}", new Object[]{url, response.statusCode(), response.body()});
            if (response.statusCode() / 100 != 2) {
               LOGGER.warn("HTTP {} fetching catalog", response.statusCode());
               return null;
            } else {
               CatalogDto catalog = (CatalogDto)this.gson.fromJson((String)response.body(), CatalogDto.class);
               return catalog != null && catalog.cosmetics != null ? List.copyOf(catalog.cosmetics) : List.of();
            }
         } catch (Exception e) {
            LOGGER.warn("Failed to fetch catalog from {}", url, e);
            return null;
         }
      }
   }

   public Set<String> owned(UUID uuid) {
      CosmeticProvider.Ownership result = this.ownership(uuid);
      return result == null ? null : result.ids();
   }

   public CosmeticProvider.Ownership ownership(UUID uuid) {
      if (this.cosmeticsEnabled && !this.localMode && this.session != null && this.session.authenticated()) {
         Optional var10000 = this.session.minecraftUuid();
         Objects.requireNonNull(uuid);
         if (!var10000.filter(uuid::equals).isEmpty()) {
            String url = this.baseUrl + "/api/v1/hud-sessions/me";

            try {
               HttpRequest request = this.session.authorize(HttpRequest.newBuilder(URI.create(url))).timeout(Duration.ofSeconds(15L)).header("Accept", "application/json").GET().build();
               HttpResponse<String> response = this.http.send(request, BodyHandlers.ofString(StandardCharsets.UTF_8));
               LOGGER.debug("GET {} -> HTTP {}", url, response.statusCode());
               if (response.statusCode() != 404 && response.statusCode() != 401 && response.statusCode() != 403) {
                  if (response.statusCode() / 100 != 2) {
                     LOGGER.warn("HTTP {} fetching owned for {}", response.statusCode(), uuid);
                     return null;
                  }

                  OwnedDto dto = (OwnedDto)this.gson.fromJson((String)response.body(), OwnedDto.class);
                  if (dto != null && dto.owned != null) {
                     return new CosmeticProvider.Ownership(Set.copyOf(dto.owned), dto.ownedCosmetics == null ? List.of() : dto.ownedCosmetics);
                  }

                  return null;
               }

               return new CosmeticProvider.Ownership(Set.of(), List.of());
            } catch (Exception e) {
               LOGGER.warn("Failed to fetch owned for {} from {}", new Object[]{uuid, url, e});
               return null;
            }
         }
      }

      return new CosmeticProvider.Ownership(Set.of(), List.of());
   }

   public boolean canEquipOwn() {
      return this.cosmeticsEnabled && this.session != null && this.session.canEquipOwn();
   }

   public boolean replaceLoadout(Set<String> cosmeticIds) {
      if (!this.canEquipOwn() || this.localMode) {
         return false;
      } else {
         String url = this.baseUrl + "/api/v1/hud-sessions/loadout";

         try {
            List<LoadoutEntry> entries = cosmeticIds.stream().sorted().map(LoadoutEntry::new).toList();
            HttpRequest request = this.session.authorize(HttpRequest.newBuilder(URI.create(url))).timeout(Duration.ofSeconds(15L)).header("Content-Type", "application/json").PUT(BodyPublishers.ofString(this.gson.toJson(new LoadoutRequest(entries)), StandardCharsets.UTF_8)).build();
            HttpResponse<Void> response = this.http.send(request, BodyHandlers.discarding());
            return response.statusCode() / 100 == 2;
         } catch (Exception e) {
            LOGGER.warn("Failed to replace the authenticated HUD loadout", e);
            return false;
         }
      }
   }

   private String fetchEquippedJson(UUID uuid) {
      String var10000 = this.baseUrl;
      String url = var10000 + "/users/" + String.valueOf(uuid) + "/cosmetics";

      try {
         HttpRequest request = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(15L)).header("Accept", "application/json").GET().build();
         HttpResponse<String> response = this.http.send(request, BodyHandlers.ofString(StandardCharsets.UTF_8));
         LOGGER.debug("GET {} -> HTTP {} : {}", new Object[]{url, response.statusCode(), response.body()});
         if (response.statusCode() == 404) {
            return null;
         } else if (response.statusCode() / 100 != 2) {
            LOGGER.warn("HTTP {} fetching cosmetics for {}", response.statusCode(), uuid);
            return null;
         } else {
            return (String)response.body();
         }
      } catch (Exception e) {
         LOGGER.warn("Failed to fetch cosmetics for {} from {}", new Object[]{uuid, url, e});
         return null;
      }
   }

   private ModelCosmetic model(ModelCosmeticDto o) {
      return new ModelCosmetic(o.id(), this.fetchText(o.model()), this.fetchBytes(o.texture()), attach(o.attach()), o.flags());
   }

   private ShieldSkinCosmetic shieldSkin(ShieldSkinDto o) {
      return new ShieldSkinCosmetic(o.id(), this.fetchText(o.model()), this.fetchBytes(o.texture()), this.fetchText(o.animation()), o.flags());
   }

   private WingCosmetic wing(WingCosmeticDto o) {
      return new WingCosmetic(o.id(), this.fetchText(o.model()), this.fetchBytes(o.texture()), this.fetchText(o.animation()), attach(o.attach()), o.anim(), o.flags());
   }

   private CapeCosmetic cape(CapeCosmeticDto o) {
      return new CapeCosmetic(o.id(), this.fetchBytes(o.texture()), o.mspf());
   }

   private PetCosmetic pet(PetCosmeticDto o) {
      return new PetCosmetic(o.id(), this.fetchText(o.model()), this.fetchBytes(o.texture()), o.textureSource(), this.fetchText(o.animation()), o.behaviour(), (float)o.scale(), (float)o.offsetX(), (float)o.offsetY(), (float)o.offsetZ(), o.flags());
   }

   private AuraCosmetic aura(AuraCosmeticDto o) {
      return new AuraCosmetic(o.id(), this.fetchText(o.model()), this.fetchBytes(o.texture()), this.fetchText(o.animation()), o.style(), (float)o.height(), (float)o.spinSpeed(), (float)o.offsetX(), (float)o.offsetY(), (float)o.offsetZ(), o.flags());
   }

   private EmoteCosmetic emote(EmoteCosmeticDto o) {
      return new EmoteCosmetic(o.id(), this.fetchText(o.animation()), o.keybind());
   }

   public byte[] assetBytes(String url) {
      return this.cosmeticsEnabled ? this.fetchBytes(url) : null;
   }

   public String assetText(String url) {
      return this.cosmeticsEnabled ? this.fetchText(url) : null;
   }

   private String fetchText(String ref) {
      if (ref != null && !ref.isBlank()) {
         String trimmed = ref.trim();
         if (trimmed.startsWith("{")) {
            return trimmed;
         } else {
            byte[] bytes = this.fetchBytes(trimmed);
            if (bytes == null) {
               return null;
            } else {
               String hash = contentHash(trimmed);
               synchronized(this) {
                  String text = (String)this.assetTexts.get(hash);
                  if (text != null) {
                     return text;
                  } else {
                     text = new String(bytes, StandardCharsets.UTF_8);
                     this.assetTexts.put(hash, text);
                     this.textBytes += (long)text.length() * 2L;
                     Iterator<Map.Entry<String, String>> iterator = this.assetTexts.entrySet().iterator();

                     while(this.textBytes > 33554432L && iterator.hasNext()) {
                        this.textBytes -= (long)((String)((Map.Entry)iterator.next()).getValue()).length() * 2L;
                        iterator.remove();
                     }

                     return text;
                  }
               }
            }
         }
      } else {
         return null;
      }
   }

   private byte[] fetchBytes(String ref) {
      if (!this.closed && this.cosmeticsEnabled && ref != null && !ref.isBlank()) {
         String url = ref.trim();
         if (this.localMode && (url.startsWith("http://") || url.startsWith("https://"))) {
            return null;
         }

         String key;
         try {
            this.validateAssetUri(url);
            key = contentHash(url);
            if (key == null) {
               return null;
            }
         } catch (IllegalArgumentException var21) {
            return null;
         }

         Long resolving = (Long)this.resolutionEpoch.get();
         long epoch = resolving == null ? this.assetEpoch : resolving;
         CompletableFuture<byte[]> created = new CompletableFuture();
         CompletableFuture<byte[]> existing;
         synchronized(this) {
            if (!this.currentAssetEpoch(epoch) || (Long)this.assetRetryAfter.getOrDefault(key, 0L) > System.nanoTime()) {
               return null;
            }

            existing = (CompletableFuture)this.assetCache.putIfAbsent(key, created);
         }

         CompletableFuture<byte[]> future = existing == null ? created : existing;
         if (existing == null) {
            try {
               byte[] fetched = this.readDisk(url);
               boolean downloaded = fetched == null;
               if (fetched == null) {
                  fetched = this.download(url, epoch);
               }

               if (fetched == null) {
                  throw new IllegalStateException("Asset download returned no data");
               }

               String expectedHash = contentHash(url);
               if (expectedHash == null) {
                  throw new IllegalArgumentException("Asset URL is not content-addressed");
               }

               if (!expectedHash.equals(sha256(fetched))) {
                  throw new IllegalStateException("Asset bytes do not match their content hash");
               }

               if (downloaded) {
                  this.writeDisk(url, fetched);
               }

               synchronized(this) {
                  if (this.currentAssetEpoch(epoch)) {
                     created.complete(fetched);
                     this.assetRetryAfter.remove(key);
                     this.trimAssetMemory(key);
                  } else {
                     created.complete(null);
                     this.assetCache.remove(key, created);
                  }
               }
            } catch (Exception var19) {
               Exception failure = var19;
               synchronized(this) {
                  if (this.currentAssetEpoch(epoch) && !(failure instanceof CancellationException) && !Thread.currentThread().isInterrupted()) {
                     if (this.assetRetryAfter.size() >= 512) {
                        this.assetRetryAfter.clear();
                     }

                     this.assetRetryAfter.put(key, System.nanoTime() + TimeUnit.SECONDS.toNanos(30L));
                  }

                  created.complete(null);
                  this.assetCache.remove(key, created);
               }
            }
         }

         try {
            byte[] bytes = (byte[])future.join();
            return this.currentAssetEpoch(epoch) ? bytes : null;
         } catch (CompletionException failed) {
            LOGGER.warn("Failed to resolve asset {}", url, failed.getCause());
            return null;
         }
      } else {
         return null;
      }
   }

   private boolean currentAssetEpoch(long epoch) {
      return !this.closed && this.cosmeticsEnabled && this.assetEpoch == epoch;
   }

   private byte[] download(String url, long epoch) {
      try {
         URI uri = this.validateAssetUri(url);
         HttpRequest request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(15L)).GET().build();
         CompletableFuture<HttpResponse<InputStream>> pending;
         synchronized(this) {
            if (!this.currentAssetEpoch(epoch)) {
               return null;
            }

            pending = this.http.sendAsync(request, BodyHandlers.ofInputStream());
            this.assetRequests.add(pending);
         }

         HttpResponse<InputStream> response;
         try {
            response = (HttpResponse)pending.join();
         } finally {
            this.assetRequests.remove(pending);
         }

         if (response.statusCode() / 100 != 2) {
            ((InputStream)response.body()).close();
            LOGGER.warn("HTTP {} fetching asset {}", response.statusCode(), url);
            return null;
         } else {
            InputStream body = (InputStream)response.body();

            byte[] var34;
            label277: {
               try {
                  synchronized(this) {
                     if (!this.currentAssetEpoch(epoch)) {
                        var34 = null;
                        break label277;
                     }

                     this.assetBodies.add(body);
                  }

                  try {
                     byte[] bytes = body.readNBytes(1048577);
                     if (bytes.length > 1048576) {
                        throw new IllegalArgumentException("Asset exceeds 1048576 bytes");
                     }

                     var34 = bytes;
                  } finally {
                     this.assetBodies.remove(body);
                  }
               } catch (Throwable var31) {
                  if (body != null) {
                     try {
                        body.close();
                     } catch (Throwable var27) {
                        var31.addSuppressed(var27);
                     }
                  }

                  throw var31;
               }

               if (body != null) {
                  body.close();
               }

               return var34;
            }

            if (body != null) {
               body.close();
            }

            return var34;
         }
      } catch (Exception e) {
         if (this.currentAssetEpoch(epoch) && !Thread.currentThread().isInterrupted()) {
            LOGGER.warn("Failed to fetch asset {}", url, e);
         }

         return null;
      }
   }

   private byte[] readDisk(String url) {
      Path target = this.diskPath(url);
      if (target != null && Files.isRegularFile(target, new LinkOption[0])) {
         try {
            if (Files.size(target) > 1048576L) {
               return null;
            } else {
               byte[] bytes = Files.readAllBytes(target);
               if (!target.getFileName().toString().equals(sha256(bytes))) {
                  LOGGER.warn("Discarding corrupt cached asset {}", target);
                  Files.deleteIfExists(target);
                  return null;
               } else {
                  return bytes;
               }
            }
         } catch (Exception e) {
            LOGGER.debug("Could not read cached asset {}", target, e);
            return null;
         }
      } else {
         return null;
      }
   }

   private void writeDisk(String url, byte[] bytes) {
      Path target = this.diskPath(url);
      if (target != null) {
         Path temporary = null;

         try {
            Files.createDirectories(this.assetCacheDir);
            temporary = Files.createTempFile(this.assetCacheDir, ".asset-", ".tmp");
            Files.write(temporary, bytes, new OpenOption[0]);

            try {
               Files.move(temporary, target, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException var15) {
               Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
            }
         } catch (Exception e) {
            LOGGER.debug("Could not persist cached asset {}", target, e);
         } finally {
            if (temporary != null) {
               try {
                  Files.deleteIfExists(temporary);
               } catch (Exception var14) {
               }
            }

         }

      }
   }

   private Path diskPath(String url) {
      if (this.assetCacheDir == null) {
         return null;
      } else {
         String hash = contentHash(url);
         return hash == null ? null : this.assetCacheDir.resolve(hash);
      }
   }

   private static String contentHash(String url) {
      URI uri;
      try {
         uri = URI.create(url);
      } catch (IllegalArgumentException var5) {
         return null;
      }

      String path = uri.getPath();
      if (path == null) {
         return null;
      } else {
         int slash = path.lastIndexOf(47);
         String hash = slash >= 0 ? path.substring(slash + 1) : path;
         return !hash.matches("[0-9a-fA-F]{64}") ? null : hash.toLowerCase(Locale.ROOT);
      }
   }

   private static URI validateBackendUri(String value) {
      URI uri;
      try {
         uri = URI.create(value);
      } catch (IllegalArgumentException malformed) {
         throw new IllegalArgumentException("Invalid TgClient backend URL", malformed);
      }

      if (uri.getHost() != null && uri.getUserInfo() == null && uri.getFragment() == null && uri.getQuery() == null && ("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme()) && isLoopback(uri.getHost()))) {
         return uri;
      } else {
         throw new IllegalArgumentException("Backend URL must use HTTPS (HTTP is allowed only for local development)");
      }
   }

   private URI validateAssetUri(String value) {
      URI uri = URI.create(value);
      if (this.baseUri != null && sameOrigin(this.baseUri, uri) && uri.getUserInfo() == null && uri.getFragment() == null) {
         return uri;
      } else {
         throw new IllegalArgumentException("Asset URL must use the configured backend origin");
      }
   }

   private static boolean sameOrigin(URI first, URI second) {
      return first.getScheme() != null && first.getScheme().equalsIgnoreCase(second.getScheme()) && first.getHost() != null && first.getHost().equalsIgnoreCase(second.getHost()) && effectivePort(first) == effectivePort(second);
   }

   private static int effectivePort(URI uri) {
      if (uri.getPort() >= 0) {
         return uri.getPort();
      } else {
         return "https".equalsIgnoreCase(uri.getScheme()) ? 443 : 80;
      }
   }

   private static boolean isLoopback(String host) {
      return "localhost".equalsIgnoreCase(host) || "127.0.0.1".equals(host) || "::1".equals(host) || "[::1]".equals(host);
   }

   private synchronized void trimAssetMemory(String currentUrl) {
      int excess = this.assetCache.size() - 512;
      long bytes = 0L;

      for(CompletableFuture<byte[]> future : this.assetCache.values()) {
         byte[] value = (byte[])future.getNow(null);
         if (value != null) {
            bytes += (long)value.length;
         }
      }

      if (excess > 0 || bytes > 67108864L) {
         for(Map.Entry<String, CompletableFuture<byte[]>> entry : this.assetCache.entrySet()) {
            if (excess <= 0 && bytes <= 67108864L) {
               break;
            }

            if (!((String)entry.getKey()).equals(currentUrl) && ((CompletableFuture)entry.getValue()).isDone() && this.assetCache.remove(entry.getKey(), entry.getValue())) {
               --excess;
               byte[] value = (byte[])((CompletableFuture)entry.getValue()).getNow(null);
               if (value != null) {
                  bytes -= (long)value.length;
               }
            }
         }

      }
   }

   private static String sha256(byte[] bytes) {
      try {
         return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
      } catch (Exception impossible) {
         throw new IllegalStateException("SHA-256 is unavailable", impossible);
      }
   }

   private static record HeartbeatDto(String server) {
   }

   private static final class OwnedDto {
      List<CatalogEntry> ownedCosmetics;
      List<String> owned;
   }

   private static final class CatalogDto {
      List<CatalogEntry> cosmetics;
   }

   private static record LoadoutEntry(String cosmeticId) {
   }

   private static record LoadoutRequest(List<LoadoutEntry> entries) {
   }
}
