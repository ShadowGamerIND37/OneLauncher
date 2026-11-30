package net.tgclient.hud.accessor;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1297;

@Environment(EnvType.CLIENT)
public interface EntityRenderStateAccessor {
   void tgclient$setEntity(class_1297 var1);

   class_1297 tgclient$getEntity();
}
