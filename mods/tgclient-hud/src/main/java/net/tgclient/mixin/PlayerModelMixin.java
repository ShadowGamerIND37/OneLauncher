package net.tgclient.mixin;

import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.client.render.CosmeticsStateHolder;
import net.minecraft.class_10055;
import net.minecraft.class_591;
import net.minecraft.class_630;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin({class_591.class})
public abstract class PlayerModelMixin {
   private static void setRotation(float[] degrees, class_630... parts) {
      float x = (float)Math.toRadians((double)degrees[0]);
      float y = (float)Math.toRadians((double)degrees[1]);
      float z = (float)Math.toRadians((double)degrees[2]);

      for(class_630 part : parts) {
         part.field_3654 = x;
         part.field_3675 = y;
         part.field_3674 = z;
      }

   }

   @Inject(
      method = {"method_62110"},
      at = {@At("TAIL")}
   )
   private void tgclientcore$applyEmotePose(class_10055 state, CallbackInfo ci) {
      Map<String, float[]> pose = ((CosmeticsStateHolder)state).tgclientcore$getEmotePose();
      if (pose != null) {
         class_591 self = (class_591)(Object)this;

         for(Map.Entry<String, float[]> entry : pose.entrySet()) {
            float[] rot = (float[])entry.getValue();
            switch ((String)entry.getKey()) {
               case "head":
                  setRotation(rot, self.field_3398, self.field_3394);
                  break;
               case "body":
                  setRotation(rot, self.field_3391, self.field_3483);
                  break;
               case "leftArm":
                  setRotation(rot, self.field_27433, self.field_3484);
                  break;
               case "rightArm":
                  setRotation(rot, self.field_3401, self.field_3486);
                  break;
               case "leftLeg":
                  setRotation(rot, self.field_3397, self.field_3482);
                  break;
               case "rightLeg":
                  setRotation(rot, self.field_3392, self.field_3479);
            }
         }

      }
   }
}
