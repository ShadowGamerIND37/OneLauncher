package pl.smpessentials.feature;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import net.minecraft.class_11719;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_5250;
import pl.smpessentials.module.Modules;

public class TierTagger {
   public static final List<TierList> LISTS = List.of(new TierList("MCTiers", "https://mctiers.net/api/v2/profile/"), new TierList("SubTiers", "https://subtiers.net/api/v2/profile/"), new TierList("PvPTiers", "https://pvptiers.com/api/profile/"), new TierList("MCPvP", "https://api.mcpvp.jp/api/v2/profile/"), new TierList("SwiftPvP", "https://api.swiftpvp.net/v2/profile/"), new TierList("PvPHQ", "https://pvphq.com/api/ranked/"));
   public static final List<Mode> MODES = List.of(new Mode("vanilla", "Vanilla", '\ue000', 16733695), new Mode("crystal", "Crystal", '\ue001', 16733695), new Mode("sword", "Sword", '\ue002', 10812912), new Mode("axe", "Axe", '\ue003', 5635925), new Mode("mace", "Mace", '\ue004', 11184810), new Mode("pot", "Pot", '\ue005', 16711680), new Mode("nethop", "Neth Pot", '\ue006', 8211008), new Mode("neth_pot", "Neth Pot", '\ue006', 8211008), new Mode("smp", "SMP", '\ue007', 15518533), new Mode("uhc", "UHC", '\ue008', 16733525), new Mode("bed", "Bed", '\ue009', 16711680), new Mode("bow", "Bow", '\ue00a', 6700304), new Mode("creeper", "Creeper", '\ue00b', 5635925), new Mode("debuff", "Debuff", '\ue00c', 5592405), new Mode("dia_crystal", "Dia Crystal", '\ue00d', 5636095), new Mode("dia_smp", "Dia SMP", '\ue00e', 9201291), new Mode("diasmp", "Dia SMP", '\ue00e', 9201291), new Mode("elytra", "Elytra", '\ue00f', 9276849), new Mode("manhunt", "Manhunt", '\ue010', 16733525), new Mode("minecart", "Minecart", '\ue011', 11184810), new Mode("og_vanilla", "OG Vanilla", '\ue012', 16755200), new Mode("speed", "Speed", '\ue013', 4434385), new Mode("trident", "Trident", '\ue014', 5741452), new Mode("diamond_pot", "Pot", '\ue005', 16711680), new Mode("netherite_pot", "Neth Pot", '\ue006', 8211008), new Mode("netherite_op", "Neth Pot", '\ue006', 8211008), new Mode("netherite_smp", "SMP", '\ue007', 15518533), new Mode("diamond_smp", "Dia SMP", '\ue00e', 9201291), new Mode("cart", "Minecart", '\ue011', 11184810), new Mode("minecarts", "Minecart", '\ue011', 11184810), new Mode("spear_mace", "Spear Mace", '\ue004', 11184810), new Mode("spear", "Spear Mace", '\ue004', 11184810));
   public static final Map<String, Integer> TIER_COLORS = Map.ofEntries(Map.entry("HT1", 15252026), Map.entry("MT1", 14527287), Map.entry("LT1", 14005077), Map.entry("HT2", 12899303), Map.entry("MT2", 11713996), Map.entry("LT2", 10528690), Map.entry("HT3", 16293722), Map.entry("MT3", 14650702), Map.entry("LT3", 13007682), Map.entry("HT4", 8483994), Map.entry("MT4", 7563402), Map.entry("LT4", 6642553), Map.entry("HT5", 9405096), Map.entry("MT5", 8023953), Map.entry("LT5", 6642553));
   public static final int RETIRED_COLOR = 10671871;
   public static final class_11719 ICONS = new class_11719.class_11721(class_2960.method_60655("smpessentials", "tiers"));
   public static final HttpClient CLIENT = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5L)).executor(Executors.newFixedThreadPool(2, (runnable) -> {
      Thread thread = new Thread(runnable, "smpessentials-tiers");
      thread.setDaemon(true);
      return thread;
   })).build();
   public static final Semaphore LIMIT = new Semaphore(4);
   public static final Map<String, Map<UUID, Entry>> CACHE = new ConcurrentHashMap();
   public static final long FRESH_MS = 1800000L;
   public static final long RETRY_MS = 60000L;

   public static String[] listNames() {
      String[] names = new String[LISTS.size()];

      for(int i = 0; i < names.length; ++i) {
         names[i] = ((TierList)LISTS.get(i)).name();
      }

      return names;
   }

   public static String[] modeNames() {
      List<String> names = new ArrayList();
      names.add("Highest");

      for(Mode mode : MODES) {
         if (!names.contains(mode.title())) {
            names.add(mode.title());
         }
      }

      return (String[])names.toArray((x$0) -> new String[x$0]);
   }

   public static Mode mode(String id) {
      for(Mode mode : MODES) {
         if (mode.id().equalsIgnoreCase(id)) {
            return mode;
         }
      }

      return new Mode(id, id, '•', 16777215);
   }

   public static TierList selectedList() {
      return (TierList)LISTS.get(Math.min(Modules.TIER_LIST.index, LISTS.size() - 1));
   }

   public static Profile profile(TierList list, UUID uuid) {
      if (uuid != null && uuid.version() == 4) {
         Map<UUID, Entry> map = (Map)CACHE.computeIfAbsent(list.name(), (key) -> new ConcurrentHashMap());
         Entry entry = (Entry)map.computeIfAbsent(uuid, (key) -> new Entry());
         long age = System.currentTimeMillis() - entry.time;
         boolean stale = entry.time == 0L || entry.profile != null && age > 1800000L || entry.profile == null && age > 60000L;
         if (stale && !entry.loading) {
            fetch(list, uuid, entry);
         }

         return entry.profile;
      } else {
         return null;
      }
   }

   public static CompletableFuture<Profile> fetch(TierList list, UUID uuid, Entry entry) {
      if (!LIMIT.tryAcquire()) {
         return CompletableFuture.completedFuture(entry.profile);
      } else {
         entry.loading = true;
         String var10000 = list.profileUrl();
         HttpRequest request = HttpRequest.newBuilder(URI.create(var10000 + String.valueOf(uuid))).timeout(Duration.ofSeconds(6L)).header("User-Agent", "SMPEssentials").GET().build();
         return CLIENT.sendAsync(request, BodyHandlers.ofString()).thenApply((response) -> response.statusCode() == 200 ? (list.name().equals("PvPHQ") ? parseHq((String)response.body()) : parse((String)response.body())) : null).exceptionally((error) -> null).whenComplete((profile, error) -> {
            entry.profile = profile;
            entry.time = System.currentTimeMillis();
            entry.loading = false;
            LIMIT.release();
         });
      }
   }

   public static Profile parse(String json) {
      try {
         JsonElement root = JsonParser.parseString(json);
         if (!root.isJsonObject()) {
            return null;
         } else {
            JsonObject object = root.getAsJsonObject();
            if (object.has("rankings") && object.get("rankings").isJsonObject()) {
               Map<String, Ranking> rankings = new LinkedHashMap();

               for(Map.Entry<String, JsonElement> entry : object.getAsJsonObject("rankings").entrySet()) {
                  if (((JsonElement)entry.getValue()).isJsonObject()) {
                     JsonObject ranking = ((JsonElement)entry.getValue()).getAsJsonObject();
                     rankings.put((String)entry.getKey(), new Ranking(integer(ranking, "tier", 0), integer(ranking, "pos", 1), ranking.has("peak_tier") && !ranking.get("peak_tier").isJsonNull() ? ranking.get("peak_tier").getAsInt() : null, ranking.has("peak_pos") && !ranking.get("peak_pos").isJsonNull() ? ranking.get("peak_pos").getAsInt() : null, ranking.has("retired") && !ranking.get("retired").isJsonNull() && ranking.get("retired").getAsBoolean()));
                  }
               }

               String name = object.has("name") && !object.get("name").isJsonNull() ? object.get("name").getAsString() : "";
               String region = object.has("region") && !object.get("region").isJsonNull() ? object.get("region").getAsString() : "Unknown";
               return new Profile(name, region, integer(object, "points", 0), integer(object, "overall", 0), rankings);
            } else {
               return null;
            }
         }
      } catch (RuntimeException var7) {
         return null;
      }
   }

   public static Profile parseHq(String json) {
      try {
         JsonElement root = JsonParser.parseString(json);
         if (!root.isJsonObject()) {
            return null;
         } else {
            JsonObject object = root.getAsJsonObject();
            if (object.has("data") && object.get("data").isJsonObject()) {
               Map<String, Ranking> rankings = new LinkedHashMap();
               Map<String, Integer> games = new LinkedHashMap();

               for(Map.Entry<String, JsonElement> entry : object.getAsJsonObject("data").entrySet()) {
                  if (((JsonElement)entry.getValue()).isJsonObject()) {
                     JsonObject ladder = ((JsonElement)entry.getValue()).getAsJsonObject();
                     if (ladder.has("grantedTier") && !ladder.get("grantedTier").isJsonNull()) {
                        String tier = ladder.get("grantedTier").getAsString().trim().toUpperCase();
                        if (tier.matches("[HML]T[1-5]")) {
                           String key = ((String)entry.getKey()).toLowerCase();
                           int played = integer(ladder, "gamesPlayed", 0);
                           if (!games.containsKey(key) || (Integer)games.get(key) < played) {
                              games.put(key, played);
                              int pos = tier.charAt(0) == 'H' ? 0 : (tier.charAt(0) == 'M' ? 2 : 1);
                              rankings.put(key, new Ranking(tier.charAt(2) - 48, pos, (Integer)null, (Integer)null, false));
                           }
                        }
                     }
                  }
               }

               int global = integer(object, "globalPosition", -1);
               String rank = object.has("rank") && !object.get("rank").isJsonNull() ? object.get("rank").getAsString() : "";
               return new Profile("", rank, 0, global < 0 ? 0 : global + 1, rankings);
            } else {
               return null;
            }
         }
      } catch (RuntimeException var12) {
         return null;
      }
   }

   public static int integer(JsonObject object, String key, int fallback) {
      return object.has(key) && !object.get(key).isJsonNull() ? object.get(key).getAsInt() : fallback;
   }

   public static Map.Entry<String, Ranking> pick(Profile profile) {
      if (profile != null && !profile.rankings().isEmpty()) {
         Map.Entry<String, Ranking> highest = null;

         for(Map.Entry<String, Ranking> entry : profile.rankings().entrySet()) {
            if ((Modules.TIER_RETIRED.value || !((Ranking)entry.getValue()).retired()) && (highest == null || ((Ranking)entry.getValue()).comparable() < ((Ranking)highest.getValue()).comparable())) {
               highest = entry;
            }
         }

         int highestMode = Modules.TIER_HIGHEST.index;
         if (Modules.TIER_MODE.index == 0) {
            return highest;
         } else {
            String wanted = Modules.TIER_MODE.current();
            Map.Entry<String, Ranking> selected = null;

            for(Map.Entry<String, Ranking> entry : profile.rankings().entrySet()) {
               if (mode((String)entry.getKey()).title().equalsIgnoreCase(wanted) && (Modules.TIER_RETIRED.value || !((Ranking)entry.getValue()).retired())) {
                  selected = entry;
               }
            }

            if (selected == null) {
               return highestMode == 0 ? null : highest;
            } else {
               return highestMode == 2 && highest != null ? highest : selected;
            }
         }
      } else {
         return null;
      }
   }

   public static class_5250 tierText(Ranking ranking) {
      boolean retired = ranking.retired() && ranking.peakTier() != null && ranking.peakPos() != null;
      int tier = retired ? ranking.peakTier() : ranking.tier();
      int pos = retired ? ranking.peakPos() : ranking.pos();
      String text = (retired ? "R" : "") + (pos == 0 ? "H" : (pos == 2 ? "M" : "L")) + "T" + tier;
      int color = retired ? 10671871 : (Integer)TIER_COLORS.getOrDefault(text, 13882323);
      return class_2561.method_43470(text).method_27694((style) -> style.method_36139(color));
   }

   public static class_5250 icon(String modeId) {
      Mode mode = mode(modeId);
      return mode.icon() == 8226 ? class_2561.method_43470("•").method_27692(class_124.field_1068) : class_2561.method_43470(String.valueOf(mode.icon())).method_27694((style) -> style.method_27704(ICONS).method_36139(16777215));
   }

   public static class_2561 prepend(UUID uuid, class_2561 original) {
      if (!Modules.TIER_TAGGER.enabled) {
         return original;
      } else {
         Map.Entry<String, Ranking> entry = pick(profile(selectedList(), uuid));
         if (entry == null) {
            return original;
         } else {
            class_5250 result = class_2561.method_43473();
            if (Modules.TIER_ICONS.value) {
               result.method_10852(icon((String)entry.getKey())).method_27693(" ");
            }

            result.method_10852(tierText((Ranking)entry.getValue()));
            result.method_10852(class_2561.method_43470(" | ").method_27692(class_124.field_1080));
            return result.method_10852(original);
         }
      }
   }

   public static record TierList(String name, String profileUrl) {
   }

   public static record Mode(String id, String title, char icon, int color) {
   }

   public static record Ranking(int tier, int pos, Integer peakTier, Integer peakPos, boolean retired) {
      public int comparable() {
         return this.tier * 3 + (this.pos == 0 ? 0 : (this.pos == 2 ? 1 : 2));
      }
   }

   public static record Profile(String name, String region, int points, int overall, Map<String, Ranking> rankings) {
   }

   public static class Entry {
      public volatile Profile profile;
      public volatile long time;
      public volatile boolean loading;
   }
}
