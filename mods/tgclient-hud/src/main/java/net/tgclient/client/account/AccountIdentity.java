package net.tgclient.client.account;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.core.account.LauncherAccounts;

@Environment(EnvType.CLIENT)
public interface AccountIdentity {
   boolean tgclient$isDisconnected();

   Prepared tgclient$prepareIdentity(LauncherAccounts.Grant var1) throws Exception;

   @Environment(EnvType.CLIENT)
   public interface Prepared extends AutoCloseable {
      void commit();

      void close();
   }
}
