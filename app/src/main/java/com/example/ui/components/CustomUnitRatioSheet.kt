package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CustomUnitOverride
import com.example.data.LandUnitsData
import com.example.data.LocalizedStrings
import com.example.data.StateLandProfile
import com.example.ui.theme.BhumiTheme
import com.example.ui.theme.IbmPlexMono
import com.example.utils.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomUnitRatioSheet(
    baseState: StateLandProfile,
    overrides: Map<String, CustomUnitOverride>,
    strings: LocalizedStrings,
    onDismiss: () -> Unit,
    onSaveOverride: (stateId: String, unitId: String, toSqFt: Double, districtNote: String) -> Unit,
    onRemoveOverride: (stateId: String, unitId: String) -> Unit,
    onResetStateOverrides: (stateId: String) -> Unit
) {
    val c = BhumiTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val editableUnits = remember(baseState) {
        baseState.units.filter { it.id != "sqft" }
    }
    val stateOverrides = remember(baseState.id, overrides) {
        overrides.values.filter { it.stateId == baseState.id }
    }

    var selectedUnitId by remember(baseState.id) {
        mutableStateOf(
            editableUnits.find { it.id.startsWith("bigha") || it.id == "vigha" || it.id == "guntha" || it.id == "gunta" }?.id
                ?: editableUnits.first().id
        )
    }

    val selectedBaseUnit = remember(editableUnits, selectedUnitId) {
        editableUnits.find { it.id == selectedUnitId } ?: editableUnits.first()
    }
    val existingOverride = overrides["${baseState.id}:$selectedUnitId"]

    var sqFtText by remember(selectedUnitId, existingOverride) {
        mutableStateOf(
            FormatUtils.formatPlainDecimal(existingOverride?.toSqFt ?: selectedBaseUnit.toSqFt, 4)
        )
    }
    var districtText by remember(selectedUnitId, existingOverride) {
        mutableStateOf(existingOverride?.districtNote ?: "")
    }

    // Helper: derive sq ft as (count × reference unit)
    var refCountText by remember(selectedUnitId) { mutableStateOf("") }
    var refUnitId by remember(baseState.id) {
        mutableStateOf(
            baseState.units.find { it.id == "kattha" || it.id == "katha" || it.id == "biswa" || it.id == "guntha" || it.id == "sqyd" }?.id
                ?: "sqft"
        )
    }
    val refUnit = remember(baseState, refUnitId) {
        baseState.units.find { it.id == refUnitId } ?: baseState.units.first()
    }

    val parsedSqFt = FormatUtils.parseNumericInput(sqFtText)
    val isBighaLike = selectedUnitId.contains("bigha") || selectedUnitId.contains("vigha")

    val unitOptions = remember(editableUnits) {
        editableUnits.map { u ->
            DropdownOption(
                id = u.id,
                title = "${u.label} (${u.shortLabel})",
                subtitle = "Std: ${FormatUtils.formatNumber(u.toSqFt, 2)} sq ft"
            )
        }
    }
    val refUnitOptions = remember(baseState) {
        baseState.units.map { u ->
            DropdownOption(id = u.id, title = "${u.label} (${u.shortLabel})")
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = c.surface,
        contentColor = c.onBackground,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 8.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Tune,
                        contentDescription = null,
                        tint = c.primaryAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = strings.customRatioTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = c.onBackground
                        )
                        Text(
                            text = "${baseState.name} · ${strings.customRatioSubtitle}",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.onSurfaceSecondary
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_custom_ratio_sheet")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.cd_close_drawer),
                        tint = c.onSurfaceSecondary
                    )
                }
            }

            HorizontalDivider(color = c.border)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = strings.selectUnitToOverrideLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = c.onSurfaceSecondary
                )
                UnitDropdownSelector(
                    selectedLabel = "${selectedBaseUnit.label} (Std: ${FormatUtils.formatNumber(selectedBaseUnit.toSqFt, 2)} sq ft)",
                    options = unitOptions,
                    selectedId = selectedUnitId,
                    onSelect = { selectedUnitId = it },
                    contentDescriptionLabel = strings.selectUnitToOverrideLabel,
                    testTag = "custom_ratio_unit_selector"
                )

                Text(
                    text = strings.customSqFtValueLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = c.onSurfaceSecondary
                )
                MonoNumberField(
                    value = sqFtText,
                    onValueChange = { sqFtText = it },
                    placeholder = FormatUtils.formatPlainDecimal(selectedBaseUnit.toSqFt, 2),
                    testTag = "custom_ratio_sqft_input"
                )

                if (isBighaLike) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LandUnitsData.COMMON_BIGHA_SQFT_PRESETS.forEach { (label, valSqFt) ->
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(c.surfaceSubtle)
                                    .border(1.dp, c.borderSubtle, RoundedCornerShape(8.dp))
                                    .clickable { sqFtText = FormatUtils.formatPlainDecimal(valSqFt, 2) }
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$label sq ft",
                                    style = TextStyle(
                                        fontFamily = IbmPlexMono,
                                        fontSize = 11.sp,
                                        color = c.onBackground
                                    )
                                )
                            }
                        }
                    }
                }

                // Quick formula helper: 1 [Selected Unit] = N × [Ref Unit]
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(c.surfaceMuted)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = strings.defineBySubUnitHint(selectedBaseUnit.shortLabel),
                        style = MaterialTheme.typography.labelSmall,
                        color = c.onSurfaceSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MonoNumberField(
                            value = refCountText,
                            onValueChange = {
                                refCountText = it
                                val cnt = FormatUtils.parseNumericInput(it)
                                if (cnt > 0.0) {
                                    sqFtText = FormatUtils.formatPlainDecimal(cnt * refUnit.toSqFt, 4)
                                }
                            },
                            placeholder = "20",
                            testTag = "custom_ratio_ref_count",
                            modifier = Modifier.weight(0.75f)
                        )
                        UnitDropdownSelector(
                            selectedLabel = refUnit.shortLabel,
                            options = refUnitOptions,
                            selectedId = refUnitId,
                            onSelect = { nextRefId ->
                                refUnitId = nextRefId
                                val nextRef = baseState.units.find { it.id == nextRefId }
                                val cnt = FormatUtils.parseNumericInput(refCountText)
                                if (cnt > 0.0 && nextRef != null) {
                                    sqFtText = FormatUtils.formatPlainDecimal(cnt * nextRef.toSqFt, 4)
                                }
                            },
                            contentDescriptionLabel = "Reference sub unit",
                            testTag = "custom_ratio_ref_unit",
                            modifier = Modifier.weight(1.25f)
                        )
                    }
                }

                Text(
                    text = strings.districtNoteLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = c.onSurfaceSecondary
                )
                OutlinedTextField(
                    value = districtText,
                    onValueChange = { districtText = it },
                    placeholder = {
                        Text(
                            text = strings.districtNoteHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = c.onSurfaceTertiary
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = c.primaryAccent,
                        unfocusedBorderColor = c.border,
                        focusedContainerColor = c.surface,
                        unfocusedContainerColor = c.surface,
                        focusedTextColor = c.onBackground,
                        unfocusedTextColor = c.onBackground
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_ratio_district_input")
                )

                Button(
                    onClick = {
                        if (parsedSqFt > 0.0) {
                            onSaveOverride(
                                baseState.id,
                                selectedUnitId,
                                parsedSqFt,
                                districtText.trim()
                            )
                        }
                    },
                    enabled = parsedSqFt > 0.0,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = c.primaryButton,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(vertical = 13.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("save_custom_ratio_button")
                ) {
                    Text(
                        text = strings.saveCustomRatioButton,
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                if (stateOverrides.isNotEmpty()) {
                    HorizontalDivider(color = c.borderSubtle)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.activeCustomRatiosTitle,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = c.onBackground
                        )
                        TextButton(
                            onClick = { onResetStateOverrides(baseState.id) },
                            modifier = Modifier.testTag("reset_all_custom_ratios")
                        ) {
                            Text(
                                text = strings.resetAllLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = c.danger
                            )
                        }
                    }

                    stateOverrides.forEach { ov ->
                        val unitLabel = baseState.units.find { it.id == ov.unitId }?.label ?: ov.unitId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(c.rowHighlight)
                                .border(1.dp, c.primaryAccent.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                                .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = buildString {
                                        append(unitLabel)
                                        if (ov.districtNote.isNotBlank()) append(" (${ov.districtNote})")
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = c.onBackground
                                )
                                Text(
                                    text = "${FormatUtils.formatNumber(ov.toSqFt, 2)} sq ft",
                                    style = TextStyle(
                                        fontFamily = IbmPlexMono,
                                        fontSize = 12.sp,
                                        color = c.resultText,
                                        fontFeatureSettings = "tnum"
                                    )
                                )
                            }
                            IconButton(
                                onClick = { onRemoveOverride(ov.stateId, ov.unitId) },
                                modifier = Modifier.testTag("reset_override_${ov.unitId}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Restore,
                                    contentDescription = "Reset $unitLabel",
                                    tint = c.onSurfaceSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}
