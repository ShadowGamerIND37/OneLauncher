package pl.smpessentials.gui;

import net.minecraft.class_10799;
import net.minecraft.class_1799;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_327;
import net.minecraft.class_332;

public class Draw {
   public static void text(class_332 graphics, class_327 font, String text, int x, int y, int color, boolean shadow) {
      graphics.method_51433(font, text, x, y, color, shadow);
   }

   public static void centered(class_332 graphics, class_327 font, String text, int x, int y, int color) {
      graphics.method_25300(font, text, x, y, color);
   }

   public static void sprite(class_332 graphics, class_2960 sprite, int x, int y, int w, int h) {
      graphics.method_52706(class_10799.field_56883, sprite, x, y, w, h);
   }

   public static void sprite(class_332 graphics, class_2960 sprite, int x, int y, int w, int h, int color) {
      graphics.method_52707(class_10799.field_56883, sprite, x, y, w, h, color);
   }

   public static void blit(class_332 graphics, class_2960 texture, int x, int y, float u, float v, int w, int h, int textureWidth, int textureHeight, int color) {
      graphics.method_25291(class_10799.field_56883, texture, x, y, u, v, w, h, textureWidth, textureHeight, color);
   }

   public static void crosshairPixel(class_332 graphics, class_2960 sprite, int x, int y) {
      graphics.method_52706(class_10799.field_56890, sprite, x, y, 1, 1);
   }

   public static void item(class_332 graphics, class_1799 stack, int x, int y) {
      graphics.method_51445(stack, x, y);
   }

   public static void realItem(class_332 graphics, class_1799 stack, int x, int y) {
      graphics.method_51427(stack, x, y);
   }

   public static void decorations(class_332 graphics, class_327 font, class_1799 stack, int x, int y) {
      graphics.method_51431(font, stack, x, y);
   }

   public static void decorations(class_332 graphics, class_327 font, class_1799 stack, int x, int y, String label) {
      graphics.method_51432(font, stack, x, y, label);
   }

   public static void text(class_332 graphics, class_327 font, class_2561 text, int x, int y, int color, boolean shadow) {
      graphics.method_51439(font, text, x, y, color, shadow);
   }

   public static void push(class_332 graphics) {
      graphics.method_51448().pushMatrix();
   }

   public static void pop(class_332 graphics) {
      graphics.method_51448().popMatrix();
   }

   public static void translate(class_332 graphics, float x, float y) {
      graphics.method_51448().translate(x, y);
   }

   public static void scale(class_332 graphics, float x, float y) {
      graphics.method_51448().scale(x, y);
   }

   public static void stratum(class_332 graphics) {
      graphics.method_71048();
   }
}
