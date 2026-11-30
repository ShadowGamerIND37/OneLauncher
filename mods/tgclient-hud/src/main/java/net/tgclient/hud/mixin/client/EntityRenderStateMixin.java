package net.tgclient.hud.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.hud.accessor.EntityRenderStateAccessor;
import net.minecraft.class_10017;
import net.minecraft.class_1297;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Environment(EnvType.CLIENT)
@Mixin({class_10017.class})
public class EntityRenderStateMixin implements EntityRenderStateAccessor {
   @Unique
   private class_1297 tgclient$entity;

   public void tgclient$setEntity(class_1297 entity) {
      this.tgclient$entity = entity;
   }

   public class_1297 tgclient$getEntity() {
      return this.tgclient$entity;
   }
}
