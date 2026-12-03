package pl.smpessentials.mixin;

import net.minecraft.class_634;
import net.minecraft.class_7427;
import net.minecraft.class_7818;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({class_634.class})
public interface ClientPacketListenerAccessor {
   @Accessor("field_40799")
   class_7818 smpe$chatSession();

   @Invoker("method_47657")
   void smpe$setKeyPair(class_7427 var1);
}
