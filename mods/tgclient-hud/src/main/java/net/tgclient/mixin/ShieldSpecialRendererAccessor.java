package net.tgclient.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_10509;
import net.minecraft.class_600;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Environment(EnvType.CLIENT)
@Mixin({class_10509.class})
public interface ShieldSpecialRendererAccessor {
   @Accessor("field_55441")
   class_600 tgclientcore$getModel();
}
