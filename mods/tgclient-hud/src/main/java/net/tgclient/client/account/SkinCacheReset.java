package net.tgclient.client.account;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface SkinCacheReset {
   void tgclient$clearAccountSkins();
}
