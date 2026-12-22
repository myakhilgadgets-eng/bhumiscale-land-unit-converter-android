package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LocalizedStrings
import com.example.ui.theme.BhumiTheme
import com.example.ui.theme.IbmPlexMono
import com.example.utils.FormatUtils
import com.example.utils.IrregularPlotMath
import com.example.utils.IrregularPlotResult
import kotlin.math.acos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

@Composable
fun IrregularPlotCard(
    sideAText: String,
    onSideAChange: (String) -> Unit,
    sideBText: String,
    onSideBChange: (String) -> Unit,
    sideCText: String,
    onSideCChange: (String) -> Unit,
    sideDText: String,
    onSideDChange: (String) -> Unit,
    diagonalText: String,
    onDiagonalChange: (String) -> Unit,
    measureUnitLabel: String,
    measureUnitId: String,
    measureUnitOptions: List<DropdownOption>,
    onSelectMeasureUnit: (String) -> Unit,
    northFt: Double,
    eastFt: Double,
    southFt: Double,
    westFt: Double,
    diagonalFt: Double?,
    result: IrregularPlotResult,
    strings: LocalizedStrings,
    modifier: Modifier = Modifier
) {
    val c = BhumiTheme.colors
    val dimFactor = when (measureUnitId) {
        "m" -> 1.0 / 3.280839895
        "yd" -> 1.0 / 3.0
        "in" -> 12.0
        else -> 1.0
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = strings.irregularHelper,
            style = MaterialTheme.typography.bodySmall,
            color = c.onSurfaceSecondary
        )

        // Side A (North) & Side B (East)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SideInputColumn(
                label = strings.sideALabel,
                value = sideAText,
                onValueChange = onSideAChange,
                placeholder = "60",
                testTag = "irregular_side_a_input",
                modifier = Modifier.weight(1f)
            )
            SideInputColumn(
                label = strings.sideBLabel,
                value = sideBText,
                onValueChange = onSideBChange,
                placeholder = "45",
                testTag = "irregular_side_b_input",
                modifier = Modifier.weight(1f)
            )
        }

        // Side C (South) & Side D (West)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SideInputColumn(
                label = strings.sideCLabel,
                value = sideCText,
                onValueChange = onSideCChange,
                placeholder = "52",
                testTag = "irregular_side_c_input",
                modifier = Modifier.weight(1f)
            )
            SideInputColumn(
                label = strings.sideDLabel,
                value = sideDText,
                onValueChange = onSideDChange,
                placeholder = "40",
                testTag = "irregular_side_d_input",
                modifier = Modifier.weight(1f)
            )
        }

        // Optional Diagonal + Measure Unit
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            SideInputColumn(
                label = strings.diagonalLabel,
                value = diagonalText,
                onValueChange = onDiagonalChange,
                placeholder = strings.diagonalPlaceholder,
                testTag = "irregular_diagonal_input",
                modifier = Modifier.weight(1.1f)
            )
            Column(
                modifier = Modifier.weight(0.9f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = strings.measureUnitLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = c.onSurfaceSecondary
                )
                UnitDropdownSelector(
                    selectedLabel = measureUnitLabel,
                    options = measureUnitOptions,
                    selectedId = measureUnitId,
                    onSelect = onSelectMeasureUnit,
                    contentDescriptionLabel = strings.measureUnitLabel,
                    testTag = "irregular_unit_selector"
                )
            }
        }

        // Accuracy status banner
        if (result.isInvalidDiagonal) {
            val range = IrregularPlotMath.validDiagonalRange(northFt, eastFt, southFt, westFt)
            val rangeHint = if (range != null) {
                val minDisp = FormatUtils.formatNumber(range.first * dimFactor, 2)
                val maxDisp = FormatUtils.formatNumber(range.second * dimFactor, 2)
                " (${strings.validRangeLabel}: $minDisp – $maxDisp $measureUnitId)"
            } else ""

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(c.danger.copy(alpha = 0.10f))
                    .border(1.dp, c.danger.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Warning,
                    contentDescription = null,
                    tint = c.danger,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = strings.invalidDiagonalWarning + rangeHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.danger
                )
            }
        } else if (result.hasAllSides) {
            val badgeBg = if (result.isExact) c.rowHighlight else c.surfaceSubtle
            val badgeFg = if (result.isExact) c.resultText else c.onSurfaceSecondary
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(badgeBg)
                    .border(
                        1.dp,
                        if (result.isExact) c.primaryAccent.copy(alpha = 0.3f) else c.borderSubtle,
                        RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (result.isExact) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                    contentDescription = null,
                    tint = badgeFg,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = if (result.isExact) strings.exactTriangulationBadge else strings.approxAverageSidesBadge,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = badgeFg
                )
            }
        }

        // Visual irregular quad diagram
        if (result.hasAllSides && !result.isInvalidDiagonal) {
            IrregularQuadDiagram(
                sideA = northFt * dimFactor,
                sideB = eastFt * dimFactor,
                sideC = southFt * dimFactor,
                sideD = westFt * dimFactor,
                diagonal = diagonalFt?.let { it * dimFactor },
                unitShort = measureUnitId,
                northFt = northFt,
                eastFt = eastFt,
                southFt = southFt,
                westFt = westFt,
                diagonalFt = if (result.isExact) diagonalFt else null,
                isExact = result.isExact,
                strings = strings
            )
        }
    }
}

@Composable
private fun SideInputColumn(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val c = BhumiTheme.colors
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = c.onSurfaceSecondary,
            maxLines = 1
        )
        MonoNumberField(
            value = value,
            onValueChange = onValueChange,
            placeholder = placeholder,
            testTag = testTag
        )
    }
}

@Composable
private fun IrregularQuadDiagram(
    sideA: Double,
    sideB: Double,
    sideC: Double,
    sideD: Double,
    diagonal: Double?,
    unitShort: String,
    northFt: Double,
    eastFt: Double,
    southFt: Double,
    westFt: Double,
    diagonalFt: Double?,
    isExact: Boolean,
    strings: LocalizedStrings
) {
    val c = BhumiTheme.colors
    val fillCol = c.primaryAccent.copy(alpha = 0.14f)
    val strokeCol = c.primaryAccent
    val diagCol = c.resultText
    val labelColorInt = c.onBackground.toArgb()
    val diagColorInt = c.resultText.toArgb()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(c.surfaceSubtle)
            .border(1.dp, c.borderSubtle, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.plotDiagramTitle,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = c.onSurfaceSecondary
                )
                Text(
                    text = if (isExact) "EXACT (T1 + T2)" else "APPROX.",
                    style = TextStyle(
                        fontFamily = IbmPlexMono,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isExact) c.resultText else c.onSurfaceTertiary
                    )
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
            ) {
                // Compute normalized 2D vertices P0(NW), P1(NE), P2(SE), P3(SW)
                val p0: Pair<Double, Double>
                val p1: Pair<Double, Double>
                val p2: Pair<Double, Double>
                val p3: Pair<Double, Double>

                if (diagonalFt != null && diagonalFt > 0.0) {
                    // Place P0 at (0,0), P2 along +x axis at (diag, 0)
                    // P1 above x-axis from triangle (A=P0P1, B=P1P2, diag=P0P2)
                    val cos1 = ((northFt * northFt + diagonalFt * diagonalFt - eastFt * eastFt) /
                        (2.0 * northFt * diagonalFt)).coerceIn(-1.0, 1.0)
                    val ang1 = acos(cos1)
                    val p1x = northFt * kotlin.math.cos(ang1)
                    val p1y = -northFt * sin(ang1)

                    // P3 below x-axis from triangle (D=P0P3, C=P2P3, diag=P0P2)
                    val cos2 = ((westFt * westFt + diagonalFt * diagonalFt - southFt * southFt) /
                        (2.0 * westFt * diagonalFt)).coerceIn(-1.0, 1.0)
                    val ang2 = acos(cos2)
                    val p3x = westFt * kotlin.math.cos(ang2)
                    val p3y = westFt * sin(ang2)

                    p0 = 0.0 to 0.0
                    p1 = p1x to p1y
                    p2 = diagonalFt to 0.0
                    p3 = p3x to p3y
                } else {
                    // Clean schematic trapezoid proportional to sides A (top), C (bottom), B (right), D (left)
                    val avgH = (eastFt + westFt) / 2.0
                    val maxW = max(northFt, southFt)
                    val topOffset = (maxW - northFt) / 2.0
                    val botOffset = (maxW - southFt) / 2.0
                    p0 = topOffset to 0.0
                    p1 = (topOffset + northFt) to 0.0
                    p2 = (botOffset + southFt) to eastFt.coerceAtLeast(avgH * 0.7)
                    p3 = botOffset to westFt.coerceAtLeast(avgH * 0.7)
                }

                val xs = listOf(p0.first, p1.first, p2.first, p3.first)
                val ys = listOf(p0.second, p1.second, p2.second, p3.second)
                val minX = xs.minOrNull() ?: 0.0
                val maxX = xs.maxOrNull() ?: 1.0
                val minY = ys.minOrNull() ?: 0.0
                val maxY = ys.maxOrNull() ?: 1.0
                val w = max(1e-3, maxX - minX)
                val h = max(1e-3, maxY - minY)

                val padX = 56f
                val padY = 26f
                val availW = max(10f, size.width - padX * 2f)
                val availH = max(10f, size.height - padY * 2f)
                val scale = min(availW / w.toFloat(), availH / h.toFloat())
                val offsetX = padX + (availW - w.toFloat() * scale) / 2f
                val offsetY = padY + (availH - h.toFloat() * scale) / 2f

                fun mapPt(pt: Pair<Double, Double>): Offset = Offset(
                    x = offsetX + (pt.first - minX).toFloat() * scale,
                    y = offsetY + (pt.second - minY).toFloat() * scale
                )

                val o0 = mapPt(p0)
                val o1 = mapPt(p1)
                val o2 = mapPt(p2)
                val o3 = mapPt(p3)

                val path = Path().apply {
                    moveTo(o0.x, o0.y)
                    lineTo(o1.x, o1.y)
                    lineTo(o2.x, o2.y)
                    lineTo(o3.x, o3.y)
                    close()
                }
                drawPath(path = path, color = fillCol)
                drawPath(path = path, color = strokeCol, style = Stroke(width = 3.2f))

                // Corner dots
                listOf(o0, o1, o2, o3).forEach { corner ->
                    drawCircle(color = strokeCol, radius = 5f, center = corner)
                }

                // Dashed diagonal when present
                if (isExact && diagonal != null) {
                    drawLine(
                        color = diagCol,
                        start = o0,
                        end = o2,
                        strokeWidth = 2.6f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                    )
                }

                val textPaint = android.graphics.Paint().apply {
                    isAntiAlias = true
                    textSize = 26f
                    color = labelColorInt
                    textAlign = android.graphics.Paint.Align.CENTER
                    typeface = android.graphics.Typeface.create(android.graphics.Typeface.MONOSPACE, android.graphics.Typeface.BOLD)
                }

                fun mid(a: Offset, b: Offset): Offset = Offset((a.x + b.x) / 2f, (a.y + b.y) / 2f)
                val mA = mid(o0, o1)
                val mB = mid(o1, o2)
                val mC = mid(o2, o3)
                val mD = mid(o3, o0)

                val canvas = drawContext.canvas.nativeCanvas
                canvas.drawText("A ${FormatUtils.formatNumber(sideA, 1)}$unitShort", mA.x, (mA.y - 10f).coerceAtLeast(22f), textPaint)
                canvas.drawText("C ${FormatUtils.formatNumber(sideC, 1)}$unitShort", mC.x, (mC.y + 26f).coerceAtMost(size.height - 4f), textPaint)

                textPaint.textAlign = android.graphics.Paint.Align.LEFT
                canvas.drawText("B ${FormatUtils.formatNumber(sideB, 1)}$unitShort", (mB.x + 8f).coerceAtMost(size.width - 96f), mB.y + 8f, textPaint)

                textPaint.textAlign = android.graphics.Paint.Align.RIGHT
                canvas.drawText("D ${FormatUtils.formatNumber(sideD, 1)}$unitShort", (mD.x - 8f).coerceAtLeast(96f), mD.y + 8f, textPaint)

                if (isExact && diagonal != null) {
                    val mDiag = mid(o0, o2)
                    textPaint.color = diagColorInt
                    textPaint.textAlign = android.graphics.Paint.Align.CENTER
                    canvas.drawText("d ${FormatUtils.formatNumber(diagonal, 1)}$unitShort", mDiag.x, mDiag.y - 8f, textPaint)
                }
            }
        }
    }
}
