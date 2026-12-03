package com.example.device

import android.content.Context
import android.content.Intent
import android.provider.Settings

data class SystemSettingTarget(
    val id: String,
    val title: String,
    val hindiTitle: String,
    val action: String,
    val keywords: List<String>
)

class SettingsActionHandler : DeviceActionHandler {
    override val id: String = "system_settings"
    override val title: String = "Device Settings"
    override val description: String = "Open Wi-Fi, Bluetooth, Sound, Display, Battery, and System Settings"
    override val sampleCommands: List<String> = listOf(
        "Open Wi-Fi settings",
        "Open Bluetooth settings",
        "वाईफाई सेटिंग खोलो",
        "बैटरी सेटिंग दिखाओ"
    )

    val availableTargets: List<SystemSettingTarget> = listOf(
        SystemSettingTarget(
            id = "wifi",
            title = "Wi-Fi",
            hindiTitle = "वाई-फ़ाई",
            action = Settings.ACTION_WIFI_SETTINGS,
            keywords = listOf("wifi", "wi-fi", "internet", "नेटवर्क", "वाईफाई", "वाई-फाई")
        ),
        SystemSettingTarget(
            id = "bluetooth",
            title = "Bluetooth",
            hindiTitle = "ब्लूटूथ",
            action = Settings.ACTION_BLUETOOTH_SETTINGS,
            keywords = listOf("bluetooth", "ब्लूटूथ")
        ),
        SystemSettingTarget(
            id = "sound",
            title = "Sound & Volume",
            hindiTitle = "साउंड और वॉल्यूम",
            action = Settings.ACTION_SOUND_SETTINGS,
            keywords = listOf("sound", "volume", "audio", "ringtone", "साउंड", "आवाज़", "वॉल्यूम")
        ),
        SystemSettingTarget(
            id = "display",
            title = "Display & Brightness",
            hindiTitle = "डिस्प्ले",
            action = Settings.ACTION_DISPLAY_SETTINGS,
            keywords = listOf("display", "brightness", "screen", "डिस्प्ले", "ब्राइटनेस")
        ),
        SystemSettingTarget(
            id = "battery",
            title = "Battery",
            hindiTitle = "बैटरी",
            action = Intent.ACTION_POWER_USAGE_SUMMARY,
            keywords = listOf("battery", "power", "बैटरी")
        ),
        SystemSettingTarget(
            id = "location",
            title = "Location",
            hindiTitle = "लोकेशन",
            action = Settings.ACTION_LOCATION_SOURCE_SETTINGS,
            keywords = listOf("location", "gps", "लोकेशन")
        ),
        SystemSettingTarget(
            id = "general",
            title = "Device Settings",
            hindiTitle = "सेटिंग्स",
            action = Settings.ACTION_SETTINGS,
            keywords = listOf("settings", "setting", "सेटिंग", "सेटिंग्स")
        )
    )

    override fun matches(command: String): Boolean {
        val lower = command.lowercase()
        val hasActionIntent = listOf(
            "open", "show", "go to", "launch", "settings", "setting",
            "खोलो", "दिखाओ", "सेटिंग", "सेटिंग्स"
        ).any { it in lower }
        if (!hasActionIntent) return false
        return availableTargets.any { target -> target.keywords.any { it in lower } }
    }

    override suspend fun execute(
        command: String,
        context: Context,
        bypassConfirmation: Boolean
    ): DeviceActionResult {
        val lower = command.lowercase()
        val matchedTarget = availableTargets.firstOrNull { target ->
            target.id != "general" && target.keywords.any { it in lower }
        } ?: availableTargets.last()
        return openTarget(context, matchedTarget)
    }

    fun openSettingById(context: Context, id: String): DeviceActionResult {
        val target = availableTargets.firstOrNull { it.id == id } ?: availableTargets.last()
        return openTarget(context, target)
    }

    private fun openTarget(context: Context, target: SystemSettingTarget): DeviceActionResult {
        val intent = Intent(target.action).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            val resolved = intent.resolveActivity(context.packageManager)
            if (resolved != null) {
                context.startActivity(intent)
                DeviceActionResult.Executed(
                    actionName = "Opened ${target.title}",
                    detail = "Navigated to Android ${target.title} settings.",
                    hindiSummary = "${target.hindiTitle} सेटिंग्स खोल दी गई हैं।"
                )
            } else {
                val fallbackIntent = Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(fallbackIntent)
                DeviceActionResult.Executed(
                    actionName = "Opened Settings",
                    detail = "${target.title} screen unavailable; opened main Device Settings instead.",
                    hindiSummary = "मुख्य डिवाइस सेटिंग्स खोल दी गई हैं।"
                )
            }
        } catch (e: Exception) {
            DeviceActionResult.Unavailable(
                actionName = "${target.title} Settings",
                reason = "Could not open ${target.title}: ${e.localizedMessage ?: "activity error"}."
            )
        }
    }
}
