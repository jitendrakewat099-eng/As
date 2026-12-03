package com.example.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale
import java.util.UUID

enum class OrbState {
    IDLE,
    LISTENING,
    THINKING,
    SPEAKING
}

data class VoiceEngineState(
    val orbState: OrbState = OrbState.IDLE,
    val partialTranscript: String = "",
    val finalTranscript: String = "",
    val rmsDb: Float = 0f,
    val isMuted: Boolean = false,
    val sttAvailable: Boolean = true,
    val ttsReady: Boolean = false,
    val ttsHindiSupported: Boolean = false,
    val errorMessage: String? = null
)

class HindiVoiceController(
    context: Context,
    private val onFinalSpeechResult: (String) -> Unit
) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())

    private val _state = MutableStateFlow(
        VoiceEngineState(
            sttAvailable = SpeechRecognizer.isRecognitionAvailable(appContext)
        )
    )
    val state: StateFlow<VoiceEngineState> = _state.asStateFlow()

    private var speechRecognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private var currentPitch: Float = 1.0f
    private var currentSpeed: Float = 1.0f

    init {
        initTextToSpeech()
    }

    private fun initTextToSpeech() {
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val hindiLocale = Locale.forLanguageTag("hi-IN")
                val result = tts?.setLanguage(hindiLocale) ?: TextToSpeech.LANG_NOT_SUPPORTED
                val hindiOk = result != TextToSpeech.LANG_MISSING_DATA &&
                    result != TextToSpeech.LANG_NOT_SUPPORTED
                if (!hindiOk) {
                    tts?.setLanguage(Locale.ENGLISH)
                }
                tts?.setPitch(currentPitch)
                tts?.setSpeechRate(currentSpeed)
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _state.update { it.copy(orbState = OrbState.SPEAKING) }
                    }

                    override fun onDone(utteranceId: String?) {
                        mainHandler.post {
                            _state.update {
                                if (it.orbState == OrbState.SPEAKING) it.copy(orbState = OrbState.IDLE) else it
                            }
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        mainHandler.post {
                            _state.update { it.copy(orbState = OrbState.IDLE) }
                        }
                    }
                })
                _state.update {
                    it.copy(ttsReady = true, ttsHindiSupported = hindiOk)
                }
            } else {
                _state.update {
                    it.copy(ttsReady = false, ttsHindiSupported = false)
                }
            }
        }
    }

    fun updateVoiceParams(pitch: Float, speed: Float) {
        currentPitch = pitch.coerceIn(0.6f, 1.5f)
        currentSpeed = speed.coerceIn(0.6f, 1.6f)
        tts?.setPitch(currentPitch)
        tts?.setSpeechRate(currentSpeed)
    }

    fun toggleMute(): Boolean {
        val nextMuted = !_state.value.isMuted
        if (nextMuted) {
            stopSpeaking()
        }
        _state.update { it.copy(isMuted = nextMuted) }
        return nextMuted
    }

    fun setOrbThinking() {
        _state.update { it.copy(orbState = OrbState.THINKING, errorMessage = null) }
    }

    fun setOrbIdle() {
        _state.update { it.copy(orbState = OrbState.IDLE, rmsDb = 0f) }
    }

    fun clearError() {
        _state.update { it.copy(errorMessage = null) }
    }

    fun startListening() {
        mainHandler.post {
            stopSpeakingInternal()
            val available = SpeechRecognizer.isRecognitionAvailable(appContext)
            if (!available) {
                _state.update {
                    it.copy(
                        sttAvailable = false,
                        orbState = OrbState.IDLE,
                        errorMessage = "Hindi Speech Recognition service is unavailable on this device/emulator. You can still type prompts in the input box below."
                    )
                }
                return@post
            }

            try {
                speechRecognizer?.destroy()
                speechRecognizer = SpeechRecognizer.createSpeechRecognizer(appContext).apply {
                    setRecognitionListener(createRecognitionListener())
                }
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "hi-IN")
                    putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, true)
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
                    putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, appContext.packageName)
                }
                _state.update {
                    it.copy(
                        sttAvailable = true,
                        orbState = OrbState.LISTENING,
                        partialTranscript = "",
                        errorMessage = null
                    )
                }
                speechRecognizer?.startListening(intent)
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        orbState = OrbState.IDLE,
                        errorMessage = "Could not start Hindi listening: ${e.localizedMessage ?: "unknown error"}"
                    )
                }
            }
        }
    }

    fun stopListening() {
        mainHandler.post {
            try {
                speechRecognizer?.stopListening()
            } catch (_: Exception) {
            }
            _state.update {
                if (it.orbState == OrbState.LISTENING) it.copy(orbState = OrbState.IDLE, rmsDb = 0f) else it
            }
        }
    }

    fun speak(text: String) {
        val cleanText = text
            .replace(Regex("```[\\s\\S]*?```"), "Code block generated on screen.")
            .replace(Regex("[*_`#>]"), "")
            .trim()
        if (cleanText.isBlank() || _state.value.isMuted || !_state.value.ttsReady) {
            _state.update { it.copy(orbState = OrbState.IDLE) }
            return
        }
        mainHandler.post {
            tts?.setPitch(currentPitch)
            tts?.setSpeechRate(currentSpeed)
            val utteranceId = UUID.randomUUID().toString()
            _state.update { it.copy(orbState = OrbState.SPEAKING) }
            tts?.speak(cleanText.take(1200), TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        }
    }

    fun stopSpeaking() {
        mainHandler.post {
            stopSpeakingInternal()
            _state.update {
                if (it.orbState == OrbState.SPEAKING) it.copy(orbState = OrbState.IDLE) else it
            }
        }
    }

    private fun stopSpeakingInternal() {
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
    }

    private fun createRecognitionListener() = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
            _state.update { it.copy(orbState = OrbState.LISTENING, errorMessage = null) }
        }

        override fun onBeginningOfSpeech() {}

        override fun onRmsChanged(rmsdB: Float) {
            _state.update { it.copy(rmsDb = rmsdB.coerceIn(0f, 12f)) }
        }

        override fun onBufferReceived(buffer: ByteArray?) {}

        override fun onEndOfSpeech() {
            _state.update { it.copy(rmsDb = 0f) }
        }

        override fun onError(error: Int) {
            val message = when (error) {
                SpeechRecognizer.ERROR_NO_MATCH -> "आवाज़ स्पष्ट नहीं मिली — कृपया फिर से बोलें।"
                SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "कोई आवाज़ सुनाई नहीं दी — माइक पर टैप करके पुनः बोलें।"
                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is required."
                SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                    "Speech recognition network unavailable. Check connection or type your Hindi prompt below."
                SpeechRecognizer.ERROR_AUDIO -> "Audio recording error on this device."
                else -> "Voice recognition paused (code $error). You can type below or tap orb to retry."
            }
            _state.update {
                it.copy(orbState = OrbState.IDLE, rmsDb = 0f, errorMessage = message)
            }
        }

        override fun onResults(results: Bundle?) {
            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            val spoken = matches?.firstOrNull()?.trim().orEmpty()
            if (spoken.isNotBlank()) {
                _state.update {
                    it.copy(
                        finalTranscript = spoken,
                        partialTranscript = spoken,
                        orbState = OrbState.THINKING,
                        rmsDb = 0f
                    )
                }
                onFinalSpeechResult(spoken)
            } else {
                _state.update { it.copy(orbState = OrbState.IDLE, rmsDb = 0f) }
            }
        }

        override fun onPartialResults(partialResults: Bundle?) {
            val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull()?.trim().orEmpty()
            if (partial.isNotBlank()) {
                _state.update { it.copy(partialTranscript = partial) }
            }
        }

        override fun onEvent(eventType: Int, params: Bundle?) {}
    }

    fun release() {
        mainHandler.post {
            try {
                speechRecognizer?.destroy()
                speechRecognizer = null
                tts?.stop()
                tts?.shutdown()
                tts = null
            } catch (_: Exception) {
            }
        }
    }
}
