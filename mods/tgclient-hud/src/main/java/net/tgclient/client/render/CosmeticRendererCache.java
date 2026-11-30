package net.tgclient.client.render;

import java.lang.ref.WeakReference;
import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Predicate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class CosmeticRendererCache<K, V> {
   private final Map<K, WeakReference<V>> entries = new WeakHashMap();
   private final int maximum;

   CosmeticRendererCache(int maximum) {
      if (maximum < 1) {
         throw new IllegalArgumentException("Positive capacity required");
      } else {
         this.maximum = maximum;
      }
   }

   synchronized V get(K key) {
      WeakReference<V> reference = (WeakReference)this.entries.get(key);
      return (V)(reference == null ? null : reference.get());
   }

   synchronized void put(K key, V value) {
      if (!this.entries.containsKey(key) && this.entries.size() >= this.maximum) {
         Iterator<K> iterator = this.entries.keySet().iterator();
         iterator.next();
         iterator.remove();
      }

      this.entries.put(key, new WeakReference(value));
   }

   synchronized void retire(Predicate<K> matches) {
      this.entries.keySet().removeIf(matches);
   }

   synchronized void clear() {
      this.entries.clear();
   }

   synchronized int size() {
      return this.entries.size();
   }
}
