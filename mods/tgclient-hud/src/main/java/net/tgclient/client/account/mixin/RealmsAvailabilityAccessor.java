package net.tgclient.client.account.mixin;

import java.util.concurrent.CompletableFuture;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_8647;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Environment(EnvType.CLIENT)
@Mixin({class_8647.class})
public interface RealmsAvailabilityAccessor {
   @Accessor("field_45183")
   static void tgclient$setFuture(CompletableFuture<class_8647.class_8648> value) {
      throw new AssertionError("Account mixin not registered");
   }
}
