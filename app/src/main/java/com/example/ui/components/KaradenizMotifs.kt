package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.HighlandGold
import com.example.ui.theme.KesanRedAccent
import com.example.ui.theme.MistTealHighlight
import com.example.ui.theme.StreamTurquoise

/**
 * Clean, distraction-free surface backdrop using the theme background color.
 */
@Composable
fun KaradenizAtmosphereBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        content = content
    )
}

/**
 * Subtle, clean horizontal divider matching the theme outline color.
 */
@Composable
fun KesanWeaveRibbon(
    modifier: Modifier = Modifier,
    height: Dp = 1.dp
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height.coerceAtMost(2.dp))
            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
    )
}

/**
 * Custom Canvas vector emblem: Layered Haldizen mountain peak + Solaklı turquoise river wave.
 */
@Composable
fun MountainWaveEmblem(
    modifier: Modifier = Modifier,
    tint: Color = Color.White,
    accent: Color = HighlandGold
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = (w * 0.075f).coerceAtLeast(1.8.dp.toPx())

        // Twin mountain peaks
        val peaks = Path().apply {
            moveTo(w * 0.12f, h * 0.68f)
            lineTo(w * 0.38f, h * 0.24f)
            lineTo(w * 0.56f, h * 0.52f)
            lineTo(w * 0.70f, h * 0.34f)
            lineTo(w * 0.88f, h * 0.68f)
        }
        drawPath(
            path = peaks,
            color = tint,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Rising highland sun dot
        drawCircle(
            color = accent,
            radius = w * 0.085f,
            center = Offset(w * 0.72f, h * 0.20f)
        )

        // Solaklı river wave beneath peaks
        val wave = Path().apply {
            moveTo(w * 0.14f, h * 0.80f)
            cubicTo(
                w * 0.30f, h * 0.70f,
                w * 0.44f, h * 0.90f,
                w * 0.60f, h * 0.80f
            )
            cubicTo(
                w * 0.72f, h * 0.73f,
                w * 0.80f, h * 0.85f,
                w * 0.88f, h * 0.78f
            )
        }
        drawPath(
            path = wave,
            color = StreamTurquoise,
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
    }
}

/**
 * Custom Canvas vector emblem: Romeika speech wave & valley voice arcs.
 */
@Composable
fun VoiceWaveEmblem(
    modifier: Modifier = Modifier,
    tint: Color = Color.White,
    accent: Color = HighlandGold
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val barWidth = (w * 0.09f).coerceAtLeast(2.dp.toPx())
        val heights = listOf(0.28f, 0.58f, 0.82f, 0.48f, 0.68f, 0.32f)
        val gap = w / (heights.size + 1)

        heights.forEachIndexed { idx, ratio ->
            val x = gap * (idx + 1)
            val half = h * ratio * 0.42f
            drawLine(
                color = if (idx == 2 || idx == 4) accent else tint,
                start = Offset(x, h * 0.5f - half),
                end = Offset(x, h * 0.5f + half),
                strokeWidth = barWidth,
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Custom Canvas vector emblem: Traditional Black Sea serender & stone arch bridge silhouette.
 */
@Composable
fun SerenderEmblem(
    modifier: Modifier = Modifier,
    tint: Color = Color.White,
    accent: Color = HighlandGold
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = (w * 0.07f).coerceAtLeast(1.8.dp.toPx())

        // Serender pitched roof
        val roof = Path().apply {
            moveTo(w * 0.14f, h * 0.36f)
            lineTo(w * 0.50f, h * 0.14f)
            lineTo(w * 0.86f, h * 0.36f)
            close()
        }
        drawPath(
            path = roof,
            color = accent,
            style = Stroke(width = stroke, join = StrokeJoin.Round)
        )

        // Granary wooden chamber
        drawRect(
            color = tint,
            topLeft = Offset(w * 0.24f, h * 0.38f),
            size = androidx.compose.ui.geometry.Size(w * 0.52f, h * 0.24f),
            style = Stroke(width = stroke, join = StrokeJoin.Round)
        )

        // Traditional raised stilts
        for (xRatio in listOf(0.32f, 0.68f)) {
            drawLine(
                color = tint,
                start = Offset(w * xRatio, h * 0.62f),
                end = Offset(w * xRatio, h * 0.86f),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
            // Protective tekerlek (mouse-guard disc)
            drawLine(
                color = accent,
                start = Offset(w * (xRatio - 0.08f), h * 0.72f),
                end = Offset(w * (xRatio + 0.08f), h * 0.72f),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Custom Canvas vector emblem: Karadeniz Kemençe & musical note sparkle.
 */
@Composable
fun KemenceEmblem(
    modifier: Modifier = Modifier,
    tint: Color = Color.White,
    accent: Color = HighlandGold
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = (w * 0.07f).coerceAtLeast(1.8.dp.toPx())

        // Kemençe narrow body & neck
        val body = Path().apply {
            moveTo(w * 0.44f, h * 0.16f)
            lineTo(w * 0.56f, h * 0.16f)
            lineTo(w * 0.58f, h * 0.40f)
            lineTo(w * 0.65f, h * 0.78f)
            quadraticTo(w * 0.50f, h * 0.90f, w * 0.35f, h * 0.78f)
            lineTo(w * 0.42f, h * 0.40f)
            close()
        }
        drawPath(
            path = body,
            color = tint,
            style = Stroke(width = stroke, join = StrokeJoin.Round)
        )

        // Three strings
        for (offset in listOf(-0.04f, 0f, 0.04f)) {
            drawLine(
                color = accent,
                start = Offset(w * (0.50f + offset), h * 0.24f),
                end = Offset(w * (0.50f + offset), h * 0.76f),
                strokeWidth = (stroke * 0.42f).coerceAtLeast(1.dp.toPx())
            )
        }

        // Diagonal bow across kemençe
        drawLine(
            color = accent,
            start = Offset(w * 0.16f, h * 0.66f),
            end = Offset(w * 0.84f, h * 0.46f),
            strokeWidth = stroke * 0.85f,
            cap = StrokeCap.Round
        )
    }
}

/**
 * Custom Canvas vector emblem: Compass rose for Bölge Rehberi & Yayla routes.
 */
@Composable
fun CompassValleyEmblem(
    modifier: Modifier = Modifier,
    tint: Color = Color.White,
    accent: Color = HighlandGold
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = minOf(w, h) * 0.40f
        val stroke = (w * 0.07f).coerceAtLeast(1.8.dp.toPx())

        drawCircle(
            color = tint,
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(width = stroke)
        )

        val northNeedle = Path().apply {
            moveTo(cx, cy - r * 0.78f)
            lineTo(cx + r * 0.26f, cy)
            lineTo(cx, cy + r * 0.22f)
            lineTo(cx - r * 0.26f, cy)
            close()
        }
        drawPath(path = northNeedle, color = accent)

        val southNeedle = Path().apply {
            moveTo(cx, cy + r * 0.78f)
            lineTo(cx + r * 0.22f, cy)
            lineTo(cx - r * 0.22f, cy)
            close()
        }
        drawPath(path = southNeedle, color = tint.copy(alpha = 0.75f))
    }
}

/**
 * Clean, minimal Material 3 section header card with subtle tinted surface and emblem
 * (no background images or heavy color blocks).
 */
@Composable
fun IllustratedHeroCard(
    badgeText: String,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    emblem: @Composable () -> Unit = {
        MountainWaveEmblem(
            modifier = Modifier.size(26.dp),
            tint = MaterialTheme.colorScheme.primary
        )
    }
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = CircleShape
                ) {
                    Box(
                        modifier = Modifier.padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        emblem()
                    }
                }
            }

            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Animated equalizer bars for Romeika Voice Engine & Karadeniz Synth playback.
 */
@Composable
fun AnimatedAudioBars(
    isActive: Boolean,
    modifier: Modifier = Modifier,
    barColor: Color = MaterialTheme.colorScheme.primary
) {
    val transition = rememberInfiniteTransition(label = "audio_bars")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283185f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "audio_phase"
    )

    Canvas(modifier = modifier.size(width = 36.dp, height = 18.dp)) {
        val count = 5
        val gap = size.width / (count + 1)
        val stroke = 3.2.dp.toPx()
        for (i in 0 until count) {
            val ratio = if (isActive) {
                0.30f + 0.65f * ((kotlin.math.sin(phase + i * 1.15f) + 1f) / 2f)
            } else {
                0.22f
            }
            val half = (size.height * ratio) / 2f
            val x = gap * (i + 1)
            drawLine(
                color = barColor,
                start = Offset(x, size.height / 2f - half),
                end = Offset(x, size.height / 2f + half),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        }
    }
}

sealed interface TextStreamState {
    data object Idle : TextStreamState
    data object Loading : TextStreamState
    data class Streaming(val text: String) : TextStreamState
    data class Success(val text: String) : TextStreamState
    data class Error(val message: String) : TextStreamState
}

/**
 * Reusable warm parchment AI response card with live streaming indicator and real error recovery.
 */
@Composable
fun AiResponseCard(
    title: String,
    state: TextStreamState,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    when (state) {
        TextStreamState.Idle -> Unit
        TextStreamState.Loading -> {
            Card(
                modifier = modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.6.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Dernekpazarı & Çaykara rehberi yanıtı hazırlıyor...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        is TextStreamState.Streaming, is TextStreamState.Success -> {
            val isStreaming = state is TextStreamState.Streaming
            val bodyText = when (state) {
                is TextStreamState.Streaming -> state.text
                is TextStreamState.Success -> state.text
                else -> ""
            }
            Card(
                modifier = modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (isStreaming) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    KesanWeaveRibbon(height = 4.dp)
                    Spacer(modifier = Modifier.height(12.dp))
                    FormattedCulturalText(text = bodyText + if (isStreaming) " ▍" else "")
                }
            }
        }

        is TextStreamState.Error -> {
            Card(
                modifier = modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ErrorOutline,
                            contentDescription = "Hata",
                            tint = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = "Yanıt alınamadı",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    if (onRetry != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        FilledTonalButton(
                            onClick = onRetry,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Tekrar Dene")
                        }
                    }
                }
            }
        }
    }
}

/**
 * Cleanly formats basic markdown headings/bullets/bold produced by Gemini
 * without raw markdown clutter.
 */
@Composable
fun FormattedCulturalText(
    text: String,
    modifier: Modifier = Modifier,
    textColor: Color = MaterialTheme.colorScheme.onSurface
) {
    val lines = text.lines()
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        lines.forEach { rawLine ->
            val trimmed = rawLine.trim()
            when {
                trimmed.isEmpty() -> Spacer(modifier = Modifier.height(2.dp))
                trimmed.startsWith("### ") || trimmed.startsWith("## ") || trimmed.startsWith("# ") -> {
                    val heading = trimmed.trimStart('#', ' ').replace("**", "")
                    Text(
                        text = heading,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                trimmed.startsWith("- ") || trimmed.startsWith("* ") -> {
                    val bulletBody = trimmed.drop(2).replace("**", "")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "•",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = bulletBody,
                            style = MaterialTheme.typography.bodyMedium,
                            color = textColor
                        )
                    }
                }
                else -> {
                    Text(
                        text = trimmed.replace("**", ""),
                        style = MaterialTheme.typography.bodyMedium,
                        color = textColor
                    )
                }
            }
        }
    }
}
