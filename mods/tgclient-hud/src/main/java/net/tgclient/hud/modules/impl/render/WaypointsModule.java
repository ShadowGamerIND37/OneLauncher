package net.tgclient.hud.modules.impl.render;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.modules.settings.BooleanSetting;
import net.tgclient.hud.modules.settings.NumberSetting;
import net.minecraft.class_332;

@Environment(EnvType.CLIENT)
public class WaypointsModule extends Module {
   private static final Type WAYPOINT_LIST = (new TypeToken<List<Waypoint>>() {
   }).getType();
   private final BooleanSetting showDistance = (BooleanSetting)this.register(new BooleanSetting("show_distance", "Show the distance to each waypoint", true));
   private final BooleanSetting showCoordinates = (BooleanSetting)this.register(new BooleanSetting("show_coordinates", "Show waypoint coordinates in the navigation marker", false));
   private final NumberSetting maxVisible = (NumberSetting)this.register(new NumberSetting("max_visible", "Maximum number of navigation markers", (double)5.0F, (double)1.0F, (double)12.0F, (double)1.0F));
   private final List<Waypoint> waypoints = new ArrayList();
   private final Gson gson = (new GsonBuilder()).setPrettyPrinting().create();
   private final Path configPath = FabricLoader.getInstance().getConfigDir().resolve("tg-client-hud").resolve("waypoints.json");

   public WaypointsModule() {
      super("Waypoints", "Create persistent, colored navigation markers for every dimension", Category.RENDER);
      this.setKeyBinding(78);
      this.load();
   }

   public List<Waypoint> getWaypoints() {
      return List.copyOf(this.waypoints);
   }

   public void upsert(Waypoint waypoint) {
      for(int i = 0; i < this.waypoints.size(); ++i) {
         if (((Waypoint)this.waypoints.get(i)).id.equals(waypoint.id)) {
            if (waypoint.world == null) {
               waypoint.world = ((Waypoint)this.waypoints.get(i)).world;
            }

            this.waypoints.set(i, waypoint);
            this.save();
            return;
         }
      }

      this.waypoints.add(waypoint);
      this.save();
   }

   public void remove(String id) {
      this.waypoints.removeIf((waypoint) -> waypoint.id.equals(id));
      this.save();
   }

   public void setWaypointEnabled(String id, boolean enabled) {
      for(Waypoint waypoint : this.waypoints) {
         if (waypoint.id.equals(id)) {
            waypoint.enabled = enabled;
            this.save();
            return;
         }
      }

   }

   public Waypoint create(String name, double x, double y, double z, String dimension, int color) {
      return new Waypoint(UUID.randomUUID().toString(), cleanName(name), x, y, z, normalizeDimension(dimension), this.currentWorld(), color | -16777216, true);
   }

   public String currentDimension() {
      return mc.field_1687 == null ? "overworld" : mc.field_1687.method_27983().method_29177().method_12832();
   }

   public String currentWorld() {
      if (mc.method_1558() != null) {
         return "server:" + mc.method_1558().field_3761.toLowerCase(Locale.ROOT);
      } else if (mc.method_1576() != null) {
         String var10000 = mc.method_1576().method_27728().method_150();
         return "singleplayer:" + var10000.toLowerCase(Locale.ROOT);
      } else {
         return "unknown";
      }
   }

   private void load() {
      if (Files.exists(this.configPath, new LinkOption[0])) {
         try {
            List<Waypoint> loaded = (List)this.gson.fromJson(Files.readString(this.configPath), WAYPOINT_LIST);
            if (loaded != null) {
               loaded.removeIf((waypoint) -> waypoint == null || waypoint.id == null || waypoint.name == null);
               this.waypoints.addAll(loaded);
            }
         } catch (Exception var2) {
         }

      }
   }

   public void save() {
      try {
         Files.createDirectories(this.configPath.getParent());
         Files.writeString(this.configPath, this.gson.toJson(this.waypoints, WAYPOINT_LIST));
      } catch (Exception var2) {
         this.sendMessage("Could not save waypoints.");
      }

   }

   public List<Waypoint> getVisibleWorldWaypoints() {
      if (!this.isInGame()) {
         return List.of();
      } else {
         String dimension = this.currentDimension();
         return this.waypoints.stream().filter((waypoint) -> waypoint.enabled && (waypoint.world == null || waypoint.world.equals(this.currentWorld())) && normalizeDimension(waypoint.dimension).equals(dimension)).sorted(Comparator.comparingDouble((waypoint) -> distanceSquared(waypoint, mc.field_1724.method_23317(), mc.field_1724.method_23318(), mc.field_1724.method_23321()))).limit(((Double)this.maxVisible.getValue()).longValue()).toList();
      }
   }

   public String getWorldLabel(Waypoint waypoint) {
      StringBuilder label = new StringBuilder(waypoint.name);
      if ((Boolean)this.showDistance.getValue()) {
         label.append("  ").append(Math.round(this.distanceToPlayer(waypoint))).append("m");
      }

      if ((Boolean)this.showCoordinates.getValue()) {
         label.append(String.format(Locale.ROOT, "  [%.0f, %.0f, %.0f]", waypoint.x, waypoint.y, waypoint.z));
      }

      return label.toString();
   }

   public double distanceToPlayer(Waypoint waypoint) {
      return mc.field_1724 == null ? (double)0.0F : Math.sqrt(distanceSquared(waypoint, mc.field_1724.method_23317(), mc.field_1724.method_23318(), mc.field_1724.method_23321()));
   }

   public void onRender(class_332 graphics, float tickDelta) {
   }

   public boolean isHudVisible() {
      return false;
   }

   private static double distanceSquared(Waypoint waypoint, double x, double y, double z) {
      double dx = waypoint.x - x;
      double dy = waypoint.y - y;
      double dz = waypoint.z - z;
      return dx * dx + dy * dy + dz * dz;
   }

   public static String cleanName(String name) {
      String cleaned = name == null ? "" : name.trim().replaceAll("\\s+", " ");
      return cleaned.length() > 40 ? cleaned.substring(0, 40) : cleaned;
   }

   public static String normalizeDimension(String dimension) {
      String cleaned = dimension == null ? "" : dimension.trim().toLowerCase(Locale.ROOT);
      int separator = cleaned.lastIndexOf(58);
      String path = separator >= 0 ? cleaned.substring(separator + 1) : cleaned;
      return "dimension".equals(path) ? "overworld" : path;
   }

   @Environment(EnvType.CLIENT)
   public static final class Waypoint {
      public String id;
      public String name;
      public double x;
      public double y;
      public double z;
      public String dimension;
      public String world;
      public int color;
      public boolean enabled;

      public Waypoint(String id, String name, double x, double y, double z, String dimension, int color, boolean enabled) {
         this(id, name, x, y, z, dimension, (String)null, color, enabled);
      }

      public Waypoint(String id, String name, double x, double y, double z, String dimension, String world, int color, boolean enabled) {
         this.id = id;
         this.name = name;
         this.x = x;
         this.y = y;
         this.z = z;
         this.dimension = dimension;
         this.world = world;
         this.color = color;
         this.enabled = enabled;
      }
   }
}
