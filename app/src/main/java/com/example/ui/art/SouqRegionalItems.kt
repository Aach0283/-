package com.example.ui.art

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
import com.example.game.SouqItem
import com.example.ui.theme.SouqCreamLight
import com.example.ui.theme.SouqHoney
import com.example.ui.theme.SouqInk
import com.example.ui.theme.SouqRose
import com.example.ui.theme.SouqSage

// --- Marrakesh (Autumn) soft-manga icons ---
internal fun DrawScope.drawMarrakeshItem(
    item: SouqItem,
    cx: Float,
    cy: Float,
    s: Float,
    outline: Stroke,
    inner: Stroke
) {
    when (item) {
        SouqItem.DATES -> drawTagine(cx, cy, s, outline, inner)
        SouqItem.SPICES -> drawArganBottle(cx, cy, s, outline, inner)
        SouqItem.TEA -> drawMintTeaGlass(cx, cy, s, outline, inner)
        SouqItem.POMEGRANATE -> drawOrangeFruit(cx, cy, s, outline, inner)
        SouqItem.LANTERN -> drawMoroccanLantern(cx, cy, s, outline, inner)
    }
}

private fun DrawScope.drawTagine(cx: Float, cy: Float, s: Float, outline: Stroke, inner: Stroke) {
    // Gentle steam wisps
    val steam = Stroke(width = s * 0.03f, cap = StrokeCap.Round)
    drawPath(Path().apply {
        moveTo(cx - s * 0.05f, cy - s * 0.30f)
        quadraticTo(cx - s * 0.11f, cy - s * 0.36f, cx - s * 0.03f, cy - s * 0.41f)
    }, color = SouqInk.copy(alpha = 0.3f), style = steam)

    // Conical painted lid
    val lid = Path().apply {
        moveTo(cx - s * 0.32f, cy + s * 0.14f)
        quadraticTo(cx - s * 0.18f, cy - s * 0.10f, cx - s * 0.06f, cy - s * 0.25f)
        quadraticTo(cx, cy - s * 0.30f, cx + s * 0.06f, cy - s * 0.25f)
        quadraticTo(cx + s * 0.18f, cy - s * 0.10f, cx + s * 0.32f, cy + s * 0.14f)
        close()
    }
    drawPath(lid, color = Color(0xFFD9876C))
    // Decorative painted wave stripe
    drawLine(
        color = Color(0xFFFFF0D9),
        start = Offset(cx - s * 0.22f, cy + s * 0.04f),
        end = Offset(cx + s * 0.22f, cy + s * 0.04f),
        strokeWidth = s * 0.06f,
        cap = StrokeCap.Round
    )
    drawCircle(color = Color(0xFFE9BA5B), radius = s * 0.025f, center = Offset(cx - s * 0.10f, cy + s * 0.04f))
    drawCircle(color = Color(0xFFE9BA5B), radius = s * 0.025f, center = Offset(cx + s * 0.10f, cy + s * 0.04f))
    drawCircle(color = Color(0xFF6FA39A), radius = s * 0.025f, center = Offset(cx, cy + s * 0.04f))
    drawPath(lid, color = SouqInk, style = outline)

    // Top handle knob
    drawCircle(color = Color(0xFFE9BA5B), radius = s * 0.055f, center = Offset(cx, cy - s * 0.25f))
    drawCircle(color = SouqInk, radius = s * 0.055f, center = Offset(cx, cy - s * 0.25f), style = inner)

    // Shallow terracotta base dish
    val dish = Path().apply {
        moveTo(cx - s * 0.36f, cy + s * 0.14f)
        lineTo(cx + s * 0.36f, cy + s * 0.14f)
        quadraticTo(cx + s * 0.31f, cy + s * 0.33f, cx, cy + s * 0.33f)
        quadraticTo(cx - s * 0.31f, cy + s * 0.33f, cx - s * 0.36f, cy + s * 0.14f)
        close()
    }
    drawPath(dish, color = Color(0xFFC77259))
    drawPath(dish, color = SouqInk, style = outline)
}

private fun DrawScope.drawArganBottle(cx: Float, cy: Float, s: Float, outline: Stroke, inner: Stroke) {
    // Dropper cap
    drawRoundRect(
        color = Color(0xFF8A654A),
        topLeft = Offset(cx - s * 0.08f, cy - s * 0.37f),
        size = Size(s * 0.16f, s * 0.15f),
        cornerRadius = CornerRadius(s * 0.05f, s * 0.05f)
    )
    drawRoundRect(
        color = SouqInk,
        topLeft = Offset(cx - s * 0.08f, cy - s * 0.37f),
        size = Size(s * 0.16f, s * 0.15f),
        cornerRadius = CornerRadius(s * 0.05f, s * 0.05f),
        style = outline
    )
    // Teardrop amber glass bottle
    val body = Path().apply {
        moveTo(cx - s * 0.09f, cy - s * 0.22f)
        lineTo(cx + s * 0.09f, cy - s * 0.22f)
        cubicTo(cx + s * 0.33f, cy - s * 0.05f, cx + s * 0.30f, cy + s * 0.32f, cx, cy + s * 0.33f)
        cubicTo(cx - s * 0.30f, cy + s * 0.32f, cx - s * 0.33f, cy - s * 0.05f, cx - s * 0.09f, cy - s * 0.22f)
        close()
    }
    drawPath(body, color = Color(0xFFF2C15E))
    drawOval(color = Color(0xFFFDE39E), topLeft = Offset(cx - s * 0.20f, cy - s * 0.04f), size = Size(s * 0.16f, s * 0.24f))
    // Cute oil droplet label
    drawCircle(color = SouqCreamLight, radius = s * 0.10f, center = Offset(cx + s * 0.02f, cy + s * 0.12f))
    drawCircle(color = Color(0xFFD69A32), radius = s * 0.045f, center = Offset(cx + s * 0.02f, cy + s * 0.12f))
    drawPath(body, color = SouqInk, style = outline)
    // Collar ribbon
    drawRoundRect(
        color = Color(0xFFD96F62),
        topLeft = Offset(cx - s * 0.11f, cy - s * 0.23f),
        size = Size(s * 0.22f, s * 0.06f),
        cornerRadius = CornerRadius(s * 0.03f, s * 0.03f)
    )
    drawRoundRect(
        color = SouqInk,
        topLeft = Offset(cx - s * 0.11f, cy - s * 0.23f),
        size = Size(s * 0.22f, s * 0.06f),
        cornerRadius = CornerRadius(s * 0.03f, s * 0.03f),
        style = inner
    )
}

private fun DrawScope.drawMintTeaGlass(cx: Float, cy: Float, s: Float, outline: Stroke, inner: Stroke) {
    // Fresh green mint sprigs peeking out
    rotate(-22f, Offset(cx - s * 0.08f, cy - s * 0.18f)) {
        drawOval(color = Color(0xFF7CB687), topLeft = Offset(cx - s * 0.16f, cy - s * 0.36f), size = Size(s * 0.14f, s * 0.22f))
        drawOval(color = SouqInk, topLeft = Offset(cx - s * 0.16f, cy - s * 0.36f), size = Size(s * 0.14f, s * 0.22f), style = inner)
    }
    rotate(22f, Offset(cx + s * 0.08f, cy - s * 0.18f)) {
        drawOval(color = Color(0xFF8EC596), topLeft = Offset(cx + s * 0.02f, cy - s * 0.35f), size = Size(s * 0.14f, s * 0.21f))
        drawOval(color = SouqInk, topLeft = Offset(cx + s * 0.02f, cy - s * 0.35f), size = Size(s * 0.14f, s * 0.21f), style = inner)
    }
    // Tall patterned Moroccan glass
    val glass = Path().apply {
        moveTo(cx - s * 0.23f, cy - s * 0.16f)
        lineTo(cx + s * 0.23f, cy - s * 0.16f)
        lineTo(cx + s * 0.18f, cy + s * 0.30f)
        quadraticTo(cx, cy + s * 0.34f, cx - s * 0.18f, cy + s * 0.30f)
        close()
    }
    drawPath(glass, color = Color(0xFFE0F1EC))
    // Golden mint tea inside
    val liquid = Path().apply {
        moveTo(cx - s * 0.20f, cy - s * 0.02f)
        lineTo(cx + s * 0.20f, cy - s * 0.02f)
        lineTo(cx + s * 0.17f, cy + s * 0.29f)
        quadraticTo(cx, cy + s * 0.32f, cx - s * 0.17f, cy + s * 0.29f)
        close()
    }
    drawPath(liquid, color = Color(0xFFDFB062))
    // Decorative turquoise filigree stripe
    drawLine(color = Color(0xFF6BAEA5), start = Offset(cx - s * 0.21f, cy - s * 0.08f), end = Offset(cx + s * 0.21f, cy - s * 0.08f), strokeWidth = s * 0.055f)
    drawLine(color = SouqHoney, start = Offset(cx - s * 0.19f, cy + s * 0.14f), end = Offset(cx + s * 0.19f, cy + s * 0.14f), strokeWidth = s * 0.045f)
    drawPath(glass, color = SouqInk, style = outline)
}

private fun DrawScope.drawOrangeFruit(cx: Float, cy: Float, s: Float, outline: Stroke, inner: Stroke) {
    // Leaf
    rotate(28f, Offset(cx + s * 0.08f, cy - s * 0.25f)) {
        drawOval(color = Color(0xFF7CB687), topLeft = Offset(cx + s * 0.02f, cy - s * 0.36f), size = Size(s * 0.22f, s * 0.11f))
        drawOval(color = SouqInk, topLeft = Offset(cx + s * 0.02f, cy - s * 0.36f), size = Size(s * 0.22f, s * 0.11f), style = inner)
    }
    drawLine(color = SouqInk, start = Offset(cx, cy - s * 0.23f), end = Offset(cx, cy - s * 0.32f), strokeWidth = outline.width, cap = StrokeCap.Round)
    // Plump sunny orange
    drawCircle(color = Color(0xFFF29A52), radius = s * 0.29f, center = Offset(cx, cy + s * 0.04f))
    drawOval(color = Color(0xFFF9BE7C), topLeft = Offset(cx - s * 0.21f, cy - s * 0.14f), size = Size(s * 0.18f, s * 0.22f))
    drawCircle(color = SouqCreamLight.copy(alpha = 0.85f), radius = s * 0.04f, center = Offset(cx - s * 0.13f, cy - s * 0.07f))
    drawCircle(color = Color(0xFFD97938), radius = s * 0.02f, center = Offset(cx + s * 0.11f, cy + s * 0.14f))
    drawCircle(color = Color(0xFFD97938), radius = s * 0.018f, center = Offset(cx + s * 0.16f, cy + s * 0.06f))
    drawCircle(color = SouqInk, radius = s * 0.29f, center = Offset(cx, cy + s * 0.04f), style = outline)
}

private fun DrawScope.drawMoroccanLantern(cx: Float, cy: Float, s: Float, outline: Stroke, inner: Stroke) {
    // Ring
    drawCircle(color = SouqHoney, radius = s * 0.055f, center = Offset(cx, cy - s * 0.35f))
    drawCircle(color = SouqInk, radius = s * 0.055f, center = Offset(cx, cy - s * 0.35f), style = inner)
    // Starry diamond body
    val diamond = Path().apply {
        moveTo(cx, cy - s * 0.29f)
        lineTo(cx + s * 0.25f, cy - s * 0.02f)
        lineTo(cx, cy + s * 0.32f)
        lineTo(cx - s * 0.25f, cy - s * 0.02f)
        close()
    }
    drawPath(diamond, color = Color(0xFF7B8EC2))
    // Glowing inner arch
    drawCircle(color = Color(0xFFFFF0A8), radius = s * 0.13f, center = Offset(cx, cy + s * 0.01f))
    drawCircle(color = Color(0xFFF29A63), radius = s * 0.05f, center = Offset(cx, cy + s * 0.02f))
    drawPath(diamond, color = SouqInk, style = outline)
    // Brass crossbar lines
    drawLine(color = SouqHoney, start = Offset(cx - s * 0.16f, cy - s * 0.02f), end = Offset(cx + s * 0.16f, cy - s * 0.02f), strokeWidth = s * 0.03f, cap = StrokeCap.Round)
}

// --- Cairo (Spring) soft-manga icons ---
internal fun DrawScope.drawCairoItem(
    item: SouqItem,
    cx: Float,
    cy: Float,
    s: Float,
    outline: Stroke,
    inner: Stroke
) {
    when (item) {
        SouqItem.DATES -> drawMango(cx, cy, s, outline, inner)
        SouqItem.SPICES -> drawKahkCookie(cx, cy, s, outline, inner)
        SouqItem.TEA -> drawHibiscusGlass(cx, cy, s, outline, inner)
        SouqItem.POMEGRANATE -> drawLotusBlossom(cx, cy, s, outline, inner)
        SouqItem.LANTERN -> drawRamadanLantern(cx, cy, s, outline, inner)
    }
}

private fun DrawScope.drawMango(cx: Float, cy: Float, s: Float, outline: Stroke, inner: Stroke) {
    rotate(-20f, Offset(cx - s * 0.06f, cy - s * 0.23f)) {
        drawOval(color = Color(0xFF7CB687), topLeft = Offset(cx - s * 0.20f, cy - s * 0.34f), size = Size(s * 0.20f, s * 0.11f))
        drawOval(color = SouqInk, topLeft = Offset(cx - s * 0.20f, cy - s * 0.34f), size = Size(s * 0.20f, s * 0.11f), style = inner)
    }
    rotate(18f, Offset(cx, cy + s * 0.04f)) {
        val mango = Path().apply {
            moveTo(cx, cy - s * 0.24f)
            cubicTo(cx + s * 0.30f, cy - s * 0.20f, cx + s * 0.30f, cy + s * 0.24f, cx - s * 0.04f, cy + s * 0.31f)
            cubicTo(cx - s * 0.28f, cy + s * 0.24f, cx - s * 0.26f, cy - s * 0.20f, cx, cy - s * 0.24f)
            close()
        }
        drawPath(mango, color = Color(0xFFF4B64E))
        // Rosy blush side
        drawOval(color = Color(0xFFEB8A73).copy(alpha = 0.72f), topLeft = Offset(cx - s * 0.02f, cy - s * 0.14f), size = Size(s * 0.22f, s * 0.26f))
        drawOval(color = Color(0xFFFFDE8F), topLeft = Offset(cx - s * 0.16f, cy - s * 0.12f), size = Size(s * 0.12f, s * 0.22f))
        drawPath(mango, color = SouqInk, style = outline)
    }
}

private fun DrawScope.drawKahkCookie(cx: Float, cy: Float, s: Float, outline: Stroke, inner: Stroke) {
    // Soft saucer beneath
    drawOval(color = Color(0xFFF4E6CF), topLeft = Offset(cx - s * 0.34f, cy + s * 0.19f), size = Size(s * 0.68f, s * 0.16f))
    drawOval(color = SouqInk, topLeft = Offset(cx - s * 0.34f, cy + s * 0.19f), size = Size(s * 0.68f, s * 0.16f), style = inner)
    // Plump golden kahk cookie dusted with powdered sugar
    drawOval(color = Color(0xFFE7BA7B), topLeft = Offset(cx - s * 0.30f, cy - s * 0.14f), size = Size(s * 0.60f, s * 0.42f))
    drawOval(color = SouqCreamLight.copy(alpha = 0.85f), topLeft = Offset(cx - s * 0.25f, cy - s * 0.11f), size = Size(s * 0.50f, s * 0.27f))
    // Cute stamped criss-cross pattern
    drawLine(color = Color(0xFFC89B62), start = Offset(cx - s * 0.14f, cy - s * 0.02f), end = Offset(cx + s * 0.14f, cy + s * 0.08f), strokeWidth = s * 0.03f, cap = StrokeCap.Round)
    drawLine(color = Color(0xFFC89B62), start = Offset(cx + s * 0.14f, cy - s * 0.02f), end = Offset(cx - s * 0.14f, cy + s * 0.08f), strokeWidth = s * 0.03f, cap = StrokeCap.Round)
    drawOval(color = SouqInk, topLeft = Offset(cx - s * 0.30f, cy - s * 0.14f), size = Size(s * 0.60f, s * 0.42f), style = outline)
    // Sugar sparkles
    drawCircle(color = SouqCreamLight, radius = s * 0.024f, center = Offset(cx - s * 0.12f, cy - s * 0.18f))
    drawCircle(color = SouqCreamLight, radius = s * 0.02f, center = Offset(cx + s * 0.14f, cy - s * 0.20f))
}

private fun DrawScope.drawHibiscusGlass(cx: Float, cy: Float, s: Float, outline: Stroke, inner: Stroke) {
    // Straw
    drawLine(color = Color(0xFFE5A45C), start = Offset(cx + s * 0.06f, cy - s * 0.06f), end = Offset(cx + s * 0.19f, cy - s * 0.36f), strokeWidth = s * 0.055f, cap = StrokeCap.Round)
    drawLine(color = SouqInk, start = Offset(cx + s * 0.06f, cy - s * 0.06f), end = Offset(cx + s * 0.19f, cy - s * 0.36f), strokeWidth = s * 0.055f, cap = StrokeCap.Round, alpha = 0.25f)
    // Rounded glass cup
    val cup = Path().apply {
        moveTo(cx - s * 0.25f, cy - s * 0.16f)
        lineTo(cx + s * 0.25f, cy - s * 0.16f)
        lineTo(cx + s * 0.19f, cy + s * 0.29f)
        quadraticTo(cx, cy + s * 0.34f, cx - s * 0.19f, cy + s * 0.29f)
        close()
    }
    drawPath(cup, color = Color(0xFFFFF0F3))
    // Deep ruby-rose hibiscus drink
    val drink = Path().apply {
        moveTo(cx - s * 0.22f, cy - s * 0.03f)
        lineTo(cx + s * 0.22f, cy - s * 0.03f)
        lineTo(cx + s * 0.17f, cy + s * 0.28f)
        quadraticTo(cx, cy + s * 0.32f, cx - s * 0.17f, cy + s * 0.28f)
        close()
    }
    drawPath(drink, color = Color(0xFFC94B69))
    drawOval(color = Color(0xFFE97E96), topLeft = Offset(cx - s * 0.20f, cy - s * 0.06f), size = Size(s * 0.40f, s * 0.07f))
    // Ice cube sparkle
    drawRoundRect(color = SouqCreamLight.copy(alpha = 0.65f), topLeft = Offset(cx - s * 0.11f, cy + s * 0.05f), size = Size(s * 0.12f, s * 0.12f), cornerRadius = CornerRadius(s * 0.03f, s * 0.03f))
    drawPath(cup, color = SouqInk, style = outline)
    // Tiny rim flower dot
    drawCircle(color = SouqRose, radius = s * 0.07f, center = Offset(cx - s * 0.21f, cy - s * 0.16f))
    drawCircle(color = SouqHoney, radius = s * 0.025f, center = Offset(cx - s * 0.21f, cy - s * 0.16f))
    drawCircle(color = SouqInk, radius = s * 0.07f, center = Offset(cx - s * 0.21f, cy - s * 0.16f), style = inner)
}

private fun DrawScope.drawLotusBlossom(cx: Float, cy: Float, s: Float, outline: Stroke, inner: Stroke) {
    // Sage pad underneath
    drawOval(color = Color(0xFF7CB694), topLeft = Offset(cx - s * 0.34f, cy + s * 0.15f), size = Size(s * 0.68f, s * 0.18f))
    drawOval(color = SouqInk, topLeft = Offset(cx - s * 0.34f, cy + s * 0.15f), size = Size(s * 0.68f, s * 0.18f), style = outline)
    // Side outer petals
    listOf(-42f, 42f).forEach { deg ->
        rotate(deg, Offset(cx, cy + s * 0.18f)) {
            drawOval(color = Color(0xFFF4A8BC), topLeft = Offset(cx - s * 0.11f, cy - s * 0.20f), size = Size(s * 0.22f, s * 0.38f))
            drawOval(color = SouqInk, topLeft = Offset(cx - s * 0.11f, cy - s * 0.20f), size = Size(s * 0.22f, s * 0.38f), style = inner)
        }
    }
    // Mid petals
    listOf(-20f, 20f).forEach { deg ->
        rotate(deg, Offset(cx, cy + s * 0.18f)) {
            drawOval(color = Color(0xFFF9C5D3), topLeft = Offset(cx - s * 0.10f, cy - s * 0.26f), size = Size(s * 0.20f, s * 0.42f))
            drawOval(color = SouqInk, topLeft = Offset(cx - s * 0.10f, cy - s * 0.26f), size = Size(s * 0.20f, s * 0.42f), style = inner)
        }
    }
    // Center petal
    drawOval(color = Color(0xFFFFE5EC), topLeft = Offset(cx - s * 0.10f, cy - s * 0.30f), size = Size(s * 0.20f, s * 0.46f))
    drawOval(color = SouqInk, topLeft = Offset(cx - s * 0.10f, cy - s * 0.30f), size = Size(s * 0.20f, s * 0.46f), style = outline)
    drawCircle(color = SouqHoney, radius = s * 0.05f, center = Offset(cx, cy + s * 0.13f))
}

private fun DrawScope.drawRamadanLantern(cx: Float, cy: Float, s: Float, outline: Stroke, inner: Stroke) {
    // Handle ring
    drawCircle(color = SouqHoney, radius = s * 0.06f, center = Offset(cx, cy - s * 0.35f))
    drawCircle(color = SouqInk, radius = s * 0.06f, center = Offset(cx, cy - s * 0.35f), style = inner)
    // Crown dome
    val top = Path().apply {
        moveTo(cx - s * 0.24f, cy - s * 0.12f)
        lineTo(cx, cy - s * 0.30f)
        lineTo(cx + s * 0.24f, cy - s * 0.12f)
        close()
    }
    drawPath(top, color = Color(0xFFE07A6B))
    drawPath(top, color = SouqInk, style = outline)
    // Center lantern glass
    val body = Path().apply {
        moveTo(cx - s * 0.22f, cy - s * 0.12f)
        lineTo(cx + s * 0.22f, cy - s * 0.12f)
        lineTo(cx + s * 0.16f, cy + s * 0.20f)
        lineTo(cx - s * 0.16f, cy + s * 0.20f)
        close()
    }
    drawPath(body, color = Color(0xFFFFF0A8))
    drawCircle(color = Color(0xFFF29A63), radius = s * 0.06f, center = Offset(cx, cy + s * 0.05f))
    drawLine(color = Color(0xFFE07A6B), start = Offset(cx, cy - s * 0.12f), end = Offset(cx, cy + s * 0.20f), strokeWidth = s * 0.03f)
    drawPath(body, color = SouqInk, style = outline)
    // Flared base
    val base = Path().apply {
        moveTo(cx - s * 0.16f, cy + s * 0.20f)
        lineTo(cx + s * 0.16f, cy + s * 0.20f)
        lineTo(cx + s * 0.24f, cy + s * 0.32f)
        lineTo(cx - s * 0.24f, cy + s * 0.32f)
        close()
    }
    drawPath(base, color = Color(0xFFE9BA5B))
    drawPath(base, color = SouqInk, style = outline)
}

// --- Damascus (Winter) soft-manga icons ---
internal fun DrawScope.drawDamascusItem(
    item: SouqItem,
    cx: Float,
    cy: Float,
    s: Float,
    outline: Stroke,
    inner: Stroke
) {
    when (item) {
        SouqItem.DATES -> drawJasmineFlower(cx, cy, s, outline, inner)
        SouqItem.SPICES -> drawBaklavaPiece(cx, cy, s, outline, inner)
        SouqItem.TEA -> drawSalepMug(cx, cy, s, outline, inner)
        SouqItem.POMEGRANATE -> drawLaurelSoap(cx, cy, s, outline, inner)
        SouqItem.LANTERN -> drawRosewaterBottle(cx, cy, s, outline, inner)
    }
}

private fun DrawScope.drawJasmineFlower(cx: Float, cy: Float, s: Float, outline: Stroke, inner: Stroke) {
    // Two sage leaves underneath
    rotate(-35f, Offset(cx - s * 0.14f, cy + s * 0.18f)) {
        drawOval(color = SouqSage, topLeft = Offset(cx - s * 0.28f, cy + s * 0.12f), size = Size(s * 0.26f, s * 0.14f))
        drawOval(color = SouqInk, topLeft = Offset(cx - s * 0.28f, cy + s * 0.12f), size = Size(s * 0.26f, s * 0.14f), style = inner)
    }
    rotate(35f, Offset(cx + s * 0.14f, cy + s * 0.18f)) {
        drawOval(color = SouqSage, topLeft = Offset(cx + s * 0.02f, cy + s * 0.12f), size = Size(s * 0.26f, s * 0.14f))
        drawOval(color = SouqInk, topLeft = Offset(cx + s * 0.02f, cy + s * 0.12f), size = Size(s * 0.26f, s * 0.14f), style = inner)
    }
    // 5 creamy white Damascene jasmine petals
    for (i in 0 until 5) {
        rotate(degrees = i * 72f, pivot = Offset(cx, cy)) {
            drawOval(color = SouqCreamLight, topLeft = Offset(cx - s * 0.095f, cy - s * 0.30f), size = Size(s * 0.19f, s * 0.28f))
            drawOval(color = SouqInk, topLeft = Offset(cx - s * 0.095f, cy - s * 0.30f), size = Size(s * 0.19f, s * 0.28f), style = outline)
        }
    }
    drawCircle(color = Color(0xFFF3C665), radius = s * 0.09f, center = Offset(cx, cy))
    drawCircle(color = SouqInk, radius = s * 0.09f, center = Offset(cx, cy), style = inner)
}

private fun DrawScope.drawBaklavaPiece(cx: Float, cy: Float, s: Float, outline: Stroke, inner: Stroke) {
    // Layered honeyed pastry side
    val side = Path().apply {
        moveTo(cx - s * 0.33f, cy + s * 0.04f)
        lineTo(cx, cy + s * 0.23f)
        lineTo(cx + s * 0.33f, cy + s * 0.04f)
        lineTo(cx + s * 0.33f, cy + s * 0.20f)
        lineTo(cx, cy + s * 0.35f)
        lineTo(cx - s * 0.33f, cy + s * 0.20f)
        close()
    }
    drawPath(side, color = Color(0xFFC88D48))
    // Green pistachio middle band
    drawLine(color = Color(0xFF83B87A), start = Offset(cx - s * 0.28f, cy + s * 0.13f), end = Offset(cx, cy + s * 0.28f), strokeWidth = s * 0.055f, cap = StrokeCap.Round)
    drawLine(color = Color(0xFF83B87A), start = Offset(cx, cy + s * 0.28f), end = Offset(cx + s * 0.28f, cy + s * 0.13f), strokeWidth = s * 0.055f, cap = StrokeCap.Round)
    drawPath(side, color = SouqInk, style = outline)
    // Top golden diamond pastry face
    val top = Path().apply {
        moveTo(cx, cy - s * 0.22f)
        lineTo(cx + s * 0.33f, cy + s * 0.04f)
        lineTo(cx, cy + s * 0.23f)
        lineTo(cx - s * 0.33f, cy + s * 0.04f)
        close()
    }
    drawPath(top, color = Color(0xFFF2C879))
    drawPath(top, color = SouqInk, style = outline)
    // Cute pistachio sprinkle mound on top
    drawOval(color = Color(0xFF88BD7E), topLeft = Offset(cx - s * 0.12f, cy - s * 0.05f), size = Size(s * 0.24f, s * 0.12f))
    drawOval(color = SouqInk, topLeft = Offset(cx - s * 0.12f, cy - s * 0.05f), size = Size(s * 0.24f, s * 0.12f), style = inner)
}

private fun DrawScope.drawSalepMug(cx: Float, cy: Float, s: Float, outline: Stroke, inner: Stroke) {
    // Steam wisps
    val steam = Stroke(width = s * 0.03f, cap = StrokeCap.Round)
    drawPath(Path().apply {
        moveTo(cx - s * 0.08f, cy - s * 0.19f)
        quadraticTo(cx - s * 0.14f, cy - s * 0.27f, cx - s * 0.06f, cy - s * 0.36f)
    }, color = SouqInk.copy(alpha = 0.32f), style = steam)
    drawPath(Path().apply {
        moveTo(cx + s * 0.08f, cy - s * 0.19f)
        quadraticTo(cx + s * 0.14f, cy - s * 0.27f, cx + s * 0.06f, cy - s * 0.36f)
    }, color = SouqInk.copy(alpha = 0.32f), style = steam)

    // Mug handle on right
    drawArc(
        color = SouqInk,
        startAngle = -80f,
        sweepAngle = 160f,
        useCenter = false,
        topLeft = Offset(cx + s * 0.14f, cy - s * 0.04f),
        size = Size(s * 0.20f, s * 0.22f),
        style = Stroke(width = outline.width * 1.4f, cap = StrokeCap.Round)
    )
    drawArc(
        color = Color(0xFF9EB4D1),
        startAngle = -80f,
        sweepAngle = 160f,
        useCenter = false,
        topLeft = Offset(cx + s * 0.14f, cy - s * 0.04f),
        size = Size(s * 0.20f, s * 0.22f),
        style = Stroke(width = outline.width * 0.7f, cap = StrokeCap.Round)
    )
    // Cozy winter mug body
    drawRoundRect(
        color = Color(0xFF9EB4D1),
        topLeft = Offset(cx - s * 0.25f, cy - s * 0.11f),
        size = Size(s * 0.46f, s * 0.42f),
        cornerRadius = CornerRadius(s * 0.12f, s * 0.12f)
    )
    // Creamy salep foam top
    drawOval(color = SouqCreamLight, topLeft = Offset(cx - s * 0.25f, cy - s * 0.16f), size = Size(s * 0.46f, s * 0.14f))
    // Cinnamon sprinkle dashes
    drawCircle(color = Color(0xFFA86B49), radius = s * 0.02f, center = Offset(cx - s * 0.08f, cy - s * 0.09f))
    drawCircle(color = Color(0xFFA86B49), radius = s * 0.018f, center = Offset(cx + s * 0.05f, cy - s * 0.08f))
    drawRoundRect(
        color = SouqInk,
        topLeft = Offset(cx - s * 0.25f, cy - s * 0.11f),
        size = Size(s * 0.46f, s * 0.42f),
        cornerRadius = CornerRadius(s * 0.12f, s * 0.12f),
        style = outline
    )
    drawOval(color = SouqInk, topLeft = Offset(cx - s * 0.25f, cy - s * 0.16f), size = Size(s * 0.46f, s * 0.14f), style = inner)
}

private fun DrawScope.drawLaurelSoap(cx: Float, cy: Float, s: Float, outline: Stroke, inner: Stroke) {
    // Soft sage-olive rounded artisan soap bar
    drawRoundRect(
        color = Color(0xFF93B387),
        topLeft = Offset(cx - s * 0.30f, cy - s * 0.18f),
        size = Size(s * 0.60f, s * 0.44f),
        cornerRadius = CornerRadius(s * 0.14f, s * 0.14f)
    )
    drawRoundRect(
        color = Color(0xFFB3CCA6),
        topLeft = Offset(cx - s * 0.24f, cy - s * 0.13f),
        size = Size(s * 0.48f, s * 0.16f),
        cornerRadius = CornerRadius(s * 0.09f, s * 0.09f)
    )
    // Cute twine band around soap
    drawLine(color = Color(0xFFF3E4C6), start = Offset(cx, cy - s * 0.18f), end = Offset(cx, cy + s * 0.26f), strokeWidth = s * 0.06f)
    drawLine(color = SouqInk.copy(alpha = 0.55f), start = Offset(cx, cy - s * 0.18f), end = Offset(cx, cy + s * 0.26f), strokeWidth = s * 0.015f)
    // Tiny stamped leaf medallion
    drawCircle(color = Color(0xFFD9B26B), radius = s * 0.08f, center = Offset(cx, cy + s * 0.04f))
    drawCircle(color = SouqInk, radius = s * 0.08f, center = Offset(cx, cy + s * 0.04f), style = inner)
    drawRoundRect(
        color = SouqInk,
        topLeft = Offset(cx - s * 0.30f, cy - s * 0.18f),
        size = Size(s * 0.60f, s * 0.44f),
        cornerRadius = CornerRadius(s * 0.14f, s * 0.14f),
        style = outline
    )
    // Cute tiny soap bubbles floating nearby
    drawCircle(color = Color(0xFFEAF6FF), radius = s * 0.055f, center = Offset(cx + s * 0.24f, cy - s * 0.24f))
    drawCircle(color = SouqInk.copy(alpha = 0.5f), radius = s * 0.055f, center = Offset(cx + s * 0.24f, cy - s * 0.24f), style = inner)
}

private fun DrawScope.drawRosewaterBottle(cx: Float, cy: Float, s: Float, outline: Stroke, inner: Stroke) {
    // Crystal heart-like stopper
    drawCircle(color = Color(0xFFE5EDF7), radius = s * 0.07f, center = Offset(cx, cy - s * 0.34f))
    drawCircle(color = SouqInk, radius = s * 0.07f, center = Offset(cx, cy - s * 0.34f), style = outline)
    // Neck
    drawRoundRect(
        color = Color(0xFFE9BA5B),
        topLeft = Offset(cx - s * 0.08f, cy - s * 0.27f),
        size = Size(s * 0.16f, s * 0.10f),
        cornerRadius = CornerRadius(s * 0.03f, s * 0.03f)
    )
    drawRoundRect(
        color = SouqInk,
        topLeft = Offset(cx - s * 0.08f, cy - s * 0.27f),
        size = Size(s * 0.16f, s * 0.10f),
        cornerRadius = CornerRadius(s * 0.03f, s * 0.03f),
        style = inner
    )
    // Plump soft blush rosewater glass flacon
    drawCircle(color = Color(0xFFEDA6B8), radius = s * 0.25f, center = Offset(cx, cy + s * 0.07f))
    drawOval(color = Color(0xFFF8CFD9), topLeft = Offset(cx - s * 0.17f, cy - s * 0.10f), size = Size(s * 0.15f, s * 0.22f))
    drawCircle(color = SouqCreamLight.copy(alpha = 0.85f), radius = s * 0.035f, center = Offset(cx - s * 0.11f, cy - s * 0.02f))
    drawCircle(color = SouqInk, radius = s * 0.25f, center = Offset(cx, cy + s * 0.07f), style = outline)
}
