package com.example.device

import android.content.Context
import android.content.Intent
import android.provider.AlarmClock

class AlarmActionHandler : DeviceActionHandler {
    override val id: String = "alarm_timer"
    override val title: String = "Alarms & Timers"
    override val description: String = "Open system alarms or timers via Android AlarmClock intents"
    override val sampleCommands: List<String> = listOf(
        "Show alarms",
        "Open timer",
        "अलार्म दिखाओ"
    )

    override fun matches(command: String): Boolean {
        val lower = command.lowercase()
        return listOf("alarm", "timer", "अलार्म", "टाइमर").any { it in lower }
    }

    override suspend fun execute(
        command: String,
        context: Context,
        bypassConfirmation: Boolean
    ): DeviceActionResult {
        val lower = command.lowercase()
        val isTimer = "timer" in lower || "टाइमर" in lower
        val action = if (isTimer) AlarmClock.ACTION_SHOW_TIMERS else AlarmClock.ACTION_SHOW_ALARMS
        val intent = Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
                DeviceActionResult.Executed(
                    actionName = if (isTimer) "Opened Timers" else "Opened Alarms",
                    detail = if (isTimer) "Opened system timers." else "Opened system alarms.",
                    hindiSummary = if (isTimer) "टाइमर खोल दिया गया है।" else "अलार्म स्क्रीन खोल दी गई है।"
                )
            } else {
                DeviceActionResult.Unavailable(
                    actionName = if (isTimer) "Timers" else "Alarms",
                    reason = "No Clock/Alarm handler app is available on this device."
                )
            }
        } catch (e: Exception) {
            DeviceActionResult.Unavailable(
                actionName = "Clock",
                reason = "Unable to open Clock app: ${e.localizedMessage ?: "error"}."
            )
        }
    }
}
