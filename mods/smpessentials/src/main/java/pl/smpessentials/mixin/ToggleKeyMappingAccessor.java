package pl.smpessentials.mixin;

import java.util.function.BooleanSupplier;
import net.minecraft.class_4666;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({class_4666.class})
public interface ToggleKeyMappingAccessor {
   @Accessor("field_21334")
   BooleanSupplier smpe$needsToggle();
}
