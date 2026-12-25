package com.aha7dev.a7voice.state

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

data class VoiceItem(
    val id: Int,
    val name: String,
    val folder: String,
    val pinned: Boolean = false,
    val durationSec: Int = 14
)

object VoiceLabState {
    var rootGranted by mutableStateOf(false)
    var injected by mutableStateOf(false)
    var micEnabled by mutableStateOf(false)
    var autoEnableGames by mutableStateOf(false)
    var floatingActive by mutableStateOf(false)
    var voiceSound by mutableFloatStateOf(80f)
    var micSound by mutableFloatStateOf(60f)

    var overlayOpacity by mutableFloatStateOf(0.95f)
    var overlayScale by mutableFloatStateOf(1.0f)
    var autoStartBoot by mutableStateOf(false)
    var injectionMode by mutableStateOf("Root Buffer Mix")

    var activeVoiceName by mutableStateOf<String?>(null)
    var remainingSec by mutableIntStateOf(0)

    val folders = mutableStateListOf("ALL", "PIN", "GAMING", "MEMES", "ANIME")
    val voices = mutableStateListOf(
        VoiceItem(1, "Robot X", "GAMING", true, 12),
        VoiceItem(2, "Deep Bass", "GAMING", false, 9),
        VoiceItem(3, "Gamer Laugh", "MEMES", true, 14),
        VoiceItem(4, "Anime Boy", "ANIME", false, 16),
        VoiceItem(5, "Radio", "GAMING", false, 8),
        VoiceItem(6, "Alien", "MEMES", false, 11),
        VoiceItem(7, "Echo", "ANIME", true, 10),
        VoiceItem(8, "Megaphone", "MEMES", false, 7),
        VoiceItem(9, "Whisper", "ANIME", false, 15),
        VoiceItem(10, "Demon", "GAMING", false, 13),
        VoiceItem(11, "DJ Remix", "MEMES", false, 18),
        VoiceItem(12, "Synth", "GAMING", false, 6)
    )

    fun stopAll(context: Context? = null) {
        injected = false
        micEnabled = false
        activeVoiceName = null
        remainingSec = 0
        context?.let {
            val prefs = it.getSharedPreferences("voice_lab_prefs", Context.MODE_PRIVATE)
            prefs.edit().putBoolean("is_playing", false).apply()
        }
    }
}
