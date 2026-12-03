package com.example.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.aabhaDataStore: DataStore<Preferences> by preferencesDataStore(name = "aabha_settings")

data class UserSettings(
    val userName: String = "Aarav",
    val glowIntensity: Float = 0.85f,
    val autoSpeakReplies: Boolean = true,
    val ttsPitch: Float = 1.0f,
    val ttsSpeed: Float = 1.0f,
    val continuousVoiceMode: Boolean = false,
    val memoryEnabled: Boolean = true,
    val quickCommands: List<String> = DEFAULT_QUICK_COMMANDS
) {
    companion object {
        val DEFAULT_QUICK_COMMANDS = listOf(
            "Turn flashlight on",
            "Open Wi-Fi settings",
            "मेरा दिन प्लान करो",
            "Explain Kotlin Coroutines"
        )
    }
}

class SettingsRepository(private val context: Context) {
    private object Keys {
        val USER_NAME = stringPreferencesKey("user_name")
        val GLOW_INTENSITY = floatPreferencesKey("glow_intensity")
        val AUTO_SPEAK = booleanPreferencesKey("auto_speak_replies")
        val TTS_PITCH = floatPreferencesKey("tts_pitch")
        val TTS_SPEED = floatPreferencesKey("tts_speed")
        val CONTINUOUS_VOICE = booleanPreferencesKey("continuous_voice_mode")
        val MEMORY_ENABLED = booleanPreferencesKey("memory_enabled")
        val QUICK_COMMANDS = stringPreferencesKey("quick_commands_csv")
    }

    val settingsFlow: Flow<UserSettings> = context.aabhaDataStore.data.map { prefs ->
        val rawCommands = prefs[Keys.QUICK_COMMANDS]
        val parsedCommands = if (rawCommands.isNullOrBlank()) {
            UserSettings.DEFAULT_QUICK_COMMANDS
        } else {
            rawCommands.split("||").map { it.trim() }.filter { it.isNotEmpty() }
                .ifEmpty { UserSettings.DEFAULT_QUICK_COMMANDS }
        }
        UserSettings(
            userName = prefs[Keys.USER_NAME] ?: "Explorer",
            glowIntensity = (prefs[Keys.GLOW_INTENSITY] ?: 0.85f).coerceIn(0.3f, 1.4f),
            autoSpeakReplies = prefs[Keys.AUTO_SPEAK] ?: true,
            ttsPitch = (prefs[Keys.TTS_PITCH] ?: 1.0f).coerceIn(0.6f, 1.5f),
            ttsSpeed = (prefs[Keys.TTS_SPEED] ?: 1.0f).coerceIn(0.6f, 1.6f),
            continuousVoiceMode = prefs[Keys.CONTINUOUS_VOICE] ?: false,
            memoryEnabled = prefs[Keys.MEMORY_ENABLED] ?: true,
            quickCommands = parsedCommands
        )
    }

    suspend fun setUserName(name: String) {
        context.aabhaDataStore.edit { it[Keys.USER_NAME] = name.trim().ifBlank { "Explorer" } }
    }

    suspend fun setGlowIntensity(value: Float) {
        context.aabhaDataStore.edit { it[Keys.GLOW_INTENSITY] = value.coerceIn(0.3f, 1.4f) }
    }

    suspend fun setAutoSpeakReplies(enabled: Boolean) {
        context.aabhaDataStore.edit { it[Keys.AUTO_SPEAK] = enabled }
    }

    suspend fun setTtsPitch(pitch: Float) {
        context.aabhaDataStore.edit { it[Keys.TTS_PITCH] = pitch.coerceIn(0.6f, 1.5f) }
    }

    suspend fun setTtsSpeed(speed: Float) {
        context.aabhaDataStore.edit { it[Keys.TTS_SPEED] = speed.coerceIn(0.6f, 1.6f) }
    }

    suspend fun setContinuousVoiceMode(enabled: Boolean) {
        context.aabhaDataStore.edit { it[Keys.CONTINUOUS_VOICE] = enabled }
    }

    suspend fun setMemoryEnabled(enabled: Boolean) {
        context.aabhaDataStore.edit { it[Keys.MEMORY_ENABLED] = enabled }
    }

    suspend fun setQuickCommands(commands: List<String>) {
        context.aabhaDataStore.edit {
            it[Keys.QUICK_COMMANDS] = commands.joinToString("||")
        }
    }
}
