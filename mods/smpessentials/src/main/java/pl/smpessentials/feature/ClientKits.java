package pl.smpessentials.feature;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.zip.Deflater;
import java.util.zip.Inflater;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_124;
import net.minecraft.class_1304;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1887;
import net.minecraft.class_1934;
import net.minecraft.class_2487;
import net.minecraft.class_2509;
import net.minecraft.class_2520;
import net.minecraft.class_2522;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_2873;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3902;
import net.minecraft.class_5250;
import net.minecraft.class_5251;
import net.minecraft.class_5321;
import net.minecraft.class_5625;
import net.minecraft.class_6880;
import net.minecraft.class_6903;
import net.minecraft.class_7225;
import net.minecraft.class_746;
import net.minecraft.class_7923;
import net.minecraft.class_7924;
import net.minecraft.class_9290;
import net.minecraft.class_9304;
import net.minecraft.class_9326;
import net.minecraft.class_9334;
import pl.smpessentials.SMPEssentials;

public class ClientKits {
   public static final int SIZE = 41;
   public static final class_1304[] ARMOR;
   public static final Gson GSON;
   public static final String CODE_PREFIX = "clientkits:";
   public static final Map<String, JsonObject> KITS;
   public static boolean migrated;
   public static List<class_1799> pendingItems;
   public static class_1934 restoreMode;
   public static int pendingTicks;
   public static int restoreTicks;

   public static Path file() {
      return FabricLoader.getInstance().getConfigDir().resolve("clientkits.json");
   }

   public static Path legacyFile() {
      return FabricLoader.getInstance().getConfigDir().resolve("smpessentials-kits.json");
   }

   public static JsonObject child(JsonObject parent, String key) {
      JsonElement element = parent.get(key);
      if (element != null && element.isJsonObject()) {
         return element.getAsJsonObject();
      } else {
         JsonObject created = new JsonObject();
         parent.add(key, created);
         return created;
      }
   }

   public static JsonObject readRoot() {
      try {
         if (Files.exists(file(), new LinkOption[0])) {
            JsonElement element = JsonParser.parseString(Files.readString(file()));
            if (element.isJsonObject()) {
               return element.getAsJsonObject();
            }
         }
      } catch (Exception exception) {
         SMPEssentials.LOGGER.warn("Could not read clientkits.json", exception);
      }

      JsonObject root = new JsonObject();
      root.addProperty("format", 2);
      return root;
   }

   public static void writeRoot(JsonObject root) {
      try {
         Files.writeString(file(), GSON.toJson(root));
      } catch (Exception exception) {
         SMPEssentials.LOGGER.warn("Could not save clientkits.json", exception);
      }

   }

   public static JsonObject kitsOption(JsonObject root) {
      JsonObject groups = child(child(child(root, "categories"), "Kits"), "groups");
      JsonObject general = child(groups, "General");
      if (!general.has("expanded")) {
         general.addProperty("expanded", true);
      }

      JsonObject generalOptions = child(general, "options");
      if (!generalOptions.has("Auto Switch To Creative")) {
         generalOptions.addProperty("Auto Switch To Creative", true);
      }

      JsonObject inventory = child(groups, "Inventory Kits");
      if (!inventory.has("expanded")) {
         inventory.addProperty("expanded", true);
      }

      JsonObject kits = child(child(inventory, "options"), "Kits");
      if (!kits.has("value") || !kits.get("value").isJsonArray()) {
         kits.add("value", new JsonArray());
      }

      child(kits, "pages");
      return kits;
   }

   public static void ensureLoaded() {
      JsonObject kits = kitsOption(readRoot());
      JsonObject pages = kits.getAsJsonObject("pages");
      KITS.clear();

      for(JsonElement entry : kits.getAsJsonArray("value")) {
         if (entry.isJsonPrimitive()) {
            String name = entry.getAsString();
            JsonElement page = pages.get(name);
            JsonElement items = page != null && page.isJsonObject() ? page.getAsJsonObject().get("Items") : null;
            KITS.put(name, items != null && items.isJsonObject() ? items.getAsJsonObject() : new JsonObject());
         }
      }

      if (!migrated) {
         migrateLegacy();
      }

   }

   public static void put(String name, JsonObject items) {
      JsonObject root = readRoot();
      JsonObject kits = kitsOption(root);
      JsonArray value = kits.getAsJsonArray("value");
      boolean listed = false;

      for(JsonElement entry : value) {
         if (entry.isJsonPrimitive() && entry.getAsString().equals(name)) {
            listed = true;
         }
      }

      if (!listed) {
         value.add(name);
      }

      JsonObject pages = kits.getAsJsonObject("pages");
      JsonElement existing = pages.get(name);
      JsonObject page = existing != null && existing.isJsonObject() ? existing.getAsJsonObject() : new JsonObject();
      page.add("Items", items);
      if (!page.has("Keybind")) {
         JsonObject keybind = new JsonObject();
         keybind.addProperty("type", "KEYSYM");
         keybind.addProperty("value", -1);
         page.add("Keybind", keybind);
      }

      pages.add(name, page);
      writeRoot(root);
      KITS.put(name, items);
   }

   public static boolean remove(String name) {
      JsonObject root = readRoot();
      JsonObject kits = kitsOption(root);
      JsonArray kept = new JsonArray();
      boolean found = false;

      for(JsonElement entry : kits.getAsJsonArray("value")) {
         if (entry.isJsonPrimitive() && entry.getAsString().equals(name)) {
            found = true;
         } else {
            kept.add(entry);
         }
      }

      if (!found) {
         return false;
      } else {
         kits.add("value", kept);
         kits.getAsJsonObject("pages").remove(name);
         writeRoot(root);
         KITS.remove(name);
         return true;
      }
   }

   public static String uniqueName(String requested) {
      String cleaned = requested == null ? "" : requested.trim().replaceAll("\\s+", "_");
      String stem = cleaned.isEmpty() ? "Kit" : cleaned;
      if (!KITS.containsKey(stem)) {
         return stem;
      } else {
         int n;
         for(n = 2; KITS.containsKey(stem + n); ++n) {
         }

         return stem + n;
      }
   }

   public static class_7225.class_7874 registries() {
      class_310 minecraft = class_310.method_1551();
      if (minecraft.field_1687 != null) {
         return minecraft.field_1687.method_30349();
      } else {
         return minecraft.method_1562() != null ? minecraft.method_1562().method_29091() : null;
      }
   }

   public static class_6903<class_2520> nbtOps() {
      return class_6903.method_46632(class_2509.field_11560, registries());
   }

   public static int swapArmor(int slot) {
      return slot >= 36 && slot < 40 ? 75 - slot : slot;
   }

   public static class_2561 component(String legacy) {
      if (legacy != null && !legacy.isEmpty()) {
         class_5250 root = class_2561.method_43473().method_27696(class_2583.field_24360.method_10978(false));
         class_2583 style = class_2583.field_24360;
         StringBuilder run = new StringBuilder();

         for(int i = 0; i < legacy.length(); ++i) {
            char c = legacy.charAt(i);
            class_124 formatting = (c == 167 || c == '&') && i + 1 < legacy.length() ? class_124.method_544(legacy.charAt(i + 1)) : null;
            if (formatting == null) {
               run.append(c);
            } else {
               if (!run.isEmpty()) {
                  root.method_10852(class_2561.method_43470(run.toString()).method_27696(style));
                  run.setLength(0);
               }

               style = formatting == class_124.field_1070 ? class_2583.field_24360 : style.method_27706(formatting);
               ++i;
            }
         }

         if (!run.isEmpty()) {
            root.method_10852(class_2561.method_43470(run.toString()).method_27696(style));
         }

         return root;
      } else {
         return null;
      }
   }

   public static String legacy(class_2561 component) {
      if (component == null) {
         return "";
      } else {
         StringBuilder out = new StringBuilder();
         component.method_27658((style, text) -> {
            if (text.isEmpty()) {
               return Optional.empty();
            } else {
               out.append(class_124.field_1070);
               if (style.method_10973() != null) {
                  for(class_124 formatting : class_124.values()) {
                     if (style.method_10973().equals(class_5251.method_27718(formatting))) {
                        out.append(formatting);
                        break;
                     }
                  }
               }

               if (style.method_10984()) {
                  out.append(class_124.field_1067);
               }

               if (style.method_10966()) {
                  out.append(class_124.field_1056);
               }

               if (style.method_10965()) {
                  out.append(class_124.field_1073);
               }

               if (style.method_10986()) {
                  out.append(class_124.field_1055);
               }

               if (style.method_10987()) {
                  out.append(class_124.field_1051);
               }

               out.append(text);
               return Optional.empty();
            }
         }, class_2583.field_24360);
         return out.toString();
      }
   }

   public static String extraNbt(class_1799 stack) {
      Object var2 = class_1799.field_24671.encodeStart(nbtOps(), stack).result().orElse((Object)null);
      if (!(var2 instanceof class_2487 tag)) {
         return "";
      } else {
         class_2487 components = (class_2487)tag.method_10562("components").orElse((Object)null);
         if (components == null) {
            return "";
         } else {
            class_2487 extras = components.method_10553();

            for(String owned : List.of("minecraft:damage", "minecraft:unbreakable", "minecraft:custom_name", "minecraft:lore", "minecraft:enchantments")) {
               extras.method_10551(owned);
               extras.method_10551(owned.substring(owned.indexOf(58) + 1));
            }

            return extras.method_33133() ? "" : (new class_5625()).method_32283(extras);
         }
      }
   }

   public static JsonObject spec(class_1799 stack) {
      JsonObject spec = new JsonObject();
      spec.addProperty("id", class_7923.field_41178.method_10221(stack.method_7909()).toString());
      if (stack.method_7947() != 1) {
         spec.addProperty("count", stack.method_7947());
      }

      if (stack.method_7919() != 0) {
         spec.addProperty("damage", stack.method_7919());
      }

      if (stack.method_57826(class_9334.field_49630)) {
         spec.addProperty("unbreakable", true);
      }

      String name = legacy((class_2561)stack.method_58694(class_9334.field_49631));
      if (!name.isEmpty()) {
         spec.addProperty("name", name);
      }

      class_9290 lore = (class_9290)stack.method_58694(class_9334.field_49632);
      if (lore != null && !lore.comp_2400().isEmpty()) {
         JsonArray lines = new JsonArray();

         for(class_2561 line : lore.comp_2400()) {
            lines.add(legacy(line));
         }

         spec.add("lore", lines);
      }

      JsonObject enchantments = new JsonObject();

      for(Object2IntMap.Entry<class_6880<class_1887>> entry : stack.method_58657().method_57539()) {
         ((class_6880)entry.getKey()).method_40230().ifPresent((key) -> enchantments.addProperty(key.method_29177().toString(), entry.getIntValue()));
      }

      if (enchantments.size() > 0) {
         spec.add("enchantments", enchantments);
      }

      String extra = extraNbt(stack);
      if (!extra.isEmpty()) {
         spec.addProperty("nbt", extra);
      }

      return spec;
   }

   public static int readInt(JsonObject object, String key, int fallback) {
      JsonElement element = object.get(key);
      if (element != null && element.isJsonPrimitive()) {
         try {
            return element.getAsInt();
         } catch (NumberFormatException var5) {
            return fallback;
         }
      } else {
         return fallback;
      }
   }

   public static class_1799 stack(JsonObject spec) {
      JsonElement id = spec.get("id");
      if (id != null && id.isJsonPrimitive()) {
         class_2960 key = class_2960.method_12829(id.getAsString().trim());
         class_1792 item = key == null ? class_1802.field_8162 : (class_1792)class_7923.field_41178.method_63535(key);
         if (item == class_1802.field_8162) {
            return class_1799.field_8037;
         } else {
            class_1799 stack = new class_1799(item, Math.max(1, readInt(spec, "count", 1)));
            int damage = readInt(spec, "damage", 0);
            if (damage > 0 && stack.method_7963()) {
               stack.method_57379(class_9334.field_49629, Math.min(damage, stack.method_7936()));
            }

            JsonElement unbreakable = spec.get("unbreakable");
            if (unbreakable != null && unbreakable.isJsonPrimitive() && unbreakable.getAsBoolean()) {
               stack.method_57379(class_9334.field_49630, class_3902.field_17274);
            }

            JsonElement name = spec.get("name");
            if (name != null && name.isJsonPrimitive()) {
               class_2561 text = component(name.getAsString());
               if (text != null) {
                  stack.method_57379(class_9334.field_49631, text);
               }
            }

            JsonElement lore = spec.get("lore");
            if (lore != null && lore.isJsonArray() && !lore.getAsJsonArray().isEmpty()) {
               List<class_2561> lines = new ArrayList();

               for(JsonElement line : lore.getAsJsonArray()) {
                  if (line.isJsonPrimitive()) {
                     class_2561 text = component(line.getAsString());
                     lines.add(text == null ? class_2561.method_43473() : text);
                  }
               }

               stack.method_57379(class_9334.field_49632, new class_9290(lines));
            }

            JsonElement enchantments = spec.get("enchantments");
            class_7225.class_7874 registries = registries();
            if (enchantments != null && enchantments.isJsonObject() && registries != null) {
               class_7225.class_7226<class_1887> lookup = registries.method_46762(class_7924.field_41265);
               class_9304.class_9305 built = new class_9304.class_9305(class_9304.field_49385);
               boolean any = false;

               for(Map.Entry<String, JsonElement> entry : enchantments.getAsJsonObject().entrySet()) {
                  class_2960 enchantment = class_2960.method_12829((String)entry.getKey());
                  if (enchantment != null && ((JsonElement)entry.getValue()).isJsonPrimitive()) {
                     Optional<class_6880.class_6883<class_1887>> holder = lookup.method_46746(class_5321.method_29179(class_7924.field_41265, enchantment));
                     if (!holder.isEmpty()) {
                        int level;
                        try {
                           level = ((JsonElement)entry.getValue()).getAsInt();
                        } catch (NumberFormatException var21) {
                           level = 1;
                        }

                        built.method_57547((class_6880)holder.get(), Math.max(1, level));
                        any = true;
                     }
                  }
               }

               if (any) {
                  stack.method_57379(class_9334.field_49633, built.method_57549());
               }
            }

            JsonElement nbt = spec.get("nbt");
            if (nbt != null && nbt.isJsonPrimitive() && !nbt.getAsString().isBlank()) {
               try {
                  Optional var10000 = class_9326.field_49589.parse(nbtOps(), class_2522.method_67315(nbt.getAsString())).result();
                  Objects.requireNonNull(stack);
                  var10000.ifPresent(stack::method_57366);
               } catch (Exception var20) {
                  SMPEssentials.LOGGER.warn("Ignoring unreadable kit item data on {}", id.getAsString());
               }
            }

            return stack;
         }
      } else {
         return class_1799.field_8037;
      }
   }

   public static JsonObject toItems(List<class_1799> stacks) {
      JsonObject slots = new JsonObject();

      for(int slot = 0; slot < 41; ++slot) {
         class_1799 stack = (class_1799)stacks.get(swapArmor(slot));
         if (!stack.method_7960()) {
            slots.add(String.valueOf(slot), spec(stack));
         }
      }

      JsonObject items = new JsonObject();
      items.add("slots", slots);
      return items;
   }

   public static List<class_1799> fromItems(JsonObject items) {
      List<class_1799> stacks = new ArrayList();

      for(int i = 0; i < 41; ++i) {
         stacks.add(class_1799.field_8037);
      }

      JsonElement slots = items == null ? null : items.get("slots");
      if (slots != null && slots.isJsonObject()) {
         for(Map.Entry<String, JsonElement> entry : slots.getAsJsonObject().entrySet()) {
            int slot;
            try {
               slot = Integer.parseInt(((String)entry.getKey()).trim());
            } catch (NumberFormatException var7) {
               continue;
            }

            if (slot >= 0 && slot < 41 && ((JsonElement)entry.getValue()).isJsonObject()) {
               stacks.set(swapArmor(slot), stack(((JsonElement)entry.getValue()).getAsJsonObject()));
            }
         }

         return stacks;
      } else {
         return stacks;
      }
   }

   public static List<class_1799> decodeLegacy(JsonArray array) {
      List<class_1799> stacks = new ArrayList();
      class_6903<JsonElement> ops = class_6903.method_46632(JsonOps.INSTANCE, registries());

      for(int i = 0; i < 41; ++i) {
         JsonElement element = (JsonElement)(i < array.size() ? array.get(i) : JsonNull.INSTANCE);
         if (element != null && !element.isJsonNull()) {
            stacks.add((class_1799)class_1799.field_24671.parse(ops, element).result().orElse(class_1799.field_8037));
         } else {
            stacks.add(class_1799.field_8037);
         }
      }

      return stacks;
   }

   public static void migrateLegacy() {
      Path legacy = legacyFile();
      if (!Files.exists(legacy, new LinkOption[0])) {
         migrated = true;
      } else if (registries() != null) {
         migrated = true;

         try {
            JsonObject old = JsonParser.parseString(Files.readString(legacy)).getAsJsonObject();

            for(Map.Entry<String, JsonElement> entry : old.entrySet()) {
               if (((JsonElement)entry.getValue()).isJsonArray() && !KITS.containsKey(entry.getKey())) {
                  put((String)entry.getKey(), toItems(decodeLegacy(((JsonElement)entry.getValue()).getAsJsonArray())));
               }
            }

            Files.move(legacy, legacy.resolveSibling("smpessentials-kits.json.migrated"), StandardCopyOption.REPLACE_EXISTING);
         } catch (Exception exception) {
            SMPEssentials.LOGGER.warn("Could not move old kits into clientkits.json", exception);
         }

      }
   }

   public static class_1799 slot(class_746 player, int index) {
      if (index < 36) {
         return player.method_31548().method_5438(index);
      } else {
         return index < 40 ? player.method_6118(ARMOR[index - 36]) : player.method_6118(class_1304.field_6171);
      }
   }

   public static int menuSlot(int index) {
      if (index < 9) {
         return 36 + index;
      } else if (index < 36) {
         return index;
      } else {
         return index < 40 ? 5 + (index - 36) : 45;
      }
   }

   public static List<class_1799> capture(class_746 player) {
      List<class_1799> stacks = new ArrayList();

      for(int i = 0; i < 41; ++i) {
         stacks.add(slot(player, i).method_7972());
      }

      return stacks;
   }

   public static List<class_1799> stacks(String name) {
      ensureLoaded();
      JsonObject items = (JsonObject)KITS.get(name);
      return items == null ? null : fromItems(items);
   }

   public static String save(String name) {
      class_746 player = class_310.method_1551().field_1724;
      if (player == null) {
         return "You need to be in a world";
      } else {
         ensureLoaded();
         put(name, toItems(capture(player)));
         return "Saved kit " + name;
      }
   }

   public static String load(String name) {
      List<class_1799> stacks = stacks(name);
      return stacks == null ? "No kit named " + name : start(stacks, "Loaded kit " + name, "Switching to creative to load " + name);
   }

   public static String start(List<class_1799> stacks, String loaded, String switching) {
      class_310 minecraft = class_310.method_1551();
      class_746 player = minecraft.field_1724;
      if (player != null && minecraft.field_1761 != null) {
         if (!player.method_68878()) {
            restoreMode = minecraft.field_1761.method_2920();
            pendingItems = stacks;
            pendingTicks = 40;
            player.field_3944.method_45730("gamemode creative");
            return switching;
         } else {
            apply(stacks);
            return loaded;
         }
      } else {
         return "You need to be in a world";
      }
   }

   public static String loadTo(String name, String target, Collection<String> online) {
      class_746 player = class_310.method_1551().field_1724;
      if (player == null) {
         return "You need to be in a world";
      } else {
         List<class_1799> stacks = stacks(name);
         if (stacks == null) {
            return "No kit named " + name;
         } else {
            String found = null;

            for(String other : online) {
               if (other.equalsIgnoreCase(target)) {
                  found = other;
               }
            }

            if (found == null) {
               return "No online player named " + target;
            } else {
               player.field_3944.method_45730("clear " + found);

               for(int i = 0; i < 41; ++i) {
                  class_1799 stack = (class_1799)stacks.get(i);
                  if (!stack.method_7960()) {
                     player.field_3944.method_45730("item replace entity " + found + " " + slotName(i) + " with " + itemString(stack));
                  }
               }

               return "Loaded kit " + name + " onto " + found;
            }
         }
      }
   }

   public static String slotName(int index) {
      if (index < 9) {
         return "hotbar." + index;
      } else if (index < 36) {
         return "inventory." + (index - 9);
      } else if (index < 40) {
         class_1304 var10000 = ARMOR[index - 36];
         return "armor." + var10000.method_15434();
      } else {
         return "weapon.offhand";
      }
   }

   public static String itemString(class_1799 stack) {
      StringBuilder text = new StringBuilder(class_7923.field_41178.method_10221(stack.method_7909()).toString());
      class_2520 encoded = (class_2520)class_9326.field_49589.encodeStart(nbtOps(), stack.method_57380()).result().orElse((Object)null);
      if (encoded instanceof class_2487 components) {
         if (!components.method_33133()) {
            List<String> parts = new ArrayList();

            for(String key : components.method_10541()) {
               if (key.startsWith("!")) {
                  parts.add(key);
               } else {
                  parts.add(key + "=" + String.valueOf(components.method_10580(key)));
               }
            }

            text.append('[').append(String.join(",", parts)).append(']');
         }
      }

      return text.append(' ').append(stack.method_7947()).toString();
   }

   public static void apply(List<class_1799> stacks) {
      class_746 player = class_310.method_1551().field_1724;
      if (player != null) {
         for(int i = 0; i < 41; ++i) {
            class_1799 stack = (class_1799)stacks.get(i);
            int index = menuSlot(i);
            player.field_7498.method_7611(index).method_7673(stack.method_7972());
            player.field_3944.method_52787(new class_2873(index, stack));
         }

      }
   }

   public static void tick(class_310 minecraft) {
      class_746 player = minecraft.field_1724;
      if (restoreTicks > 0 && --restoreTicks == 0) {
         if (player != null && restoreMode != null && restoreMode != class_1934.field_9220) {
            player.field_3944.method_45730("gamemode " + restoreMode.method_8381());
         }

         restoreMode = null;
      }

      if (pendingItems != null) {
         if (player != null && --pendingTicks > 0) {
            if (player.method_68878()) {
               List<class_1799> stacks = pendingItems;
               pendingItems = null;
               apply(stacks);
               restoreTicks = 10;
            }
         } else {
            pendingItems = null;
         }
      }
   }

   public static String delete(String name) {
      ensureLoaded();
      return !remove(name) ? "No kit named " + name : "Deleted kit " + name;
   }

   public static byte[] deflate(byte[] input) {
      Deflater deflater = new Deflater(9);

      byte[] var4;
      try {
         deflater.setInput(input);
         deflater.finish();
         ByteArrayOutputStream out = new ByteArrayOutputStream();
         byte[] buffer = new byte[1024];

         while(!deflater.finished()) {
            out.write(buffer, 0, deflater.deflate(buffer));
         }

         var4 = out.toByteArray();
      } finally {
         deflater.end();
      }

      return var4;
   }

   public static byte[] inflate(byte[] input) throws Exception {
      Inflater inflater = new Inflater();

      byte[] var8;
      try {
         inflater.setInput(input);
         ByteArrayOutputStream out = new ByteArrayOutputStream();
         byte[] buffer = new byte[1024];

         while(!inflater.finished()) {
            int read = inflater.inflate(buffer);
            if (read == 0 && (inflater.needsInput() || inflater.needsDictionary())) {
               throw new IllegalStateException("Truncated kit code");
            }

            out.write(buffer, 0, read);
            if (out.size() > 1048576) {
               throw new IllegalStateException("Kit code is too large");
            }
         }

         var8 = out.toByteArray();
      } finally {
         inflater.end();
      }

      return var8;
   }

   public static String copy(String name) {
      ensureLoaded();
      JsonObject items = (JsonObject)KITS.get(name);
      if (items == null) {
         return "No kit named " + name;
      } else {
         JsonObject code = new JsonObject();
         code.addProperty("v", 1);
         code.addProperty("kind", "inventory");
         code.addProperty("name", name);
         code.add("items", items);
         Base64.Encoder var10000 = Base64.getEncoder();
         String var10001 = code.toString();
         String encoded = "clientkits:" + var10000.encodeToString(deflate(var10001.getBytes(StandardCharsets.UTF_8)));
         class_310.method_1551().field_1774.method_1455(encoded);
         return "Copied kit " + name + " to your clipboard";
      }
   }

   public static JsonObject readCode(String text) {
      int start = text.indexOf("clientkits:");
      if (start < 0) {
         return null;
      } else {
         StringBuilder payload = new StringBuilder();

         for(int i = start + "clientkits:".length(); i < text.length(); ++i) {
            char c = text.charAt(i);
            boolean base64 = c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z' || c >= '0' && c <= '9' || c == '+' || c == '/' || c == '=';
            if (base64) {
               payload.append(c);
            } else if (!Character.isWhitespace(c)) {
               break;
            }
         }

         try {
            return JsonParser.parseString(new String(inflate(Base64.getDecoder().decode(payload.toString())), StandardCharsets.UTF_8)).getAsJsonObject();
         } catch (Exception var6) {
            return null;
         }
      }
   }

   public static String paste() {
      ensureLoaded();
      String text = class_310.method_1551().field_1774.method_1460().trim();
      JsonObject code = readCode(text);
      String name;
      JsonObject items;
      if (code != null) {
         JsonElement kind = code.get("kind");
         if (kind != null && kind.isJsonPrimitive() && kind.getAsString().equals("ender")) {
            return "That's an ender chest kit, paste it with Client Kits";
         }

         JsonElement codeItems = code.get("items");
         if (codeItems == null || !codeItems.isJsonObject()) {
            return "Your clipboard does not contain a kit code";
         }

         JsonElement codeName = code.get("name");
         name = codeName != null && codeName.isJsonPrimitive() ? codeName.getAsString() : "";
         items = codeItems.getAsJsonObject();
      } else {
         try {
            JsonObject old = JsonParser.parseString(new String(Base64.getDecoder().decode(text), StandardCharsets.UTF_8)).getAsJsonObject();
            name = old.get("name").getAsString();
            items = toItems(decodeLegacy(old.getAsJsonArray("items")));
         } catch (Exception var7) {
            return "Your clipboard does not contain a kit code";
         }
      }

      String unique = uniqueName(name);
      put(unique, items);
      return "Added kit " + unique;
   }

   public static List<String> names() {
      ensureLoaded();
      return new ArrayList(KITS.keySet());
   }

   static {
      ARMOR = new class_1304[]{class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166};
      GSON = (new GsonBuilder()).setPrettyPrinting().disableHtmlEscaping().create();
      KITS = new LinkedHashMap();
   }
}
