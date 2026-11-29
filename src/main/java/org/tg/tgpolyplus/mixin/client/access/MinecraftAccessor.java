package org.tg.tgpolyplus.mixin.client.access;

//? if > 1.8.9 {
import com.mojang.authlib.minecraft.UserApiService;
import net.minecraft.client.User;
import net.minecraft.client.multiplayer.ProfileKeyPairManager;
//?} else {
/*import com.mojang.authlib.properties.PropertyMap;
import net.minecraft.client.Session;
import net.minecraft.network.Connection;
import net.minecraft.client.render.pipeline.RenderTarget;
*///?}
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
import java.util.concurrent.CompletableFuture;

//? if >= 26.3 {
import com.mojang.authlib.services.ProfileResult;
//?}

//? if < 26.3 && > 1.8.9 {
/*import com.mojang.authlib.yggdrasil.ProfileResult;
*///?}

//? if >= 1.21.10
import net.minecraft.client.particle.ParticleEngine;

//? if < 1.21.8 && > 1.8.9 {
/*import com.mojang.blaze3d.pipeline.RenderTarget;
*///?}

@Mixin(Minecraft.class)
public interface MinecraftAccessor {
    //? if > 1.8.9 {
    @Accessor("missTime")
    void tgpolyplus$setAttackDelay(int ticks);
    //?} else {
    /*@Accessor("attackCooldown")
    void tgpolyplus$setAttackDelay(int ticks);
    *///?}

    //? if > 1.8.9 {
    @Mutable
    @Accessor("user")
    void tgpolyplus$setUser(User user);

    @Mutable
    @Accessor("profileFuture")
    void tgpolyplus$setProfileFuture(CompletableFuture<ProfileResult> profileFuture);

    @Mutable
    @Accessor("userApiService")
    void tgpolyplus$setUserApiService(UserApiService userApiService);

    @Mutable
    @Accessor("userPropertiesFuture")
    void tgpolyplus$setUserPropertiesFuture(CompletableFuture<UserApiService.UserProperties> userPropertiesFuture);

    @Mutable
    @Accessor("profileKeyPairManager")
    void tgpolyplus$setProfileKeyPairManager(ProfileKeyPairManager profileKeyPairManager);

    //?} else {
    /*@Mutable
    @Accessor("session")
    void tgpolyplus$setSession(Session session);

    @Accessor("profileProperties")
    PropertyMap tgpolyplus$getProfileProperties();

    @Accessor("renderTarget")
    void tgpolyplus$setMainRenderTarget(RenderTarget target);

    @Accessor("connection")
    Connection tgpolyplus$getConnection();
    *///?}

    //? if >= 1.21.10 {
    @Mutable
    @Accessor("particleEngine")
    void tgpolyplus$setParticleEngine(ParticleEngine engine);
    //?}

    //? if < 1.21.8 && > 1.8.9 {
    /*@Mutable
    @Accessor("mainRenderTarget")
    void tgpolyplus$setMainRenderTarget(RenderTarget target);
    *///?}
}
