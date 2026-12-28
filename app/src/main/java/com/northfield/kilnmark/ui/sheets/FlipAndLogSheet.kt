package com.northfield.kilnmark.ui.sheets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.kilnmark.R
import com.northfield.kilnmark.data.local.ThriftFindEntity
import com.northfield.kilnmark.domain.DealRating
import com.northfield.kilnmark.domain.FlipCalculationInput
import com.northfield.kilnmark.domain.FlipMarginCalculator
import com.northfield.kilnmark.domain.PlatformPreset
import com.northfield.kilnmark.ui.KilnMarkUiState
import com.northfield.kilnmark.ui.theme.tabular
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlipAndLogSheet(
    state: KilnMarkUiState,
    onDismiss: () -> Unit,
    onUpdateFlipField: (String?, String?, String?, String?, PlatformPreset?) -> Unit,
    onPickPhoto: () -> Unit,
    onLogCurrentFind: () -> Unit,
    onDeleteFind: (String) -> Unit,
    onExportCsv: () -> Unit,
    onExportPlainText: () -> Unit,
    onExportPdf: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val calc = state.flipCalculation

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
                    text = stringResource(R.string.sheet_flip_title),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("btn_close_flip_sheet"),
                ) {
                    Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.cd_close_sheet))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = state.flipPurchaseText,
                    onValueChange = { onUpdateFlipField(it, null, null, null, null) },
                    label = { Text(stringResource(R.string.label_purchase_price)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_flip_purchase"),
                )
                OutlinedTextField(
                    value = state.flipSaleText,
                    onValueChange = { onUpdateFlipField(null, it, null, null, null) },
                    label = { Text(stringResource(R.string.label_sale_price)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_flip_sale"),
                )
                OutlinedTextField(
                    value = state.flipShippingText,
                    onValueChange = { onUpdateFlipField(null, null, it, null, null) },
                    label = { Text(stringResource(R.string.label_shipping_cost)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_flip_shipping"),
                )
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(PlatformPreset.entries, key = { it.name }) { preset ->
                    FilterChip(
                        selected = state.flipPlatform == preset,
                        onClick = { onUpdateFlipField(null, null, null, null, preset) },
                        label = { Text(preset.label) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }

            FlipMetricsSummaryCard(
                netProfit = calc.netProfit,
                roiPercent = calc.roiPercent,
                breakeven = calc.breakevenSalePrice,
                rating = calc.rating,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onPickPhoto,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_pick_find_photo"),
                ) {
                    Icon(Icons.Outlined.PhotoLibrary, contentDescription = null)
                    Text(
                        text = stringResource(R.string.action_pick_photo),
                        modifier = Modifier.padding(start = 6.dp),
                    )
                }
                Button(
                    onClick = onLogCurrentFind,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_log_current_find"),
                ) {
                    Text(stringResource(R.string.action_log_current_find))
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Text(
                text = "${stringResource(R.string.section_saved_finds)} (${state.finds.size})",
                style = MaterialTheme.typography.titleMedium,
            )

            ExportActionStrip(
                onExportCsv = onExportCsv,
                onExportPlainText = onExportPlainText,
                onExportPdf = onExportPdf,
                onExportJson = onExportJson,
                onImportJson = onImportJson,
            )

            if (state.finds.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = stringResource(R.string.empty_finds_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = stringResource(R.string.empty_finds_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(state.finds, key = { it.id }) { find ->
                        SavedFindRow(find = find, onDelete = { onDeleteFind(find.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun FlipMetricsSummaryCard(
    netProfit: Double,
    roiPercent: Double,
    breakeven: Double,
    rating: DealRating,
) {
    val ratingText = when (rating) {
        DealRating.STRONG_FLIP -> stringResource(R.string.rating_strong)
        DealRating.MODERATE -> stringResource(R.string.rating_moderate)
        DealRating.THIN_MARGIN -> stringResource(R.string.rating_thin)
        DealRating.PASS -> stringResource(R.string.rating_pass)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(
                text = stringResource(R.string.label_net_profit),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
                text = String.format(Locale.US, "$%.2f", netProfit),
                style = MaterialTheme.typography.titleLarge.tabular(),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.testTag("txt_flip_net_profit"),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(R.string.label_roi_pct),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
                text = String.format(Locale.US, "%.1f%%", roiPercent),
                style = MaterialTheme.typography.titleMedium.tabular(),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.testTag("txt_flip_roi"),
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "${stringResource(R.string.label_breakeven)} $${String.format(Locale.US, "%.2f", breakeven)}",
                style = MaterialTheme.typography.labelMedium.tabular(),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Box(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            ) {
                Text(
                    text = ratingText,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
        }
    }
}

@Composable
private fun ExportActionStrip(
    onExportCsv: () -> Unit,
    onExportPlainText: () -> Unit,
    onExportPdf: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            OutlinedButton(
                onClick = onExportCsv,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_export_csv"),
            ) {
                Text(stringResource(R.string.action_export_csv))
            }
        }
        item {
            OutlinedButton(
                onClick = onExportPlainText,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_export_text"),
            ) {
                Text(stringResource(R.string.action_export_text))
            }
        }
        item {
            Button(
                onClick = onExportPdf,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_export_pdf"),
            ) {
                Text(stringResource(R.string.action_export_pdf))
            }
        }
        item {
            OutlinedButton(
                onClick = onExportJson,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.action_export_json))
            }
        }
        item {
            OutlinedButton(
                onClick = onImportJson,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.action_import_json))
            }
        }
    }
}

@Composable
private fun SavedFindRow(
    find: ThriftFindEntity,
    onDelete: () -> Unit,
) {
    val calc = FlipMarginCalculator.calculate(
        FlipCalculationInput(
            purchasePrice = find.purchasePrice,
            expectedSalePrice = find.estimatedValue,
            platformFeePercent = find.platformFeePercent,
            shippingAndPackingCost = find.shippingCost,
        ),
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = find.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = String.format(
                    Locale.US,
                    "%s · Net $%.2f (%.0f%% ROI)",
                    find.dateLetterOrCode,
                    calc.netProfit,
                    calc.roiPercent,
                ),
                style = MaterialTheme.typography.bodyMedium.tabular(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(
            onClick = onDelete,
            modifier = Modifier.size(48.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = stringResource(R.string.cd_delete_item),
            )
        }
    }
}
