package net.tgclient.client.gui;

import com.mojang.authlib.GameProfile;
import com.mojang.serialization.Lifecycle;
import java.util.ArrayList;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.tgclient.client.TgClientCoreClient;
import net.tgclient.mixin.CosmeticProfileAccess;
import net.minecraft.class_1657;
import net.minecraft.class_1664;
import net.minecraft.class_2370;
import net.minecraft.class_2378;
import net.minecraft.class_310;
import net.minecraft.class_5321;
import net.minecraft.class_5455;
import net.minecraft.class_638;
import net.minecraft.class_640;
import net.minecraft.class_7225;
import net.minecraft.class_745;
import net.minecraft.class_7923;
import net.minecraft.class_7924;
import net.minecraft.class_9248;

@Environment(EnvType.CLIENT)
public final class CosmeticPreviewPlayer extends class_745 {
   private static CompletableFuture<class_5455.class_6890> registries;
   private class_640 info;
   private final CompletableFuture<?> profileRequest;
   private boolean profileApplied;
   private final long createdAt = System.nanoTime();
   private float animationAge;

   private CosmeticPreviewPlayer(class_638 level, GameProfile profile, CompletableFuture<?> profileRequest) {
      super(level, profile);
      this.method_5838(-1);
      this.info = new class_640(profile, false);
      this.profileRequest = profileRequest;
   }

   public static CosmeticPreviewPlayer create(class_310 client) {
      if (registries == null) {
         registries = new CompletableFuture();
         Thread worker = new Thread(() -> {
            try {
               class_7225.class_7874 lookup = CosmeticPreviewLevel.lookup();
               ArrayList<class_2378<?>> values = new ArrayList();
               class_2378 var10000 = class_7923.field_41167;
               Objects.requireNonNull(values);
               var10000.forEach((v) -> values.add((class_2378<?>)v));
               values.add(copy(lookup, class_7924.field_42534));
               values.add(copy(lookup, class_7924.field_41236));
               values.add(copy(lookup, class_7924.field_41241));
               registries.complete((new class_5455.class_6891(values)).method_40316());
            } catch (RuntimeException failure) {
               TgClientCoreClient.LOGGER.error("Cannot prepare cosmetic preview registries", failure);
               registries.completeExceptionally(failure);
            }

         }, "TgClient-CosmeticPreview");
         worker.setDaemon(true);
         worker.start();
      }

      if (registries.isDone() && !registries.isCompletedExceptionally()) {
         class_5455.class_6890 access = (class_5455.class_6890)registries.getNow(null);
         GameProfile profile = client.field_1724 == null ? new GameProfile(client.method_1548().method_44717(), client.method_1548().method_1676()) : client.field_1724.method_7334();
         CompletableFuture<?> request = client.field_1724 == null ? ((CosmeticProfileAccess)client).tgclient$cosmeticProfile() : null;
         return new CosmeticPreviewPlayer(CosmeticPreviewLevel.create(client, access, profile), profile, request);
      } else {
         return null;
      }
   }

   private static <T> class_2378<T> copy(class_7225.class_7874 lookup, class_5321<? extends class_2378<T>> key) {
      class_7225.class_7226<T> source = lookup.method_46762(key);
      class_2370<T> registry = new class_2370(key, Lifecycle.stable());
      source.method_42017().forEach((value) -> registry.method_10272(value.method_40237(), value.comp_349(), class_9248.field_49136));
      return registry.method_40276();
   }

   protected class_640 method_3123() {
      if (this.profileRequest != null && !this.profileApplied && this.profileRequest.isDone()) {
         this.profileApplied = true;
         if (!this.profileRequest.isCompletedExceptionally() && !this.profileRequest.isCancelled()) {
            GameProfile full = CosmeticPreviewLevel.profile(this.profileRequest.getNow(null));
            if (full != null) {
               this.info = new class_640(full, false);
            }
         }
      }

      return this.info;
   }

   public static boolean preparationFailed() {
      return registries != null && registries.isCompletedExceptionally();
   }

   public void advancePreviewTime() {
      this.animationAge = (float)(System.nanoTime() - this.createdAt) / 5.0E7F;
      this.field_6012 = (int)this.animationAge;
   }

   public float animationAge() {
      return this.animationAge;
   }

   public boolean method_7325() {
      return false;
   }

   public boolean method_68878() {
      return false;
   }

   public boolean method_5756(class_1657 viewer) {
      return false;
   }

   public boolean method_74091(class_1664 part) {
      return true;
   }
}
