package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppStrings
import com.example.data.CustomUnitOverride
import com.example.data.LandUnitCategory
import com.example.data.LandUnitsData
import com.example.data.LocalizedStrings
import com.example.ui.theme.BhumiTheme
import com.example.ui.theme.IbmPlexMono
import com.example.ui.theme.PlusJakartaSans
import com.example.utils.FormatUtils

@Composable
fun StateComparisonTable(
    activeStateId: String,
    customOverrides: Map<String, CustomUnitOverride> = emptyMap(),
    onSelectState: (String) -> Unit,
    strings: LocalizedStrings = AppStrings.English,
    modifier: Modifier = Modifier
) {
    val c = BhumiTheme.colors
    var query by remember { mutableStateOf("") }
    var regionFilter by remember { mutableStateOf("All") }

    val rows = remember(query, regionFilter, customOverrides) {
        val q = query.trim().lowercase()
        LandUnitsData.STATE_PROFILES
            .filter { state ->
                if (state.id == "standard") return@filter false
                if (regionFilter != "All" && state.region != regionFilter) return@filter false
                if (q.isEmpty()) return@filter true
                state.name.lowercase().contains(q) ||
                    state.region.lowercase().contains(q) ||
                    state.units.any { it.label.lowercase().contains(q) }
            }
            .map { LandUnitsData.applyOverrides(it, customOverrides) }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalDivider(color = c.border, thickness = 1.dp)
        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = strings.refTableTitle,
            style = MaterialTheme.typography.headlineMedium,
            color = c.onBackground
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = strings.refTableSubtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = c.onSurfaceSecondary
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Search input
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(c.surface)
                .border(1.dp, c.border, RoundedCornerShape(10.dp))
                .padding(start = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                tint = c.onSurfaceTertiary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f)) {
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = PlusJakartaSans,
                        fontSize = 14.sp,
                        color = c.onBackground
                    ),
                    cursorBrush = SolidColor(c.primaryAccent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("state_search_input"),
                    decorationBox = { inner ->
                        if (query.isEmpty()) {
                            Text(
                                text = strings.searchStateHint,
                                style = MaterialTheme.typography.bodyMedium,
                                color = c.onSurfaceTertiary
                            )
                        }
                        inner()
                    }
                )
            }
            if (query.isNotEmpty()) {
                IconButton(onClick = { query = "" }) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Clear search",
                        tint = c.onSurfaceTertiary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Region filter chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            LandUnitsData.REGIONS.forEach { region ->
                val active = regionFilter == region
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (active) c.chipActiveBg else c.surfaceSubtle)
                        .clickable { regionFilter = region }
                        .testTag("region_chip_${region.lowercase()}")
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = region,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) c.chipActiveText else c.onSurfaceSecondary,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = c.surface,
            border = BorderStroke(1.dp, c.border)
        ) {
            if (rows.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = strings.noStatesMatch,
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.onSurfaceSecondary
                    )
                }
            } else {
                Column(modifier = Modifier.fillMaxWidth()) {
                    rows.forEachIndexed { index, state ->
                        val primary = state.units.firstOrNull { it.category == LandUnitCategory.REGIONAL }
                            ?: state.units.first()
                        val isActive = state.id == activeStateId

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (isActive) c.rowHighlight else c.surface)
                                .clickable { onSelectState(state.id) }
                                .testTag("ref_row_${state.id}")
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = state.name,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = if (isActive) c.resultText else c.onBackground,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = state.region,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = c.onSurfaceTertiary
                                    )
                                }
                                Text(
                                    text = "1 ${primary.label}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = if (isActive) c.resultText else c.onSurfaceSecondary
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                MetricMini(
                                    label = "Sq Ft",
                                    value = FormatUtils.formatNumber(primary.toSqFt, 2),
                                    modifier = Modifier.weight(1f)
                                )
                                MetricMini(
                                    label = "Sq M",
                                    value = FormatUtils.formatNumber(primary.toSqFt / LandUnitsData.SQFT_PER_SQM, 2),
                                    modifier = Modifier.weight(1f)
                                )
                                MetricMini(
                                    label = "Acres",
                                    value = FormatUtils.formatNumber(primary.toSqFt / LandUnitsData.SQFT_PER_ACRE, 4),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            val noteText = if (state.bighaSqFt != null) {
                                "Bigha = ${FormatUtils.formatNumber(state.bighaSqFt, 0)} sq ft"
                            } else {
                                primary.note ?: state.summary
                            }
                            Text(
                                text = noteText,
                                style = MaterialTheme.typography.bodySmall,
                                color = c.onSurfaceSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (index < rows.lastIndex) {
                            HorizontalDivider(color = c.borderSubtle, thickness = 1.dp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricMini(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val c = BhumiTheme.colors
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = c.onSurfaceTertiary
        )
        Text(
            text = value,
            style = TextStyle(
                fontFamily = IbmPlexMono,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                fontFeatureSettings = "tnum"
            ),
            color = c.onBackground,
            maxLines = 1
        )
    }
}
