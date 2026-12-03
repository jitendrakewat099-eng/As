package com.example.device

import android.content.Context
import android.content.Intent

class OpenAppActionHandler : DeviceActionHandler {
    override val id: String = "open_app"
    override val title: String = "Open Installed Apps"
    override val description: String = "Launch installed apps by English or Hindi name via PackageManager"
    override val sampleCommands: List<String> = listOf(
        "Open Chrome",
        "Open Calculator",
        "कैमरा खोलो",
        "यूट्यूब चलाओ"
    )

    private val hindiAppAliases = mapOf(
        "यूट्यूब" to "youtube",
        "क्रोम" to "chrome",
        "कैमरा" to "camera",
        "कैलकुलेटर" to "calculator",
        "घड़ी" to "clock",
        "कैलेंडर" to "calendar",
        "फ़ोन" to "phone",
        "फोन" to "phone",
        "मैसेज" to "messages",
        "गैलरी" to "photos",
        "मैप्स" to "maps",
        "कॉन्टैक्ट्स" to "contacts",
        "प्ले स्टोर" to "play store",
        "व्हाट्सएप" to "whatsapp",
        "स्पॉटिफाई" to "spotify",
        "जीमेल" to "gmail"
    )

    fun queryLaunchableApps(context: Context): List<InstalledAppInfo> {
        val pm = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = pm.queryIntentActivities(mainIntent, 0)
        return resolveInfos
            .mapNotNull { info ->
                val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                if (pkg == context.packageName) return@mapNotNull null
                val label = info.loadLabel(pm)?.toString()?.trim().orEmpty()
                if (label.isBlank()) return@mapNotNull null
                InstalledAppInfo(label = label, packageName = pkg)
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }

    override fun matches(command: String): Boolean {
        val lower = command.lowercase().trim()
        // Exclude explicit settings or flashlight commands handled by dedicated handlers
        if (listOf("settings", "setting", "सेटिंग", "flashlight", "torch", "टॉर्च", "फ्लैशलाइट").any { it in lower }) {
            return false
        }
        val openPrefixes = listOf("open ", "launch ", "start ", "run ")
        val hindiTriggers = listOf("खोलो", "चलाओ", "ओपन करो", "खोलिए")
        return openPrefixes.any { lower.startsWith(it) } || hindiTriggers.any { it in lower }
    }

    private fun extractRequestedAppName(command: String): String {
        var cleaned = command.trim()
        val prefixes = listOf("open ", "launch ", "start ", "run ")
        for (prefix in prefixes) {
            if (cleaned.lowercase().startsWith(prefix)) {
                cleaned = cleaned.substring(prefix.length).trim()
                break
            }
        }
        val suffixes = listOf(" app", " application", " खोलो", " चलाओ", " ओपन करो", " खोलिए")
        for (suffix in suffixes) {
            if (cleaned.lowercase().endsWith(suffix)) {
                cleaned = cleaned.substring(0, cleaned.length - suffix.length).trim()
            }
        }
        return hindiAppAliases[cleaned] ?: cleaned
    }

    override suspend fun execute(
        command: String,
        context: Context,
        bypassConfirmation: Boolean
    ): DeviceActionResult {
        val targetQuery = extractRequestedAppName(command)
        if (targetQuery.isBlank()) {
            return DeviceActionResult.Unavailable(
                actionName = "Open App",
                reason = "Please specify which app you want to open."
            )
        }

        val apps = queryLaunchableApps(context)
        val normalizedQuery = targetQuery.lowercase()
        val matchedApp = apps.firstOrNull { it.label.equals(targetQuery, ignoreCase = true) }
            ?: apps.firstOrNull { it.label.lowercase().contains(normalizedQuery) }
            ?: apps.firstOrNull { normalizedQuery.contains(it.label.lowercase()) }
            ?: apps.firstOrNull { it.packageName.lowercase().contains(normalizedQuery.replace(" ", "")) }

        if (matchedApp == null) {
            return DeviceActionResult.Unavailable(
                actionName = "Open $targetQuery",
                reason = "Could not find an installed launchable app matching \"$targetQuery\"."
            )
        }

        if (!bypassConfirmation) {
            return DeviceActionResult.ConfirmationRequired(
                actionName = "Launch ${matchedApp.label}",
                title = "Open ${matchedApp.label}?",
                detail = "AABHA is ready to launch ${matchedApp.label} (${matchedApp.packageName}). Confirm to switch apps.",
                confirmedCommand = command
            )
        }

        return launchPackage(context, matchedApp)
    }

    fun launchPackage(context: Context, app: InstalledAppInfo): DeviceActionResult {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(app.packageName)
        return if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            try {
                context.startActivity(launchIntent)
                DeviceActionResult.Executed(
                    actionName = "Launched ${app.label}",
                    detail = "Opened ${app.label} (${app.packageName}).",
                    hindiSummary = "${app.label} खोल दिया गया है।"
                )
            } catch (e: Exception) {
                DeviceActionResult.Unavailable(
                    actionName = "Open ${app.label}",
                    reason = "Failed to start ${app.label}: ${e.localizedMessage ?: "launch error"}."
                )
            }
        } else {
            DeviceActionResult.Unavailable(
                actionName = "Open ${app.label}",
                reason = "${app.label} does not expose a launchable activity."
            )
        }
    }
}
