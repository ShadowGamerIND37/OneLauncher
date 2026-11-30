package net.tgclient.hud.mixin.client;

import java.util.Objects;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.layout.OwnNametagLayout;
import net.tgclient.hud.modules.impl.render.NametagIconModule;
import net.minecraft.class_1309;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_481;
import net.minecraft.class_490;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({class_490.class})
public class OwnNametagInventoryMixin {
   @Inject(
      method = {"method_2486"},
      at = {@At("HEAD")}
   )
   private static void tgclient$beginInventory(class_332 graphics, int x1, int y1, int x2, int y2, int size, float offset, float mouseX, float mouseY, class_1309 entity, CallbackInfo ci) {
      NametagIconModule.inventoryPreview = true;
   }

   @Inject(
      method = {"method_2486"},
      at = {@At("TAIL")}
   )
   private static void tgclient$inventoryName(class_332 graphics, int x1, int y1, int x2, int y2, int size, float offset, float mouseX, float mouseY, class_1309 entity, CallbackInfo ci) {
      NametagIconModule.inventoryPreview = false;
      class_310 mc = class_310.method_1551();
      if (entity == mc.field_1724 && NametagIconModule.showInInventory() && (mc.field_1755 instanceof class_490 || mc.field_1755 instanceof class_481)) {
         class_2561 name = NametagIconModule.withPing(entity.method_5476(), mc.field_1724);
         int width = mc.field_1772.method_27525(name);
         float scale = OwnNametagLayout.scale(width, x2 - x1);
         graphics.method_44379(x1, y1, x2, y2);
         graphics.method_51448().pushMatrix();

         try {
            graphics.method_51448().translate((float)(x1 + x2) / 2.0F, (float)y1 + 1.0F);
            graphics.method_51448().scale(scale, scale);
            int background = (int)(mc.field_1690.method_19343(0.25F) * 255.0F) << 24;
            int var10001 = -width / 2 - 2;
            int var10003 = (width + 1) / 2 + 2;
            Objects.requireNonNull(mc.field_1772);
            graphics.method_25294(var10001, -1, var10003, 9, background);
            graphics.method_51439(mc.field_1772, name, -width / 2, 0, -1, true);
         } finally {
            graphics.method_51448().popMatrix();
            graphics.method_44380();
         }

      }
   }
}
