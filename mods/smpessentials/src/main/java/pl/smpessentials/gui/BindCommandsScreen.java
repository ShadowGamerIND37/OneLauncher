package pl.smpessentials.gui;

import net.minecraft.class_11908;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_342;
import net.minecraft.class_3675;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import pl.smpessentials.feature.BindCommands;

public class BindCommandsScreen extends class_437 {
   public final class_437 parent;
   public BindCommands.Binding listening;

   public BindCommandsScreen(class_437 parent) {
      super(class_2561.method_43470("Bind Commands"));
      this.parent = parent;
   }

   public int panelX() {
      return (this.field_22789 - this.panelWidth()) / 2;
   }

   public int panelWidth() {
      return Math.min(420, this.field_22789 - 20);
   }

   protected void method_25426() {
      BindCommands.ensureLoaded();
      int x = this.panelX() + 8;
      int y = 40;
      int w = this.panelWidth() - 16;

      for(BindCommands.Binding binding : BindCommands.BINDINGS) {
         class_342 box = new class_342(this.field_22793, x, y, w - 130, 18, class_2561.method_43470("Commands"));
         box.method_1880(512);
         box.method_1852(binding.commands);
         box.method_47404(class_2561.method_43470("/command; another message; @0"));
         box.method_1863((value) -> binding.commands = value);
         this.method_37063(box);
         String keyName = this.listening == binding ? "> Press a key <" : class_3675.method_15981(binding.key).method_27445().getString();
         this.method_37063(class_4185.method_46430(class_2561.method_43470(keyName), (button) -> {
            this.listening = binding;
            this.method_41843();
         }).method_46434(x + w - 126, y, 96, 18).method_46431());
         this.method_37063(class_4185.method_46430(class_2561.method_43470("X"), (button) -> {
            BindCommands.BINDINGS.remove(binding);
            BindCommands.save();
            this.method_41843();
         }).method_46434(x + w - 26, y, 26, 18).method_46431());
         y += 22;
      }

      this.method_37063(class_4185.method_46430(class_2561.method_43470("Add Command"), (button) -> {
         BindCommands.BINDINGS.add(new BindCommands.Binding());
         BindCommands.save();
         this.method_41843();
      }).method_46434(x, y + 4, 120, 20).method_46431());
      this.method_37063(class_4185.method_46430(class_2561.method_43470("Done"), (button) -> this.method_25419()).method_46434(x + w - 80, y + 4, 80, 20).method_46431());
   }

   public boolean method_25404(class_11908 event) {
      if (this.listening != null) {
         this.listening.key = event.method_74231() ? "key.keyboard.unknown" : class_3675.method_15985(event).method_1441();
         this.listening = null;
         BindCommands.save();
         this.method_41843();
         return true;
      } else {
         return super.method_25404(event);
      }
   }

   public boolean method_25421() {
      return false;
   }

   public void method_25420(class_332 graphics, int mouseX, int mouseY, float partialTick) {
      graphics.method_25294(0, 0, this.field_22789, this.field_22790, -1879048192);
   }

   public void method_25394(class_332 graphics, int mouseX, int mouseY, float partialTick) {
      int x = this.panelX();
      int h = 52 + BindCommands.BINDINGS.size() * 22 + 24;
      Theme.panel(graphics, x, 10, this.panelWidth(), h, -267250407, -13880515);
      Draw.text(graphics, this.field_22793, (String)"Bind Commands", x + 8, 18, -854793, false);
      Draw.text(graphics, this.field_22793, (String)"Separate with ;  •  @0 = last chat  •  $x $y $z ${x+1}", x + 8, 28, -7497819, false);
      super.method_25394(graphics, mouseX, mouseY, partialTick);
   }

   public void method_25419() {
      BindCommands.save();
      this.field_22787.method_29970(this.parent);
   }
}
