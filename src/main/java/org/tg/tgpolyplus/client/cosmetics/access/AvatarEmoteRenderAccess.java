package org.tg.tgpolyplus.client.cosmetics.access;

//? if > 1.8.9 {
import org.tg.tgpolyplus.client.bedrock.playback.BoneTransform;
import org.tg.tgpolyplus.client.emotes.playback.EmoteController;
import java.util.Map;

public interface AvatarEmoteRenderAccess {

    EmoteController tgpolyplus$boundEmoteController();

    void tgpolyplus$bindEmoteController(EmoteController controller);

    Map<String, BoneTransform> tgpolyplus$lastEmoteSample();

    void tgpolyplus$setLastEmoteSample(Map<String, BoneTransform> sample);
}
//?}
