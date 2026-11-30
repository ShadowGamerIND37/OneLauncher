package net.tgclient.hud.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.core.ModuleManager;
import net.tgclient.hud.modules.impl.render.FullbrightModule;
import net.minecraft.class_765;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Environment(EnvType.CLIENT)
@Mixin({class_765.class})
public abstract class LightmapTextureManagerMixin {
   @WrapOperation(
      method = {"method_3313"},
      at = {@At(
   value = "INVOKE",
   target = "Ljava/lang/Double;floatValue()F",
   ordinal = 1
)}
   )
   private float changeGamma(Double instance, Operation<Float> original) {
      return isFullbrightEnabled() ? getFullbrightStrength() : (Float)original.call(new Object[]{instance});
   }

   private static boolean isFullbrightEnabled() {
      ModuleManager mm = ModuleManager.getInstance();
      if (mm == null) {
         return false;
      } else {
         FullbrightModule fullbright = (FullbrightModule)mm.getModule(FullbrightModule.class);
         return fullbright != null && fullbright.isEnabled();
      }
   }

   private static float getFullbrightStrength() {
      ModuleManager mm = ModuleManager.getInstance();
      if (mm != null) {
         FullbrightModule fullbright = (FullbrightModule)mm.getModule(FullbrightModule.class);
         if (fullbright != null) {
            return fullbright.getStrength();
         }
      }

      return 10.0F;
   }
}
