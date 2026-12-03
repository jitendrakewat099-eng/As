package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ChatRole
import com.example.data.local.PromptMode
import com.example.ui.components.GlassCard
import com.example.ui.components.RichMessageContent
import com.example.ui.components.SampleAiNoticePill
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DeepViolet
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.GlassBorderBright
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassCardElevated
import com.example.ui.theme.GlassCardFill
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.NeonLavender
import com.example.ui.theme.PulseMagenta
import com.example.ui.theme.SoftLilac
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChatScreen(
    messages: List<ChatMessageEntity>,
    streamingText: String,
    isGenerating: Boolean,
    selectedMode: PromptMode,
    isSampleAiMode: Boolean,
    onSelectMode: (PromptMode) -> Unit,
    onNewChat: () -> Unit,
    onSendPrompt: (String) -> Unit,
    onOpenVoice: () -> Unit,
    modifier: Modifier = Modifier
) {
    var inputText by remember { mutableStateOf("") }
    var showActionMenu by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val quickPrompts = remember(selectedMode) {
        when (selectedMode) {
            PromptMode.CODE -> listOf(
                "Explain Kotlin Coroutines with code",
                "Write a Jetpack Compose animated card",
                "Help me debug a StateFlow collector"
            )
            PromptMode.STUDY -> listOf(
                "Create a 7-day study plan for DSA",
                "मुझे न्यूटन के नियम आसान भाषा में समझाओ",
                "Explain neural networks simply"
            )
            PromptMode.WRITE -> listOf(
                "Write a crisp project milestone email",
                "Draft a futuristic bio for my portfolio",
                "हिंदी में एक प्रेरक सुविचार लिखो"
            )
            PromptMode.SMART_CHAT -> listOf(
                "Ask me anything — introduce yourself!",
                "Turn flashlight on",
                "Open Wi-Fi settings",
                "Remember that my favorite language is Kotlin"
            )
        }
    }

    LaunchedEffect(messages.size, streamingText.length) {
        val total = messages.size + if (streamingText.isNotBlank()) 1 else 0
        if (total > 0) {
            listState.animateScrollToItem(total - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 760.dp)
            .imePadding()
    ) {
        // Header + Mode Chips
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.img_aabha_core_orb_1796313956163),
                        contentDescription = "AABHA Core",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .border(1.dp, NeonLavender, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = stringResource(id = R.string.chat_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = "${selectedMode.label} Mode",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonLavender
                        )
                    }
                }

                TextButton(
                    onClick = onNewChat,
                    modifier = Modifier.testTag("chat_new_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = NeonLavender,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(id = R.string.chat_new_session),
                        color = SoftLilac
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PromptMode.entries.forEach { mode ->
                    val selected = mode == selectedMode
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectMode(mode) },
                        label = { Text(mode.label, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricViolet.copy(alpha = 0.35f),
                            selectedLabelColor = TextPrimary,
                            containerColor = GlassCardFill,
                            labelColor = TextMuted
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = GlassBorderSubtle,
                            selectedBorderColor = NeonLavender
                        ),
                        modifier = Modifier.testTag("mode_chip_${mode.name.lowercase()}")
                    )
                }
            }

            if (isSampleAiMode) {
                SampleAiNoticePill()
            }
        }

        // Messages Feed
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (messages.isEmpty() && streamingText.isBlank()) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        GlassCard(highlighted = true, modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = PulseMagenta
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Ask me anything…",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Chat in English, Hindi (हिंदी), or Hinglish. Try study explanations, Kotlin/Python code blocks, personal memories, or phone control commands.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                quickPrompts.forEachIndexed { idx, prompt ->
                                    AssistChip(
                                        onClick = { onSendPrompt(prompt) },
                                        label = { Text(prompt, style = MaterialTheme.typography.bodySmall) },
                                        colors = AssistChipDefaults.assistChipColors(
                                            containerColor = GlassCardElevated,
                                            labelColor = SoftLilac
                                        ),
                                        border = BorderStroke(1.dp, GlassBorderSubtle),
                                        modifier = Modifier.testTag("chat_quick_prompt_$idx")
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(messages, key = { it.id }) { msg ->
                        ChatMessageBubble(msg)
                    }

                    if (streamingText.isNotBlank() || isGenerating) {
                        item(key = "streaming_bubble") {
                            AssistantBubble(
                                text = streamingText.ifBlank { "Thinking…" },
                                isStreaming = true
                            )
                        }
                    }
                }
            }
        }

        // Bottom Composer Bar
        Surface(
            color = MidnightSurface.copy(alpha = 0.94f),
            border = BorderStroke(1.dp, GlassBorderSubtle),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box {
                    IconButton(
                        onClick = { showActionMenu = true },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("chat_actions_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = "Quick Actions",
                            tint = NeonLavender
                        )
                    }
                    DropdownMenu(
                        expanded = showActionMenu,
                        onDismissRequest = { showActionMenu = false },
                        containerColor = MidnightSurface
                    ) {
                        DropdownMenuItem(
                            text = { Text("Turn flashlight on", color = TextPrimary) },
                            leadingIcon = {
                                Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = CyberCyan)
                            },
                            onClick = {
                                showActionMenu = false
                                onSendPrompt("Turn flashlight on")
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Open Wi-Fi settings", color = TextPrimary) },
                            leadingIcon = {
                                Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = CyberCyan)
                            },
                            onClick = {
                                showActionMenu = false
                                onSendPrompt("Open Wi-Fi settings")
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Remember study goal", color = TextPrimary) },
                            leadingIcon = {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = PulseMagenta)
                            },
                            onClick = {
                                showActionMenu = false
                                inputText = "Remember that I am studying "
                            }
                        )
                    }
                }

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = {
                        Text(
                            text = stringResource(id = R.string.chat_placeholder),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                    },
                    singleLine = false,
                    maxLines = 4,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (inputText.isNotBlank() && !isGenerating) {
                                val text = inputText
                                inputText = ""
                                onSendPrompt(text)
                            }
                        }
                    ),
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonLavender,
                        unfocusedBorderColor = GlassBorderSubtle,
                        focusedContainerColor = GlassCardFill,
                        unfocusedContainerColor = GlassCardFill,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = PulseMagenta
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_input_field")
                )

                IconButton(
                    onClick = onOpenVoice,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("chat_voice_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = stringResource(id = R.string.chat_voice_shortcut_cd),
                        tint = PulseMagenta
                    )
                }

                IconButton(
                    onClick = {
                        if (inputText.isNotBlank() && !isGenerating) {
                            val text = inputText
                            inputText = ""
                            onSendPrompt(text)
                        }
                    },
                    enabled = inputText.isNotBlank() && !isGenerating,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                if (inputText.isNotBlank() && !isGenerating) {
                                    listOf(ElectricViolet, PulseMagenta)
                                } else {
                                    listOf(GlassCardElevated, GlassCardElevated)
                                }
                            )
                        )
                        .testTag("chat_send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = stringResource(id = R.string.chat_send_cd),
                        tint = TextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatMessageBubble(message: ChatMessageEntity) {
    val role = runCatching { ChatRole.valueOf(message.role) }.getOrDefault(ChatRole.ASSISTANT)
    when (role) {
        ChatRole.USER -> {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Surface(
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 6.dp, bottomStart = 20.dp, bottomEnd = 20.dp),
                    color = DeepViolet,
                    border = BorderStroke(1.dp, GlassBorderBright),
                    modifier = Modifier.widthIn(max = 310.dp)
                ) {
                    Text(
                        text = message.content,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }

        ChatRole.DEVICE_ACTION -> {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = EmeraldOnline.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, EmeraldOnline.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhoneAndroid,
                        contentDescription = null,
                        tint = EmeraldOnline,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = message.actionLabel ?: "Device Action",
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldOnline
                        )
                        Text(
                            text = message.content,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                    }
                }
            }
        }

        ChatRole.ASSISTANT -> {
            AssistantBubble(text = message.content, isStreaming = false)
        }
    }
}

@Composable
private fun AssistantBubble(text: String, isStreaming: Boolean) {
    GlassCard(
        cornerRadius = 20.dp,
        highlighted = isStreaming,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (isStreaming) PulseMagenta else NeonLavender)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isStreaming) "AABHA AI • Streaming…" else "AABHA AI",
                style = MaterialTheme.typography.labelSmall,
                color = NeonLavender
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        RichMessageContent(content = text)
    }
}
