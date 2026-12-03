package pl.smpessentials.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.class_1294;
import net.minecraft.class_310;
import net.minecraft.class_4184;
import net.minecraft.class_5636;
import net.minecraft.class_638;
import net.minecraft.class_7285;
import net.minecraft.class_746;
import net.minecraft.class_758;
import net.minecraft.class_9779;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.smpessentials.module.Modules;

@Mixin({class_758.class})
public abstract class FogRendererMixin {
   @Inject(
      method = {"method_3211"},
      at = {@At(
   value = "FIELD",
   target = "Lnet/minecraft/class_7285;field_60582:F",
   opcode = 180,
   ordinal = 0
)}
   )
   private void smpe$clearFog(class_4184 camera, int renderDistance, class_9779 deltaTracker, float darken, class_638 level, CallbackInfoReturnable<Vector4f> cir, @Local class_7285 data) {
      smpe$clear(camera, data);
   }

   private static void smpe$clear(class_4184 camera, class_7285 data) {
      if (data != null && Modules.CLEAR_FOG.enabled && camera.method_19334() == class_5636.field_27888) {
         class_746 player = class_310.method_1551().field_1724;
         if (player == null || !player.method_6059(class_1294.field_5919) && !player.method_6059(class_1294.field_38092)) {
            float far = 1.0E7F;
            data.field_60582 = far;
            data.field_60584 = far;
            data.field_60583 = far;
            data.field_60585 = far;
         }
      }
   }
}
