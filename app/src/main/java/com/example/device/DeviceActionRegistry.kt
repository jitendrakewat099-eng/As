package com.example.device

import android.content.Context
import kotlinx.coroutines.flow.StateFlow

/**
 * Modular extensible registry for Android device control capabilities.
 * New DeviceActionHandler implementations can be registered without altering core routing logic.
 */
class DeviceActionRegistry(context: Context) {
    val torchHandler = TorchActionHandler(context)
    val settingsHandler = SettingsActionHandler()
    val openAppHandler = OpenAppActionHandler()
    val alarmHandler = AlarmActionHandler()

    private val _handlers = mutableListOf<DeviceActionHandler>(
        torchHandler,
        settingsHandler,
        openAppHandler,
        alarmHandler
    )

    val isTorchOn: StateFlow<Boolean> get() = torchHandler.isTorchOn

    fun registerHandler(handler: DeviceActionHandler) {
        if (_handlers.none { it.id == handler.id }) {
            _handlers.add(handler)
        }
    }

    fun getRegisteredHandlers(): List<DeviceActionHandler> = _handlers.toList()

    suspend fun parseAndExecute(
        command: String,
        context: Context,
        bypassConfirmation: Boolean = false
    ): DeviceActionResult {
        val matched = _handlers.firstOrNull { it.matches(command) } ?: return DeviceActionResult.NotMatched
        return matched.execute(command, context, bypassConfirmation)
    }

    fun release() {
        torchHandler.unregister()
    }
}
