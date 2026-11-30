package net.tgclient.client.account;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class PreparedIdentitySwitch implements AccountIdentity.Prepared {
   private final Runnable install;
   private final Runnable discard;
   private boolean installed;
   private boolean closed;

   public PreparedIdentitySwitch(Runnable install, Runnable discard) {
      this.install = install;
      this.discard = discard;
   }

   public void commit() {
      if (!this.closed && !this.installed) {
         this.install.run();
         this.installed = true;
      } else {
         throw new IllegalStateException("Account preparation was already consumed");
      }
   }

   public void close() {
      if (!this.closed && !this.installed) {
         this.discard.run();
      }

      this.closed = true;
   }
}
