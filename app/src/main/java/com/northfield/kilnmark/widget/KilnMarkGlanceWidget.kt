package com.northfield.kilnmark.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.northfield.kilnmark.KilnMarkApp
import com.northfield.kilnmark.MainActivity
import com.northfield.kilnmark.R
import com.northfield.kilnmark.domain.FlipCalculationInput
import com.northfield.kilnmark.domain.FlipMarginCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

data class WidgetSnapshot(
    val headline: String,
    val subtitle: String,
    val profitBadge: String,
)

class KilnMarkGlanceWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val snapshot = loadSnapshot(context)
        provideContent {
            GlanceTheme {
                WidgetContent(context = context, snapshot = snapshot)
            }
        }
    }

    private suspend fun loadSnapshot(context: Context): WidgetSnapshot = withContext(Dispatchers.IO) {
        val app = context.applicationContext as? KilnMarkApp
        val latest = runCatching { app?.database?.kilnMarkDao()?.getLatestFindOnce() }.getOrNull()
        if (latest == null) {
            WidgetSnapshot(
                headline = context.getString(R.string.widget_empty_title),
                subtitle = context.getString(R.string.widget_empty_sub),
                profitBadge = context.getString(R.string.widget_cta_matrix),
            )
        } else {
            val calc = FlipMarginCalculator.calculate(
                FlipCalculationInput(
                    purchasePrice = latest.purchasePrice,
                    expectedSalePrice = latest.estimatedValue,
                    platformFeePercent = latest.platformFeePercent,
                    shippingAndPackingCost = latest.shippingCost,
                ),
            )
            WidgetSnapshot(
                headline = latest.title,
                subtitle = "${latest.origin} · ${latest.yearStart}-${latest.yearEnd}",
                profitBadge = String.format(Locale.US, "+$%.0f net", calc.netProfit),
            )
        }
    }

    @Composable
    private fun WidgetContent(context: Context, snapshot: WidgetSnapshot) {
        val macroIntent = Intent(context, MainActivity::class.java).apply {
            action = MainActivity.ACTION_MACRO_SCAN
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val matrixIntent = Intent(context, MainActivity::class.java).apply {
            action = MainActivity.ACTION_STAMP_MATRIX
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(GlanceTheme.colors.surface)
                .padding(12.dp)
                .clickable(actionStartActivity(matrixIntent)),
            verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
            Text(
                text = context.getString(R.string.app_name),
                style = TextStyle(
                    color = GlanceTheme.colors.primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Spacer(modifier = GlanceModifier.height(4.dp))
            Text(
                text = snapshot.headline,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurface,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
            )
            Text(
                text = snapshot.subtitle,
                style = TextStyle(
                    color = GlanceTheme.colors.onSurfaceVariant,
                    fontSize = 12.sp,
                ),
                maxLines = 1,
            )
            Spacer(modifier = GlanceModifier.height(8.dp))
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.Vertical.CenterVertically,
            ) {
                Text(
                    text = snapshot.profitBadge,
                    style = TextStyle(
                        color = GlanceTheme.colors.secondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                Spacer(modifier = GlanceModifier.width(8.dp))
                Text(
                    text = context.getString(R.string.widget_cta_macro),
                    style = TextStyle(
                        color = GlanceTheme.colors.primary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    modifier = GlanceModifier.clickable(actionStartActivity(macroIntent)),
                )
            }
        }
    }

    companion object {
        suspend fun refreshAll(context: Context) {
            runCatching {
                val manager = GlanceAppWidgetManager(context)
                val ids = manager.getGlanceIds(KilnMarkGlanceWidget::class.java)
                ids.forEach { glanceId ->
                    KilnMarkGlanceWidget().update(context, glanceId)
                }
            }
        }
    }
}

class KilnMarkGlanceWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = KilnMarkGlanceWidget()
}
