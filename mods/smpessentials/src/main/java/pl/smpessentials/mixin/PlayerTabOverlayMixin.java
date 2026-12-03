package pl.smpessentials.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_355;
import net.minecraft.class_640;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.smpessentials.feature.TierTagger;
import pl.smpessentials.gui.Draw;
import pl.smpessentials.module.Modules;

@Mixin({class_355.class})
public abstract class PlayerTabOverlayMixin {
   @ModifyConstant(
      method = {"method_1919"},
      constant = {@Constant(
   intValue = 13
)}
   )
   private int smpe$widerPing(int original) {
      return Modules.TAB_PING.enabled ? original + 14 : original;
   }

   @Inject(
      method = {"method_1923"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void smpe$pingNumber(class_332 graphics, int width, int x, int y, class_640 info, CallbackInfo ci) {
      if (Modules.TAB_PING.enabled) {
         ci.cancel();
         int latency = info.method_2959();
         String text = latency + "ms";
         int color = -1;
         if (Modules.TAB_PING_COLOR.value) {
            color = latency < 0 ? -5592406 : (latency < 150 ? -11141291 : (latency < 300 ? -171 : (latency < 600 ? -22016 : -43691)));
         }

         class_327 font = class_310.method_1551().field_1772;
         float scale = 0.75F;
         Draw.push(graphics);
         Draw.translate(graphics, (float)(x + width - 1) - (float)font.method_1727(text) * scale, (float)(y + 1));
         Draw.scale(graphics, scale, scale);
         Draw.text(graphics, font, (String)text, 0, 0, color, true);
         Draw.pop(graphics);
      }
   }

   @ModifyReturnValue(
      method = {"method_1918"},
      at = {@At("RETURN")}
   )
   private class_2561 smpe$tierInTab(class_2561 original, class_640 info) {
      return Modules.TIER_TAGGER.enabled && Modules.TIER_TAB.value ? TierTagger.prepend(info.method_2966().id(), original) : original;
   }
}
