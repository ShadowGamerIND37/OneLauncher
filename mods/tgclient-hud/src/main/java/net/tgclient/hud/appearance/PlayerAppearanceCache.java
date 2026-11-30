package net.tgclient.hud.appearance;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Clock;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import javax.imageio.ImageIO;

public final class PlayerAppearanceCache<T> implements AutoCloseable {
   public static final long SUCCESS_TTL_MILLIS = 900000L;
   public static final long NOT_FOUND_TTL_MILLIS = 900000L;
   public static final long TRANSIENT_TTL_MILLIS = 60000L;
   public static final int MAX_TEXTURE_BYTES = 25600;
   public static final int MAX_ENTRIES = 2048;
   public static final int MAX_DISK_FILES = 8192;
   public static final long MAX_DISK_BYTES = 134217728L;
   private static final String CDN_ROOT = "https://files.tgclient.net/textures/";
   private static final byte[] PNG_SIGNATURE = new byte[]{-119, 80, 78, 71, 13, 10, 26, 10};
   private final Path cacheDirectory;
   private final UuidEligibility eligibility;
   private final TextureRegistrar<T> registrar;
   private final HttpFetcher fetcher;
   private final UuidAssetResolver assetResolver;
   private final TextureReleaser textureReleaser;
   private final Clock clock;
   private final ExecutorService executor;
   private final Map<UUID, Entry<T>> entries;
   private final AtomicLong generation;
   private final AtomicBoolean evictionScheduled;
   private final AtomicLong nextDiskPruneAt;
   private volatile boolean enabled;

   public PlayerAppearanceCache(Path cacheDirectory, Eligibility eligibility, TextureRegistrar<T> registrar) {
      this(cacheDirectory, adaptEligibility(eligibility), registrar, PlayerAppearanceCache::fetchHttp, Clock.systemUTC(), Executors.newFixedThreadPool(3, daemonThreadFactory()));
   }

   public PlayerAppearanceCache(Path cacheDirectory, Eligibility eligibility, TextureRegistrar<T> registrar, AssetResolver assetResolver) {
      this(cacheDirectory, adaptEligibility(eligibility), registrar, PlayerAppearanceCache::fetchHttp, Clock.systemUTC(), Executors.newFixedThreadPool(3, daemonThreadFactory()), adaptAssetResolver(assetResolver), (kind, key) -> {
      });
   }

   public PlayerAppearanceCache(Path cacheDirectory, UuidEligibility eligibility, TextureRegistrar<T> registrar, UuidAssetResolver assetResolver, TextureReleaser textureReleaser) {
      this(cacheDirectory, eligibility, registrar, PlayerAppearanceCache::fetchHttp, Clock.systemUTC(), Executors.newFixedThreadPool(3, daemonThreadFactory()), assetResolver, textureReleaser);
   }

   PlayerAppearanceCache(Path cacheDirectory, Eligibility eligibility, TextureRegistrar<T> registrar, HttpFetcher fetcher, Clock clock, ExecutorService executor) {
      this(cacheDirectory, adaptEligibility(eligibility), registrar, fetcher, clock, executor, (UuidAssetResolver)null, (kind, key) -> {
      });
   }

   PlayerAppearanceCache(Path cacheDirectory, UuidEligibility eligibility, TextureRegistrar<T> registrar, HttpFetcher fetcher, Clock clock, ExecutorService executor) {
      this(cacheDirectory, eligibility, registrar, fetcher, clock, executor, (UuidAssetResolver)null, (kind, key) -> {
      });
   }

   PlayerAppearanceCache(Path cacheDirectory, UuidEligibility eligibility, TextureRegistrar<T> registrar, HttpFetcher fetcher, Clock clock, ExecutorService executor, UuidAssetResolver assetResolver, TextureReleaser textureReleaser) {
      this.entries = new ConcurrentHashMap();
      this.generation = new AtomicLong();
      this.evictionScheduled = new AtomicBoolean();
      this.nextDiskPruneAt = new AtomicLong();
      this.enabled = true;
      this.cacheDirectory = (Path)Objects.requireNonNull(cacheDirectory, "cacheDirectory");
      this.eligibility = (UuidEligibility)Objects.requireNonNull(eligibility, "eligibility");
      this.registrar = (TextureRegistrar)Objects.requireNonNull(registrar, "registrar");
      this.fetcher = (HttpFetcher)Objects.requireNonNull(fetcher, "fetcher");
      this.assetResolver = assetResolver;
      this.textureReleaser = (TextureReleaser)Objects.requireNonNull(textureReleaser, "textureReleaser");
      this.clock = (Clock)Objects.requireNonNull(clock, "clock");
      this.executor = (ExecutorService)Objects.requireNonNull(executor, "executor");
   }

   public Appearance<T> resolve(String exactUsername) {
      return exactUsername != null && !exactUsername.isBlank() ? this.resolve(UUID.nameUUIDFromBytes(exactUsername.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8)), exactUsername) : PlayerAppearanceCache.Appearance.empty();
   }

   public Appearance<T> resolve(UUID uuid, String exactUsername) {
      if (this.enabled && uuid != null && exactUsername != null && !exactUsername.isBlank() && this.eligibility.isEligible(uuid, exactUsername)) {
         long now = this.clock.millis();
         AppearanceRefs refs = this.assetResolver == null ? null : this.assetResolver.resolve(uuid, exactUsername);
         long revision = refs == null ? 0L : refs.revision();
         Entry<T> entry = (Entry)this.entries.compute(uuid, (ignored, current) -> {
            if (current != null && current.revision == revision) {
               current.lastAccess = now;
               return current;
            } else {
               if (current != null) {
                  this.retire(current);
               }

               return new Entry(textureKey(uuid, revision), revision, now);
            }
         });
         this.scheduleEviction();
         this.scheduleSkin(entry, exactUsername, refs, now);
         this.scheduleCape(entry, exactUsername, refs, now);
         T skin = (T)(entry.skin.expiresAt > now ? entry.skin.texture : null);
         T cape = (T)(entry.cape.expiresAt > now ? entry.cape.texture : null);
         boolean slim = skin != null && entry.slim;
         String skinUrl = skin != null ? entry.skinUrl : null;
         return new Appearance<T>(skin, slim, cape, skinUrl);
      } else {
         return PlayerAppearanceCache.Appearance.<T>empty();
      }
   }

   public void setEnabled(boolean enabled) {
      if (this.enabled != enabled) {
         this.enabled = enabled;
         this.generation.incrementAndGet();
      }

   }

   public boolean isEnabled() {
      return this.enabled;
   }

   private void scheduleSkin(Entry<T> entry, String exactUsername, AppearanceRefs refs, long now) {
      Part<T> part = entry.skin;
      if (part.expiresAt <= now && part.inFlight == null) {
         synchronized(part) {
            if (part.expiresAt <= now && part.inFlight == null && this.enabled) {
               long requestGeneration = this.generation.get();
               CompletableFuture<Void> request = CompletableFuture.supplyAsync(() -> this.loadSkin(entry.cacheKey, exactUsername, refs), this.executor).thenCompose((candidate) -> this.register(candidate, entry.cacheKey)).handle((registered, error) -> {
                  this.completeSkin(entry, registered, error, requestGeneration);
                  return null;
               });
               part.inFlight = request;
               request.whenComplete((ignored, error) -> clearCompletedRequest(part, request));
            }
         }
      }
   }

   private void scheduleCape(Entry<T> entry, String exactUsername, AppearanceRefs refs, long now) {
      Part<T> part = entry.cape;
      if (part.expiresAt <= now && part.inFlight == null) {
         synchronized(part) {
            if (part.expiresAt <= now && part.inFlight == null && this.enabled) {
               long requestGeneration = this.generation.get();
               CompletableFuture<Void> request = CompletableFuture.supplyAsync(() -> this.loadCape(entry.cacheKey, exactUsername, refs), this.executor).thenCompose((candidate) -> this.register(candidate, entry.cacheKey)).handle((registered, error) -> {
                  this.completeCape(entry, registered, error, requestGeneration);
                  return null;
               });
               part.inFlight = request;
               request.whenComplete((ignored, error) -> clearCompletedRequest(part, request));
            }
         }
      }
   }

   private static <T> void clearCompletedRequest(Part<T> part, CompletableFuture<Void> request) {
      synchronized(part) {
         if (part.inFlight == request) {
            part.inFlight = null;
         }

      }
   }

   private CompletableFuture<Registered<T>> register(Candidate candidate, String key) {
      return candidate.outcome != PlayerAppearanceCache.Outcome.SUCCESS ? CompletableFuture.completedFuture(new Registered(candidate, null)) : this.registrar.register(candidate.kind, key, candidate.file, candidate.url).thenApply((texture) -> new Registered(candidate, texture));
   }

   private void completeSkin(Entry<T> entry, Registered<T> registered, Throwable error, long requestGeneration) {
      long now = this.clock.millis();
      synchronized(entry.skin) {
         try {
            if (this.enabled && this.generation.get() == requestGeneration) {
               if (!entry.retired) {
                  if (error == null && registered != null) {
                     Candidate candidate = registered.candidate;
                     entry.skin.texture = registered.texture;
                     entry.slim = candidate.slim;
                     entry.skinUrl = candidate.outcome == PlayerAppearanceCache.Outcome.SUCCESS ? candidate.url : null;
                     entry.skin.expiresAt = now + ttl(candidate.outcome);
                     return;
                  }

                  entry.skin.texture = null;
                  entry.skin.expiresAt = now + 60000L;
                  return;
               }

               if (registered != null && registered.texture != null) {
                  this.textureReleaser.release(PlayerAppearanceCache.TextureKind.SKIN, entry.cacheKey);
               }

               return;
            }

            if (registered != null && registered.texture != null) {
               this.textureReleaser.release(PlayerAppearanceCache.TextureKind.SKIN, entry.cacheKey);
            }
         } finally {
            entry.skin.inFlight = null;
         }

      }
   }

   private void completeCape(Entry<T> entry, Registered<T> registered, Throwable error, long requestGeneration) {
      long now = this.clock.millis();
      synchronized(entry.cape) {
         try {
            if (this.enabled && this.generation.get() == requestGeneration) {
               if (!entry.retired) {
                  if (error == null && registered != null) {
                     Candidate candidate = registered.candidate;
                     entry.cape.texture = registered.texture;
                     entry.cape.expiresAt = now + ttl(candidate.outcome);
                     return;
                  }

                  entry.cape.texture = null;
                  entry.cape.expiresAt = now + 60000L;
                  return;
               }

               if (registered != null && registered.texture != null) {
                  this.textureReleaser.release(PlayerAppearanceCache.TextureKind.CAPE, entry.cacheKey);
               }

               return;
            }

            if (registered != null && registered.texture != null) {
               this.textureReleaser.release(PlayerAppearanceCache.TextureKind.CAPE, entry.cacheKey);
            }
         } finally {
            entry.cape.inFlight = null;
         }

      }
   }

   private Candidate loadSkin(String key, String exactUsername, AppearanceRefs refs) {
      Path skinDirectory = this.cacheDirectory.resolve("skins");
      Path primary = skinDirectory.resolve(key + ".png");
      Path primaryMissing = skinDirectory.resolve(key + ".missing");
      String primaryUrl = refs == null ? (net.tgclient.client.TgClientCoreClient.isBackendEnabled() ? "https://files.tgclient.net/textures/skins/" + exactUsername + ".png" : null) : refs.skinUrl();
      if (primaryUrl != null && !primaryUrl.isBlank()) {
         Candidate cachedPrimary = this.cachedCandidate(PlayerAppearanceCache.TextureKind.SKIN, primary, primaryUrl, false);
         if (cachedPrimary != null) {
            return cachedPrimary;
         } else {
            FetchAttempt primaryAttempt = this.attempt(primary, primaryMissing, primaryUrl, 64, 64);
            if (primaryAttempt.outcome == PlayerAppearanceCache.Outcome.SUCCESS) {
               return PlayerAppearanceCache.Candidate.success(PlayerAppearanceCache.TextureKind.SKIN, primary, primaryUrl, selectedModel(primaryUrl, primaryAttempt.slim));
            } else if (this.assetResolver != null) {
               return primaryAttempt.outcome == PlayerAppearanceCache.Outcome.NOT_FOUND ? PlayerAppearanceCache.Candidate.failure(PlayerAppearanceCache.TextureKind.SKIN, PlayerAppearanceCache.Outcome.NOT_FOUND) : PlayerAppearanceCache.Candidate.failure(PlayerAppearanceCache.TextureKind.SKIN, PlayerAppearanceCache.Outcome.TRANSIENT);
            } else {
               Path fallback = skinDirectory.resolve(key + "-slim.png");
               Path fallbackMissing = skinDirectory.resolve(key + "-slim.missing");
               String fallbackUrl = net.tgclient.client.TgClientCoreClient.isBackendEnabled() ? "https://files.tgclient.net/textures/skins/" + exactUsername + "-slim.png" : null;
               Candidate cachedFallback = this.cachedCandidate(PlayerAppearanceCache.TextureKind.SKIN, fallback, fallbackUrl, true);
               if (cachedFallback != null) {
                  return cachedFallback;
               } else {
                  FetchAttempt fallbackAttempt = this.attempt(fallback, fallbackMissing, fallbackUrl, 64, 64);
                  if (fallbackAttempt.outcome == PlayerAppearanceCache.Outcome.SUCCESS) {
                     return PlayerAppearanceCache.Candidate.success(PlayerAppearanceCache.TextureKind.SKIN, fallback, fallbackUrl, true);
                  } else {
                     return primaryAttempt.outcome == PlayerAppearanceCache.Outcome.NOT_FOUND && fallbackAttempt.outcome == PlayerAppearanceCache.Outcome.NOT_FOUND ? PlayerAppearanceCache.Candidate.failure(PlayerAppearanceCache.TextureKind.SKIN, PlayerAppearanceCache.Outcome.NOT_FOUND) : PlayerAppearanceCache.Candidate.failure(PlayerAppearanceCache.TextureKind.SKIN, PlayerAppearanceCache.Outcome.TRANSIENT);
                  }
               }
            }
         }
      } else {
         return PlayerAppearanceCache.Candidate.failure(PlayerAppearanceCache.TextureKind.SKIN, PlayerAppearanceCache.Outcome.NOT_FOUND);
      }
   }

   private Candidate loadCape(String key, String exactUsername, AppearanceRefs refs) {
      Path capeDirectory = this.cacheDirectory.resolve("capes");
      Path cape = capeDirectory.resolve(key + ".png");
      Path missing = capeDirectory.resolve(key + ".missing");
      String url = refs == null ? (net.tgclient.client.TgClientCoreClient.isBackendEnabled() ? "https://files.tgclient.net/textures/capes/" + exactUsername + ".png" : null) : refs.capeUrl();
      if (url != null && !url.isBlank()) {
         Candidate cached = this.cachedCandidate(PlayerAppearanceCache.TextureKind.CAPE, cape, url, false);
         if (cached != null) {
            return cached;
         } else {
            FetchAttempt attempt = this.attempt(cape, missing, url, 64, 32);
            return attempt.outcome == PlayerAppearanceCache.Outcome.SUCCESS ? PlayerAppearanceCache.Candidate.success(PlayerAppearanceCache.TextureKind.CAPE, cape, url, false) : PlayerAppearanceCache.Candidate.failure(PlayerAppearanceCache.TextureKind.CAPE, attempt.outcome);
         }
      } else {
         return PlayerAppearanceCache.Candidate.failure(PlayerAppearanceCache.TextureKind.CAPE, PlayerAppearanceCache.Outcome.NOT_FOUND);
      }
   }

   private Candidate cachedCandidate(TextureKind kind, Path file, String url, boolean forceSlim) {
      if (!this.isFresh(file, 900000L)) {
         return null;
      } else {
         try {
            ValidatedImage image = validate(Files.readAllBytes(file), kind == PlayerAppearanceCache.TextureKind.SKIN ? 64 : 64, kind == PlayerAppearanceCache.TextureKind.SKIN ? 64 : 32);
            return PlayerAppearanceCache.Candidate.success(kind, file, url, selectedModel(url, forceSlim || image.slim));
         } catch (IllegalArgumentException | IOException var6) {
            deleteQuietly(file);
            return null;
         }
      }
   }

   private FetchAttempt attempt(Path file, Path missingMarker, String url, int width, int height) {
      if (this.isFresh(missingMarker, 900000L)) {
         return PlayerAppearanceCache.FetchAttempt.notFound();
      } else {
         FetchResponse response = this.fetcher.fetch(url);
         if (response.statusCode == 404) {
            deleteQuietly(file);
            touch(missingMarker);
            return PlayerAppearanceCache.FetchAttempt.notFound();
         } else if (response.statusCode >= 200 && response.statusCode < 300 && response.body != null) {
            try {
               ValidatedImage image = validate(response.body, width, height);
               Files.createDirectories(file.getParent());
               Files.write(file, response.body, new OpenOption[]{StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE});
               deleteQuietly(missingMarker);
               this.scheduleDiskPrune();
               return PlayerAppearanceCache.FetchAttempt.success(image.slim);
            } catch (IllegalArgumentException | IOException var8) {
               deleteQuietly(file);
               return PlayerAppearanceCache.FetchAttempt.transientFailure();
            }
         } else {
            return PlayerAppearanceCache.FetchAttempt.transientFailure();
         }
      }
   }

   static ValidatedImage validate(byte[] bytes, int expectedWidth, int expectedHeight) {
      if (bytes != null && bytes.length != 0 && bytes.length <= 25600 && hasPngSignature(bytes)) {
         try {
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(bytes));
            if (image != null && image.getWidth() == expectedWidth && image.getHeight() == expectedHeight) {
               return new ValidatedImage(detectSlim(image));
            } else {
               throw new IllegalArgumentException("Unexpected texture dimensions");
            }
         } catch (IOException e) {
            throw new IllegalArgumentException("Unable to decode PNG", e);
         }
      } else {
         throw new IllegalArgumentException("Invalid PNG data");
      }
   }

   static boolean detectSlim(BufferedImage image) {
      if (image.getWidth() == 64 && image.getHeight() == 64) {
         int background = image.getRGB(63, 20);
         boolean transparentBackground = (background >>> 24 & 255) == 0;

         for(int x = 54; x <= 55; ++x) {
            for(int y = 20; y <= 31; ++y) {
               int pixel = image.getRGB(x, y);
               if (transparentBackground) {
                  if ((pixel >>> 24 & 255) != 0) {
                     return false;
                  }
               } else if (pixel != background) {
                  return false;
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private boolean isFresh(Path path, long ttl) {
      try {
         return Files.isRegularFile(path, new LinkOption[0]) && this.clock.millis() - Files.getLastModifiedTime(path).toMillis() < ttl;
      } catch (IOException var5) {
         return false;
      }
   }

   private static long ttl(Outcome outcome) {
      long var10000;
      switch (outcome.ordinal()) {
         case 0 -> var10000 = 900000L;
         case 1 -> var10000 = 900000L;
         case 2 -> var10000 = 60000L;
         default -> throw new MatchException((String)null, (Throwable)null);
      }

      return var10000;
   }

   private static boolean hasPngSignature(byte[] bytes) {
      if (bytes.length < PNG_SIGNATURE.length) {
         return false;
      } else {
         for(int i = 0; i < PNG_SIGNATURE.length; ++i) {
            if (bytes[i] != PNG_SIGNATURE[i]) {
               return false;
            }
         }

         return true;
      }
   }

   private static void touch(Path marker) {
      try {
         Files.createDirectories(marker.getParent());
         Files.write(marker, new byte[0], new OpenOption[]{StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING});
      } catch (IOException var2) {
      }

   }

   private static void deleteQuietly(Path path) {
      try {
         Files.deleteIfExists(path);
      } catch (IOException var2) {
      }

   }

   private static FetchResponse fetchHttp(String url) {
      HttpURLConnection connection = null;

      try {
         InputStream input;
         FetchResponse var24;
         label253: {
            connection = (HttpURLConnection)URI.create(url).toURL().openConnection();
            connection.setConnectTimeout(4000);
            connection.setReadTimeout(5000);
            connection.setInstanceFollowRedirects(true);
            connection.setRequestProperty("Accept", "image/png");
            connection.setRequestProperty("User-Agent", "TgClient-HUD/appearance");
            int status = connection.getResponseCode();
            if (status < 200 || status >= 300) {
               FetchResponse var23 = new FetchResponse(status, (byte[])null);
               return var23;
            }

            input = connection.getInputStream();

            try {
               ByteArrayOutputStream output = new ByteArrayOutputStream();

               label213: {
                  try {
                     byte[] buffer = new byte[4096];
                     int total = 0;

                     int read;
                     while((read = input.read(buffer)) != -1) {
                        total += read;
                        if (total > 25600) {
                           var24 = new FetchResponse(413, (byte[])null);
                           break label213;
                        }

                        output.write(buffer, 0, read);
                     }

                     var24 = new FetchResponse(status, output.toByteArray());
                  } catch (Throwable var18) {
                     try {
                        output.close();
                     } catch (Throwable var17) {
                        var18.addSuppressed(var17);
                     }

                     throw var18;
                  }

                  output.close();
                  break label253;
               }

               output.close();
            } catch (Throwable var19) {
               if (input != null) {
                  try {
                     input.close();
                  } catch (Throwable var16) {
                     var19.addSuppressed(var16);
                  }
               }

               throw var19;
            }

            if (input != null) {
               input.close();
            }

            return var24;
         }

         if (input != null) {
            input.close();
         }

         return var24;
      } catch (Exception var20) {
         FetchResponse input = new FetchResponse(0, (byte[])null);
         return input;
      } finally {
         if (connection != null) {
            connection.disconnect();
         }

      }
   }

   private static ThreadFactory daemonThreadFactory() {
      AtomicLong index = new AtomicLong();
      return (runnable) -> {
         Thread thread = new Thread(runnable, "FC-Appearance-" + index.incrementAndGet());
         thread.setDaemon(true);
         return thread;
      };
   }

   private void scheduleEviction() {
      if (this.entries.size() > 2048 && this.evictionScheduled.compareAndSet(false, true)) {
         this.executor.execute(() -> {
            try {
               int removeCount = this.entries.size() - 2048;
               if (removeCount > 0) {
                  this.entries.entrySet().stream().sorted(java.util.Map.Entry.comparingByValue(Comparator.comparingLong((entry) -> entry.lastAccess))).limit((long)removeCount).forEach((entry) -> {
                     if (this.entries.remove(entry.getKey(), entry.getValue())) {
                        this.retire((Entry)entry.getValue());
                     }

                  });
                  return;
               }
            } finally {
               this.evictionScheduled.set(false);
               if (this.entries.size() > 2048) {
                  this.scheduleEviction();
               }

            }

         });
      }
   }

   private void scheduleDiskPrune() {
      long now = this.clock.millis();
      long next = this.nextDiskPruneAt.get();
      if (now >= next && this.nextDiskPruneAt.compareAndSet(next, now + TimeUnit.MINUTES.toMillis(10L))) {
         this.executor.execute(this::pruneDiskCache);
      }
   }

   private void pruneDiskCache() {
      try {
         Stream<Path> paths = Files.walk(this.cacheDirectory);

         try {
            List<DiskFile> files = paths.filter((x$0) -> Files.isRegularFile(x$0, new LinkOption[0])).map((path) -> {
               try {
                  return new DiskFile(path, Files.size(path), Files.getLastModifiedTime(path).toMillis());
               } catch (IOException var2) {
                  return null;
               }
            }).filter(Objects::nonNull).sorted(Comparator.comparingLong(DiskFile::lastModified)).toList();
            long bytes = files.stream().mapToLong(DiskFile::bytes).sum();
            int remaining = files.size();

            for(DiskFile file : files) {
               if (remaining <= 8192 && bytes <= 134217728L) {
                  break;
               }

               deleteQuietly(file.path());
               --remaining;
               bytes -= file.bytes();
            }
         } catch (Throwable var9) {
            if (paths != null) {
               try {
                  paths.close();
               } catch (Throwable var8) {
                  var9.addSuppressed(var8);
               }
            }

            throw var9;
         }

         if (paths != null) {
            paths.close();
         }
      } catch (IOException var10) {
      }

   }

   private void retire(Entry<T> entry) {
      entry.retired = true;
      if (entry.skin.texture != null) {
         this.textureReleaser.release(PlayerAppearanceCache.TextureKind.SKIN, entry.cacheKey);
      }

      if (entry.cape.texture != null) {
         this.textureReleaser.release(PlayerAppearanceCache.TextureKind.CAPE, entry.cacheKey);
      }

   }

   private static String textureKey(UUID uuid, long revision) {
      String var10000 = uuid.toString().replace("-", "");
      return var10000 + "_" + Long.toUnsignedString(revision);
   }

   private static UuidEligibility adaptEligibility(Eligibility eligibility) {
      Objects.requireNonNull(eligibility, "eligibility");
      return (uuid, username) -> eligibility.isEligible(username);
   }

   private static UuidAssetResolver adaptAssetResolver(AssetResolver resolver) {
      Objects.requireNonNull(resolver, "assetResolver");
      return (uuid, username) -> resolver.resolve(username);
   }

   public void close() {
      this.generation.incrementAndGet();
      this.entries.values().forEach(this::retire);
      this.entries.clear();
      this.executor.shutdownNow();
   }

   int size() {
      return this.entries.size();
   }

   static boolean selectedModel(String url, boolean detectedSlim) {
      String query = URI.create(url).getRawQuery();
      if (query != null) {
         for(String parameter : query.split("&")) {
            if (parameter.equals("model=slim")) {
               return true;
            }

            if (parameter.equals("model=classic")) {
               return false;
            }
         }
      }

      return detectedSlim;
   }

   public static record AppearanceRefs(String skinUrl, String capeUrl, long revision) {
   }

   public static enum TextureKind {
      SKIN,
      CAPE;

      // $FF: synthetic method
      private static TextureKind[] $values() {
         return new TextureKind[]{SKIN, CAPE};
      }
   }

   public static record Appearance<T>(T skin, boolean slim, T cape, String skinUrl) {
      private static <T> Appearance<T> empty() {
         return new Appearance<T>(null, false, null, (String)null);
      }
   }

   static record FetchResponse(int statusCode, byte[] body) {
   }

   static record ValidatedImage(boolean slim) {
   }

   private static enum Outcome {
      SUCCESS,
      NOT_FOUND,
      TRANSIENT;

      // $FF: synthetic method
      private static Outcome[] $values() {
         return new Outcome[]{SUCCESS, NOT_FOUND, TRANSIENT};
      }
   }

   private static record Candidate(TextureKind kind, Outcome outcome, Path file, String url, boolean slim) {
      private static Candidate success(TextureKind kind, Path file, String url, boolean slim) {
         return new Candidate(kind, PlayerAppearanceCache.Outcome.SUCCESS, file, url, slim);
      }

      private static Candidate failure(TextureKind kind, Outcome outcome) {
         return new Candidate(kind, outcome, (Path)null, (String)null, false);
      }
   }

   private static record Registered<T>(Candidate candidate, T texture) {
   }

   private static record DiskFile(Path path, long bytes, long lastModified) {
   }

   private static record FetchAttempt(Outcome outcome, boolean slim) {
      private static FetchAttempt success(boolean slim) {
         return new FetchAttempt(PlayerAppearanceCache.Outcome.SUCCESS, slim);
      }

      private static FetchAttempt notFound() {
         return new FetchAttempt(PlayerAppearanceCache.Outcome.NOT_FOUND, false);
      }

      private static FetchAttempt transientFailure() {
         return new FetchAttempt(PlayerAppearanceCache.Outcome.TRANSIENT, false);
      }
   }

   private static final class Entry<T> {
      private final Part<T> skin = new Part<T>();
      private final Part<T> cape = new Part<T>();
      private final String cacheKey;
      private final long revision;
      private volatile long lastAccess;
      private volatile boolean retired;
      private volatile boolean slim;
      private volatile String skinUrl;

      private Entry(String cacheKey, long revision, long lastAccess) {
         this.cacheKey = cacheKey;
         this.revision = revision;
         this.lastAccess = lastAccess;
      }
   }

   private static final class Part<T> {
      private volatile T texture;
      private volatile long expiresAt;
      private volatile CompletableFuture<Void> inFlight;
   }

   public interface AssetResolver {
      AppearanceRefs resolve(String var1);
   }

   public interface Eligibility {
      boolean isEligible(String var1);
   }

   interface HttpFetcher {
      FetchResponse fetch(String var1);
   }

   public interface TextureRegistrar<T> {
      CompletableFuture<T> register(TextureKind var1, String var2, Path var3, String var4);
   }

   public interface TextureReleaser {
      void release(TextureKind var1, String var2);
   }

   public interface UuidAssetResolver {
      AppearanceRefs resolve(UUID var1, String var2);
   }

   public interface UuidEligibility {
      boolean isEligible(UUID var1, String var2);
   }
}
