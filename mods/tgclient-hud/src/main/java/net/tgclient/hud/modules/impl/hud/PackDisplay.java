package net.tgclient.hud.modules.impl.hud;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.gui.TgClientUI;
import net.tgclient.hud.layout.HudTextFormat;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.modules.settings.BooleanSetting;
import net.tgclient.hud.modules.settings.ColorSetting;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_10799;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_3258;
import net.minecraft.class_3259;
import net.minecraft.class_3262;
import net.minecraft.class_3268;
import net.minecraft.class_327;
import net.minecraft.class_3272;
import net.minecraft.class_332;
import net.minecraft.class_5352;
import net.minecraft.class_5481;
import net.minecraft.class_7367;
import net.minecraft.class_8614;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Environment(EnvType.CLIENT)
public class PackDisplay extends Module {
   private final ColorSetting descriptionColor = (ColorSetting)this.register(new ColorSetting("description_color", "Pack description color", 170, 170, 170));
   private final BooleanSetting preservePackColors = (BooleanSetting)this.register(new BooleanSetting("preserve_pack_colors", "Keep colors supplied by resource packs", true));
   private static final Logger LOGGER = LoggerFactory.getLogger("TgClientHUD");
   private static final class_2960 FALLBACK = class_2960.method_60656("textures/misc/unknown_pack.png");
   private static final int PADDING = 6;
   private static final int ICON = 32;
   private static final int GAP = 8;
   private static final int TEXT_WIDTH = 160;
   private static final float TITLE_SCALE = 1.25F;
   private List<class_3262> applied = List.of();
   private final List<Row> rows = new ArrayList();
   private int width = 160;
   private int height = 44;
   private List<Row> previewRows;

   private List<Row> displayedRows() {
      if (!this.isHudPreview()) {
         return this.rows;
      } else {
         if (this.previewRows == null) {
            Row row = new Row();
            row.title = mc.field_1772.method_1728(class_2561.method_43470("Default"), 128);
            row.description = mc.field_1772.method_1728(class_2561.method_43470("The default look and feel of Minecraft"), 160);
            int var10001 = row.title.size();
            Objects.requireNonNull(mc.field_1772);
            row.titleHeight = (int)Math.ceil((double)((float)(var10001 * 9) * 1.25F));
            int var10002 = row.titleHeight + 3;
            int var10003 = row.description.size();
            Objects.requireNonNull(mc.field_1772);
            row.height = Math.max(32, var10002 + var10003 * 9);
            this.previewRows = List.of(row);
         }

         return this.previewRows;
      }
   }

   public PackDisplay() {
      super("PackDisplay", "Shows active resource packs", Category.HUD);
   }

   private static boolean visiblePack(class_3262 pack) {
      class_5352 source = pack.method_56926().comp_2331();
      return pack instanceof class_3268 || source == class_5352.field_25350 || source == class_5352.field_25349 || (source == class_5352.field_25347 || source == class_5352.field_25348) && (pack instanceof class_3258 || pack instanceof class_3259 || pack instanceof class_8614);
   }

   public void onTick() {
      this.refresh();
   }

   private void refresh() {
      if (mc.method_1478() != null && mc.field_1772 != null) {
         List<class_3262> current = mc.method_1478().method_29213().filter(PackDisplay::visiblePack).toList();
         if (!this.applied.equals(current)) {
            this.clearIcons();
            this.applied = current;
            List<class_3262> ordered = new ArrayList(current);
            Collections.reverse(ordered);
            this.width = 0;
            this.height = 12;

            for(class_3262 pack : ordered) {
               Row row = new Row();
               class_2561 description = class_2561.method_43473();

               try {
                  class_3272 metadata = (class_3272)pack.method_14407(class_3272.field_61155);
                  if (metadata != null) {
                     description = metadata.comp_1580();
                  }
               } catch (RuntimeException | IOException e) {
                  LOGGER.debug("Cannot read active pack metadata: {}", pack.method_14409(), e);
               }

               row.title = mc.field_1772.method_1728(class_2561.method_43470(HudTextFormat.white(pack.method_56926().comp_2330().getString())), 128);
               row.description = mc.field_1772.method_1728(description, 160);
               int var10001 = row.title.size();
               Objects.requireNonNull(mc.field_1772);
               row.titleHeight = (int)Math.ceil((double)((float)(var10001 * 9) * 1.25F));
               int var10002 = row.titleHeight + 3;
               int var10003 = row.description.size();
               Objects.requireNonNull(mc.field_1772);
               row.height = Math.max(32, var10002 + var10003 * 9);
               int textWidth = 0;

               for(class_5481 line : row.title) {
                  textWidth = Math.max(textWidth, (int)Math.ceil((double)((float)mc.field_1772.method_30880(line) * 1.25F)));
               }

               for(class_5481 line : row.description) {
                  textWidth = Math.max(textWidth, mc.field_1772.method_30880(line));
               }

               this.width = Math.max(this.width, 52 + textWidth);
               this.loadIcon(pack, row, this.rows.size());
               if (!this.rows.isEmpty()) {
                  this.height += 8;
               }

               this.height += row.height;
               this.rows.add(row);
            }

         }
      }
   }

   private void loadIcon(class_3262 pack, Row row, int index) {
      class_7367<InputStream> resource = pack.method_14410(new String[]{"pack.png"});
      if (resource != null) {
         try {
            InputStream stream = (InputStream)resource.get();

            try {
               class_1011 image = class_1011.method_4309(stream);
               row.iconWidth = image.method_4307();
               row.iconHeight = image.method_4323();
               class_2960 icon = class_2960.method_60655("tgclient-hud", "active_pack/" + index);
               mc.method_1531().method_4616(icon, new class_1043(() -> "HUD resource pack", image));
               row.icon = icon;
            } catch (Throwable var9) {
               if (stream != null) {
                  try {
                     stream.close();
                  } catch (Throwable var8) {
                     var9.addSuppressed(var8);
                  }
               }

               throw var9;
            }

            if (stream != null) {
               stream.close();
            }
         } catch (RuntimeException | IOException e) {
            LOGGER.debug("Cannot read active pack icon: {}", pack.method_14409(), e);
         }

      }
   }

   private void clearIcons() {
      for(Row row : this.rows) {
         if (!row.icon.equals(FALLBACK)) {
            mc.method_1531().method_4615(row.icon);
         }
      }

      this.rows.clear();
   }

   protected void onDisable() {
      this.clearIcons();
      this.applied = List.of();
   }

   public void onRender(class_332 graphics, float tickDelta) {
      if (this.isHudPreview() || this.isInGame()) {
         if (!this.isHudPreview()) {
            this.refresh();
         }

         if (!this.displayedRows().isEmpty()) {
            graphics.method_51448().pushMatrix();
            graphics.method_51448().translate((float)this.getHudX(), (float)this.getHudY());
            graphics.method_51448().scale(this.getHudScale(), this.getHudScale());
            this.drawHudPanel(graphics, -5, -4, this.getHudWidth(), this.getHudHeight());
            int y = 2;

            for(Row row : this.displayedRows()) {
               graphics.method_25302(class_10799.field_56883, row.icon, 1, y, 0.0F, 0.0F, 32, 32, row.iconWidth, row.iconHeight, row.iconWidth, row.iconHeight);
               int textX = 41;
               graphics.method_51448().pushMatrix();
               graphics.method_51448().translate((float)textX, (float)y);
               graphics.method_51448().scale(1.25F, 1.25F);

               for(int i = 0; i < row.title.size(); ++i) {
                  class_327 var10001 = mc.field_1772;
                  class_5481 var10002 = (Boolean)this.preservePackColors.getValue() ? (class_5481)row.title.get(i) : TgClientUI.hudTextColor((class_5481)row.title.get(i), this.getHudAppearance().textColor());
                  Objects.requireNonNull(mc.field_1772);
                  graphics.method_51430(var10001, var10002, 0, i * 9, this.getHudAppearance().textColor(), this.getHudAppearance().shadow());
               }

               graphics.method_51448().popMatrix();

               for(int i = 0; i < row.description.size(); ++i) {
                  class_327 var9 = mc.field_1772;
                  class_5481 var10 = (Boolean)this.preservePackColors.getValue() ? (class_5481)row.description.get(i) : TgClientUI.hudTextColor((class_5481)row.description.get(i), this.descriptionColor.getRGB());
                  int var10004 = y + row.titleHeight + 3;
                  Objects.requireNonNull(mc.field_1772);
                  graphics.method_51430(var9, var10, textX, var10004 + i * 9, this.descriptionColor.getRGB(), this.getHudAppearance().shadow());
               }

               y += row.height + 8;
            }

            graphics.method_51448().popMatrix();
         }
      }
   }

   public int getHudWidth() {
      return this.isHudPreview() ? 212 : this.width;
   }

   public int getHudHeight() {
      return this.isHudPreview() ? 12 + ((Row)this.displayedRows().getFirst()).height : this.height;
   }

   @Environment(EnvType.CLIENT)
   private static final class Row {
      List<class_5481> title;
      List<class_5481> description;
      class_2960 icon;
      int iconWidth;
      int iconHeight;
      int titleHeight;
      int height;

      private Row() {
         this.icon = PackDisplay.FALLBACK;
         this.iconWidth = 32;
         this.iconHeight = 32;
      }
   }
}
