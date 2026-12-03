package pl.smpessentials.feature;

import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_303;
import net.minecraft.class_5250;
import pl.smpessentials.Compat;
import pl.smpessentials.mixin.ChatComponentAccessor;
import pl.smpessentials.module.Modules;

public class StackChat {
   public static final Map<String, Integer> COUNTS = new HashMap();
   public static final Set<class_2561> SUFFIXES = Collections.newSetFromMap(new WeakHashMap());
   public static String previous;

   public static void clear() {
      COUNTS.clear();
      previous = null;
   }

   public static String key(class_2561 text) {
      String string = text.getString();
      int skip = (int)Modules.STACK_CHAT_SKIP.value;
      return skip > 0 ? string.substring(Math.min(string.length(), skip)) : string;
   }

   public static String keyWithoutCounter(class_2561 text) {
      class_5250 copy = text.method_27661();
      List var10000 = copy.method_10855();
      Set var10001 = SUFFIXES;
      Objects.requireNonNull(var10001);
      var10000.removeIf(var10001::contains);
      return key(copy);
   }

   public static boolean ignored(class_2561 text, String message) {
      if (text.getString().isBlank()) {
         return true;
      } else if (Modules.STACK_CHAT_CONSECUTIVE.value) {
         return !message.equals(previous);
      } else {
         if (Modules.STACK_CHAT_SEPARATORS.value) {
            for(String separator : Modules.STACK_CHAT_SEPARATOR_LIST.value.split(",")) {
               String trimmed = separator.trim();
               if (!trimmed.isEmpty() && message.contains(trimmed)) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   public static class_2561 compact(class_2561 text) {
      if (!Modules.STACK_CHAT.enabled) {
         return text;
      } else {
         String message = key(text);
         int max = (int)Modules.STACK_CHAT_MAX.value;
         boolean ignore = ignored(text, message);
         previous = message;
         int count = (Integer)COUNTS.getOrDefault(message, 0);
         if (ignore) {
            if (count == 0) {
               COUNTS.put(message, 1);
            }

            return text;
         } else {
            if (count < max) {
               ++count;
            }

            COUNTS.put(message, count);
            if (count <= 1) {
               return text;
            } else {
               Iterator<class_303> iterator = ((ChatComponentAccessor)Compat.chat()).smpe$allMessages().iterator();

               while(iterator.hasNext()) {
                  class_303 line = (class_303)iterator.next();
                  if (keyWithoutCounter(line.comp_893()).equals(message)) {
                     iterator.remove();
                     ((ChatComponentAccessor)Compat.chat()).smpe$refresh();
                     break;
                  }
               }

               class_5250 suffix = class_2561.method_43470(count >= max ? " (" + max + "+)" : " (" + count + ")").method_27692(class_124.field_1080);
               SUFFIXES.add(suffix);
               return text.method_27661().method_10852(suffix);
            }
         }
      }
   }
}
