package com.example.ui.art

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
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
import com.example.game.ChapterId
import com.example.game.SouqItem
import com.example.ui.theme.ItemDateDark
import com.example.ui.theme.ItemDateLeaf
import com.example.ui.theme.ItemDateLight
import com.example.ui.theme.ItemDatePrimary
import com.example.ui.theme.ItemLanternBody
import com.example.ui.theme.ItemLanternBrass
import com.example.ui.theme.ItemLanternFlame
import com.example.ui.theme.ItemLanternGlow
import com.example.ui.theme.ItemLanternLight
import com.example.ui.theme.ItemPomDark
import com.example.ui.theme.ItemPomLight
import com.example.ui.theme.ItemPomPrimary
import com.example.ui.theme.ItemSpiceDeep
import com.example.ui.theme.ItemSpiceGlass
import com.example.ui.theme.ItemSpiceLight
import com.example.ui.theme.ItemSpicePrimary
import com.example.ui.theme.ItemSpiceRibbon
import com.example.ui.theme.ItemTeaGlass
import com.example.ui.theme.ItemTeaLight
import com.example.ui.theme.ItemTeaLiquid
import com.example.ui.theme.ItemTeaRim
import com.example.ui.theme.ShelfBody
import com.example.ui.theme.ShelfHighlight
import com.example.ui.theme.SouqCreamLight
import com.example.ui.theme.SouqInk

@Composable
fun SouqItemBadge(
    item: SouqItem,
    chapter: ChapterId = ChapterId.BAGHDAD,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        drawSouqItem(item = item, topLeft = Offset.Zero, boxSize = size, chapter = chapter)
    }
}

/**
 * Draws any of the 5 traditional souq items inside [boxSize] at [topLeft]
 * using soft-manga pastel fills and thin warm espresso ink outlines,
 * switching artwork automatically for each Arab city/season chapter.
 */
fun DrawScope.drawSouqItem(
    item: SouqItem,
    topLeft: Offset,
    boxSize: Size,
    chapter: ChapterId = ChapterId.BAGHDAD
) {
    val s = minOf(boxSize.width, boxSize.height)
    val cx = topLeft.x + boxSize.width / 2f
    val cy = topLeft.y + boxSize.height / 2f
    val strokeW = (s * 0.045f).coerceIn(1.5f, 4.2f)
    val outline = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val innerStroke = Stroke(width = strokeW * 0.65f, cap = StrokeCap.Round, join = StrokeJoin.Round)

    // Subtle soft contact shadow beneath item
    drawOval(
        color = SouqInk.copy(alpha = 0.12f),
        topLeft = Offset(cx - s * 0.32f, cy + s * 0.30f),
        size = Size(s * 0.64f, s * 0.13f)
    )

    when (chapter) {
        ChapterId.BAGHDAD -> when (item) {
            SouqItem.DATES -> drawDates(cx, cy, s, outline)
            SouqItem.SPICES -> drawSpiceJar(cx, cy, s, outline, innerStroke)
            SouqItem.TEA -> drawTeaGlass(cx, cy, s, outline, innerStroke)
            SouqItem.POMEGRANATE -> drawPomegranate(cx, cy, s, outline, innerStroke)
            SouqItem.LANTERN -> drawLantern(cx, cy, s, outline, innerStroke)
        }
        ChapterId.MARRAKESH -> drawMarrakeshItem(item, cx, cy, s, outline, innerStroke)
        ChapterId.CAIRO -> drawCairoItem(item, cx, cy, s, outline, innerStroke)
        ChapterId.DAMASCUS -> drawDamascusItem(item, cx, cy, s, outline, innerStroke)
    }
}

/**
 * تمر: A cozy cluster of 3 plump caramel dates in a tiny woven saucer with two sage palm leaves.
 */
private fun DrawScope.drawDates(
    cx: Float,
    cy: Float,
    s: Float,
    outline: Stroke
) {
    // Two soft palm leaves behind dates
    rotate(degrees = -26f, pivot = Offset(cx - s * 0.08f, cy - s * 0.10f)) {
        val leafPath = Path().apply {
            moveTo(cx - s * 0.08f, cy - s * 0.02f)
            quadraticTo(cx - s * 0.25f, cy - s * 0.32f, cx - s * 0.04f, cy - s * 0.37f)
            quadraticTo(cx + s * 0.06f, cy - s * 0.20f, cx - s * 0.08f, cy - s * 0.02f)
            close()
        }
        drawPath(leafPath, color = ItemDateLeaf)
        drawPath(leafPath, color = SouqInk, style = outline)
    }
    rotate(degrees = 26f, pivot = Offset(cx + s * 0.08f, cy - s * 0.10f)) {
        val leafPath = Path().apply {
            moveTo(cx + s * 0.08f, cy - s * 0.02f)
            quadraticTo(cx + s * 0.25f, cy - s * 0.32f, cx + s * 0.04f, cy - s * 0.37f)
            quadraticTo(cx - s * 0.06f, cy - s * 0.20f, cx + s * 0.08f, cy - s * 0.02f)
            close()
        }
        drawPath(leafPath, color = ItemDateLeaf)
        drawPath(leafPath, color = SouqInk, style = outline)
    }

    // Back-left date
    drawSingleDate(
        cx = cx - s * 0.17f,
        cy = cy + s * 0.04f,
        rx = s * 0.15f,
        ry = s * 0.19f,
        tilt = -18f,
        baseColor = ItemDateDark,
        highlightColor = ItemDatePrimary,
        outline = outline
    )
    // Back-right date
    drawSingleDate(
        cx = cx + s * 0.17f,
        cy = cy + s * 0.04f,
        rx = s * 0.15f,
        ry = s * 0.19f,
        tilt = 18f,
        baseColor = ItemDateDark,
        highlightColor = ItemDatePrimary,
        outline = outline
    )
    // Front plump date
    drawSingleDate(
        cx = cx,
        cy = cy + s * 0.02f,
        rx = s * 0.18f,
        ry = s * 0.22f,
        tilt = 0f,
        baseColor = ItemDatePrimary,
        highlightColor = ItemDateLight,
        outline = outline
    )

    // Tiny woven cream-tan saucer bowl holding the dates
    val bowlPath = Path().apply {
        moveTo(cx - s * 0.35f, cy + s * 0.16f)
        quadraticTo(cx, cy + s * 0.42f, cx + s * 0.35f, cy + s * 0.16f)
        quadraticTo(cx, cy + s * 0.22f, cx - s * 0.35f, cy + s * 0.16f)
        close()
    }
    drawPath(bowlPath, color = ShelfHighlight)
    drawLine(
        color = ShelfBody,
        start = Offset(cx - s * 0.20f, cy + s * 0.25f),
        end = Offset(cx + s * 0.20f, cy + s * 0.25f),
        strokeWidth = outline.width * 0.8f,
        cap = StrokeCap.Round
    )
    drawPath(bowlPath, color = SouqInk, style = outline)
}

private fun DrawScope.drawSingleDate(
    cx: Float,
    cy: Float,
    rx: Float,
    ry: Float,
    tilt: Float,
    baseColor: Color,
    highlightColor: Color,
    outline: Stroke
) {
    rotate(degrees = tilt, pivot = Offset(cx, cy)) {
        drawOval(
            color = baseColor,
            topLeft = Offset(cx - rx, cy - ry),
            size = Size(rx * 2f, ry * 2f)
        )
        // Glossy manga highlight oval
        drawOval(
            color = highlightColor,
            topLeft = Offset(cx - rx * 0.52f, cy - ry * 0.62f),
            size = Size(rx * 0.60f, ry * 0.82f)
        )
        drawCircle(
            color = SouqCreamLight.copy(alpha = 0.85f),
            radius = rx * 0.18f,
            center = Offset(cx - rx * 0.26f, cy - ry * 0.38f)
        )
        drawOval(
            color = SouqInk,
            topLeft = Offset(cx - rx, cy - ry),
            size = Size(rx * 2f, ry * 2f),
            style = outline
        )
    }
}

/**
 * بهارات: Cute rounded apothecary spice jar filled with warm saffron/turmeric and a coral ribbon.
 */
private fun DrawScope.drawSpiceJar(
    cx: Float,
    cy: Float,
    s: Float,
    outline: Stroke,
    innerStroke: Stroke
) {
    // Cork stopper
    drawRoundRect(
        color = ItemDateLight,
        topLeft = Offset(cx - s * 0.14f, cy - s * 0.37f),
        size = Size(s * 0.28f, s * 0.14f),
        cornerRadius = CornerRadius(s * 0.05f, s * 0.05f)
    )
    drawRoundRect(
        color = SouqInk,
        topLeft = Offset(cx - s * 0.14f, cy - s * 0.37f),
        size = Size(s * 0.28f, s * 0.14f),
        cornerRadius = CornerRadius(s * 0.05f, s * 0.05f),
        style = outline
    )

    // Rounded glass body
    val jarPath = Path().apply {
        moveTo(cx - s * 0.16f, cy - s * 0.23f)
        lineTo(cx + s * 0.16f, cy - s * 0.23f)
        quadraticTo(cx + s * 0.36f, cy - s * 0.10f, cx + s * 0.33f, cy + s * 0.20f)
        quadraticTo(cx + s * 0.31f, cy + s * 0.35f, cx, cy + s * 0.35f)
        quadraticTo(cx - s * 0.31f, cy + s * 0.35f, cx - s * 0.33f, cy + s * 0.20f)
        quadraticTo(cx - s * 0.36f, cy - s * 0.10f, cx - s * 0.16f, cy - s * 0.23f)
        close()
    }
    drawPath(jarPath, color = ItemSpiceGlass)

    // Warm golden-saffron spice mound filling bottom 70%
    val spicePath = Path().apply {
        moveTo(cx - s * 0.31f, cy - s * 0.01f)
        quadraticTo(cx - s * 0.12f, cy - s * 0.11f, cx + s * 0.02f, cy - s * 0.06f)
        quadraticTo(cx + s * 0.18f, cy - s * 0.10f, cx + s * 0.31f, cy - s * 0.01f)
        quadraticTo(cx + s * 0.33f, cy + s * 0.18f, cx + s * 0.28f, cy + s * 0.27f)
        quadraticTo(cx + s * 0.20f, cy + s * 0.34f, cx, cy + s * 0.34f)
        quadraticTo(cx - s * 0.20f, cy + s * 0.34f, cx - s * 0.28f, cy + s * 0.27f)
        quadraticTo(cx - s * 0.33f, cy + s * 0.18f, cx - s * 0.31f, cy - s * 0.01f)
        close()
    }
    drawPath(spicePath, color = ItemSpicePrimary)

    // Soft layered light dune inside spice
    val lightWave = Path().apply {
        moveTo(cx - s * 0.26f, cy + s * 0.08f)
        quadraticTo(cx - s * 0.05f, cy - s * 0.02f, cx + s * 0.25f, cy + s * 0.06f)
        quadraticTo(cx + s * 0.12f, cy + s * 0.18f, cx - s * 0.26f, cy + s * 0.16f)
        close()
    }
    drawPath(lightWave, color = ItemSpiceLight)

    // Tiny decorative spice grains
    drawCircle(color = ItemSpiceDeep, radius = s * 0.024f, center = Offset(cx - s * 0.11f, cy + s * 0.22f))
    drawCircle(color = ItemSpiceDeep, radius = s * 0.020f, center = Offset(cx + s * 0.12f, cy + s * 0.19f))
    drawCircle(color = ItemSpiceDeep, radius = s * 0.018f, center = Offset(cx + s * 0.02f, cy + s * 0.26f))

    // Cute cream label badge on jar belly
    drawRoundRect(
        color = SouqCreamLight,
        topLeft = Offset(cx - s * 0.15f, cy + s * 0.04f),
        size = Size(s * 0.30f, s * 0.16f),
        cornerRadius = CornerRadius(s * 0.05f, s * 0.05f)
    )
    drawRoundRect(
        color = ItemSpiceDeep.copy(alpha = 0.7f),
        topLeft = Offset(cx - s * 0.15f, cy + s * 0.04f),
        size = Size(s * 0.30f, s * 0.16f),
        cornerRadius = CornerRadius(s * 0.05f, s * 0.05f),
        style = innerStroke
    )
    drawCircle(
        color = ItemSpiceRibbon,
        radius = s * 0.032f,
        center = Offset(cx, cy + s * 0.12f)
    )

    // Manga glass outline
    drawPath(jarPath, color = SouqInk, style = outline)

    // Jar neck lip + coral ribbon tie
    drawRoundRect(
        color = ItemSpiceRibbon,
        topLeft = Offset(cx - s * 0.19f, cy - s * 0.24f),
        size = Size(s * 0.38f, s * 0.08f),
        cornerRadius = CornerRadius(s * 0.04f, s * 0.04f)
    )
    drawRoundRect(
        color = SouqInk,
        topLeft = Offset(cx - s * 0.19f, cy - s * 0.24f),
        size = Size(s * 0.38f, s * 0.08f),
        cornerRadius = CornerRadius(s * 0.04f, s * 0.04f),
        style = innerStroke
    )

    // Soft glass shine streak
    drawLine(
        color = SouqCreamLight.copy(alpha = 0.85f),
        start = Offset(cx - s * 0.21f, cy - s * 0.08f),
        end = Offset(cx - s * 0.22f, cy + s * 0.06f),
        strokeWidth = s * 0.04f,
        cap = StrokeCap.Round
    )
}

/**
 * استكان شاي: Classic pinched-waist Arabic tea glass on a rounded saucer with gentle steam.
 */
private fun DrawScope.drawTeaGlass(
    cx: Float,
    cy: Float,
    s: Float,
    outline: Stroke,
    innerStroke: Stroke
) {
    // Gentle curled steam wisps
    val steamPaint = Stroke(width = s * 0.032f, cap = StrokeCap.Round)
    val steamLeft = Path().apply {
        moveTo(cx - s * 0.08f, cy - s * 0.24f)
        quadraticTo(cx - s * 0.14f, cy - s * 0.31f, cx - s * 0.07f, cy - s * 0.38f)
    }
    val steamRight = Path().apply {
        moveTo(cx + s * 0.08f, cy - s * 0.24f)
        quadraticTo(cx + s * 0.14f, cy - s * 0.31f, cx + s * 0.07f, cy - s * 0.38f)
    }
    drawPath(steamLeft, color = SouqInk.copy(alpha = 0.35f), style = steamPaint)
    drawPath(steamRight, color = SouqInk.copy(alpha = 0.35f), style = steamPaint)

    // Dainty saucer
    drawOval(
        color = SouqCreamLight,
        topLeft = Offset(cx - s * 0.34f, cy + s * 0.23f),
        size = Size(s * 0.68f, s * 0.15f)
    )
    drawOval(
        color = ItemTeaRim.copy(alpha = 0.7f),
        topLeft = Offset(cx - s * 0.26f, cy + s * 0.26f),
        size = Size(s * 0.52f, s * 0.08f),
        style = innerStroke
    )
    drawOval(
        color = SouqInk,
        topLeft = Offset(cx - s * 0.34f, cy + s * 0.23f),
        size = Size(s * 0.68f, s * 0.15f),
        style = outline
    )

    // Pinched-waist Istikan glass path
    val glassPath = Path().apply {
        moveTo(cx - s * 0.23f, cy - s * 0.18f)
        lineTo(cx + s * 0.23f, cy - s * 0.18f)
        // Pinched inward waist then rounded bottom
        cubicTo(
            cx + s * 0.16f, cy - s * 0.02f,
            cx + s * 0.27f, cy + s * 0.10f,
            cx + s * 0.20f, cy + s * 0.27f
        )
        quadraticTo(cx, cy + s * 0.32f, cx - s * 0.20f, cy + s * 0.27f)
        cubicTo(
            cx - s * 0.27f, cy + s * 0.10f,
            cx - s * 0.16f, cy - s * 0.02f,
            cx - s * 0.23f, cy - s * 0.18f
        )
        close()
    }
    drawPath(glassPath, color = ItemTeaGlass)

    // Rich warm amber-crimson tea inside
    val teaPath = Path().apply {
        moveTo(cx - s * 0.18f, cy - s * 0.05f)
        quadraticTo(cx, cy - s * 0.02f, cx + s * 0.18f, cy - s * 0.05f)
        cubicTo(
            cx + s * 0.19f, cy + s * 0.06f,
            cx + s * 0.24f, cy + s * 0.14f,
            cx + s * 0.18f, cy + s * 0.25f
        )
        quadraticTo(cx, cy + s * 0.30f, cx - s * 0.18f, cy + s * 0.25f)
        cubicTo(
            cx - s * 0.24f, cy + s * 0.14f,
            cx - s * 0.19f, cy + s * 0.06f,
            cx - s * 0.18f, cy - s * 0.05f
        )
        close()
    }
    drawPath(teaPath, color = ItemTeaLiquid)

    // Soft top tea surface meniscus
    drawOval(
        color = ItemTeaLight,
        topLeft = Offset(cx - s * 0.18f, cy - s * 0.09f),
        size = Size(s * 0.36f, s * 0.08f)
    )

    // Decorative gold-pastel band near upper rim
    drawLine(
        color = ItemTeaRim,
        start = Offset(cx - s * 0.20f, cy - s * 0.13f),
        end = Offset(cx + s * 0.20f, cy - s * 0.13f),
        strokeWidth = s * 0.045f,
        cap = StrokeCap.Round
    )

    // Glass shine streak
    drawLine(
        color = SouqCreamLight.copy(alpha = 0.85f),
        start = Offset(cx - s * 0.13f, cy + s * 0.03f),
        end = Offset(cx - s * 0.13f, cy + s * 0.18f),
        strokeWidth = s * 0.038f,
        cap = StrokeCap.Round
    )

    // Crisp dark manga outline
    drawPath(glassPath, color = SouqInk, style = outline)
    // Top elliptical rim
    drawOval(
        color = SouqCreamLight.copy(alpha = 0.7f),
        topLeft = Offset(cx - s * 0.23f, cy - s * 0.21f),
        size = Size(s * 0.46f, s * 0.07f)
    )
    drawOval(
        color = SouqInk,
        topLeft = Offset(cx - s * 0.23f, cy - s * 0.21f),
        size = Size(s * 0.46f, s * 0.07f),
        style = innerStroke
    )
}

/**
 * رمان: Plump dusty-rose pomegranate with scalloped crown and a tiny sage leaf.
 */
private fun DrawScope.drawPomegranate(
    cx: Float,
    cy: Float,
    s: Float,
    outline: Stroke,
    innerStroke: Stroke
) {
    // Tiny sage leaf on the side of the crown
    rotate(degrees = 32f, pivot = Offset(cx + s * 0.10f, cy - s * 0.22f)) {
        val leaf = Path().apply {
            moveTo(cx + s * 0.06f, cy - s * 0.20f)
            quadraticTo(cx + s * 0.26f, cy - s * 0.32f, cx + s * 0.26f, cy - s * 0.18f)
            quadraticTo(cx + s * 0.16f, cy - s * 0.12f, cx + s * 0.06f, cy - s * 0.20f)
            close()
        }
        drawPath(leaf, color = ItemDateLeaf)
        drawPath(leaf, color = SouqInk, style = innerStroke)
    }

    // Iconic scalloped crown on top
    val crown = Path().apply {
        moveTo(cx - s * 0.11f, cy - s * 0.18f)
        lineTo(cx - s * 0.14f, cy - s * 0.34f)
        lineTo(cx - s * 0.04f, cy - s * 0.26f)
        lineTo(cx, cy - s * 0.36f)
        lineTo(cx + s * 0.04f, cy - s * 0.26f)
        lineTo(cx + s * 0.14f, cy - s * 0.34f)
        lineTo(cx + s * 0.11f, cy - s * 0.18f)
        close()
    }
    drawPath(crown, color = ItemPomDark)
    drawPath(crown, color = SouqInk, style = outline)

    // Plump rounded fruit body
    val body = Path().apply {
        moveTo(cx, cy - s * 0.22f)
        cubicTo(
            cx + s * 0.34f, cy - s * 0.20f,
            cx + s * 0.39f, cy + s * 0.22f,
            cx + s * 0.10f, cy + s * 0.33f
        )
        quadraticTo(cx, cy + s * 0.36f, cx - s * 0.10f, cy + s * 0.33f)
        cubicTo(
            cx - s * 0.39f, cy + s * 0.22f,
            cx - s * 0.34f, cy - s * 0.20f,
            cx, cy - s * 0.22f
        )
        close()
    }
    drawPath(body, color = ItemPomPrimary)

    // Soft pastel lower-right shadow crescent
    drawArc(
        color = ItemPomDark.copy(alpha = 0.45f),
        startAngle = 10f,
        sweepAngle = 120f,
        useCenter = false,
        topLeft = Offset(cx - s * 0.26f, cy - s * 0.12f),
        size = Size(s * 0.52f, s * 0.41f),
        style = Stroke(width = s * 0.08f, cap = StrokeCap.Round)
    )

    // Soft upper-left manga blush shine
    drawOval(
        color = ItemPomLight,
        topLeft = Offset(cx - s * 0.22f, cy - s * 0.10f),
        size = Size(s * 0.18f, s * 0.24f)
    )
    drawCircle(
        color = SouqCreamLight.copy(alpha = 0.85f),
        radius = s * 0.042f,
        center = Offset(cx - s * 0.15f, cy - s * 0.03f)
    )
    drawCircle(
        color = SouqCreamLight.copy(alpha = 0.7f),
        radius = s * 0.022f,
        center = Offset(cx - s * 0.09f, cy + s * 0.06f)
    )

    // Thin dark espresso outline
    drawPath(body, color = SouqInk, style = outline)
}

/**
 * فانوس: Charming pastel turquoise Arabic lantern with glowing golden arched window & flame.
 */
private fun DrawScope.drawLantern(
    cx: Float,
    cy: Float,
    s: Float,
    outline: Stroke,
    innerStroke: Stroke
) {
    // Top brass hanging ring
    drawCircle(
        color = ItemLanternBrass,
        radius = s * 0.065f,
        center = Offset(cx, cy - s * 0.35f)
    )
    drawCircle(
        color = SouqInk,
        radius = s * 0.065f,
        center = Offset(cx, cy - s * 0.35f),
        style = outline
    )

    // Rounded turquoise dome cap
    val dome = Path().apply {
        moveTo(cx - s * 0.21f, cy - s * 0.14f)
        cubicTo(
            cx - s * 0.20f, cy - s * 0.29f,
            cx - s * 0.08f, cy - s * 0.30f,
            cx, cy - s * 0.31f
        )
        cubicTo(
            cx + s * 0.08f, cy - s * 0.30f,
            cx + s * 0.20f, cy - s * 0.29f,
            cx + s * 0.21f, cy - s * 0.14f
        )
        close()
    }
    drawPath(dome, color = ItemLanternBody)
    drawPath(dome, color = SouqInk, style = outline)

    // Lantern glass trapezoid body
    val body = Path().apply {
        moveTo(cx - s * 0.23f, cy - s * 0.09f)
        lineTo(cx + s * 0.23f, cy - s * 0.09f)
        lineTo(cx + s * 0.18f, cy + s * 0.25f)
        quadraticTo(cx, cy + s * 0.29f, cx - s * 0.18f, cy + s * 0.25f)
        close()
    }
    drawPath(body, color = ItemLanternLight)

    // Warm arched inner glow window
    val window = Path().apply {
        moveTo(cx - s * 0.11f, cy + s * 0.22f)
        lineTo(cx - s * 0.11f, cy + s * 0.04f)
        cubicTo(
            cx - s * 0.11f, cy - s * 0.04f,
            cx + s * 0.11f, cy - s * 0.04f,
            cx + s * 0.11f, cy + s * 0.04f
        )
        lineTo(cx + s * 0.11f, cy + s * 0.22f)
        close()
    }
    drawPath(window, color = ItemLanternGlow)
    drawPath(window, color = ItemLanternBody, style = innerStroke)

    // Soft calm coral flame teardrop inside window
    val flame = Path().apply {
        moveTo(cx, cy + s * 0.03f)
        quadraticTo(cx + s * 0.065f, cy + s * 0.12f, cx, cy + s * 0.17f)
        quadraticTo(cx - s * 0.065f, cy + s * 0.12f, cx, cy + s * 0.03f)
        close()
    }
    drawPath(flame, color = ItemLanternFlame)
    drawCircle(
        color = SouqCreamLight.copy(alpha = 0.85f),
        radius = s * 0.02f,
        center = Offset(cx, cy + s * 0.12f)
    )

    // Outline main lantern body
    drawPath(body, color = SouqInk, style = outline)

    // Upper brass lip
    drawRoundRect(
        color = ItemLanternBrass,
        topLeft = Offset(cx - s * 0.26f, cy - s * 0.145f),
        size = Size(s * 0.52f, s * 0.065f),
        cornerRadius = CornerRadius(s * 0.03f, s * 0.03f)
    )
    drawRoundRect(
        color = SouqInk,
        topLeft = Offset(cx - s * 0.26f, cy - s * 0.145f),
        size = Size(s * 0.52f, s * 0.065f),
        cornerRadius = CornerRadius(s * 0.03f, s * 0.03f),
        style = innerStroke
    )

    // Bottom brass base
    drawRoundRect(
        color = ItemLanternBrass,
        topLeft = Offset(cx - s * 0.22f, cy + s * 0.25f),
        size = Size(s * 0.44f, s * 0.075f),
        cornerRadius = CornerRadius(s * 0.035f, s * 0.035f)
    )
    drawRoundRect(
        color = SouqInk,
        topLeft = Offset(cx - s * 0.22f, cy + s * 0.25f),
        size = Size(s * 0.44f, s * 0.075f),
        cornerRadius = CornerRadius(s * 0.035f, s * 0.035f),
        style = innerStroke
    )
}
