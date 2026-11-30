package net.tgclient.core.model;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class BedrockGeometry {
   private static final Logger LOGGER = LoggerFactory.getLogger("tgclientcore");
   private static final Gson GSON = new Gson();
   private static final String TEXTURE_REF = "#0";
   private static final float CENTRE = 8.0F;
   private static final float UV_SPAN = 16.0F;
   private static final Map<String, String> MIRRORED_FACES = Map.of("east", "west", "west", "east");
   private static final Set<String> FLIP_U = Set.of("up", "down");

   private BedrockGeometry() {
   }

   private static float mirrorX(float x) {
      return 8.0F - x;
   }

   public static boolean isBedrock(String modelJson) {
      return modelJson != null && modelJson.contains("minecraft:geometry");
   }

   public static String toJavaModel(String modelJson) {
      if (!isBedrock(modelJson)) {
         return modelJson;
      } else {
         try {
            JsonObject root = JsonParser.parseString(modelJson).getAsJsonObject();
            JsonArray geometries = root.getAsJsonArray("minecraft:geometry");
            if (geometries != null && !geometries.isEmpty()) {
               if (geometries.size() > 1) {
                  LOGGER.warn("Bedrock model declares {} geometries; converting the first and ignoring the rest", geometries.size());
               }

               return convert(geometries.get(0).getAsJsonObject());
            } else {
               return modelJson;
            }
         } catch (Exception e) {
            LOGGER.error("Failed to convert Bedrock geometry", e);
            return modelJson;
         }
      }
   }

   private static String convert(JsonObject geometry) {
      JsonObject description = geometry.getAsJsonObject("description");
      float textureWidth = size(description, "texture_width");
      float textureHeight = size(description, "texture_height");
      JsonArray elements = new JsonArray();
      Map<String, JsonObject> groups = new LinkedHashMap();
      Map<String, String> parents = new LinkedHashMap();
      JsonArray bones = geometry.getAsJsonArray("bones");
      if (bones == null) {
         LOGGER.warn("Bedrock geometry has no bones — nothing to convert");
         return GSON.toJson(model(elements, new JsonArray()));
      } else {
         for(JsonElement boneEl : bones) {
            JsonObject bone = boneEl.getAsJsonObject();
            String name = bone.has("name") ? bone.get("name").getAsString() : null;
            if (name == null) {
               LOGGER.warn("Bedrock bone has no name — its cubes render, but can't be animated");
            }

            float[] pivot = vec3(bone.getAsJsonArray("pivot"));
            JsonArray children = new JsonArray();
            JsonArray cubes = bone.getAsJsonArray("cubes");
            if (cubes != null) {
               for(JsonElement cubeEl : cubes) {
                  JsonObject element = element(cubeEl.getAsJsonObject(), textureWidth, textureHeight, name);
                  if (element != null) {
                     children.add(elements.size());
                     elements.add(element);
                  }
               }
            }

            if (name != null) {
               JsonObject group = new JsonObject();
               group.addProperty("name", name);
               group.add("origin", xyz(mirrorX(pivot[0]), pivot[1], pivot[2] + 8.0F));
               if (bone.has("rotation")) {
                  float[] rest = mirrorAngles(vec3(bone.getAsJsonArray("rotation")));
                  if (rest[0] != 0.0F || rest[1] != 0.0F || rest[2] != 0.0F) {
                     group.add("rotation", xyz(rest[0], rest[1], rest[2]));
                  }
               }

               group.add("children", children);
               groups.put(name, group);
               if (bone.has("parent")) {
                  parents.put(name, bone.get("parent").getAsString());
               }
            }
         }

         return GSON.toJson(model(elements, nest(groups, parents)));
      }
   }

   private static JsonArray nest(Map<String, JsonObject> groups, Map<String, String> parents) {
      JsonArray roots = new JsonArray();

      for(Map.Entry<String, JsonObject> entry : groups.entrySet()) {
         String parent = (String)parents.get(entry.getKey());
         JsonObject parentGroup = parent == null ? null : (JsonObject)groups.get(parent);
         if (parent != null && parentGroup == null) {
            LOGGER.warn("Bedrock bone '{}' has parent '{}', which doesn't exist — treating it as a root", entry.getKey(), parent);
         }

         if (parentGroup != null && !loops((String)entry.getKey(), parents)) {
            parentGroup.getAsJsonArray("children").add((JsonElement)entry.getValue());
         } else {
            if (parentGroup != null) {
               LOGGER.warn("Bedrock bone '{}' is its own ancestor — treating it as a root", entry.getKey());
            }

            roots.add((JsonElement)entry.getValue());
         }
      }

      return roots;
   }

   private static boolean loops(String name, Map<String, String> parents) {
      Set<String> seen = new HashSet();

      for(String at = name; at != null; at = (String)parents.get(at)) {
         if (!seen.add(at)) {
            return true;
         }
      }

      return false;
   }

   private static JsonObject model(JsonArray elements, JsonArray groups) {
      JsonObject textures = new JsonObject();
      textures.addProperty("0", "cosmetic");
      JsonObject out = new JsonObject();
      out.add("textures", textures);
      out.add("elements", elements);
      out.add("groups", groups);
      return out;
   }

   private static JsonObject element(JsonObject cube, float textureWidth, float textureHeight, String boneName) {
      float[] origin = vec3(cube.getAsJsonArray("origin"));
      float[] size = vec3(cube.getAsJsonArray("size"));
      float inflate = cube.has("inflate") ? cube.get("inflate").getAsFloat() : 0.0F;
      JsonObject faces = faces(cube, textureWidth, textureHeight, boneName);
      if (faces.size() == 0) {
         return null;
      } else {
         JsonObject element = new JsonObject();
         element.add("from", xyz(mirrorX(origin[0] + size[0] + inflate), origin[1] - inflate, origin[2] + 8.0F - inflate));
         element.add("to", xyz(mirrorX(origin[0] - inflate), origin[1] + size[1] + inflate, origin[2] + size[2] + 8.0F + inflate));
         JsonObject rotation = rotation(cube, boneName);
         if (rotation != null) {
            element.add("rotation", rotation);
         }

         element.add("faces", faces);
         return element;
      }
   }

   private static JsonObject faces(JsonObject cube, float textureWidth, float textureHeight, String boneName) {
      JsonObject out = new JsonObject();
      JsonElement uv = cube.get("uv");
      if (uv == null) {
         return out;
      } else if (!uv.isJsonObject()) {
         LOGGER.warn("Bedrock cube in bone '{}' uses Box UV, which has no per-face equivalent — re-export with Box UV off. The cube is dropped.", boneName);
         return out;
      } else {
         for(Map.Entry<String, JsonElement> face : uv.getAsJsonObject().entrySet()) {
            JsonObject spec = ((JsonElement)face.getValue()).getAsJsonObject();
            float[] at = vec2(spec.getAsJsonArray("uv"));
            float[] span = vec2(spec.getAsJsonArray("uv_size"));
            if (span[0] != 0.0F && span[1] != 0.0F) {
               String dir = (String)MIRRORED_FACES.getOrDefault(face.getKey(), (String)face.getKey());
               float u1 = at[0];
               float u2 = at[0] + span[0];
               if (FLIP_U.contains(dir)) {
                  float swap = u1;
                  u1 = u2;
                  u2 = swap;
               }

               JsonArray box = new JsonArray();
               box.add(u1 * 16.0F / textureWidth);
               box.add(at[1] * 16.0F / textureHeight);
               box.add(u2 * 16.0F / textureWidth);
               box.add((at[1] + span[1]) * 16.0F / textureHeight);
               JsonObject converted = new JsonObject();
               converted.add("uv", box);
               converted.addProperty("texture", "#0");
               out.add(dir, converted);
            }
         }

         return out;
      }
   }

   private static JsonObject rotation(JsonObject cube, String boneName) {
      JsonArray rotationEl = cube.getAsJsonArray("rotation");
      if (rotationEl == null) {
         return null;
      } else {
         float[] rotation = mirrorAngles(vec3(rotationEl));
         if (rotation[0] == 0.0F && rotation[1] == 0.0F && rotation[2] == 0.0F) {
            return null;
         } else {
            float[] pivot = vec3(cube.getAsJsonArray("pivot"));
            JsonObject out = new JsonObject();
            out.add("angles", xyz(rotation[0], rotation[1], rotation[2]));
            out.add("origin", xyz(mirrorX(pivot[0]), pivot[1], pivot[2] + 8.0F));
            return out;
         }
      }
   }

   private static float[] mirrorAngles(float[] angles) {
      return new float[]{angles[0], -angles[1], -angles[2]};
   }

   private static float size(JsonObject description, String field) {
      if (description != null && description.has(field)) {
         float value = description.get(field).getAsFloat();
         return value > 0.0F ? value : 16.0F;
      } else {
         return 16.0F;
      }
   }

   private static JsonArray xyz(float x, float y, float z) {
      JsonArray out = new JsonArray();
      out.add(x);
      out.add(y);
      out.add(z);
      return out;
   }

   private static float[] vec3(JsonArray array) {
      float[] out = new float[3];
      if (array == null) {
         return out;
      } else {
         for(int i = 0; i < 3 && i < array.size(); ++i) {
            out[i] = array.get(i).getAsFloat();
         }

         return out;
      }
   }

   private static float[] vec2(JsonArray array) {
      float[] out = new float[2];
      if (array == null) {
         return out;
      } else {
         for(int i = 0; i < 2 && i < array.size(); ++i) {
            out[i] = array.get(i).getAsFloat();
         }

         return out;
      }
   }
}
