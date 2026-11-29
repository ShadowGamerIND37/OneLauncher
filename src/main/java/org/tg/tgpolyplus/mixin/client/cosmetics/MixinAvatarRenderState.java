package org.tg.tgpolyplus.mixin.client.cosmetics;

//? if >= 1.21.10 {
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
//?}

//? if >= 1.21.4 {
import org.tg.tgpolyplus.client.bedrock.playback.BoneTransform;
import org.tg.tgpolyplus.client.cosmetics.access.AvatarEmoteRenderAccess;
import org.tg.tgpolyplus.client.emotes.playback.EmoteController;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import java.util.Collections;
import java.util.Map;
//?}

//? if >= 1.21.4 && < 1.21.10 {
/*import net.minecraft.client.renderer.entity.state.PlayerRenderState;
*///?}

//? if >= 1.21.10 {
@Mixin(AvatarRenderState.class)
//?} elif >= 1.21.4 {
/*@Mixin(PlayerRenderState.class)
*///?}
public class MixinAvatarRenderState
    //? if >= 1.21.4
    implements AvatarEmoteRenderAccess
{
    //? if >= 1.21.4 {
    @Unique
    private EmoteController tgpolyplus$boundEmoteController;

    @Unique
    private Map<String, BoneTransform> tgpolyplus$lastEmoteSample;

    @Override
    public EmoteController tgpolyplus$boundEmoteController() {
        EmoteController controller = tgpolyplus$boundEmoteController;
        if (controller == null) {
            controller = new EmoteController();
            tgpolyplus$boundEmoteController = controller;
        }
        return controller;
    }

    @Override
    public void tgpolyplus$bindEmoteController(EmoteController controller) {
        tgpolyplus$boundEmoteController = controller;
    }

    @Override
    public Map<String, BoneTransform> tgpolyplus$lastEmoteSample() {
        Map<String, BoneTransform> sample = tgpolyplus$lastEmoteSample;
        return sample == null ? Collections.emptyMap() : sample;
    }

    @Override
    public void tgpolyplus$setLastEmoteSample(Map<String, BoneTransform> sample) {
        tgpolyplus$lastEmoteSample = sample == null ? Collections.emptyMap() : sample;
    }
    //?}
}
