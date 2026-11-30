package net.tgclient.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.client.render.ShieldSkins;
import net.tgclient.client.render.SkinnedShieldRenderer;
import net.minecraft.class_10442;
import net.minecraft.class_10444;
import net.minecraft.class_10455;
import net.minecraft.class_10509;
import net.minecraft.class_10515;
import net.minecraft.class_11566;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_638;
import net.minecraft.class_811;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Environment(EnvType.CLIENT)
@Mixin({class_10455.class})
public class SpecialModelWrapperMixin {
   @Redirect(
      method = {"method_65584"},
      at = @At(
   value = "INVOKE",
   target = "Lnet/minecraft/class_10444$class_10446;method_65617(Lnet/minecraft/class_10515;Ljava/lang/Object;)V"
)
   )
   private void tgclientcore$skinHeldShield(class_10444.class_10446 layer, class_10515 renderer, Object argument, class_10444 state, class_1799 stack, class_10442 resolver, class_811 displayContext, class_638 level, class_11566 owner, int seed) {
      class_10515 chosen = renderer;
      if (renderer instanceof class_10509 shield) {
         if (this.tgclientcore$inHand(displayContext) && owner != null) {
            class_1309 var14 = owner.method_72393();
            if (var14 instanceof class_1657) {
               class_1657 player = (class_1657)var14;
               ShieldSkins.Skin skin = ShieldSkins.skinFor(player);
               if (skin != null) {
                  chosen = SkinnedShieldRenderer.of(shield, ((ShieldSpecialRendererAccessor)shield).tgclientcore$getModel(), skin);
               }
            }
         }
      }

      layer.method_65617(chosen, argument);
   }

   private boolean tgclientcore$inHand(class_811 displayContext) {
      return displayContext == class_811.field_4323 || displayContext == class_811.field_4320 || displayContext == class_811.field_4321 || displayContext == class_811.field_4322;
   }
}
