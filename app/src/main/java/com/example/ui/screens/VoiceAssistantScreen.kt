package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.ui.components.AabhaCoreOrb
import com.example.ui.components.GlassCard
import com.example.ui.components.SampleAiNoticePill
import com.example.ui.theme.CoralError
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.GlassBorderBright
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassCardElevated
import com.example.ui.theme.GlassCardFill
import com.example.ui.theme.NeonLavender
import com.example.ui.theme.PulseMagenta
import com.example.ui.theme.SoftLilac
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.voice.OrbState
import com.example.voice.VoiceEngineState

@Composable
fun VoiceAssistantScreen(
    voiceState: VoiceEngineState,
    lastReply: String,
    isSampleAiMode: Boolean,
    onOrbClick: (hasPermission: Boolean, requestPermission: () -> Unit) -> Unit,
    onToggleMute: () -> Unit,
    onSubmitTypedHindiPrompt: (String) -> Unit,
    onBackToChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var typedVoiceTest by remember { mutableStateOf("") }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasAudioPermission = granted
        if (granted) {
            onOrbClick(true) {}
        }
    }

    val statusText = when (voiceState.orbState) {
        OrbState.IDLE -> stringResource(id = R.string.voice_status_idle)
        OrbState.LISTENING -> stringResource(id = R.string.voice_status_listening)
        OrbState.THINKING -> stringResource(id = R.string.voice_status_thinking)
        OrbState.SPEAKING -> stringResource(id = R.string.voice_status_speaking)
    }

    val statusColor = when (voiceState.orbState) {
        OrbState.IDLE -> SoftLilac
        OrbState.LISTENING -> PulseMagenta
        OrbState.THINKING -> CyberCyan
        OrbState.SPEAKING -> NeonLavender
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 720.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = stringResource(id = R.string.voice_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                    Text(
                        text = buildString {
                            append("STT: hi-IN • TTS: ")
                            append(if (voiceState.ttsHindiSupported) "hi-IN Ready" else "Default Voice")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonLavender
                    )
                }

                OutlinedButton(
                    onClick = onBackToChat,
                    border = BorderStroke(1.dp, GlassBorderBright),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("voice_back_to_chat_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Chat,
                        contentDescription = null,
                        tint = SoftLilac,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Chat", color = SoftLilac)
                }
            }
        }

        if (isSampleAiMode) {
            item { SampleAiNoticePill() }
        }

        if (!hasAudioPermission) {
            item {
                GlassCard(highlighted = true, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(id = R.string.voice_permission_needed),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                        colors = ButtonDefaults.buttonColors(containerColor = PulseMagenta),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("voice_grant_permission_button")
                    ) {
                        Icon(Icons.Rounded.Mic, contentDescription = null, tint = TextPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(id = R.string.voice_grant_permission), color = TextPrimary)
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            AabhaCoreOrb(
                orbState = voiceState.orbState,
                rmsDb = voiceState.rmsDb,
                size = 220.dp,
                testTag = "voice_main_orb",
                onClick = {
                    onOrbClick(hasAudioPermission) {
                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                }
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = statusText,
                style = MaterialTheme.typography.headlineSmall,
                color = statusColor,
                textAlign = TextAlign.Center
            )
        }

        if (!voiceState.errorMessage.isNullOrBlank()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = voiceState.errorMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CoralError
                    )
                }
            }
        }

        // Live Hindi Transcript + Reply Cards
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "LIVE HINDI TRANSCRIPT (आपने कहा)",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonLavender
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = voiceState.partialTranscript.ifBlank {
                        "Tap the glowing orb and speak in Hindi — e.g. \"नमस्ते आभा, टॉर्च चालू करो\""
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (voiceState.partialTranscript.isBlank()) TextMuted else TextPrimary
                )
            }
        }

        if (lastReply.isNotBlank()) {
            item {
                GlassCard(highlighted = true, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "AABHA VOICE REPLY",
                        style = MaterialTheme.typography.labelSmall,
                        color = PulseMagenta
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = lastReply,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                }
            }
        }

        // Voice Control Buttons
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        onOrbClick(hasAudioPermission) {
                            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (voiceState.orbState == OrbState.LISTENING) PulseMagenta else ElectricViolet
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("voice_listen_toggle_button")
                ) {
                    Icon(
                        imageVector = if (voiceState.orbState == OrbState.IDLE) Icons.Rounded.Mic else Icons.Rounded.Stop,
                        contentDescription = null,
                        tint = TextPrimary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when (voiceState.orbState) {
                            OrbState.IDLE -> "Listen (hi-IN)"
                            OrbState.LISTENING -> "Stop Listening"
                            OrbState.THINKING -> "Cancel"
                            OrbState.SPEAKING -> "Stop Voice"
                        },
                        color = TextPrimary
                    )
                }

                OutlinedButton(
                    onClick = onToggleMute,
                    border = BorderStroke(1.dp, GlassBorderBright),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("voice_mute_button")
                ) {
                    Icon(
                        imageVector = if (voiceState.isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = if (voiceState.isMuted) stringResource(R.string.voice_unmute) else stringResource(R.string.voice_mute),
                        tint = if (voiceState.isMuted) CoralError else SoftLilac
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (voiceState.isMuted) "Muted" else "Audio On",
                        color = if (voiceState.isMuted) CoralError else SoftLilac
                    )
                }
            }
        }

        // Sample Hindi Voice Chips & Typed Fallback for Emulators
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Quick Hindi Voice Triggers",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("नमस्ते आभा", "टॉर्च चालू करो", "वाईफाई सेटिंग खोलो").forEachIndexed { i, phrase ->
                        AssistChip(
                            onClick = { onSubmitTypedHindiPrompt(phrase) },
                            label = { Text(phrase, style = MaterialTheme.typography.labelSmall) },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = GlassCardElevated,
                                labelColor = SoftLilac
                            ),
                            border = BorderStroke(1.dp, GlassBorderSubtle),
                            modifier = Modifier.testTag("voice_sample_chip_$i")
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = typedVoiceTest,
                        onValueChange = { typedVoiceTest = it },
                        placeholder = {
                            Text("Type Hindi/Hinglish to hear AABHA speak…", color = TextMuted)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonLavender,
                            unfocusedBorderColor = GlassBorderSubtle,
                            focusedContainerColor = GlassCardFill,
                            unfocusedContainerColor = GlassCardFill,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("voice_typed_input")
                    )
                    IconButton(
                        onClick = {
                            if (typedVoiceTest.isNotBlank()) {
                                val text = typedVoiceTest
                                typedVoiceTest = ""
                                onSubmitTypedHindiPrompt(text)
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("voice_typed_send")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Speak prompt",
                            tint = PulseMagenta
                        )
                    }
                }
            }
        }
    }
}
