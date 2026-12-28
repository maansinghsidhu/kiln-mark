package com.northfield.kilnmark.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.kilnmark.R
import com.northfield.kilnmark.domain.AtlasMode
import com.northfield.kilnmark.domain.DiamondClass
import com.northfield.kilnmark.domain.SilverAssayEngine
import com.northfield.kilnmark.ui.ActiveSheet
import com.northfield.kilnmark.ui.KilnMarkUiState
import com.northfield.kilnmark.ui.components.EraTimelineScrubber
import com.northfield.kilnmark.ui.components.RegistryDiamondAndAssayCanvas
import com.northfield.kilnmark.ui.theme.tabular

@Composable
fun AtlasStudioScreen(
    state: KilnMarkUiState,
    snackbarHostState: SnackbarHostState,
    onSelectMode: (AtlasMode) -> Unit,
    onSelectOffice: (String) -> Unit,
    onSelectDiamondClass: (DiamondClass) -> Unit,
    onYearChange: (Int) -> Unit,
    onScrubDelta: (Int) -> Unit,
    onOpenSheet: (ActiveSheet) -> Unit,
    onQuickSaveFind: () -> Unit,
    onWatchCurrentMaker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    val minYear = if (state.mode == AtlasMode.PORCELAIN_DIAMOND) 1842 else 1824
    val maxYear = if (state.mode == AtlasMode.PORCELAIN_DIAMOND) 1883 else 1999

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            StudioTopHeader(
                isPro = state.billing.isProUnlocked,
                onOpenPaywall = { onOpenSheet(ActiveSheet.PAYWALL) },
                onOpenSettings = { onOpenSheet(ActiveSheet.SETTINGS) },
            )
        },
        bottomBar = {
            StudioBottomDock(
                activeSheet = state.activeSheet,
                onOpenSheet = onOpenSheet,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AtlasModeSwitch(
                mode = state.mode,
                onSelectMode = onSelectMode,
            )

            if (state.mode == AtlasMode.SILVER_ASSAY) {
                AssayOfficeRow(
                    selectedOfficeId = state.selectedOfficeId,
                    onSelectOffice = onSelectOffice,
                )
            } else {
                DiamondClassRow(
                    selectedClass = state.diamondClass,
                    onSelectClass = onSelectDiamondClass,
                )
            }

            RegistryDiamondAndAssayCanvas(
                mode = state.mode,
                decodedAssay = state.decodedAssay,
                decodedDiamond = state.decodedDiamond,
                onScrubDeltaYears = onScrubDelta,
            )

            EraTimelineScrubber(
                selectedYear = state.selectedYear,
                minYear = minYear,
                maxYear = maxYear,
                onYearChange = onYearChange,
            )

            if (state.mode == AtlasMode.SILVER_ASSAY) {
                SilverDecodedDossierCard(
                    state = state,
                    onQuickSaveFind = onQuickSaveFind,
                    onOpenMatrix = { onOpenSheet(ActiveSheet.STAMP_MATRIX) },
                    onWatchMaker = onWatchCurrentMaker,
                )
            } else {
                DiamondDecodedDossierCard(
                    state = state,
                    onQuickSaveFind = onQuickSaveFind,
                    onOpenMatrix = { onOpenSheet(ActiveSheet.STAMP_MATRIX) },
                    onWatchMaker = onWatchCurrentMaker,
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun StudioTopHeader(
    isPro: Boolean,
    onOpenPaywall: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(R.string.app_tagline),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isPro) {
                                    MaterialTheme.colorScheme.secondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.primaryContainer
                                },
                            )
                            .clickable(onClick = onOpenPaywall)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("btn_tier_badge"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(
                                if (isPro) R.string.badge_pro_active else R.string.badge_free_tier,
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isPro) {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            },
                        )
                    }

                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("btn_open_settings"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = stringResource(R.string.cd_settings),
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

@Composable
private fun AtlasModeSwitch(
    mode: AtlasMode,
    onSelectMode: (AtlasMode) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        ModeSegmentButton(
            label = stringResource(R.string.mode_silver_assay),
            selected = mode == AtlasMode.SILVER_ASSAY,
            onClick = { onSelectMode(AtlasMode.SILVER_ASSAY) },
            modifier = Modifier
                .weight(1f)
                .testTag("tab_mode_silver"),
        )
        ModeSegmentButton(
            label = stringResource(R.string.mode_porcelain_diamond),
            selected = mode == AtlasMode.PORCELAIN_DIAMOND,
            onClick = { onSelectMode(AtlasMode.PORCELAIN_DIAMOND) },
            modifier = Modifier
                .weight(1f)
                .testTag("tab_mode_porcelain"),
        )
    }
}

@Composable
private fun ModeSegmentButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surfaceContainer
                },
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) {
                MaterialTheme.colorScheme.onPrimary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun AssayOfficeRow(
    selectedOfficeId: String,
    onSelectOffice: (String) -> Unit,
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 2.dp),
    ) {
        items(SilverAssayEngine.offices, key = { it.id }) { office ->
            FilterChip(
                selected = office.id == selectedOfficeId,
                onClick = { onSelectOffice(office.id) },
                label = { Text(office.name) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("chip_office_${office.id}"),
            )
        }
    }
}

@Composable
private fun DiamondClassRow(
    selectedClass: DiamondClass,
    onSelectClass: (DiamondClass) -> Unit,
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 2.dp),
    ) {
        items(DiamondClass.entries, key = { it.roman }) { cls ->
            FilterChip(
                selected = cls == selectedClass,
                onClick = { onSelectClass(cls) },
                label = { Text("${cls.roman} · ${cls.label}") },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("chip_diamond_class_${cls.roman}"),
            )
        }
    }
}

@Composable
private fun SilverDecodedDossierCard(
    state: KilnMarkUiState,
    onQuickSaveFind: () -> Unit,
    onOpenMatrix: () -> Unit,
    onWatchMaker: () -> Unit,
) {
    val decoded = state.decodedAssay
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            .padding(14.dp)
            .testTag("card_decoded_dossier"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${decoded.office.name} · ${decoded.year}",
                    style = MaterialTheme.typography.headlineSmall.tabular(),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = decoded.cycle.monarchHint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Text(
                    text = decoded.dateLetter,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.testTag("txt_decoded_date_letter"),
                )
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        DossierKeyValueRow(
            label = stringResource(R.string.label_town_mark),
            value = "${decoded.office.townMarkSymbol} — ${decoded.office.townMarkDescription}",
        )
        DossierKeyValueRow(
            label = stringResource(R.string.label_purity_standard),
            value = decoded.office.purityMarkDescription,
        )
        DossierKeyValueRow(
            label = stringResource(R.string.label_date_cycle),
            value = "${decoded.cycle.startYear}-${decoded.cycle.endYear} (${decoded.cycle.fontStyle.name})",
        )
        DossierKeyValueRow(
            label = stringResource(R.string.label_duty_mark),
            value = decoded.dutyMarkNote,
        )
        if (decoded.isEstimatedCycle) {
            Text(
                text = stringResource(R.string.label_estimated_cycle),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }

        DossierActionButtons(
            onQuickSaveFind = onQuickSaveFind,
            onOpenMatrix = onOpenMatrix,
            onWatchMaker = onWatchMaker,
        )
    }
}

@Composable
private fun DiamondDecodedDossierCard(
    state: KilnMarkUiState,
    onQuickSaveFind: () -> Unit,
    onOpenMatrix: () -> Unit,
    onWatchMaker: () -> Unit,
) {
    val dia = state.decodedDiamond
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            .padding(14.dp)
            .testTag("card_decoded_diamond"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "${dia.monthName} ${dia.dayOfMonth}, ${dia.year}",
            style = MaterialTheme.typography.headlineSmall.tabular(),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.testTag("txt_decoded_diamond_date"),
        )
        Text(
            text = dia.period.label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        DossierKeyValueRow(
            label = stringResource(R.string.label_diamond_class),
            value = "Class ${dia.diamondClass.roman} — ${dia.diamondClass.label}",
        )
        DossierKeyValueRow(
            label = stringResource(R.string.label_diamond_decoded),
            value = "Year '${dia.yearCode}' (${dia.year}) · Month '${dia.monthCode}' (${dia.monthName})",
        )
        DossierKeyValueRow(
            label = stringResource(R.string.label_diamond_parcel),
            value = "#${dia.parcelNumber} · Day ${dia.dayOfMonth}",
        )
        if (dia.ambiguityNote != null) {
            Text(
                text = dia.ambiguityNote,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
        DossierActionButtons(
            onQuickSaveFind = onQuickSaveFind,
            onOpenMatrix = onOpenMatrix,
            onWatchMaker = onWatchMaker,
        )
    }
}

@Composable
private fun DossierKeyValueRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun DossierActionButtons(
    onQuickSaveFind: () -> Unit,
    onOpenMatrix: () -> Unit,
    onWatchMaker: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Button(
            onClick = onQuickSaveFind,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("btn_quick_save_find"),
        ) {
            Text(stringResource(R.string.action_save_find), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        OutlinedButton(
            onClick = onOpenMatrix,
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("btn_quick_open_matrix"),
        ) {
            Text(stringResource(R.string.action_open_matrix), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        OutlinedButton(
            onClick = onWatchMaker,
            contentPadding = PaddingValues(horizontal = 10.dp),
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("btn_quick_watch_maker"),
        ) {
            Icon(
                imageVector = Icons.Outlined.BookmarkAdd,
                contentDescription = stringResource(R.string.action_bookmark_maker),
            )
        }
    }
}

@Composable
private fun StudioBottomDock(
    activeSheet: ActiveSheet,
    onOpenSheet: (ActiveSheet) -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 3.dp,
    ) {
        Column {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                DockActionButton(
                    icon = Icons.Outlined.GridView,
                    label = stringResource(R.string.action_stamp_matrix),
                    selected = activeSheet == ActiveSheet.STAMP_MATRIX,
                    onClick = { onOpenSheet(ActiveSheet.STAMP_MATRIX) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dock_stamp_matrix"),
                )
                DockActionButton(
                    icon = Icons.Outlined.Calculate,
                    label = stringResource(R.string.action_flip_log),
                    selected = activeSheet == ActiveSheet.FLIP_AND_LOG,
                    onClick = { onOpenSheet(ActiveSheet.FLIP_AND_LOG) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dock_flip_log"),
                )
                DockActionButton(
                    icon = Icons.Outlined.AutoAwesome,
                    label = stringResource(R.string.action_macro_ai),
                    selected = activeSheet == ActiveSheet.AI_MACRO,
                    onClick = { onOpenSheet(ActiveSheet.AI_MACRO) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dock_macro_ai"),
                )
                DockActionButton(
                    icon = Icons.Outlined.WorkspacePremium,
                    label = stringResource(R.string.action_watchlist),
                    selected = activeSheet == ActiveSheet.WATCHLIST,
                    onClick = { onOpenSheet(ActiveSheet.WATCHLIST) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dock_watchlist"),
                )
            }
        }
    }
}

@Composable
private fun DockActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            },
            contentColor = if (selected) {
                MaterialTheme.colorScheme.onPrimary
            } else {
                MaterialTheme.colorScheme.onSurface
            },
        ),
        modifier = modifier.heightIn(min = 52.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
