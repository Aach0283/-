package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.SouqCreamLight
import com.example.ui.theme.SouqHoney
import com.example.ui.theme.SouqInk
import com.example.ui.theme.SouqInkSoft
import com.example.ui.theme.SouqParchment
import com.example.ui.theme.SouqParchmentDeep
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Clean single-layer rounded soft-manga pill button with crisp espresso ink outline.
 */
@Composable
fun MangaPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    testTag: String = ""
) {
    val interactionSource = remember { MutableInteractionSource() }
    val bgColor = if (enabled) containerColor else SouqParchment
    val fgColor = if (enabled) contentColor else SouqInkSoft.copy(alpha = 0.6f)
    val borderColor = if (enabled) SouqInk else SouqInk.copy(alpha = 0.38f)
    val shape = RoundedCornerShape(24.dp)

    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .let { if (testTag.isNotEmpty()) it.testTag(testTag) else it }
            .clip(shape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(color = SouqInk.copy(alpha = 0.14f)),
                onClick = onClick
            ),
        shape = shape,
        color = bgColor,
        contentColor = fgColor,
        border = BorderStroke(1.8.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(19.dp),
                    tint = fgColor
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = fgColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Circular soft-manga icon button guaranteed to have at least a 48.dp touch target.
 */
@Composable
fun MangaIconBadgeButton(
    icon: ImageVector,
    contentDescriptionText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = SouqCreamLight,
    iconTint: Color = SouqInk,
    testTag: String = ""
) {
    Surface(
        modifier = modifier
            .size(48.dp)
            .let { if (testTag.isNotEmpty()) it.testTag(testTag) else it },
        shape = CircleShape,
        color = containerColor,
        border = BorderStroke(1.8.dp, SouqInk.copy(alpha = 0.85f)),
        shadowElevation = 1.dp,
        onClick = onClick
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescriptionText,
                modifier = Modifier.size(22.dp),
                tint = iconTint
            )
        }
    }
}

/**
 * Rounded pastel info chip used for move count, level badge, and difficulty labels.
 */
@Composable
fun MangaStatChip(
    text: String,
    containerColor: Color = SouqCreamLight,
    textColor: Color = SouqInk,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = BorderStroke(1.6.dp, SouqInk.copy(alpha = 0.78f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = textColor
                )
                Spacer(modifier = Modifier.width(5.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = textColor,
                maxLines = 1
            )
        }
    }
}

/**
 * Rounded soft-manga speech bubble displaying the vendor's warm Arabic lines.
 */
@Composable
fun VendorSpeechBubble(
    message: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Small rounded speech bubble pointer (points toward vendor in RTL)
        Canvas(modifier = Modifier.size(width = 10.dp, height = 16.dp)) {
            val path = Path().apply {
                moveTo(0f, 0f)
                lineTo(size.width, size.height * 0.5f)
                lineTo(0f, size.height)
                close()
            }
            drawPath(path, color = SouqCreamLight)
            drawLine(
                color = SouqInk.copy(alpha = 0.75f),
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height * 0.5f),
                strokeWidth = 2.6f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = SouqInk.copy(alpha = 0.75f),
                start = Offset(size.width, size.height * 0.5f),
                end = Offset(0f, size.height),
                strokeWidth = 2.6f,
                cap = StrokeCap.Round
            )
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = SouqCreamLight,
            border = BorderStroke(1.6.dp, SouqInk.copy(alpha = 0.75f)),
            shadowElevation = 1.dp
        ) {
            AnimatedContent(
                targetState = message,
                transitionSpec = {
                    fadeIn(tween(220)) togetherWith fadeOut(tween(180))
                },
                label = "vendor_speech"
            ) { text ->
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SouqInk,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Pure Canvas 3-star soft-manga rating badge.
 */
@Composable
fun MangaStarRow(
    earnedStars: Int,
    starSize: Dp = 22.dp,
    filledCd: String,
    emptyCd: String,
    modifier: Modifier = Modifier,
    spacing: Dp = 4.dp
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..3) {
            val isFilled = i <= earnedStars
            val cd = if (isFilled) filledCd else emptyCd
            Canvas(
                modifier = Modifier
                    .size(starSize)
                    .semantics { contentDescription = cd }
            ) {
                val rOuter = minOf(size.width, size.height) * 0.44f
                val rInner = rOuter * 0.48f
                val cx = size.width / 2f
                val cy = size.height / 2f
                val path = Path().apply {
                    for (p in 0 until 10) {
                        val r = if (p % 2 == 0) rOuter else rInner
                        val angle = -PI / 2.0 + p * PI / 5.0
                        val px = cx + (r * cos(angle)).toFloat()
                        val py = cy + (r * sin(angle)).toFloat()
                        if (p == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }
                drawPath(path, color = if (isFilled) SouqHoney else SouqParchmentDeep)
                drawPath(
                    path = path,
                    color = SouqInk.copy(alpha = if (isFilled) 0.85f else 0.35f),
                    style = Stroke(width = (size.minDimension * 0.08f).coerceIn(1.5f, 3.2f), join = StrokeJoin.Round, cap = StrokeCap.Round)
                )
            }
        }
    }
}
