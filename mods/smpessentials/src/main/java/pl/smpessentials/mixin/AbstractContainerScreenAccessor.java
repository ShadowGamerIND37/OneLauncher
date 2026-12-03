package pl.smpessentials.mixin;

import net.minecraft.class_1713;
import net.minecraft.class_1735;
import net.minecraft.class_465;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({class_465.class})
public interface AbstractContainerScreenAccessor {
   @Invoker("method_2383")
   void smpe$slotClicked(class_1735 var1, int var2, int var3, class_1713 var4);

   @Invoker("method_64240")
   class_1735 smpe$getHoveredSlot(double var1, double var3);

   @Accessor("field_2794")
   boolean smpe$isQuickCrafting();

   @Accessor("field_2794")
   void smpe$setQuickCrafting(boolean var1);

   @Accessor("field_2778")
   int smpe$getQuickCraftingButton();

   @Accessor("field_2798")
   void smpe$setSkipNextRelease(boolean var1);
}
