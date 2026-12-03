package pl.smpessentials.module.hud;

import com.google.common.collect.Ordering;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.class_1109;
import net.minecraft.class_1291;
import net.minecraft.class_1293;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3532;
import net.minecraft.class_746;
import pl.smpessentials.gui.Draw;
import pl.smpessentials.module.HudModule;
import pl.smpessentials.module.Setting;

public class EffectsHud extends HudModule {
   public final Setting.BoolSetting timers = this.bool("timers", "Show Timers", true);
   public final Setting.BoolSetting amplifier = this.bool("amplifier", "Show Amplifier", true);
   public final Setting.ColorSetting textColor = this.color("text_color", "Timer Color", -1);
   public final Setting.BoolSetting flash = this.bool("flash", "Flash Red Before Expiring", true);
   public final Setting.NumberSetting flashBelow = this.number("flash_below", "Flash Below", (double)1.0F, (double)60.0F, (double)1.0F, (double)5.0F, "s");
   public final Setting.BoolSetting sound = this.bool("sound", "Sound When Expired", false);
   public final Setting.ModeSetting soundType = this.mode("sound_type", "Sound", 0, new String[]{"Pling", "Bell", "Orb", "Bass", "Anvil"});
   public final Setting.ModeSetting which = this.mode("which", "Warn For", 0, new String[]{"All Effects", "Beneficial", "Harmful", "Custom List"});
   public final Setting.TextSetting custom = this.text("custom", "Custom Effects", "strength,speed,fire_resistance", "effect ids, comma separated");
   public final Map<String, Integer> last = new HashMap();
   public int beneficial;
   public int harmful;
   public final Set<String> watchedLast = new HashSet();

   public EffectsHud() {
      super("effect_timers", "Potion Effects", "Timers on effect icons, movable and resizable", false, 0, 0);
   }

   public boolean watched(class_1293 effect) {
      boolean good = ((class_1291)effect.method_5579().comp_349()).method_5573();
      boolean var10000;
      switch (this.which.index) {
         case 1:
            var10000 = good;
            break;
         case 2:
            var10000 = !good;
            break;
         case 3:
            String id = (String)effect.method_5579().method_40230().map((key) -> key.method_29177().method_12832()).orElse("");
            boolean found = false;

            for(String entry : this.custom.value.split(",")) {
               String name = entry.trim().toLowerCase(Locale.ROOT).replace("minecraft:", "").replace(' ', '_');
               if (!name.isEmpty() && name.equals(id)) {
                  found = true;
               }
            }

            var10000 = found;
            break;
         default:
            var10000 = true;
      }

      return var10000;
   }

   public void expireSounds(class_746 player) {
      Map<String, Integer> now = new HashMap();
      Set<String> watchedNow = new HashSet();

      for(class_1293 effect : player.method_6026()) {
         String id = (String)effect.method_5579().method_40230().map((key) -> key.method_29177().toString()).orElse("?");
         now.put(id, effect.method_48559() ? -1 : effect.method_5584());
         if (this.watched(effect)) {
            watchedNow.add(id);
         }
      }

      if (this.sound.value) {
         for(Map.Entry<String, Integer> entry : this.last.entrySet()) {
            int previous = (Integer)entry.getValue();
            if (!now.containsKey(entry.getKey()) && previous >= 0 && previous <= 40 && this.watchedLast.contains(entry.getKey())) {
               class_310.method_1551().method_1483().method_4873(class_1109.method_4757(this.expireSound(), 1.0F, 1.0F));
               break;
            }
         }
      }

      this.last.clear();
      this.last.putAll(now);
      this.watchedLast.clear();
      this.watchedLast.addAll(watchedNow);
   }

   public class_3414 expireSound() {
      class_3414 var10000;
      switch (this.soundType.index) {
         case 1 -> var10000 = (class_3414)class_3417.field_14793.comp_349();
         case 2 -> var10000 = class_3417.field_14627;
         case 3 -> var10000 = (class_3414)class_3417.field_14624.comp_349();
         case 4 -> var10000 = class_3417.field_14833;
         default -> var10000 = (class_3414)class_3417.field_14622.comp_349();
      }

      return var10000;
   }

   public void tick(class_310 minecraft) {
      this.beneficial = 0;
      this.harmful = 0;
      class_746 player = minecraft.field_1724;
      if (player != null) {
         this.expireSounds(player);

         for(class_1293 effect : player.method_6026()) {
            if (effect.method_5592()) {
               if (((class_1291)effect.method_5579().comp_349()).method_5573()) {
                  ++this.beneficial;
               } else {
                  ++this.harmful;
               }
            }
         }

      }
   }

   public boolean visible() {
      return false;
   }

   public int columns(boolean editing) {
      int count = Math.max(this.beneficial, this.harmful);
      return editing && count == 0 ? 3 : Math.max(1, count);
   }

   public int width(boolean editing) {
      return this.columns(editing) * 25 - 1;
   }

   public int height(boolean editing) {
      return this.harmful <= 0 && (!editing || this.beneficial != 0) ? 24 : 50;
   }

   public int defaultLeft(int screenWidth, int scaledWidth) {
      return screenWidth - 1 - scaledWidth;
   }

   public int defaultTop(int screenHeight, int scaledHeight) {
      return 1;
   }

   public boolean moved() {
      return this.enabled && (this.x >= (double)0.0F || this.y >= (double)0.0F || this.scale != (double)1.0F);
   }

   public void begin(class_332 graphics) {
      if (this.moved()) {
         int width = this.width(false);
         Draw.push(graphics);
         Draw.translate(graphics, (float)this.left(graphics.method_51421(), false), (float)this.top(graphics.method_51443(), false));
         Draw.scale(graphics, (float)this.scale, (float)this.scale);
         Draw.translate(graphics, (float)(-(graphics.method_51421() - 1 - width)), -1.0F);
      }
   }

   public void end(class_332 graphics) {
      if (this.enabled) {
         if (this.timers.value || this.amplifier.value) {
            this.overlay(graphics);
         }

         if (this.moved()) {
            Draw.pop(graphics);
         }

      }
   }

   public void overlay(class_332 graphics) {
      class_310 minecraft = class_310.method_1551();
      class_746 player = minecraft.field_1724;
      if (player != null) {
         Collection<class_1293> active = player.method_6026();
         if (!active.isEmpty()) {
            class_327 font = minecraft.field_1772;
            List<class_1293> sorted = Ordering.natural().reverse().sortedCopy(active);
            int good = 0;
            int bad = 0;

            for(class_1293 effect : sorted) {
               if (effect.method_5592()) {
                  int x = graphics.method_51421();
                  int y = minecraft.method_1530() ? 16 : 1;
                  if (((class_1291)effect.method_5579().comp_349()).method_5573()) {
                     ++good;
                     x -= 25 * good;
                  } else {
                     ++bad;
                     x -= 25 * bad;
                     y += 26;
                  }

                  if (this.flash.value && !effect.method_48559() && (double)effect.method_5584() <= this.flashBelow.value * (double)20.0F && this.watched(effect)) {
                     float pulse = 0.5F + 0.5F * class_3532.method_15374((double)((float)(System.currentTimeMillis() % 600L) / 600.0F * ((float)Math.PI * 2F)));
                     graphics.method_25294(x, y, x + 24, y + 24, (int)(40.0F + 110.0F * pulse) << 24 | 16719904);
                  }

                  if (this.timers.value) {
                     String time = duration(effect);
                     Draw.text(graphics, font, time, x + 13 - font.method_1727(time) / 2, y + 14, this.textColor.argb(), true);
                  }

                  if (this.amplifier.value && effect.method_5578() > 0) {
                     String level = Integer.toString(effect.method_5578() + 1);
                     Draw.text(graphics, font, level, x + 22 - font.method_1727(level), y + 3, this.textColor.argb(), true);
                  }
               }
            }

         }
      }
   }

   public static String duration(class_1293 effect) {
      if (effect.method_48559()) {
         return "∞";
      } else {
         int seconds = effect.method_5584() / 20;
         if (seconds > 3600) {
            return seconds / 3600 + "h";
         } else {
            return seconds > 60 ? seconds / 60 + "m" : Integer.toString(seconds);
         }
      }
   }

   public void render(class_332 graphics, boolean editing) {
      if (editing) {
         class_327 font = class_310.method_1551().field_1772;
         int columns = this.columns(true);

         for(int i = 0; i < columns; ++i) {
            int x = i * 25;
            graphics.method_25294(x, 0, x + 24, 24, -1874837440);
            Draw.text(graphics, font, (String)"30", x + 13 - font.method_1727("30") / 2, 14, this.textColor.argb(), true);
         }

         if (this.height(true) > 24) {
            graphics.method_25294(this.width(true) - 24, 26, this.width(true), 50, -1872744400);
            Draw.text(graphics, font, (String)"8", this.width(true) - 12 - font.method_1727("8") / 2, 40, this.textColor.argb(), true);
         }

      }
   }
}
