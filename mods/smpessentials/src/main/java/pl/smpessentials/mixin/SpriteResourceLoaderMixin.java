package pl.smpessentials.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.List;
import java.util.Optional;
import net.minecraft.class_1011;
import net.minecraft.class_1079;
import net.minecraft.class_1084;
import net.minecraft.class_2960;
import net.minecraft.class_7677;
import net.minecraft.class_7764;
import net.minecraft.class_7771;
import net.minecraft.class_8684;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import pl.smpessentials.feature.TextureTweaks;

@Mixin({class_8684.class})
public interface SpriteResourceLoaderMixin {
   @WrapOperation(
      method = {"method_52851"},
      at = {@At(
   value = "NEW",
   target = "(Lnet/minecraft/class_2960;Lnet/minecraft/class_7771;Lnet/minecraft/class_1011;Ljava/util/Optional;Ljava/util/List;Ljava/util/Optional;)Lnet/minecraft/class_7764;"
)}
   )
   private static class_7764 smpe$animatedTotem(class_2960 name, class_7771 size, class_1011 image, Optional<class_1079> animation, List<class_7677.class_11554<?>> metadata, Optional<class_1084> texture, Operation<class_7764> original) {
      if (animation.isEmpty() && TextureTweaks.isTotem(name, image)) {
         class_1011 frames = TextureTweaks.totemFrames(image);
         image.close();
         return (class_7764)original.call(new Object[]{name, size, frames, Optional.of(TextureTweaks.totemAnimation()), metadata, texture});
      } else {
         return (class_7764)original.call(new Object[]{name, size, image, animation, metadata, texture});
      }
   }
}
