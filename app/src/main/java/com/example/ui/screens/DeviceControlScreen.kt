package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Launch
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.device.DeviceActionHandler
import com.example.device.InstalledAppInfo
import com.example.device.SystemSettingTarget
import com.example.ui.components.GlassCard
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassCardElevated
import com.example.ui.theme.GlassCardFill
import com.example.ui.theme.NeonLavender
import com.example.ui.theme.PulseMagenta
import com.example.ui.theme.SoftLilac
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DeviceControlScreen(
    isTorchOn: Boolean,
    hasFlashHardware: Boolean,
    lastFeedback: String?,
    settingTargets: List<SystemSettingTarget>,
    installedApps: List<InstalledAppInfo>,
    registeredHandlers: List<DeviceActionHandler>,
    onToggleTorch: () -> Unit,
    onOpenSetting: (String) -> Unit,
    onLaunchApp: (InstalledAppInfo) -> Unit,
    onRunTextCommand: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var commandInput by remember { mutableStateOf("") }
    var appFilter by remember { mutableStateOf("") }

    val filteredApps = remember(installedApps, appFilter) {
        if (appFilter.isBlank()) installedApps
        else installedApps.filter { it.label.contains(appFilter, ignoreCase = true) }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 740.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(48.dp).testTag("device_control_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = SoftLilac
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(
                        text = stringResource(id = R.string.device_control_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                    Text(
                        text = "Extensible Android Intent & Hardware Registry",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberCyan
                    )
                }
            }
        }

        if (!lastFeedback.isNullOrBlank()) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = EmeraldOnline.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, EmeraldOnline.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = lastFeedback,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        // 1. Torch Control Card
        item {
            GlassCard(highlighted = isTorchOn, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background((if (isTorchOn) PulseMagenta else ElectricViolet).copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isTorchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                                contentDescription = stringResource(id = R.string.flashlight_title),
                                tint = if (isTorchOn) PulseMagenta else NeonLavender
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = stringResource(id = R.string.flashlight_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = if (hasFlashHardware) {
                                    if (isTorchOn) "Torch is currently ON" else "Ready • CameraManager"
                                } else {
                                    "No flash hardware detected on this device"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                    }

                    Switch(
                        checked = isTorchOn,
                        onCheckedChange = { onToggleTorch() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = TextPrimary,
                            checkedTrackColor = PulseMagenta
                        ),
                        modifier = Modifier.testTag("torch_switch")
                    )
                }
            }
        }

        // 2. Natural Command Runner
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Run Voice / Text Action Command",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = commandInput,
                        onValueChange = { commandInput = it },
                        placeholder = { Text("e.g. Open Chrome or टॉर्च चालू करो", color = TextMuted) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyan,
                            unfocusedBorderColor = GlassBorderSubtle,
                            focusedContainerColor = GlassCardFill,
                            unfocusedContainerColor = GlassCardFill,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.weight(1f).testTag("device_command_input")
                    )
                    Button(
                        onClick = {
                            if (commandInput.isNotBlank()) {
                                val cmd = commandInput
                                commandInput = ""
                                onRunTextCommand(cmd)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(52.dp).testTag("device_command_run")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = "Execute", tint = TextPrimary)
                    }
                }
            }
        }

        // 3. System Settings Quick Jump
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(id = R.string.system_settings_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextSecondary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    settingTargets.forEach { target ->
                        AssistChip(
                            onClick = { onOpenSetting(target.id) },
                            label = { Text(target.title, style = MaterialTheme.typography.labelMedium) },
                            leadingIcon = {
                                Icon(
                                    imageVector = settingIconFor(target.id),
                                    contentDescription = null,
                                    tint = CyberCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = GlassCardElevated,
                                labelColor = TextPrimary
                            ),
                            border = BorderStroke(1.dp, GlassBorderSubtle),
                            modifier = Modifier.testTag("setting_chip_${target.id}")
                        )
                    }
                }
            }
        }

        // 4. Registered Modular Capabilities
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Action Registry Modules (${registeredHandlers.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                registeredHandlers.forEach { handler ->
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        Text(
                            text = "• ${handler.title}",
                            style = MaterialTheme.typography.labelLarge,
                            color = NeonLavender
                        )
                        Text(
                            text = "${handler.description} — Try: ${handler.sampleCommands.take(2).joinToString(" / ")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }
            }
        }

        // 5. Installed Launchable Apps
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "${stringResource(id = R.string.installed_apps_title)} (${filteredApps.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextSecondary
                )
                OutlinedTextField(
                    value = appFilter,
                    onValueChange = { appFilter = it },
                    placeholder = { Text("Filter installed apps…", color = TextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonLavender,
                        unfocusedBorderColor = GlassBorderSubtle,
                        focusedContainerColor = GlassCardFill,
                        unfocusedContainerColor = GlassCardFill,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("app_filter_input")
                )
            }
        }

        items(filteredApps.take(24), key = { it.packageName }) { app ->
            GlassCard(
                cornerRadius = 16.dp,
                onClick = { onLaunchApp(app) },
                modifier = Modifier.fillMaxWidth().testTag("launch_app_${app.packageName}")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = app.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = app.packageName,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Launch,
                        contentDescription = "Launch ${app.label}",
                        tint = NeonLavender
                    )
                }
            }
        }
    }
}

private fun settingIconFor(id: String): ImageVector = when (id) {
    "wifi" -> Icons.Rounded.Wifi
    "bluetooth" -> Icons.Rounded.Bluetooth
    "sound" -> Icons.Rounded.VolumeUp
    "display" -> Icons.Rounded.Brightness6
    "battery" -> Icons.Rounded.BatteryChargingFull
    "location" -> Icons.Rounded.LocationOn
    else -> Icons.Rounded.Settings
}
