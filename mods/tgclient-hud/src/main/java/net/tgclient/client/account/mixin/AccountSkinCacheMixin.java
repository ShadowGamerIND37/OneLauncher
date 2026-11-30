package net.tgclient.client.account.mixin;

import com.google.common.cache.LoadingCache;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.client.account.SkinCacheReset;
import net.minecraft.class_1071;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Environment(EnvType.CLIENT)
@Mixin({class_1071.class})
public abstract class AccountSkinCacheMixin implements SkinCacheReset {
   @Shadow
   @Final
   private LoadingCache<?, ?> field_45634;

   public void tgclient$clearAccountSkins() {
      this.field_45634.invalidateAll();
   }
}
