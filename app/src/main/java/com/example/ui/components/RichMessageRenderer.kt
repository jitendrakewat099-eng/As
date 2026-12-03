package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.CodeBlockBg
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NeonLavender
import com.example.ui.theme.SoftLilac
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

private sealed interface MessageSegment {
    data class TextBlock(val text: String) : MessageSegment
    data class CodeBlock(val language: String, val code: String) : MessageSegment
}

@Composable
fun RichMessageContent(
    content: String,
    modifier: Modifier = Modifier
) {
    val segments = remember(content) { parseRichSegments(content) }
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        segments.forEach { segment ->
            when (segment) {
                is MessageSegment.TextBlock -> {
                    Text(
                        text = formatInlineMarkdown(segment.text),
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextPrimary
                    )
                }

                is MessageSegment.CodeBlock -> {
                    CodeBlockCard(language = segment.language, code = segment.code)
                }
            }
        }
    }
}

@Composable
private fun CodeBlockCard(language: String, code: String) {
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1800)
            copied = false
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = CodeBlockBg,
        border = BorderStroke(1.dp, GlassBorderSubtle)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NeonLavender.copy(alpha = 0.08f))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = language.uppercase().ifBlank { "CODE" },
                    style = MaterialTheme.typography.labelSmall,
                    color = CyberCyan
                )
                TextButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(code))
                        copied = true
                    },
                    modifier = Modifier.testTag("copy_code_button")
                ) {
                    Icon(
                        imageVector = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                        contentDescription = stringResource(id = R.string.chat_copy_code),
                        tint = if (copied) EmeraldOnline else SoftLilac,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (copied) stringResource(id = R.string.chat_copied) else stringResource(id = R.string.chat_copy_code),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (copied) EmeraldOnline else SoftLilac
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = code,
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily),
                color = SoftLilac,
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(start = 12.dp, end = 12.dp, bottom = 12.dp, top = 4.dp)
            )
        }
    }
}

private fun parseRichSegments(raw: String): List<MessageSegment> {
    val regex = Regex("```([A-Za-z0-9_+-]*)\\n([\\s\\S]*?)```")
    val segments = mutableListOf<MessageSegment>()
    var cursor = 0
    for (match in regex.findAll(raw)) {
        if (match.range.first > cursor) {
            val textBefore = raw.substring(cursor, match.range.first).trim()
            if (textBefore.isNotEmpty()) {
                segments.add(MessageSegment.TextBlock(textBefore))
            }
        }
        val lang = match.groupValues[1].trim()
        val code = match.groupValues[2].trimEnd()
        segments.add(MessageSegment.CodeBlock(lang, code))
        cursor = match.range.last + 1
    }
    if (cursor < raw.length) {
        val trailing = raw.substring(cursor).trim()
        if (trailing.isNotEmpty()) {
            segments.add(MessageSegment.TextBlock(trailing))
        }
    }
    if (segments.isEmpty()) {
        segments.add(MessageSegment.TextBlock(raw))
    }
    return segments
}

private fun formatInlineMarkdown(text: String): AnnotatedString {
    return buildAnnotatedString {
        var i = 0
        while (i < text.length) {
            if (text.startsWith("**", i)) {
                val end = text.indexOf("**", i + 2)
                if (end != -1) {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = TextPrimary)) {
                        append(text.substring(i + 2, end))
                    }
                    i = end + 2
                    continue
                }
            }
            if (text[i] == '`') {
                val end = text.indexOf('`', i + 1)
                if (end != -1) {
                    withStyle(
                        SpanStyle(
                            fontFamily = MonoFontFamily,
                            color = CyberCyan,
                            background = CodeBlockBg
                        )
                    ) {
                        append(" ${text.substring(i + 1, end)} ")
                    }
                    i = end + 1
                    continue
                }
            }
            if (text[i] == '>' && (i == 0 || text[i - 1] == '\n')) {
                val lineEnd = text.indexOf('\n', i).let { if (it == -1) text.length else it }
                withStyle(SpanStyle(color = TextSecondary, fontWeight = FontWeight.Medium)) {
                    append(text.substring(i, lineEnd))
                }
                i = lineEnd
                continue
            }
            append(text[i])
            i++
        }
    }
}
