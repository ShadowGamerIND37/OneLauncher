package pl.smpessentials.module;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.awt.Color;
import java.util.Locale;
import java.util.function.Supplier;
import net.minecraft.class_304;

public class Setting {
   public final String id;
   public final String name;

   public Setting(String id, String name) {
      this.id = id;
      this.name = name;
   }

   public JsonElement save() {
      return null;
   }

   public void load(JsonElement element) {
   }

   public void reset() {
   }

   public static class BoolSetting extends Setting {
      public final boolean defaultValue;
      public boolean value;

      public BoolSetting(String id, String name, boolean defaultValue) {
         super(id, name);
         this.defaultValue = defaultValue;
         this.value = defaultValue;
      }

      public JsonElement save() {
         return new JsonPrimitive(this.value);
      }

      public void load(JsonElement element) {
         if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isBoolean()) {
            this.value = element.getAsBoolean();
         }

      }

      public void reset() {
         this.value = this.defaultValue;
      }
   }

   public static class NumberSetting extends Setting {
      public final double min;
      public final double max;
      public final double step;
      public final double defaultValue;
      public final String suffix;
      public double value;

      public NumberSetting(String id, String name, double min, double max, double step, double defaultValue, String suffix) {
         super(id, name);
         this.min = min;
         this.max = max;
         this.step = step;
         this.defaultValue = defaultValue;
         this.suffix = suffix;
         this.value = defaultValue;
      }

      public void set(double newValue) {
         double snapped = this.step > (double)0.0F ? (double)Math.round((newValue - this.min) / this.step) * this.step + this.min : newValue;
         this.value = Math.max(this.min, Math.min(this.max, snapped));
      }

      public double progress() {
         return this.max > this.min ? (this.value - this.min) / (this.max - this.min) : (double)0.0F;
      }

      public String display() {
         boolean whole = Math.abs(this.value - Math.rint(this.value)) < 1.0E-6;
         String number = whole ? Integer.toString((int)Math.rint(this.value)) : String.format(Locale.ROOT, this.step < 0.1 ? "%.2f" : "%.1f", this.value);
         return number + this.suffix;
      }

      public JsonElement save() {
         return new JsonPrimitive(this.value);
      }

      public void load(JsonElement element) {
         if (element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber()) {
            this.set(element.getAsDouble());
         }

      }

      public void reset() {
         this.value = this.defaultValue;
      }
   }

   public static class ColorSetting extends Setting {
      public final int defaultValue;
      public float hue;
      public float saturation;
      public float brightness;
      public float alpha;
      public boolean expanded;

      public ColorSetting(String id, String name, int defaultValue) {
         super(id, name);
         this.defaultValue = defaultValue;
         this.set(defaultValue);
      }

      public void set(int argb) {
         float[] hsb = Color.RGBtoHSB(argb >> 16 & 255, argb >> 8 & 255, argb & 255, (float[])null);
         this.hue = hsb[0];
         this.saturation = hsb[1];
         this.brightness = hsb[2];
         this.alpha = (float)(argb >>> 24 & 255) / 255.0F;
      }

      public int argb() {
         int rgb = Color.HSBtoRGB(this.hue, this.saturation, this.brightness) & 16777215;
         return Math.round(this.alpha * 255.0F) << 24 | rgb;
      }

      public JsonElement save() {
         return new JsonPrimitive(String.format(Locale.ROOT, "#%08X", this.argb()));
      }

      public void load(JsonElement element) {
         if (element != null && element.isJsonPrimitive()) {
            String text = element.getAsString().replace("#", "");

            try {
               this.set((int)Long.parseLong(text, 16));
            } catch (NumberFormatException var4) {
            }

         }
      }

      public void reset() {
         this.set(this.defaultValue);
      }
   }

   public static class TextSetting extends Setting {
      public final String defaultValue;
      public final String hint;
      public String value;

      public TextSetting(String id, String name, String defaultValue, String hint) {
         super(id, name);
         this.defaultValue = defaultValue;
         this.hint = hint;
         this.value = defaultValue;
      }

      public JsonElement save() {
         return new JsonPrimitive(this.value);
      }

      public void load(JsonElement element) {
         if (element != null && element.isJsonPrimitive()) {
            this.value = element.getAsString();
         }

      }

      public void reset() {
         this.value = this.defaultValue;
      }
   }

   public static class KeySetting extends Setting {
      public final Supplier<class_304> mapping;

      public KeySetting(String id, String name, Supplier<class_304> mapping) {
         super(id, name);
         this.mapping = mapping;
      }
   }

   public static class ModeSetting extends Setting {
      public final String[] modes;
      public final int defaultIndex;
      public int index;

      public ModeSetting(String id, String name, int defaultIndex, String... modes) {
         super(id, name);
         this.modes = modes;
         this.defaultIndex = defaultIndex;
         this.index = defaultIndex;
      }

      public String current() {
         return this.modes[this.index];
      }

      public void cycle(int direction) {
         this.index = Math.floorMod(this.index + direction, this.modes.length);
      }

      public JsonElement save() {
         return new JsonPrimitive(this.modes[this.index]);
      }

      public void load(JsonElement element) {
         if (element != null && element.isJsonPrimitive()) {
            String saved = element.getAsString();

            for(int i = 0; i < this.modes.length; ++i) {
               if (this.modes[i].equalsIgnoreCase(saved)) {
                  this.index = i;
                  return;
               }
            }

         }
      }

      public void reset() {
         this.index = this.defaultIndex;
      }
   }
}
