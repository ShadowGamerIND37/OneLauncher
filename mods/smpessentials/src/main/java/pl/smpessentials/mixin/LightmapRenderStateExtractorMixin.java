package pl.smpessentials.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.class_1309;
import net.minecraft.class_765;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import pl.smpessentials.module.Modules;

@Mixin({class_765.class})
public abstract class LightmapRenderStateExtractorMixin {
   @ModifyExpressionValue(
      method = {"method_3313"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_746;method_6059(Lnet/minecraft/class_6880;)Z",
   ordinal = 0
)}
   )
   private boolean smpe$fullbright(boolean original) {
      return original || Modules.FULLBRIGHT.enabled;
   }

   @WrapOperation(
      method = {"method_3313"},
      at = {@At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_757;method_3174(Lnet/minecraft/class_1309;F)F"
)}
   )
   private float smpe$fullbrightScale(class_1309 entity, float partialTick, Operation<Float> original) {
      return Modules.FULLBRIGHT.enabled ? 1.0F : (Float)original.call(new Object[]{entity, partialTick});
   }
}
