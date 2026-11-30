package net.tgclient.hud.gui.screens;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.gui.DisplaySpace;
import net.tgclient.hud.gui.TgClientFonts;
import net.tgclient.hud.gui.TgClientUI;
import net.tgclient.hud.gui.components.ColorPicker;
import net.tgclient.hud.gui.components.TextInput;
import net.tgclient.hud.gui.components.UIComponent;
import net.tgclient.hud.modules.impl.render.WaypointsModule;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_437;

@Environment(EnvType.CLIENT)
public class WaypointsScreen extends class_437 {
   private static final int ROW_HEIGHT = 58;
   private final WaypointsModule module;
   private final List<UIComponent> inputs = new ArrayList();
   private String selectedId;
   private String name = "";
   private String x = "0";
   private String y = "0";
   private String z = "0";
   private String dimension = "overworld";
   private int color = -39373;
   private String error = "";
   private int scroll;
   private int panelX;
   private int panelY;
   private int panelWidth;
   private int panelHeight;
   private int editorX;
   private int editorWidth;
   private int listX;
   private int listWidth;

   public WaypointsScreen(WaypointsModule module) {
      super(class_2561.method_43470("Waypoints"));
      this.module = module;
   }

   protected void method_25426() {
      this.panelWidth = Math.min(DisplaySpace.width() - 48, 1180);
      this.panelHeight = Math.min(DisplaySpace.height() - 48, 720);
      this.panelX = (DisplaySpace.width() - this.panelWidth) / 2;
      this.panelY = (DisplaySpace.height() - this.panelHeight) / 2;
      this.editorX = this.panelX + 24;
      this.editorWidth = Math.max(310, (this.panelWidth - 76) * 43 / 100);
      this.listX = this.editorX + this.editorWidth + 28;
      this.listWidth = this.panelX + this.panelWidth - 24 - this.listX;
      if (this.selectedId == null) {
         this.useCurrentPosition();
      }

      this.rebuildInputs();
   }

   private void rebuildInputs() {
      this.inputs.clear();
      int top = this.panelY + 112;
      this.inputs.add(new TextInput(this.editorX, top, this.editorWidth, 30, "name", this.name, (value) -> this.name = value));
      this.inputs.add(new TextInput(this.editorX, top + 42, this.editorWidth, 30, "x coordinate", this.x, (value) -> this.x = value));
      this.inputs.add(new TextInput(this.editorX, top + 84, this.editorWidth, 30, "y coordinate", this.y, (value) -> this.y = value));
      this.inputs.add(new TextInput(this.editorX, top + 126, this.editorWidth, 30, "z coordinate", this.z, (value) -> this.z = value));
      this.inputs.add(new TextInput(this.editorX, top + 168, this.editorWidth, 30, "dimension", this.dimension, (value) -> this.dimension = value));
      this.inputs.add(new ColorPicker(this.editorX, top + 210, this.editorWidth, 30, "marker color", new Color(this.color, true), (value) -> this.color = value.getRGB() | -16777216));
   }

   private void useCurrentPosition() {
      this.selectedId = null;
      this.name = "";
      if (this.field_22787 != null && this.field_22787.field_1724 != null) {
         this.x = formatCoordinate(this.field_22787.field_1724.method_23317());
         this.y = formatCoordinate(this.field_22787.field_1724.method_23318());
         this.z = formatCoordinate(this.field_22787.field_1724.method_23321());
         this.dimension = this.module.currentDimension();
      }

      this.color = -39373;
      this.error = "";
   }

   private static String formatCoordinate(double value) {
      return String.format(Locale.ROOT, "%.1f", value);
   }

   public void method_25420(class_332 graphics, int mouseX, int mouseY, float delta) {
   }

   public void method_25394(class_332 graphics, int mouseX, int mouseY, float delta) {
      int pxMouseX = DisplaySpace.mouseX((double)mouseX);
      int pxMouseY = DisplaySpace.mouseY((double)mouseY);
      DisplaySpace.push(graphics);
      this.method_25420(graphics, pxMouseX, pxMouseY, delta);
      TgClientUI.squareRect(graphics, this.panelX, this.panelY, this.panelWidth, this.panelHeight, 7, -234025715);
      TgClientUI.outline(graphics, this.panelX, this.panelY, this.panelWidth, this.panelHeight, -13421773);
      graphics.method_25294(this.panelX, this.panelY, this.panelX + this.panelWidth, this.panelY + 3, -11633665);
      this.drawTitleText(graphics, "WAYPOINTS", this.panelX + 24, this.panelY + 18, -723724);
      this.drawBodyText(graphics, "Dimension-aware markers are stored locally and save automatically.", this.panelX + 24, this.panelY + 47, -7303024);
      this.drawButton(graphics, this.panelX + this.panelWidth - 54, this.panelY + 18, 30, 30, "X", pxMouseX, pxMouseY, false);
      graphics.method_25294(this.panelX + 20, this.panelY + 76, this.panelX + this.panelWidth - 20, this.panelY + 77, -13421773);
      this.drawBodyText(graphics, this.selectedId == null ? "CREATE WAYPOINT" : "EDIT WAYPOINT", this.editorX, this.panelY + 86, -723724);

      for(UIComponent input : this.inputs) {
         input.render(graphics, pxMouseX, pxMouseY, delta);
      }

      int actionY = this.panelY + 376;
      this.drawButton(graphics, this.editorX, actionY, this.editorWidth, 36, this.selectedId == null ? "ADD WAYPOINT" : "SAVE CHANGES", pxMouseX, pxMouseY, true);
      this.drawButton(graphics, this.editorX, actionY + 46, (this.editorWidth - 10) / 2, 34, "USE CURRENT", pxMouseX, pxMouseY, false);
      this.drawButton(graphics, this.editorX + (this.editorWidth + 10) / 2, actionY + 46, (this.editorWidth - 10) / 2, 34, "NEW / CLEAR", pxMouseX, pxMouseY, false);
      if (!this.error.isEmpty()) {
         this.drawBodyText(graphics, this.error, this.editorX, actionY + 90, -34953);
      }

      this.drawBodyText(graphics, this.fit("Use IDs like minecraft:the_nether for modded dimensions.", this.editorWidth), this.editorX, this.panelY + this.panelHeight - 38, -9934744);
      this.renderList(graphics, pxMouseX, pxMouseY);

      for(UIComponent input : this.inputs) {
         if (input instanceof ColorPicker picker) {
            if (picker.isExpanded()) {
               input.render(graphics, pxMouseX, pxMouseY, delta);
            }
         }
      }

      DisplaySpace.pop(graphics);
      super.method_25394(graphics, mouseX, mouseY, delta);
   }

   private void renderList(class_332 graphics, int mouseX, int mouseY) {
      List<WaypointsModule.Waypoint> waypoints = this.module.getWaypoints();
      this.drawBodyText(graphics, "SAVED  " + waypoints.size(), this.listX, this.panelY + 86, -723724);
      int listTop = this.panelY + 112;
      int listBottom = this.panelY + this.panelHeight - 24;
      graphics.method_44379(this.listX, listTop, this.listX + this.listWidth, listBottom);
      if (waypoints.isEmpty()) {
         TgClientUI.squareRect(graphics, this.listX, listTop, this.listWidth, 76, 5, -652863978);
         this.drawBodyText(graphics, "No waypoints yet", this.listX + 16, listTop + 14, -723724);
         this.drawBodyText(graphics, this.fit("Your first marker will appear here.", this.listWidth - 32), this.listX + 16, listTop + 42, -7303024);
      }

      for(int i = 0; i < waypoints.size(); ++i) {
         WaypointsModule.Waypoint waypoint = (WaypointsModule.Waypoint)waypoints.get(i);
         int rowY = listTop + i * 58 - this.scroll;
         if (rowY + 58 >= listTop && rowY <= listBottom) {
            TgClientUI.squareRect(graphics, this.listX, rowY, this.listWidth, 52, 5, waypoint.enabled ? -652863978 : -434760170);
            TgClientUI.outline(graphics, this.listX, rowY, this.listWidth, 52, this.selectedId != null && this.selectedId.equals(waypoint.id) ? -11633665 : -13421773);
            graphics.method_25294(this.listX, rowY, this.listX + 4, rowY + 58 - 6, waypoint.color | -16777216);
            this.drawBodyText(graphics, this.fit(waypoint.name, this.listWidth - 145), this.listX + 13, rowY + 7, waypoint.enabled ? -723724 : -9934744);
            String detail = String.format(Locale.ROOT, "%.0f, %.0f, %.0f  -  %s", waypoint.x, waypoint.y, waypoint.z, waypoint.dimension);
            this.drawBodyText(graphics, this.fit(detail, this.listWidth - 145), this.listX + 13, rowY + 31, -7303024);
            int buttonX = this.listX + this.listWidth - 116;
            this.drawButton(graphics, buttonX, rowY + 11, 36, 32, waypoint.enabled ? "ON" : "OFF", mouseX, mouseY, waypoint.enabled);
            this.drawButton(graphics, buttonX + 40, rowY + 11, 32, 32, "E", mouseX, mouseY, false);
            this.drawButton(graphics, buttonX + 76, rowY + 11, 32, 32, "X", mouseX, mouseY, false);
         }
      }

      graphics.method_44380();
   }

   private String fit(String value, int width) {
      if (Math.round((float)this.field_22787.field_1772.method_27525(TgClientFonts.body(value)) * TgClientFonts.bodyScale()) <= width) {
         return value;
      } else {
         String result;
         for(result = value; !result.isEmpty() && Math.round((float)this.field_22787.field_1772.method_27525(TgClientFonts.body(result + "...")) * TgClientFonts.bodyScale()) > width; result = result.substring(0, result.length() - 1)) {
         }

         return result + "...";
      }
   }

   private void drawButton(class_332 graphics, int x, int y, int width, int height, String label, int mouseX, int mouseY, boolean accent) {
      boolean hovered = mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
      TgClientUI.button(graphics, x, y, width, height, accent, hovered);
      int textWidth = Math.round((float)this.field_22787.field_1772.method_27525(TgClientFonts.body(label)) * TgClientFonts.bodyScale());
      Objects.requireNonNull(this.field_22787.field_1772);
      int textHeight = Math.round(9.0F * TgClientFonts.bodyScale());
      this.drawBodyText(graphics, label, x + (width - textWidth) / 2, y + (height - textHeight) / 2, -1);
   }

   private void drawBodyText(class_332 graphics, String text, int x, int y, int color) {
      this.drawText(graphics, TgClientFonts.body(text), x, y, color, TgClientFonts.bodyScale());
   }

   private void drawTitleText(class_332 graphics, String text, int x, int y, int color) {
      this.drawText(graphics, TgClientFonts.title(text), x, y, color, TgClientFonts.titleScale());
   }

   private void drawText(class_332 graphics, class_2561 text, int x, int y, int color, float scale) {
      graphics.method_51448().pushMatrix();
      graphics.method_51448().translate((float)x, (float)y);
      graphics.method_51448().scale(scale, scale);
      graphics.method_51439(this.field_22787.field_1772, text, 0, 0, color, false);
      graphics.method_51448().popMatrix();
   }

   public boolean method_25402(class_11909 event, boolean bl) {
      double mouseX = (double)DisplaySpace.mouseX(event.comp_4798());
      double mouseY = (double)DisplaySpace.mouseY(event.comp_4799());
      int button = event.method_74245();
      if (button != 0) {
         return super.method_25402(event, bl);
      } else if (inside(mouseX, mouseY, this.panelX + this.panelWidth - 54, this.panelY + 18, 30, 30)) {
         this.method_25419();
         return true;
      } else {
         for(UIComponent input : this.inputs) {
            if (input.mouseClicked(new class_11909(mouseX, mouseY, event.comp_4800()), bl)) {
               return true;
            }
         }

         int actionY = this.panelY + 376;
         if (inside(mouseX, mouseY, this.editorX, actionY, this.editorWidth, 36)) {
            this.saveEditor();
            return true;
         } else if (inside(mouseX, mouseY, this.editorX, actionY + 46, (this.editorWidth - 10) / 2, 34)) {
            this.useCurrentPosition();
            this.rebuildInputs();
            return true;
         } else if (inside(mouseX, mouseY, this.editorX + (this.editorWidth + 10) / 2, actionY + 46, (this.editorWidth - 10) / 2, 34)) {
            this.useCurrentPosition();
            this.rebuildInputs();
            return true;
         } else {
            int listTop = this.panelY + 112;
            List<WaypointsModule.Waypoint> waypoints = this.module.getWaypoints();

            for(int i = 0; i < waypoints.size(); ++i) {
               int rowY = listTop + i * 58 - this.scroll;
               int buttonX = this.listX + this.listWidth - 116;
               WaypointsModule.Waypoint waypoint = (WaypointsModule.Waypoint)waypoints.get(i);
               if (inside(mouseX, mouseY, buttonX, rowY + 11, 36, 32)) {
                  this.module.setWaypointEnabled(waypoint.id, !waypoint.enabled);
                  return true;
               }

               if (inside(mouseX, mouseY, buttonX + 40, rowY + 11, 32, 32)) {
                  this.edit(waypoint);
                  return true;
               }

               if (inside(mouseX, mouseY, buttonX + 76, rowY + 11, 32, 32)) {
                  this.module.remove(waypoint.id);
                  if (waypoint.id.equals(this.selectedId)) {
                     this.useCurrentPosition();
                     this.rebuildInputs();
                  }

                  return true;
               }
            }

            return super.method_25402(event, bl);
         }
      }
   }

   private void edit(WaypointsModule.Waypoint waypoint) {
      this.selectedId = waypoint.id;
      this.name = waypoint.name;
      this.x = Double.toString(waypoint.x);
      this.y = Double.toString(waypoint.y);
      this.z = Double.toString(waypoint.z);
      this.dimension = waypoint.dimension;
      this.color = waypoint.color;
      this.error = "";
      this.rebuildInputs();
   }

   private void saveEditor() {
      String cleanName = WaypointsModule.cleanName(this.name);
      String cleanDimension = WaypointsModule.normalizeDimension(this.dimension);
      if (cleanName.isEmpty()) {
         this.error = "Enter a waypoint name.";
      } else if (cleanDimension.isEmpty()) {
         this.error = "Enter a dimension.";
      } else {
         try {
            double parsedX = Double.parseDouble(this.x.trim());
            double parsedY = Double.parseDouble(this.y.trim());
            double parsedZ = Double.parseDouble(this.z.trim());
            boolean enabled = true;
            if (this.selectedId != null) {
               enabled = (Boolean)this.module.getWaypoints().stream().filter((value) -> value.id.equals(this.selectedId)).findFirst().map((value) -> value.enabled).orElse(true);
            }

            WaypointsModule.Waypoint waypoint = this.selectedId == null ? this.module.create(cleanName, parsedX, parsedY, parsedZ, cleanDimension, this.color) : new WaypointsModule.Waypoint(this.selectedId, cleanName, parsedX, parsedY, parsedZ, cleanDimension, this.color, enabled);
            this.module.upsert(waypoint);
            this.useCurrentPosition();
            this.rebuildInputs();
         } catch (NumberFormatException var11) {
            this.error = "Coordinates must be valid numbers.";
         }

      }
   }

   public boolean method_25401(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
      int visibleHeight = this.panelHeight - 136;
      int maxScroll = Math.max(0, this.module.getWaypoints().size() * 58 - visibleHeight);
      this.scroll = Math.max(0, Math.min(maxScroll, this.scroll - (int)(verticalAmount * (double)28.0F)));
      return true;
   }

   public boolean method_25404(class_11908 event) {
      for(UIComponent input : this.inputs) {
         if (input.keyPressed(event)) {
            return true;
         }
      }

      if (event.comp_4795() == 256) {
         this.method_25419();
         return true;
      } else {
         return super.method_25404(event);
      }
   }

   public boolean method_25400(class_11905 event) {
      for(UIComponent input : this.inputs) {
         if (input.charTyped(event)) {
            return true;
         }
      }

      return super.method_25400(event);
   }

   public void method_25419() {
      this.field_22787.method_1507((class_437)null);
   }

   public boolean method_25421() {
      return false;
   }

   private static boolean inside(double mouseX, double mouseY, int x, int y, int width, int height) {
      return mouseX >= (double)x && mouseX <= (double)(x + width) && mouseY >= (double)y && mouseY <= (double)(y + height);
   }
}
