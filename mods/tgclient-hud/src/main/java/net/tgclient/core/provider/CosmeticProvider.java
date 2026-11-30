package net.tgclient.core.provider;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.tgclient.core.data.CatalogEntry;
import net.tgclient.core.data.PlayerCosmetics;

public interface CosmeticProvider extends AutoCloseable {
   default void close() {
   }

   default boolean supportsAppearanceSnapshot() {
      return false;
   }

   default AppearanceSnapshot fetchAppearanceSnapshot(List<UUID> uuids, String etag) {
      return null;
   }

   PlayerCosmetics fetch(UUID var1, String var2);

   default BatchResult fetchBatch(List<PlayerRequest> players) {
      List<PlayerResult> results = new ArrayList(players.size());

      for(PlayerRequest player : players) {
         PlayerCosmetics cosmetics = this.fetch(player.uuid(), player.name());
         results.add(new PlayerResult(player.uuid(), 0L, cosmetics != null, false, (String)null, (String)null, 0L, cosmetics == null ? PlayerCosmetics.emptyInstance() : cosmetics));
      }

      return new BatchResult(results, 120);
   }

   default List<CatalogEntry> catalog() {
      return List.of();
   }

   default Set<String> owned(UUID uuid) {
      return Set.of();
   }

   default Ownership ownership(UUID uuid) {
      Set<String> ids = this.owned(uuid);
      return ids == null ? null : new Ownership(ids, List.of());
   }

   default boolean canEquipOwn() {
      return false;
   }

   default boolean replaceLoadout(Set<String> cosmeticIds) {
      return false;
   }

   default void heartbeat(UUID uuid, String username, boolean onlineAccount, String server) {
   }

   default byte[] assetBytes(String url) {
      return null;
   }

   default String assetText(String url) {
      return null;
   }

   public static record PlayerRequest(UUID uuid, String name, Long knownRevision) {
   }

   public static record PlayerResult(UUID uuid, long revision, boolean active, boolean unchanged, String skinUrl, String mojangCapeUrl, long appearanceRevision, PlayerCosmetics cosmetics, CompletableFuture<PlayerCosmetics> pendingCosmetics, Supplier<CompletableFuture<PlayerCosmetics>> deferredCosmetics) {
      public PlayerResult(UUID uuid, long revision, boolean active, boolean unchanged, String skinUrl, String mojangCapeUrl, long appearanceRevision, PlayerCosmetics cosmetics, CompletableFuture<PlayerCosmetics> pendingCosmetics) {
         this(uuid, revision, active, unchanged, skinUrl, mojangCapeUrl, appearanceRevision, cosmetics, pendingCosmetics, (Supplier)null);
      }

      public PlayerResult(UUID uuid, long revision, boolean active, boolean unchanged, String skinUrl, String mojangCapeUrl, long appearanceRevision, PlayerCosmetics cosmetics) {
         this(uuid, revision, active, unchanged, skinUrl, mojangCapeUrl, appearanceRevision, cosmetics, (CompletableFuture)null);
      }

      public CompletableFuture<PlayerCosmetics> prepareCosmetics() {
         return this.deferredCosmetics == null ? this.pendingCosmetics : (CompletableFuture)this.deferredCosmetics.get();
      }
   }

   public static record BatchResult(List<PlayerResult> players, int refreshAfterSeconds) {
      public BatchResult(List<PlayerResult> players, int refreshAfterSeconds) {
         players = players == null ? List.of() : List.copyOf(players);
         this.players = players;
         this.refreshAfterSeconds = refreshAfterSeconds;
      }
   }

   public static record AppearanceSnapshot(boolean notModified, String etag, List<PlayerResult> players, int refreshAfterSeconds) {
      public AppearanceSnapshot(boolean notModified, String etag, List<PlayerResult> players, int refreshAfterSeconds) {
         players = players == null ? List.of() : List.copyOf(players);
         this.notModified = notModified;
         this.etag = etag;
         this.players = players;
         this.refreshAfterSeconds = refreshAfterSeconds;
      }
   }

   public static record Ownership(Set<String> ids, List<CatalogEntry> descriptors) {
      public Ownership(Set<String> ids, List<CatalogEntry> descriptors) {
         ids = Set.copyOf(ids);
         descriptors = List.copyOf(descriptors);
         this.ids = ids;
         this.descriptors = descriptors;
      }
   }
}
