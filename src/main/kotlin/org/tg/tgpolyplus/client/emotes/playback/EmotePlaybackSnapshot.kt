package org.tg.tgpolyplus.client.emotes.playback

import org.tg.tgpolyplus.client.bedrock.playback.BoneTransform
import org.tg.tgpolyplus.client.emotes.Emote

data class EmotePlaybackSnapshot(
    val emote: Emote,
    val sample: Map<String, BoneTransform>,
    val playerWeight: Float,
    val effectPoseWeight: Float = playerWeight,
)
