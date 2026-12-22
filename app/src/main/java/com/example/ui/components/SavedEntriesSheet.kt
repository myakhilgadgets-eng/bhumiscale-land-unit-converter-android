package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    itemsIndexed(entries, key = { _, item -> item.id }) { index, entry ->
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

                        if (index < entries.lastIndex) {
                            HorizontalDivider(
                                color = c.borderSubtle,
                                thickness = 1.dp,
                                modifier = Modifier.padding(horizontal = 10.dp)
                            )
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
                        onClick = onClearAll,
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
}
