package pl.smpessentials.gui;

import net.minecraft.class_1109;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_3417;

public class Sounds {
   public static void play(float pitch, float volume) {
      class_310.method_1551().method_1483().method_4873(class_1109.method_4757((class_3414)class_3417.field_15015.comp_349(), pitch, volume));
   }

   public static void click() {
      play(1.0F, 0.25F);
   }

   public static void toggle(boolean on) {
      play(on ? 1.3F : 0.85F, 0.25F);
   }

   public static void tick() {
      play(1.7F, 0.12F);
   }

   public static void pick() {
      play(1.5F, 0.15F);
   }

   public static void drop() {
      play(1.15F, 0.15F);
   }
}
