package net.tgclient.client.account.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;
import net.minecraft.class_4341;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Environment(EnvType.CLIENT)
@Mixin({class_4341.class})
public interface RealmsClientAccessor {
   @Invoker("<init>")
   static class_4341 tgclient$create(String session, String name, class_310 client) {
      throw new AssertionError("Account mixin not registered");
   }

   @Accessor("field_57916")
   static void tgclient$setInstance(class_4341 client) {
      throw new AssertionError("Account mixin not registered");
   }
}
