package net.tgclient.core.emote;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class EmoteClip {
   private static final Logger LOGGER = LoggerFactory.getLogger("tgclientcore");
   private final float duration;
   private final Map<String, List<Keyframe>> parts;

   private EmoteClip(float duration, Map<String, List<Keyframe>> parts) {
      this.duration = duration;
      this.parts = parts;
   }

   private static float[] sample(List<Keyframe> frames, float tick) {
      Keyframe prev = (Keyframe)frames.get(0);
      if (tick <= prev.tick) {
         return new float[]{prev.xDeg, prev.yDeg, prev.zDeg};
      } else {
         for(Keyframe next : frames) {
            if (tick <= next.tick) {
               float span = next.tick - prev.tick;
               float a = span <= 0.0F ? 1.0F : (tick - prev.tick) / span;
               return new float[]{prev.xDeg + (next.xDeg - prev.xDeg) * a, prev.yDeg + (next.yDeg - prev.yDeg) * a, prev.zDeg + (next.zDeg - prev.zDeg) * a};
            }

            prev = next;
         }

         return new float[]{prev.xDeg, prev.yDeg, prev.zDeg};
      }
   }

   public static EmoteClip parse(String json) {
      try {
         JsonObject root = JsonParser.parseString(json).getAsJsonObject();
         float duration = root.get("duration").getAsFloat();
         Map<String, List<Keyframe>> parts = new HashMap();
         JsonObject partsObj = root.getAsJsonObject("parts");

         for(Map.Entry<String, JsonElement> part : partsObj.entrySet()) {
            List<Keyframe> frames = new ArrayList();

            for(JsonElement frameEl : ((JsonElement)part.getValue()).getAsJsonArray()) {
               JsonObject frame = frameEl.getAsJsonObject();
               JsonArray rot = frame.getAsJsonArray("rot");
               frames.add(new Keyframe(frame.get("t").getAsFloat(), rot.get(0).getAsFloat(), rot.get(1).getAsFloat(), rot.get(2).getAsFloat()));
            }

            frames.sort((a, b) -> Float.compare(a.tick, b.tick));
            if (!frames.isEmpty()) {
               parts.put((String)part.getKey(), frames);
            }
         }

         return new EmoteClip(duration, parts);
      } catch (Exception e) {
         LOGGER.error("Failed to parse emote clip", e);
         return null;
      }
   }

   public float duration() {
      return this.duration;
   }

   public Map<String, float[]> pose(float tick) {
      Map<String, float[]> result = new HashMap();

      for(Map.Entry<String, List<Keyframe>> entry : this.parts.entrySet()) {
         result.put((String)entry.getKey(), sample((List)entry.getValue(), tick));
      }

      return result;
   }

   public static record Keyframe(float tick, float xDeg, float yDeg, float zDeg) {
   }
}
