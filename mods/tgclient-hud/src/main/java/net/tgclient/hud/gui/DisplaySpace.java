package net.tgclient.hud.gui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.gui.screens.ClickGUIScreen;
import net.tgclient.hud.gui.screens.ModuleConfigScreen;
import net.tgclient.hud.input.ClientPreferences;
import net.minecraft.class_1041;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;

@Environment(EnvType.CLIENT)
public final class DisplaySpace {
   private DisplaySpace() {
   }

   public static int width() {
      class_1041 window = class_310.method_1551().method_22683();
      return Math.max(1, Math.round((float)window.method_4489() / renderScale()));
   }

   public static int height() {
      class_1041 window = class_310.method_1551().method_22683();
      return Math.max(1, Math.round((float)window.method_4506() / renderScale()));
   }

   public static int mouseX(double guiMouseX) {
      return (int)Math.round(guiMouseX * (double)guiScale() / (double)renderScale());
   }

   public static int mouseY(double guiMouseY) {
      return (int)Math.round(guiMouseY * (double)guiScale() / (double)renderScale());
   }

   public static int mouseDelta(double guiDelta) {
      return (int)Math.round(guiDelta * (double)guiScale() / (double)renderScale());
   }

   public static void push(class_332 graphics) {
      float invScale = renderScale() / guiScale();
      graphics.method_51448().pushMatrix();
      graphics.method_51448().scale(invScale, invScale);
   }

   public static void pop(class_332 graphics) {
      graphics.method_51448().popMatrix();
   }

   public static float nativeTextCompensationScale() {
      return guiScale() / renderScale();
   }

   public static void enableScissor(class_332 graphics, int x1, int y1, int x2, int y2) {
      graphics.method_44379(x1, y1, x2, y2);
   }

   public static void disableScissor(class_332 graphics) {
      graphics.method_44380();
   }

   public static class_2960 texture(class_2960 highDensityTexture) {
      if (renderScale() > 1.0F) {
         return highDensityTexture;
      } else {
         String path = highDensityTexture.method_12832();
         int extension = path.lastIndexOf(46);
         String standardDensityPath = extension >= 0 ? path.substring(0, extension) + "_1x" + path.substring(extension) : path + "_1x";
         return class_2960.method_60655(highDensityTexture.method_12836(), standardDensityPath);
      }
   }

   private static float guiScale() {
      class_1041 window = class_310.method_1551().method_22683();
      return Math.max(1.0F, (float)window.method_4495());
   }

   public static float pixelScale() {
      return renderScale();
   }

   private static float renderScale() {
      class_1041 window = class_310.method_1551().method_22683();
      float scaleX = (float)Math.max(1, window.method_4489()) / 1920.0F;
      float scaleY = (float)Math.max(1, window.method_4506()) / 1080.0F;
      float continuousScale = Math.min(scaleX, scaleY);
      boolean menu = class_310.method_1551().field_1755 instanceof ClickGUIScreen || class_310.method_1551().field_1755 instanceof ModuleConfigScreen;
      float preference = menu ? (float)ClientPreferences.number("menu_scale", (double)1.0F, (double)0.75F, (double)1.5F) : 1.0F;
      return Math.max(1.0F, (float)Math.round(continuousScale)) * preference;
   }
}
