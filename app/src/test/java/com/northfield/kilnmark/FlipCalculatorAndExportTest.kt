package com.northfield.kilnmark

import com.northfield.kilnmark.domain.DealRating
import com.northfield.kilnmark.domain.ExportFormatter
import com.northfield.kilnmark.domain.ExportableThriftFind
import com.northfield.kilnmark.domain.FlipCalculationInput
import com.northfield.kilnmark.domain.FlipMarginCalculator
import com.northfield.kilnmark.domain.ItemCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FlipCalculatorAndExportTest {
    @Test
    fun flip_calculator_computes_strong_flip_and_breakeven() {
        val result = FlipMarginCalculator.calculate(
            FlipCalculationInput(
                purchasePrice = 15.0,
                expectedSalePrice = 100.0,
                platformFeePercent = 13.25,
                shippingAndPackingCost = 10.0,
                restorationCost = 5.0,
            ),
        )
        assertEquals(13.25, result.platformFees, 0.01)
        assertEquals(30.0, result.totalCostBasis, 0.01)
        assertEquals(56.75, result.netProfit, 0.01)
        assertEquals(DealRating.STRONG_FLIP, result.rating)
        assertTrue(result.breakevenSalePrice > 30.0)
    }

    @Test
    fun flip_calculator_clamps_negative_inputs_and_flags_loss() {
        val result = FlipMarginCalculator.calculate(
            FlipCalculationInput(
                purchasePrice = 80.0,
                expectedSalePrice = 50.0,
                platformFeePercent = 15.0,
                shippingAndPackingCost = 10.0,
            ),
        )
        assertEquals(DealRating.PASS, result.rating)
        assertTrue(result.netProfit < 0.0)
    }

    @Test
    fun csv_sanitizer_neutralizes_formula_injection_prefixes() {
        assertEquals("\"'=CMD('calc')\"", ExportFormatter.sanitizeCsvCell("=CMD('calc')"))
        assertEquals("\"'+SUM(A1:A2)\"", ExportFormatter.sanitizeCsvCell("+SUM(A1:A2)"))
        assertEquals("\"'-12.50\"", ExportFormatter.sanitizeCsvCell("-12.50"))
        assertEquals("\"'@IMPORTXML\"", ExportFormatter.sanitizeCsvCell("@IMPORTXML"))
        assertEquals("\"'\tTAB\"", ExportFormatter.sanitizeCsvCell("\tTAB"))
    }

    @Test
    fun json_backup_roundtrips_and_rejects_oversized_payloads() {
        val sample = ExportableThriftFind(
            id = "find-1",
            title = "Birmingham 1904 Silver Vesta",
            category = ItemCategory.SILVER,
            makerName = "Deakin & Francis",
            origin = "Birmingham, England",
            yearStart = 1904,
            yearEnd = 1904,
            dateLetterOrCode = "e",
            purityOrBody = "Sterling Silver (.925)",
            purchasePrice = 18.0,
            estimatedValue = 95.0,
            platformFeePercent = 13.25,
            shippingCost = 8.0,
            notes = "Clean snap hinge",
            reproductionWarning = "",
            updatedAtMillis = 1_700_000_000_000L,
        )
        val json = ExportFormatter.toBackupJson(listOf(sample), 1_700_000_000_000L)
        val restored = ExportFormatter.parseBackupJson(json.toByteArray(Charsets.UTF_8))
        assertTrue(restored.isSuccess)
        assertEquals(1, restored.getOrThrow().size)
        assertEquals("Birmingham 1904 Silver Vesta", restored.getOrThrow().first().title)

        val oversized = ByteArray(ExportFormatter.MAX_IMPORT_BYTES + 10) { 'a'.code.toByte() }
        val rejected = ExportFormatter.parseBackupJson(oversized)
        assertTrue(rejected.isFailure)
    }
}
