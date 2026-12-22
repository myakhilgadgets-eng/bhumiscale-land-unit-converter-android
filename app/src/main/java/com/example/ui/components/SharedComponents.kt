package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.BhumiTheme
import com.example.ui.theme.IbmPlexMono
import com.example.ui.theme.PlusJakartaSans

@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val c = BhumiTheme.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = c.surface,
        border = BorderStroke(1.dp, c.border),
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            content()
        }
    }
}

@Composable
fun PrecisionSelector(
    precision: Int,
    onPrecisionChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    label: String = stringResource(R.string.decimals_label)
) {
    val c = BhumiTheme.colors
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = c.onSurfaceSecondary,
            modifier = Modifier.padding(end = 4.dp)
        )
        listOf(2, 4, 6).forEach { value ->
            val selected = precision == value
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (selected) c.chipActiveBg else c.surface)
                    .clickable(
                        role = Role.RadioButton,
                        onClick = { onPrecisionChange(value) }
                    )
                    .testTag("precision_$value")
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = value.toString(),
                    style = TextStyle(
                        fontFamily = IbmPlexMono,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = if (selected) c.chipActiveText else c.onSurfaceSecondary
                )
            }
        }
    }
}

@Composable
fun MonoNumberField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    allowNegative: Boolean = false,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val c = BhumiTheme.colors
    val keyboardType = if (allowNegative) KeyboardType.Text else KeyboardType.Decimal

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(c.surfaceMuted)
            .border(1.dp, c.borderInput, RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        BasicTextField(
            value = value,
            onValueChange = { next ->
                val filtered = next.filter { ch ->
                    ch.isDigit() || ch == '.' || ch == ',' || (allowNegative && ch == '-')
                }
                onValueChange(filtered)
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            textStyle = TextStyle(
                fontFamily = IbmPlexMono,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp,
                color = c.onBackground,
                fontFeatureSettings = "tnum"
            ),
            cursorBrush = SolidColor(c.primaryAccent),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag),
            decorationBox = { innerTextField ->
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = TextStyle(
                            fontFamily = IbmPlexMono,
                            fontSize = 16.sp,
                            color = c.onSurfaceTertiary
                        )
                    )
                }
                innerTextField()
            }
        )
    }
}

@Composable
fun ConvertedResultBox(
    formattedValue: String,
    copied: Boolean,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier,
    copyTestTag: String = "copy_primary_result"
) {
    val c = BhumiTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(c.surfaceHighlight)
            .border(1.dp, c.resultBorder, RoundedCornerShape(12.dp))
            .padding(start = 14.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = formattedValue,
            style = TextStyle(
                fontFamily = IbmPlexMono,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp,
                color = c.resultText,
                fontFeatureSettings = "tnum"
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        IconButton(
            onClick = onCopy,
            modifier = Modifier.testTag(copyTestTag)
        ) {
            Icon(
                imageVector = if (copied) Icons.Filled.Check else Icons.Filled.ContentCopy,
                contentDescription = stringResource(R.string.cd_copy_value),
                tint = c.resultText,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

data class DropdownOption(
    val id: String,
    val title: String,
    val subtitle: String? = null
)

@Composable
fun UnitDropdownSelector(
    selectedLabel: String,
    options: List<DropdownOption>,
    selectedId: String,
    onSelect: (String) -> Unit,
    contentDescriptionLabel: String,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val c = BhumiTheme.colors
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .semantics { contentDescription = contentDescriptionLabel }
                .testTag(testTag),
            shape = RoundedCornerShape(10.dp),
            color = c.surface,
            border = BorderStroke(1.dp, c.border),
            onClick = { expanded = true }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = selectedLabel,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = c.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = null,
                    tint = c.onSurfaceSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .background(c.surface)
                .widthIn(min = 220.dp, max = 320.dp)
                .heightIn(max = 360.dp)
        ) {
            options.forEach { option ->
                val isSelected = option.id == selectedId
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(
                                text = option.title,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                ),
                                color = if (isSelected) c.resultText else c.onBackground
                            )
                            if (!option.subtitle.isNullOrBlank()) {
                                Text(
                                    text = option.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = c.onSurfaceTertiary
                                )
                            }
                        }
                    },
                    onClick = {
                        expanded = false
                        onSelect(option.id)
                    },
                    modifier = Modifier.background(if (isSelected) c.rowHighlight else c.surface)
                )
            }
        }
    }
}

@Composable
fun SwapUnitsButton(
    onClick: () -> Unit,
    testTag: String = "swap_units_button",
    modifier: Modifier = Modifier
) {
    val c = BhumiTheme.colors
    Surface(
        modifier = modifier
            .size(48.dp)
            .testTag(testTag),
        shape = CircleShape,
        color = c.surfaceSubtle,
        border = BorderStroke(1.dp, c.border),
        onClick = onClick
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Filled.SwapHoriz,
                contentDescription = stringResource(R.string.cd_swap_units),
                tint = c.onBackground,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun QuickPresetRow(
    presets: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = stringResource(R.string.quick_label)
) {
    val c = BhumiTheme.colors
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = c.onSurfaceTertiary
        )
        presets.forEach { preset ->
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(6.dp))
                    .background(c.surfaceSubtle)
                    .clickable(onClick = { onSelect(preset) })
                    .padding(horizontal = 9.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = preset,
                    style = TextStyle(
                        fontFamily = IbmPlexMono,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = c.onBackground
                )
            }
        }
    }
}

@Composable
fun SaveEntryBar(
    noteText: String,
    onNoteChange: (String) -> Unit,
    placeholder: String,
    savedRecently: Boolean,
    onSave: () -> Unit,
    noteTestTag: String,
    saveTestTag: String,
    modifier: Modifier = Modifier,
    saveLabel: String = stringResource(R.string.save_entry),
    savedLabel: String = stringResource(R.string.saved_confirmation)
) {
    val c = BhumiTheme.colors
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(c.surfaceMuted)
                .border(1.dp, c.border, RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            BasicTextField(
                value = noteText,
                onValueChange = onNoteChange,
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = PlusJakartaSans,
                    fontSize = 14.sp,
                    color = c.onBackground
                ),
                cursorBrush = SolidColor(c.primaryAccent),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(noteTestTag),
                decorationBox = { inner ->
                    if (noteText.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodyMedium,
                            color = c.onSurfaceTertiary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    inner()
                }
            )
        }

        Button(
            onClick = onSave,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag(saveTestTag),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = c.primaryButton,
                contentColor = androidx.compose.ui.graphics.Color.White
            ),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Icon(
                imageVector = if (savedRecently) Icons.Filled.Check else Icons.Filled.Bookmark,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (savedRecently) savedLabel else saveLabel,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
fun EquivalentRowItem(
    label: String,
    subtitle: String?,
    formattedValue: String,
    isTarget: Boolean,
    copied: Boolean,
    onSelectTarget: () -> Unit,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = BhumiTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (isTarget) c.rowHighlight else c.surface)
            .clickable(onClick = onSelectTarget)
            .padding(start = 10.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (isTarget) FontWeight.SemiBold else FontWeight.Medium
                ),
                color = if (isTarget) c.resultText else c.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceTertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Text(
            text = formattedValue,
            style = TextStyle(
                fontFamily = IbmPlexMono,
                fontWeight = if (isTarget) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 13.sp,
                fontFeatureSettings = "tnum"
            ),
            color = if (isTarget) c.resultText else c.onBackground,
            maxLines = 1
        )
        IconButton(onClick = onCopy) {
            Icon(
                imageVector = if (copied) Icons.Filled.Check else Icons.Filled.ContentCopy,
                contentDescription = "Copy $label",
                tint = if (copied) c.resultText else c.onSurfaceTertiary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
