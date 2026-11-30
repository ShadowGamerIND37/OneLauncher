package net.tgclient.core.model;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.tgclient.core.equip.CosmeticModelCache;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class BedrockAnimation {
   private static final Logger LOGGER = LoggerFactory.getLogger("tgclientcore");
   private static final Map<String, Optional<BedrockAnimation>> CACHE = new ConcurrentHashMap();
   private static final CosmeticModelCache<BedrockAnimation> ASYNC = new CosmeticModelCache<BedrockAnimation>(33554432L, BedrockAnimation::estimatedBytes);
   private static final float TICKS_PER_SECOND = 20.0F;
   private static final float FALLBACK_LENGTH_TICKS = 20.0F;
   private final Map<String, Bone> bones;
   private final float lengthTicks;
   private final boolean loop;

   public static BedrockAnimation getAsync(String cosmeticId, String json) {
      return getAsync(cosmeticId, json, (String)null);
   }

   public static BedrockAnimation getAsync(String cosmeticId, String json, String clipName) {
      if (json != null && !json.isBlank()) {
         String requested = clipName == null ? null : normalizeClipName(clipName);
         return ASYNC.get(cosmeticId + "#" + json.hashCode() + "#" + requested, () -> parse(json, requested));
      } else {
         return null;
      }
   }

   private BedrockAnimation(Map<String, Bone> bones, float lengthTicks, boolean loop) {
      this.bones = bones;
      this.lengthTicks = lengthTicks;
      this.loop = loop;
   }

   public static boolean isBedrock(String json) {
      return json != null && json.contains("\"animations\"");
   }

   public static BedrockAnimation get(String cosmeticId, String json) {
      return json != null && !json.isBlank() ? (BedrockAnimation)((Optional)CACHE.computeIfAbsent(cosmeticId + "#" + json.hashCode(), (key) -> Optional.ofNullable(parse(json)))).orElse((Object)null) : null;
   }

   public static BedrockAnimation get(String cosmeticId, String json, String clipName) {
      if (json != null && !json.isBlank()) {
         String requested = normalizeClipName(clipName);
         String key = cosmeticId + "#" + json.hashCode() + "#" + requested;
         return (BedrockAnimation)((Optional)CACHE.computeIfAbsent(key, (ignored) -> Optional.ofNullable(parse(json, requested)))).orElse((Object)null);
      } else {
         return null;
      }
   }

   public static BedrockAnimation parse(String json) {
      return parse(json, (String)null);
   }

   private static BedrockAnimation parse(String json, String requestedClip) {
      if (json != null && !json.isBlank()) {
         try {
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            JsonObject animations = root.getAsJsonObject("animations");
            if (animations != null && animations.size() != 0) {
               Map.Entry<String, JsonElement> selected = selectClip(animations, requestedClip);
               if (requestedClip == null && animations.size() > 1) {
                  LOGGER.warn("Bedrock animation file declares {} clips; playing '{}' and ignoring the rest", animations.size(), selected.getKey());
               }

               return parseClip(((JsonElement)selected.getValue()).getAsJsonObject());
            } else {
               LOGGER.warn("Bedrock animation has no 'animations' — nothing to play");
               return null;
            }
         } catch (Exception e) {
            LOGGER.error("Failed to parse Bedrock animation", e);
            return null;
         }
      } else {
         return null;
      }
   }

   private static Map.Entry<String, JsonElement> selectClip(JsonObject animations, String requestedClip) {
      if (requestedClip != null) {
         Map.Entry<String, JsonElement> match = findClip(animations, requestedClip);
         if (match != null) {
            return match;
         }

         if ("run".equals(requestedClip)) {
            match = findClip(animations, "walk");
            if (match != null) {
               return match;
            }
         }

         match = findClip(animations, "idle");
         if (match != null) {
            return match;
         }
      }

      return (Map.Entry)animations.entrySet().iterator().next();
   }

   private static Map.Entry<String, JsonElement> findClip(JsonObject animations, String requestedClip) {
      for(Map.Entry<String, JsonElement> entry : animations.entrySet()) {
         String name = normalizeClipName((String)entry.getKey());
         if (name.equals(requestedClip) || name.endsWith("." + requestedClip) || name.endsWith("_" + requestedClip) || name.endsWith(":" + requestedClip) || name.endsWith("/" + requestedClip)) {
            return entry;
         }
      }

      return null;
   }

   private static String normalizeClipName(String name) {
      return name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
   }

   private static BedrockAnimation parseClip(JsonObject clip) {
      boolean loop = !clip.has("loop") || truthyLoop(clip.get("loop"));
      float length = clip.has("animation_length") ? clip.get("animation_length").getAsFloat() * 20.0F : 0.0F;
      Map<String, Bone> bones = new LinkedHashMap();
      JsonObject bonesObj = clip.getAsJsonObject("bones");
      if (bonesObj != null) {
         for(Map.Entry<String, JsonElement> entry : bonesObj.entrySet()) {
            JsonObject bone = ((JsonElement)entry.getValue()).getAsJsonObject();
            List<Key> rotation = channel(bone.get("rotation"), (String)entry.getKey(), "rotation");
            List<Key> position = channel(bone.get("position"), (String)entry.getKey(), "position");
            List<Key> scale = channel(bone.get("scale"), (String)entry.getKey(), "scale");
            if (!rotation.isEmpty() || !position.isEmpty() || !scale.isEmpty()) {
               bones.put((String)entry.getKey(), new Bone(rotation, position, scale));
            }
         }
      }

      if (bones.isEmpty()) {
         LOGGER.warn("Bedrock animation has no animated bones — nothing to play");
         return null;
      } else {
         if (length <= 0.0F) {
            for(Bone bone : bones.values()) {
               length = Math.max(length, bone.end());
            }
         }

         return new BedrockAnimation(Map.copyOf(bones), length > 0.0F ? length : 20.0F, loop);
      }
   }

   private static boolean truthyLoop(JsonElement loop) {
      return loop.isJsonPrimitive() && loop.getAsJsonPrimitive().isString() ? "true".equals(loop.getAsString().toLowerCase(Locale.ROOT)) : loop.getAsBoolean();
   }

   private static List<Key> channel(JsonElement el, String boneName, String channelName) {
      if (el == null) {
         return List.of();
      } else {
         List<Key> keys = new ArrayList();

         try {
            if (el.isJsonArray()) {
               float[] v = vec3(el, channelName);
               keys.add(new Key(0.0F, v, v, false));
               return List.copyOf(keys);
            } else {
               JsonObject obj = el.getAsJsonObject();
               if (obj.has("vector") && !obj.has("lerp_mode")) {
                  float[] v = vec3(obj.get("vector"), channelName);
                  keys.add(new Key(0.0F, v, v, false));
                  return List.copyOf(keys);
               } else {
                  for(Map.Entry<String, JsonElement> entry : obj.entrySet()) {
                     float time;
                     try {
                        time = Float.parseFloat((String)entry.getKey()) * 20.0F;
                     } catch (NumberFormatException var9) {
                        LOGGER.warn("Bedrock animation bone '{}' {} has a keyframe named '{}', which isn't a time — skipped", new Object[]{boneName, channelName, entry.getKey()});
                        continue;
                     }

                     keys.add(key(time, (JsonElement)entry.getValue(), channelName));
                  }

                  keys.sort((a, b) -> Float.compare(a.time, b.time));
                  return List.copyOf(keys);
               }
            }
         } catch (Exception e) {
            LOGGER.warn("Bedrock animation bone '{}' has a malformed {} channel — dropped", new Object[]{boneName, channelName, e});
            return List.of();
         }
      }
   }

   private static Key key(float time, JsonElement el, String channelName) {
      if (el.isJsonArray()) {
         float[] v = vec3(el, channelName);
         return new Key(time, v, v, false);
      } else {
         JsonObject obj = el.getAsJsonObject();
         boolean smooth = obj.has("lerp_mode") && "catmullrom".equalsIgnoreCase(obj.get("lerp_mode").getAsString());
         float[] post = obj.has("post") ? vec3(unwrap(obj.get("post")), channelName) : vec3(unwrap(obj.get("vector")), channelName);
         float[] pre = obj.has("pre") ? vec3(unwrap(obj.get("pre")), channelName) : post;
         return new Key(time, pre, post, smooth);
      }
   }

   private static JsonElement unwrap(JsonElement el) {
      return el != null && el.isJsonObject() && el.getAsJsonObject().has("vector") ? el.getAsJsonObject().get("vector") : el;
   }

   private static float[] vec3(JsonElement el, String channelName) {
      float rest = "scale".equals(channelName) ? 1.0F : 0.0F;
      if (el == null) {
         return new float[]{rest, rest, rest};
      } else if (el.isJsonPrimitive()) {
         if (el.getAsJsonPrimitive().isNumber()) {
            float v = el.getAsFloat();
            return new float[]{v, v, v};
         } else {
            LOGGER.warn("Bedrock animation {} is the expression '{}'; Molang isn't evaluated here — the bone holds still. Bake it into keyframes.", channelName, el.getAsString());
            return new float[]{rest, rest, rest};
         }
      } else {
         float[] out = new float[]{rest, rest, rest};

         for(int i = 0; i < 3 && i < el.getAsJsonArray().size(); ++i) {
            JsonElement component = el.getAsJsonArray().get(i);
            if (component.isJsonPrimitive() && component.getAsJsonPrimitive().isNumber()) {
               out[i] = component.getAsFloat();
            } else {
               LOGGER.warn("Bedrock animation {} component {} is '{}'; Molang isn't evaluated here — that axis holds still.", new Object[]{channelName, i, component});
            }
         }

         return out;
      }
   }

   public float lengthTicks() {
      return this.lengthTicks;
   }

   public boolean loops() {
      return this.loop;
   }

   public Map<String, BonePose> pose(float tick) {
      float at = this.loop ? floorMod(tick, this.lengthTicks) : Math.min(Math.max(tick, 0.0F), this.lengthTicks);
      Map<String, BonePose> out = new HashMap(this.bones.size());
      float[] rotationBuffer = new float[3];
      float[] positionBuffer = new float[3];
      float[] scaleBuffer = new float[3];

      for(Map.Entry<String, Bone> entry : this.bones.entrySet()) {
         Bone bone = (Bone)entry.getValue();
         float[] rotation = this.sample(bone.rotation, at, 0.0F, rotationBuffer);
         float[] position = this.sample(bone.position, at, 0.0F, positionBuffer);
         float[] scale = this.sample(bone.scale, at, 1.0F, scaleBuffer);
         out.put((String)entry.getKey(), new BonePose(rotation[0], -rotation[1], -rotation[2], -position[0], position[1], position[2], scale[0], scale[1], scale[2], BonePose.Order.ZYX));
      }

      return out;
   }

   private static float floorMod(float value, float span) {
      if (span <= 0.0F) {
         return 0.0F;
      } else {
         float wrapped = value % span;
         return wrapped < 0.0F ? wrapped + span : wrapped;
      }
   }

   private float[] sample(List<Key> keys, float tick, float rest, float[] buffer) {
      if (keys.isEmpty()) {
         Arrays.fill(buffer, rest);
         return buffer;
      } else if (keys.size() == 1) {
         return ((Key)keys.get(0)).post;
      } else {
         int low = 0;
         int high = keys.size();

         while(low < high) {
            int middle = low + high >>> 1;
            if (tick <= ((Key)keys.get(middle)).time) {
               high = middle;
            } else {
               low = middle + 1;
            }
         }

         int next = low == keys.size() ? -1 : low;
         if (next <= 0) {
            return next == 0 ? ((Key)keys.get(0)).pre : ((Key)keys.get(keys.size() - 1)).post;
         } else {
            Key from = (Key)keys.get(next - 1);
            Key to = (Key)keys.get(next);
            float span = to.time - from.time;
            float a = span <= 0.0F ? 1.0F : (tick - from.time) / span;
            if (!from.smooth) {
               return lerp(from.post, to.pre, a, buffer);
            } else {
               float[] before = this.neighbour(keys, next - 2, true);
               float[] after = this.neighbour(keys, next + 1, false);
               return catmullRom(before, from.post, to.pre, after, a, buffer);
            }
         }
      }
   }

   private float[] neighbour(List<Key> keys, int index, boolean before) {
      if (index >= 0 && index < keys.size()) {
         return before ? ((Key)keys.get(index)).post : ((Key)keys.get(index)).pre;
      } else if (this.loop) {
         Key wrapped = before ? (Key)keys.get(Math.max(0, keys.size() - 2)) : (Key)keys.get(Math.min(keys.size() - 1, 1));
         return before ? wrapped.post : wrapped.pre;
      } else {
         return before ? ((Key)keys.get(0)).post : ((Key)keys.get(keys.size() - 1)).pre;
      }
   }

   private static float[] lerp(float[] from, float[] to, float a, float[] out) {
      for(int i = 0; i < 3; ++i) {
         out[i] = from[i] + (to[i] - from[i]) * a;
      }

      return out;
   }

   private static float[] catmullRom(float[] p0, float[] p1, float[] p2, float[] p3, float a, float[] out) {
      float a2 = a * a;
      float a3 = a2 * a;

      for(int i = 0; i < 3; ++i) {
         out[i] = 0.5F * (2.0F * p1[i] + (-p0[i] + p2[i]) * a + (2.0F * p0[i] - 5.0F * p1[i] + 4.0F * p2[i] - p3[i]) * a2 + (-p0[i] + 3.0F * p1[i] - 3.0F * p2[i] + p3[i]) * a3);
      }

      return out;
   }

   private long estimatedBytes() {
      long bytes = 256L;

      for(Map.Entry<String, Bone> entry : this.bones.entrySet()) {
         Bone bone = (Bone)entry.getValue();
         bytes += 192L + (long)((String)entry.getKey()).length() * 2L + 128L * (long)(bone.rotation.size() + bone.position.size() + bone.scale.size());
      }

      return bytes;
   }

   private static record Key(float time, float[] pre, float[] post, boolean smooth) {
   }

   private static record Bone(List<Key> rotation, List<Key> position, List<Key> scale) {
      float end() {
         float last = 0.0F;

         for(List<Key> channel : List.of(this.rotation, this.position, this.scale)) {
            if (!channel.isEmpty()) {
               last = Math.max(last, ((Key)channel.get(channel.size() - 1)).time);
            }
         }

         return last;
      }
   }
}
