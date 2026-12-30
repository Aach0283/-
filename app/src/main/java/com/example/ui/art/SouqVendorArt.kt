package com.example.ui.art

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.game.VendorMood
import com.example.ui.theme.SouqCreamLight
import com.example.ui.theme.SouqHoney
import com.example.ui.theme.SouqInk
import com.example.ui.theme.SouqRose
import com.example.ui.theme.SouqSky
import com.example.ui.theme.VendorBlush
import com.example.ui.theme.VendorHair
import com.example.ui.theme.VendorRobe
import com.example.ui.theme.VendorSkin
import com.example.ui.theme.VendorTurban
import com.example.ui.theme.VendorTurbanLight
import com.example.ui.theme.VendorVest
import com.example.ui.theme.VendorVestTrim
import kotlin.math.cos
import kotlin.math.sin

/**
 * Cute little soft-manga Arabic souq vendor character drawn 100% in Jetpack Compose Canvas.
 * Smoothly breathes, blinks calmly, and reacts warmly to player moves & victory!
 */
@Composable
fun CuteVendorCharacter(
    mood: VendorMood,
    contentDescriptionText: String,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "vendor_idle")
    val breathPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "breath"
    )
    val blinkCycle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200),
            repeatMode = RepeatMode.Restart
        ),
        label = "blink"
    )

    val isBlinking = blinkCycle in 0.92f..0.97f && mood != VendorMood.VICTORY && mood != VendorMood.PROUD
    val bobOffset = sin(breathPhase) * if (mood == VendorMood.VICTORY) 0.032f else 0.015f
    val headTilt = when (mood) {
        VendorMood.CONFUSED -> 7f + sin(breathPhase) * 1.5f
        VendorMood.THINKING -> -4f
        VendorMood.VICTORY -> sin(breathPhase * 2f) * 4f
        VendorMood.HAPPY, VendorMood.PROUD -> sin(breathPhase) * 2.5f
        VendorMood.IDLE -> sin(breathPhase) * 1.2f
    }

    Canvas(
        modifier = modifier.semantics {
            contentDescription = contentDescriptionText
        }
    ) {
        val s = minOf(size.width, size.height)
        val cx = size.width / 2f
        val baseY = size.height * 0.56f + s * bobOffset
        val strokeW = (s * 0.026f).coerceIn(1.6f, 3.6f)
        val outline = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val thinOutline = Stroke(width = strokeW * 0.75f, cap = StrokeCap.Round, join = StrokeJoin.Round)

        // Soft glowing aura circle behind vendor on proud/victory
        if (mood == VendorMood.VICTORY || mood == VendorMood.PROUD) {
            drawCircle(
                color = SouqHoney.copy(alpha = 0.25f),
                radius = s * 0.44f,
                center = Offset(cx, baseY - s * 0.05f)
            )
            drawGentleSparkles(cx, baseY - s * 0.08f, s, breathPhase, mood == VendorMood.VICTORY)
        }

        // Torso & traditional robe/vest
        drawVendorBody(cx, baseY, s, mood, breathPhase, outline, thinOutline)

        // Head group with gentle tilt
        rotate(degrees = headTilt, pivot = Offset(cx, baseY + s * 0.05f)) {
            drawVendorHead(cx, baseY, s, mood, isBlinking, outline, thinOutline)
        }
    }
}

private fun DrawScope.drawVendorBody(
    cx: Float,
    baseY: Float,
    s: Float,
    mood: VendorMood,
    phase: Float,
    outline: Stroke,
    thinOutline: Stroke
) {
    val bodyTop = baseY + s * 0.08f
    val bodyWidth = s * 0.46f
    val bodyHeight = s * 0.34f

    // Arms (raised in joy during VICTORY/PROUD!)
    if (mood == VendorMood.VICTORY || mood == VendorMood.PROUD) {
        val wave = sin(phase * 2f) * s * 0.025f
        // Left raised arm
        drawVendorArm(
            start = Offset(cx - bodyWidth * 0.42f, bodyTop + s * 0.07f),
            end = Offset(cx - bodyWidth * 0.78f, bodyTop - s * 0.16f + wave),
            thickness = s * 0.11f,
            sleeveColor = VendorRobe,
            outline = outline
        )
        // Right raised arm
        drawVendorArm(
            start = Offset(cx + bodyWidth * 0.42f, bodyTop + s * 0.07f),
            end = Offset(cx + bodyWidth * 0.78f, bodyTop - s * 0.16f - wave),
            thickness = s * 0.11f,
            sleeveColor = VendorRobe,
            outline = outline
        )
    } else if (mood == VendorMood.THINKING) {
        // Right arm rests politely
        drawVendorArm(
            start = Offset(cx + bodyWidth * 0.42f, bodyTop + s * 0.08f),
            end = Offset(cx + bodyWidth * 0.56f, bodyTop + s * 0.24f),
            thickness = s * 0.105f,
            sleeveColor = VendorRobe,
            outline = outline
        )
        // Left arm reaches thoughtfully near chin
        drawVendorArm(
            start = Offset(cx - bodyWidth * 0.40f, bodyTop + s * 0.09f),
            end = Offset(cx - s * 0.12f, baseY + s * 0.06f),
            thickness = s * 0.105f,
            sleeveColor = VendorRobe,
            outline = outline
        )
    } else {
        val gentleWave = if (mood == VendorMood.HAPPY) sin(phase * 2f) * s * 0.02f else 0f
        drawVendorArm(
            start = Offset(cx - bodyWidth * 0.42f, bodyTop + s * 0.08f),
            end = Offset(cx - bodyWidth * 0.58f, bodyTop + s * 0.22f + gentleWave),
            thickness = s * 0.105f,
            sleeveColor = VendorRobe,
            outline = outline
        )
        drawVendorArm(
            start = Offset(cx + bodyWidth * 0.42f, bodyTop + s * 0.08f),
            end = Offset(cx + bodyWidth * 0.58f, bodyTop + s * 0.22f - gentleWave),
            thickness = s * 0.105f,
            sleeveColor = VendorRobe,
            outline = outline
        )
    }

    // Main cream robe rounded tunic
    val robePath = Path().apply {
        moveTo(cx - bodyWidth * 0.42f, bodyTop + s * 0.02f)
        quadraticTo(cx, bodyTop - s * 0.04f, cx + bodyWidth * 0.42f, bodyTop + s * 0.02f)
        lineTo(cx + bodyWidth * 0.54f, bodyTop + bodyHeight)
        quadraticTo(cx, bodyTop + bodyHeight + s * 0.04f, cx - bodyWidth * 0.54f, bodyTop + bodyHeight)
        close()
    }
    drawPath(robePath, color = VendorRobe)

    // Cute sage green traditional vest panels
    val leftVest = Path().apply {
        moveTo(cx - bodyWidth * 0.41f, bodyTop + s * 0.02f)
        lineTo(cx - s * 0.06f, bodyTop + s * 0.04f)
        lineTo(cx - s * 0.07f, bodyTop + bodyHeight + s * 0.01f)
        lineTo(cx - bodyWidth * 0.51f, bodyTop + bodyHeight - s * 0.01f)
        close()
    }
    val rightVest = Path().apply {
        moveTo(cx + bodyWidth * 0.41f, bodyTop + s * 0.02f)
        lineTo(cx + s * 0.06f, bodyTop + s * 0.04f)
        lineTo(cx + s * 0.07f, bodyTop + bodyHeight + s * 0.01f)
        lineTo(cx + bodyWidth * 0.51f, bodyTop + bodyHeight - s * 0.01f)
        close()
    }
    drawPath(leftVest, color = VendorVest)
    drawPath(rightVest, color = VendorVest)

    // Gold trim accent lines along vest inner edges
    drawLine(
        color = VendorVestTrim,
        start = Offset(cx - s * 0.075f, bodyTop + s * 0.06f),
        end = Offset(cx - s * 0.085f, bodyTop + bodyHeight - s * 0.02f),
        strokeWidth = outline.width * 1.1f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = VendorVestTrim,
        start = Offset(cx + s * 0.075f, bodyTop + s * 0.06f),
        end = Offset(cx + s * 0.085f, bodyTop + bodyHeight - s * 0.02f),
        strokeWidth = outline.width * 1.1f,
        cap = StrokeCap.Round
    )

    // Cute tiny gold collar button
    drawCircle(
        color = VendorVestTrim,
        radius = s * 0.022f,
        center = Offset(cx, bodyTop + s * 0.14f)
    )
    drawCircle(
        color = SouqInk,
        radius = s * 0.022f,
        center = Offset(cx, bodyTop + s * 0.14f),
        style = thinOutline
    )

    // Outline robe silhouette
    drawPath(robePath, color = SouqInk, style = outline)
    // Inner vest border lines
    drawLine(
        color = SouqInk,
        start = Offset(cx - s * 0.06f, bodyTop + s * 0.04f),
        end = Offset(cx - s * 0.07f, bodyTop + bodyHeight + s * 0.01f),
        strokeWidth = thinOutline.width,
        cap = StrokeCap.Round
    )
    drawLine(
        color = SouqInk,
        start = Offset(cx + s * 0.06f, bodyTop + s * 0.04f),
        end = Offset(cx + s * 0.07f, bodyTop + bodyHeight + s * 0.01f),
        strokeWidth = thinOutline.width,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawVendorArm(
    start: Offset,
    end: Offset,
    thickness: Float,
    sleeveColor: Color,
    outline: Stroke
) {
    // Cream sleeve
    drawLine(
        color = SouqInk,
        start = start,
        end = end,
        strokeWidth = thickness + outline.width * 2f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = sleeveColor,
        start = start,
        end = end,
        strokeWidth = thickness,
        cap = StrokeCap.Round
    )
    // Cute round hand
    drawCircle(
        color = VendorSkin,
        radius = thickness * 0.48f,
        center = end
    )
    drawCircle(
        color = SouqInk,
        radius = thickness * 0.48f,
        center = end,
        style = outline
    )
}

private fun DrawScope.drawVendorHead(
    cx: Float,
    baseY: Float,
    s: Float,
    mood: VendorMood,
    isBlinking: Boolean,
    outline: Stroke,
    thinOutline: Stroke
) {
    val headCy = baseY - s * 0.12f
    val headRx = s * 0.255f
    val headRy = s * 0.225f

    // Cute little ears
    drawCircle(color = VendorSkin, radius = s * 0.055f, center = Offset(cx - headRx * 0.94f, headCy + s * 0.02f))
    drawCircle(color = SouqInk, radius = s * 0.055f, center = Offset(cx - headRx * 0.94f, headCy + s * 0.02f), style = outline)
    drawCircle(color = VendorSkin, radius = s * 0.055f, center = Offset(cx + headRx * 0.94f, headCy + s * 0.02f))
    drawCircle(color = SouqInk, radius = s * 0.055f, center = Offset(cx + headRx * 0.94f, headCy + s * 0.02f), style = outline)

    // Soft rounded manga face
    drawOval(
        color = VendorSkin,
        topLeft = Offset(cx - headRx, headCy - headRy),
        size = Size(headRx * 2f, headRy * 2f)
    )
    drawOval(
        color = SouqInk,
        topLeft = Offset(cx - headRx, headCy - headRy),
        size = Size(headRx * 2f, headRy * 2f),
        style = outline
    )

    // Soft brown side hair tufts peeking under turban
    drawArc(
        color = VendorHair,
        startAngle = 150f,
        sweepAngle = 55f,
        useCenter = true,
        topLeft = Offset(cx - headRx * 0.96f, headCy - headRy * 0.55f),
        size = Size(s * 0.13f, s * 0.15f)
    )
    drawArc(
        color = VendorHair,
        startAngle = -25f,
        sweepAngle = 55f,
        useCenter = true,
        topLeft = Offset(cx + headRx * 0.96f - s * 0.13f, headCy - headRy * 0.55f),
        size = Size(s * 0.13f, s * 0.15f)
    )

    // Warm rosy manga blush cheeks
    val blushAlpha = if (mood == VendorMood.VICTORY || mood == VendorMood.PROUD) 0.78f else 0.55f
    drawOval(
        color = VendorBlush.copy(alpha = blushAlpha),
        topLeft = Offset(cx - s * 0.18f, headCy + s * 0.035f),
        size = Size(s * 0.085f, s * 0.048f)
    )
    drawOval(
        color = VendorBlush.copy(alpha = blushAlpha),
        topLeft = Offset(cx + s * 0.095f, headCy + s * 0.035f),
        size = Size(s * 0.085f, s * 0.048f)
    )

    // Expressive manga eyes
    val eyeY = headCy - s * 0.01f
    val eyeOffsetX = s * 0.095f
    if (mood == VendorMood.VICTORY || mood == VendorMood.PROUD || isBlinking) {
        // Happy smiling curved eyes (^ ^) or gentle blink
        val eyeArcPathLeft = Path().apply {
            moveTo(cx - eyeOffsetX - s * 0.04f, eyeY + s * 0.01f)
            quadraticTo(cx - eyeOffsetX, eyeY - (if (isBlinking) -s * 0.02f else s * 0.045f), cx - eyeOffsetX + s * 0.04f, eyeY + s * 0.01f)
        }
        val eyeArcPathRight = Path().apply {
            moveTo(cx + eyeOffsetX - s * 0.04f, eyeY + s * 0.01f)
            quadraticTo(cx + eyeOffsetX, eyeY - (if (isBlinking) -s * 0.02f else s * 0.045f), cx + eyeOffsetX + s * 0.04f, eyeY + s * 0.01f)
        }
        drawPath(eyeArcPathLeft, color = SouqInk, style = outline)
        drawPath(eyeArcPathRight, color = SouqInk, style = outline)
    } else {
        // Cute round shiny manga eyes
        val pupilShiftX = if (mood == VendorMood.THINKING) -s * 0.012f else 0f
        val pupilShiftY = if (mood == VendorMood.THINKING) -s * 0.012f else 0f
        listOf(cx - eyeOffsetX, cx + eyeOffsetX).forEach { ex ->
            drawOval(
                color = SouqInk,
                topLeft = Offset(ex - s * 0.034f + pupilShiftX, eyeY - s * 0.04f + pupilShiftY),
                size = Size(s * 0.068f, s * 0.08f)
            )
            // Primary sparkle highlight
            drawCircle(
                color = SouqCreamLight,
                radius = s * 0.017f,
                center = Offset(ex - s * 0.010f + pupilShiftX, eyeY - s * 0.018f + pupilShiftY)
            )
            // Tiny secondary dot highlight
            drawCircle(
                color = SouqCreamLight,
                radius = s * 0.008f,
                center = Offset(ex + s * 0.012f + pupilShiftX, eyeY + s * 0.012f + pupilShiftY)
            )
        }
    }

    // Friendly tiny eyebrows
    val browY = eyeY - s * 0.075f
    if (mood == VendorMood.CONFUSED) {
        drawLine(
            color = SouqInk,
            start = Offset(cx - eyeOffsetX - s * 0.035f, browY - s * 0.01f),
            end = Offset(cx - eyeOffsetX + s * 0.035f, browY + s * 0.015f),
            strokeWidth = thinOutline.width,
            cap = StrokeCap.Round
        )
        drawLine(
            color = SouqInk,
            start = Offset(cx + eyeOffsetX - s * 0.035f, browY + s * 0.015f),
            end = Offset(cx + eyeOffsetX + s * 0.035f, browY - s * 0.015f),
            strokeWidth = thinOutline.width,
            cap = StrokeCap.Round
        )
    } else {
        drawLine(
            color = SouqInk.copy(alpha = 0.75f),
            start = Offset(cx - eyeOffsetX - s * 0.03f, browY),
            end = Offset(cx - eyeOffsetX + s * 0.03f, browY - s * 0.012f),
            strokeWidth = thinOutline.width,
            cap = StrokeCap.Round
        )
        drawLine(
            color = SouqInk.copy(alpha = 0.75f),
            start = Offset(cx + eyeOffsetX - s * 0.03f, browY - s * 0.012f),
            end = Offset(cx + eyeOffsetX + s * 0.03f, browY),
            strokeWidth = thinOutline.width,
            cap = StrokeCap.Round
        )
    }

    // Cute tiny mustache + warm smile
    val mouthY = headCy + s * 0.078f
    when (mood) {
        VendorMood.VICTORY, VendorMood.PROUD -> {
            // Big joyful open manga smile
            val smile = Path().apply {
                moveTo(cx - s * 0.075f, mouthY - s * 0.008f)
                quadraticTo(cx, mouthY + s * 0.095f, cx + s * 0.075f, mouthY - s * 0.008f)
                close()
            }
            drawPath(smile, color = SouqRose)
            drawPath(smile, color = SouqInk, style = thinOutline)
        }
        VendorMood.CONFUSED -> {
            // Cute wavy unsure mouth
            val waveMouth = Path().apply {
                moveTo(cx - s * 0.048f, mouthY + s * 0.01f)
                quadraticTo(cx - s * 0.015f, mouthY - s * 0.015f, cx, mouthY + s * 0.012f)
                quadraticTo(cx + s * 0.018f, mouthY + s * 0.032f, cx + s * 0.048f, mouthY + s * 0.008f)
            }
            drawPath(waveMouth, color = SouqInk, style = thinOutline)
        }
        VendorMood.THINKING -> {
            drawCircle(
                color = SouqInk.copy(alpha = 0.85f),
                radius = s * 0.019f,
                center = Offset(cx + s * 0.012f, mouthY + s * 0.015f),
                style = thinOutline
            )
        }
        else -> {
            val gentleSmile = Path().apply {
                moveTo(cx - s * 0.055f, mouthY)
                quadraticTo(cx, mouthY + (if (mood == VendorMood.HAPPY) s * 0.068f else s * 0.045f), cx + s * 0.055f, mouthY)
            }
            drawPath(gentleSmile, color = SouqInk, style = thinOutline)
        }
    }

    // Soft coiled terracotta-peach turban (عمامة دافئة)
    val turbanBottomY = headCy - s * 0.09f
    // Turban back dome
    drawOval(
        color = VendorTurban,
        topLeft = Offset(cx - s * 0.28f, turbanBottomY - s * 0.24f),
        size = Size(s * 0.56f, s * 0.30f)
    )
    // Highlight wrap fold
    drawOval(
        color = VendorTurbanLight,
        topLeft = Offset(cx - s * 0.22f, turbanBottomY - s * 0.20f),
        size = Size(s * 0.38f, s * 0.16f)
    )
    // Outline turban dome
    drawOval(
        color = SouqInk,
        topLeft = Offset(cx - s * 0.28f, turbanBottomY - s * 0.24f),
        size = Size(s * 0.56f, s * 0.30f),
        style = outline
    )
    // Cute cross-wrap fold curves
    val wrapLineLeft = Path().apply {
        moveTo(cx - s * 0.25f, turbanBottomY - s * 0.06f)
        quadraticTo(cx - s * 0.04f, turbanBottomY - s * 0.18f, cx + s * 0.18f, turbanBottomY - s * 0.15f)
    }
    val wrapLineRight = Path().apply {
        moveTo(cx + s * 0.24f, turbanBottomY - s * 0.06f)
        quadraticTo(cx + s * 0.05f, turbanBottomY - s * 0.14f, cx - s * 0.14f, turbanBottomY - s * 0.03f)
    }
    drawPath(wrapLineLeft, color = SouqInk, style = thinOutline)
    drawPath(wrapLineRight, color = SouqInk, style = thinOutline)

    // Tiny golden turban brooch gem
    drawRoundRect(
        color = SouqHoney,
        topLeft = Offset(cx - s * 0.035f, turbanBottomY - s * 0.12f),
        size = Size(s * 0.07f, s * 0.095f),
        cornerRadius = CornerRadius(s * 0.035f, s * 0.035f)
    )
    drawRoundRect(
        color = SouqInk,
        topLeft = Offset(cx - s * 0.035f, turbanBottomY - s * 0.12f),
        size = Size(s * 0.07f, s * 0.095f),
        cornerRadius = CornerRadius(s * 0.035f, s * 0.035f),
        style = thinOutline
    )

    // Cute manga sweat-drop when confused
    if (mood == VendorMood.CONFUSED) {
        val dropCx = cx + s * 0.27f
        val dropCy = headCy - s * 0.08f
        val drop = Path().apply {
            moveTo(dropCx, dropCy - s * 0.06f)
            quadraticTo(dropCx + s * 0.045f, dropCy + s * 0.01f, dropCx, dropCy + s * 0.04f)
            quadraticTo(dropCx - s * 0.045f, dropCy + s * 0.01f, dropCx, dropCy - s * 0.06f)
            close()
        }
        drawPath(drop, color = SouqSky)
        drawPath(drop, color = SouqInk, style = thinOutline)
    }
}

private fun DrawScope.drawGentleSparkles(
    cx: Float,
    cy: Float,
    s: Float,
    phase: Float,
    includePetals: Boolean
) {
    val offsets = listOf(
        Offset(-0.37f, -0.22f),
        Offset(0.37f, -0.20f),
        Offset(-0.42f, 0.08f),
        Offset(0.42f, 0.06f)
    )
    offsets.forEachIndexed { idx, rel ->
        val pulse = 0.72f + 0.28f * sin(phase * 1.5f + idx * 1.3f)
        val px = cx + rel.x * s
        val py = cy + rel.y * s + cos(phase + idx) * s * 0.015f
        val r = s * 0.036f * pulse
        val starColor = if (idx % 2 == 0) SouqHoney else SouqRose
        drawFourPointStar(Offset(px, py), r, starColor)
    }
    if (includePetals) {
        drawCircle(
            color = SouqRose.copy(alpha = 0.75f),
            radius = s * 0.018f,
            center = Offset(cx - s * 0.28f, cy - s * 0.36f + sin(phase) * s * 0.015f)
        )
        drawCircle(
            color = SouqSky.copy(alpha = 0.8f),
            radius = s * 0.016f,
            center = Offset(cx + s * 0.29f, cy - s * 0.34f + cos(phase) * s * 0.015f)
        )
    }
}

fun DrawScope.drawFourPointStar(
    center: Offset,
    radius: Float,
    color: Color
) {
    val inner = radius * 0.34f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x + inner * 0.4f, center.y - inner * 0.4f, center.x + radius, center.y)
        quadraticTo(center.x + inner * 0.4f, center.y + inner * 0.4f, center.x, center.y + radius)
        quadraticTo(center.x - inner * 0.4f, center.y + inner * 0.4f, center.x - radius, center.y)
        quadraticTo(center.x - inner * 0.4f, center.y - inner * 0.4f, center.x, center.y - radius)
        close()
    }
    drawPath(path, color = color)
}
