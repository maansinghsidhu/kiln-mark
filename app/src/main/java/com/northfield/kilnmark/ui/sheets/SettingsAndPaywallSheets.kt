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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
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
import com.northfield.kilnmark.data.billing.BillingPlanType
import com.northfield.kilnmark.ui.KilnMarkUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    state: KilnMarkUiState,
    onDismiss: () -> Unit,
    onOpenPaywall: () -> Unit,
    onToggleDebugProPreview: (Boolean) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onSignInGoogle: () -> Unit,
    onSignOut: () -> Unit,
    onSyncNow: () -> Unit,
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
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.sheet_settings_title),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("btn_close_settings_sheet"),
                ) {
                    Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.cd_close_sheet))
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.section_pro_status),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(
                        if (state.billing.isProUnlocked) R.string.badge_pro_active else R.string.badge_free_tier,
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Button(
                    onClick = onOpenPaywall,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_open_paywall"),
                ) {
                    Text(stringResource(R.string.action_manage_pro))
                }

                SettingsToggleRow(
                    label = stringResource(R.string.label_debug_pro_preview),
                    checked = state.billing.isDebugProPreview,
                    onCheckedChange = onToggleDebugProPreview,
                    testTagName = "switch_debug_pro_preview",
                )
            }

            SettingsToggleRow(
                label = stringResource(R.string.label_dynamic_color),
                checked = state.useDynamicColor,
                onCheckedChange = onToggleDynamicColor,
                testTagName = "switch_dynamic_color",
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.section_cloud_sync),
                    style = MaterialTheme.typography.titleMedium,
                )
                state.cloudSync.userEmail?.let { email ->
                    Text(text = email, style = MaterialTheme.typography.bodyMedium)
                }
                state.cloudSync.statusMessage?.let { status ->
                    Text(
                        text = status,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (state.cloudSync.isSignedIn) {
                        OutlinedButton(
                            onClick = onSignOut,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("btn_google_signout"),
                        ) {
                            Text(stringResource(R.string.action_google_signout))
                        }
                    } else {
                        OutlinedButton(
                            onClick = onSignInGoogle,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("btn_google_signin"),
                        ) {
                            Text(stringResource(R.string.action_google_signin))
                        }
                    }
                    Button(
                        onClick = onSyncNow,
                        enabled = !state.cloudSync.isSyncing,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_sync_now"),
                    ) {
                        Text(stringResource(R.string.action_sync_now))
                    }
                }
            }

            Text(
                text = stringResource(R.string.label_offline_engine_info),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 12.dp),
            )
        }
    }
}

@Composable
private fun SettingsToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTagName: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTagName),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaywallSheet(
    state: KilnMarkUiState,
    onDismiss: () -> Unit,
    onSelectPlan: (String) -> Unit,
    onRestorePurchases: () -> Unit,
    onToggleDebugProPreview: (Boolean) -> Unit,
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
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.sheet_paywall_title), style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = stringResource(R.string.sheet_paywall_sub),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("btn_close_paywall_sheet"),
                ) {
                    Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.cd_close_sheet))
                }
            }

            if (state.billing.hasPendingPurchase) {
                Text(
                    text = stringResource(R.string.banner_pending_purchase),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }

            PaywallPerkRow(stringResource(R.string.pro_perk_ai))
            PaywallPerkRow(stringResource(R.string.pro_perk_pdf))
            PaywallPerkRow(stringResource(R.string.pro_perk_sync))
            PaywallPerkRow(stringResource(R.string.pro_perk_watch))

            state.billing.plans.forEach { plan ->
                val title = when (plan.planType) {
                    BillingPlanType.YEARLY -> stringResource(R.string.plan_yearly_title)
                    BillingPlanType.MONTHLY -> stringResource(R.string.plan_monthly_title)
                    BillingPlanType.LIFETIME -> stringResource(R.string.plan_lifetime_title)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (plan.isBestValue) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                        )
                        .border(
                            1.dp,
                            if (plan.isBestValue) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            },
                            RoundedCornerShape(14.dp),
                        )
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        if (plan.isBestValue) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(MaterialTheme.colorScheme.primary)
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.badge_best_value),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                            }
                        }
                        Text(text = title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = plan.formattedPrice,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Button(
                        onClick = { onSelectPlan(plan.productId) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_plan_${plan.productId}"),
                    ) {
                        Text(stringResource(R.string.action_subscribe))
                    }
                }
            }

            state.billing.statusMessage?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            OutlinedButton(
                onClick = onRestorePurchases,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_restore_purchases"),
            ) {
                Text(stringResource(R.string.action_restore_purchases))
            }

            SettingsToggleRow(
                label = stringResource(R.string.label_debug_pro_preview),
                checked = state.billing.isDebugProPreview,
                onCheckedChange = onToggleDebugProPreview,
                testTagName = "switch_paywall_pro_preview",
            )
        }
    }
}

@Composable
private fun PaywallPerkRow(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = Icons.Outlined.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
        )
        Text(text = text, style = MaterialTheme.typography.bodyMedium)
    }
}
