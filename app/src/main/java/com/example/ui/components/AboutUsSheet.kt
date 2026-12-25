package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SquareFoot
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ads.Ads
import com.example.data.AppStrings
import com.example.data.LandUnitsData
import com.example.data.LocalizedStrings
import com.example.ui.theme.BhumiTheme
import com.example.ui.theme.IbmPlexMono

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AboutUsSheet(
    onDismiss: () -> Unit,
    strings: LocalizedStrings = AppStrings.English
) {
    val c = BhumiTheme.colors
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
                Text(
                    text = strings.aboutTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = c.onBackground
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_about_sheet_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.cd_close_about),
                        tint = c.onSurfaceSecondary
                    )
                }
            }

            HorizontalDivider(color = c.border)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Brand identity block
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = c.surfaceHighlight,
                    border = BorderStroke(1.dp, c.resultBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.bhumiscale_icon_clean_1797926458634),
                            contentDescription = stringResource(R.string.app_name),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                ),
                                color = c.onBackground
                            )
                            Text(
                                text = strings.splashTagline,
                                style = MaterialTheme.typography.bodySmall,
                                color = c.resultText
                            )
                            Text(
                                text = strings.aboutVersion,
                                style = TextStyle(
                                    fontFamily = IbmPlexMono,
                                    fontSize = 11.sp,
                                    color = c.onSurfaceSecondary
                                )
                            )
                        }
                    }
                }

                // Mission paragraph
                Text(
                    text = strings.aboutDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.onSurfaceSecondary
                )

                // Highlights
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = strings.aboutHighlightsTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = c.onBackground
                    )
                    AboutFeatureRow(
                        icon = Icons.Filled.Landscape,
                        title = "17 State & Regional Standards",
                        subtitle = "Bigha, Guntha, Katha, Cent, Kanal, Marla, Vigha, Nali, Ankanam, and more."
                    )
                    AboutFeatureRow(
                        icon = Icons.Filled.SquareFoot,
                        title = "Dimensions & INR Valuation",
                        subtitle = "Calculate area by L × W, perimeter, visual scale comparison, and ₹/sq ft cost."
                    )
                    AboutFeatureRow(
                        icon = Icons.Filled.Straighten,
                        title = "Everyday & Survey Converters",
                        subtitle = "Area, Length (Gaj, Karam, Chain), Weight (Tola, Seer, Maund), and Temperature."
                    )
                    AboutFeatureRow(
                        icon = Icons.Filled.VerifiedUser,
                        title = "Saved Entries & CSV Export",
                        subtitle = "Bookmark up to 50 plot calculations offline and share them as CSV files."
                    )
                }

                // Supported regions chips
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.aboutRegionsTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = c.onBackground
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LandUnitsData.STATE_PROFILES.forEach { state ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(c.surfaceSubtle)
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = state.name,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = c.onBackground
                                )
                            }
                        }
                    }
                }

                // Privacy & Offline block
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = c.surfaceMuted,
                    border = BorderStroke(1.dp, c.border)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = c.primaryAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = strings.aboutPrivacyTitle,
                                style = MaterialTheme.typography.labelLarge,
                                color = c.onBackground
                            )
                            Text(
                                text = strings.aboutPrivacyBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = c.onSurfaceSecondary
                            )
                        }
                    }
                }

                // Shown only where consent rules require a way to change the ad choice
                if (Ads.privacyOptionsRequired) {
                    TextButton(
                        onClick = { context.findActivity()?.let(Ads::showPrivacyOptions) }
                    ) {
                        Text(text = "Ad privacy settings", color = c.primaryAccent)
                    }
                }

                OfficialSources()

                // Verification disclaimer block
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = c.surfaceMuted,
                    border = BorderStroke(1.dp, c.border)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WarningAmber,
                            contentDescription = null,
                            tint = c.onSurfaceSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = strings.aboutDisclaimerTitle,
                                style = MaterialTheme.typography.labelLarge,
                                color = c.onBackground
                            )
                            Text(
                                text = strings.aboutDisclaimerBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = c.onSurfaceSecondary
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = c.border)

            // Share action footer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Button(
                    onClick = {
                        val shareText = "BhumiScale — Offline-ready state-wise Indian land unit converter " +
                            "(bigha, guntha, katha, cent, kanal, marla, sq ft, acre) with area, length, " +
                            "weight, and temperature converters."
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "BhumiScale — Land & Unit Converter")
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(intent, "Share BhumiScale"))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("about_share_app_button"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = c.primaryButton,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.aboutShareApp,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun AboutFeatureRow(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    val c = BhumiTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(c.surfaceSubtle),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = c.primaryAccent,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = c.onBackground
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = c.onSurfaceSecondary
            )
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private val OFFICIAL_SOURCES = listOf(
    "Department of Land Resources (India)" to "https://dolr.gov.in",
    "Maharashtra" to "https://bhulekh.mahabhumi.gov.in",
    "Gujarat" to "https://anyror.gujarat.gov.in",
    "Uttar Pradesh" to "https://upbhulekh.gov.in",
    "Rajasthan" to "https://apnakhata.rajasthan.gov.in",
    "Madhya Pradesh" to "https://mpbhulekh.gov.in",
    "Bihar" to "https://biharbhumi.bihar.gov.in",
    "West Bengal" to "https://banglarbhumi.gov.in",
    "Assam" to "https://ilrms.assam.gov.in",
    "Punjab" to "https://jamabandi.punjab.gov.in",
    "Haryana" to "https://jamabandi.nic.in",
    "Karnataka" to "https://landrecords.karnataka.gov.in",
    "Tamil Nadu" to "https://eservices.tn.gov.in",
    "Andhra Pradesh" to "https://meebhoomi.ap.gov.in",
    "Telangana" to "https://bhubharati.telangana.gov.in",
    "Kerala" to "https://entebhoomi.kerala.gov.in",
    "Odisha" to "https://bhulekh.ori.nic.in",
    "Uttarakhand" to "https://bhulekh.uk.gov.in",
    "Himachal Pradesh" to "https://himbhoomilmk.nic.in",
    "Jharkhand" to "https://jharbhoomi.jharkhand.gov.in",
)

@Composable
private fun OfficialSources() {
    val c = BhumiTheme.colors
    val uriHandler = LocalUriHandler.current
    Column {
        Text(
            text = "Official land record sources / आधिकारिक स्रोत",
            style = MaterialTheme.typography.labelLarge,
            color = c.onBackground
        )
        Text(
            text = "BhumiScale is not a government app and does not represent any government entity. " +
                "Unit sizes are commonly used values; verify with these official portals.",
            style = MaterialTheme.typography.bodySmall,
            color = c.onSurfaceSecondary
        )
        OFFICIAL_SOURCES.forEach { (name, url) ->
            TextButton(onClick = { runCatching { uriHandler.openUri(url) } }) {
                Text(text = "$name: ${url.removePrefix("https://")}", color = c.primaryAccent)
            }
        }
    }
}
