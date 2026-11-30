package net.tgclient.client.render;

import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.core.data.PlayerCosmetics;
import org.jetbrains.annotations.Nullable;

@Environment(EnvType.CLIENT)
public interface CosmeticsStateHolder {
   boolean tgclientcore$isPreview();

   void tgclientcore$setPreview(boolean var1);

   @Nullable PlayerCosmetics tgclientcore$getCosmetics();

   void tgclientcore$setCosmetics(@Nullable PlayerCosmetics var1);

   @Nullable Map<String, float[]> tgclientcore$getEmotePose();

   void tgclientcore$setEmotePose(@Nullable Map<String, float[]> var1);
}
