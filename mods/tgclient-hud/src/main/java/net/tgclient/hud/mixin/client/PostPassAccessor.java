package net.tgclient.hud.mixin.client;

import com.mojang.blaze3d.buffers.GpuBuffer;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_283;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Environment(EnvType.CLIENT)
@Mixin({class_283.class})
public interface PostPassAccessor {
   @Accessor("field_60123")
   Map<String, GpuBuffer> getCustomUniforms();
}
