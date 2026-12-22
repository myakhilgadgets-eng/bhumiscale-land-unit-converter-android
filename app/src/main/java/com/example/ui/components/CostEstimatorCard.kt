package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.LocalizedStrings
import com.example.data.StateTaxPreset
import com.example.ui.theme.BhumiTheme
import com.example.ui.theme.IbmPlexMono
import com.example.utils.FormatUtils

data class CostBreakdown(
    val basePlotValue: Double,
    val stampDutyPct: Double,
    val stampDutyAmount: Double,
    val registrationPct: Double,
    val registrationAmount: Double,
    val brokeragePct: Double,
    val brokerageAmount: Double,
    val extraFeeAmount: Double
) {
    val totalCharges: Double get() = stampDutyAmount + registrationAmount + brokerageAmount + extraFeeAmount
    val grandTotal: Double get() = basePlotValue + totalCharges
    val hasExtras: Boolean get() = totalCharges > 0.0
}

@Composable
fun CostEstimatorSection(
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    includeCharges: Boolean,
    onToggleIncludeCharges: () -> Unit,
    rateText: String,
    onRateChange: (String) -> Unit,
    stampDutyText: String,
    onStampDutyChange: (String) -> Unit,
    registrationText: String,
    onRegistrationChange: (String) -> Unit,
    brokerageText: String,
    onBrokerageChange: (String) -> Unit,
    extraFeeText: String,
    onExtraFeeChange: (String) -> Unit,
    stateName: String,
    taxPreset: StateTaxPreset,
    onApplyStatePreset: () -> Unit,
    fromUnitLabel: String,
    totalSqFt: Double,
    breakdown: CostBreakdown,
    strings: LocalizedStrings
) {
    val c = BhumiTheme.colors

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(6.dp))
                .clickable(onClick = onToggleExpanded)
                .testTag("toggle_price_estimator")
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = if (expanded) strings.hidePriceEstimator else strings.showPriceEstimator,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = c.primaryAccent
            )
        }

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = strings.ratePerUnitLabel(fromUnitLabel),
                    style = MaterialTheme.typography.labelMedium,
                    color = c.onSurfaceSecondary
                )
                MonoNumberField(
                    value = rateText,
                    onValueChange = onRateChange,
                    placeholder = stringResource(R.string.rate_hint),
                    testTag = "price_rate_input"
                )

                if (breakdown.basePlotValue > 0.0) {
                    // Toggle taxes & brokerage section
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (includeCharges) c.rowHighlight else c.surfaceSubtle)
                                .border(
                                    1.dp,
                                    if (includeCharges) c.primaryAccent.copy(alpha = 0.45f) else c.border,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable(onClick = onToggleIncludeCharges)
                                .testTag("toggle_charges_button")
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (includeCharges) strings.hideTaxesCharges else strings.showTaxesCharges,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (includeCharges) c.resultText else c.onSurfaceSecondary
                            )
                        }

                        if (includeCharges) {
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onApplyStatePreset)
                                    .testTag("apply_state_tax_preset")
                                    .padding(horizontal = 8.dp, vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${taxPreset.stampDutyPct}% / ${taxPreset.registrationPct}%",
                                    style = TextStyle(
                                        fontFamily = IbmPlexMono,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = c.primaryAccent
                                    )
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = includeCharges) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(c.surfaceMuted)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = strings.taxEstimateNote(stateName),
                                style = MaterialTheme.typography.bodySmall,
                                color = c.onSurfaceTertiary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CompactChargeField(
                                    label = strings.stampDutyLabel,
                                    value = stampDutyText,
                                    onValueChange = onStampDutyChange,
                                    placeholder = "${taxPreset.stampDutyPct}",
                                    testTag = "stamp_duty_input",
                                    modifier = Modifier.weight(1f)
                                )
                                CompactChargeField(
                                    label = strings.registrationLabel,
                                    value = registrationText,
                                    onValueChange = onRegistrationChange,
                                    placeholder = "${taxPreset.registrationPct}",
                                    testTag = "registration_fee_input",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CompactChargeField(
                                    label = strings.brokerageLabel,
                                    value = brokerageText,
                                    onValueChange = onBrokerageChange,
                                    placeholder = "2",
                                    testTag = "brokerage_input",
                                    modifier = Modifier.weight(1f)
                                )
                                CompactChargeField(
                                    label = strings.extraFeeLabel,
                                    value = extraFeeText,
                                    onValueChange = onExtraFeeChange,
                                    placeholder = "0",
                                    testTag = "extra_fee_input",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Receipt Summary Box
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(c.surfaceSubtle)
                            .border(1.dp, c.borderSubtle, RoundedCornerShape(12.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (includeCharges && breakdown.hasExtras) {
                            CostLineRow(strings.basePlotValueLabel, breakdown.basePlotValue)
                            if (breakdown.stampDutyAmount > 0.0) {
                                CostLineRow(
                                    "${strings.stampDutyShort} (${FormatUtils.formatPlainDecimal(breakdown.stampDutyPct, 2)}%)",
                                    breakdown.stampDutyAmount
                                )
                            }
                            if (breakdown.registrationAmount > 0.0) {
                                CostLineRow(
                                    "${strings.registrationShort} (${FormatUtils.formatPlainDecimal(breakdown.registrationPct, 2)}%)",
                                    breakdown.registrationAmount
                                )
                            }
                            if (breakdown.brokerageAmount > 0.0) {
                                CostLineRow(
                                    "${strings.brokerageShort} (${FormatUtils.formatPlainDecimal(breakdown.brokeragePct, 2)}%)",
                                    breakdown.brokerageAmount
                                )
                            }
                            if (breakdown.extraFeeAmount > 0.0) {
                                CostLineRow(strings.extraFeeShort, breakdown.extraFeeAmount)
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            HorizontalDivider(color = c.border)
                            Spacer(modifier = Modifier.height(2.dp))
                        }

                        val displayTotal = if (includeCharges) breakdown.grandTotal else breakdown.basePlotValue
                        Text(
                            text = "${if (includeCharges && breakdown.hasExtras) strings.grandTotalLabel else strings.estimatedTotalLabel} · ${FormatUtils.formatIndianShort(displayTotal)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.onSurfaceSecondary
                        )
                        Text(
                            text = FormatUtils.formatINR(displayTotal),
                            style = TextStyle(
                                fontFamily = IbmPlexMono,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 19.sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = c.resultText
                        )
                        if (totalSqFt > 0.0) {
                            val perSqFt = displayTotal / totalSqFt
                            Text(
                                text = "${FormatUtils.formatINR(perSqFt)} / sq ft" +
                                    if (includeCharges && breakdown.hasExtras) " (all-in)" else "",
                                style = TextStyle(
                                    fontFamily = IbmPlexMono,
                                    fontSize = 12.sp,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = c.onSurfaceSecondary
                            )
                        }
                    }
                } else {
                    Text(
                        text = strings.rateEmptyHelper,
                        style = MaterialTheme.typography.bodySmall,
                        color = c.onSurfaceTertiary
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactChargeField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val c = BhumiTheme.colors
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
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
private fun CostLineRow(label: String, amount: Double) {
    val c = BhumiTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = c.onSurfaceSecondary
        )
        Text(
            text = FormatUtils.formatINR(amount),
            style = TextStyle(
                fontFamily = IbmPlexMono,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = c.onBackground,
                fontFeatureSettings = "tnum"
            )
        )
    }
}
