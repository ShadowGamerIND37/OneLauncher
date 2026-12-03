package pl.smpessentials.feature;

import com.mojang.authlib.GameProfile;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.class_11885;
import net.minecraft.class_2561;
import net.minecraft.class_303;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_338;
import net.minecraft.class_5250;
import net.minecraft.class_634;
import net.minecraft.class_640;
import net.minecraft.class_9296;
import pl.smpessentials.Compat;
import pl.smpessentials.gui.Draw;
import pl.smpessentials.gui.Sounds;
import pl.smpessentials.mixin.ChatComponentAccessor;
import pl.smpessentials.module.Modules;

public class ChatTweaks {
   public static String query = "";
   public static class_303 adding;
   public static final Map<class_303.class_7590, class_303> PARENTS = new WeakHashMap();
   public static long copiedAt;
   public static int copiedRow = -1;

   public static boolean visible(class_303 message) {
      return query.isEmpty() || message.comp_893().getString().toLowerCase(Locale.ROOT).contains(query);
   }

   public static class_338 chat() {
      return Compat.chat();
   }

   public static void setSearch(String text) {
      query = text == null ? "" : text.trim().toLowerCase(Locale.ROOT);
      ((ChatComponentAccessor)chat()).smpe$refresh();
   }

   public static class_2561 withHead(GameProfile profile, class_2561 message) {
      if (Modules.CHAT.enabled && Modules.CHAT.heads.value && profile != null) {
         class_5250 head = class_2561.method_74062(new class_11885(class_9296.method_73307(profile), true));
         return class_2561.method_43473().method_10852(head).method_27693(" ").method_10852(message);
      } else {
         return message;
      }
   }

   public static class_2561 withHeadFromText(class_2561 message) {
      if (Modules.CHAT.enabled && Modules.CHAT.heads.value) {
         class_634 connection = class_310.method_1551().method_1562();
         if (connection == null) {
            return message;
         } else {
            String text = message.getString();
            String start = text.length() > 48 ? text.substring(0, 48) : text;
            class_640 best = null;
            int bestIndex = Integer.MAX_VALUE;

            for(class_640 info : connection.method_2880()) {
               String name = info.method_2966().name();
               int index = indexOfWord(start, name);
               if (index >= 0 && index < bestIndex) {
                  bestIndex = index;
                  best = info;
               }
            }

            return best == null ? message : withHead(best.method_2966(), message);
         }
      } else {
         return message;
      }
   }

   public static int indexOfWord(String text, String word) {
      int from = 0;

      while(true) {
         int index = text.indexOf(word, from);
         if (index < 0) {
            return -1;
         }

         boolean startOk = index == 0 || !Character.isLetterOrDigit(text.charAt(index - 1)) && text.charAt(index - 1) != '_';
         int end = index + word.length();
         boolean endOk = end >= text.length() || !Character.isLetterOrDigit(text.charAt(end)) && text.charAt(end) != '_';
         if (startOk && endOk) {
            return index;
         }

         from = index + 1;
      }
   }

   public static int hoveredRow(double mouseX, double mouseY) {
      class_310 minecraft = class_310.method_1551();
      ChatComponentAccessor access = (ChatComponentAccessor)chat();
      int screenWidth = minecraft.method_22683().method_4486();
      int screenHeight = minecraft.method_22683().method_4502();
      double[] vanilla = Modules.CHAT.toVanilla(mouseX, mouseY, screenWidth, screenHeight);
      double scale = access.smpe$scale();
      double chatX = vanilla[0] / scale;
      double chatY = vanilla[1] / scale;
      int bottom = (int)Math.floor((double)(screenHeight - 40) / scale);
      int lineHeight = access.smpe$lineHeight();
      int width = access.smpe$width();
      if (!(chatX < (double)0.0F) && !(chatX > (double)(width + 16))) {
         int row = (int)Math.floor(((double)bottom - chatY) / (double)lineHeight);
         List<class_303.class_7590> lines = access.smpe$trimmedMessages();
         int visible = Math.min(lines.size() - access.smpe$scroll(), chat().method_1813());
         return row >= 0 && row < visible ? row : -1;
      } else {
         return -1;
      }
   }

   public static class_303 message(int row) {
      ChatComponentAccessor access = (ChatComponentAccessor)chat();
      List<class_303.class_7590> lines = access.smpe$trimmedMessages();
      int index = row + access.smpe$scroll();
      return index >= 0 && index < lines.size() ? (class_303)PARENTS.get(lines.get(index)) : null;
   }

   public static int[] buttonBox(int row) {
      class_310 minecraft = class_310.method_1551();
      ChatComponentAccessor access = (ChatComponentAccessor)chat();
      int screenWidth = minecraft.method_22683().method_4486();
      int screenHeight = minecraft.method_22683().method_4502();
      double scale = access.smpe$scale();
      int bottom = (int)Math.floor((double)(screenHeight - 40) / scale);
      int lineHeight = access.smpe$lineHeight();
      double x = (double)(access.smpe$width() + 6) * scale;
      double y = (double)(bottom - (row + 1) * lineHeight) * scale;
      double size = (double)lineHeight * scale;
      if (Modules.CHAT.moved()) {
         double s = Modules.CHAT.scale;
         x = (double)Modules.CHAT.left(screenWidth, false) + x * s;
         y = (double)Modules.CHAT.top(screenHeight, false) + (y - (double)Modules.CHAT.defaultTop(screenHeight, 0)) * s;
         size *= s;
      }

      return new int[]{(int)Math.round(x), (int)Math.round(y), (int)Math.max(8L, Math.round(size))};
   }

   public static void renderCopy(class_332 graphics, int mouseX, int mouseY) {
      if (Modules.COPY_CHAT.enabled) {
         int row = hoveredRow((double)mouseX, (double)mouseY);
         if (row >= 0 || copiedRow >= 0 && System.currentTimeMillis() - copiedAt < 1000L) {
            int shown = row >= 0 ? row : copiedRow;
            int[] box = buttonBox(shown);
            boolean done = shown == copiedRow && System.currentTimeMillis() - copiedAt < 1000L;
            boolean hover = mouseX >= box[0] && mouseX < box[0] + box[2] + 2 && mouseY >= box[1] && mouseY < box[1] + box[2];
            class_327 font = class_310.method_1551().field_1772;
            graphics.method_25294(box[0], box[1], box[0] + box[2] + 2, box[1] + box[2], hover ? -1070581176 : -1879048192);
            String label = done ? "✔" : "⧉";
            Draw.text(graphics, font, label, box[0] + (box[2] + 2 - font.method_1727(label)) / 2, box[1] + (box[2] - 8) / 2, done ? -11141257 : -1, false);
         }
      }
   }

   public static boolean clickCopy(double mouseX, double mouseY) {
      if (!Modules.COPY_CHAT.enabled) {
         return false;
      } else {
         int row = hoveredRow(mouseX, mouseY);
         if (row < 0) {
            return false;
         } else {
            int[] box = buttonBox(row);
            if (!(mouseX < (double)box[0]) && !(mouseX >= (double)(box[0] + box[2] + 2)) && !(mouseY < (double)box[1]) && !(mouseY >= (double)(box[1] + box[2]))) {
               class_303 message = message(row);
               if (message == null) {
                  return false;
               } else {
                  class_310.method_1551().field_1774.method_1455(message.comp_893().getString());
                  copiedRow = row;
                  copiedAt = System.currentTimeMillis();
                  Sounds.click();
                  return true;
               }
            } else {
               return false;
            }
         }
      }
   }
}
