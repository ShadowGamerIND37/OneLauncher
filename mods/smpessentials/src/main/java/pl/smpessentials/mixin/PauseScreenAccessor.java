package pl.smpessentials.mixin;

import net.minecraft.class_4185;
import net.minecraft.class_433;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({class_433.class})
public interface PauseScreenAccessor {
   @Accessor("field_40792")
   class_4185 smpe$getDisconnectButton();
}
