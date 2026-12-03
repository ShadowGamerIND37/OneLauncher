package pl.smpessentials.gui;

import java.util.List;
import net.minecraft.class_2561;
import net.minecraft.class_315;
import net.minecraft.class_332;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_7172;
import pl.smpessentials.Compat;

public class SettingTweaksScreen extends class_437 {
   public final class_437 parent;
   public List<class_7172<?>> options;
   public List<String> hints;

   public SettingTweaksScreen(class_437 parent) {
      super(class_2561.method_43470("Setting Tweaks"));
      this.parent = parent;
   }

   public int panelWidth() {
      return Math.min(380, this.field_22789 - 20);
   }

   public int panelX() {
      return (this.field_22789 - this.panelWidth()) / 2;
   }

   public int panelY() {
      return Math.max(10, (this.field_22790 - 210) / 2);
   }

   protected void method_25426() {
      class_315 settings = this.field_22787.field_1690;
      this.options = List.of(settings.method_41808(), settings.method_42474(), settings.method_42454(), settings.method_48974(), settings.method_42472(), settings.method_42453());
      this.hints = List.of("90 for the best experience", "2 for the best experience", "0% for the best experience", "5-10% for the best experience", "0% for the best experience", "0% for the best experience");
      int x = this.panelX() + 8;
      int y = this.panelY() + 30;

      for(int i = 0; i < this.options.size(); ++i) {
         this.method_37063(((class_7172)this.options.get(i)).method_18520(settings, x, y + i * 24, 170));
      }

      int buttonY = y + this.options.size() * 24 + 6;
      this.method_37063(class_4185.method_46430(class_2561.method_43470("Apply the best settings"), (button) -> this.applyBest()).method_46434(x, buttonY, 170, 20).method_46431());
      this.method_37063(class_4185.method_46430(class_2561.method_43470("Back"), (button) -> this.method_25419()).method_46434(this.panelX() + this.panelWidth() - 88, buttonY, 80, 20).method_46431());
   }

   public void applyBest() {
      class_315 settings = this.field_22787.field_1690;
      settings.method_41808().method_41748(90);
      settings.method_42474().method_41748(2);
      settings.method_42454().method_41748((double)0.0F);
      settings.method_48974().method_41748(0.1);
      settings.method_42472().method_41748((double)0.0F);
      settings.method_42453().method_41748((double)0.0F);
      settings.method_1640();
      Sounds.click();
      Compat.resizeGui();
      this.method_41843();
   }

   public boolean method_25421() {
      return false;
   }

   public void method_25420(class_332 graphics, int mouseX, int mouseY, float partialTick) {
      graphics.method_25294(0, 0, this.field_22789, this.field_22790, -1879048192);
   }

   public void method_25394(class_332 graphics, int mouseX, int mouseY, float partialTick) {
      int x = this.panelX();
      int y = this.panelY();
      int w = this.panelWidth();
      int h = 30 + this.options.size() * 24 + 34;
      Theme.panel(graphics, x, y, w, h, -267250407, -13880515);
      graphics.method_25294(x + 1, y + 1, x + w - 1, y + 24, -15065306);
      graphics.method_25294(x + 1, y + 24, x + w - 1, y + 25, -13880515);
      Draw.text(graphics, this.field_22793, "Setting Tweaks", x + 8, y + 8, -854793, false);

      for(int i = 0; i < this.hints.size(); ++i) {
         Draw.text(graphics, this.field_22793, Theme.trim(this.field_22793, (String)this.hints.get(i), w - 194), x + 186, y + 36 + i * 24, -7497819, false);
      }

      super.method_25394(graphics, mouseX, mouseY, partialTick);
   }

   public void method_25419() {
      this.field_22787.field_1690.method_1640();
      this.field_22787.method_29970(this.parent);
   }
}
