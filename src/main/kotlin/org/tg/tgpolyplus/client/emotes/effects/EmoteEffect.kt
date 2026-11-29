package org.tg.tgpolyplus.client.emotes.effects

import net.minecraft.resources.Identifier
import org.tg.tgpolyplus.client.bedrock.model.BedrockEffectModel

data class EmoteEffect(
    val texture: Identifier,
    val model: BedrockEffectModel,
)
