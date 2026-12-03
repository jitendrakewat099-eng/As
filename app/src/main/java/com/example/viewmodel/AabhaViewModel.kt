package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiRepository
import com.example.ai.PlaceholderAiRepository
import com.example.data.local.AabhaDatabase
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ChatRole
import com.example.data.local.ChatSessionEntity
import com.example.data.local.MemoryCategory
import com.example.data.local.MemoryEntity
import com.example.data.local.PromptMode
import com.example.data.repository.ChatRepository
import com.example.data.repository.MemoryRepository
import com.example.data.settings.SettingsRepository
import com.example.data.settings.UserSettings
import com.example.device.DeviceActionHandler
import com.example.device.DeviceActionRegistry
import com.example.device.DeviceActionResult
import com.example.device.InstalledAppInfo
import com.example.device.SystemSettingTarget
import com.example.voice.HindiVoiceController
import com.example.voice.OrbState
import com.example.voice.VoiceEngineState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PendingDeviceConfirmation(
    val actionName: String,
    val title: String,
    val detail: String,
    val confirmedCommand: String
)

class AabhaViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext: Context = application.applicationContext
    private val database = AabhaDatabase.getInstance(appContext)
    private val memoryRepository = MemoryRepository(database.memoryDao())
    private val chatRepository = ChatRepository(database.chatDao())
    private val settingsRepository = SettingsRepository(appContext)
    private val deviceRegistry = DeviceActionRegistry(appContext)
    private val aiRepository: AiRepository = PlaceholderAiRepository()

    val isSampleAiMode: Boolean = aiRepository.isSampleMode

    val settings: StateFlow<UserSettings> = settingsRepository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    val memories: StateFlow<List<MemoryEntity>> = memoryRepository.allMemories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sessions: StateFlow<List<ChatSessionEntity>> = chatRepository.sessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _activeSessionId = MutableStateFlow<Long?>(null)
    val activeSessionId: StateFlow<Long?> = _activeSessionId.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeMessages: StateFlow<List<ChatMessageEntity>> = _activeSessionId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else chatRepository.observeMessages(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedMode = MutableStateFlow(PromptMode.SMART_CHAT)
    val selectedMode: StateFlow<PromptMode> = _selectedMode.asStateFlow()

    private val _streamingText = MutableStateFlow("")
    val streamingText: StateFlow<String> = _streamingText.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _lastVoiceReply = MutableStateFlow("")
    val lastVoiceReply: StateFlow<String> = _lastVoiceReply.asStateFlow()

    private val _lastDeviceFeedback = MutableStateFlow<String?>(null)
    val lastDeviceFeedback: StateFlow<String?> = _lastDeviceFeedback.asStateFlow()

    private val _pendingConfirmation = MutableStateFlow<PendingDeviceConfirmation?>(null)
    val pendingConfirmation: StateFlow<PendingDeviceConfirmation?> = _pendingConfirmation.asStateFlow()

    private val _installedApps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    val installedApps: StateFlow<List<InstalledAppInfo>> = _installedApps.asStateFlow()

    val isTorchOn: StateFlow<Boolean> = deviceRegistry.isTorchOn
    val hasFlashHardware: Boolean = deviceRegistry.torchHandler.hasFlashHardware()
    val systemSettingTargets: List<SystemSettingTarget> = deviceRegistry.settingsHandler.availableTargets
    val registeredActionHandlers: List<DeviceActionHandler> = deviceRegistry.getRegisteredHandlers()

    val voiceController = HindiVoiceController(appContext) { spokenText ->
        handleVoicePrompt(spokenText)
    }

    val voiceState: StateFlow<VoiceEngineState> = voiceController.state

    private var generationJob: Job? = null

    init {
        viewModelScope.launch {
            settingsRepository.settingsFlow.collect { userSettings ->
                voiceController.updateVoiceParams(userSettings.ttsPitch, userSettings.ttsSpeed)
            }
        }
        refreshInstalledApps()
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            _installedApps.value = deviceRegistry.openAppHandler.queryLaunchableApps(appContext)
        }
    }

    fun selectMode(mode: PromptMode) {
        _selectedMode.value = mode
        val currentId = _activeSessionId.value
        if (currentId != null) {
            viewModelScope.launch {
                chatRepository.updateSessionMode(currentId, mode)
            }
        }
    }

    fun startNewChat(mode: PromptMode = PromptMode.SMART_CHAT) {
        _selectedMode.value = mode
        _activeSessionId.value = null
        _streamingText.value = ""
    }

    fun openSession(session: ChatSessionEntity) {
        _activeSessionId.value = session.id
        _selectedMode.value = runCatching { PromptMode.valueOf(session.mode) }.getOrDefault(PromptMode.SMART_CHAT)
        _streamingText.value = ""
    }

    fun deleteSession(sessionId: Long) {
        viewModelScope.launch {
            chatRepository.deleteSession(sessionId)
            if (_activeSessionId.value == sessionId) {
                _activeSessionId.value = null
            }
        }
    }

    fun sendChatPrompt(rawPrompt: String, speakReplyAfter: Boolean = false) {
        val prompt = rawPrompt.trim()
        if (prompt.isBlank() || _isGenerating.value) return

        generationJob?.cancel()
        generationJob = viewModelScope.launch {
            val sessionId = _activeSessionId.value ?: chatRepository.createSession(
                title = prompt.take(36),
                mode = _selectedMode.value
            ).also { _activeSessionId.value = it }

            chatRepository.appendMessage(sessionId, ChatRole.USER, prompt)

            // 1. Auto-save memory if enabled and user stated a personal detail / remember instruction
            val currentSettings = settings.value
            var savedMemoryBanner: String? = null
            if (currentSettings.memoryEnabled) {
                val detected = memoryRepository.detectMemoryInPrompt(prompt)
                if (detected != null) {
                    memoryRepository.addMemory(detected.category, detected.title, detected.content)
                    if (detected.category == MemoryCategory.IDENTITY && detected.title == "User Name") {
                        settingsRepository.setUserName(detected.content)
                    }
                    savedMemoryBanner = "Saved to Memory: ${detected.title} — ${detected.content}"
                }
            }

            // 2. Check Phone Control Device Action Engine first
            when (val deviceResult = deviceRegistry.parseAndExecute(prompt, appContext, bypassConfirmation = false)) {
                is DeviceActionResult.Executed -> {
                    val replyText = if (speakReplyAfter) deviceResult.hindiSummary else "${deviceResult.actionName}: ${deviceResult.detail}"
                    chatRepository.appendMessage(
                        sessionId = sessionId,
                        role = ChatRole.DEVICE_ACTION,
                        content = "${deviceResult.detail}\n(${deviceResult.hindiSummary})",
                        actionLabel = deviceResult.actionName
                    )
                    _lastDeviceFeedback.value = "${deviceResult.actionName} — ${deviceResult.detail}"
                    _lastVoiceReply.value = replyText
                    if (speakReplyAfter && currentSettings.autoSpeakReplies) {
                        voiceController.speak(deviceResult.hindiSummary)
                    } else if (speakReplyAfter) {
                        voiceController.setOrbIdle()
                    }
                    return@launch
                }

                is DeviceActionResult.ConfirmationRequired -> {
                    _pendingConfirmation.value = PendingDeviceConfirmation(
                        actionName = deviceResult.actionName,
                        title = deviceResult.title,
                        detail = deviceResult.detail,
                        confirmedCommand = deviceResult.confirmedCommand
                    )
                    chatRepository.appendMessage(
                        sessionId = sessionId,
                        role = ChatRole.DEVICE_ACTION,
                        content = "${deviceResult.title} — Waiting for your confirmation.",
                        actionLabel = deviceResult.actionName
                    )
                    _lastVoiceReply.value = deviceResult.title
                    if (speakReplyAfter && currentSettings.autoSpeakReplies) {
                        voiceController.speak(deviceResult.title)
                    } else if (speakReplyAfter) {
                        voiceController.setOrbIdle()
                    }
                    return@launch
                }

                is DeviceActionResult.Unavailable -> {
                    chatRepository.appendMessage(
                        sessionId = sessionId,
                        role = ChatRole.DEVICE_ACTION,
                        content = deviceResult.reason,
                        actionLabel = "${deviceResult.actionName} Unavailable"
                    )
                    _lastDeviceFeedback.value = deviceResult.reason
                    _lastVoiceReply.value = deviceResult.reason
                    if (speakReplyAfter && currentSettings.autoSpeakReplies) {
                        voiceController.speak(deviceResult.reason)
                    } else if (speakReplyAfter) {
                        voiceController.setOrbIdle()
                    }
                    return@launch
                }

                DeviceActionResult.NotMatched -> {
                    // Continue to AI Brain
                }
            }

            // 3. Stream reply from AiRepository with active Memory Context injection
            _isGenerating.value = true
            _streamingText.value = ""
            if (speakReplyAfter) {
                voiceController.setOrbThinking()
            }

            val memoryContext = if (currentSettings.memoryEnabled) {
                memoryRepository.buildContextString(memoryRepository.getSnapshot())
            } else {
                ""
            }
            val historySnapshot = chatRepository.getMessagesSnapshot(sessionId)

            var finalContent = ""
            aiRepository.streamReply(
                prompt = prompt,
                mode = _selectedMode.value,
                history = historySnapshot,
                memoryContext = memoryContext,
                userName = currentSettings.userName
            ).collect { update ->
                _streamingText.value = update.partialText
                if (update.isComplete) {
                    finalContent = update.partialText
                }
            }

            val fullWithMemoryNote = if (savedMemoryBanner != null) {
                "$finalContent\n\n_$savedMemoryBanner _"
            } else {
                finalContent
            }

            chatRepository.appendMessage(
                sessionId = sessionId,
                role = ChatRole.ASSISTANT,
                content = fullWithMemoryNote,
                isSampleOutput = aiRepository.isSampleMode
            )

            _streamingText.value = ""
            _isGenerating.value = false
            _lastVoiceReply.value = finalContent

            if (speakReplyAfter && currentSettings.autoSpeakReplies) {
                voiceController.speak(finalContent)
            } else if (speakReplyAfter) {
                voiceController.setOrbIdle()
            }
        }
    }

    fun handleVoicePrompt(spokenText: String) {
        if (spokenText.isBlank()) {
            voiceController.setOrbIdle()
            return
        }
        sendChatPrompt(spokenText, speakReplyAfter = true)
    }

    fun onVoiceOrbTapped(hasAudioPermission: Boolean, requestPermission: () -> Unit) {
        when (voiceState.value.orbState) {
            OrbState.IDLE -> {
                if (hasAudioPermission) {
                    voiceController.startListening()
                } else {
                    requestPermission()
                }
            }
            OrbState.LISTENING -> voiceController.stopListening()
            OrbState.SPEAKING -> voiceController.stopSpeaking()
            OrbState.THINKING -> {
                generationJob?.cancel()
                _isGenerating.value = false
                _streamingText.value = ""
                voiceController.setOrbIdle()
            }
        }
    }

    fun confirmPendingDeviceAction() {
        val pending = _pendingConfirmation.value ?: return
        _pendingConfirmation.value = null
        viewModelScope.launch {
            val result = deviceRegistry.parseAndExecute(
                command = pending.confirmedCommand,
                context = appContext,
                bypassConfirmation = true
            )
            when (result) {
                is DeviceActionResult.Executed -> {
                    _lastDeviceFeedback.value = "${result.actionName}: ${result.detail}"
                    _activeSessionId.value?.let { id ->
                        chatRepository.appendMessage(id, ChatRole.DEVICE_ACTION, result.detail, result.actionName)
                    }
                }
                is DeviceActionResult.Unavailable -> {
                    _lastDeviceFeedback.value = result.reason
                    Toast.makeText(appContext, result.reason, Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }
    }

    fun dismissPendingConfirmation() {
        _pendingConfirmation.value = null
    }

    fun toggleTorchDirect() {
        val target = !isTorchOn.value
        val result = deviceRegistry.torchHandler.setTorch(target)
        _lastDeviceFeedback.value = when (result) {
            is DeviceActionResult.Executed -> result.detail
            is DeviceActionResult.Unavailable -> result.reason
            else -> null
        }
    }

    fun openSystemSettingDirect(settingId: String) {
        val result = deviceRegistry.settingsHandler.openSettingById(appContext, settingId)
        _lastDeviceFeedback.value = when (result) {
            is DeviceActionResult.Executed -> result.detail
            is DeviceActionResult.Unavailable -> result.reason
            else -> null
        }
    }

    fun launchInstalledAppDirect(app: InstalledAppInfo) {
        val result = deviceRegistry.openAppHandler.launchPackage(appContext, app)
        _lastDeviceFeedback.value = when (result) {
            is DeviceActionResult.Executed -> result.detail
            is DeviceActionResult.Unavailable -> result.reason
            else -> null
        }
    }

    fun clearDeviceFeedback() {
        _lastDeviceFeedback.value = null
    }

    // Memory Manager actions
    fun addMemory(category: MemoryCategory, title: String, content: String) {
        if (title.isBlank() || content.isBlank()) return
        viewModelScope.launch {
            memoryRepository.addMemory(category, title, content)
        }
    }

    fun updateMemory(memory: MemoryEntity, category: MemoryCategory, title: String, content: String) {
        if (title.isBlank() || content.isBlank()) return
        viewModelScope.launch {
            memoryRepository.updateMemory(memory, category, title, content)
        }
    }

    fun deleteMemory(memory: MemoryEntity) {
        viewModelScope.launch {
            memoryRepository.deleteMemory(memory)
        }
    }

    // Settings actions
    fun updateUserName(name: String) = viewModelScope.launch { settingsRepository.setUserName(name) }
    fun updateGlowIntensity(value: Float) = viewModelScope.launch { settingsRepository.setGlowIntensity(value) }
    fun updateAutoSpeak(enabled: Boolean) = viewModelScope.launch { settingsRepository.setAutoSpeakReplies(enabled) }
    fun updateTtsPitch(pitch: Float) = viewModelScope.launch { settingsRepository.setTtsPitch(pitch) }
    fun updateTtsSpeed(speed: Float) = viewModelScope.launch { settingsRepository.setTtsSpeed(speed) }
    fun updateContinuousVoice(enabled: Boolean) = viewModelScope.launch { settingsRepository.setContinuousVoiceMode(enabled) }
    fun updateMemoryEnabled(enabled: Boolean) = viewModelScope.launch { settingsRepository.setMemoryEnabled(enabled) }
    fun updateQuickCommands(commands: List<String>) = viewModelScope.launch { settingsRepository.setQuickCommands(commands) }
    fun clearAllChatHistory() = viewModelScope.launch {
        chatRepository.clearAllSessions()
        _activeSessionId.value = null
    }

    override fun onCleared() {
        super.onCleared()
        voiceController.release()
        deviceRegistry.release()
    }
}
