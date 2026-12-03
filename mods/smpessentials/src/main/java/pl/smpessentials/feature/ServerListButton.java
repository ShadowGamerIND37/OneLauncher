package pl.smpessentials.feature;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_339;
import net.minecraft.class_4185;
import net.minecraft.class_433;
import net.minecraft.class_437;
import net.minecraft.class_500;
import net.minecraft.class_8662;
import pl.smpessentials.mixin.PauseScreenAccessor;
import pl.smpessentials.module.Modules;

public class ServerListButton {
   public static void afterInit(class_310 minecraft, class_437 screen, int width, int height) {
      if (screen instanceof class_433 pause) {
         if (Modules.SERVER_LIST.enabled && pause.method_53558()) {
            class_2561 label = class_2561.method_43470("Server List");
            class_4185.class_4241 press = (button) -> minecraft.method_29970(new class_500(screen));
            List<class_339> row = iconRow(screen);
            if (row.isEmpty()) {
               class_4185 disconnect = ((PauseScreenAccessor)pause).smpe$getDisconnectButton();
               if (disconnect == null) {
                  return;
               }

               int gap = 4;
               int x = disconnect.method_46426();
               int y = disconnect.method_46427();
               int fullWidth = disconnect.method_25368();
               class_4185.class_7840 builder = class_4185.method_46430(label, press);
               if (y + 24 + disconnect.method_25364() <= height - 2) {
                  disconnect.method_46419(y + 24);
                  Screens.getButtons(screen).add(builder.method_46434(x, y, fullWidth, 20).method_46431());
                  return;
               }

               int half = (fullWidth - gap) / 2;
               disconnect.method_46421(x + half + gap);
               disconnect.method_25358(fullWidth - half - gap);
               Screens.getButtons(screen).add(builder.method_46434(x, y, half, 20).method_46431());
               return;
            }

            int size = 20;
            class_339 last = (class_339)row.get(row.size() - 1);
            int spacing = row.size() > 1 ? ((class_339)row.get(1)).method_46426() - ((class_339)row.get(0)).method_46426() - ((class_339)row.get(0)).method_25368() : 4;
            int shift = (spacing + size) / 2;

            for(class_339 widget : row) {
               widget.method_46421(widget.method_46426() - shift);
            }

            class_8662 icon = class_8662.method_52723(label, press, true).method_52726(size, size).method_52727(class_2960.method_60655("smpessentials", "pause_menu/server_list"), 15, 15).method_73393().method_52724();
            icon.method_48229(last.method_46426() + last.method_25368() + spacing, last.method_46427());
            Screens.getButtons(screen).add(icon);
            return;
         }
      }

   }

   public static List<class_339> iconRow(class_437 screen) {
      List<class_339> icons = new ArrayList();

      for(class_339 widget : Screens.getButtons(screen)) {
         if (widget instanceof class_8662 && widget.method_25368() <= 24 && widget.field_22764) {
            icons.add(widget);
         }
      }

      List<class_339> best = new ArrayList();

      for(class_339 candidate : icons) {
         List<class_339> same = new ArrayList();

         for(class_339 other : icons) {
            if (other.method_46427() == candidate.method_46427()) {
               same.add(other);
            }
         }

         if (same.size() > best.size()) {
            best = same;
         }
      }

      best.sort(Comparator.comparingInt(class_339::method_46426));
      return best;
   }
}
