package com.northfield.kilnmark.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.northfield.kilnmark.R
import com.northfield.kilnmark.domain.AtlasMode
import com.northfield.kilnmark.domain.DecodedAssayResult
import com.northfield.kilnmark.domain.DecodedDiamondResult
import com.northfield.kilnmark.domain.DiamondPeriod
import com.northfield.kilnmark.domain.ShieldStyle
import com.northfield.kilnmark.ui.theme.PlayfairDisplayFamily
import com.northfield.kilnmark.ui.theme.PlusJakartaSansFamily

@Composable
fun RegistryDiamondAndAssayCanvas(
    mode: AtlasMode,
    decodedAssay: DecodedAssayResult,
    decodedDiamond: DecodedDiamondResult,
    onScrubDeltaYears: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()
    val scheme = MaterialTheme.colorScheme

    val shieldFactor by animateFloatAsState(
        targetValue = when (decodedAssay.cycle.shieldStyle) {
            ShieldStyle.POINTED_SHIELD -> 0.0f
            ShieldStyle.CLIPPED_RECTANGLE -> 0.25f
            ShieldStyle.CUSPED_OCTAGON -> 0.5f
            ShieldStyle.OVAL_CARTOUCHE -> 0.75f
            ShieldStyle.ESCUTCHEON_NOTCHED -> 1.0f
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "shieldMorph",
    )

    val periodProgress by animateFloatAsState(
        targetValue = if (decodedDiamond.period == DiamondPeriod.PERIOD_1_1842_1867) 0f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "diamondPeriodMorph",
    )

    val a11yDescription = if (mode == AtlasMode.SILVER_ASSAY) {
        stringResource(
            R.string.cd_canvas_assay,
            decodedAssay.office.name,
            decodedAssay.dateLetter,
            decodedAssay.year,
        )
    } else {
        stringResource(
            R.string.cd_canvas_diamond,
            decodedDiamond.year,
            decodedDiamond.monthName,
            decodedDiamond.dayOfMonth,
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(196.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(scheme.surfaceContainerLow)
            .border(1.dp, scheme.outlineVariant, RoundedCornerShape(18.dp))
            .testTag("canvas_hallmark_scrubber")
            .semantics { contentDescription = a11yDescription }
            .pointerInput(mode) {
                var accum = 0f
                detectHorizontalDragGestures(
                    onDragEnd = { accum = 0f },
                    onHorizontalDrag = { _, dragAmount ->
                        accum += dragAmount
                        val stepPx = 28f
                        if (kotlin.math.abs(accum) >= stepPx) {
                            val deltaYears = (accum / stepPx).toInt()
                            accum -= deltaYears * stepPx
                            onScrubDeltaYears(deltaYears)
                        }
                    },
                )
            }
            .padding(12.dp),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawGridBackdrop(scheme.outlineVariant.copy(alpha = 0.25f))
            if (mode == AtlasMode.SILVER_ASSAY) {
                drawSilverAssayRow(
                    decoded = decodedAssay,
                    shieldFactor = shieldFactor,
                    primary = scheme.primary,
                    secondary = scheme.secondary,
                    onSurface = scheme.onSurface,
                    surfaceHigh = scheme.surfaceContainerHigh,
                    textMeasurer = textMeasurer,
                )
            } else {
                drawBritishRegistryDiamond(
                    decoded = decodedDiamond,
                    periodProgress = periodProgress,
                    primary = scheme.primary,
                    secondary = scheme.secondary,
                    onSurface = scheme.onSurface,
                    surfaceHigh = scheme.surfaceContainerHigh,
                    textMeasurer = textMeasurer,
                )
            }
        }
    }
}

private fun DrawScope.drawGridBackdrop(lineColor: Color) {
    val step = 22.dp.toPx()
    var x = 0f
    while (x <= size.width) {
        drawLine(lineColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 0.7f)
        x += step
    }
    var y = 0f
    while (y <= size.height) {
        drawLine(lineColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 0.7f)
        y += step
    }
}

private fun DrawScope.drawSilverAssayRow(
    decoded: DecodedAssayResult,
    shieldFactor: Float,
    primary: Color,
    secondary: Color,
    onSurface: Color,
    surfaceHigh: Color,
    textMeasurer: TextMeasurer,
) {
    val punchWidth = size.width * 0.25f
    val punchHeight = size.height * 0.62f
    val topY = (size.height - punchHeight) / 2f
    val gap = (size.width - (punchWidth * 3f)) / 4f

    // 1. Town Mark Punch
    val townLeft = gap
    drawCartouche(
        left = townLeft,
        top = topY,
        w = punchWidth,
        h = punchHeight,
        morph = 0.25f,
        fill = surfaceHigh,
        stroke = primary,
    )
    drawTownMarkEmblem(
        officeId = decoded.office.id,
        center = Offset(townLeft + punchWidth / 2f, topY + punchHeight * 0.48f),
        radius = punchWidth * 0.26f,
        ink = primary,
    )
    drawCenteredLabel(
        textMeasurer = textMeasurer,
        text = decoded.office.name.uppercase(),
        centerX = townLeft + punchWidth / 2f,
        y = topY + punchHeight + 6.dp.toPx(),
        color = onSurface.copy(alpha = 0.72f),
        fontSizeSp = 9.5f,
        serif = false,
    )

    // 2. Purity Standard Punch
    val purityLeft = gap * 2f + punchWidth
    drawCartouche(
        left = purityLeft,
        top = topY,
        w = punchWidth,
        h = punchHeight,
        morph = 0.75f,
        fill = surfaceHigh,
        stroke = onSurface.copy(alpha = 0.65f),
    )
    drawCenteredLabel(
        textMeasurer = textMeasurer,
        text = decoded.purity.fineness,
        centerX = purityLeft + punchWidth / 2f,
        y = topY + punchHeight * 0.37f,
        color = onSurface,
        fontSizeSp = 18f,
        serif = true,
    )
    drawCenteredLabel(
        textMeasurer = textMeasurer,
        text = "STANDARD",
        centerX = purityLeft + punchWidth / 2f,
        y = topY + punchHeight + 6.dp.toPx(),
        color = onSurface.copy(alpha = 0.72f),
        fontSizeSp = 9.5f,
        serif = false,
    )

    // 3. Morphing Date-Letter Shield Punch
    val dateLeft = gap * 3f + punchWidth * 2f
    drawCartouche(
        left = dateLeft,
        top = topY,
        w = punchWidth,
        h = punchHeight,
        morph = shieldFactor,
        fill = secondary.copy(alpha = 0.16f),
        stroke = secondary,
    )
    drawCenteredLabel(
        textMeasurer = textMeasurer,
        text = decoded.dateLetter,
        centerX = dateLeft + punchWidth / 2f,
        y = topY + punchHeight * 0.27f,
        color = onSurface,
        fontSizeSp = 30f,
        serif = true,
    )
    drawCenteredLabel(
        textMeasurer = textMeasurer,
        text = "${decoded.year}",
        centerX = dateLeft + punchWidth / 2f,
        y = topY + punchHeight + 6.dp.toPx(),
        color = secondary,
        fontSizeSp = 11f,
        serif = false,
    )
}

private fun DrawScope.drawCartouche(
    left: Float,
    top: Float,
    w: Float,
    h: Float,
    morph: Float,
    fill: Color,
    stroke: Color,
) {
    val bevel = (0.14f + 0.12f * kotlin.math.sin(morph * Math.PI).toFloat()) * minOf(w, h)
    val pointDrop = (1f - morph) * (h * 0.14f)
    val path = Path().apply {
        moveTo(left + bevel, top)
        lineTo(left + w - bevel, top)
        lineTo(left + w, top + bevel)
        lineTo(left + w, top + h - bevel - pointDrop * 0.5f)
        lineTo(left + w / 2f, top + h)
        lineTo(left, top + h - bevel - pointDrop * 0.5f)
        lineTo(left, top + bevel)
        close()
    }
    drawPath(path = path, color = fill)
    drawPath(path = path, color = stroke, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
}

private fun DrawScope.drawTownMarkEmblem(
    officeId: String,
    center: Offset,
    radius: Float,
    ink: Color,
) {
    when (officeId) {
        "birmingham" -> {
            // Anchor
            drawLine(ink, Offset(center.x, center.y - radius), Offset(center.x, center.y + radius), 2.5f)
            drawLine(
                ink,
                Offset(center.x - radius * 0.5f, center.y - radius * 0.4f),
                Offset(center.x + radius * 0.5f, center.y - radius * 0.4f),
                2f,
            )
            drawArc(
                color = ink,
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(center.x - radius * 0.8f, center.y - radius * 0.1f),
                size = Size(radius * 1.6f, radius * 1.1f),
                style = Stroke(width = 2.4f),
            )
        }
        "edinburgh" -> {
            // Three-turreted castle
            val base = center.y + radius * 0.6f
            drawRect(
                ink,
                Offset(center.x - radius * 0.8f, center.y - radius * 0.1f),
                Size(radius * 1.6f, radius * 0.7f),
                style = Stroke(2f),
            )
            drawRect(
                ink,
                Offset(center.x - radius * 0.75f, center.y - radius * 0.65f),
                Size(radius * 0.35f, radius * 0.55f),
            )
            drawRect(
                ink,
                Offset(center.x - radius * 0.17f, center.y - radius * 0.8f),
                Size(radius * 0.35f, radius * 0.7f),
            )
            drawRect(
                ink,
                Offset(center.x + radius * 0.4f, center.y - radius * 0.65f),
                Size(radius * 0.35f, radius * 0.55f),
            )
            drawLine(ink, Offset(center.x - radius * 0.9f, base), Offset(center.x + radius * 0.9f, base), 2f)
        }
        "sheffield" -> {
            // Crown / York Rose
            val p = Path().apply {
                moveTo(center.x - radius * 0.8f, center.y + radius * 0.5f)
                lineTo(center.x - radius * 0.9f, center.y - radius * 0.4f)
                lineTo(center.x - radius * 0.35f, center.y + radius * 0.05f)
                lineTo(center.x, center.y - radius * 0.75f)
                lineTo(center.x + radius * 0.35f, center.y + radius * 0.05f)
                lineTo(center.x + radius * 0.9f, center.y - radius * 0.4f)
                lineTo(center.x + radius * 0.8f, center.y + radius * 0.5f)
                close()
            }
            drawPath(p, color = ink, style = Stroke(2.2f))
        }
        else -> {
            // Heraldic shield & Leopard/Harp crest
            drawCircle(ink, radius * 0.75f, center, style = Stroke(2.2f))
            drawCircle(ink, radius * 0.25f, Offset(center.x - radius * 0.25f, center.y - radius * 0.15f))
            drawCircle(ink, radius * 0.25f, Offset(center.x + radius * 0.25f, center.y - radius * 0.15f))
            drawLine(
                ink,
                Offset(center.x - radius * 0.25f, center.y + radius * 0.3f),
                Offset(center.x + radius * 0.25f, center.y + radius * 0.3f),
                2.2f,
            )
        }
    }
}

private fun DrawScope.drawBritishRegistryDiamond(
    decoded: DecodedDiamondResult,
    periodProgress: Float,
    primary: Color,
    secondary: Color,
    onSurface: Color,
    surfaceHigh: Color,
    textMeasurer: TextMeasurer,
) {
    val cx = size.width * 0.38f
    val cy = size.height * 0.53f
    val halfW = minOf(size.width * 0.26f, size.height * 0.55f)
    val halfH = size.height * 0.41f

    // Top circular Class Crest
    val crestCenter = Offset(cx, cy - halfH - 6.dp.toPx())
    drawCircle(color = primary, radius = 14.dp.toPx(), center = crestCenter)
    drawCenteredLabel(
        textMeasurer = textMeasurer,
        text = decoded.diamondClass.roman,
        centerX = crestCenter.x,
        y = crestCenter.y - 8.dp.toPx(),
        color = Color.White,
        fontSizeSp = 11f,
        serif = true,
    )

    // Outer Diamond
    val diamond = Path().apply {
        moveTo(cx, cy - halfH)
        lineTo(cx + halfW, cy)
        lineTo(cx, cy + halfH)
        lineTo(cx - halfW, cy)
        close()
    }
    drawPath(diamond, color = surfaceHigh)
    drawPath(diamond, color = primary, style = Stroke(width = 2.4.dp.toPx()))

    // Inner cross dividers
    drawLine(
        primary.copy(alpha = 0.7f),
        Offset(cx - halfW * 0.5f, cy - halfH * 0.5f),
        Offset(cx + halfW * 0.5f, cy + halfH * 0.5f),
        1.4f,
    )
    drawLine(
        primary.copy(alpha = 0.7f),
        Offset(cx + halfW * 0.5f, cy - halfH * 0.5f),
        Offset(cx - halfW * 0.5f, cy + halfH * 0.5f),
        1.4f,
    )

    // Quadrant Labels (Period 1 vs Period 2)
    val isP1 = decoded.period == DiamondPeriod.PERIOD_1_1842_1867
    val topVal = if (isP1) decoded.yearCode else decoded.dayOfMonth.toString()
    val rightVal = if (isP1) decoded.dayOfMonth.toString() else decoded.yearCode
    val bottomVal = if (isP1) decoded.parcelNumber.toString() else decoded.monthCode
    val leftVal = if (isP1) decoded.monthCode else decoded.parcelNumber.toString()

    // Highlight Year Quadrant
    val yearCenter = if (isP1) {
        Offset(cx, cy - halfH * 0.56f)
    } else {
        Offset(cx + halfW * 0.52f, cy)
    }
    drawCircle(
        color = secondary.copy(alpha = 0.25f),
        radius = 15.dp.toPx(),
        center = yearCenter,
    )

    drawCenteredLabel(textMeasurer, topVal, cx, cy - halfH * 0.68f, if (isP1) secondary else onSurface, 13f, true)
    drawCenteredLabel(
        textMeasurer,
        rightVal,
        cx + halfW * 0.52f,
        cy - 9.dp.toPx(),
        if (!isP1) secondary else onSurface,
        13f,
        true,
    )
    drawCenteredLabel(textMeasurer, bottomVal, cx, cy + halfH * 0.34f, onSurface, 13f, true)
    drawCenteredLabel(textMeasurer, leftVal, cx - halfW * 0.52f, cy - 9.dp.toPx(), onSurface, 13f, true)

    // Right Legend Column on Canvas
    val legendX = size.width * 0.80f
    drawRoundRect(
        color = secondary.copy(alpha = 0.14f + 0.08f * periodProgress),
        topLeft = Offset(size.width * 0.64f, 18.dp.toPx()),
        size = Size(size.width * 0.33f, size.height - 36.dp.toPx()),
        cornerRadius = CornerRadius(12.dp.toPx()),
    )
    drawCenteredLabel(textMeasurer, "CLASS ${decoded.diamondClass.roman}", legendX, 28.dp.toPx(), primary, 11f, false)
    drawCenteredLabel(textMeasurer, "${decoded.year}", legendX, 54.dp.toPx(), onSurface, 22f, true)
    drawCenteredLabel(
        textMeasurer,
        "${decoded.monthName.take(3)} ${decoded.dayOfMonth}",
        legendX,
        90.dp.toPx(),
        secondary,
        12f,
        false,
    )
    drawCenteredLabel(
        textMeasurer,
        if (isP1) "P1 · YEAR TOP" else "P2 · YEAR RIGHT",
        legendX,
        118.dp.toPx(),
        onSurface.copy(alpha = 0.72f),
        9.5f,
        false,
    )
}

private fun DrawScope.drawCenteredLabel(
    textMeasurer: TextMeasurer,
    text: String,
    centerX: Float,
    y: Float,
    color: Color,
    fontSizeSp: Float,
    serif: Boolean,
) {
    val result = textMeasurer.measure(
        text = text,
        style = TextStyle(
            color = color,
            fontSize = fontSizeSp.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = if (serif) PlayfairDisplayFamily else PlusJakartaSansFamily,
        ),
    )
    drawText(
        textLayoutResult = result,
        topLeft = Offset(centerX - (result.size.width / 2f), y),
    )
}
