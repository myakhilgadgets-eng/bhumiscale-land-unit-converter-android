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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppStrings
import com.example.data.LandUnitsData
import com.example.data.LocalizedStrings
import com.example.ui.theme.BhumiTheme
import com.example.ui.theme.IbmPlexMono
import com.example.utils.FormatUtils
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

@Composable
fun PlotScaleVisualizer(
    sqFt: Double,
    widthFt: Double = 0.0,
    lengthFt: Double = 0.0,
    isDimensionsMode: Boolean = false,
    strings: LocalizedStrings = AppStrings.English,
    modifier: Modifier = Modifier
) {
    val c = BhumiTheme.colors
    val safeSqFt = if (sqFt > 0.0 && sqFt.isFinite()) sqFt else 0.0

    val benchmark = when {
        safeSqFt <= 1600.0 -> LandUnitsData.SCALE_BENCHMARKS[0] // 1 Guntha
        safeSqFt <= 8000.0 -> LandUnitsData.SCALE_BENCHMARKS[1] // Tennis court
        safeSqFt <= 120000.0 -> LandUnitsData.SCALE_BENCHMARKS[2] // 1 Acre
        else -> LandUnitsData.SCALE_BENCHMARKS[3] // Football pitch
    }

    val ratio = if (safeSqFt > 0.0) safeSqFt / benchmark.sqFt else 0.0
    val eqSideFt = sqrt(safeSqFt)
    val eqSideM = eqSideFt * 0.3048

    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalDivider(color = c.borderSubtle, thickness = 1.dp)
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.scaleComparisonTitle,
                style = MaterialTheme.typography.titleSmall,
                color = c.onBackground
            )
            Text(
                text = "vs. ${benchmark.label} (${FormatUtils.formatNumber(benchmark.sqFt, 0)} sq ft)",
                style = MaterialTheme.typography.bodySmall,
                color = c.onSurfaceSecondary
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val gridLineColor = c.gridLine
            val benchColor = c.benchmarkStroke
            val plotFillColor = c.plotFill
            val plotStrokeColor = c.plotStroke

            Box(
                modifier = Modifier
                    .size(192.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (c.isDark) c.surfaceHeader else c.surfaceSubtle)
                    .padding(8.dp)
                    .semantics {
                        contentDescription =
                            "Visual area comparison between entered plot and ${benchmark.label}"
                    }
            ) {
                Canvas(modifier = Modifier.size(176.dp)) {
                    val canvasSide = min(size.width, size.height)
                    val pad = canvasSide * (16f / 180f)
                    val drawable = canvasSide - pad * 2f

                    // Subtle drafting grid
                    val gridSteps = listOf(0.2f, 0.4f, 0.6f, 0.8f)
                    for (step in gridSteps) {
                        val pos = canvasSide * step
                        drawLine(
                            color = gridLineColor,
                            start = Offset(pos, pad / 2f),
                            end = Offset(pos, canvasSide - pad / 2f),
                            strokeWidth = 1.dp.toPx()
                        )
                        drawLine(
                            color = gridLineColor,
                            start = Offset(pad / 2f, pos),
                            end = Offset(canvasSide - pad / 2f, pos),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    val benchSideSqFt = sqrt(benchmark.sqFt)
                    val plotSideSqFt = sqrt(safeSqFt)
                    val maxSide = max(max(plotSideSqFt, benchSideSqFt), 1.0)

                    var plotW = ((plotSideSqFt / maxSide) * drawable).toFloat()
                    var plotH = ((plotSideSqFt / maxSide) * drawable).toFloat()
                    var benchSidePx = ((benchSideSqFt / maxSide) * drawable).toFloat()

                    if (isDimensionsMode && widthFt > 0.0 && lengthFt > 0.0) {
                        val refMax = max(max(lengthFt, widthFt), max(benchSideSqFt, 1.0))
                        val scale = drawable / refMax
                        plotW = max(4f, (widthFt * scale).toFloat())
                        plotH = max(4f, (lengthFt * scale).toFloat())
                        benchSidePx = (benchSideSqFt * scale).toFloat()
                    }

                    val benchX = pad + (drawable - benchSidePx) / 2f
                    val benchY = pad + (drawable - benchSidePx) / 2f

                    val dashEffect = PathEffect.dashPathEffect(
                        floatArrayOf(4.dp.toPx(), 4.dp.toPx()),
                        0f
                    )
                    drawRoundRect(
                        color = benchColor,
                        topLeft = Offset(benchX, benchY),
                        size = Size(benchSidePx, benchSidePx),
                        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                        style = Stroke(width = 1.5.dp.toPx(), pathEffect = dashEffect)
                    )

                    if (safeSqFt > 0.0) {
                        val clampedW = max(4f, min(plotW, drawable))
                        val clampedH = max(4f, min(plotH, drawable))
                        val plotX = pad + (drawable - clampedW) / 2f
                        val plotY = pad + (drawable - clampedH) / 2f

                        drawRoundRect(
                            color = plotFillColor,
                            topLeft = Offset(plotX, plotY),
                            size = Size(clampedW, clampedH),
                            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                        )
                        drawRoundRect(
                            color = plotStrokeColor,
                            topLeft = Offset(plotX, plotY),
                            size = Size(clampedW, clampedH),
                            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ScaleStatRow(
                    label = strings.relativeSizeLabel,
                    value = if (safeSqFt > 0.0) "${FormatUtils.formatNumber(ratio, 2)}× ${benchmark.label}" else "—"
                )
                HorizontalDivider(color = c.borderSubtle)
                ScaleStatRow(
                    label = strings.squareEquivalentLabel,
                    value = if (safeSqFt > 0.0) {
                        "${FormatUtils.formatNumber(eqSideFt, 1)} × ${FormatUtils.formatNumber(eqSideFt, 1)} ft"
                    } else "—"
                )
                HorizontalDivider(color = c.borderSubtle)
                ScaleStatRow(
                    label = strings.metricSideLabel,
                    value = if (safeSqFt > 0.0) {
                        "${FormatUtils.formatNumber(eqSideM, 1)} × ${FormatUtils.formatNumber(eqSideM, 1)} m"
                    } else "—"
                )

                Row(
                    modifier = Modifier.padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(c.plotFill)
                                .border(1.dp, c.plotStroke)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.legendYourPlot,
                            style = MaterialTheme.typography.bodySmall,
                            color = c.onSurfaceSecondary
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .border(1.dp, c.benchmarkStroke)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = benchmark.label,
                            style = MaterialTheme.typography.bodySmall,
                            color = c.onSurfaceSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScaleStatRow(
    label: String,
    value: String
) {
    val c = BhumiTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = c.onSurfaceSecondary
        )
        Text(
            text = value,
            style = TextStyle(
                fontFamily = IbmPlexMono,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                fontFeatureSettings = "tnum"
            ),
            color = c.onBackground
        )
    }
}
