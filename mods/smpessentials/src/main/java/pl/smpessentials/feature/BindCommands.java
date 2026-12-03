package pl.smpessentials.feature;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_310;
import net.minecraft.class_3532;
import net.minecraft.class_3675;
import net.minecraft.class_746;
import net.minecraft.class_8623;
import net.minecraft.class_3675.class_307;
import pl.smpessentials.Compat;
import pl.smpessentials.SMPEssentials;
import pl.smpessentials.module.Modules;

public class BindCommands {
   public static final List<Binding> BINDINGS = new ArrayList();
   public static final Gson GSON = (new GsonBuilder()).setPrettyPrinting().create();
   public static final Pattern VARIABLE = Pattern.compile("\\$\\{(.+?)}|\\$(\\w+)");
   public static boolean loaded;

   public static Path file() {
      return FabricLoader.getInstance().getConfigDir().resolve("smpessentials-binds.json");
   }

   public static void ensureLoaded() {
      if (!loaded) {
         loaded = true;
         BINDINGS.clear();

         try {
            if (!Files.exists(file(), new LinkOption[0])) {
               return;
            }

            for(JsonElement element : JsonParser.parseString(Files.readString(file())).getAsJsonArray()) {
               JsonObject object = element.getAsJsonObject();
               Binding binding = new Binding();
               binding.commands = object.get("commands").getAsString();
               binding.key = object.get("key").getAsString();
               BINDINGS.add(binding);
            }
         } catch (Exception exception) {
            SMPEssentials.LOGGER.warn("Could not read command bindings", exception);
         }

      }
   }

   public static void save() {
      JsonArray array = new JsonArray();

      for(Binding binding : BINDINGS) {
         JsonObject object = new JsonObject();
         object.addProperty("commands", binding.commands);
         object.addProperty("key", binding.key);
         array.add(object);
      }

      try {
         Files.writeString(file(), GSON.toJson(array));
      } catch (Exception exception) {
         SMPEssentials.LOGGER.warn("Could not save command bindings", exception);
      }

   }

   public static void tick(class_310 minecraft) {
      if (Modules.BIND_COMMANDS.enabled && minecraft.field_1724 != null) {
         ensureLoaded();

         for(Binding binding : BINDINGS) {
            class_3675.class_306 key = class_3675.method_15981(binding.key);
            boolean pressed = key != class_3675.field_16237 && key.method_1442() == class_307.field_1668 && Compat.screen() == null && Compat.keyDown(key.method_1444());
            if (pressed && !binding.down) {
               run(minecraft, binding);
            }

            binding.down = pressed;
         }

      }
   }

   public static void run(class_310 minecraft, Binding binding) {
      class_746 player = minecraft.field_1724;
      if (player != null) {
         for(String raw : binding.commands.split("\\s*;\\s*|\\n")) {
            String line = raw.trim();
            if (line.startsWith("@")) {
               line = history(minecraft, line);
            }

            if (!line.isBlank()) {
               line = substitute(player, line);
               if (line.startsWith("/")) {
                  player.field_3944.method_45730(line.substring(1));
               } else {
                  player.field_3944.method_45729(line);
               }
            }
         }

      }
   }

   public static String history(class_310 minecraft, String reference) {
      try {
         int offset = Integer.parseInt(reference.substring(1));
         class_8623<String> recent = Compat.chat().method_1809();
         return offset >= 0 && offset < recent.size() ? (String)recent.get(recent.size() - 1 - offset) : "";
      } catch (NumberFormatException var4) {
         return "";
      }
   }

   public static String substitute(class_746 player, String message) {
      if (!message.contains("$")) {
         return message;
      } else {
         Matcher matcher = VARIABLE.matcher(message);

         StringBuilder result;
         String value;
         for(result = new StringBuilder(); matcher.find(); matcher.appendReplacement(result, Matcher.quoteReplacement(value))) {
            String expression = matcher.group(1) != null ? matcher.group(1) : matcher.group(2);

            try {
               double number = (new Expression(replaceVariables(player, expression))).parse();
               value = number == Math.rint(number) ? Long.toString((long)number) : String.format(Locale.ROOT, "%.2f", number);
            } catch (RuntimeException var8) {
               value = variable(player, expression);
               if (value == null) {
                  value = matcher.group(0);
               }
            }
         }

         matcher.appendTail(result);
         return result.toString();
      }
   }

   public static String replaceVariables(class_746 player, String expression) {
      Matcher matcher = Pattern.compile("[a-zA-Z_]+").matcher(expression);
      StringBuilder result = new StringBuilder();

      while(matcher.find()) {
         String value = variable(player, matcher.group());
         matcher.appendReplacement(result, Matcher.quoteReplacement(value == null || value.isEmpty() || !Character.isDigit(value.charAt(0)) && value.charAt(0) != '-' ? matcher.group() : value));
      }

      matcher.appendTail(result);
      return result.toString();
   }

   public static String variable(class_746 player, String name) {
      String var10000;
      switch (name.toLowerCase(Locale.ROOT)) {
         case "x" -> var10000 = Integer.toString(class_3532.method_15357(player.method_23317()));
         case "y" -> var10000 = Integer.toString(class_3532.method_15357(player.method_23318()));
         case "z" -> var10000 = Integer.toString(class_3532.method_15357(player.method_23321()));
         case "yaw" -> var10000 = Integer.toString(Math.round(class_3532.method_15393(player.method_36454())));
         case "pitch" -> var10000 = Integer.toString(Math.round(player.method_36455()));
         case "health" -> var10000 = Integer.toString(Math.round(player.method_6032()));
         case "food" -> var10000 = Integer.toString(player.method_7344().method_7586());
         case "name" -> var10000 = player.method_5477().getString();
         default -> var10000 = null;
      }

      return var10000;
   }

   public static class Binding {
      public String commands = "";
      public String key = "key.keyboard.unknown";
      public boolean down;
   }

   public static class Expression {
      public final String text;
      public int position;

      public Expression(String text) {
         this.text = text.replace(" ", "");
      }

      public double parse() {
         double value = this.sum();
         if (this.position != this.text.length()) {
            throw new IllegalArgumentException(this.text);
         } else {
            return value;
         }
      }

      public double sum() {
         double value = this.product();

         while(this.position < this.text.length()) {
            char c = this.text.charAt(this.position);
            if (c == '+') {
               ++this.position;
               value += this.product();
            } else {
               if (c != '-') {
                  break;
               }

               ++this.position;
               value -= this.product();
            }
         }

         return value;
      }

      public double product() {
         double value = this.power();

         while(this.position < this.text.length()) {
            char c = this.text.charAt(this.position);
            if (c == '*') {
               ++this.position;
               value *= this.power();
            } else if (c == '/') {
               ++this.position;
               value /= this.power();
            } else {
               if (c != '%') {
                  break;
               }

               ++this.position;
               value %= this.power();
            }
         }

         return value;
      }

      public double power() {
         double value = this.unary();
         if (this.position < this.text.length() && this.text.charAt(this.position) == '^') {
            ++this.position;
            value = Math.pow(value, this.power());
         }

         return value;
      }

      public double unary() {
         if (this.position < this.text.length() && this.text.charAt(this.position) == '-') {
            ++this.position;
            return -this.unary();
         } else {
            return this.atom();
         }
      }

      public double atom() {
         if (this.position >= this.text.length()) {
            throw new IllegalArgumentException(this.text);
         } else {
            char c = this.text.charAt(this.position);
            if (c == '(') {
               ++this.position;
               double value = this.sum();
               this.expect(')');
               return value;
            } else if (Character.isLetter(c)) {
               int start;
               for(start = this.position; this.position < this.text.length() && Character.isLetterOrDigit(this.text.charAt(this.position)); ++this.position) {
               }

               String name = this.text.substring(start, this.position);
               this.expect('(');
               List<Double> args = new ArrayList();
               args.add(this.sum());

               while(this.position < this.text.length() && this.text.charAt(this.position) == ',') {
                  ++this.position;
                  args.add(this.sum());
               }

               this.expect(')');
               return function(name, args);
            } else {
               int start;
               for(start = this.position; this.position < this.text.length() && (Character.isDigit(this.text.charAt(this.position)) || this.text.charAt(this.position) == '.'); ++this.position) {
               }

               if (start == this.position) {
                  throw new IllegalArgumentException(this.text);
               } else {
                  return Double.parseDouble(this.text.substring(start, this.position));
               }
            }
         }
      }

      public void expect(char c) {
         if (this.position < this.text.length() && this.text.charAt(this.position) == c) {
            ++this.position;
         } else {
            throw new IllegalArgumentException(this.text);
         }
      }

      public static double function(String name, List<Double> args) {
         double a = (Double)args.get(0);
         double b = args.size() > 1 ? (Double)args.get(1) : (double)0.0F;
         double var10000;
         switch (name) {
            case "sqrt" -> var10000 = Math.sqrt(a);
            case "cbrt" -> var10000 = Math.cbrt(a);
            case "min" -> var10000 = Math.min(a, b);
            case "max" -> var10000 = Math.max(a, b);
            case "floor" -> var10000 = Math.floor(a);
            case "ceil" -> var10000 = Math.ceil(a);
            case "round" -> var10000 = (double)Math.round(a);
            case "abs" -> var10000 = Math.abs(a);
            case "sin" -> var10000 = Math.sin(a);
            case "cos" -> var10000 = Math.cos(a);
            case "tan" -> var10000 = Math.tan(a);
            case "asin" -> var10000 = Math.asin(a);
            case "acos" -> var10000 = Math.acos(a);
            case "atan" -> var10000 = Math.atan(a);
            case "atan2" -> var10000 = Math.atan2(a, b);
            case "sinh" -> var10000 = Math.sinh(a);
            case "cosh" -> var10000 = Math.cosh(a);
            case "tanh" -> var10000 = Math.tanh(a);
            case "exp" -> var10000 = Math.exp(a);
            case "ln" -> var10000 = Math.log(a);
            case "log" -> var10000 = args.size() > 1 ? Math.log(a) / Math.log(b) : Math.log10(a);
            case "log2" -> var10000 = Math.log(a) / Math.log((double)2.0F);
            case "log10" -> var10000 = Math.log10(a);
            default -> throw new IllegalArgumentException(name);
         }

         return var10000;
      }
   }
}
