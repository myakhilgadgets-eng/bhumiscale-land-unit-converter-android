package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.foundation.border
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CustomUnitOverride
import com.example.data.LandUnitsData
import com.example.data.LocalizedStrings
import com.example.ui.ReloadRequest
import com.example.ui.components.ConvertedResultBox
import com.example.ui.components.CostBreakdown
import com.example.ui.components.CostEstimatorSection
import com.example.ui.components.DropdownOption
import com.example.ui.components.EquivalentRowItem
import com.example.ui.components.IrregularPlotCard
import com.example.ui.components.MonoNumberField
import com.example.ui.components.PlotScaleVisualizer
import com.example.ui.components.PrecisionSelector
import com.example.ui.components.QuickPresetRow
import com.example.ui.components.SaveEntryBar
import com.example.ui.components.SectionCard
import com.example.ui.components.StateComparisonTable
import com.example.ui.components.SwapUnitsButton
import com.example.ui.components.UnitDropdownSelector
import com.example.ui.theme.BhumiTheme
import com.example.ui.theme.IbmPlexMono
import com.example.utils.FormatUtils
import com.example.utils.IrregularPlotMath
import com.example.utils.PlotReportData
import com.example.utils.ReportExporter
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.max

@Composable
fun LandConverterScreen(
    stateId: String,
    precision: Int,
    customOverrides: Map<String, CustomUnitOverride>,
    strings: LocalizedStrings,
    reloadRequest: ReloadRequest?,
    onReloadConsumed: () -> Unit,
    onStateChange: (String) -> Unit,
    onOpenCustomRatio: () -> Unit,
    onPrecisionChange: (Int) -> Unit,
    onShowMessage: (String) -> Unit,
    onSaveEntry: (
        label: String,
        stateId: String,
        stateName: String,
        inputValue: Double,
        fromUnitId: String,
        fromUnitLabel: String,
        toUnitId: String,
        toUnitLabel: String,
        outputValue: Double,
        ratePerFromUnit: Double?,
        totalPrice: Double?
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = BhumiTheme.colors
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    val baseState = remember(stateId) { LandUnitsData.getStateById(stateId) }
    val activeState = remember(baseState, customOverrides) {
        LandUnitsData.applyOverrides(baseState, customOverrides)
    }
    val activeStateOverrideCount = remember(baseState.id, customOverrides) {
        customOverrides.values.count { it.stateId == baseState.id }
    }
    val taxPreset = remember(baseState.id) { LandUnitsData.getTaxPresetForState(baseState.id) }
    val defaultCompound = remember(activeState.id) { LandUnitsData.getCompoundDefaultUnits(activeState) }

    var inputMode by rememberSaveable { mutableStateOf("area") } // "area" | "dimensions" | "irregular" | "compound"
    var fromUnitId by rememberSaveable { mutableStateOf(activeState.defaultFrom) }
    var toUnitId by rememberSaveable { mutableStateOf(activeState.defaultTo) }
    var areaText by rememberSaveable { mutableStateOf("1") }

    // Dimensions mode
    var lengthText by rememberSaveable { mutableStateOf("60") }
    var widthText by rememberSaveable { mutableStateOf("40") }
    var dimUnitId by rememberSaveable { mutableStateOf("ft") }

    // Irregular 4-sided mode
    var sideAText by rememberSaveable { mutableStateOf("60") }
    var sideBText by rememberSaveable { mutableStateOf("45") }
    var sideCText by rememberSaveable { mutableStateOf("52") }
    var sideDText by rememberSaveable { mutableStateOf("40") }
    var diagonalText by rememberSaveable { mutableStateOf("") }
    var irregularUnitId by rememberSaveable { mutableStateOf("ft") }

    // Mixed / Compound mode (3 unit slots)
    var compVal1 by rememberSaveable { mutableStateOf("1") }
    var compVal2 by rememberSaveable { mutableStateOf("10") }
    var compVal3 by rememberSaveable { mutableStateOf("0") }
    var compUnit1Id by rememberSaveable { mutableStateOf(defaultCompound.first) }
    var compUnit2Id by rememberSaveable { mutableStateOf(defaultCompound.second) }
    var compUnit3Id by rememberSaveable { mutableStateOf(defaultCompound.third) }

    // Optional valuation estimator + taxes/brokerage
    var showCostEstimator by rememberSaveable { mutableStateOf(false) }
    var includeCharges by rememberSaveable { mutableStateOf(false) }
    var rateText by rememberSaveable { mutableStateOf("") }
    var stampDutyText by rememberSaveable { mutableStateOf(FormatUtils.formatPlainDecimal(taxPreset.stampDutyPct, 2)) }
    var registrationText by rememberSaveable { mutableStateOf(FormatUtils.formatPlainDecimal(taxPreset.registrationPct, 2)) }
    var brokerageText by rememberSaveable { mutableStateOf("0") }
    var extraFeeText by rememberSaveable { mutableStateOf("0") }

    // Note & feedback
    var saveNote by rememberSaveable { mutableStateOf("") }
    var savedRecently by remember { mutableStateOf(false) }
    var copiedKey by remember { mutableStateOf<String?>(null) }

    // Keep selected units valid when switching states
    LaunchedEffect(activeState.id) {
        val validIds = activeState.units.map { it.id }.toSet()
        if (fromUnitId !in validIds) fromUnitId = activeState.defaultFrom
        if (toUnitId !in validIds) toUnitId = activeState.defaultTo
        val defaults = LandUnitsData.getCompoundDefaultUnits(activeState)
        if (compUnit1Id !in validIds) compUnit1Id = defaults.first
        if (compUnit2Id !in validIds) compUnit2Id = defaults.second
        if (compUnit3Id !in validIds) compUnit3Id = defaults.third
    }

    // Handle reload from SavedEntriesSheet
    LaunchedEffect(reloadRequest?.token) {
        val req = reloadRequest ?: return@LaunchedEffect
        val entry = req.entry
        if (entry.kind == "land") {
            inputMode = "area"
            areaText = FormatUtils.formatPlainDecimal(entry.inputValue, 4)
            fromUnitId = entry.fromUnitId
            toUnitId = entry.toUnitId
            saveNote = entry.label
            val rate = entry.ratePerFromUnit
            if (rate != null && rate > 0.0) {
                showCostEstimator = true
                rateText = FormatUtils.formatPlainDecimal(rate, 2)
            }
            onReloadConsumed()
        }
    }

    val fromUnit = remember(activeState, fromUnitId) {
        activeState.units.find { it.id == fromUnitId } ?: activeState.units.first()
    }
    val toUnit = remember(activeState, toUnitId) {
        activeState.units.find { it.id == toUnitId }
            ?: activeState.units.getOrNull(1)
            ?: activeState.units.first()
    }

    val compUnit1 = remember(activeState, compUnit1Id) {
        activeState.units.find { it.id == compUnit1Id } ?: activeState.units.first()
    }
    val compUnit2 = remember(activeState, compUnit2Id) {
        activeState.units.find { it.id == compUnit2Id } ?: activeState.units.getOrNull(1) ?: activeState.units.first()
    }
    val compUnit3 = remember(activeState, compUnit3Id) {
        activeState.units.find { it.id == compUnit3Id } ?: activeState.units.last()
    }

    val dimUnit = remember(dimUnitId) {
        LandUnitsData.DIMENSION_LENGTH_UNITS.find { it.id == dimUnitId }
            ?: LandUnitsData.DIMENSION_LENGTH_UNITS.first()
    }
    val irrUnit = remember(irregularUnitId) {
        LandUnitsData.DIMENSION_LENGTH_UNITS.find { it.id == irregularUnitId }
            ?: LandUnitsData.DIMENSION_LENGTH_UNITS.first()
    }

    val lengthFt = max(0.0, FormatUtils.parseNumericInput(lengthText) * dimUnit.toFeet)
    val widthFt = max(0.0, FormatUtils.parseNumericInput(widthText) * dimUnit.toFeet)
    val areaInputVal = max(0.0, FormatUtils.parseNumericInput(areaText))

    val sideAFt = max(0.0, FormatUtils.parseNumericInput(sideAText) * irrUnit.toFeet)
    val sideBFt = max(0.0, FormatUtils.parseNumericInput(sideBText) * irrUnit.toFeet)
    val sideCFt = max(0.0, FormatUtils.parseNumericInput(sideCText) * irrUnit.toFeet)
    val sideDFt = max(0.0, FormatUtils.parseNumericInput(sideDText) * irrUnit.toFeet)
    val diagonalFt = diagonalText.trim()
        .takeIf { it.isNotEmpty() }
        ?.let { FormatUtils.parseNumericInput(it) * irrUnit.toFeet }
        ?.takeIf { it > 0.0 }
    val irregularResult = remember(sideAFt, sideBFt, sideCFt, sideDFt, diagonalFt) {
        IrregularPlotMath.calculate(sideAFt, sideBFt, sideCFt, sideDFt, diagonalFt)
    }

    val c1 = max(0.0, FormatUtils.parseNumericInput(compVal1))
    val c2 = max(0.0, FormatUtils.parseNumericInput(compVal2))
    val c3 = max(0.0, FormatUtils.parseNumericInput(compVal3))

    val totalSqFt = when (inputMode) {
        "area" -> areaInputVal * fromUnit.toSqFt
        "dimensions" -> lengthFt * widthFt
        "irregular" -> irregularResult.areaSqFt
        else -> (c1 * compUnit1.toSqFt) + (c2 * compUnit2.toSqFt) + (c3 * compUnit3.toSqFt)
    }

    val effectiveInputValue = if (inputMode == "area") {
        areaInputVal
    } else {
        totalSqFt / fromUnit.toSqFt
    }

    val outputValue = if (inputMode == "area") {
        LandUnitsData.convertLandArea(areaInputVal, fromUnit, toUnit)
    } else {
        totalSqFt / toUnit.toSqFt
    }

    val compoundBreakdown = remember(totalSqFt, compUnit1, compUnit2, compUnit3) {
        LandUnitsData.computeCompoundBreakdown(
            totalSqFt = totalSqFt,
            slotUnits = listOf(compUnit1, compUnit2, compUnit3)
        )
    }
    val breakdownText = remember(compoundBreakdown) {
        if (compoundBreakdown.isEmpty()) null
        else compoundBreakdown.joinToString(" · ") { (unit, amount) ->
            "${FormatUtils.formatNumber(amount, 2)} ${unit.shortLabel}"
        }
    }

    val unitRatio = fromUnit.toSqFt / toUnit.toSqFt
    val rateValue = max(0.0, FormatUtils.parseNumericInput(rateText))
    val basePlotCost = if (rateValue > 0.0) rateValue * effectiveInputValue else 0.0
    val stampPct = if (includeCharges) max(0.0, FormatUtils.parseNumericInput(stampDutyText)) else 0.0
    val regPct = if (includeCharges) max(0.0, FormatUtils.parseNumericInput(registrationText)) else 0.0
    val brokPct = if (includeCharges) max(0.0, FormatUtils.parseNumericInput(brokerageText)) else 0.0
    val extraFeeAmt = if (includeCharges) max(0.0, FormatUtils.parseNumericInput(extraFeeText)) else 0.0
    val costBreakdown = remember(basePlotCost, stampPct, regPct, brokPct, extraFeeAmt) {
        CostBreakdown(
            basePlotValue = basePlotCost,
            stampDutyPct = stampPct,
            stampDutyAmount = basePlotCost * stampPct / 100.0,
            registrationPct = regPct,
            registrationAmount = basePlotCost * regPct / 100.0,
            brokeragePct = brokPct,
            brokerageAmount = basePlotCost * brokPct / 100.0,
            extraFeeAmount = extraFeeAmt
        )
    }
    val totalCost = if (includeCharges) costBreakdown.grandTotal else costBreakdown.basePlotValue
    val perimeterFt = when (inputMode) {
        "dimensions" -> 2.0 * (lengthFt + widthFt)
        "irregular" -> irregularResult.perimeterFt
        else -> 0.0
    }

    fun buildInputSummary(): String = when (inputMode) {
        "area" -> "${FormatUtils.formatNumber(areaInputVal, 4)} ${fromUnit.label}"
        "dimensions" -> "$lengthText × $widthText ${dimUnit.id}"
        "irregular" -> buildString {
            append("$sideAText / $sideBText / $sideCText / $sideDText ${irrUnit.id}")
            if (irregularResult.isExact && diagonalText.isNotBlank()) {
                append(" (diag $diagonalText)")
            } else {
                append(" (approx.)")
            }
        }
        else -> listOf(
            c1 to compUnit1.shortLabel,
            c2 to compUnit2.shortLabel,
            c3 to compUnit3.shortLabel
        ).filter { it.first > 0.0 }
            .joinToString(" + ") { "${FormatUtils.formatNumber(it.first, 2)} ${it.second}" }
            .ifEmpty { "0 ${compUnit1.shortLabel}" }
    }

    fun buildReportData(): PlotReportData {
        val fallbackTitle = saveNote.trim().ifEmpty { "${activeState.name} Plot" }
        return PlotReportData(
            title = fallbackTitle,
            state = activeState,
            inputSummary = buildInputSummary(),
            totalSqFt = totalSqFt,
            primaryResultLabel = toUnit.shortLabel,
            primaryResultValue = FormatUtils.formatNumber(outputValue, precision),
            precision = precision,
            breakdownText = if (totalSqFt > 0.0) breakdownText else null,
            perimeterText = if (perimeterFt > 0.0) {
                "${FormatUtils.formatNumber(perimeterFt, 2)} ft (${FormatUtils.formatNumber(perimeterFt * 0.3048, 2)} m)"
            } else null,
            ratePerUnit = if (rateValue > 0.0) rateValue else null,
            rateUnitLabel = fromUnit.label,
            totalPrice = if (totalCost > 0.0) totalCost else null,
            costBreakdown = if (includeCharges && costBreakdown.hasExtras) costBreakdown else null
        )
    }

    fun selectState(nextId: String) {
        val next = LandUnitsData.getStateById(nextId)
        onStateChange(next.id)
        fromUnitId = next.defaultFrom
        toUnitId = next.defaultTo
        val defaults = LandUnitsData.getCompoundDefaultUnits(next)
        compUnit1Id = defaults.first
        compUnit2Id = defaults.second
        compUnit3Id = defaults.third
        val preset = LandUnitsData.getTaxPresetForState(next.id)
        stampDutyText = FormatUtils.formatPlainDecimal(preset.stampDutyPct, 2)
        registrationText = FormatUtils.formatPlainDecimal(preset.registrationPct, 2)
    }

    fun copyValue(text: String, key: String) {
        clipboard.setText(AnnotatedString(text))
        copiedKey = key
        scope.launch {
            delay(1500)
            if (copiedKey == key) copiedKey = null
        }
    }

    val unitOptions = remember(activeState) {
        activeState.units.map { u ->
            DropdownOption(
                id = u.id,
                title = "${u.label} (${u.shortLabel})",
                subtitle = u.note
            )
        }
    }

    val stateOptions = remember {
        LandUnitsData.STATE_PROFILES.map { s ->
            DropdownOption(
                id = s.id,
                title = "${s.name} — ${s.region}",
                subtitle = s.bighaNote
            )
        }
    }

    val dimUnitOptions = remember {
        LandUnitsData.DIMENSION_LENGTH_UNITS.map { d ->
            DropdownOption(id = d.id, title = d.label)
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Intro & State Selector
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = strings.landTitle,
                style = MaterialTheme.typography.headlineLarge,
                color = c.onBackground
            )
            Text(
                text = strings.landSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = c.onSurfaceSecondary
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = c.onSurfaceSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = strings.stateSelectorLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = c.onSurfaceSecondary
                    )
                }

                // Custom district ratio button
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (activeStateOverrideCount > 0) c.rowHighlight else c.surfaceSubtle)
                        .border(
                            1.dp,
                            if (activeStateOverrideCount > 0) c.primaryAccent.copy(alpha = 0.45f) else c.border,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable(onClick = onOpenCustomRatio)
                        .testTag("open_custom_ratio_button")
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Tune,
                        contentDescription = null,
                        tint = if (activeStateOverrideCount > 0) c.resultText else c.primaryAccent,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (activeStateOverrideCount > 0) {
                            "${strings.customRatioButton} ($activeStateOverrideCount)"
                        } else {
                            strings.customRatioButton
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (activeStateOverrideCount > 0) c.resultText else c.onBackground,
                        maxLines = 1
                    )
                }
            }

            UnitDropdownSelector(
                selectedLabel = "${activeState.name} — ${activeState.region}",
                options = stateOptions,
                selectedId = activeState.id,
                onSelect = ::selectState,
                contentDescriptionLabel = strings.stateSelectorLabel,
                testTag = "state_dropdown_selector"
            )
        }

        // Quick State Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            LandUnitsData.FEATURED_STATE_IDS.forEach { id ->
                val st = LandUnitsData.getStateById(id)
                val active = stateId == id
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (active) c.primaryButton else c.surfaceSubtle)
                        .clickable { selectState(id) }
                        .testTag("quick_state_$id")
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = st.name,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) Color.White else c.onBackground,
                        maxLines = 1
                    )
                }
            }
        }

        // Active state summary note
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = c.onBackground)) {
                    append("${activeState.name}: ")
                }
                withStyle(SpanStyle(color = c.onSurfaceSecondary)) {
                    append(activeState.summary)
                }
            },
            style = MaterialTheme.typography.bodySmall
        )

        // Primary Converter Card
        SectionCard {
            // Mode tabs (4 modes: Area | L × W | 4-Side | Mixed)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(c.surfaceMuted)
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                ModeTab(
                    label = strings.modeArea,
                    selected = inputMode == "area",
                    onClick = { inputMode = "area" },
                    testTag = "mode_area_tab",
                    modifier = Modifier.weight(1f)
                )
                ModeTab(
                    label = strings.modeDimensions,
                    selected = inputMode == "dimensions",
                    onClick = { inputMode = "dimensions" },
                    testTag = "mode_dimensions_tab",
                    modifier = Modifier.weight(1f)
                )
                ModeTab(
                    label = strings.modeIrregular,
                    selected = inputMode == "irregular",
                    onClick = { inputMode = "irregular" },
                    testTag = "mode_irregular_tab",
                    modifier = Modifier.weight(1f)
                )
                ModeTab(
                    label = strings.modeCompound,
                    selected = inputMode == "compound",
                    onClick = { inputMode = "compound" },
                    testTag = "mode_compound_tab",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PrecisionSelector(
                    precision = precision,
                    onPrecisionChange = onPrecisionChange,
                    label = strings.decimalsLabel
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            HorizontalDivider(color = c.borderSubtle)
            Spacer(modifier = Modifier.height(16.dp))

            when (inputMode) {
                "area" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = strings.fromValueLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = c.onSurfaceSecondary
                        )
                        MonoNumberField(
                            value = areaText,
                            onValueChange = { areaText = it },
                            placeholder = "Enter area",
                            testTag = "land_area_input"
                        )
                        UnitDropdownSelector(
                            selectedLabel = "${fromUnit.label} (${fromUnit.shortLabel})",
                            options = unitOptions,
                            selectedId = fromUnit.id,
                            onSelect = { fromUnitId = it },
                            contentDescriptionLabel = "From land unit",
                            testTag = "land_from_unit_selector"
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            SwapUnitsButton(
                                onClick = {
                                    val nextFrom = toUnit.id
                                    val nextTo = fromUnit.id
                                    fromUnitId = nextFrom
                                    toUnitId = nextTo
                                },
                                testTag = "land_swap_button"
                            )
                        }

                        Text(
                            text = strings.convertedResultLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = c.onSurfaceSecondary
                        )
                        ConvertedResultBox(
                            formattedValue = FormatUtils.formatNumber(outputValue, precision),
                            copied = copiedKey == "primary",
                            onCopy = {
                                copyValue(FormatUtils.formatPlainDecimal(outputValue, 6), "primary")
                            },
                            copyTestTag = "land_copy_primary"
                        )
                        UnitDropdownSelector(
                            selectedLabel = "${toUnit.label} (${toUnit.shortLabel})",
                            options = unitOptions,
                            selectedId = toUnit.id,
                            onSelect = { toUnitId = it },
                            contentDescriptionLabel = "To land unit",
                            testTag = "land_to_unit_selector"
                        )
                    }
                }

                "dimensions" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = strings.plotLengthLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = c.onSurfaceSecondary
                                )
                                MonoNumberField(
                                    value = lengthText,
                                    onValueChange = { lengthText = it },
                                    placeholder = "60",
                                    testTag = "plot_length_input"
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = strings.plotWidthLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = c.onSurfaceSecondary
                                )
                                MonoNumberField(
                                    value = widthText,
                                    onValueChange = { widthText = it },
                                    placeholder = "40",
                                    testTag = "plot_width_input"
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = strings.measureUnitLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = c.onSurfaceSecondary
                            )
                            UnitDropdownSelector(
                                selectedLabel = dimUnit.label,
                                options = dimUnitOptions,
                                selectedId = dimUnit.id,
                                onSelect = { dimUnitId = it },
                                contentDescriptionLabel = strings.measureUnitLabel,
                                testTag = "dimension_unit_selector"
                            )
                        }

                        ResultSummaryCard(
                            label = strings.calculatedAreaLabel,
                            primaryValue = "${FormatUtils.formatNumber(outputValue, precision)} ${toUnit.shortLabel}",
                            subline = "${FormatUtils.formatNumber(totalSqFt, 2)} sq ft · ${FormatUtils.formatNumber(totalSqFt / LandUnitsData.SQFT_PER_SQM, 2)} sq m",
                            breakdownTitle = null,
                            breakdownText = null,
                            selectedLabel = "${toUnit.label} (${toUnit.shortLabel})",
                            unitOptions = unitOptions,
                            selectedId = toUnit.id,
                            onSelectUnit = { toUnitId = it }
                        )
                    }
                }

                "irregular" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        IrregularPlotCard(
                            sideAText = sideAText,
                            onSideAChange = { sideAText = it },
                            sideBText = sideBText,
                            onSideBChange = { sideBText = it },
                            sideCText = sideCText,
                            onSideCChange = { sideCText = it },
                            sideDText = sideDText,
                            onSideDChange = { sideDText = it },
                            diagonalText = diagonalText,
                            onDiagonalChange = { diagonalText = it },
                            measureUnitLabel = irrUnit.label,
                            measureUnitId = irrUnit.id,
                            measureUnitOptions = dimUnitOptions,
                            onSelectMeasureUnit = { irregularUnitId = it },
                            northFt = sideAFt,
                            eastFt = sideBFt,
                            southFt = sideCFt,
                            westFt = sideDFt,
                            diagonalFt = diagonalFt,
                            result = irregularResult,
                            strings = strings
                        )

                        if (irregularResult.hasAllSides && !irregularResult.isInvalidDiagonal) {
                            ResultSummaryCard(
                                label = strings.calculatedAreaLabel,
                                primaryValue = "${FormatUtils.formatNumber(outputValue, precision)} ${toUnit.shortLabel}",
                                subline = "${FormatUtils.formatNumber(totalSqFt, 2)} sq ft · ${FormatUtils.formatNumber(totalSqFt / LandUnitsData.SQFT_PER_SQM, 2)} sq m",
                                breakdownTitle = strings.compoundBreakdownTitle,
                                breakdownText = breakdownText,
                                selectedLabel = "${toUnit.label} (${toUnit.shortLabel})",
                                unitOptions = unitOptions,
                                selectedId = toUnit.id,
                                onSelectUnit = { toUnitId = it }
                            )
                        }
                    }
                }

                else -> {
                    // Mixed / Compound unit input mode
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = strings.compoundHelper,
                            style = MaterialTheme.typography.bodySmall,
                            color = c.onSurfaceSecondary
                        )

                        CompoundSlotRow(
                            slotLabel = strings.compoundSlotLabel(1),
                            valueText = compVal1,
                            onValueChange = { compVal1 = it },
                            unitLabel = compUnit1.shortLabel,
                            selectedUnitId = compUnit1.id,
                            options = unitOptions,
                            onSelectUnit = { compUnit1Id = it },
                            testTagPrefix = "compound_slot_1"
                        )
                        CompoundSlotRow(
                            slotLabel = strings.compoundSlotLabel(2),
                            valueText = compVal2,
                            onValueChange = { compVal2 = it },
                            unitLabel = compUnit2.shortLabel,
                            selectedUnitId = compUnit2.id,
                            options = unitOptions,
                            onSelectUnit = { compUnit2Id = it },
                            testTagPrefix = "compound_slot_2"
                        )
                        CompoundSlotRow(
                            slotLabel = strings.compoundSlotLabel(3),
                            valueText = compVal3,
                            onValueChange = { compVal3 = it },
                            unitLabel = compUnit3.shortLabel,
                            selectedUnitId = compUnit3.id,
                            options = unitOptions,
                            onSelectUnit = { compUnit3Id = it },
                            testTagPrefix = "compound_slot_3"
                        )

                        ResultSummaryCard(
                            label = strings.calculatedAreaLabel,
                            primaryValue = "${FormatUtils.formatNumber(outputValue, precision)} ${toUnit.shortLabel}",
                            subline = "${FormatUtils.formatNumber(totalSqFt, 2)} sq ft · ${FormatUtils.formatNumber(totalSqFt / LandUnitsData.SQFT_PER_SQM, 2)} sq m",
                            breakdownTitle = strings.compoundBreakdownTitle,
                            breakdownText = breakdownText,
                            selectedLabel = "${toUnit.label} (${toUnit.shortLabel})",
                            unitOptions = unitOptions,
                            selectedId = toUnit.id,
                            onSelectUnit = { toUnitId = it }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Quick presets or perimeter + exact unit ratio
            when (inputMode) {
                "area" -> {
                    QuickPresetRow(
                        presets = listOf("0.5", "1", "2", "5", "10", "40"),
                        onSelect = { areaText = it },
                        label = strings.quickLabel,
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    )
                }
                "dimensions", "irregular" -> {
                    if (perimeterFt > 0.0) {
                        Text(
                            text = "${strings.perimeterLabel}: ${FormatUtils.formatNumber(perimeterFt, 2)} ft (${FormatUtils.formatNumber(perimeterFt * 0.3048, 2)} m)",
                            style = TextStyle(
                                fontFamily = IbmPlexMono,
                                fontSize = 12.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = c.onSurfaceSecondary
                        )
                    }
                }
                else -> {
                    if (!breakdownText.isNullOrBlank()) {
                        Text(
                            text = "${strings.compoundBreakdownTitle}: $breakdownText",
                            style = TextStyle(
                                fontFamily = IbmPlexMono,
                                fontSize = 12.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = c.resultText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "1 ${fromUnit.shortLabel} = ${FormatUtils.formatExactFactor(unitRatio)} ${toUnit.shortLabel}",
                style = TextStyle(
                    fontFamily = IbmPlexMono,
                    fontSize = 12.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = c.onSurfaceSecondary
            )

            // Optional Price Estimator + Stamp Duty, Registration & Brokerage
            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = c.borderSubtle)
            Spacer(modifier = Modifier.height(4.dp))

            CostEstimatorSection(
                expanded = showCostEstimator,
                onToggleExpanded = { showCostEstimator = !showCostEstimator },
                includeCharges = includeCharges,
                onToggleIncludeCharges = { includeCharges = !includeCharges },
                rateText = rateText,
                onRateChange = { rateText = it },
                stampDutyText = stampDutyText,
                onStampDutyChange = { stampDutyText = it },
                registrationText = registrationText,
                onRegistrationChange = { registrationText = it },
                brokerageText = brokerageText,
                onBrokerageChange = { brokerageText = it },
                extraFeeText = extraFeeText,
                onExtraFeeChange = { extraFeeText = it },
                stateName = activeState.name,
                taxPreset = taxPreset,
                onApplyStatePreset = {
                    stampDutyText = FormatUtils.formatPlainDecimal(taxPreset.stampDutyPct, 2)
                    registrationText = FormatUtils.formatPlainDecimal(taxPreset.registrationPct, 2)
                },
                fromUnitLabel = fromUnit.label,
                totalSqFt = totalSqFt,
                breakdown = costBreakdown,
                strings = strings
            )

            // Share & PDF Report quick actions
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = c.borderSubtle)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val summary = ReportExporter.formatLandWhatsAppSummary(buildReportData())
                        ReportExporter.shareTextSummary(context, "BhumiScale Plot Summary", summary)
                    },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, c.border),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("land_share_summary_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = null,
                        tint = c.primaryAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.shareSummary,
                        style = MaterialTheme.typography.labelLarge,
                        color = c.onBackground,
                        maxLines = 1
                    )
                }

                OutlinedButton(
                    onClick = {
                        val ok = ReportExporter.exportLandReportPdf(context, buildReportData())
                        if (!ok) {
                            onShowMessage(strings.pdfShareError)
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, c.border),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("land_export_pdf_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.PictureAsPdf,
                        contentDescription = null,
                        tint = c.primaryAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.exportPdf,
                        style = MaterialTheme.typography.labelLarge,
                        color = c.onBackground,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Save Entry Bar
            SaveEntryBar(
                noteText = saveNote,
                onNoteChange = { saveNote = it },
                placeholder = strings.noteHintLand,
                savedRecently = savedRecently,
                saveLabel = strings.saveEntry,
                savedLabel = strings.savedConfirmation,
                onSave = {
                    val fallbackLabel = when (inputMode) {
                        "dimensions" -> "$lengthText×$widthText ${dimUnit.id} plot"
                        "irregular" -> "4-side ${sideAText}/${sideBText}/${sideCText}/${sideDText} ${irrUnit.id}"
                        "compound" -> buildInputSummary()
                        else -> "${FormatUtils.formatNumber(effectiveInputValue, 2)} ${fromUnit.shortLabel} plot"
                    }
                    val finalLabel = saveNote.trim().ifEmpty { fallbackLabel }
                    onSaveEntry(
                        finalLabel,
                        activeState.id,
                        activeState.name,
                        effectiveInputValue,
                        fromUnit.id,
                        fromUnit.label,
                        toUnit.id,
                        toUnit.label,
                        outputValue,
                        if (rateValue > 0.0) rateValue else null,
                        if (totalCost > 0.0) totalCost else null
                    )
                    saveNote = ""
                    savedRecently = true
                    scope.launch {
                        delay(1800)
                        savedRecently = false
                    }
                },
                noteTestTag = "land_save_note_input",
                saveTestTag = "land_save_entry_button"
            )
        }

        // All Equivalents + Plot Scale Visualizer Card
        SectionCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.allStateEquivalentsTitle(activeState.name),
                    style = MaterialTheme.typography.titleSmall,
                    color = c.onBackground,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${FormatUtils.formatNumber(totalSqFt, 2)} sq ft",
                    style = TextStyle(
                        fontFamily = IbmPlexMono,
                        fontSize = 12.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = c.onSurfaceTertiary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            activeState.units.forEachIndexed { index, unit ->
                val valInUnit = totalSqFt / unit.toSqFt
                EquivalentRowItem(
                    label = unit.label,
                    subtitle = unit.note,
                    formattedValue = FormatUtils.formatNumber(valInUnit, precision),
                    isTarget = unit.id == toUnit.id,
                    copied = copiedKey == unit.id,
                    onSelectTarget = { toUnitId = unit.id },
                    onCopy = { copyValue(FormatUtils.formatPlainDecimal(valInUnit, 6), unit.id) }
                )
                if (index < activeState.units.lastIndex) {
                    HorizontalDivider(color = c.borderSubtle, thickness = 1.dp)
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            PlotScaleVisualizer(
                sqFt = totalSqFt,
                widthFt = widthFt,
                lengthFt = lengthFt,
                isDimensionsMode = inputMode == "dimensions",
                strings = strings
            )
        }

        // State-wise Reference Comparison Table
        StateComparisonTable(
            activeStateId = stateId,
            customOverrides = customOverrides,
            onSelectState = ::selectState,
            strings = strings
        )
    }
}

@Composable
private fun CompoundSlotRow(
    slotLabel: String,
    valueText: String,
    onValueChange: (String) -> Unit,
    unitLabel: String,
    selectedUnitId: String,
    options: List<DropdownOption>,
    onSelectUnit: (String) -> Unit,
    testTagPrefix: String
) {
    val c = BhumiTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MonoNumberField(
            value = valueText,
            onValueChange = onValueChange,
            placeholder = "0",
            testTag = "${testTagPrefix}_input",
            modifier = Modifier.weight(0.95f)
        )
        UnitDropdownSelector(
            selectedLabel = unitLabel,
            options = options,
            selectedId = selectedUnitId,
            onSelect = onSelectUnit,
            contentDescriptionLabel = slotLabel,
            testTag = "${testTagPrefix}_unit",
            modifier = Modifier.weight(1.15f)
        )
    }
}

@Composable
private fun ResultSummaryCard(
    label: String,
    primaryValue: String,
    subline: String,
    breakdownTitle: String?,
    breakdownText: String?,
    selectedLabel: String,
    unitOptions: List<DropdownOption>,
    selectedId: String,
    onSelectUnit: (String) -> Unit
) {
    val c = BhumiTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(c.surfaceHighlight)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = c.resultText.copy(alpha = 0.85f)
        )
        Text(
            text = primaryValue,
            style = TextStyle(
                fontFamily = IbmPlexMono,
                fontWeight = FontWeight.SemiBold,
                fontSize = 22.sp,
                color = c.resultText,
                fontFeatureSettings = "tnum"
            )
        )
        Text(
            text = subline,
            style = MaterialTheme.typography.bodySmall,
            color = c.resultText.copy(alpha = 0.82f)
        )
        if (!breakdownTitle.isNullOrBlank() && !breakdownText.isNullOrBlank()) {
            Text(
                text = "$breakdownTitle: $breakdownText",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = c.onBackground
            )
        }
        UnitDropdownSelector(
            selectedLabel = selectedLabel,
            options = unitOptions,
            selectedId = selectedId,
            onSelect = onSelectUnit,
            contentDescriptionLabel = "Target display unit",
            testTag = "summary_target_unit_selector"
        )
    }
}

@Composable
private fun ModeTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val c = BhumiTheme.colors
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 38.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(if (selected) c.surface else Color.Transparent)
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = if (selected) c.onBackground else c.onSurfaceSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
