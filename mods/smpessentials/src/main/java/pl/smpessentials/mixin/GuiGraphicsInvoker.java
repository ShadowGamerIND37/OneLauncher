package pl.smpessentials.mixin;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecraft.class_12137;
import net.minecraft.class_332;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({class_332.class})
public interface GuiGraphicsInvoker {
   @Invoker("method_70847")
   void smpe$blit(RenderPipeline var1, GpuTextureView var2, class_12137 var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10, float var11, int var12);
}
