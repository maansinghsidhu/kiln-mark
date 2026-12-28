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

private data class CanvasPalette(
    val primary: Color,
    val onPrimary: Color,
    val secondary: Color,
    val onSurface: Color,
    val surfaceHigh: Color,
)

private data class CartoucheBox(
    val left: Float,
    val top: Float,
    val width: Float,
    val height: Float,
    val morph: Float,
)

private data class DiamondBounds(
    val cx: Float,
    val cy: Float,
    val halfW: Float,
    val halfH: Float,
)

private data class CanvasLabelSpec(
    val text: String,
    val centerX: Float,
    val y: Float,
    val color: Color,
    val fontSizeSp: Float,
    val serif: Boolean,
)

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
    val palette = CanvasPalette(
        primary = scheme.primary,
        onPrimary = scheme.onPrimary,
        secondary = scheme.secondary,
        onSurface = scheme.onSurface,
        surfaceHigh = scheme.surfaceContainerHigh,
    )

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

    val a11yDescription = canvasA11yDescription(mode, decodedAssay, decodedDiamond)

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
                drawSilverAssayRow(decodedAssay, shieldFactor, palette, textMeasurer)
            } else {
                drawBritishRegistryDiamond(decodedDiamond, periodProgress, palette, textMeasurer)
            }
        }
    }
}

@Composable
private fun canvasA11yDescription(
    mode: AtlasMode,
    decodedAssay: DecodedAssayResult,
    decodedDiamond: DecodedDiamondResult,
): String {
    return if (mode == AtlasMode.SILVER_ASSAY) {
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
    palette: CanvasPalette,
    textMeasurer: TextMeasurer,
) {
    val punchWidth = size.width * 0.25f
    val punchHeight = size.height * 0.62f
    val topY = (size.height - punchHeight) / 2f
    val gap = (size.width - (punchWidth * 3f)) / 4f

    drawTownPunch(decoded, CartoucheBox(gap, topY, punchWidth, punchHeight, 0.25f), palette, textMeasurer)
    drawPurityPunch(
        decoded = decoded,
        box = CartoucheBox(gap * 2f + punchWidth, topY, punchWidth, punchHeight, 0.75f),
        palette = palette,
        textMeasurer = textMeasurer,
    )
    drawDatePunch(
        decoded = decoded,
        box = CartoucheBox(gap * 3f + punchWidth * 2f, topY, punchWidth, punchHeight, shieldFactor),
        palette = palette,
        textMeasurer = textMeasurer,
    )
}

private fun DrawScope.drawTownPunch(
    decoded: DecodedAssayResult,
    box: CartoucheBox,
    palette: CanvasPalette,
    textMeasurer: TextMeasurer,
) {
    drawCartouche(box, palette.surfaceHigh, palette.primary)
    drawTownMarkEmblem(
        officeId = decoded.office.id,
        center = Offset(box.left + box.width / 2f, box.top + box.height * 0.48f),
        radius = box.width * 0.26f,
        ink = palette.primary,
    )
    drawCenteredLabel(
        textMeasurer,
        CanvasLabelSpec(
            text = decoded.office.name.uppercase(),
            centerX = box.left + box.width / 2f,
            y = box.top + box.height + 6.dp.toPx(),
            color = palette.onSurface.copy(alpha = 0.72f),
            fontSizeSp = 9.5f,
            serif = false,
        ),
    )
}

private fun DrawScope.drawPurityPunch(
    decoded: DecodedAssayResult,
    box: CartoucheBox,
    palette: CanvasPalette,
    textMeasurer: TextMeasurer,
) {
    drawCartouche(
        box,
        palette.surfaceHigh,
        palette.onSurface.copy(alpha = 0.65f),
    )
    drawCenteredLabel(
        textMeasurer,
        CanvasLabelSpec(
            decoded.purity.fineness,
            box.left + box.width / 2f,
            box.top + box.height * 0.37f,
            palette.onSurface,
            18f,
            true,
        ),
    )
    drawCenteredLabel(
        textMeasurer,
        CanvasLabelSpec(
            "STANDARD",
            box.left + box.width / 2f,
            box.top + box.height + 6.dp.toPx(),
            palette.onSurface.copy(alpha = 0.72f),
            9.5f,
            false,
        ),
    )
}

private fun DrawScope.drawDatePunch(
    decoded: DecodedAssayResult,
    box: CartoucheBox,
    palette: CanvasPalette,
    textMeasurer: TextMeasurer,
) {
    drawCartouche(box, palette.secondary.copy(alpha = 0.16f), palette.secondary)
    drawCenteredLabel(
        textMeasurer,
        CanvasLabelSpec(
            decoded.dateLetter,
            box.left + box.width / 2f,
            box.top + box.height * 0.27f,
            palette.onSurface,
            30f,
            true,
        ),
    )
    drawCenteredLabel(
        textMeasurer,
        CanvasLabelSpec(
            "${decoded.year}",
            box.left + box.width / 2f,
            box.top + box.height + 6.dp.toPx(),
            palette.secondary,
            11f,
            false,
        ),
    )
}

private fun DrawScope.drawCartouche(
    box: CartoucheBox,
    fill: Color,
    stroke: Color,
) {
    val bevel = (0.14f + 0.12f * kotlin.math.sin(box.morph * Math.PI).toFloat()) * minOf(box.width, box.height)
    val pointDrop = (1f - box.morph) * (box.height * 0.14f)
    val path = Path().apply {
        moveTo(box.left + bevel, box.top)
        lineTo(box.left + box.width - bevel, box.top)
        lineTo(box.left + box.width, box.top + bevel)
        lineTo(box.left + box.width, box.top + box.height - bevel - pointDrop * 0.5f)
        lineTo(box.left + box.width / 2f, box.top + box.height)
        lineTo(box.left, box.top + box.height - bevel - pointDrop * 0.5f)
        lineTo(box.left, box.top + bevel)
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
        "birmingham" -> drawAnchorEmblem(center, radius, ink)
        "edinburgh" -> drawCastleEmblem(center, radius, ink)
        "sheffield" -> drawCrownEmblem(center, radius, ink)
        else -> {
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

private fun DrawScope.drawAnchorEmblem(center: Offset, radius: Float, ink: Color) {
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

private fun DrawScope.drawCastleEmblem(center: Offset, radius: Float, ink: Color) {
    val base = center.y + radius * 0.6f
    drawRect(
        ink,
        Offset(center.x - radius * 0.8f, center.y - radius * 0.1f),
        Size(radius * 1.6f, radius * 0.7f),
        style = Stroke(2f),
    )
    drawRect(ink, Offset(center.x - radius * 0.75f, center.y - radius * 0.65f), Size(radius * 0.35f, radius * 0.55f))
    drawRect(ink, Offset(center.x - radius * 0.17f, center.y - radius * 0.8f), Size(radius * 0.35f, radius * 0.7f))
    drawRect(ink, Offset(center.x + radius * 0.4f, center.y - radius * 0.65f), Size(radius * 0.35f, radius * 0.55f))
    drawLine(ink, Offset(center.x - radius * 0.9f, base), Offset(center.x + radius * 0.9f, base), 2f)
}

private fun DrawScope.drawCrownEmblem(center: Offset, radius: Float, ink: Color) {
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

private fun DrawScope.drawBritishRegistryDiamond(
    decoded: DecodedDiamondResult,
    periodProgress: Float,
    palette: CanvasPalette,
    textMeasurer: TextMeasurer,
) {
    val bounds = DiamondBounds(
        cx = size.width * 0.38f,
        cy = size.height * 0.53f,
        halfW = minOf(size.width * 0.26f, size.height * 0.55f),
        halfH = size.height * 0.41f,
    )

    drawDiamondShapeAndCrest(bounds, decoded, palette, textMeasurer)
    drawDiamondQuadrants(bounds, decoded, palette, textMeasurer)
    drawDiamondLegendPanel(decoded, periodProgress, palette, textMeasurer)
}

private fun DrawScope.drawDiamondShapeAndCrest(
    bounds: DiamondBounds,
    decoded: DecodedDiamondResult,
    palette: CanvasPalette,
    textMeasurer: TextMeasurer,
) {
    val crestCenter = Offset(bounds.cx, bounds.cy - bounds.halfH - 6.dp.toPx())
    drawCircle(color = palette.primary, radius = 14.dp.toPx(), center = crestCenter)
    drawCenteredLabel(
        textMeasurer,
        CanvasLabelSpec(
            decoded.diamondClass.roman,
            crestCenter.x,
            crestCenter.y - 8.dp.toPx(),
            palette.onPrimary,
            11f,
            true,
        ),
    )
    val diamond = Path().apply {
        moveTo(bounds.cx, bounds.cy - bounds.halfH)
        lineTo(bounds.cx + bounds.halfW, bounds.cy)
        lineTo(bounds.cx, bounds.cy + bounds.halfH)
        lineTo(bounds.cx - bounds.halfW, bounds.cy)
        close()
    }
    drawPath(diamond, color = palette.surfaceHigh)
    drawPath(diamond, color = palette.primary, style = Stroke(width = 2.4.dp.toPx()))
    drawLine(
        palette.primary.copy(alpha = 0.7f),
        Offset(bounds.cx - bounds.halfW * 0.5f, bounds.cy - bounds.halfH * 0.5f),
        Offset(bounds.cx + bounds.halfW * 0.5f, bounds.cy + bounds.halfH * 0.5f),
        1.4f,
    )
    drawLine(
        palette.primary.copy(alpha = 0.7f),
        Offset(bounds.cx + bounds.halfW * 0.5f, bounds.cy - bounds.halfH * 0.5f),
        Offset(bounds.cx - bounds.halfW * 0.5f, bounds.cy + bounds.halfH * 0.5f),
        1.4f,
    )
}

private fun DrawScope.drawDiamondQuadrants(
    bounds: DiamondBounds,
    decoded: DecodedDiamondResult,
    palette: CanvasPalette,
    textMeasurer: TextMeasurer,
) {
    val isP1 = decoded.period == DiamondPeriod.PERIOD_1_1842_1867
    val topVal = if (isP1) decoded.yearCode else decoded.dayOfMonth.toString()
    val rightVal = if (isP1) decoded.dayOfMonth.toString() else decoded.yearCode
    val bottomVal = if (isP1) decoded.parcelNumber.toString() else decoded.monthCode
    val leftVal = if (isP1) decoded.monthCode else decoded.parcelNumber.toString()

    val yearCenter = if (isP1) {
        Offset(bounds.cx, bounds.cy - bounds.halfH * 0.56f)
    } else {
        Offset(bounds.cx + bounds.halfW * 0.52f, bounds.cy)
    }
    drawCircle(color = palette.secondary.copy(alpha = 0.25f), radius = 15.dp.toPx(), center = yearCenter)

    val topColor = if (isP1) palette.secondary else palette.onSurface
    val rightColor = if (!isP1) palette.secondary else palette.onSurface
    drawCenteredLabel(
        textMeasurer,
        CanvasLabelSpec(topVal, bounds.cx, bounds.cy - bounds.halfH * 0.68f, topColor, 13f, true),
    )
    drawCenteredLabel(
        textMeasurer,
        CanvasLabelSpec(rightVal, bounds.cx + bounds.halfW * 0.52f, bounds.cy - 9.dp.toPx(), rightColor, 13f, true),
    )
    drawCenteredLabel(
        textMeasurer,
        CanvasLabelSpec(bottomVal, bounds.cx, bounds.cy + bounds.halfH * 0.34f, palette.onSurface, 13f, true),
    )
    drawCenteredLabel(
        textMeasurer,
        CanvasLabelSpec(
            leftVal,
            bounds.cx - bounds.halfW * 0.52f,
            bounds.cy - 9.dp.toPx(),
            palette.onSurface,
            13f,
            true,
        ),
    )
}

private fun DrawScope.drawDiamondLegendPanel(
    decoded: DecodedDiamondResult,
    periodProgress: Float,
    palette: CanvasPalette,
    textMeasurer: TextMeasurer,
) {
    val isP1 = decoded.period == DiamondPeriod.PERIOD_1_1842_1867
    val legendX = size.width * 0.80f
    drawRoundRect(
        color = palette.secondary.copy(alpha = 0.14f + 0.08f * periodProgress),
        topLeft = Offset(size.width * 0.64f, 18.dp.toPx()),
        size = Size(size.width * 0.33f, size.height - 36.dp.toPx()),
        cornerRadius = CornerRadius(12.dp.toPx()),
    )
    drawCenteredLabel(
        textMeasurer,
        CanvasLabelSpec("CLASS ${decoded.diamondClass.roman}", legendX, 28.dp.toPx(), palette.primary, 11f, false),
    )
    drawCenteredLabel(
        textMeasurer,
        CanvasLabelSpec("${decoded.year}", legendX, 54.dp.toPx(), palette.onSurface, 22f, true),
    )
    drawCenteredLabel(
        textMeasurer,
        CanvasLabelSpec(
            "${decoded.monthName.take(3)} ${decoded.dayOfMonth}",
            legendX,
            90.dp.toPx(),
            palette.secondary,
            12f,
            false,
        ),
    )
    drawCenteredLabel(
        textMeasurer,
        CanvasLabelSpec(
            if (isP1) "P1 · YEAR TOP" else "P2 · YEAR RIGHT",
            legendX,
            118.dp.toPx(),
            palette.onSurface.copy(alpha = 0.72f),
            9.5f,
            false,
        ),
    )
}

private fun DrawScope.drawCenteredLabel(
    textMeasurer: TextMeasurer,
    spec: CanvasLabelSpec,
) {
    val result = textMeasurer.measure(
        text = spec.text,
        style = TextStyle(
            color = spec.color,
            fontSize = spec.fontSizeSp.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = if (spec.serif) PlayfairDisplayFamily else PlusJakartaSansFamily,
        ),
    )
    drawText(
        textLayoutResult = result,
        topLeft = Offset(spec.centerX - (result.size.width / 2f), spec.y),
    )
}
