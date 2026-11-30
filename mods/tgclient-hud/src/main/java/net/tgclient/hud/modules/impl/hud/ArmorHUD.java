package net.tgclient.hud.modules.impl.hud;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.layout.HudTextFormat;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.modules.settings.BooleanSetting;
import net.tgclient.hud.modules.settings.ModeSetting;
import net.minecraft.class_1304;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_332;

@Environment(EnvType.CLIENT)
public class ArmorHUD extends Module {
   private final BooleanSetting showDurability = (BooleanSetting)this.register(new BooleanSetting("show_durability", "Show durability values", true));
   private final ModeSetting displayMode = (ModeSetting)this.register(new ModeSetting("display_mode", "Durability display format", "value", new String[]{"value", "percentage", "both"}));
   private final BooleanSetting horizontal = (BooleanSetting)this.register(new BooleanSetting("horizontal", "Horizontal layout", false));
   private final BooleanSetting background = (BooleanSetting)this.register(new BooleanSetting("background", "Show background", true));
   private List<class_1799> preview;

   public ArmorHUD() {
      super("ArmorHUD", "Shows equipped armor with durability", Category.HUD);
      ModeSetting var10000 = this.displayMode;
      BooleanSetting var10001 = this.showDurability;
      Objects.requireNonNull(var10001);
      var10000.visibleWhen(var10001::getValue);
   }

   private List<class_1799> items() {
      if (this.isHudPreview()) {
         if (this.preview == null) {
            this.preview = List.of(new class_1799(class_1802.field_8805), new class_1799(class_1802.field_8058), new class_1799(class_1802.field_8348), new class_1799(class_1802.field_8285), new class_1799(class_1802.field_8802), new class_1799(class_1802.field_8255));
         }

         return this.preview;
      } else {
         List<class_1799> items = new ArrayList();
         if (mc.field_1724 != null) {
            for(class_1304 slot : new class_1304[]{class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166, class_1304.field_6173, class_1304.field_6171}) {
               class_1799 stack = mc.field_1724.method_6118(slot);
               if (!stack.method_7960() && stack.method_7963() && stack.method_7936() > 0) {
                  items.add(stack);
               }
            }
         }

         return items;
      }
   }

   private String durability(class_1799 stack) {
      int remaining = Math.max(0, stack.method_7936() - stack.method_7919());
      return HudTextFormat.durability(remaining, stack.method_7936(), (String)this.displayMode.getValue());
   }

   private int textWidth(List<class_1799> items) {
      int width = 0;
      if (!(Boolean)this.showDurability.getValue()) {
         return width;
      } else {
         for(class_1799 stack : items) {
            width = Math.max(width, mc.field_1772.method_1727(this.durability(stack)));
         }

         return width;
      }
   }

   public void onRender(class_332 graphics, float tickDelta) {
      List<class_1799> items = this.items();
      if (!items.isEmpty()) {
         int x = this.getHudX();
         int y = this.getHudY();
         float scale = this.getHudScale();
         graphics.method_51448().pushMatrix();
         graphics.method_51448().translate((float)x, (float)y);
         graphics.method_51448().scale(scale, scale);
         graphics.method_51448().translate((float)(-x), (float)(-y));
         if ((Boolean)this.background.getValue()) {
            this.drawHudPanel(graphics, x - 5, y - 4, this.getHudWidth(), this.getHudHeight());
         }

         for(int i = 0; i < items.size(); ++i) {
            class_1799 stack = (class_1799)items.get(i);
            int cell = Math.max(16, this.textWidth(items)) + 6;
            int itemX = (Boolean)this.horizontal.getValue() ? x + i * cell + (cell - 22) / 2 : x;
            int itemY = (Boolean)this.horizontal.getValue() ? y : y + i * 22;
            graphics.method_51427(stack, itemX, itemY);
            int textX = (Boolean)this.horizontal.getValue() ? x + i * cell + (cell - 6 - mc.field_1772.method_1727(this.durability(stack))) / 2 : x + 22;
            int var10000;
            if ((Boolean)this.horizontal.getValue()) {
               var10000 = y + 19;
            } else {
               Objects.requireNonNull(mc.field_1772);
               var10000 = itemY + (16 - 9 + 1) / 2;
            }

            int textY = var10000;
            if ((Boolean)this.showDurability.getValue()) {
               graphics.method_51433(mc.field_1772, this.durability(stack), textX, textY, this.getHudAppearance().textColor(), this.getHudAppearance().shadow());
            }
         }

         graphics.method_51448().popMatrix();
      }
   }

   public int getHudWidth() {
      return (Boolean)this.horizontal.getValue() ? Math.max(1, this.items().size()) * (Math.max(16, this.textWidth(this.items())) + 6) + 4 : ((Boolean)this.showDurability.getValue() ? 32 + this.textWidth(this.items()) : 26);
   }

   public int getHudHeight() {
      int var10000;
      if ((Boolean)this.horizontal.getValue()) {
         int var10001;
         if ((Boolean)this.showDurability.getValue()) {
            Objects.requireNonNull(mc.field_1772);
            var10001 = 9 + 3;
         } else {
            var10001 = 0;
         }

         var10000 = 24 + var10001;
      } else {
         var10000 = Math.max(1, this.items().size()) * 22 + 2;
      }

      return var10000;
   }
}
