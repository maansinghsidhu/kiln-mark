package com.northfield.kilnmark.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.northfield.kilnmark.R
import com.northfield.kilnmark.ui.theme.tabular

@Composable
fun EraTimelineScrubber(
    selectedYear: Int,
    minYear: Int,
    maxYear: Int,
    onYearChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    var lastHapticYear by remember { mutableIntStateOf(selectedYear) }
    val clamped = selectedYear.coerceIn(minYear, maxYear)
    val anchorYears = remember(minYear, maxYear) {
        if (maxYear <= 1885) {
            listOf(1842, 1851, 1861, 1868, 1877, 1883)
        } else {
            listOf(1842, 1868, 1887, 1905, 1920, 1930)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics { testTagsAsResourceId = true }
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        ScrubberStepHeader(
            clampedYear = clamped,
            onPrev = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onYearChange((clamped - 1).coerceIn(minYear, maxYear))
            },
            onNext = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onYearChange((clamped + 1).coerceIn(minYear, maxYear))
            },
        )
        Slider(
            value = clamped.toFloat(),
            onValueChange = { raw ->
                val next = raw.toInt().coerceIn(minYear, maxYear)
                if (next != lastHapticYear) {
                    lastHapticYear = next
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                onYearChange(next)
            },
            valueRange = minYear.toFloat()..maxYear.toFloat(),
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.secondary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("scrubber_era_timeline"),
        )
        ScrubberAnchorRow(
            anchorYears = anchorYears,
            currentYear = clamped,
            onPickAnchor = { anchor ->
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onYearChange(anchor.coerceIn(minYear, maxYear))
            },
        )
        Spacer(modifier = Modifier.height(2.dp))
    }
}

@Composable
private fun ScrubberStepHeader(
    clampedYear: Int,
    onPrev: () -> Unit,
    onNext: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        FilledTonalIconButton(
            onClick = onPrev,
            modifier = Modifier
                .size(48.dp)
                .testTag("btn_year_prev"),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = stringResource(R.string.cd_year_prev),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(R.string.label_era_timeline),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = clampedYear.toString(),
                style = MaterialTheme.typography.headlineSmall.tabular(),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("txt_selected_year"),
            )
        }
        FilledTonalIconButton(
            onClick = onNext,
            modifier = Modifier
                .size(48.dp)
                .testTag("btn_year_next"),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = stringResource(R.string.cd_year_next),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ScrubberAnchorRow(
    anchorYears: List<Int>,
    currentYear: Int,
    onPickAnchor: (Int) -> Unit,
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        anchorYears.forEach { anchor ->
            val isCurrent = anchor == currentYear
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (isCurrent) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                    )
                    .clickable { onPickAnchor(anchor) }
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .testTag("chip_era_$anchor"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = anchor.toString(),
                    style = MaterialTheme.typography.labelMedium.tabular(),
                    color = if (isCurrent) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }
    }
}
