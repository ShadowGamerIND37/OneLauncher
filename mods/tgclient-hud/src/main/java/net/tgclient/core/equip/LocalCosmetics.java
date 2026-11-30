package net.tgclient.core.equip;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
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
import net.tgclient.core.provider.CosmeticProvider;
import org.slf4j.LoggerFactory;

public final class LocalCosmetics {
   private static final String CAPE = "cape";
   private static final String SHIELDS = "shields";
   private static final Set<String> SINGLE_SLOT = Set.of("cape", "shields", "hats", "face", "arm", "boots", "back", "wings", "pets", "auras", "emotes");
   private final CosmeticProvider provider;
   private final CosmeticWorkQueue executor;
   private final Map<String, Object> previewRequests;
   private final Map<String, Object> equipRequests;
   private boolean closed;
   private long persistenceEpoch;
   private volatile boolean assetUnavailable;
   private final Set<String> activeKeys;
   private final Map<String, Object> resolved;
   private final Set<String> previewKeys;
   private final Map<String, Object> previewResolved;
   private PlayerCosmetics lastBackend;
   private volatile PlayerCosmetics current;
   private volatile PlayerCosmetics previewCurrent;

   public LocalCosmetics(CosmeticProvider provider) {
      this(provider, true);
   }

   public LocalCosmetics(CosmeticProvider provider, boolean enabled) {
      this.previewRequests = new HashMap();
      this.equipRequests = new HashMap();
      this.activeKeys = new LinkedHashSet();
      this.resolved = new ConcurrentHashMap();
      this.previewKeys = new LinkedHashSet();
      this.previewResolved = new ConcurrentHashMap();
      this.current = PlayerCosmetics.emptyInstance();
      this.previewCurrent = PlayerCosmetics.emptyInstance();
      this.provider = provider;
      this.executor = new CosmeticWorkQueue("TgClientCore-Equip", SINGLE_SLOT.size() * 2 + 1);
      if (!enabled) {
         this.close();
      }

   }

   private static String key(String category, String id) {
      return category + ":" + id;
   }

   private static float f(Double value) {
      return value == null ? 0.0F : value.floatValue();
   }

   private static Object resolve(CatalogEntry e, CosmeticProvider p) {
      Attach at = e.attach() == null ? Attach.BODY : e.attach();
      String modelRef = !"cape".equals(e.category()) && !"emotes".equals(e.category()) ? e.model() : null;
      String textureRef = "emotes".equals(e.category()) ? null : e.texture();
      String var10000;
      switch (e.category()) {
         case "shields":
         case "wings":
         case "pets":
         case "auras":
         case "emotes":
            var10000 = e.animation();
            break;
         default:
            var10000 = null;
      }

      String animationRef = var10000;
      String model = modelRef != null && !modelRef.isBlank() ? p.assetText(modelRef) : null;
      byte[] texture = textureRef != null && !textureRef.isBlank() ? p.assetBytes(textureRef) : null;
      String animation = animationRef != null && !animationRef.isBlank() ? p.assetText(animationRef) : null;
      if ((modelRef == null || modelRef.isBlank() || model != null) && (textureRef == null || textureRef.isBlank() || texture != null) && (animationRef == null || animationRef.isBlank() || animation != null)) {
         Object var13;
         switch (e.category()) {
            case "hats":
            case "face":
            case "arm":
            case "boots":
            case "back":
               var13 = new ModelCosmetic(e.id(), model, texture, at, e.flags());
               break;
            case "shields":
               var13 = new ShieldSkinCosmetic(e.id(), model, texture, animation, e.flags());
               break;
            case "wings":
               var13 = new WingCosmetic(e.id(), model, texture, animation, at, e.anim() == null ? "flap" : e.anim(), e.flags());
               break;
            case "cape":
               var13 = new CapeCosmetic(e.id(), texture, e.mspf() == null ? 0 : e.mspf());
               break;
            case "pets":
               var13 = new PetCosmetic(e.id(), model, texture, e.textureSource(), animation, e.behaviour() == null ? "follow" : e.behaviour(), e.scale() == null ? 1.0F : e.scale().floatValue(), f(e.offsetX()), f(e.offsetY()), f(e.offsetZ()), e.flags());
               break;
            case "auras":
               var13 = new AuraCosmetic(e.id(), model, texture, animation, e.style() == null ? "ring" : e.style(), e.height() == null ? 0.02F : e.height().floatValue(), e.spinSpeed() == null ? 40.0F : e.spinSpeed().floatValue(), f(e.offsetX()), f(e.offsetY()), f(e.offsetZ()), e.flags());
               break;
            case "emotes":
               var13 = new EmoteCosmetic(e.id(), animation, e.keybind());
               break;
            default:
               var13 = null;
         }

         return var13;
      } else {
         return null;
      }
   }

   public synchronized boolean isActive(String category, String id) {
      return this.activeKeys.contains(key(category, id));
   }

   public synchronized void close() {
      this.closed = true;
      this.executor.close();
      this.equipRequests.clear();
      this.resetForGuest();
      this.clearPreview();
   }

   public PlayerCosmetics forRender() {
      return this.current;
   }

   public PlayerCosmetics forPreview() {
      return this.previewCurrent;
   }

   public synchronized boolean isPreviewActive(String category, String id) {
      return this.previewKeys.contains(key(category, id));
   }

   public synchronized boolean hasPreview() {
      return !this.previewKeys.isEmpty();
   }

   public synchronized void togglePreview(CatalogEntry entry) {
      if (!this.closed && SINGLE_SLOT.contains(entry.category())) {
         Object request = new Object();
         this.previewRequests.put(entry.category(), request);
         this.executor.cancel("preview:" + entry.category());
         this.assetUnavailable = false;
         String key = key(entry.category(), entry.id());
         if (this.previewKeys.remove(key)) {
            this.previewResolved.remove(key);
            this.rebuildPreview();
         } else {
            if (SINGLE_SLOT.contains(entry.category())) {
               String prefix = entry.category() + ":";
               this.previewKeys.removeIf((k) -> k.startsWith(prefix));
               this.previewResolved.keySet().removeIf((k) -> k.startsWith(prefix));
            }

            this.previewKeys.add(key);
            this.rebuildPreview();
            this.executor.submit("preview:" + entry.category(), () -> this.resolvePreviewInto(key, entry, request));
         }
      }
   }

   public synchronized void clearPreview() {
      this.previewRequests.clear();

      for(String category : SINGLE_SLOT) {
         this.executor.cancel("preview:" + category);
      }

      this.previewKeys.clear();
      this.previewResolved.clear();
      this.rebuildPreview();
   }

   public synchronized void toggle(CatalogEntry entry) {
      if (!this.closed && SINGLE_SLOT.contains(entry.category()) && this.provider.canEquipOwn()) {
         String key = key(entry.category(), entry.id());
         Object request = new Object();
         this.equipRequests.put(entry.category(), request);
         this.executor.cancel("equip:" + entry.category());
         this.assetUnavailable = false;
         if (this.activeKeys.remove(key)) {
            this.resolved.remove(key);
            this.rebuild();
            this.persist();
         } else {
            if (SINGLE_SLOT.contains(entry.category())) {
               String prefix = entry.category() + ":";
               this.activeKeys.removeIf((k) -> k.startsWith(prefix));
               this.resolved.keySet().removeIf((k) -> k.startsWith(prefix));
            }

            this.activeKeys.add(key);
            this.rebuild();
            this.executor.submit("equip:" + entry.category(), () -> this.resolveInto(key, entry, request));
            this.persist();
         }
      }
   }

   public synchronized void syncFromBackend(PlayerCosmetics backend) {
      if (!this.closed) {
         if (!this.provider.canEquipOwn()) {
            this.resetForGuest();
         } else if (backend != null && backend != this.lastBackend) {
            this.lastBackend = backend;
            Map<String, Object> incoming = new LinkedHashMap();
            this.collect(incoming, "hats", backend.hats(), ModelCosmetic::id);
            this.collect(incoming, "face", backend.face(), ModelCosmetic::id);
            this.collect(incoming, "arm", backend.arm(), ModelCosmetic::id);
            this.collect(incoming, "boots", backend.boots(), ModelCosmetic::id);
            this.collect(incoming, "back", backend.back(), ModelCosmetic::id);
            this.collect(incoming, "shields", backend.shields(), ShieldSkinCosmetic::id);
            this.collect(incoming, "wings", backend.wings(), WingCosmetic::id);
            this.collect(incoming, "pets", backend.pets(), PetCosmetic::id);
            this.collect(incoming, "auras", backend.auras(), AuraCosmetic::id);
            this.collect(incoming, "emotes", backend.emotes(), EmoteCosmetic::id);
            if (backend.cape() != null) {
               incoming.put(key("cape", backend.cape().id()), backend.cape());
            }

            this.activeKeys.clear();
            this.resolved.clear();

            for(Map.Entry<String, Object> e : incoming.entrySet()) {
               this.adopt((String)e.getKey(), e.getValue());
            }

            this.rebuild();
         }
      }
   }

   public synchronized void clear() {
      if (!this.closed && this.provider.canEquipOwn()) {
         this.activeKeys.clear();
         this.equipRequests.clear();
         this.resolved.clear();
         this.rebuild();
         this.persist();
      }
   }

   public synchronized void resetForGuest() {
      ++this.persistenceEpoch;
      this.executor.cancel("persist");
      this.equipRequests.clear();
      this.activeKeys.clear();
      this.resolved.clear();
      this.lastBackend = null;
      this.rebuild();
   }

   private void persist() {
      Set<String> snapshot = Set.copyOf(this.activeKeys.stream().map((key) -> key.substring(key.indexOf(58) + 1)).toList());
      long epoch = this.persistenceEpoch;
      this.executor.submit("persist", () -> {
         synchronized(this) {
            if (this.closed || epoch != this.persistenceEpoch || Thread.currentThread().isInterrupted()) {
               return;
            }
         }

         this.provider.replaceLoadout(snapshot);
      });
   }

   public boolean isAssetUnavailable() {
      return this.assetUnavailable;
   }

   private Object resolveSafely(CatalogEntry entry) {
      try {
         return resolve(entry, this.provider);
      } catch (RuntimeException failure) {
         LoggerFactory.getLogger("tgclientcore").warn("Cosmetic asset preparation failed ({})", failure.getClass().getSimpleName());
         return null;
      }
   }

   private void resolveInto(String key, CatalogEntry entry, Object request) {
      Object record = this.resolveSafely(entry);
      synchronized(this) {
         if (!this.closed && this.equipRequests.get(entry.category()) == request && this.activeKeys.contains(key)) {
            if (record != null) {
               this.resolved.put(key, record);
            } else {
               this.assetUnavailable = true;
               this.activeKeys.remove(key);
            }

            this.rebuild();
         }
      }
   }

   private void resolvePreviewInto(String key, CatalogEntry entry, Object request) {
      Object record = this.resolveSafely(entry);
      synchronized(this) {
         if (!this.closed && this.previewRequests.get(entry.category()) == request && this.previewKeys.contains(key)) {
            if (record != null) {
               this.previewResolved.put(key, record);
            } else {
               this.assetUnavailable = true;
               this.previewKeys.remove(key);
            }

            this.rebuildPreview();
         }
      }
   }

   private <T> void collect(Map<String, Object> out, String category, List<T> records, Function<T, String> idOf) {
      Iterator var5 = records.iterator();
      if (var5.hasNext()) {
         T r = (T)var5.next();
         out.put(key(category, (String)idOf.apply(r)), r);
      }

   }

   private void adopt(String key, Object record) {
      String category = key.substring(0, key.indexOf(58));
      if (SINGLE_SLOT.contains(category)) {
         String prefix = category + ":";
         this.activeKeys.removeIf((k) -> k.startsWith(prefix));
         this.resolved.keySet().removeIf((k) -> k.startsWith(prefix));
      }

      this.put(key, record);
   }

   private void put(String key, Object record) {
      this.activeKeys.add(key);
      this.resolved.put(key, record);
   }

   private void rebuild() {
      this.current = snapshot(this.activeKeys, this.resolved);
      this.rebuildPreview();
   }

   private void rebuildPreview() {
      if (this.previewKeys.isEmpty()) {
         this.previewCurrent = this.current;
      } else {
         Set<String> combinedKeys = new LinkedHashSet(this.activeKeys);
         Map<String, Object> combinedResolved = new HashMap(this.resolved);

         for(String previewKey : this.previewKeys) {
            String category = previewKey.substring(0, previewKey.indexOf(58));
            if (SINGLE_SLOT.contains(category)) {
               String prefix = category + ":";
               combinedKeys.removeIf((key) -> key.startsWith(prefix));
            } else {
               combinedKeys.remove(previewKey);
            }

            combinedKeys.add(previewKey);
            Object record = this.previewResolved.get(previewKey);
            if (record != null) {
               combinedResolved.put(previewKey, record);
            }
         }

         this.previewCurrent = snapshot(combinedKeys, combinedResolved);
      }
   }

   private static PlayerCosmetics snapshot(Set<String> keys, Map<String, Object> records) {
      List<ModelCosmetic> hats = new ArrayList();
      List<ModelCosmetic> face = new ArrayList();
      List<ModelCosmetic> arm = new ArrayList();
      List<ModelCosmetic> boots = new ArrayList();
      List<ModelCosmetic> back = new ArrayList();
      List<ShieldSkinCosmetic> shields = new ArrayList();
      List<WingCosmetic> wings = new ArrayList();
      List<PetCosmetic> pets = new ArrayList();
      List<AuraCosmetic> auras = new ArrayList();
      List<EmoteCosmetic> emotes = new ArrayList();
      CapeCosmetic cape = null;

      for(String key : keys) {
         Object r = records.get(key);
         if (r != null) {
            switch (key.substring(0, key.indexOf(58))) {
               case "hats":
                  hats.add((ModelCosmetic)r);
                  break;
               case "face":
                  face.add((ModelCosmetic)r);
                  break;
               case "arm":
                  arm.add((ModelCosmetic)r);
                  break;
               case "boots":
                  boots.add((ModelCosmetic)r);
                  break;
               case "back":
                  back.add((ModelCosmetic)r);
                  break;
               case "shields":
                  shields.add((ShieldSkinCosmetic)r);
                  break;
               case "wings":
                  wings.add((WingCosmetic)r);
                  break;
               case "pets":
                  pets.add((PetCosmetic)r);
                  break;
               case "auras":
                  auras.add((AuraCosmetic)r);
                  break;
               case "emotes":
                  emotes.add((EmoteCosmetic)r);
                  break;
               case "cape":
                  cape = (CapeCosmetic)r;
            }
         }
      }

      return new PlayerCosmetics(List.copyOf(hats), List.copyOf(face), List.copyOf(arm), List.copyOf(boots), List.copyOf(back), List.copyOf(shields), List.copyOf(wings), cape, List.copyOf(pets), List.copyOf(auras), List.copyOf(emotes));
   }
}
