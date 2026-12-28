package com.northfield.kilnmark.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.Locale

@Serializable
data class ExportableThriftFind(
    val id: String,
    val title: String,
    val category: ItemCategory,
    val makerName: String,
    val origin: String,
    val yearStart: Int,
    val yearEnd: Int,
    val dateLetterOrCode: String,
    val purityOrBody: String,
    val purchasePrice: Double,
    val estimatedValue: Double,
    val platformFeePercent: Double,
    val shippingCost: Double,
    val notes: String,
    val reproductionWarning: String,
    val updatedAtMillis: Long,
)

@Serializable
data class KilnMarkBackupEnvelope(
    val schemaVersion: Int = 1,
    val exportedAtMillis: Long,
    val finds: List<ExportableThriftFind>,
)

object ExportFormatter {
    const val MAX_IMPORT_BYTES = 2 * 1024 * 1024
    const val MAX_IMPORT_RECORDS = 500

    private val jsonCodec = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun sanitizeCsvCell(raw: String): String {
        val cleaned = raw.replace("\r\n", " ").replace('\n', ' ').replace('\r', ' ')
        val trimmed = cleaned.trimStart()
        val firstRaw = cleaned.firstOrNull()
        val firstTrimmed = trimmed.firstOrNull()
        val dangerousPrefix =
            (firstRaw == '=' || firstRaw == '+' || firstRaw == '-' ||
                firstRaw == '@' || firstRaw == '\t' || firstRaw == '\r') ||
                (firstTrimmed == '=' || firstTrimmed == '+' ||
                    firstTrimmed == '-' || firstTrimmed == '@')
        val safeValue = if (dangerousPrefix) "'$cleaned" else cleaned
        val escapedQuotes = safeValue.replace("\"", "\"\"")
        return "\"$escapedQuotes\""
    }

    fun toCsv(finds: List<ExportableThriftFind>): String {
        val header = listOf(
            "Title",
            "Category",
            "Maker",
            "Origin",
            "Era",
            "MarkCode",
            "PurityOrBody",
            "PurchasePrice",
            "EstimatedValue",
            "NetFlipProfit",
            "ReproductionFlag",
            "Notes",
        ).joinToString(",") { sanitizeCsvCell(it) }

        val rows = finds.map { item ->
            val calc = FlipMarginCalculator.calculate(
                FlipCalculationInput(
                    purchasePrice = item.purchasePrice,
                    expectedSalePrice = item.estimatedValue,
                    platformFeePercent = item.platformFeePercent,
                    shippingAndPackingCost = item.shippingCost,
                ),
            )
            val era = if (item.yearStart == item.yearEnd) {
                "${item.yearStart}"
            } else {
                "${item.yearStart}-${item.yearEnd}"
            }
            listOf(
                item.title,
                item.category.name,
                item.makerName,
                item.origin,
                era,
                item.dateLetterOrCode,
                item.purityOrBody,
                formatAmount(item.purchasePrice),
                formatAmount(item.estimatedValue),
                formatAmount(calc.netProfit),
                item.reproductionWarning,
                item.notes,
            ).joinToString(",") { sanitizeCsvCell(it) }
        }
        return (listOf(header) + rows).joinToString("\n")
    }

    fun toPlainTextSummary(finds: List<ExportableThriftFind>): String {
        if (finds.isEmpty()) return "KilnMark Field Ledger — No saved finds yet."
        val sb = StringBuilder()
        sb.appendLine("KILNMARK FIELD APPRAISAL LEDGER (${finds.size} items)")
        sb.appendLine("================================================")
        finds.forEachIndexed { idx, item ->
            val calc = FlipMarginCalculator.calculate(
                FlipCalculationInput(
                    purchasePrice = item.purchasePrice,
                    expectedSalePrice = item.estimatedValue,
                    platformFeePercent = item.platformFeePercent,
                    shippingAndPackingCost = item.shippingCost,
                ),
            )
            sb.appendLine("${idx + 1}. ${item.title} [${item.category.name}]")
            sb.appendLine("   Maker/Origin: ${item.makerName} · ${item.origin} (${item.yearStart}-${item.yearEnd})")
            sb.appendLine("   Mark/Purity: ${item.dateLetterOrCode} · ${item.purityOrBody}")
            sb.appendLine(
                "   Cost: $${formatAmount(item.purchasePrice)} | Est: $${formatAmount(item.estimatedValue)} | " +
                    "Net: $${formatAmount(calc.netProfit)} (${formatAmount(calc.roiPercent)}% ROI)",
            )
            if (item.reproductionWarning.isNotBlank()) {
                sb.appendLine("   Warning: ${item.reproductionWarning}")
            }
            if (item.notes.isNotBlank()) {
                sb.appendLine("   Notes: ${item.notes}")
            }
            sb.appendLine()
        }
        return sb.toString().trimEnd()
    }

    fun toBackupJson(finds: List<ExportableThriftFind>, nowMillis: Long): String {
        return jsonCodec.encodeToString(
            KilnMarkBackupEnvelope(
                exportedAtMillis = nowMillis,
                finds = finds.take(MAX_IMPORT_RECORDS),
            ),
        )
    }

    fun parseBackupJson(rawBytes: ByteArray): Result<List<ExportableThriftFind>> {
        if (rawBytes.size > MAX_IMPORT_BYTES) {
            return Result.failure(IllegalArgumentException("Backup exceeds 2 MB safety limit."))
        }
        return runCatching {
            val text = rawBytes.toString(Charsets.UTF_8)
            val envelope = jsonCodec.decodeFromString<KilnMarkBackupEnvelope>(text)
            require(envelope.finds.size <= MAX_IMPORT_RECORDS) {
                "Backup exceeds $MAX_IMPORT_RECORDS item limit."
            }
            envelope.finds.map { find ->
                find.copy(
                    title = find.title.take(120),
                    makerName = find.makerName.take(120),
                    origin = find.origin.take(120),
                    notes = find.notes.take(500),
                )
            }
        }
    }

    private fun formatAmount(value: Double): String {
        return String.format(Locale.US, "%.2f", value)
    }
}
