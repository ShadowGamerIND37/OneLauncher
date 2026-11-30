package net.tgclient.client.account;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.UserApiService;
import com.mojang.authlib.yggdrasil.ProfileResult;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.client.account.mixin.RealmsClientAccessor;
import net.tgclient.client.account.mixin.SplashUserAccessor;
import net.tgclient.core.account.LauncherAccounts;
import net.minecraft.class_310;
import net.minecraft.class_320;
import net.minecraft.class_4341;
import net.minecraft.class_437;
import net.minecraft.class_5520;

@Environment(EnvType.CLIENT)
public final class VersionAccountServices {
   public static void showScreen(class_310 client, class_437 screen) {
      client.method_1507(screen);
   }

   public static class_437 currentScreen(class_310 client) {
      return client.field_1755;
   }

   public static void clearChat(class_310 client) {
      client.field_1705.method_1743().method_1808(true);
   }

   public static PreparedAccount prepare(class_310 client, LauncherAccounts.Grant grant) throws Exception {
      boolean offline = "OFFLINE".equals(grant.accountType);
      class_320 user = new class_320(grant.username, UUID.fromString(grant.uuid), grant.accessToken, Optional.empty(), Optional.empty());
      YggdrasilAuthenticationService authentication = new YggdrasilAuthenticationService(client.method_1487());
      UserApiService api = offline ? UserApiService.OFFLINE : authentication.createUserApiService(grant.accessToken);
      ProfileResult profile = offline ? new ProfileResult(new GameProfile(user.method_44717(), user.method_1676())) : authentication.createMinecraftSessionService().fetchProfile(user.method_44717(), true);
      class_5520 social = new class_5520(client, api);
      class_4341 realms = RealmsClientAccessor.tgclient$create(user.method_1675(), user.method_1676(), client);
      return new PreparedAccount(user, api, profile, social, realms, () -> {
         client.method_44714().method_44945();
         ((SplashUserAccessor)client.method_18095()).tgclient$setUser(user);
         RealmsClientAccessor.tgclient$setInstance(realms);
      });
   }
}
