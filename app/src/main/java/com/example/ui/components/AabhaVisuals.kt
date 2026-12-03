package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.AmberNotice
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.GlassBorderBright
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassCardElevated
import com.example.ui.theme.GlassCardFill
import com.example.ui.theme.LocalAabhaGlowIntensity
import com.example.ui.theme.MidnightBase
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.NeonLavender
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PulseMagenta
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.PendingDeviceConfirmation
import com.example.voice.OrbState

@Composable
fun AabhaAtmosphereBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val glow = LocalAabhaGlowIntensity.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ObsidianVoid, MidnightBase, MidnightSurface, ObsidianVoid)
                )
            )
            .drawBehind {
                val topGlowRadius = size.width * 0.78f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ElectricViolet.copy(alpha = (0.20f * glow).coerceIn(0.05f, 0.35f)),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.85f, size.height * 0.08f),
                        radius = topGlowRadius
                    ),
                    radius = topGlowRadius,
                    center = Offset(size.width * 0.85f, size.height * 0.08f)
                )

                val lowerGlowRadius = size.width * 0.72f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            PulseMagenta.copy(alpha = (0.14f * glow).coerceIn(0.04f, 0.28f)),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.14f, size.height * 0.68f),
                        radius = lowerGlowRadius
                    ),
                    radius = lowerGlowRadius,
                    center = Offset(size.width * 0.14f, size.height * 0.68f)
                )
            }
    ) {
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    highlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val glow = LocalAabhaGlowIntensity.current
    val shape = RoundedCornerShape(cornerRadius)
    val borderBrush = Brush.linearGradient(
        colors = if (highlighted) {
            listOf(
                NeonLavender.copy(alpha = (0.75f * glow).coerceIn(0.35f, 1f)),
                PulseMagenta.copy(alpha = (0.65f * glow).coerceIn(0.25f, 0.95f))
            )
        } else {
            listOf(
                GlassBorderBright.copy(alpha = (0.38f * glow).coerceIn(0.15f, 0.65f)),
                GlassBorderSubtle.copy(alpha = (0.22f * glow).coerceIn(0.10f, 0.45f))
            )
        }
    )

    val cardModifier = modifier
        .clip(shape)
        .background(if (highlighted) GlassCardElevated else GlassCardFill)
        .border(BorderStroke(1.dp, borderBrush), shape)
        .then(
            if (onClick != null) {
                Modifier
                    .minimumInteractiveComponentSize()
                    .clickable(role = Role.Button, onClick = onClick)
            } else {
                Modifier
            }
        )

    Column(
        modifier = cardModifier.padding(16.dp),
        content = content
    )
}

@Composable
fun AabhaCoreOrb(
    orbState: OrbState,
    rmsDb: Float = 0f,
    size: Dp = 160.dp,
    testTag: String = "aabha_core_orb",
    onClick: (() -> Unit)? = null
) {
    val glow = LocalAabhaGlowIntensity.current
    val infiniteTransition = rememberInfiniteTransition(label = "orb_transition")

    val breathScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = if (orbState == OrbState.IDLE) 1.04f else 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (orbState) {
                    OrbState.IDLE -> 2400
                    OrbState.LISTENING -> 900
                    OrbState.THINKING -> 1100
                    OrbState.SPEAKING -> 750
                },
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath_scale"
    )

    val orbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (orbState) {
                    OrbState.IDLE -> 9500
                    OrbState.LISTENING -> 4200
                    OrbState.THINKING -> 2000
                    OrbState.SPEAKING -> 3200
                },
                easing = LinearEasing
            )
        ),
        label = "orbit_angle"
    )

    val audioBoost by animateFloatAsState(
        targetValue = if (orbState == OrbState.LISTENING) (rmsDb / 12f).coerceIn(0f, 0.24f) else 0f,
        animationSpec = tween(120),
        label = "audio_boost"
    )

    val accentColor = when (orbState) {
        OrbState.IDLE -> ElectricViolet
        OrbState.LISTENING -> PulseMagenta
        OrbState.THINKING -> CyberCyan
        OrbState.SPEAKING -> NeonLavender
    }

    val clickableModifier = if (onClick != null) {
        Modifier
            .clip(CircleShape)
            .minimumInteractiveComponentSize()
            .clickable(role = Role.Button, onClick = onClick)
    } else {
        Modifier
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .testTag(testTag)
            .then(clickableModifier)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = this.size.minDimension / 2f
            val totalScale = breathScale + audioBoost

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentColor.copy(alpha = (0.42f * glow).coerceIn(0.15f, 0.65f)),
                        PulseMagenta.copy(alpha = (0.16f * glow).coerceIn(0.05f, 0.35f)),
                        Color.Transparent
                    )
                ),
                radius = radius * totalScale
            )

            rotate(degrees = orbitAngle) {
                drawArc(
                    brush = Brush.sweepGradient(
                        listOf(
                            Color.Transparent,
                            accentColor.copy(alpha = 0.85f),
                            NeonLavender,
                            Color.Transparent
                        )
                    ),
                    startAngle = 0f,
                    sweepAngle = 220f,
                    useCenter = false,
                    topLeft = Offset(radius * 0.14f, radius * 0.14f),
                    size = androidx.compose.ui.geometry.Size(radius * 1.72f, radius * 1.72f),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            rotate(degrees = -orbitAngle * 1.35f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        listOf(
                            Color.Transparent,
                            PulseMagenta.copy(alpha = 0.8f),
                            CyberCyan.copy(alpha = 0.6f),
                            Color.Transparent
                        )
                    ),
                    startAngle = 90f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(radius * 0.24f, radius * 0.24f),
                    size = androidx.compose.ui.geometry.Size(radius * 1.52f, radius * 1.52f),
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }

        Image(
            painter = painterResource(id = R.drawable.img_aabha_core_orb_1796313956163),
            contentDescription = "AABHA AI glowing core orb",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size * 0.66f)
                .clip(CircleShape)
                .border(
                    width = 1.5.dp,
                    brush = Brush.linearGradient(listOf(NeonLavender, accentColor)),
                    shape = CircleShape
                )
        )
    }
}

@Composable
fun SampleAiNoticePill(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = AmberNotice.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, AmberNotice.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = AmberNotice,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(id = R.string.ai_sample_notice),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun DeviceActionConfirmationDialog(
    pending: PendingDeviceConfirmation,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MidnightSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Text(text = pending.title, style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Text(text = pending.detail, style = MaterialTheme.typography.bodyMedium)
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet),
                modifier = Modifier.testTag("confirm_device_action_button")
            ) {
                Text("Confirm", color = TextPrimary)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("dismiss_device_action_button")
            ) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}
