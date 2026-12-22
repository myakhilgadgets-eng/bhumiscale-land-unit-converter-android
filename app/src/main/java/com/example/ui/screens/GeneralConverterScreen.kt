package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ConverterTab
import com.example.data.LocalizedStrings
import com.example.data.UnitConvertersData
import com.example.data.UnitGroup
import com.example.ui.ReloadRequest
import com.example.ui.components.ConvertedResultBox
import com.example.ui.components.DropdownOption
import com.example.ui.components.EquivalentRowItem
import com.example.ui.components.MonoNumberField
import com.example.ui.components.PrecisionSelector
import com.example.ui.components.QuickPresetRow
import com.example.ui.components.SaveEntryBar
import com.example.ui.components.SectionCard
import com.example.ui.components.SwapUnitsButton
import com.example.ui.components.UnitDropdownSelector
import com.example.ui.theme.BhumiTheme
import com.example.ui.theme.IbmPlexMono
import com.example.ui.theme.ThermalCold
import com.example.ui.theme.ThermalMid
import com.example.ui.theme.ThermalWarm
import com.example.utils.FormatUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun GeneralConverterScreen(
    category: ConverterTab,
    precision: Int,
    strings: LocalizedStrings,
    reloadRequest: ReloadRequest?,
    onReloadConsumed: () -> Unit,
    onPrecisionChange: (Int) -> Unit,
    onSaveEntry: (
        label: String,
        kind: String,
        inputValue: Double,
        fromUnitId: String,
        fromUnitLabel: String,
        toUnitId: String,
        toUnitLabel: String,
        outputValue: Double
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = BhumiTheme.colors
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    val meta = remember(category) { UnitConvertersData.getCategoryMeta(category) }
    val linearList = remember(category) { UnitConvertersData.getLinearUnits(category) }
    val isTemp = category == ConverterTab.TEMPERATURE

    val titleText = when (category) {
        ConverterTab.AREA -> strings.areaTitle
        ConverterTab.LENGTH -> strings.lengthTitle
        ConverterTab.WEIGHT -> strings.weightTitle
        else -> strings.tempTitle
    }
    val subtitleText = when (category) {
        ConverterTab.AREA -> strings.areaSubtitle
        ConverterTab.LENGTH -> strings.lengthSubtitle
        ConverterTab.WEIGHT -> strings.weightSubtitle
        else -> strings.tempSubtitle
    }

    var inputText by remember(category) { mutableStateOf(if (isTemp) "25" else "1") }
    var fromId by remember(category) { mutableStateOf(meta.defaultFrom) }
    var toId by remember(category) { mutableStateOf(meta.defaultTo) }
    var groupFilter by remember(category) { mutableStateOf(UnitGroup.ALL) }
    var saveNote by remember(category) { mutableStateOf("") }
    var savedRecently by remember { mutableStateOf(false) }
    var copiedKey by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(category) {
        copiedKey = null
        savedRecently = false
    }

    LaunchedEffect(reloadRequest?.token, category) {
        val req = reloadRequest ?: return@LaunchedEffect
        val entry = req.entry
        if (entry.kind == category.id) {
            inputText = FormatUtils.formatPlainDecimal(entry.inputValue, 4)
            fromId = entry.fromUnitId
            toId = entry.toUnitId
            saveNote = entry.label
            onReloadConsumed()
        }
    }

    val numericValue = FormatUtils.parseNumericInput(inputText)
    val effectiveNumeric = if (isTemp) numericValue else numericValue.coerceAtLeast(0.0)

    val fromTemp = UnitConvertersData.TEMP_UNITS.find { it.id == fromId }
        ?: UnitConvertersData.TEMP_UNITS.first()
    val toTemp = UnitConvertersData.TEMP_UNITS.find { it.id == toId }
        ?: UnitConvertersData.TEMP_UNITS[1]

    val fromLinear = linearList.find { it.id == fromId } ?: linearList.firstOrNull()
    val toLinear = linearList.find { it.id == toId } ?: linearList.getOrNull(1) ?: linearList.firstOrNull()

    val outputValue = when {
        isTemp -> UnitConvertersData.convertTemperature(effectiveNumeric, fromTemp.id, toTemp.id)
        fromLinear != null && toLinear != null -> UnitConvertersData.convertLinear(effectiveNumeric, fromLinear, toLinear)
        else -> 0.0
    }

    val celsiusValue = if (isTemp) {
        UnitConvertersData.convertTemperature(effectiveNumeric, fromTemp.id, "c")
    } else 0.0

    val filteredLinearList = remember(linearList, groupFilter) {
        if (groupFilter == UnitGroup.ALL) linearList else linearList.filter { it.group == groupFilter }
    }

    val unitOptions = remember(category, linearList) {
        if (isTemp) {
            UnitConvertersData.TEMP_UNITS.map {
                DropdownOption(id = it.id, title = "${it.label} (${it.symbol})", subtitle = it.note)
            }
        } else {
            linearList.map {
                DropdownOption(id = it.id, title = "${it.label} (${it.symbol})", subtitle = it.note ?: it.group.label)
            }
        }
    }

    fun copyValue(text: String, key: String) {
        clipboard.setText(AnnotatedString(text))
        copiedKey = key
        scope.launch {
            delay(1500)
            if (copiedKey == key) copiedKey = null
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = titleText,
                style = MaterialTheme.typography.headlineLarge,
                color = c.onBackground
            )
            Text(
                text = subtitleText,
                style = MaterialTheme.typography.bodyMedium,
                color = c.onSurfaceSecondary
            )
        }

        SectionCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isTemp) strings.thermalScaleLabel else strings.unitsAvailableFormat(linearList.size),
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceSecondary,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp)
                )
                PrecisionSelector(
                    precision = precision,
                    onPrecisionChange = onPrecisionChange,
                    label = strings.decimalsLabel
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = c.borderSubtle)
            Spacer(modifier = Modifier.height(16.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = strings.fromValueLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = c.onSurfaceSecondary
                )
                MonoNumberField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = "Enter value",
                    allowNegative = isTemp,
                    testTag = "general_input_field"
                )
                UnitDropdownSelector(
                    selectedLabel = if (isTemp) "${fromTemp.label} (${fromTemp.symbol})"
                    else "${fromLinear?.label ?: ""} (${fromLinear?.symbol ?: ""})",
                    options = unitOptions,
                    selectedId = fromId,
                    onSelect = { fromId = it },
                    contentDescriptionLabel = "From unit",
                    testTag = "general_from_unit_selector"
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    SwapUnitsButton(
                        onClick = {
                            val nextFrom = toId
                            val nextTo = fromId
                            fromId = nextFrom
                            toId = nextTo
                        },
                        testTag = "general_swap_button"
                    )
                }

                Text(
                    text = strings.convertedResultLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = c.onSurfaceSecondary
                )
                ConvertedResultBox(
                    formattedValue = FormatUtils.formatNumber(outputValue, precision),
                    copied = copiedKey == "gen-primary",
                    onCopy = {
                        copyValue(FormatUtils.formatPlainDecimal(outputValue, 6), "gen-primary")
                    },
                    copyTestTag = "general_copy_primary"
                )
                UnitDropdownSelector(
                    selectedLabel = if (isTemp) "${toTemp.label} (${toTemp.symbol})"
                    else "${toLinear?.label ?: ""} (${toLinear?.symbol ?: ""})",
                    options = unitOptions,
                    selectedId = toId,
                    onSelect = { toId = it },
                    contentDescriptionLabel = "To unit",
                    testTag = "general_to_unit_selector"
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            QuickPresetRow(
                presets = meta.presets,
                onSelect = { inputText = it },
                label = strings.quickLabel,
                modifier = Modifier.horizontalScroll(rememberScrollState())
            )

            Spacer(modifier = Modifier.height(8.dp))

            val formulaText = when {
                isTemp -> UnitConvertersData.getTempFormulaNote(fromTemp.id, toTemp.id)
                fromLinear != null && toLinear != null ->
                    "1 ${fromLinear.symbol} = ${FormatUtils.formatExactFactor(fromLinear.toBase / toLinear.toBase)} ${toLinear.symbol}"
                else -> ""
            }
            Text(
                text = formulaText,
                style = TextStyle(
                    fontFamily = IbmPlexMono,
                    fontSize = 12.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = c.onSurfaceSecondary
            )

            // Thermal position visual indicator for Temperature
            if (isTemp) {
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = c.borderSubtle)
                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.thermalPositionLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = c.onSurfaceSecondary
                    )
                    Text(
                        text = "${FormatUtils.formatNumber(celsiusValue, 1)} °C",
                        style = TextStyle(
                            fontFamily = IbmPlexMono,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = c.onBackground
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                val fraction = ((celsiusValue + 20.0) / 140.0).coerceIn(0.0, 1.0).toFloat()
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(ThermalCold, ThermalMid, ThermalWarm)
                            )
                        )
                ) {
                    val markerOffset = (maxWidth - 4.dp) * fraction
                    Box(
                        modifier = Modifier
                            .offset(x = markerOffset)
                            .width(4.dp)
                            .height(14.dp)
                            .background(if (c.isDark) Color.White else c.onBackground)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    UnitConvertersData.TEMP_BENCHMARKS.forEach { bm ->
                        val fVal = (bm.celsius * 9.0 / 5.0) + 32.0
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = c.surfaceMuted,
                            border = BorderStroke(1.dp, c.border),
                            onClick = {
                                fromId = "c"
                                inputText = FormatUtils.formatPlainDecimal(bm.celsius, 0)
                            }
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = bm.label,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = c.onSurfaceSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${FormatUtils.formatNumber(bm.celsius, 0)}°C / ${FormatUtils.formatNumber(fVal, 0)}°F",
                                    style = TextStyle(
                                        fontFamily = IbmPlexMono,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = c.onBackground
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = c.borderSubtle)
            Spacer(modifier = Modifier.height(14.dp))

            SaveEntryBar(
                noteText = saveNote,
                onNoteChange = { saveNote = it },
                placeholder = strings.noteHintGeneral,
                savedRecently = savedRecently,
                saveLabel = strings.saveEntry,
                savedLabel = strings.savedConfirmation,
                onSave = {
                    val fromLabel = if (isTemp) fromTemp.label else fromLinear?.label.orEmpty()
                    val toLabel = if (isTemp) toTemp.label else toLinear?.label.orEmpty()
                    val fromSym = if (isTemp) fromTemp.symbol else fromLinear?.symbol.orEmpty()
                    val fallback = "${FormatUtils.formatNumber(effectiveNumeric, 2)} $fromSym → $toLabel"
                    onSaveEntry(
                        saveNote.trim().ifEmpty { fallback },
                        category.id,
                        effectiveNumeric,
                        fromId,
                        fromLabel,
                        toId,
                        toLabel,
                        outputValue
                    )
                    saveNote = ""
                    savedRecently = true
                    scope.launch {
                        delay(1800)
                        savedRecently = false
                    }
                },
                noteTestTag = "general_save_note_input",
                saveTestTag = "general_save_entry_button"
            )
        }

        // All Equivalents Card
        SectionCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.allEquivalentsTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = c.onBackground
                )

                if (!isTemp) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        UnitGroup.entries.forEach { grp ->
                            val selected = groupFilter == grp
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (selected) c.chipActiveBg else c.surface)
                                    .clickable { groupFilter = grp }
                                    .testTag("unit_group_${grp.name.lowercase()}")
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = grp.chipLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                    color = if (selected) c.chipActiveText else c.onSurfaceSecondary
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (isTemp) {
                UnitConvertersData.TEMP_UNITS.forEachIndexed { index, unit ->
                    val valInUnit = UnitConvertersData.convertTemperature(effectiveNumeric, fromTemp.id, unit.id)
                    EquivalentRowItem(
                        label = "${unit.label} (${unit.symbol})",
                        subtitle = unit.note,
                        formattedValue = "${FormatUtils.formatNumber(valInUnit, precision)} ${unit.symbol}",
                        isTarget = unit.id == toTemp.id,
                        copied = copiedKey == unit.id,
                        onSelectTarget = { toId = unit.id },
                        onCopy = {
                            copyValue("${FormatUtils.formatPlainDecimal(valInUnit, 4)} ${unit.symbol}", unit.id)
                        }
                    )
                    if (index < UnitConvertersData.TEMP_UNITS.lastIndex) {
                        HorizontalDivider(color = c.borderSubtle, thickness = 1.dp)
                    }
                }
            } else {
                filteredLinearList.forEachIndexed { index, unit ->
                    val valInUnit = if (fromLinear != null) {
                        UnitConvertersData.convertLinear(effectiveNumeric, fromLinear, unit)
                    } else 0.0
                    val sub = buildString {
                        append(unit.group.label)
                        if (!unit.note.isNullOrBlank()) {
                            append(" · ")
                            append(unit.note)
                        }
                    }
                    EquivalentRowItem(
                        label = unit.label,
                        subtitle = sub,
                        formattedValue = FormatUtils.formatNumber(valInUnit, precision),
                        isTarget = unit.id == toId,
                        copied = copiedKey == unit.id,
                        onSelectTarget = { toId = unit.id },
                        onCopy = {
                            copyValue(FormatUtils.formatPlainDecimal(valInUnit, 6), unit.id)
                        }
                    )
                    if (index < filteredLinearList.lastIndex) {
                        HorizontalDivider(color = c.borderSubtle, thickness = 1.dp)
                    }
                }
            }
        }
    }
}
