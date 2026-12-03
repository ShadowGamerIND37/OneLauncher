package pl.tgshift.mixin;

import net.minecraft.class_1309;
import net.minecraft.class_1799;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({class_1309.class})
public interface LivingEntityAccessor {
   @Accessor("field_6277")
   void tgshift$setUseItem(class_1799 var1);

   @Accessor("field_6222")
   void tgshift$setUseItemRemaining(int var1);
}
