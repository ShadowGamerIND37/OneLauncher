package net.tgclient.client.render;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.core.equip.CosmeticModelCache;
import net.tgclient.core.model.BedrockGeometry;
import net.tgclient.core.model.BonePose;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4608;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Environment(EnvType.CLIENT)
public final class CosmeticModel {
   private static final Logger LOGGER = LoggerFactory.getLogger("tgclientcore");
   private static final CosmeticModelCache<CosmeticModel> CACHE = new CosmeticModelCache<CosmeticModel>(67108864L, CosmeticModel::retainedBytes);
   private static final float DEG_TO_RAD = ((float)Math.PI / 180F);
   private static final ThreadLocal<List<Matrix4f>> TRANSFORMS = ThreadLocal.withInitial(ArrayList::new);
   private final List<Quad> quads;
   private final Group root;
   private final @Nullable HeadDisplay headDisplay;
   private final Map<String, float[]> namedGroups;
   private final boolean hasRest;

   private CosmeticModel(List<Quad> quads, Group root, @Nullable HeadDisplay headDisplay) {
      this.quads = quads;
      this.root = root;
      this.headDisplay = headDisplay;
      this.hasRest = root.hasRest();
      Map<String, float[]> named = new LinkedHashMap();
      collectNamed(root, named);
      this.namedGroups = Map.copyOf(named);
   }

   private static void collectNamed(Group group, Map<String, float[]> into) {
      if (group.name != null) {
         into.put(group.name, new float[]{group.pivotX, group.pivotY, group.pivotZ});
      }

      for(Group child : group.children) {
         collectNamed(child, into);
      }

   }

   private long retainedBytes() {
      return 1024L + (long)this.quads.size() * 256L + (long)this.namedGroups.size() * 256L + groupBytes(this.root);
   }

   private static long groupBytes(Group group) {
      long bytes = 192L + (long)group.quads.size() * 8L;

      for(Group child : group.children) {
         bytes += groupBytes(child);
      }

      return bytes;
   }

   public Map<String, float[]> namedGroups() {
      return this.namedGroups;
   }

   public @Nullable HeadDisplay headDisplay() {
      return this.headDisplay;
   }

   public static CosmeticModel get(String cosmeticId, String modelJson) {
      if (modelJson == null) {
         return null;
      } else {
         String key = cosmeticId + "#" + modelJson.hashCode();
         CosmeticModel parsed = CACHE.get(key, () -> parse(cosmeticId, modelJson));
         return parsed != null && !parsed.quads.isEmpty() ? parsed : null;
      }
   }

   private static CosmeticModel parse(String cosmeticId, String modelJson) {
      List<Quad> quads = new ArrayList();

      try {
         JsonObject root = JsonParser.parseString(BedrockGeometry.toJavaModel(modelJson)).getAsJsonObject();
         JsonElement elementsEl = root.get("elements");
         if (elementsEl != null && elementsEl.isJsonArray()) {
            List<List<Quad>> byElement = new ArrayList();

            for(JsonElement el : elementsEl.getAsJsonArray()) {
               List<Quad> elementQuads = new ArrayList();
               JsonObject element = el.getAsJsonObject();
               JsonObject faces = element.getAsJsonObject("faces");
               if (faces != null) {
                  ElementRotation rot = rotation(element.getAsJsonObject("rotation"));
                  float[] from = vec3(element.getAsJsonArray("from"));
                  float[] to = vec3(element.getAsJsonArray("to"));

                  for(Map.Entry<String, JsonElement> face : faces.entrySet()) {
                     JsonObject faceObj = ((JsonElement)face.getValue()).getAsJsonObject();
                     float[] uv = faceUv(faceObj, (String)face.getKey(), from, to);
                     Quad quad = buildFace((String)face.getKey(), from, to, uv, rot, faceUvRotation(faceObj));
                     if (quad != null) {
                        elementQuads.add(quad);
                     }
                  }
               }

               byElement.add(elementQuads);
               quads.addAll(elementQuads);
            }

            Group tree = buildGroups(root.get("groups"), byElement, cosmeticId);
            HeadDisplay head = headDisplay(root.getAsJsonObject("display"));
            LOGGER.debug("Parsed cosmetic model {} -> {} quads, {} named groups, head display: {}", new Object[]{cosmeticId, quads.size(), tree.countNamed(), head != null});
            return new CosmeticModel(quads, tree, head);
         } else {
            LOGGER.warn("Cosmetic model {} has no elements — nothing to render", cosmeticId);
            return new CosmeticModel(List.of(), CosmeticModel.Group.empty(), (HeadDisplay)null);
         }
      } catch (Exception e) {
         LOGGER.error("Failed to parse cosmetic model {}", cosmeticId, e);
         return new CosmeticModel(List.of(), CosmeticModel.Group.empty(), (HeadDisplay)null);
      }
   }

   private static @Nullable HeadDisplay headDisplay(@Nullable JsonObject display) {
      if (display == null) {
         return null;
      } else {
         JsonObject head = display.getAsJsonObject("head");
         if (head == null) {
            return null;
         } else {
            Vector3f translation = vec3f(head.getAsJsonArray("translation"), 0.0F);
            translation.mul(0.0625F);
            clamp(translation, 5.0F);
            Vector3f scale = vec3f(head.getAsJsonArray("scale"), 1.0F);
            clamp(scale, 4.0F);
            return new HeadDisplay(translation, vec3f(head.getAsJsonArray("rotation"), 0.0F), scale);
         }
      }
   }

   private static void clamp(Vector3f v, float bound) {
      v.set(Math.max(-bound, Math.min(bound, v.x())), Math.max(-bound, Math.min(bound, v.y())), Math.max(-bound, Math.min(bound, v.z())));
   }

   private static Vector3f vec3f(@Nullable JsonArray a, float fallback) {
      return a != null && a.size() == 3 ? new Vector3f(a.get(0).getAsFloat(), a.get(1).getAsFloat(), a.get(2).getAsFloat()) : new Vector3f(fallback, fallback, fallback);
   }

   private static Group buildGroups(JsonElement groupsEl, List<List<Quad>> byElement, String cosmeticId) {
      boolean[] claimed = new boolean[byElement.size()];
      List<Group> children = new ArrayList();
      if (groupsEl != null && groupsEl.isJsonArray()) {
         for(JsonElement child : groupsEl.getAsJsonArray()) {
            Group group = buildGroup(child, byElement, claimed, cosmeticId);
            if (group != null) {
               children.add(group);
            }
         }
      }

      List<Quad> loose = new ArrayList();

      for(int i = 0; i < byElement.size(); ++i) {
         if (!claimed[i]) {
            loose.addAll((Collection)byElement.get(i));
         }
      }

      return new Group((String)null, 0.0F, 0.0F, 0.0F, (float[])null, List.copyOf(loose), List.copyOf(children));
   }

   private static Group buildGroup(JsonElement node, List<List<Quad>> byElement, boolean[] claimed, String cosmeticId) {
      if (node != null && node.isJsonObject()) {
         JsonObject obj = node.getAsJsonObject();
         String name = obj.has("name") ? obj.get("name").getAsString() : null;
         float[] origin = obj.has("origin") ? vec3(obj.getAsJsonArray("origin")) : new float[]{8.0F, 8.0F, 8.0F};
         List<Quad> own = new ArrayList();
         List<Group> kids = new ArrayList();
         JsonElement childrenEl = obj.get("children");
         if (childrenEl != null && childrenEl.isJsonArray()) {
            for(JsonElement child : childrenEl.getAsJsonArray()) {
               if (child.isJsonObject()) {
                  Group nested = buildGroup(child, byElement, claimed, cosmeticId);
                  if (nested != null) {
                     kids.add(nested);
                  }
               } else if (child.isJsonPrimitive()) {
                  int index = child.getAsInt();
                  if (index >= 0 && index < byElement.size()) {
                     claimed[index] = true;
                     own.addAll((Collection)byElement.get(index));
                  } else {
                     LOGGER.warn("Cosmetic model {} group '{}' references element {} which doesn't exist", new Object[]{cosmeticId, name, index});
                  }
               }
            }
         }

         float[] rest = null;
         if (obj.has("rotation")) {
            float[] angles = vec3(obj.getAsJsonArray("rotation"));
            if (angles[0] != 0.0F || angles[1] != 0.0F || angles[2] != 0.0F) {
               rest = angles;
            }
         }

         return new Group(name, (origin[0] - 8.0F) / 16.0F, origin[1] / 16.0F, (origin[2] - 8.0F) / 16.0F, rest, List.copyOf(own), List.copyOf(kids));
      } else {
         return null;
      }
   }

   private static float[] vec3(JsonArray array) {
      return new float[]{array.get(0).getAsFloat(), array.get(1).getAsFloat(), array.get(2).getAsFloat()};
   }

   private static @Nullable ElementRotation rotation(JsonObject rot) {
      if (rot == null) {
         return null;
      } else {
         float[] origin = rot.has("origin") ? vec3(rot.getAsJsonArray("origin")) : new float[]{8.0F, 8.0F, 8.0F};
         Quaternionf turn;
         if (rot.has("angles")) {
            float[] a = vec3(rot.getAsJsonArray("angles"));
            if (a[0] == 0.0F && a[1] == 0.0F && a[2] == 0.0F) {
               return null;
            }

            turn = zyx(a[0], a[1], a[2]);
         } else if (!rot.has("x") && !rot.has("y") && !rot.has("z")) {
            if (!rot.has("angle")) {
               return null;
            }

            float angle = rot.get("angle").getAsFloat();
            if (angle == 0.0F) {
               return null;
            }

            float rad = angle * ((float)Math.PI / 180F);
            Quaternionf var10000;
            switch (rot.has("axis") ? rot.get("axis").getAsString() : "y") {
               case "x" -> var10000 = (new Quaternionf()).rotationX(rad);
               case "z" -> var10000 = (new Quaternionf()).rotationZ(rad);
               default -> var10000 = (new Quaternionf()).rotationY(rad);
            }

            turn = var10000;
         } else {
            turn = zyx(rot.has("x") ? rot.get("x").getAsFloat() : 0.0F, rot.has("y") ? rot.get("y").getAsFloat() : 0.0F, rot.has("z") ? rot.get("z").getAsFloat() : 0.0F);
         }

         return new ElementRotation(turn, origin[0], origin[1], origin[2]);
      }
   }

   private static Quaternionf zyx(float xDeg, float yDeg, float zDeg) {
      return (new Quaternionf()).rotationZYX(zDeg * ((float)Math.PI / 180F), yDeg * ((float)Math.PI / 180F), xDeg * ((float)Math.PI / 180F));
   }

   private static int faceUvRotation(JsonObject face) {
      return face.has("rotation") ? face.get("rotation").getAsInt() : 0;
   }

   private static float[] faceUv(JsonObject face, String dir, float[] from, float[] to) {
      JsonElement uvEl = face.get("uv");
      if (uvEl != null && uvEl.isJsonArray()) {
         JsonArray a = uvEl.getAsJsonArray();
         return new float[]{a.get(0).getAsFloat(), a.get(1).getAsFloat(), a.get(2).getAsFloat(), a.get(3).getAsFloat()};
      } else {
         float[] var10000;
         switch (dir) {
            case "north":
            case "south":
               var10000 = new float[]{from[0], 16.0F - to[1], to[0], 16.0F - from[1]};
               break;
            case "east":
            case "west":
               var10000 = new float[]{from[2], 16.0F - to[1], to[2], 16.0F - from[1]};
               break;
            default:
               var10000 = new float[]{from[0], from[2], to[0], to[2]};
         }

         return var10000;
      }
   }

   private static Quad buildFace(String dir, float[] from, float[] to, float[] uv, @Nullable ElementRotation rot, int uvRot) {
      float x1 = from[0];
      float y1 = from[1];
      float z1 = from[2];
      float x2 = to[0];
      float y2 = to[1];
      float z2 = to[2];
      float nx = 0.0F;
      float ny = 0.0F;
      float nz = 0.0F;
      float[] cx;
      float[] cy;
      float[] cz;
      switch (dir) {
         case "north":
            cx = new float[]{x2, x2, x1, x1};
            cy = new float[]{y2, y1, y1, y2};
            cz = new float[]{z1, z1, z1, z1};
            nz = -1.0F;
            break;
         case "south":
            cx = new float[]{x1, x1, x2, x2};
            cy = new float[]{y2, y1, y1, y2};
            cz = new float[]{z2, z2, z2, z2};
            nz = 1.0F;
            break;
         case "west":
            cx = new float[]{x1, x1, x1, x1};
            cy = new float[]{y2, y1, y1, y2};
            cz = new float[]{z1, z1, z2, z2};
            nx = -1.0F;
            break;
         case "east":
            cx = new float[]{x2, x2, x2, x2};
            cy = new float[]{y2, y1, y1, y2};
            cz = new float[]{z2, z2, z1, z1};
            nx = 1.0F;
            break;
         case "up":
            cx = new float[]{x1, x1, x2, x2};
            cy = new float[]{y2, y2, y2, y2};
            cz = new float[]{z1, z2, z2, z1};
            ny = 1.0F;
            break;
         case "down":
            cx = new float[]{x1, x1, x2, x2};
            cy = new float[]{y1, y1, y1, y1};
            cz = new float[]{z2, z1, z1, z2};
            ny = -1.0F;
            break;
         default:
            return null;
      }

      float[] xs = new float[4];
      float[] ys = new float[4];
      float[] zs = new float[4];
      Vector3f v = new Vector3f();

      for(int i = 0; i < 4; ++i) {
         float px = cx[i];
         float py = cy[i];
         float pz = cz[i];
         if (rot != null) {
            rot.turn().transform(v.set(px - rot.ox(), py - rot.oy(), pz - rot.oz()));
            px = rot.ox() + v.x;
            py = rot.oy() + v.y;
            pz = rot.oz() + v.z;
         }

         xs[i] = (px - 8.0F) / 16.0F;
         ys[i] = py / 16.0F;
         zs[i] = (pz - 8.0F) / 16.0F;
      }

      if (rot != null) {
         rot.turn().transform(v.set(nx, ny, nz));
         nx = v.x;
         ny = v.y;
         nz = v.z;
      }

      float u1 = uv[0] / 16.0F;
      float v1 = uv[1] / 16.0F;
      float u2 = uv[2] / 16.0F;
      float v2 = uv[3] / 16.0F;
      float[] us = new float[4];
      float[] vs = new float[4];

      for(int i = 0; i < 4; ++i) {
         int corner = uvCorner(i, uvRot);
         us[i] = corner != 0 && corner != 1 ? u2 : u1;
         vs[i] = corner != 0 && corner != 3 ? v2 : v1;
      }

      return new Quad(xs, ys, zs, us, vs, nx, ny, nz);
   }

   private static int uvCorner(int vertex, int uvRot) {
      return (vertex + Math.floorMod(uvRot, 360) / 90) % 4;
   }

   public void render(class_4587.class_4665 pose, class_4588 consumer, int packedLight) {
      this.render(pose, consumer, packedLight, (Map)null);
   }

   public void render(class_4587.class_4665 pose, class_4588 consumer, int packedLight, @Nullable Map<String, BonePose> groupPoses) {
      if ((groupPoses == null || groupPoses.isEmpty()) && !this.hasRest) {
         for(Quad quad : this.quads) {
            emit(quad, pose, consumer, packedLight);
         }

      } else {
         this.renderGroup(this.root, transformAt(0).identity(), pose, consumer, packedLight, groupPoses == null ? Map.of() : groupPoses, 1);
      }
   }

   private static Matrix4f transformAt(int depth) {
      List<Matrix4f> transforms = (List)TRANSFORMS.get();

      while(transforms.size() <= depth) {
         transforms.add(new Matrix4f());
      }

      return (Matrix4f)transforms.get(depth);
   }

   private void renderGroup(Group group, Matrix4f parent, class_4587.class_4665 pose, class_4588 consumer, int packedLight, Map<String, BonePose> groupPoses, int depth) {
      BonePose animated = group.name == null ? null : (BonePose)groupPoses.get(group.name);
      if (animated != null && animated.isIdentity()) {
         animated = null;
      }

      Matrix4f local = parent;
      if (animated != null || group.rest != null) {
         local = transformAt(depth).set(parent).translate(group.pivotX, group.pivotY, group.pivotZ);
         if (animated != null) {
            local.translate(animated.posX() / 16.0F, animated.posY() / 16.0F, animated.posZ() / 16.0F);
         }

         rotate(local, group.rest, animated);
         if (animated != null) {
            local.scale(animated.scaleX(), animated.scaleY(), animated.scaleZ());
         }

         local.translate(-group.pivotX, -group.pivotY, -group.pivotZ);
      }

      for(Quad quad : group.quads) {
         emit(quad, local, pose, consumer, packedLight);
      }

      for(Group child : group.children) {
         this.renderGroup(child, local, pose, consumer, packedLight, groupPoses, depth + 1);
      }

   }

   private static void rotate(Matrix4f matrix, float @Nullable [] rest, @Nullable BonePose pose) {
      if (pose == null) {
         matrix.rotateZYX(rest[2] * ((float)Math.PI / 180F), rest[1] * ((float)Math.PI / 180F), rest[0] * ((float)Math.PI / 180F));
      } else if (pose.order() == BonePose.Order.ZYX) {
         float x = pose.rotX();
         float y = pose.rotY();
         float z = pose.rotZ();
         if (rest != null) {
            x += rest[0];
            y += rest[1];
            z += rest[2];
         }

         matrix.rotateZYX(z * ((float)Math.PI / 180F), y * ((float)Math.PI / 180F), x * ((float)Math.PI / 180F));
      } else {
         if (rest != null) {
            matrix.rotateZYX(rest[2] * ((float)Math.PI / 180F), rest[1] * ((float)Math.PI / 180F), rest[0] * ((float)Math.PI / 180F));
         }

         matrix.rotateXYZ(pose.rotX() * ((float)Math.PI / 180F), pose.rotY() * ((float)Math.PI / 180F), pose.rotZ() * ((float)Math.PI / 180F));
      }
   }

   private static void emit(Quad quad, class_4587.class_4665 pose, class_4588 consumer, int packedLight) {
      for(int i = 0; i < 4; ++i) {
         consumer.method_56824(pose, quad.xs[i], quad.ys[i], quad.zs[i]).method_1336(255, 255, 255, 255).method_22913(quad.us[i], quad.vs[i]).method_22922(class_4608.field_21444).method_60803(packedLight).method_60831(pose, quad.nx, quad.ny, quad.nz);
      }

   }

   private static void emit(Quad quad, Matrix4f transform, class_4587.class_4665 pose, class_4588 consumer, int packedLight) {
      if ((transform.properties() & 4) != 0) {
         emit(quad, pose, consumer, packedLight);
      } else {
         float nx = transform.m00() * quad.nx + transform.m10() * quad.ny + transform.m20() * quad.nz;
         float ny = transform.m01() * quad.nx + transform.m11() * quad.ny + transform.m21() * quad.nz;
         float nz = transform.m02() * quad.nx + transform.m12() * quad.ny + transform.m22() * quad.nz;
         float inverseLength = org.joml.Math.invsqrt(nx * nx + ny * ny + nz * nz);
         nx *= inverseLength;
         ny *= inverseLength;
         nz *= inverseLength;

         for(int i = 0; i < 4; ++i) {
            float x = quad.xs[i];
            float y = quad.ys[i];
            float z = quad.zs[i];
            consumer.method_56824(pose, transform.m00() * x + transform.m10() * y + transform.m20() * z + transform.m30(), transform.m01() * x + transform.m11() * y + transform.m21() * z + transform.m31(), transform.m02() * x + transform.m12() * y + transform.m22() * z + transform.m32()).method_1336(255, 255, 255, 255).method_22913(quad.us[i], quad.vs[i]).method_22922(class_4608.field_21444).method_60803(packedLight).method_60831(pose, nx, ny, nz);
         }

      }
   }

   @Environment(EnvType.CLIENT)
   public static record HeadDisplay(Vector3f translation, Vector3f rotation, Vector3f scale) {
   }

   @Environment(EnvType.CLIENT)
   private static record ElementRotation(Quaternionfc turn, float ox, float oy, float oz) {
   }

   @Environment(EnvType.CLIENT)
   private static record Quad(float[] xs, float[] ys, float[] zs, float[] us, float[] vs, float nx, float ny, float nz) {
   }

   @Environment(EnvType.CLIENT)
   private static record Group(@Nullable String name, float pivotX, float pivotY, float pivotZ, float @Nullable [] rest, List<Quad> quads, List<Group> children) {
      static Group empty() {
         return new Group((String)null, 0.0F, 0.0F, 0.0F, (float[])null, List.of(), List.of());
      }

      int countNamed() {
         int n = this.name == null ? 0 : 1;

         for(Group child : this.children) {
            n += child.countNamed();
         }

         return n;
      }

      boolean hasRest() {
         if (this.rest != null) {
            return true;
         } else {
            for(Group child : this.children) {
               if (child.hasRest()) {
                  return true;
               }
            }

            return false;
         }
      }
   }
}
