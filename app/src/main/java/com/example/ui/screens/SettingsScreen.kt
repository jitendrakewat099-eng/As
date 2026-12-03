package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.settings.UserSettings
import com.example.ui.components.GlassCard
import com.example.ui.components.SampleAiNoticePill
import com.example.ui.theme.CoralError
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassCardFill
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.NeonLavender
import com.example.ui.theme.PulseMagenta
import com.example.ui.theme.SoftLilac
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    settings: UserSettings,
    isSampleAiMode: Boolean,
    onUpdateUserName: (String) -> Unit,
    onUpdateGlowIntensity: (Float) -> Unit,
    onUpdateAutoSpeak: (Boolean) -> Unit,
    onUpdateTtsPitch: (Float) -> Unit,
    onUpdateTtsSpeed: (Float) -> Unit,
    onUpdateContinuousVoice: (Boolean) -> Unit,
    onUpdateMemoryEnabled: (Boolean) -> Unit,
    onUpdateQuickCommands: (List<String>) -> Unit,
    onTestHindiVoice: () -> Unit,
    onClearChatHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    var nameDraft by remember(settings.userName) { mutableStateOf(settings.userName) }
    var commandsDraft by remember(settings.quickCommands) {
        mutableStateOf(settings.quickCommands.joinToString("\n"))
    }
    var showClearDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 720.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = stringResource(id = R.string.settings_title),
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary
            )
            Text(
                text = "Customize AABHA AI interface, Hindi voice & memory",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }

        if (isSampleAiMode) {
            item { SampleAiNoticePill() }
        }

        // Profile
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Person, contentDescription = null, tint = NeonLavender)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Profile Identity", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = nameDraft,
                        onValueChange = { nameDraft = it },
                        label = { Text("Your Name") },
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
                        modifier = Modifier.weight(1f).testTag("settings_name_input")
                    )
                    Button(
                        onClick = { onUpdateUserName(nameDraft) },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                        modifier = Modifier.height(52.dp).testTag("settings_name_save")
                    ) {
                        Text("Save", color = TextPrimary)
                    }
                }
            }
        }

        // Neon Glow Intensity
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = PulseMagenta)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Theme Glow Intensity (${"%.1f".format(settings.glowIntensity)}x)",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }
                Slider(
                    value = settings.glowIntensity,
                    onValueChange = onUpdateGlowIntensity,
                    valueRange = 0.3f..1.4f,
                    colors = SliderDefaults.colors(
                        thumbColor = PulseMagenta,
                        activeTrackColor = ElectricViolet
                    ),
                    modifier = Modifier.testTag("settings_glow_slider")
                )
            }
        }

        // Hindi Voice & TTS Controls
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = NeonLavender)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Hindi Voice & Speech (hi-IN)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                }
                Spacer(modifier = Modifier.height(8.dp))

                SettingSwitchRow(
                    title = "Auto-Speak Voice Replies",
                    subtitle = "Speak AABHA's answers aloud in Hindi TTS",
                    checked = settings.autoSpeakReplies,
                    testTag = "settings_autospeak_switch",
                    onCheckedChange = onUpdateAutoSpeak
                )

                SettingSwitchRow(
                    title = "Hands-Free Wake Listening",
                    subtitle = "Highlight orb ready state on Voice screen launch",
                    checked = settings.continuousVoiceMode,
                    testTag = "settings_continuous_switch",
                    onCheckedChange = onUpdateContinuousVoice
                )

                Spacer(modifier = Modifier.height(8.dp))
                Text("TTS Pitch: ${"%.2f".format(settings.ttsPitch)}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Slider(
                    value = settings.ttsPitch,
                    onValueChange = onUpdateTtsPitch,
                    valueRange = 0.7f..1.4f,
                    colors = SliderDefaults.colors(thumbColor = NeonLavender, activeTrackColor = ElectricViolet),
                    modifier = Modifier.testTag("settings_pitch_slider")
                )

                Text("TTS Speed: ${"%.2f".format(settings.ttsSpeed)}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Slider(
                    value = settings.ttsSpeed,
                    onValueChange = onUpdateTtsSpeed,
                    valueRange = 0.7f..1.5f,
                    colors = SliderDefaults.colors(thumbColor = NeonLavender, activeTrackColor = ElectricViolet),
                    modifier = Modifier.testTag("settings_speed_slider")
                )

                OutlinedButton(
                    onClick = onTestHindiVoice,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_test_tts_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = SoftLilac)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Test Hindi Voice (नमस्ते!)", color = SoftLilac)
                }
            }
        }

        // Memory Toggle
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Memory, contentDescription = null, tint = NeonLavender)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Memory System", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                }
                Spacer(modifier = Modifier.height(6.dp))
                SettingSwitchRow(
                    title = "Enable Context Memory",
                    subtitle = "Inject saved memories & detect new details automatically",
                    checked = settings.memoryEnabled,
                    testTag = "settings_memory_switch",
                    onCheckedChange = onUpdateMemoryEnabled
                )
            }
        }

        // Quick Command Shortcuts Editor
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Dashboard Quick Command Shortcuts", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(
                    text = "One command per line (shown on Home dashboard)",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = commandsDraft,
                    onValueChange = { commandsDraft = it },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonLavender,
                        unfocusedBorderColor = GlassBorderSubtle,
                        focusedContainerColor = GlassCardFill,
                        unfocusedContainerColor = GlassCardFill,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("settings_shortcuts_input")
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        val parsed = commandsDraft.lines().map { it.trim() }.filter { it.isNotEmpty() }
                        if (parsed.isNotEmpty()) {
                            onUpdateQuickCommands(parsed)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_shortcuts_save")
                ) {
                    Text("Update Shortcuts", color = TextPrimary)
                }
            }
        }

        // Clear History
        item {
            OutlinedButton(
                onClick = { showClearDialog = true },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_clear_history_button")
            ) {
                Icon(Icons.Rounded.DeleteSweep, contentDescription = null, tint = CoralError)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Clear All Chat History", color = CoralError)
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = MidnightSurface,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = { Text("Clear Chat History?") },
            text = { Text("This deletes all saved conversation threads while preserving your Memory entries.") },
            confirmButton = {
                Button(
                    onClick = {
                        showClearDialog = false
                        onClearChatHistory()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralError)
                ) {
                    Text("Clear", color = TextPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = TextPrimary,
                checkedTrackColor = ElectricViolet
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
