package org.tg.tgpolyplus.client.emotes

import net.minecraft.resources.Identifier
import org.tg.tgpolyplus.client.bedrock.animation.BedrockAnimation
import org.tg.tgpolyplus.client.emotes.conditions.EmoteRules
import org.tg.tgpolyplus.client.emotes.effects.EmoteEffect

data class Emote(
    val id: Identifier,
    val animation: BedrockAnimation,
    val effects: List<EmoteEffect> = emptyList(),
    val rules: EmoteRules = EmoteRules.DEFAULT,
)
