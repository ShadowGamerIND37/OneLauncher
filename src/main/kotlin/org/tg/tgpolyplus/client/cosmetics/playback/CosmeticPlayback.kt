package org.tg.tgpolyplus.client.cosmetics.playback

import org.tg.tgpolyplus.client.bedrock.playback.BedrockAnimationPlayback
import org.tg.tgpolyplus.client.bedrock.playback.BoneTransform
import org.tg.tgpolyplus.client.cosmetics.runtime.AttachedCosmetic
import org.tg.tgpolyplus.client.render.PlayerRenderContext

object CosmeticPlayback {
    fun sample(
        cosmetic: AttachedCosmetic,
        startTimeMs: Long,
        renderContext: PlayerRenderContext,
    ): Map<String, BoneTransform> {
        val animation = cosmetic.animation ?: return emptyMap()

        return BedrockAnimationPlayback.sampleTimed(
            animation = animation,
            startTimeMs = startTimeMs,
            renderContext = renderContext,
            clampOnce = true,
        )
    }
}
