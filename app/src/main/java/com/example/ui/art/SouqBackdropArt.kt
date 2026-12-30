package com.example.ui.art

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.game.ChapterId
import com.example.game.Season
import com.example.game.SouqItem
import com.example.game.TimeOfDay
import com.example.ui.theme.AwningShadow
import com.example.ui.theme.AwningStripeA
import com.example.ui.theme.SouqHoney
import com.example.ui.theme.SouqInk
import com.example.ui.theme.SouqRoseSoft
import com.example.ui.theme.SouqSageSoft
import com.example.ui.theme.SouqSkySoft
import kotlin.math.cos
import kotlin.math.sin

/**
 * Rich animated seasonal & day/night soft-manga souq backdrop.
 * Smoothly adapts its sky palette, city skyline/arches, awning stripes,
 * crescent moon/stars (at night), swaying lanterns, and gentle seasonal particles!
 */
@Composable
fun SouqPaperBackground(
    chapter: ChapterId = ChapterId.BAGHDAD,
    timeOfDay: TimeOfDay = TimeOfDay.DAY,
    showAwning: Boolean = true,
    showHangingLanterns: Boolean = true,
    modifier: Modifier = Modifier
) {
    val rawPalette = chapter.palette(timeOfDay)
    val density = LocalDensity.current
    val statusBarTopPx = WindowInsets.statusBars.getTop(density).toFloat()
    val awningTopPx = statusBarTopPx + with(density) { 2.dp.toPx() }
    val canopyHeightPx = with(density) { 14.dp.toPx() }
    val maxScallopDropPx = with(density) { 14.dp.toPx() }
    val lanternCordTopPx = if (showAwning) awningTopPx + canopyHeightPx + maxScallopDropPx * 0.45f else statusBarTopPx

    val skyTop by animateColorAsState(rawPalette.skyTop, tween(650), label = "skyTop")
    val skyMid by animateColorAsState(rawPalette.skyMid, tween(650), label = "skyMid")
    val skyBottom by animateColorAsState(rawPalette.skyBottom, tween(650), label = "skyBottom")
    val halo by animateColorAsState(rawPalette.halo, tween(650), label = "halo")
    val archFill by animateColorAsState(rawPalette.archFill, tween(650), label = "archFill")
    val awningA by animateColorAsState(rawPalette.awningA, tween(650), label = "awningA")
    val awningB by animateColorAsState(rawPalette.awningB, tween(650), label = "awningB")

    val transition = rememberInfiniteTransition(label = "bg_ambient")
    val sway by transition.animateFloat(
        initialValue = -3.2f,
        targetValue = 3.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sway"
    )
    val weatherDrift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 11000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "weather"
    )
    val twinkle by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "twinkle"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Calm vertical sky gradient
        drawRect(
            brush = Brush.verticalGradient(colors = listOf(skyTop, skyMid, skyBottom)),
            size = size
        )

        // Subtle warm sunlit or soft moonlit halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(halo.copy(alpha = if (rawPalette.isNight) 0.24f else 0.50f), skyTop.copy(alpha = 0f)),
                center = Offset(w * 0.5f, h * 0.22f),
                radius = w * 0.65f
            ),
            radius = w * 0.65f,
            center = Offset(w * 0.5f, h * 0.22f)
        )

        // Soft twinkling stars & cute crescent moon during Night mode!
        if (rawPalette.isNight) {
            drawNightSky(w, h, twinkle, halo)
        } else if (chapter.season == Season.SUMMER) {
            // Soft sunny rays in summer daytime
            drawCircle(
                color = halo.copy(alpha = 0.35f),
                radius = w * 0.14f,
                center = Offset(w * 0.20f, h * 0.20f)
            )
        }

        // City-specific soft manga horizon & architectural arches
        drawCityArchitecture(chapter, w, h, archFill, rawPalette.isNight)

        // Gentle curved courtyard floor silhouette
        drawArc(
            color = archFill.copy(alpha = if (rawPalette.isNight) 0.45f else 0.62f),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(-w * 0.15f, h * 0.88f),
            size = Size(w * 1.3f, h * 0.30f)
        )

        // Gentle seasonal weather particles (snow / leaves / petals / sun motes)
        drawSeasonalWeather(
            season = chapter.season,
            particleColor = rawPalette.particle,
            isNight = rawPalette.isNight,
            w = w,
            h = h,
            drift = weatherDrift
        )

        if (showAwning) {
            drawSouqAwning(
                w = w,
                topY = awningTopPx,
                canopyH = canopyHeightPx,
                maxScallopDrop = maxScallopDropPx,
                awningA = awningA,
                awningB = awningB,
                isNight = rawPalette.isNight
            )
        }

        if (showHangingLanterns) {
            drawHangingLantern(
                anchorX = w * 0.13f,
                anchorY = lanternCordTopPx,
                cordLength = 26f,
                lanternSize = (w * 0.10f).coerceIn(34f, 52f),
                angleDeg = sway,
                chapter = chapter,
                glowHalo = rawPalette.isNight
            )
            drawHangingLantern(
                anchorX = w * 0.87f,
                anchorY = lanternCordTopPx,
                cordLength = 34f,
                lanternSize = (w * 0.09f).coerceIn(32f, 48f),
                angleDeg = -sway * 0.85f,
                chapter = chapter,
                glowHalo = rawPalette.isNight
            )
        }
    }
}

private fun DrawScope.drawNightSky(w: Float, h: Float, twinkle: Float, moonColor: Color) {
    // Cute serene crescent moon
    val moonCenter = Offset(w * 0.77f, h * 0.18f)
    val moonR = (w * 0.068f).coerceIn(24f, 40f)
    drawCircle(color = moonColor.copy(alpha = 0.22f), radius = moonR * 1.6f, center = moonCenter)
    drawCircle(color = moonColor, radius = moonR, center = moonCenter)
    drawCircle(color = Color(0xFF363C5A).copy(alpha = 0.92f), radius = moonR * 0.86f, center = Offset(moonCenter.x - moonR * 0.34f, moonCenter.y - moonR * 0.16f))

    // Soft twinkling stars
    val starSpots = listOf(
        0.16f to 0.18f, 0.30f to 0.14f, 0.44f to 0.22f, 0.62f to 0.15f,
        0.88f to 0.26f, 0.10f to 0.30f, 0.54f to 0.11f, 0.24f to 0.26f
    )
    starSpots.forEachIndexed { idx, (rx, ry) ->
        val alpha = (if (idx % 2 == 0) twinkle else 1.25f - twinkle).coerceIn(0.25f, 0.92f)
        drawFourPointStar(
            center = Offset(w * rx, h * ry),
            radius = 5f + (idx % 3) * 2.4f,
            color = moonColor.copy(alpha = alpha)
        )
    }
}

private fun DrawScope.drawCityArchitecture(
    chapter: ChapterId,
    w: Float,
    h: Float,
    archFill: Color,
    isNight: Boolean
) {
    val lineColor = if (isNight) Color.White.copy(alpha = 0.08f) else SouqInk.copy(alpha = 0.07f)
    val archStroke = Stroke(width = 2.1f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val count = 3
    val archW = w / count
    val topY = h * 0.22f
    val archBottom = h * 0.80f

    // Distant iconic horizon silhouette unique to each country
    when (chapter) {
        ChapterId.CAIRO -> {
            // Subtle distant pyramids on horizon
            val pyrColor = archFill.copy(alpha = 0.65f)
            val pyr1 = Path().apply {
                moveTo(w * 0.08f, h * 0.86f)
                lineTo(w * 0.30f, h * 0.60f)
                lineTo(w * 0.52f, h * 0.86f)
                close()
            }
            val pyr2 = Path().apply {
                moveTo(w * 0.42f, h * 0.86f)
                lineTo(w * 0.62f, h * 0.65f)
                lineTo(w * 0.84f, h * 0.86f)
                close()
            }
            drawPath(pyr1, color = pyrColor)
            drawPath(pyr2, color = pyrColor.copy(alpha = 0.50f))
        }
        ChapterId.BAGHDAD -> {
            // Soft curved date palm trunk & frond silhouette on corner
            val palmColor = archFill.copy(alpha = 0.72f)
            drawLine(palmColor, Offset(w * 0.91f, h * 0.88f), Offset(w * 0.84f, h * 0.45f), strokeWidth = 10f, cap = StrokeCap.Round)
            listOf(-150f, -110f, -65f, -20f, 15f).forEach { deg ->
                rotate(deg, Offset(w * 0.84f, h * 0.45f)) {
                    drawOval(palmColor, Offset(w * 0.84f, h * 0.42f), Size(w * 0.16f, 22f))
                }
            }
        }
        else -> Unit
    }

    for (i in 0 until count) {
        val left = i * archW + archW * 0.08f
        val right = (i + 1) * archW - archW * 0.08f
        val mid = (left + right) / 2f
        val archPath = Path().apply {
            moveTo(left, archBottom)
            lineTo(left, topY + archW * 0.44f)
            when (chapter) {
                ChapterId.MARRAKESH -> {
                    // Moroccan rounded keyhole arch feel
                    cubicTo(left - 8f, topY + archW * 0.10f, mid - archW * 0.12f, topY, mid, topY - 12f)
                    cubicTo(mid + archW * 0.12f, topY, right + 8f, topY + archW * 0.10f, right, topY + archW * 0.44f)
                }
                ChapterId.DAMASCUS -> {
                    // Scalloped Damascene pointed arch
                    quadraticTo(left, topY + archW * 0.06f, mid, topY - 14f)
                    quadraticTo(right, topY + archW * 0.06f, right, topY + archW * 0.44f)
                }
                else -> {
                    cubicTo(left, topY + archW * 0.12f, mid - archW * 0.14f, topY + archW * 0.04f, mid, topY)
                    cubicTo(mid + archW * 0.14f, topY + archW * 0.04f, right, topY + archW * 0.12f, right, topY + archW * 0.44f)
                }
            }
            lineTo(right, archBottom)
        }
        drawPath(archPath, color = archFill.copy(alpha = 0.45f))
        drawPath(archPath, color = lineColor, style = archStroke)
    }
}

private fun DrawScope.drawSeasonalWeather(
    season: Season,
    particleColor: Color,
    isNight: Boolean,
    w: Float,
    h: Float,
    drift: Float
) {
    val count = when (season) {
        Season.WINTER -> 18
        Season.SPRING -> 14
        Season.AUTUMN -> 12
        Season.SUMMER -> 10
    }
    for (i in 0 until count) {
        val seedX = ((i * 61 + 19) % 100) / 100f
        val speed = 0.65f + (i % 4) * 0.16f
        val rawY = ((drift * speed) + (i * 0.21f)) % 1f
        val swayX = sin(rawY * Math.PI * 2 + i).toFloat() * if (season == Season.WINTER) 16f else 24f
        val px = (w * seedX + swayX).coerceIn(8f, w - 8f)
        val py = h * rawY

        when (season) {
            Season.WINTER -> {
                // Soft rounded pastel snowflakes
                val r = 4f + (i % 3) * 2.2f
                drawCircle(color = particleColor.copy(alpha = if (isNight) 0.78f else 0.88f), radius = r, center = Offset(px, py))
            }
            Season.SPRING -> {
                // Drifting pastel blossom petals
                rotate(degrees = rawY * 210f + i * 30f, pivot = Offset(px, py)) {
                    drawOval(
                        color = particleColor.copy(alpha = 0.58f),
                        topLeft = Offset(px - 8f, py - 4.5f),
                        size = Size(16f, 9f)
                    )
                }
            }
            Season.AUTUMN -> {
                // Drifting curved autumn leaves
                rotate(degrees = rawY * 260f + i * 40f, pivot = Offset(px, py)) {
                    drawOval(
                        color = particleColor.copy(alpha = 0.52f),
                        topLeft = Offset(px - 10f, py - 5f),
                        size = Size(20f, 10f)
                    )
                }
            }
            Season.SUMMER -> {
                // Warm serene floating golden sun motes
                val r = 3.5f + (i % 3) * 2f
                drawCircle(color = particleColor.copy(alpha = 0.34f), radius = r * 1.8f, center = Offset(px, py))
                drawCircle(color = particleColor.copy(alpha = 0.55f), radius = r * 0.7f, center = Offset(px, py))
            }
        }
    }
}

private fun DrawScope.drawSouqAwning(
    w: Float,
    topY: Float,
    canopyH: Float,
    maxScallopDrop: Float,
    awningA: Color,
    awningB: Color,
    isNight: Boolean
) {
    val stripes = 7
    val stripeW = w / stripes
    val scallopH = (stripeW * 0.28f).coerceAtMost(maxScallopDrop)
    val outline = Stroke(width = 2.4f, cap = StrokeCap.Round, join = StrokeJoin.Round)

    // Subtle crisp top trim line separating awning cleanly from status bar
    drawLine(
        color = SouqInk.copy(alpha = 0.25f),
        start = Offset(0f, topY),
        end = Offset(w, topY),
        strokeWidth = 2f
    )

    for (i in 0 until stripes) {
        val x = i * stripeW
        drawArc(
            color = if (isNight) Color.Black.copy(alpha = 0.20f) else AwningShadow.copy(alpha = 0.42f),
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(x, topY + canopyH - scallopH * 0.65f + 4f),
            size = Size(stripeW, scallopH * 1.45f)
        )
    }

    for (i in 0 until stripes) {
        val x = i * stripeW
        val color = if (i % 2 == 0) awningA else awningB
        drawRect(color = color, topLeft = Offset(x, topY), size = Size(stripeW + 0.5f, canopyH))
        drawArc(
            color = color,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(x, topY + canopyH - scallopH * 0.72f),
            size = Size(stripeW, scallopH * 1.45f)
        )
        drawArc(
            color = SouqInk.copy(alpha = 0.45f),
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(x, topY + canopyH - scallopH * 0.72f),
            size = Size(stripeW, scallopH * 1.45f),
            style = outline
        )
        if (i > 0) {
            drawLine(
                color = SouqInk.copy(alpha = 0.2f),
                start = Offset(x, topY),
                end = Offset(x, topY + canopyH),
                strokeWidth = 1.4f
            )
        }
    }
}

private fun DrawScope.drawHangingLantern(
    anchorX: Float,
    anchorY: Float,
    cordLength: Float,
    lanternSize: Float,
    angleDeg: Float,
    chapter: ChapterId,
    glowHalo: Boolean
) {
    rotate(degrees = angleDeg, pivot = Offset(anchorX, anchorY)) {
        drawLine(
            color = if (glowHalo) Color(0xFFF3E2C4).copy(alpha = 0.55f) else SouqInk.copy(alpha = 0.55f),
            start = Offset(anchorX, anchorY),
            end = Offset(anchorX, anchorY + cordLength),
            strokeWidth = 2.2f,
            cap = StrokeCap.Round
        )
        val center = Offset(anchorX, anchorY + cordLength + lanternSize * 0.36f)
        if (glowHalo) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFE59D).copy(alpha = 0.42f), Color.Transparent),
                    center = center,
                    radius = lanternSize * 1.45f
                ),
                radius = lanternSize * 1.45f,
                center = center
            )
        }
        drawSouqItem(
            item = SouqItem.LANTERN,
            topLeft = Offset(anchorX - lanternSize / 2f, anchorY + cordLength - lanternSize * 0.14f),
            boxSize = Size(lanternSize, lanternSize),
            chapter = chapter
        )
    }
}

@Composable
fun CalmCelebrationPetals(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "petals")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "drift"
    )

    val colors = listOf(SouqHoney, SouqRoseSoft, SouqSageSoft, SouqSkySoft, AwningStripeA)

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val count = 16
        for (i in 0 until count) {
            val seedX = ((i * 73 + 17) % 100) / 100f
            val speed = 0.7f + (i % 4) * 0.18f
            val rawY = ((drift * speed) + (i * 0.19f)) % 1f
            val px = w * seedX + sin(rawY * Math.PI * 2 + i).toFloat() * 18f
            val py = h * rawY
            val color = colors[i % colors.size].copy(alpha = 0.75f)
            if (i % 3 == 0) {
                drawFourPointStar(Offset(px, py), radius = 10f + (i % 3) * 3f, color = color)
            } else {
                rotate(degrees = rawY * 180f + i * 24f, pivot = Offset(px, py)) {
                    drawOval(color = color, topLeft = Offset(px - 8f, py - 5f), size = Size(16f, 10f))
                }
            }
        }
    }
}
