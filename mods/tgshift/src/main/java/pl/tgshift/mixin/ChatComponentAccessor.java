package pl.tgshift.mixin;

import java.util.List;
import net.minecraft.class_303;
import net.minecraft.class_338;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({class_338.class})
public interface ChatComponentAccessor {
   @Accessor("field_2061")
   List<class_303> tgshift$allMessages();

   @Accessor("field_2064")
   List<class_303.class_7590> tgshift$trimmedMessages();

   @Accessor("field_2066")
   int tgshift$scroll();

   @Invoker("method_44752")
   int tgshift$lineHeight();

   @Invoker("method_1811")
   int tgshift$width();

   @Invoker("method_1814")
   double tgshift$scale();

   @Invoker("method_44813")
   void tgshift$refresh();
}
