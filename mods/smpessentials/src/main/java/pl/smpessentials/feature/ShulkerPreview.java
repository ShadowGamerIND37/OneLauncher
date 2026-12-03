package pl.smpessentials.feature;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.class_10712;
import net.minecraft.class_11586;
import net.minecraft.class_124;
import net.minecraft.class_1767;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1836;
import net.minecraft.class_2246;
import net.minecraft.class_2248;
import net.minecraft.class_2371;
import net.minecraft.class_2480;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_2960;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_5250;
import net.minecraft.class_5632;
import net.minecraft.class_5684;
import net.minecraft.class_9288;
import net.minecraft.class_9334;
import pl.smpessentials.Compat;
import pl.smpessentials.gui.Draw;
import pl.smpessentials.module.Modules;

public class ShulkerPreview {
   public static boolean previewKey() {
      return Compat.keyDown(340);
   }

   public static boolean fullPreviewKey() {
      return Compat.keyDown(342);
   }

   public static boolean previewRequested() {
      return Modules.SHULKER_TOOLTIP_ALWAYS.value || previewKey();
   }

   public static Type currentType() {
      if (previewRequested()) {
         return fullPreviewKey() ? ShulkerPreview.Type.FULL : ShulkerPreview.Type.COMPACT;
      } else {
         return ShulkerPreview.Type.NO_PREVIEW;
      }
   }

   public static boolean handles(class_1799 stack) {
      return Modules.SHULKER_TOOLTIP.enabled && stack.method_57826(class_9334.field_49622);
   }

   public static Provider provider(class_1799 stack) {
      class_2248 block = class_2248.method_9503(stack.method_7909());
      if (block instanceof class_2480) {
         return new Provider(27, 9, true, true);
      } else if (block != class_2246.field_10034 && block != class_2246.field_10380 && block != class_2246.field_16328) {
         if (block != class_2246.field_10181 && block != class_2246.field_16333 && block != class_2246.field_16334) {
            if (block != class_2246.field_10228 && block != class_2246.field_10200) {
               if (block == class_2246.field_10312) {
                  return new Provider(5, 5, false, true);
               } else if (block == class_2246.field_10333) {
                  return new Provider(5, 5, false, false);
               } else if (block == class_2246.field_40276) {
                  return new Provider(6, 3, false, false);
               } else if (block == class_2246.field_42752) {
                  return new Provider(1, 1, false, false);
               } else {
                  return block instanceof class_11586 ? new Provider(3, 3, false, false) : new Provider(27, 9, false, true);
               }
            } else {
               return new Provider(9, 3, false, true);
            }
         } else {
            return new Provider(3, 3, false, false);
         }
      } else {
         return new Provider(27, 9, false, true);
      }
   }

   public static List<class_1799> inventory(class_1799 stack, int size) {
      class_2371<class_1799> inventory = class_2371.method_10213(size, class_1799.field_8037);
      class_9288 contents = (class_9288)stack.method_58694(class_9334.field_49622);
      if (contents != null) {
         contents.method_57492(inventory);
      }

      return inventory;
   }

   public static int itemCount(List<class_1799> items) {
      int count = 0;

      for(class_1799 item : items) {
         if (!item.method_7960()) {
            ++count;
         }
      }

      return count;
   }

   public static boolean hasLoot(class_1799 stack, Provider provider) {
      return provider.lootTables() && stack.method_57826(class_9334.field_49626);
   }

   public static boolean shouldDisplay(class_1799 stack, Provider provider) {
      if (hasLoot(stack, provider)) {
         return false;
      } else {
         return itemCount(inventory(stack, provider.size())) > 0;
      }
   }

   public static List<class_1799> compact(List<class_1799> inventory) {
      List<Merged> merged = new ArrayList();

      for(int i = 0; i < inventory.size(); ++i) {
         class_1799 item = (class_1799)inventory.get(i);
         if (!item.method_7960()) {
            Merged found = null;

            for(Merged entry : merged) {
               if (entry.stack().method_7909() == item.method_7909() && Objects.equals(entry.stack().method_57353(), item.method_57353())) {
                  found = entry;
                  break;
               }
            }

            if (found == null) {
               merged.add(new Merged(item.method_7972(), i));
            } else {
               found.stack().method_7933(item.method_7947());
            }
         }
      }

      merged.sort(Comparator.comparingInt((Merged entryx) -> entryx.stack().method_7947()).reversed().thenComparingInt(Merged::firstSlot));
      List<class_1799> stacks = new ArrayList();

      for(Merged entry : merged) {
         stacks.add(entry.stack());
      }

      return stacks;
   }

   public static int color(class_1799 stack) {
      if (!Modules.SHULKER_TOOLTIP_COLORS.value) {
         return -1;
      } else {
         class_2248 var2 = class_2248.method_9503(stack.method_7909());
         if (var2 instanceof class_2480) {
            class_2480 shulker = (class_2480)var2;
            class_1767 dye = shulker.method_10528();
            if (dye == null) {
               return -6854761;
            } else {
               int rgb = dye.method_7787();
               int r = (int)(255.0F * Math.max(0.15F, (float)(rgb >> 16 & 255) / 255.0F));
               int g = (int)(255.0F * Math.max(0.15F, (float)(rgb >> 8 & 255) / 255.0F));
               int b = (int)(255.0F * Math.max(0.15F, (float)(rgb & 255) / 255.0F));
               return -16777216 | r << 16 | g << 8 | b;
            }
         } else {
            return -1;
         }
      }
   }

   public static Optional<class_5632> image(class_1799 stack) {
      if (!handles(stack)) {
         return Optional.empty();
      } else {
         Provider provider = provider(stack);
         if (!shouldDisplay(stack, provider)) {
            return Optional.empty();
         } else {
            Type type = currentType();
            if (type == ShulkerPreview.Type.NO_PREVIEW) {
               return Optional.empty();
            } else {
               List<class_1799> inventory = inventory(stack, provider.size());
               List<class_1799> items = type == ShulkerPreview.Type.COMPACT ? compact(inventory) : inventory;
               return Optional.of(new Data(items, type, provider.size(), provider.rowSize(), color(stack)));
            }
         }
      }
   }

   public static void onTooltip(class_1799 stack, class_1792.class_9635 context, class_1836 flag, List<class_2561> lines) {
      if (stack != null && lines != null && handles(stack)) {
         class_10712 display = (class_10712)stack.method_58694(class_9334.field_56400);
         if (display == null || !display.comp_3600()) {
            Provider provider = provider(stack);
            boolean showHints = provider.shulker() || shouldDisplay(stack, provider);
            if (showHints) {
               class_2583 gray = class_2583.field_24360.method_10977(class_124.field_1080);
               if (hasLoot(stack, provider)) {
                  if (provider.shulker()) {
                     lines.add(class_2561.method_43470("???????").method_10862(gray));
                  }
               } else if (currentType() != ShulkerPreview.Type.FULL) {
                  int count = itemCount(inventory(stack, provider.size()));
                  lines.add((count > 0 ? class_2561.method_43470("Contains " + count + " stack(s)") : class_2561.method_43470("Empty")).method_10862(gray));
               }

               if (shouldDisplay(stack, provider)) {
                  boolean requested = previewRequested();
                  if (!requested || !fullPreviewKey()) {
                     class_5250 hint = class_2561.method_43470("");
                     class_2561 previewKey = class_2561.method_43471("key.keyboard.left.shift");
                     if (requested) {
                        hint.method_10852(class_2561.method_43471("key.keyboard.left.alt"));
                        if (!Modules.SHULKER_TOOLTIP_ALWAYS.value) {
                           hint.method_27693("+").method_10852(previewKey);
                        }
                     } else {
                        hint.method_10852(previewKey);
                     }

                     hint.method_27693(": ");
                     hint.method_27696(class_2583.field_24360.method_10977(class_124.field_1065));
                     String content = currentType() == ShulkerPreview.Type.NO_PREVIEW ? "view contents" : "view full contents";
                     lines.add(hint.method_10852(class_2561.method_43470(content).method_10862(class_2583.field_24360.method_10977(class_124.field_1068))));
                  }
               }
            }
         }
      }
   }

   public static String abbreviate(int count) {
      if (count == Integer.MIN_VALUE) {
         return "-2G";
      } else if (count > -1000 && count < 1000) {
         return Integer.toString(count);
      } else {
         StringBuilder text = new StringBuilder();
         if (count < 0) {
            text.append('-');
            count = -count;
         }

         int decimal = 0;
         char unit;
         int integral;
         switch ((int)Math.log10((double)count)) {
            case 3:
               integral = count / 1000;
               decimal = count % 1000 / 100;
               unit = 'k';
               break;
            case 4:
            case 5:
               integral = count / 1000;
               unit = 'k';
               break;
            case 6:
               integral = count / 1000000;
               decimal = count % 1000000 / 100000;
               unit = 'M';
               break;
            case 7:
            case 8:
               integral = count / 1000000;
               unit = 'M';
               break;
            default:
               integral = count / 1000000000;
               decimal = count % 1000000000 / 100000000;
               unit = 'G';
         }

         text.append(integral);
         if (decimal > 0) {
            text.append('.').append(decimal);
         }

         text.append(unit);
         return text.toString();
      }
   }

   public static enum Type {
      NO_PREVIEW,
      COMPACT,
      FULL;

      // $FF: synthetic method
      private static Type[] $values() {
         return new Type[]{NO_PREVIEW, COMPACT, FULL};
      }
   }

   public static record Provider(int size, int rowSize, boolean shulker, boolean lootTables) {
   }

   public static record Merged(class_1799 stack, int firstSlot) {
   }

   public static record Data(List<class_1799> items, Type type, int size, int rowSize, int color) implements class_5632 {
   }

   public static class Client implements class_5684 {
      public final Data data;

      public Client(Data data) {
         this.data = data;
      }

      public int invSize() {
         return this.data.type() == ShulkerPreview.Type.COMPACT ? Math.max(1, this.data.items().size()) : this.data.size();
      }

      public int rowSize() {
         return this.data.rowSize();
      }

      public int previewWidth() {
         return 14 + Math.min(this.rowSize(), this.invSize()) * 18;
      }

      public int previewHeight() {
         return 14 + (int)Math.ceil((double)this.invSize() / (double)this.rowSize()) * 18;
      }

      public int method_32661(class_327 font) {
         return this.previewHeight() + 4;
      }

      public int method_32664(class_327 font) {
         return this.previewWidth();
      }

      public void method_32666(class_327 font, int x, int y, int width, int height, class_332 graphics) {
         class_2960 texture = class_2960.method_60655("smpessentials", "shulker_box_tooltip");
         Draw.sprite(graphics, texture, x, y, this.previewWidth(), this.previewHeight(), this.data.color());
         int row = this.rowSize();
         boolean compact = this.data.type() == ShulkerPreview.Type.COMPACT;

         for(int slot = 0; slot < this.data.items().size(); ++slot) {
            class_1799 stack = (class_1799)this.data.items().get(slot);
            if (!stack.method_7960()) {
               int sx = 8 + x + 18 * (slot % row);
               int sy = 8 + y + 18 * (slot / row);
               String label = "";
               if (stack.method_7947() != 1) {
                  label = compact ? ShulkerPreview.abbreviate(stack.method_7947()) : String.valueOf(stack.method_7947());
               }

               Draw.realItem(graphics, stack, sx, sy);
               Draw.decorations(graphics, font, stack, sx, sy, label);
            }
         }

      }
   }
}
