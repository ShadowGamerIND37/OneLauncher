package net.tgclient.hud.modules.impl.render;

import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.modules.Category;
import net.tgclient.hud.modules.Module;
import net.tgclient.hud.modules.settings.BooleanSetting;
import net.tgclient.hud.modules.settings.ColorSetting;
import net.minecraft.class_1297;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class HitboxModule extends Module {
   private final ColorSetting boxColor = (ColorSetting)this.register(new ColorSetting("box_color", "Hitbox color", 255, 255, 255, 255));
   private final ColorSetting eyeHeightColor = (ColorSetting)this.register(new ColorSetting("eye_height_color", "Eye height indicator color", 255, 0, 0, 255));
   private final ColorSetting lookDirColor = (ColorSetting)this.register(new ColorSetting("look_dir_color", "Look direction line color", 0, 0, 255, 255));
   private final BooleanSetting showEyeHeight = (BooleanSetting)this.register(new BooleanSetting("show_eye_height", "Show eye height indicator", true));
   private final BooleanSetting showLookVector = (BooleanSetting)this.register(new BooleanSetting("show_look_vector", "Show look direction line", true));

   public HitboxModule() {
      super("Hitbox", "Customizable entity hitbox rendering (F3+B)", Category.RENDER);
      ColorSetting var10000 = this.eyeHeightColor;
      BooleanSetting var10001 = this.showEyeHeight;
      Objects.requireNonNull(var10001);
      var10000.visibleWhen(var10001::getValue);
      var10000 = this.lookDirColor;
      var10001 = this.showLookVector;
      Objects.requireNonNull(var10001);
      var10000.visibleWhen(var10001::getValue);
   }

   protected void onEnable() {
      this.sendMessage("Hitbox customization enabled - use F3+B to toggle hitboxes");
   }

   public void renderCustomHitbox(class_4587 poseStack, class_4588 vertices, class_1297 entity, float tickDelta) {
      class_238 box = entity.method_5829().method_989(-entity.method_23317(), -entity.method_23318(), -entity.method_23321());
      float r = (float)this.boxColor.getRed() / 255.0F;
      float g = (float)this.boxColor.getGreen() / 255.0F;
      float b = (float)this.boxColor.getBlue() / 255.0F;
      float a = (float)this.boxColor.getAlpha() / 255.0F;
      Matrix4f matrix = poseStack.method_23760().method_23761();
      this.drawBoxOutline(vertices, matrix, box, r, g, b, a);
      if ((Boolean)this.showEyeHeight.getValue()) {
         float eyeR = (float)this.eyeHeightColor.getRed() / 255.0F;
         float eyeG = (float)this.eyeHeightColor.getGreen() / 255.0F;
         float eyeB = (float)this.eyeHeightColor.getBlue() / 255.0F;
         float eyeA = (float)this.eyeHeightColor.getAlpha() / 255.0F;
         double eyeHeight = (double)entity.method_5751();
         float minX = (float)box.field_1323;
         float maxX = (float)box.field_1320;
         float minZ = (float)box.field_1321;
         float maxZ = (float)box.field_1324;
         this.drawLine(vertices, matrix, minX, (float)eyeHeight, minZ, maxX, (float)eyeHeight, minZ, eyeR, eyeG, eyeB, eyeA);
         this.drawLine(vertices, matrix, minX, (float)eyeHeight, maxZ, maxX, (float)eyeHeight, maxZ, eyeR, eyeG, eyeB, eyeA);
         this.drawLine(vertices, matrix, minX, (float)eyeHeight, minZ, minX, (float)eyeHeight, maxZ, eyeR, eyeG, eyeB, eyeA);
         this.drawLine(vertices, matrix, maxX, (float)eyeHeight, minZ, maxX, (float)eyeHeight, maxZ, eyeR, eyeG, eyeB, eyeA);
      }

      if ((Boolean)this.showLookVector.getValue()) {
         float lookR = (float)this.lookDirColor.getRed() / 255.0F;
         float lookG = (float)this.lookDirColor.getGreen() / 255.0F;
         float lookB = (float)this.lookDirColor.getBlue() / 255.0F;
         float lookA = (float)this.lookDirColor.getAlpha() / 255.0F;
         double eyeHeight = (double)entity.method_5751();
         class_243 look = entity.method_5828(tickDelta);
         this.drawLine(vertices, matrix, 0.0F, (float)eyeHeight, 0.0F, (float)(look.field_1352 * (double)2.0F), (float)(eyeHeight + look.field_1351 * (double)2.0F), (float)(look.field_1350 * (double)2.0F), lookR, lookG, lookB, lookA);
      }

   }

   private void drawBoxOutline(class_4588 vertices, Matrix4f matrix, class_238 box, float r, float g, float b, float a) {
      float minX = (float)box.field_1323;
      float minY = (float)box.field_1322;
      float minZ = (float)box.field_1321;
      float maxX = (float)box.field_1320;
      float maxY = (float)box.field_1325;
      float maxZ = (float)box.field_1324;
      this.drawLine(vertices, matrix, minX, minY, minZ, maxX, minY, minZ, r, g, b, a);
      this.drawLine(vertices, matrix, minX, minY, minZ, minX, minY, maxZ, r, g, b, a);
      this.drawLine(vertices, matrix, maxX, minY, minZ, maxX, minY, maxZ, r, g, b, a);
      this.drawLine(vertices, matrix, minX, minY, maxZ, maxX, minY, maxZ, r, g, b, a);
      this.drawLine(vertices, matrix, minX, maxY, minZ, maxX, maxY, minZ, r, g, b, a);
      this.drawLine(vertices, matrix, minX, maxY, minZ, minX, maxY, maxZ, r, g, b, a);
      this.drawLine(vertices, matrix, maxX, maxY, minZ, maxX, maxY, maxZ, r, g, b, a);
      this.drawLine(vertices, matrix, minX, maxY, maxZ, maxX, maxY, maxZ, r, g, b, a);
      this.drawLine(vertices, matrix, minX, minY, minZ, minX, maxY, minZ, r, g, b, a);
      this.drawLine(vertices, matrix, maxX, minY, minZ, maxX, maxY, minZ, r, g, b, a);
      this.drawLine(vertices, matrix, minX, minY, maxZ, minX, maxY, maxZ, r, g, b, a);
      this.drawLine(vertices, matrix, maxX, minY, maxZ, maxX, maxY, maxZ, r, g, b, a);
   }

   private void drawLine(class_4588 vertices, Matrix4f matrix, float x1, float y1, float z1, float x2, float y2, float z2, float r, float g, float b, float a) {
      float dx = x2 - x1;
      float dy = y2 - y1;
      float dz = z2 - z1;
      float len = (float)Math.sqrt((double)(dx * dx + dy * dy + dz * dz));
      if (len > 0.0F) {
         dx /= len;
         dy /= len;
         dz /= len;
      }

      vertices.method_22918(matrix, x1, y1, z1).method_22915(r, g, b, a).method_22914(dx, dy, dz).method_75298(1.0F);
      vertices.method_22918(matrix, x2, y2, z2).method_22915(r, g, b, a).method_22914(dx, dy, dz).method_75298(1.0F);
   }

   public int getBoxColorARGB() {
      return this.boxColor.getAlpha() << 24 | this.boxColor.getRed() << 16 | this.boxColor.getGreen() << 8 | this.boxColor.getBlue();
   }

   public int getEyeHeightColorARGB() {
      return this.eyeHeightColor.getAlpha() << 24 | this.eyeHeightColor.getRed() << 16 | this.eyeHeightColor.getGreen() << 8 | this.eyeHeightColor.getBlue();
   }

   public int getLookDirColorARGB() {
      return this.lookDirColor.getAlpha() << 24 | this.lookDirColor.getRed() << 16 | this.lookDirColor.getGreen() << 8 | this.lookDirColor.getBlue();
   }

   public boolean shouldShowEyeHeight() {
      return (Boolean)this.showEyeHeight.getValue();
   }

   public boolean shouldShowLookVector() {
      return (Boolean)this.showLookVector.getValue();
   }

   public float getBoxColorR() {
      return (float)this.boxColor.getRed() / 255.0F;
   }

   public float getBoxColorG() {
      return (float)this.boxColor.getGreen() / 255.0F;
   }

   public float getBoxColorB() {
      return (float)this.boxColor.getBlue() / 255.0F;
   }
}
