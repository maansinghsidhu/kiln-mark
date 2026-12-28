package com.northfield.kilnmark.ui.sheets

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.kilnmark.R
import com.northfield.kilnmark.data.ai.MacroDecodeReport
import com.northfield.kilnmark.ui.KilnMarkUiState
import com.northfield.kilnmark.ui.theme.tabular
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiMacroDecoderSheet(
    state: KilnMarkUiState,
    onDismiss: () -> Unit,
    onCaptureCamera: () -> Unit,
    onPickPhoto: () -> Unit,
    onHintChange: (String) -> Unit,
    onRunDecode: () -> Unit,
    onSaveAiFind: () -> Unit,
    onOpenPaywall: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.sheet_macro_title), style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = stringResource(R.string.sheet_macro_sub),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("btn_close_macro_sheet"),
                ) {
                    Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.cd_close_sheet))
                }
            }

            if (!state.billing.isProUnlocked) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = stringResource(R.string.banner_pro_required),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                    Button(
                        onClick = onOpenPaywall,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_macro_open_paywall"),
                    ) {
                        Text(stringResource(R.string.action_manage_pro))
                    }
                }
            }

            state.macroBitmap?.let { bmp ->
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = stringResource(R.string.sheet_macro_title),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .clip(RoundedCornerShape(12.dp)),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onCaptureCamera,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_macro_camera"),
                ) {
                    Icon(Icons.Outlined.CameraAlt, contentDescription = null)
                    Text(
                        text = stringResource(R.string.action_capture_photo),
                        modifier = Modifier.padding(start = 6.dp),
                    )
                }
                OutlinedButton(
                    onClick = onPickPhoto,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_macro_gallery"),
                ) {
                    Icon(Icons.Outlined.PhotoLibrary, contentDescription = null)
                    Text(
                        text = stringResource(R.string.action_pick_gallery),
                        modifier = Modifier.padding(start = 6.dp),
                    )
                }
            }

            OutlinedTextField(
                value = state.macroHintText,
                onValueChange = onHintChange,
                label = { Text(stringResource(R.string.hint_macro_clues)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_macro_hint"),
            )

            Button(
                onClick = onRunDecode,
                enabled = !state.isAiDecoding,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_run_ai_decode"),
            ) {
                if (state.isAiDecoding) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp,
                    )
                } else {
                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null)
                    Text(
                        text = stringResource(R.string.action_run_ai_decode),
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
            }

            state.macroReport?.let { report ->
                MacroDecodeResultCard(report = report, onSaveAiFind = onSaveAiFind)
            }
        }
    }
}

@Composable
private fun MacroDecodeResultCard(
    report: MacroDecodeReport,
    onSaveAiFind: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
            .padding(12.dp)
            .testTag("card_macro_report"),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = report.maker,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "${stringResource(R.string.label_confidence)} ${report.confidencePercent}%",
                style = MaterialTheme.typography.labelLarge.tabular(),
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Text(
            text = stringResource(
                if (report.isLiveGeminiAi) R.string.label_ai_live else R.string.label_ai_offline,
            ),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary,
        )
        Text(
            text = "${report.assayCityOrKiln} · ${report.yearWindowStart}-${report.yearWindowEnd} · ${report.markCode}",
            style = MaterialTheme.typography.bodyMedium.tabular(),
        )
        Text(
            text = "${report.reproductionRisk} Risk: ${report.reproductionNotes}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
        )
        Text(text = report.appraisalGuidance, style = MaterialTheme.typography.bodyMedium)
        Button(
            onClick = onSaveAiFind,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("btn_save_ai_find"),
        ) {
            Text(stringResource(R.string.action_save_ai_find))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WatchlistAndAnalyticsSheet(
    state: KilnMarkUiState,
    onDismiss: () -> Unit,
    onUpdateWatchInputs: (String?, String?) -> Unit,
    onAddWatch: () -> Unit,
    onDeleteWatch: (String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.sheet_watchlist_title),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("btn_close_watchlist_sheet"),
                ) {
                    Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.cd_close_sheet))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = state.watchMakerInput,
                    onValueChange = { onUpdateWatchInputs(it, null) },
                    label = { Text(stringResource(R.string.label_watch_maker_name)) },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1.4f)
                        .testTag("input_watch_maker"),
                )
                OutlinedTextField(
                    value = state.watchMaxPriceText,
                    onValueChange = { onUpdateWatchInputs(null, it) },
                    label = { Text(stringResource(R.string.label_watch_max_price)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(0.9f),
                )
            }

            Button(
                onClick = onAddWatch,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_add_watch"),
            ) {
                Text(stringResource(R.string.action_add_watch))
            }

            if (state.bookmarks.isEmpty()) {
                Text(
                    text = stringResource(R.string.empty_watchlist),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 160.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(state.bookmarks, key = { it.id }) { bm ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(bm.makerName, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = String.format(
                                        Locale.US,
                                        "%s · Cap $%.0f",
                                        bm.origin,
                                        bm.watchMaxPrice,
                                    ),
                                    style = MaterialTheme.typography.bodyMedium.tabular(),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(
                                onClick = { onDeleteWatch(bm.id) },
                                modifier = Modifier.size(48.dp),
                            ) {
                                Icon(
                                    Icons.Outlined.DeleteOutline,
                                    contentDescription = stringResource(R.string.cd_delete_item),
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text(
                text = stringResource(R.string.section_category_analytics),
                style = MaterialTheme.typography.titleMedium,
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                state.categoryAnalytics.forEach { metric ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "${metric.category.name} (${metric.itemCount})",
                            style = MaterialTheme.typography.labelLarge.tabular(),
                        )
                        Text(
                            text = String.format(
                                Locale.US,
                                "Est $%.0f · Net $%.0f",
                                metric.totalEstimatedValue,
                                metric.estimatedNetProfit,
                            ),
                            style = MaterialTheme.typography.bodyMedium.tabular(),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}
