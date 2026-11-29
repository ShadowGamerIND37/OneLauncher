package org.tg.tgpolyplus.mixin.client.cosmetics;

//? if > 1.8.9 {
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import org.tg.tgpolyplus.client.cosmetics.CosmeticEquipment;
import org.tg.tgpolyplus.client.cosmetics.PlayerSkinCache;
import org.tg.tgpolyplus.client.cosmetics.access.PlayerCosmeticsAccess;
import org.tg.tgpolyplus.client.cosmetics.access.PlayerEmotesAccess;
import org.tg.tgpolyplus.client.emotes.playback.EmoteController;
import org.tg.tgpolyplus.compat.LinkedModOutfits;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

//? if >= 1.21.10 {
import net.minecraft.world.entity.player.PlayerSkin;
//?}

//? if < 1.21.10 {
/*import net.minecraft.client.resources.PlayerSkin;
*///?}

@Mixin(value = AbstractClientPlayer.class, priority = 1500)
public abstract class MixinAbstractClientPlayer implements PlayerEmotesAccess, PlayerCosmeticsAccess {
    @Shadow
    private PlayerInfo playerInfo;

    @Unique
    private EmoteController tgpolyplus$emoteController;

    @Unique
    private CosmeticEquipment tgpolyplus$cosmeticEquipment;

    @Unique
    private final PlayerSkinCache tgpolyplus$skinCache = new PlayerSkinCache();

    @Override
    public EmoteController tgpolyplus$emoteController() {
        EmoteController controller = tgpolyplus$emoteController;
        if (controller == null) {
            controller = new EmoteController();
            tgpolyplus$emoteController = controller;
        }
        return controller;
    }

    @Override
    public CosmeticEquipment tgpolyplus$cosmeticEquipment() {
        CosmeticEquipment equipment = tgpolyplus$cosmeticEquipment;
        if (equipment == null) {
            equipment = new CosmeticEquipment();
            tgpolyplus$cosmeticEquipment = equipment;
        }
        return equipment;
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void tgpolyplus$tickEmote(CallbackInfo ci) {
        AbstractClientPlayer self = (AbstractClientPlayer) (Object) this;
        tgpolyplus$emoteController().tick(self);
        LinkedModOutfits.tick(self, self.getUUID(), self.tickCount);
    }

    @ModifyReturnValue(method = "getSkin", at = @At("RETURN"))
    private PlayerSkin tgpolyplus$replaceCapeTexture(PlayerSkin original) {
        if (this.playerInfo == null) {
            return original;
        }

        GameProfile profile = this.playerInfo.getProfile();
        //~ if >= 1.21.10 'getId' -> 'id'
        UUID player = profile.id();
        return tgpolyplus$skinCache.apply(player, profile, original);
    }
}
//?} else {
/*import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.network.PlayerInfo;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.resources.Identifier;
import net.minecraft.world.World;
import org.tg.tgpolyplus.client.TGPolyPlusConfig;
import org.tg.tgpolyplus.client.cosmetics.CapeResolver;
import org.tg.tgpolyplus.client.cosmetics.CosmeticAssetCache;
import org.tg.tgpolyplus.client.cosmetics.CosmeticEquipment;
import org.tg.tgpolyplus.client.cosmetics.LocalSkinOverride;
import org.tg.tgpolyplus.client.cosmetics.MojangCapeService;
import org.tg.tgpolyplus.client.cosmetics.MojangSkinService;
import org.tg.tgpolyplus.client.cosmetics.access.PlayerCosmeticsAccess;
import org.tg.tgpolyplus.client.cosmetics.access.PlayerEmotesAccess;
import org.tg.tgpolyplus.client.emotes.playback.EmoteController;
import org.tg.tgpolyplus.client.gui.preview.PreviewSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

@Mixin(value = ClientPlayerEntity.class, priority = 1500)
public abstract class MixinAbstractClientPlayer extends PlayerEntity implements PlayerEmotesAccess, PlayerCosmeticsAccess {
    @Unique
    private EmoteController tgpolyplus$emoteController;

    @Unique
    private CosmeticEquipment tgpolyplus$cosmeticEquipment;

    private MixinAbstractClientPlayer(World world, GameProfile profile) {
        super(world, profile);
    }

    @Shadow
    protected abstract PlayerInfo getInfo();

    @Override
    public EmoteController tgpolyplus$emoteController() {
        EmoteController controller = tgpolyplus$emoteController;
        if (controller == null) {
            controller = new EmoteController();
            tgpolyplus$emoteController = controller;
        }
        return controller;
    }

    @Override
    public CosmeticEquipment tgpolyplus$cosmeticEquipment() {
        CosmeticEquipment equipment = tgpolyplus$cosmeticEquipment;
        if (equipment == null) {
            equipment = new CosmeticEquipment();
            tgpolyplus$cosmeticEquipment = equipment;
        }
        return equipment;
    }

    @Override
    public void tick() {
        super.tick();
        tgpolyplus$emoteController().tick((ClientPlayerEntity) (Object) this);
    }

    @ModifyReturnValue(method = "getCapeTextureLocation", at = @At("RETURN"))
    private Identifier tgpolyplus$replaceCapeTexture(Identifier original) {
        UUID playerId = ((ClientPlayerEntity) (Object) this).getUuid();
        switch (CapeResolver.decide(playerId, original == null ? null : original.getNamespace())) {
            case TGPOLYPLUS:
                return tgpolyplus$orOriginal(CosmeticAssetCache.getCapeTexture(playerId), original);
            case MOJANG:
                return tgpolyplus$orOriginal(MojangCapeService.localCapeTexture(), original);
            case VANILLA:
                PlayerInfo info = getInfo();
                return info == null ? null : info.getCapeTexture();
            case NONE:
                return null;
            default:
                return original;
        }
    }

    @ModifyReturnValue(method = "getSkinTextureLocation()Lnet/minecraft/resource/Identifier;", at = @At("RETURN"))
    private Identifier tgpolyplus$replaceSkinTexture(Identifier original) {
        PreviewSkin skin = tgpolyplus$localSkin();
        return skin != null ? skin.getTexture() : original;
    }

    @ModifyReturnValue(method = "getModelType", at = @At("RETURN"))
    private String tgpolyplus$replaceSkinModel(String original) {
        PreviewSkin skin = tgpolyplus$localSkin();
        if (skin == null) return original;
        return skin.getSlim() ? "slim" : "default";
    }

    @Unique
    private PreviewSkin tgpolyplus$localSkin() {
        UUID playerId = ((ClientPlayerEntity) (Object) this).getUuid();
        PreviewSkin skin = LocalSkinOverride.forPlayer(playerId);
        if (skin == null) return null;
        PlayerInfo info = getInfo();
        return info == null || MojangSkinService.isStaleLocalSkin(playerId, info.getSkinTexture().toString()) ? skin : null;
    }

    @Unique
    private static Identifier tgpolyplus$orOriginal(Identifier cape, Identifier original) {
        return cape != null ? cape : original;
    }

    @Inject(method = "getFovModifier", at = @At("HEAD"), cancellable = true)
    private void tgpolyplus$disableDynamicFov(CallbackInfoReturnable<Float> cir) {
        if (!TGPolyPlusConfig.getDynamicFov()) cir.setReturnValue(1.0F);
    }
}
*///?}
