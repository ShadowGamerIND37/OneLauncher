package pl.smpessentials.gui;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_437;
import net.minecraft.class_5250;
import pl.smpessentials.feature.TierTagger;

public class TierProfileScreen extends class_437 {
   public final String query;
   public volatile UUID uuid;
   public volatile String status = "Looking up player...";
   public final Map<String, TierTagger.Profile> profiles = new ConcurrentHashMap();
   public final Map<String, String> states = new ConcurrentHashMap();
   public double scroll;

   public TierProfileScreen(String query) {
      super(class_2561.method_43470("Tiers: " + query));
      this.query = query;
      this.resolve();
   }

   public void resolve() {
      HttpRequest request = HttpRequest.newBuilder(URI.create("https://api.mojang.com/users/profiles/minecraft/" + this.query)).timeout(Duration.ofSeconds(6L)).GET().build();
      TierTagger.CLIENT.sendAsync(request, BodyHandlers.ofString()).thenAccept((response) -> {
         if (response.statusCode() != 200) {
            this.status = "No Minecraft account named " + this.query;
         } else {
            JsonObject object = JsonParser.parseString((String)response.body()).getAsJsonObject();
            String id = object.get("id").getAsString();
            this.uuid = UUID.fromString(id.replaceFirst("(\\w{8})(\\w{4})(\\w{4})(\\w{4})(\\w{12})", "$1-$2-$3-$4-$5"));
            this.status = "";

            for(TierTagger.TierList list : TierTagger.LISTS) {
               this.states.put(list.name(), "Loading...");
               TierTagger.Entry entry = new TierTagger.Entry();
               TierTagger.fetch(list, this.uuid, entry).thenAccept((profile) -> {
                  if (profile == null) {
                     this.states.put(list.name(), "Not ranked");
                  } else {
                     this.profiles.put(list.name(), profile);
                     this.states.remove(list.name());
                  }

               });
            }

         }
      }).exceptionally((error) -> {
         this.status = "Could not reach the Mojang API";
         return null;
      });
   }

   public boolean method_25421() {
      return false;
   }

   public void method_25420(class_332 graphics, int mouseX, int mouseY, float partialTick) {
      graphics.method_25294(0, 0, this.field_22789, this.field_22790, -1342177280);
   }

   public void method_25394(class_332 graphics, int mouseX, int mouseY, float partialTick) {
      int panelWidth = Math.min(360, this.field_22789 - 20);
      int x = (this.field_22789 - panelWidth) / 2;
      int y = 12;
      Theme.panel(graphics, x, y, panelWidth, this.field_22790 - 24, -267250407, -13880515);
      Draw.text(graphics, this.field_22793, this.query, x + 8, y + 8, -854793, false);
      if (!this.status.isEmpty()) {
         Draw.text(graphics, this.field_22793, this.status, x + 8, y + 24, -7497819, false);
      } else {
         int line = y + 24 - (int)this.scroll;
         graphics.method_44379(x + 1, y + 20, x + panelWidth - 1, this.field_22790 - 13);

         for(TierTagger.TierList list : TierTagger.LISTS) {
            Draw.text(graphics, this.field_22793, list.name(), x + 8, line, -11559425, false);
            TierTagger.Profile profile = (TierTagger.Profile)this.profiles.get(list.name());
            if (profile == null) {
               Draw.text(graphics, this.field_22793, (String)this.states.getOrDefault(list.name(), "Not ranked"), x + 80, line, -7497819, false);
               line += 14;
            } else {
               List<String> parts = new ArrayList();
               if (!profile.region().isEmpty()) {
                  parts.add(profile.region());
               }

               if (profile.points() > 0) {
                  parts.add(profile.points() + " pts");
               }

               if (profile.overall() > 0) {
                  parts.add("#" + profile.overall());
               }

               String summary = String.join("  •  ", parts);
               Draw.text(graphics, this.field_22793, summary, x + 80, line, -7497819, false);
               line += 12;
               List<Map.Entry<String, TierTagger.Ranking>> rankings = new ArrayList(profile.rankings().entrySet());
               rankings.sort((a, b) -> Integer.compare(((TierTagger.Ranking)a.getValue()).comparable(), ((TierTagger.Ranking)b.getValue()).comparable()));
               int column = 0;

               for(Map.Entry<String, TierTagger.Ranking> entry : rankings) {
                  class_5250 text = class_2561.method_43473().method_10852(TierTagger.icon((String)entry.getKey())).method_27693(" ").method_27693(TierTagger.mode((String)entry.getKey()).title() + " ").method_10852(TierTagger.tierText((TierTagger.Ranking)entry.getValue()));
                  Draw.text(graphics, this.field_22793, (class_2561)text, x + 16 + column * ((panelWidth - 24) / 2), line, -1, true);
                  ++column;
                  if (column == 2) {
                     column = 0;
                     line += 11;
                  }
               }

               if (column != 0) {
                  line += 11;
               }

               line += 6;
            }
         }

         graphics.method_44380();
      }
   }

   public boolean method_25401(double mouseX, double mouseY, double scrollX, double scrollY) {
      this.scroll = Math.max((double)0.0F, this.scroll - scrollY * (double)12.0F);
      return true;
   }
}
