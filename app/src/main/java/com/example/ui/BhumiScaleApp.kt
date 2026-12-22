package com.example.ui

import androidx.compose.foundation.layout.navigationBarsPadding
import com.example.ads.BannerAd
import com.example.ads.Ads
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.outlined.CropSquare
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material.icons.outlined.Scale
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AppStrings
import com.example.data.ConverterTab
import com.example.data.LandUnitsData
import com.example.data.LocalizedStrings
import com.example.ui.components.AboutUsSheet
import com.example.ui.components.CustomUnitRatioSheet
import com.example.ui.components.SavedEntriesSheet
import com.example.ui.screens.GeneralConverterScreen
import com.example.ui.screens.LandConverterScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.BhumiScaleTheme
import com.example.ui.theme.BhumiTheme
import kotlinx.coroutines.launch

@Composable
fun BhumiScaleApp(viewModel: BhumiScaleViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = remember(state.language) { AppStrings.forLanguage(state.language) }

    BhumiScaleTheme(darkTheme = state.isDarkTheme) {
        val c = BhumiTheme.colors
        val scrollState = rememberScrollState()
        val snackbarHostState = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()

        LaunchedEffect(state.toastMessage) {
            val msg = state.toastMessage ?: return@LaunchedEffect
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToastMessage()
        }

        LaunchedEffect(state.reloadRequest?.token) {
            if (state.reloadRequest != null) {
                scrollState.animateScrollTo(0)
            }
        }

        // Navigate back from sheets or secondary tab to Land
        BackHandler(
            enabled = !state.showSplash &&
                (state.drawerOpen || state.customRatioOpen || state.aboutOpen || state.activeTab != ConverterTab.LAND)
        ) {
            when {
                state.drawerOpen -> viewModel.setDrawerOpen(false)
                state.customRatioOpen -> viewModel.setCustomRatioOpen(false)
                state.aboutOpen -> viewModel.setAboutOpen(false)
                else -> {
                    viewModel.selectTab(ConverterTab.LAND)
                    scope.launch { scrollState.scrollTo(0) }
                }
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(c.background)
        ) {
            val isExpanded = maxWidth >= 720.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = c.background,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    TopAppHeader(
                        savedCount = state.savedEntries.size,
                        strings = strings,
                        onBrandClick = {
                            viewModel.selectTab(ConverterTab.LAND)
                            scope.launch { scrollState.animateScrollTo(0) }
                        },
                        onSavedClick = { viewModel.setDrawerOpen(true) }
                    )
                },
                bottomBar = {
                    Column(modifier = Modifier.background(c.background)) {
                        if (!state.showSplash && Ads.ready) {
                            HorizontalDivider(color = c.borderSubtle, thickness = 1.dp)
                            BannerAd(
                                modifier = Modifier
                                    .then(if (isExpanded) Modifier.navigationBarsPadding() else Modifier)
                                    .padding(bottom = if (isExpanded) 0.dp else 8.dp)
                            )
                        }
                        if (!isExpanded) {
                            BottomConverterBar(
                                activeTab = state.activeTab,
                                strings = strings,
                                onSelectTab = { tab ->
                                    viewModel.selectTab(tab)
                                    scope.launch { scrollState.scrollTo(0) }
                                }
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (isExpanded) {
                        SideConverterRail(
                            activeTab = state.activeTab,
                            strings = strings,
                            onSelectTab = { tab ->
                                viewModel.selectTab(tab)
                                scope.launch { scrollState.scrollTo(0) }
                            }
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 760.dp)
                                .verticalScroll(scrollState)
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Utility strip: Offline badge + EN/हिं toggle + About + Light/Dark toggle
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = strings.workspaceTagline,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = c.onSurfaceSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 8.dp)
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    // Language toggle pill (EN / हिं)
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(c.surfaceSubtle)
                                            .border(1.dp, c.border, RoundedCornerShape(8.dp))
                                            .clickable(onClick = viewModel::toggleLanguage)
                                            .semantics { contentDescription = "Switch language between English and Hindi" }
                                            .testTag("language_toggle_button")
                                            .padding(horizontal = 10.dp, vertical = 5.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = state.language.toggleLabel,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = c.primaryAccent
                                        )
                                    }

                                    val aboutCd = stringResource(R.string.cd_open_about)
                                    Row(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { viewModel.setAboutOpen(true) }
                                            .semantics { contentDescription = aboutCd }
                                            .testTag("about_utility_button")
                                            .padding(horizontal = 6.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Info,
                                            contentDescription = null,
                                            tint = c.onSurfaceSecondary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = strings.aboutButton,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = c.onBackground,
                                            maxLines = 1
                                        )
                                    }

                                    val themeCd = stringResource(
                                        if (state.isDarkTheme) R.string.cd_switch_to_light
                                        else R.string.cd_switch_to_dark
                                    )
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable(onClick = viewModel::toggleTheme)
                                            .semantics { contentDescription = themeCd }
                                            .testTag("theme_toggle_button")
                                            .padding(horizontal = 6.dp, vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (state.isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                            contentDescription = null,
                                            tint = c.onBackground,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                }
                            }

                            if (state.activeTab == ConverterTab.LAND) {
                                LandConverterScreen(
                                    stateId = state.stateId,
                                    precision = state.precision,
                                    customOverrides = state.customOverrides,
                                    strings = strings,
                                    reloadRequest = state.reloadRequest,
                                    onReloadConsumed = viewModel::consumeReloadRequest,
                                    onStateChange = viewModel::selectState,
                                    onOpenCustomRatio = { viewModel.setCustomRatioOpen(true) },
                                    onPrecisionChange = viewModel::setPrecision,
                                    onShowMessage = viewModel::showToastMessage,
                                    onSaveEntry = { label, sId, sName, inVal, fId, fLbl, tId, tLbl, outVal, rate, price ->
                                        viewModel.saveEntry(
                                            label = label,
                                            kind = "land",
                                            stateId = sId,
                                            stateName = sName,
                                            inputValue = inVal,
                                            fromUnitId = fId,
                                            fromUnitLabel = fLbl,
                                            toUnitId = tId,
                                            toUnitLabel = tLbl,
                                            outputValue = outVal,
                                            ratePerFromUnit = rate,
                                            totalPrice = price
                                        )
                                    }
                                )
                            } else {
                                GeneralConverterScreen(
                                    category = state.activeTab,
                                    precision = state.precision,
                                    strings = strings,
                                    reloadRequest = state.reloadRequest,
                                    onReloadConsumed = viewModel::consumeReloadRequest,
                                    onPrecisionChange = viewModel::setPrecision,
                                    onSaveEntry = { label, kind, inVal, fId, fLbl, tId, tLbl, outVal ->
                                        viewModel.saveEntry(
                                            label = label,
                                            kind = kind,
                                            inputValue = inVal,
                                            fromUnitId = fId,
                                            fromUnitLabel = fLbl,
                                            toUnitId = tId,
                                            toUnitLabel = tLbl,
                                            outputValue = outVal
                                        )
                                    }
                                )
                            }

                            // Quiet editorial footer disclaimer + About Us link
                            Spacer(modifier = Modifier.height(6.dp))
                            HorizontalDivider(color = c.borderSubtle, thickness = 1.dp)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = strings.footerDisclaimer,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = c.onSurfaceTertiary
                                )
                                Row(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable { viewModel.setAboutOpen(true) }
                                        .testTag("about_footer_link")
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = strings.aboutTitle,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = c.primaryAccent
                                    )
                                    Text(
                                        text = "·  v1.1",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = c.onSurfaceTertiary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (state.drawerOpen) {
                SavedEntriesSheet(
                    entries = state.savedEntries,
                    strings = strings,
                    onDismiss = { viewModel.setDrawerOpen(false) },
                    onReloadEntry = { entry ->
                        viewModel.reloadEntry(entry, strings.reloadedMessage)
                    },
                    onUpdateEntry = { id, newLabel, newRate ->
                        viewModel.updateSavedEntry(id, newLabel, newRate, strings.entryUpdatedMsg)
                    },
                    onDelete = viewModel::deleteEntry,
                    onClearAll = viewModel::clearAllEntries,
                    onExportCsv = { viewModel.exportEntriesToCsv() },
                    onExportPdf = {
                        val ok = viewModel.exportEntriesToPdf()
                        if (!ok) {
                            viewModel.showToastMessage(strings.pdfShareError)
                        }
                    }
                )
            }

            if (state.customRatioOpen) {
                val baseState = remember(state.stateId) { LandUnitsData.getStateById(state.stateId) }
                CustomUnitRatioSheet(
                    baseState = baseState,
                    overrides = state.customOverrides,
                    strings = strings,
                    onDismiss = { viewModel.setCustomRatioOpen(false) },
                    onSaveOverride = { sId, uId, sqFt, note ->
                        viewModel.saveCustomOverride(
                            stateId = sId,
                            unitId = uId,
                            toSqFt = sqFt,
                            districtNote = note,
                            confirmationMessage = strings.customRatioSavedMsg
                        )
                    },
                    onRemoveOverride = viewModel::removeCustomOverride,
                    onResetStateOverrides = viewModel::resetStateOverrides
                )
            }

            if (state.aboutOpen) {
                AboutUsSheet(
                    strings = strings,
                    onDismiss = { viewModel.setAboutOpen(false) }
                )
            }

            // Animated Splash Screen overlay
            AnimatedVisibility(
                visible = state.showSplash,
                enter = fadeIn(tween(150)),
                exit = fadeOut(tween(380))
            ) {
                SplashScreen(
                    strings = strings,
                    onFinished = viewModel::dismissSplash
                )
            }
        }
    }
}

@Composable
private fun TopAppHeader(
    savedCount: Int,
    strings: LocalizedStrings,
    onBrandClick: () -> Unit,
    onSavedClick: () -> Unit
) {
    val c = BhumiTheme.colors
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = c.surfaceTop,
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.appName,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        letterSpacing = (-0.4).sp
                    ),
                    color = c.onBackground,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onBrandClick)
                        .testTag("brand_wordmark")
                        .padding(vertical = 8.dp, horizontal = 2.dp)
                )

                Button(
                    onClick = onSavedClick,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = c.primaryButton,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("saved_header_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bookmark,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (savedCount > 0) strings.savedCountFormat(savedCount) else strings.savedButton,
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                        maxLines = 1
                    )
                }
            }
            HorizontalDivider(color = c.border, thickness = 1.dp)
        }
    }
}

private fun tabLabel(tab: ConverterTab, strings: LocalizedStrings): String = when (tab) {
    ConverterTab.LAND -> strings.navLand
    ConverterTab.AREA -> strings.navArea
    ConverterTab.LENGTH -> strings.navLength
    ConverterTab.WEIGHT -> strings.navWeight
    ConverterTab.TEMPERATURE -> strings.navTemp
}

private fun tabIcon(tab: ConverterTab, selected: Boolean): ImageVector = when (tab) {
    ConverterTab.LAND -> if (selected) Icons.Filled.Landscape else Icons.Outlined.Landscape
    ConverterTab.AREA -> if (selected) Icons.Filled.CropSquare else Icons.Outlined.CropSquare
    ConverterTab.LENGTH -> if (selected) Icons.Filled.Straighten else Icons.Outlined.Straighten
    ConverterTab.WEIGHT -> if (selected) Icons.Filled.Scale else Icons.Outlined.Scale
    ConverterTab.TEMPERATURE -> if (selected) Icons.Filled.Thermostat else Icons.Outlined.Thermostat
}

@Composable
private fun BottomConverterBar(
    activeTab: ConverterTab,
    strings: LocalizedStrings,
    onSelectTab: (ConverterTab) -> Unit
) {
    val c = BhumiTheme.colors
    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalDivider(color = c.border, thickness = 1.dp)
        NavigationBar(
            containerColor = c.surfaceTop,
            tonalElevation = 0.dp,
            windowInsets = WindowInsets.navigationBars
        ) {
            ConverterTab.entries.forEach { tab ->
                val selected = activeTab == tab
                val label = tabLabel(tab, strings)
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelectTab(tab) },
                    modifier = Modifier.testTag("nav_tab_${tab.id}"),
                    icon = {
                        Icon(
                            imageVector = tabIcon(tab, selected),
                            contentDescription = label,
                            modifier = Modifier.size(21.dp)
                        )
                    },
                    label = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = c.primaryAccent,
                        selectedTextColor = c.primaryAccent,
                        indicatorColor = c.rowHighlight,
                        unselectedIconColor = c.onSurfaceSecondary,
                        unselectedTextColor = c.onSurfaceSecondary
                    )
                )
            }
        }
    }
}

@Composable
private fun SideConverterRail(
    activeTab: ConverterTab,
    strings: LocalizedStrings,
    onSelectTab: (ConverterTab) -> Unit
) {
    val c = BhumiTheme.colors
    Row {
        NavigationRail(
            containerColor = c.surfaceTop,
            modifier = Modifier.fillMaxHeight()
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            ConverterTab.entries.forEach { tab ->
                val selected = activeTab == tab
                val label = tabLabel(tab, strings)
                NavigationRailItem(
                    selected = selected,
                    onClick = { onSelectTab(tab) },
                    modifier = Modifier.testTag("rail_tab_${tab.id}"),
                    icon = {
                        Icon(
                            imageVector = tabIcon(tab, selected),
                            contentDescription = label,
                            modifier = Modifier.size(21.dp)
                        )
                    },
                    label = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1
                        )
                    },
                    colors = NavigationRailItemDefaults.colors(
                        selectedIconColor = c.primaryAccent,
                        selectedTextColor = c.primaryAccent,
                        indicatorColor = c.rowHighlight,
                        unselectedIconColor = c.onSurfaceSecondary,
                        unselectedTextColor = c.onSurfaceSecondary
                    )
                )
            }
        }
        Box(
            modifier = Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(c.border)
        )
    }
}
