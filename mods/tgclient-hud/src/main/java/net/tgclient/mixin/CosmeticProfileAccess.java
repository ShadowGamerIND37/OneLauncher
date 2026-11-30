package net.tgclient.mixin;

import java.util.concurrent.CompletableFuture;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Environment(EnvType.CLIENT)
@Mixin({class_310.class})
public interface CosmeticProfileAccess {
   @Accessor("field_45899")
   CompletableFuture<?> tgclient$cosmeticProfile();
}
