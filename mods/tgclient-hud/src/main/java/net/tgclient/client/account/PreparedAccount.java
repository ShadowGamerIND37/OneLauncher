package net.tgclient.client.account;

import com.mojang.authlib.minecraft.UserApiService;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_320;
import net.minecraft.class_4341;
import net.minecraft.class_5520;

@Environment(EnvType.CLIENT)
public final class PreparedAccount {
   private final class_320 user;
   private final UserApiService api;
   private final Object profile;
   private final class_5520 social;
   private final class_4341 realms;
   private final Runnable beforeCommit;
   private Runnable discard = () -> {
   };

   public PreparedAccount(class_320 user, UserApiService api, Object profile, class_5520 social, class_4341 realms, Runnable beforeCommit) {
      if (profile == null) {
         throw new IllegalStateException("Selected Minecraft profile is unavailable");
      } else {
         this.user = user;
         this.api = api;
         this.profile = profile;
         this.social = social;
         this.realms = realms;
         this.beforeCommit = beforeCommit;
      }
   }

   public class_320 user() {
      return this.user;
   }

   public UserApiService api() {
      return this.api;
   }

   public Object profile() {
      return this.profile;
   }

   public class_5520 social() {
      return this.social;
   }

   public class_4341 realms() {
      return this.realms;
   }

   public Runnable beforeCommit() {
      return this.beforeCommit;
   }

   public PreparedAccount onDiscard(Runnable action) {
      this.discard = action;
      return this;
   }

   public void discard() {
      this.discard.run();
   }
}
