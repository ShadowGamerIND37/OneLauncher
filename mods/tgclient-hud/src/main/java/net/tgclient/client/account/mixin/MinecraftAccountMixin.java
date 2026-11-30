package net.tgclient.client.account.mixin;

import com.mojang.authlib.minecraft.UserApiService;
import java.time.Instant;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.client.account.AccountIdentity;
import net.tgclient.client.account.PreparedAccount;
import net.tgclient.client.account.PreparedIdentitySwitch;
import net.tgclient.client.account.SkinCacheReset;
import net.tgclient.client.account.VersionAccountServices;
import net.tgclient.core.account.LauncherAccounts;
import net.minecraft.class_2535;
import net.minecraft.class_310;
import net.minecraft.class_320;
import net.minecraft.class_5520;
import net.minecraft.class_6628;
import net.minecraft.class_7569;
import net.minecraft.class_7574;
import net.minecraft.class_7578;
import net.minecraft.class_7853;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;

@Environment(EnvType.CLIENT)
@Mixin({class_310.class})
public abstract class MinecraftAccountMixin implements AccountIdentity {
   @Shadow
   @Final
   @Mutable
   private class_320 field_1726;
   @Shadow
   @Final
   @Mutable
   private UserApiService field_26902;
   @Shadow
   @Final
   @Mutable
   private CompletableFuture<?> field_45899;
   @Shadow
   @Final
   @Mutable
   private CompletableFuture<UserApiService.UserProperties> field_47680;
   @Shadow
   @Final
   @Mutable
   private class_5520 field_26842;
   @Shadow
   @Final
   @Mutable
   private class_7853 field_39068;
   @Shadow
   @Final
   @Mutable
   private class_6628 field_41331;
   @Shadow
   @Final
   @Mutable
   private class_7578 field_39718;
   @Shadow
   private class_7574 field_39492;
   @Shadow
   private class_2535 field_1746;

   public boolean tgclient$isDisconnected() {
      class_310 client = (class_310)(Object)this;
      return client.field_1687 == null && client.field_1724 == null && client.method_1562() == null && !client.method_1496() && this.field_1746 == null;
   }

   public AccountIdentity.Prepared tgclient$prepareIdentity(LauncherAccounts.Grant grant) throws Exception {
      class_310 client = (class_310)(Object)this;
      PreparedAccount prepared = VersionAccountServices.prepare(client, grant);

      UserApiService.UserProperties properties;
      try {
         properties = prepared.api().fetchProperties();
      } catch (Exception unavailable) {
         prepared.discard();
         throw unavailable;
      }

      class_7853 keys = "OFFLINE".equals(grant.accountType) ? class_7853.field_40800 : class_7853.method_46532(prepared.api(), prepared.user(), client.field_1697.toPath());
      class_7574 reports = class_7574.method_44599(class_7569.method_44586(), prepared.api());
      Runnable commit = () -> {
         if (client.method_18854() && this.tgclient$isDisconnected() && grant.expiresAt > Instant.now().getEpochSecond()) {
            class_6628 telemetry = new class_6628(client, prepared.api(), prepared.user());
            class_7578 realms = new class_7578(prepared.realms());
            prepared.beforeCommit().run();
            this.field_26842.method_38936();
            this.field_41331.close();
            this.field_1726 = prepared.user();
            this.field_26902 = prepared.api();
            this.field_45899 = CompletableFuture.completedFuture(prepared.profile());
            this.field_47680 = CompletableFuture.completedFuture(properties);
            this.field_26842 = prepared.social();
            this.field_39068 = keys;
            this.field_39492 = reports;
            this.field_41331 = telemetry;
            this.field_39718 = realms;
            RealmsAvailabilityAccessor.tgclient$setFuture((CompletableFuture)null);
            ((SkinCacheReset)client.method_1582()).tgclient$clearAccountSkins();
            VersionAccountServices.clearChat(client);
            client.method_24288();
         } else {
            throw new IllegalStateException("Account switching requires a disconnected client thread");
         }
      };
      Objects.requireNonNull(prepared);
      return new PreparedIdentitySwitch(commit, prepared::discard);
   }
}
