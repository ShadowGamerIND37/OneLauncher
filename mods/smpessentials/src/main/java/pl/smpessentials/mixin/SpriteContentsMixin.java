package pl.smpessentials.mixin;

import java.util.List;
import java.util.Optional;
import net.minecraft.class_1011;
import net.minecraft.class_1079;
import net.minecraft.class_1084;
import net.minecraft.class_2960;
import net.minecraft.class_7677;
import net.minecraft.class_7764;
import net.minecraft.class_7771;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.smpessentials.feature.TextureTweaks;

@Mixin({class_7764.class})
public abstract class SpriteContentsMixin {
   @Inject(
      method = {"<init>(Lnet/minecraft/class_2960;Lnet/minecraft/class_7771;Lnet/minecraft/class_1011;Ljava/util/Optional;Ljava/util/List;Ljava/util/Optional;)V"},
      at = {@At("RETURN")}
   )
   private void smpe$tweak(class_2960 name, class_7771 size, class_1011 image, Optional<class_1079> animation, List<class_7677.class_11554<?>> metadata, Optional<class_1084> texture, CallbackInfo ci) {
      TextureTweaks.apply(name, image);
   }
}
