package com.example.device

import android.content.Context

data class InstalledAppInfo(
    val label: String,
    val packageName: String
)

sealed interface DeviceActionResult {
    data class Executed(
        val actionName: String,
        val detail: String,
        val hindiSummary: String
    ) : DeviceActionResult

    data class ConfirmationRequired(
        val actionName: String,
        val title: String,
        val detail: String,
        val confirmedCommand: String
    ) : DeviceActionResult

    data class Unavailable(
        val actionName: String,
        val reason: String
    ) : DeviceActionResult

    data object NotMatched : DeviceActionResult
}

interface DeviceActionHandler {
    val id: String
    val title: String
    val description: String
    val sampleCommands: List<String>

    fun matches(command: String): Boolean
    suspend fun execute(command: String, context: Context, bypassConfirmation: Boolean = false): DeviceActionResult
}
