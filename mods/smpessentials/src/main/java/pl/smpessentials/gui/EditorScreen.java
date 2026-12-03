package pl.smpessentials.gui;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import pl.smpessentials.Config;
import pl.smpessentials.SMPEssentials;
import pl.smpessentials.feature.HudRenderer;
import pl.smpessentials.module.HudModule;
import pl.smpessentials.module.Module;
import pl.smpessentials.module.Modules;

public class EditorScreen extends class_437 {
   public static final int GEAR_SIZE = 11;
   public static boolean open;
   public HudModule dragging;
   public boolean resizing;
   public int grabX;
   public int grabY;
   public int[] guideX;
   public int[] guideY;

   public EditorScreen() {
      super(class_2561.method_43470("SMP Essentials"));
   }

   public void method_49589() {
      super.method_49589();
      open = true;
   }

   public void method_25432() {
      super.method_25432();
      open = false;
      this.dragging = null;
      Config.save();
   }

   protected void method_25426() {
      this.method_37063(class_4185.method_46430(class_2561.method_43470("Mods"), (button) -> this.field_22787.method_29970(new ModulesScreen(this, (Module)null))).method_46434(this.field_22789 / 2 - 45, 6, 90, 20).method_46431());
   }

   public boolean method_25421() {
      return false;
   }

   public void method_25420(class_332 graphics, int mouseX, int mouseY, float partialTick) {
      graphics.method_25294(0, 0, this.field_22789, this.field_22790, 1342177280);
   }

   public int gearX(HudModule module) {
      int right = module.left(this.field_22789, true) + module.scaledWidth(true);
      return class_3532.method_15340(right - 5 - 1, 0, this.field_22789 - 11);
   }

   public int gearY(HudModule module) {
      return class_3532.method_15340(module.top(this.field_22790, true) - 5, 0, this.field_22790 - 11);
   }

   public HudModule gearAt(double mouseX, double mouseY) {
      for(int i = Modules.HUD.size() - 1; i >= 0; --i) {
         HudModule module = (HudModule)Modules.HUD.get(i);
         if (module.enabled && Theme.inside(mouseX, mouseY, this.gearX(module), this.gearY(module), 11, 11)) {
            return module;
         }
      }

      return null;
   }

   public HudModule moduleAt(double mouseX, double mouseY) {
      for(int i = Modules.HUD.size() - 1; i >= 0; --i) {
         HudModule module = (HudModule)Modules.HUD.get(i);
         if (module.enabled && !module.locked()) {
            int x = module.left(this.field_22789, true);
            int y = module.top(this.field_22790, true);
            if (Theme.inside(mouseX, mouseY, x - 2, y - 2, module.scaledWidth(true) + 4, module.scaledHeight(true) + 4)) {
               return module;
            }
         }
      }

      return null;
   }

   public static int[] snap(int start, int size, List<int[]> lines) {
      int threshold = 4;
      int[] edges = new int[]{start, start + size / 2, start + size};
      int bestDistance = threshold + 1;
      int bestStart = start;
      int bestLine = -1;

      for(int i = 0; i < lines.size(); ++i) {
         int line = ((int[])lines.get(i))[0];

         for(int e = 0; e < edges.length; ++e) {
            int distance = Math.abs(edges[e] - line);
            if (distance < bestDistance) {
               bestDistance = distance;
               bestStart = start + (line - edges[e]);
               bestLine = i;
            }
         }
      }

      return new int[]{bestStart, bestLine};
   }

   public boolean onHandle(HudModule module, double mouseX, double mouseY) {
      int right = module.left(this.field_22789, true) + module.scaledWidth(true);
      int bottom = module.top(this.field_22790, true) + module.scaledHeight(true);
      return mouseX >= (double)(right - 6) && mouseX <= (double)(right + 2) && mouseY >= (double)(bottom - 6) && mouseY <= (double)(bottom + 2);
   }

   public void method_25394(class_332 graphics, int mouseX, int mouseY, float partialTick) {
      HudModule gearHover = this.dragging == null ? this.gearAt((double)mouseX, (double)mouseY) : null;
      HudModule hovered = this.dragging != null ? this.dragging : (gearHover != null ? gearHover : this.moduleAt((double)mouseX, (double)mouseY));
      if (this.dragging != null && !this.resizing) {
         if (this.guideX != null) {
            int gx = class_3532.method_15340(this.guideX[0], 0, this.field_22789 - 1);
            graphics.method_25294(gx, this.guideX[1], gx + 1, this.guideX[2], -43521);
         }

         if (this.guideY != null) {
            int gy = class_3532.method_15340(this.guideY[0], 0, this.field_22790 - 1);
            graphics.method_25294(this.guideY[1], gy, this.guideY[2], gy + 1, -43521);
         }
      }

      for(HudModule module : Modules.HUD) {
         if (module.enabled && module.locked()) {
            HudRenderer.draw(graphics, module, true);
         }
      }

      Draw.stratum(graphics);

      for(HudModule module : Modules.HUD) {
         if (module.enabled && module.locked()) {
            int x = module.left(this.field_22789, true);
            int y = module.top(this.field_22790, true);
            int w = module.scaledWidth(true);
            int h = module.scaledHeight(true);
            graphics.method_25294(x, y, x + w, y + h, -2143272896);
            Theme.outline(graphics, x - 1, y - 1, w + 2, h + 2, -9803158);
         }
      }

      Draw.stratum(graphics);

      for(HudModule module : Modules.HUD) {
         if (module.enabled && !module.locked()) {
            HudRenderer.draw(graphics, module, true);
         }
      }

      Draw.stratum(graphics);

      for(HudModule module : Modules.HUD) {
         if (module.enabled) {
            int x = module.left(this.field_22789, true);
            int y = module.top(this.field_22790, true);
            int w = module.scaledWidth(true);
            int h = module.scaledHeight(true);
            if (module.locked()) {
               Theme.gear(graphics, this.gearX(module), this.gearY(module), 11, module == gearHover);
            } else {
               boolean hover = module == hovered;
               int color = hover ? -11559425 : -1862270977;
               if (hover) {
                  graphics.method_25294(x, y, x + w, y + h, 542088703);
               }

               Theme.outline(graphics, x - 1, y - 1, w + 2, h + 2, color);
               graphics.method_25294(x + w - 3, y + h - 3, x + w + 1, y + h + 1, color);
               Theme.gear(graphics, this.gearX(module), this.gearY(module), 11, module == gearHover);
            }
         }
      }

      if (hovered != null) {
         String var10000 = hovered.name;
         String label = var10000 + "  " + Math.round(hovered.scale * (double)100.0F) + "%";
         int x = hovered.left(this.field_22789, true);
         int y = hovered.top(this.field_22790, true);
         int labelX = class_3532.method_15340(x, 2, Math.max(2, this.field_22789 - this.field_22793.method_1727(label) - 2));
         int labelY = y >= 18 ? y - 17 : y + hovered.scaledHeight(true) + 3;
         Draw.text(graphics, this.field_22793, label, labelX, labelY, -854793, true);
      }

      String moveHint = "Drag to move, drag the corner or scroll to resize";
      String settingsHint = "Click the gear on an element for its settings";
      int hintWidth = Math.max(this.field_22793.method_1727(moveHint), this.field_22793.method_1727(settingsHint)) + 8;
      graphics.method_25294(this.field_22789 / 2 - hintWidth / 2, 29, this.field_22789 / 2 + hintWidth / 2, 51, 1879048192);
      Draw.centered(graphics, this.field_22793, moveHint, this.field_22789 / 2, 31, -7497819);
      Draw.centered(graphics, this.field_22793, settingsHint, this.field_22789 / 2, 41, -7497819);
      Draw.stratum(graphics);
      super.method_25394(graphics, mouseX, mouseY, partialTick);
   }

   public boolean method_25402(class_11909 event, boolean doubleClick) {
      if (super.method_25402(event, doubleClick)) {
         return true;
      } else if (event.method_74245() != 0) {
         return false;
      } else {
         HudModule gear = this.gearAt(event.comp_4798(), event.comp_4799());
         if (gear != null) {
            Sounds.click();
            this.field_22787.method_29970(new ModulesScreen(this, gear));
            return true;
         } else {
            HudModule module = this.moduleAt(event.comp_4798(), event.comp_4799());
            if (module == null) {
               return false;
            } else {
               this.dragging = module;
               this.resizing = this.onHandle(module, event.comp_4798(), event.comp_4799());
               this.grabX = (int)Math.round(event.comp_4798()) - module.left(this.field_22789, true);
               this.grabY = (int)Math.round(event.comp_4799()) - module.top(this.field_22790, true);
               Sounds.pick();
               return true;
            }
         }
      }
   }

   public boolean method_25403(class_11909 event, double dragX, double dragY) {
      if (this.dragging == null) {
         return super.method_25403(event, dragX, dragY);
      } else {
         int left = this.dragging.left(this.field_22789, true);
         int top = this.dragging.top(this.field_22790, true);
         if (this.resizing) {
            double byWidth = (event.comp_4798() - (double)left) / (double)Math.max(1, this.dragging.width(true));
            double byHeight = (event.comp_4799() - (double)top) / (double)Math.max(1, this.dragging.height(true));
            double scale = class_3532.method_15350(Math.max(byWidth, byHeight), (double)0.5F, (double)3.0F);
            this.dragging.scale = (double)Math.round(scale * (double)20.0F) / (double)20.0F;
            this.dragging.moveTo(left, top, this.field_22789, this.field_22790, true);
            return true;
         } else {
            int w = this.dragging.scaledWidth(true);
            int h = this.dragging.scaledHeight(true);
            int newLeft = (int)Math.round(event.comp_4798()) - this.grabX;
            int newTop = (int)Math.round(event.comp_4799()) - this.grabY;
            List<int[]> xLines = new ArrayList();
            List<int[]> yLines = new ArrayList();
            xLines.add(new int[]{0, 0, this.field_22790});
            xLines.add(new int[]{this.field_22789 / 2, 0, this.field_22790});
            xLines.add(new int[]{this.field_22789, 0, this.field_22790});
            yLines.add(new int[]{0, 0, this.field_22789});
            yLines.add(new int[]{this.field_22790 / 2, 0, this.field_22789});
            yLines.add(new int[]{this.field_22790, 0, this.field_22789});

            for(HudModule other : Modules.HUD) {
               if (other != this.dragging && other.enabled) {
                  int ox = other.left(this.field_22789, true);
                  int oy = other.top(this.field_22790, true);
                  int ow = other.scaledWidth(true);
                  int oh = other.scaledHeight(true);
                  int spanTop = Math.min(oy, newTop);
                  int spanBottom = Math.max(oy + oh, newTop + h);
                  int spanLeft = Math.min(ox, newLeft);
                  int spanRight = Math.max(ox + ow, newLeft + w);
                  xLines.add(new int[]{ox, spanTop, spanBottom});
                  xLines.add(new int[]{ox + ow / 2, spanTop, spanBottom});
                  xLines.add(new int[]{ox + ow, spanTop, spanBottom});
                  yLines.add(new int[]{oy, spanLeft, spanRight});
                  yLines.add(new int[]{oy + oh / 2, spanLeft, spanRight});
                  yLines.add(new int[]{oy + oh, spanLeft, spanRight});
                  xLines.add(new int[]{ox - 2, spanTop, spanBottom});
                  xLines.add(new int[]{ox + ow + 2, spanTop, spanBottom});
                  yLines.add(new int[]{oy - 2, spanLeft, spanRight});
                  yLines.add(new int[]{oy + oh + 2, spanLeft, spanRight});
               }
            }

            int[] snappedX = snap(newLeft, w, xLines);
            int[] snappedY = snap(newTop, h, yLines);
            this.guideX = snappedX[1] < 0 ? null : (int[])xLines.get(snappedX[1]);
            this.guideY = snappedY[1] < 0 ? null : (int[])yLines.get(snappedY[1]);
            this.dragging.moveTo(snappedX[0], snappedY[0], this.field_22789, this.field_22790, true);
            return true;
         }
      }
   }

   public boolean method_25406(class_11909 event) {
      if (this.dragging != null && event.method_74245() == 0) {
         this.dragging = null;
         this.resizing = false;
         Sounds.drop();
         return true;
      } else {
         return super.method_25406(event);
      }
   }

   public boolean method_25401(double mouseX, double mouseY, double scrollX, double scrollY) {
      HudModule module = this.moduleAt(mouseX, mouseY);
      if (module != null && scrollY != (double)0.0F) {
         double centerX = (double)module.left(this.field_22789, true) + (double)module.scaledWidth(true) / (double)2.0F;
         double centerY = (double)module.top(this.field_22790, true) + (double)module.scaledHeight(true) / (double)2.0F;
         double scale = class_3532.method_15350(module.scale + Math.signum(scrollY) * 0.1, (double)0.5F, (double)3.0F);
         double rounded = (double)Math.round(scale * (double)20.0F) / (double)20.0F;
         if (rounded != module.scale) {
            Sounds.tick();
         }

         module.scale = rounded;
         int newLeft = (int)Math.round(centerX - (double)module.scaledWidth(true) / (double)2.0F);
         int newTop = (int)Math.round(centerY - (double)module.scaledHeight(true) / (double)2.0F);
         module.moveTo(newLeft, newTop, this.field_22789, this.field_22790, true);
         return true;
      } else {
         return super.method_25401(mouseX, mouseY, scrollX, scrollY);
      }
   }

   public boolean method_25404(class_11908 event) {
      if (SMPEssentials.openKey.method_1417(event)) {
         this.method_25419();
         return true;
      } else {
         return super.method_25404(event);
      }
   }
}
