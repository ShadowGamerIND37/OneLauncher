package org.tg.tgpolyplus.client.cosmetics

import net.minecraft.resources.Identifier
import org.tg.tgpolyplus.client.bedrock.animation.BedrockAnimation
import org.tg.tgpolyplus.client.bedrock.controller.BedrockAnimationController
import org.tg.tgpolyplus.client.bedrock.geometry.BedrockGeometry

enum class PetArchetype {
    Flying,
    Walking,
    Shoulder;

    companion object {
        fun fromSerializedName(name: String): PetArchetype? = when (name.lowercase()) {
            "flying", "fly" -> Flying
            "walking", "walk", "land" -> Walking
            "shoulder" -> Shoulder
            else -> null
        }
    }
}

data class PetDefinition(
    val id: Int,
    val archetype: PetArchetype,
    val geometry: BedrockGeometry,
    val texture: Identifier,
    val textureFrameCount: Int,
    val animations: Map<String, BedrockAnimation>,
    val controller: BedrockAnimationController?,
    val stateMap: Map<String, String>,
    val leashRadius: Float,
    val scale: Float,
)
