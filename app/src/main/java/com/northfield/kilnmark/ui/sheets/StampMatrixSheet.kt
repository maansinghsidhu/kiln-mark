package com.northfield.kilnmark.ui.sheets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.unit.dp
import com.northfield.kilnmark.R
import com.northfield.kilnmark.domain.MotifCategory
import com.northfield.kilnmark.domain.PorcelainBackstampEngine
import com.northfield.kilnmark.domain.SilverAssayEngine
import com.northfield.kilnmark.ui.KilnMarkUiState
import com.northfield.kilnmark.ui.MatrixTab
import com.northfield.kilnmark.ui.theme.tabular

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StampMatrixSheet(
    state: KilnMarkUiState,
    onDismiss: () -> Unit,
    onSelectTab: (MatrixTab) -> Unit,
    onQueryChange: (String) -> Unit,
    onSelectMotif: (MotifCategory?) -> Unit,
    onSnapToAssayYear: (String, Int) -> Unit,
    onRdNumberChange: (String) -> Unit,
    onWedgwoodCodeChange: (String) -> Unit,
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
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.sheet_matrix_title),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = stringResource(R.string.sheet_matrix_sub),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("btn_close_matrix_sheet"),
                ) {
                    Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.cd_close_sheet))
                }
            }

            MatrixTabRow(
                selected = state.matrixTab,
                onSelect = onSelectTab,
            )

            when (state.matrixTab) {
                MatrixTab.DATE_LETTERS -> DateLetterMatrixContent(
                    officeId = state.selectedOfficeId,
                    selectedYear = state.selectedYear,
                    onSnapToYear = onSnapToAssayYear,
                )
                MatrixTab.ELECTROPLATE -> ElectroplateMatrixContent(
                    query = state.matrixQuery,
                    onQueryChange = onQueryChange,
                )
                MatrixTab.PORCELAIN_MOTIFS -> PorcelainMotifMatrixContent(
                    query = state.matrixQuery,
                    selectedMotif = state.selectedMotifFilter,
                    onQueryChange = onQueryChange,
                    onSelectMotif = onSelectMotif,
                )
                MatrixTab.KILN_CODES -> KilnCodeDecoderContent(
                    rdNumber = state.rdNumberInput,
                    wedgwoodCode = state.wedgwoodCodeInput,
                    onRdNumberChange = onRdNumberChange,
                    onWedgwoodCodeChange = onWedgwoodCodeChange,
                )
            }
        }
    }
}

@Composable
private fun MatrixTabRow(
    selected: MatrixTab,
    onSelect: (MatrixTab) -> Unit,
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 2.dp),
    ) {
        item {
            FilterChip(
                selected = selected == MatrixTab.DATE_LETTERS,
                onClick = { onSelect(MatrixTab.DATE_LETTERS) },
                label = { Text(stringResource(R.string.tab_date_letters)) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("matrix_tab_date_letters"),
            )
        }
        item {
            FilterChip(
                selected = selected == MatrixTab.ELECTROPLATE,
                onClick = { onSelect(MatrixTab.ELECTROPLATE) },
                label = { Text(stringResource(R.string.tab_electroplate)) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("matrix_tab_electroplate"),
            )
        }
        item {
            FilterChip(
                selected = selected == MatrixTab.PORCELAIN_MOTIFS,
                onClick = { onSelect(MatrixTab.PORCELAIN_MOTIFS) },
                label = { Text(stringResource(R.string.tab_porcelain_motifs)) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("matrix_tab_porcelain"),
            )
        }
        item {
            FilterChip(
                selected = selected == MatrixTab.KILN_CODES,
                onClick = { onSelect(MatrixTab.KILN_CODES) },
                label = { Text(stringResource(R.string.tab_kiln_codes)) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("matrix_tab_kiln_codes"),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DateLetterMatrixContent(
    officeId: String,
    selectedYear: Int,
    onSnapToYear: (String, Int) -> Unit,
) {
    val office = SilverAssayEngine.officeById(officeId)
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 420.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(office.cycles, key = { it.startYear }) { cycle ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "${office.name} ${cycle.startYear}-${cycle.endYear} · ${cycle.monarchHint}",
                    style = MaterialTheme.typography.labelLarge.tabular(),
                    color = MaterialTheme.colorScheme.primary,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    cycle.letters.forEachIndexed { idx, letter ->
                        val yr = cycle.startYear + idx
                        val active = yr == selectedYear
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (active) {
                                        MaterialTheme.colorScheme.secondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerHigh
                                    },
                                )
                                .border(
                                    1.dp,
                                    if (active) {
                                        MaterialTheme.colorScheme.secondary
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant
                                    },
                                    RoundedCornerShape(8.dp),
                                )
                                .clickable { onSnapToYear(office.id, yr) }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("matrix_cell_${cycle.startYear}_$letter"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = letter,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = yr.toString(),
                                    style = MaterialTheme.typography.labelMedium.tabular(),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ElectroplateMatrixContent(
    query: String,
    onQueryChange: (String) -> Unit,
) {
    val marks = SilverAssayEngine.searchElectroplate(query)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            label = { Text(stringResource(R.string.hint_search_marks)) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_matrix_search"),
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 360.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(marks, key = { it.code }) { mark ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "${mark.code} · ${mark.eraWindow}",
                        style = MaterialTheme.typography.titleMedium.tabular(),
                        color = MaterialTheme.colorScheme.error,
                    )
                    Text(
                        text = "${mark.makerOrOrigin} (${mark.metalBase})",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = mark.warningNote,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun PorcelainMotifMatrixContent(
    query: String,
    selectedMotif: MotifCategory?,
    onQueryChange: (String) -> Unit,
    onSelectMotif: (MotifCategory?) -> Unit,
) {
    val entries = PorcelainBackstampEngine.filterBackstamps(selectedMotif, query)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            label = { Text(stringResource(R.string.hint_search_marks)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(MotifCategory.entries, key = { it.name }) { motif ->
                FilterChip(
                    selected = selectedMotif == motif,
                    onClick = { onSelectMotif(if (selectedMotif == motif) null else motif) },
                    label = { Text(motif.label) },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
        }
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 320.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(entries, key = { it.id }) { item ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "${item.maker} · ${item.eraWindow}",
                        style = MaterialTheme.typography.titleMedium.tabular(),
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(text = item.visualSignature, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = item.kilnCodeTip,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "${stringResource(R.string.label_repro_alert)}: ${item.reproductionAlert}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}

@Composable
private fun KilnCodeDecoderContent(
    rdNumber: String,
    wedgwoodCode: String,
    onRdNumberChange: (String) -> Unit,
    onWedgwoodCodeChange: (String) -> Unit,
) {
    val rdInt = rdNumber.toIntOrNull() ?: 0
    val rdResult = PorcelainBackstampEngine.estimateRdNumberWindow(rdInt)
    val wedgwoodResult = PorcelainBackstampEngine.decodeWedgwoodThreeLetterCode(wedgwoodCode)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OutlinedTextField(
            value = rdNumber,
            onValueChange = onRdNumberChange,
            label = { Text(stringResource(R.string.label_rd_number_input)) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_rd_number"),
        )
        Text(
            text = "${stringResource(R.string.label_rd_estimate)}: $rdResult",
            style = MaterialTheme.typography.bodyMedium.tabular(),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.testTag("txt_rd_estimate"),
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        OutlinedTextField(
            value = wedgwoodCode,
            onValueChange = onWedgwoodCodeChange,
            label = { Text(stringResource(R.string.label_wedgwood_input)) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_wedgwood_code"),
        )
        Text(
            text = "${stringResource(R.string.label_wedgwood_decode)}: $wedgwoodResult",
            style = MaterialTheme.typography.bodyMedium.tabular(),
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.testTag("txt_wedgwood_decode"),
        )
    }
}
