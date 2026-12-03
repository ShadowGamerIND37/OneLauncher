package pl.smpessentials.mixin;

import net.minecraft.class_1702;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({class_1702.class})
public interface FoodDataAccessor {
   @Accessor("field_7752")
   float smpe$getExhaustionLevel();

   @Accessor("field_7752")
   void smpe$setExhaustionLevel(float var1);
}
