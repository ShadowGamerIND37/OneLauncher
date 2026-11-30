package net.tgclient.mixin;

import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.client.render.CosmeticsStateHolder;
import net.tgclient.core.data.PlayerCosmetics;
import net.minecraft.class_10055;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Environment(EnvType.CLIENT)
@Mixin({class_10055.class})
public class AvatarRenderStateMixin implements CosmeticsStateHolder {
   @Unique
   private boolean tgclientcore$preview;
   @Unique
   private @Nullable PlayerCosmetics tgclientcore$cosmetics;
   @Unique
   private @Nullable Map<String, float[]> tgclientcore$emotePose;

   public boolean tgclientcore$isPreview() {
      return this.tgclientcore$preview;
   }

   public void tgclientcore$setPreview(boolean preview) {
      this.tgclientcore$preview = preview;
   }

   public @Nullable PlayerCosmetics tgclientcore$getCosmetics() {
      return this.tgclientcore$cosmetics;
   }

   public void tgclientcore$setCosmetics(@Nullable PlayerCosmetics cosmetics) {
      this.tgclientcore$cosmetics = cosmetics;
   }

   public @Nullable Map<String, float[]> tgclientcore$getEmotePose() {
      return this.tgclientcore$emotePose;
   }

   public void tgclientcore$setEmotePose(@Nullable Map<String, float[]> pose) {
      this.tgclientcore$emotePose = pose;
   }
}
