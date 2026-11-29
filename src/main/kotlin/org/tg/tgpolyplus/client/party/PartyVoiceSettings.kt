package org.tg.tgpolyplus.client.party

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.tg.tgpolyplus.client.TGPolyPlusConfig
import org.tg.tgpolyplus.client.network.eos.EosNativeSupport

object PartyVoiceSettings {
    private const val DEFAULT_VOLUME = 1f
    private const val MAX_VOLUME = 2f

    var memberVolumes by mutableStateOf(parseVolumes(TGPolyPlusConfig.voiceMemberVolumes))
        private set

    var memberMutes by mutableStateOf(parseMutes(TGPolyPlusConfig.voiceMemberMutes))
        private set

    fun inputDevice(): String = TGPolyPlusConfig.voiceInputDevice

    fun outputDevice(): String = TGPolyPlusConfig.voiceOutputDevice

    fun inputGain(): Float = TGPolyPlusConfig.voiceInputVolume / 100f

    fun outputGain(): Float = TGPolyPlusConfig.voiceOutputVolume / 100f

    fun inputVolume(): Float = TGPolyPlusConfig.voiceInputVolume

    fun outputVolume(): Float = TGPolyPlusConfig.voiceOutputVolume

    fun setInputVolume(percent: Float) {
        TGPolyPlusConfig.voiceInputVolume = percent
        RtcVoice.setInputGain(inputGain())
    }

    fun setOutputVolume(percent: Float) {
        TGPolyPlusConfig.voiceOutputVolume = percent
    }

    fun saveVolumes() = TGPolyPlusConfig.save()

    fun inputMode(): VoiceInputMode = TGPolyPlusConfig.voiceInputMode

    fun setInputMode(mode: VoiceInputMode) {
        TGPolyPlusConfig.voiceInputMode = mode
        TGPolyPlusConfig.save()
    }

    fun proximityRange(): Float = TGPolyPlusConfig.voiceProximityRange.coerceIn(16f, 128f)

    fun pushToTalk(): Boolean = TGPolyPlusConfig.voiceInputMode == VoiceInputMode.PUSH_TO_TALK

    fun activityThreshold(): Float {
        val db = -70f + TGPolyPlusConfig.voiceActivityThreshold.coerceIn(0f, 100f) * 0.6f
        return Math.pow(10.0, db / 20.0).toFloat()
    }

    fun voiceAvailable(): Boolean = TGPolyPlusConfig.voiceEnabled && EosNativeSupport.unsupportedReason == null

    fun volumeOf(player: String): Float = memberVolumes[player.lowercase()] ?: DEFAULT_VOLUME

    fun isMuted(player: String): Boolean = player.lowercase() in memberMutes

    fun setVolume(player: String, volume: Float) {
        val key = player.lowercase()
        val clamped = volume.coerceIn(0f, MAX_VOLUME)
        memberVolumes = if (clamped == DEFAULT_VOLUME) memberVolumes - key else memberVolumes + (key to clamped)
        TGPolyPlusConfig.voiceMemberVolumes = memberVolumes.entries.joinToString(",") { "${it.key}=${it.value}" }
        TGPolyPlusConfig.save()
    }

    fun toggleMute(player: String) {
        val key = player.lowercase()
        memberMutes = if (key in memberMutes) memberMutes - key else memberMutes + key
        TGPolyPlusConfig.voiceMemberMutes = memberMutes.joinToString(",")
        TGPolyPlusConfig.save()
    }

    fun setInputDevice(name: String) {
        TGPolyPlusConfig.voiceInputDevice = name
        TGPolyPlusConfig.save()
        PartyVoice.onSettingsChanged(restartAudio = true)
    }

    fun setOutputDevice(name: String) {
        TGPolyPlusConfig.voiceOutputDevice = name
        TGPolyPlusConfig.save()
        PartyVoice.onSettingsChanged(restartAudio = true)
    }

    private fun parseVolumes(raw: String): Map<String, Float> = raw.split(',').mapNotNull { entry ->
        val key = entry.substringBefore('=', "").trim().lowercase()
        val value = entry.substringAfter('=', "").toFloatOrNull()
        if (key.isEmpty() || value == null) null else key to value.coerceIn(0f, MAX_VOLUME)
    }.toMap()

    private fun parseMutes(raw: String): Set<String> = raw.split(',').map { it.trim().lowercase() }.filter { it.isNotEmpty() }.toSet()
}
