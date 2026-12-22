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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.LocalizedStrings
import com.example.data.SavedConversion
import com.example.ui.theme.BhumiTheme
import com.example.ui.theme.IbmPlexMono
import com.example.ui.theme.PlusJakartaSans
import com.example.utils.FormatUtils
import com.example.utils.ReportExporter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedEntriesSheet(
    entries: List<SavedConversion>,
    strings: LocalizedStrings,
    onDismiss: () -> Unit,
    onReloadEntry: (SavedConversion) -> Unit,
    onUpdateEntry: (id: String, newLabel: String, newRatePerFromUnit: Double?) -> Unit,
    onDelete: (String) -> Unit,
    onClearAll: () -> Unit,
    onExportCsv: () -> Unit,
    onExportPdf: () -> Unit
) {
    val c = BhumiTheme.colors
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val dateFormatter = remember {
        SimpleDateFormat("d MMM", Locale.forLanguageTag("en-IN"))
    }

    var searchQuery by remember { mutableStateOf("") }
    var selectedKind by remember { mutableStateOf("all") }
    var editingEntry by remember { mutableStateOf<SavedConversion?>(null) }
    var showClearConfirm by remember { mutableStateOf(false) }

    val availableKinds = remember(entries) {
        buildList {
            add("all")
            val present = entries.map { it.kind }.toSet()
            listOf("land", "area", "length", "weight", "temperature").forEach { k ->
                if (k in present) add(k)
            }
        }
    }

    val filteredEntries = remember(entries, searchQuery, selectedKind) {
        val q = searchQuery.trim().lowercase()
        entries.filter { e ->
            if (selectedKind != "all" && e.kind != selectedKind) return@filter false
            if (q.isEmpty()) return@filter true
            e.label.lowercase().contains(q) ||
                (e.stateName?.lowercase()?.contains(q) == true) ||
                e.fromUnitLabel.lowercase().contains(q) ||
                e.toUnitLabel.lowercase().contains(q) ||
                e.kind.lowercase().contains(q)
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
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 8.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.savedDrawerTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = c.onBackground
                    )
                    Text(
                        text = strings.savedDrawerSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = c.onSurfaceSecondary
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_saved_sheet_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.cd_close_drawer),
                        tint = c.onSurfaceSecondary
                    )
                }
            }

            HorizontalDivider(color = c.border)

            if (entries.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp, vertical = 52.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.BookmarkBorder,
                        contentDescription = null,
                        tint = c.onSurfaceTertiary,
                        modifier = Modifier.size(36.dp)
                    )
                    Text(
                        text = strings.savedEmptyTitle,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = c.onBackground,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = strings.savedEmptyBody,
                        style = MaterialTheme.typography.bodySmall,
                        color = c.onSurfaceTertiary,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                // Search bar + category filter chips
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 46.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(c.surfaceSubtle)
                            .border(1.dp, c.border, RoundedCornerShape(10.dp))
                            .padding(start = 12.dp, end = 2.dp),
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
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                singleLine = true,
                                textStyle = TextStyle(
                                    fontFamily = PlusJakartaSans,
                                    fontSize = 14.sp,
                                    color = c.onBackground
                                ),
                                cursorBrush = SolidColor(c.primaryAccent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("saved_search_input"),
                                decorationBox = { inner ->
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = strings.searchSavedHint,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = c.onSurfaceTertiary
                                        )
                                    }
                                    inner()
                                }
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.testTag("clear_saved_search_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Clear search",
                                    tint = c.onSurfaceTertiary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    if (availableKinds.size > 2) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            availableKinds.forEach { kind ->
                                val active = selectedKind == kind
                                val chipLabel = when (kind) {
                                    "all" -> strings.filterAllLabel
                                    "land" -> strings.navLand
                                    "area" -> strings.navArea
                                    "length" -> strings.navLength
                                    "weight" -> strings.navWeight
                                    else -> strings.navTemp
                                }
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (active) c.chipActiveBg else c.surfaceSubtle)
                                        .clickable { selectedKind = kind }
                                        .testTag("saved_filter_$kind")
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = chipLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = if (active) c.chipActiveText else c.onSurfaceSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = c.borderSubtle)

                if (filteredEntries.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 38.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = strings.noSavedMatches,
                            style = MaterialTheme.typography.bodySmall,
                            color = c.onSurfaceSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 380.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        itemsIndexed(filteredEntries, key = { _, item -> item.id }) { index, entry ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onReloadEntry(entry) }
                                    .testTag("saved_entry_row_${entry.id}")
                                    .padding(start = 10.dp, end = 2.dp, top = 10.dp, bottom = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = entry.label,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = c.onBackground,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        val kindTitle = entry.kind.replaceFirstChar {
                                            if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
                                        }
                                        val metaLine = buildString {
                                            if (!entry.stateName.isNullOrBlank()) {
                                                append(entry.stateName)
                                                append(" · ")
                                            }
                                            append(kindTitle)
                                            append(" · ")
                                            append(dateFormatter.format(Date(entry.createdAtMillis)))
                                        }
                                        Text(
                                            text = metaLine,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = c.onSurfaceSecondary
                                        )
                                    }
                                    Row {
                                        IconButton(
                                            onClick = { editingEntry = entry },
                                            modifier = Modifier.testTag("edit_entry_${entry.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Edit,
                                                contentDescription = "Edit ${entry.label}",
                                                tint = c.onSurfaceSecondary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                val text = ReportExporter.formatSavedEntryWhatsAppSummary(entry)
                                                ReportExporter.shareTextSummary(context, entry.label, text)
                                            },
                                            modifier = Modifier.testTag("share_entry_${entry.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Share,
                                                contentDescription = "Share ${entry.label}",
                                                tint = c.primaryAccent,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { onDelete(entry.id) },
                                            modifier = Modifier.testTag("delete_entry_${entry.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.DeleteOutline,
                                                contentDescription = "Delete ${entry.label}",
                                                tint = c.onSurfaceTertiary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = buildAnnotatedString {
                                        append("${FormatUtils.formatNumber(entry.inputValue, 4)} ${entry.fromUnitLabel} = ")
                                        withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
                                            append("${FormatUtils.formatNumber(entry.outputValue, 4)} ${entry.toUnitLabel}")
                                        }
                                    },
                                    style = TextStyle(
                                        fontFamily = IbmPlexMono,
                                        fontSize = 13.sp,
                                        color = c.resultText,
                                        fontFeatureSettings = "tnum"
                                    )
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val price = entry.totalPrice
                                    if (price != null && price > 0.0) {
                                        Text(
                                            text = "${strings.estValuePrefix}: ${FormatUtils.formatINR(price)}",
                                            style = TextStyle(
                                                fontFamily = IbmPlexMono,
                                                fontSize = 12.sp,
                                                color = c.onSurfaceSecondary,
                                                fontFeatureSettings = "tnum"
                                            )
                                        )
                                    } else {
                                        Spacer(modifier = Modifier.width(4.dp))
                                    }
                                    Text(
                                        text = strings.tapToReloadHint,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = c.onSurfaceTertiary,
                                        modifier = Modifier.padding(end = 10.dp)
                                    )
                                }
                            }

                            if (index < filteredEntries.lastIndex) {
                                HorizontalDivider(
                                    color = c.borderSubtle,
                                    thickness = 1.dp,
                                    modifier = Modifier.padding(horizontal = 10.dp)
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = c.border)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = { showClearConfirm = true },
                        modifier = Modifier.testTag("clear_all_entries_button")
                    ) {
                        Text(
                            text = strings.clearAll,
                            style = MaterialTheme.typography.labelLarge,
                            color = c.danger
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onExportPdf,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, c.border),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("export_pdf_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PictureAsPdf,
                                contentDescription = null,
                                tint = c.primaryAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = strings.exportPdf,
                                style = MaterialTheme.typography.labelLarge,
                                color = c.onBackground
                            )
                        }

                        OutlinedButton(
                            onClick = onExportCsv,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, c.border),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("export_csv_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Download,
                                contentDescription = null,
                                tint = c.onBackground,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = strings.exportCsv,
                                style = MaterialTheme.typography.labelLarge,
                                color = c.onBackground
                            )
                        }
                    }
                }
            }

            Box(modifier = Modifier.height(4.dp))
        }
    }

    // Edit / Rename dialog
    val targetEdit = editingEntry
    if (targetEdit != null) {
        var editedLabel by remember(targetEdit.id) { mutableStateOf(targetEdit.label) }
        var editedRateText by remember(targetEdit.id) {
            mutableStateOf(
                targetEdit.ratePerFromUnit?.takeIf { it > 0.0 }?.let {
                    FormatUtils.formatPlainDecimal(it, 2)
                } ?: ""
            )
        }
        AlertDialog(
            onDismissRequest = { editingEntry = null },
            containerColor = c.surface,
            titleContentColor = c.onBackground,
            textContentColor = c.onSurfaceSecondary,
            title = {
                Text(
                    text = strings.editEntryTitle,
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = editedLabel,
                        onValueChange = { editedLabel = it },
                        label = { Text(strings.entryLabelField) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = c.primaryAccent,
                            unfocusedBorderColor = c.border,
                            focusedTextColor = c.onBackground,
                            unfocusedTextColor = c.onBackground
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_entry_label_input")
                    )
                    if (targetEdit.kind == "land") {
                        OutlinedTextField(
                            value = editedRateText,
                            onValueChange = { editedRateText = it },
                            label = { Text(strings.entryRateOptionalField) },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = c.primaryAccent,
                                unfocusedBorderColor = c.border,
                                focusedTextColor = c.onBackground,
                                unfocusedTextColor = c.onBackground
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("edit_entry_rate_input")
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = editedLabel.trim().ifEmpty { targetEdit.label }
                        val newRate = editedRateText.trim()
                            .takeIf { it.isNotEmpty() }
                            ?.let { FormatUtils.parseNumericInput(it) }
                            ?.takeIf { it > 0.0 }
                        onUpdateEntry(targetEdit.id, trimmed, newRate)
                        editingEntry = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = c.primaryButton,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("confirm_edit_entry_button")
                ) {
                    Text(strings.saveChangesButton)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingEntry = null }) {
                    Text(strings.cancelButton, color = c.onSurfaceSecondary)
                }
            }
        )
    }

    // Clear all confirmation dialog
    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = c.surface,
            title = {
                Text(
                    text = strings.clearAllConfirmTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = c.onBackground
                )
            },
            text = {
                Text(
                    text = strings.clearAllConfirmBody,
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.onSurfaceSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearAll()
                        showClearConfirm = false
                    },
                    modifier = Modifier.testTag("confirm_clear_all_button")
                ) {
                    Text(strings.clearAll, color = c.danger, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text(strings.cancelButton, color = c.onSurfaceSecondary)
                }
            }
        )
    }
}
