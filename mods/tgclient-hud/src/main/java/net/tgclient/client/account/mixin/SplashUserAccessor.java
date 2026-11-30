package net.tgclient.client.account.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_320;
import net.minecraft.class_4008;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Environment(EnvType.CLIENT)
@Mixin({class_4008.class})
public interface SplashUserAccessor {
   @Mutable
   @Accessor("field_18934")
   void tgclient$setUser(class_320 var1);
}
