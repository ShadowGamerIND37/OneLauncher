package pl.smpessentials.mixin;

import java.util.List;
import net.minecraft.class_303;
import net.minecraft.class_338;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({class_338.class})
public interface ChatComponentAccessor {
   @Accessor("field_2061")
   List<class_303> smpe$allMessages();

   @Accessor("field_2064")
   List<class_303.class_7590> smpe$trimmedMessages();

   @Accessor("field_2066")
   int smpe$scroll();

   @Invoker("method_44752")
   int smpe$lineHeight();

   @Invoker("method_1811")
   int smpe$width();

   @Invoker("method_1814")
   double smpe$scale();

   @Invoker("method_44813")
   void smpe$refresh();
}
