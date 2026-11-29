package org.tg.tgpolyplus.mixin.client.cosmetics;

//? if > 1.8.9 {
import org.tg.tgpolyplus.client.emotes.playback.EmoteController;
import org.tg.tgpolyplus.client.gui.pausescreen.PauseAvatar;
import org.tg.tgpolyplus.client.lobby.LobbyHerobrine;
import org.tg.tgpolyplus.client.render.PlayerRenderContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >= 1.21.11 {
import net.minecraft.client.model.player.PlayerModel;
//?}

//? if >= 1.21.10 {
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
//?}

//? if >= 1.21.4 {
import org.tg.tgpolyplus.client.cosmetics.access.AvatarEmoteRenderAccess;
//?}

//? if < 1.21.11 {
/*import net.minecraft.client.model.PlayerModel;
*///?}

//? if >= 1.21.4 && < 1.21.10 {
/*import net.minecraft.client.renderer.entity.state.PlayerRenderState;
*///?}

//? if = 1.21.1 {
/*import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.tg.tgpolyplus.client.cosmetics.access.PlayerEmotesAccess;
import org.tg.tgpolyplus.client.cosmetics.access.PlayerModelRootAccess;
import org.spongepowered.asm.mixin.Unique;
*///?}

@Mixin(PlayerModel.class)
public class MixinPlayerModel
    //? if < 1.21.4
    //implements PlayerModelRootAccess
{

    //? if < 1.21.4 {
    /*@Unique
    private ModelPart tgpolyplus$root;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void tgpolyplus$captureRoot(ModelPart root, boolean thinArms, CallbackInfo ci) {
        tgpolyplus$root = root;
    }

    @Override
    public ModelPart tgpolyplus$root() {
        return tgpolyplus$root;
    }

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("HEAD"))
    private void tgpolyplus$resetRoot(LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float yRot, float xRot, CallbackInfo ci) {
        tgpolyplus$root.resetPose();
    }

    @Unique
    private boolean tgpolyplus$tilted;

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("RETURN"))
    private void tgpolyplus$tiltHerobrine(LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float yRot, float xRot, CallbackInfo ci) {
        PlayerModel model = (PlayerModel) (Object) this;
        float tilt = entity == null ? 0f : LobbyHerobrine.tilt(entity.getId());
        if (tilt == 0f && !tgpolyplus$tilted) return;
        tgpolyplus$tilted = tilt != 0f;
        model.head.zRot = tilt;
        model.hat.zRot = tilt;
    }
    *///?}

    //? if >= 1.21.10 {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("RETURN"))
    private void tgpolyplus$tiltHerobrine(AvatarRenderState state, CallbackInfo ci) {
        ((PlayerModel) (Object) this).head.zRot += LobbyHerobrine.tilt(state.id);
    }
    //?} elif >= 1.21.4 {
    /*@Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/PlayerRenderState;)V", at = @At("RETURN"))
    private void tgpolyplus$tiltHerobrine(PlayerRenderState state, CallbackInfo ci) {
        ((PlayerModel) (Object) this).head.zRot += LobbyHerobrine.tilt(state.id);
    }
    *///?}

    //? if >= 1.21.10 {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("RETURN"))
    private void tgpolyplus$applyEmote(AvatarRenderState state, CallbackInfo ci) {
        PauseAvatar.breathe((PlayerModel) (Object) this, state);
    //?} elif >= 1.21.4 {
    /*@Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/PlayerRenderState;)V", at = @At("RETURN"))
    private void tgpolyplus$applyEmote(PlayerRenderState state, CallbackInfo ci) {
        PauseAvatar.breathe((PlayerModel) (Object) this, state);
    *///?} else {
    /*@Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("RETURN"))
    private void tgpolyplus$applyEmote(LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float yRot, float xRot, CallbackInfo ci) {
        PauseAvatar.breathe((PlayerModel) (Object) this, entity);
        if (!(entity instanceof AbstractClientPlayer player) || !(player instanceof PlayerEmotesAccess playerAccess))
            return;

        EmoteController controller = playerAccess.tgpolyplus$emoteController();
        if (!controller.isActive())
            return;

        PlayerModel model = (PlayerModel) (Object) this;
        controller.applyToModel(model, PlayerRenderContext.Companion.from(player, 0f, limbSwingAmount, ageInTicks));
        return;
    *///?}
        //? if >= 1.21.4 {
        if (!(state instanceof AvatarEmoteRenderAccess renderAccess))
            return;

        EmoteController controller = renderAccess.tgpolyplus$boundEmoteController();
        if (!controller.isActive())
            return;

        PlayerModel model = (PlayerModel) (Object) this;
        renderAccess.tgpolyplus$setLastEmoteSample(controller.applyToModel(model, PlayerRenderContext.Companion.from(state)));
        //?}
    }
}
//?} else {
/*import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.model.entity.HumanoidModel;
import net.minecraft.entity.Entity;
import org.tg.tgpolyplus.client.cosmetics.access.PlayerModelRootAccess;
import org.tg.tgpolyplus.client.emotes.playback.ModelPoseApplicator;
import org.tg.tgpolyplus.client.gui.pausescreen.PauseAvatar;
import org.tg.tgpolyplus.client.lobby.LobbyHerobrine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public abstract class MixinPlayerModel implements PlayerModelRootAccess {
    @Shadow public ModelPart head;
    @Shadow public ModelPart hat;
    @Shadow public ModelPart body;
    @Shadow public ModelPart rightArm;
    @Shadow public ModelPart leftArm;
    @Shadow public ModelPart rightLeg;
    @Shadow public ModelPart leftLeg;

    @Unique
    private ModelPart tgpolyplus$root;

    @Unique
    private float[] tgpolyplus$pivots;

    @Unique
    private boolean tgpolyplus$posed;

    @Unique
    private boolean tgpolyplus$tilted;

    @Unique
    private ModelPart[] tgpolyplus$parts() {
        return new ModelPart[]{head, hat, body, rightArm, leftArm, rightLeg, leftLeg};
    }

    @Override
    public ModelPart tgpolyplus$root() {
        if (tgpolyplus$root == null) {
            HumanoidModel model = (HumanoidModel) (Object) this;
            tgpolyplus$root = new ModelPart(model);
            model.parts.remove(tgpolyplus$root);
        }
        return tgpolyplus$root;
    }

    @Override
    public void tgpolyplus$resetPart(ModelPart part) {
        ModelPart[] parts = tgpolyplus$parts();
        for (int i = 0; i < parts.length; i++) {
            if (parts[i] == part) {
                part.x = tgpolyplus$pivots[i * 3];
                part.y = tgpolyplus$pivots[i * 3 + 1];
                part.z = tgpolyplus$pivots[i * 3 + 2];
                part.rotationX = part.rotationY = part.rotationZ = 0f;
                return;
            }
        }
        if (part == tgpolyplus$root) {
            part.x = part.y = part.z = 0f;
            part.rotationX = part.rotationY = part.rotationZ = 0f;
        }
    }

    @Override
    public void tgpolyplus$markPosed() {
        tgpolyplus$posed = true;
    }

    @Inject(method = "setupAnimation", at = @At("RETURN"))
    private void tgpolyplus$breathePauseAvatar(float walkAnimationProgress, float walkAnimationSpeed, float bob, float yaw, float pitch, float scale, Entity entity, CallbackInfo ci) {
        PauseAvatar.breathe((HumanoidModel) (Object) this, entity);
    }

    @Inject(method = "setupAnimation", at = @At("HEAD"))
    private void tgpolyplus$resetEmotePose(float walkAnimationProgress, float walkAnimationSpeed, float bob, float yaw, float pitch, float scale, Entity entity, CallbackInfo ci) {
        ModelPart[] parts = tgpolyplus$parts();
        if (tgpolyplus$pivots == null) {
            tgpolyplus$pivots = new float[parts.length * 3];
            for (int i = 0; i < parts.length; i++) {
                tgpolyplus$pivots[i * 3] = parts[i].x;
                tgpolyplus$pivots[i * 3 + 1] = parts[i].y;
                tgpolyplus$pivots[i * 3 + 2] = parts[i].z;
            }
        }
        if (!tgpolyplus$posed) return;
        tgpolyplus$posed = false;
        for (ModelPart part : parts) tgpolyplus$resetPart(part);
        tgpolyplus$resetPart(tgpolyplus$root());
    }

    @Inject(method = "setupAnimation", at = @At("RETURN"))
    private void tgpolyplus$tiltHerobrine(float walkAnimationProgress, float walkAnimationSpeed, float bob, float yaw, float pitch, float scale, Entity entity, CallbackInfo ci) {
        float tilt = entity == null ? 0f : LobbyHerobrine.tilt(entity.getNetworkId());
        if (tilt == 0f && !tgpolyplus$tilted) return;
        tgpolyplus$tilted = tilt != 0f;
        head.rotationZ = tilt;
        hat.rotationZ = tilt;
    }

    @Inject(method = "setupAnimation", at = @At("RETURN"))
    private void tgpolyplus$applyEmote(float walkAnimationProgress, float walkAnimationSpeed, float bob, float yaw, float pitch, float scale, Entity entity, CallbackInfo ci) {
        ModelPoseApplicator.afterSetupAnimation((HumanoidModel) (Object) this, entity, walkAnimationSpeed, bob);
    }
}
*///?}
