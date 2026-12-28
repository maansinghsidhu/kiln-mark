package com.northfield.kilnmark.domain

import kotlin.math.roundToInt

enum class PlatformPreset(val label: String, val feePercent: Double) {
    EBAY("eBay (13.25%)", 13.25),
    ETSY("Etsy (9.5%)", 9.5),
    CHAIRISH("Chairish (20.0%)", 20.0),
    AUCTION_HOUSE("Auction (15.0%)", 15.0),
    ANTIQUE_BOOTH("Booth (10.0%)", 10.0),
    PRIVATE_CASH("Private (0%)", 0.0),
}

enum class DealRating {
    STRONG_FLIP,
    MODERATE,
    THIN_MARGIN,
    PASS,
}

data class FlipCalculationInput(
    val purchasePrice: Double,
    val expectedSalePrice: Double,
    val platformFeePercent: Double,
    val shippingAndPackingCost: Double,
    val restorationCost: Double = 0.0,
)

data class FlipCalculationResult(
    val grossSalePrice: Double,
    val platformFees: Double,
    val totalCostBasis: Double,
    val netProfit: Double,
    val profitMarginPercent: Double,
    val roiPercent: Double,
    val breakevenSalePrice: Double,
    val rating: DealRating,
)

data class CategoryFlipMetric(
    val category: ItemCategory,
    val itemCount: Int,
    val totalInvested: Double,
    val totalEstimatedValue: Double,
    val estimatedNetProfit: Double,
)

object FlipMarginCalculator {
    fun calculate(input: FlipCalculationInput): FlipCalculationResult {
        val purchase = input.purchasePrice.coerceAtLeast(0.0)
        val sale = input.expectedSalePrice.coerceAtLeast(0.0)
        val feePct = input.platformFeePercent.coerceIn(0.0, 95.0)
        val shipping = input.shippingAndPackingCost.coerceAtLeast(0.0)
        val restoration = input.restorationCost.coerceAtLeast(0.0)

        val fees = round2(sale * (feePct / 100.0))
        val costBasis = round2(purchase + shipping + restoration)
        val netProfit = round2(sale - fees - costBasis)

        val marginPct = if (sale > 0.0) round2((netProfit / sale) * 100.0) else 0.0
        val roiPct = if (costBasis > 0.0) round2((netProfit / costBasis) * 100.0) else 0.0
        val feeFactor = (1.0 - (feePct / 100.0)).coerceAtLeast(0.05)
        val breakeven = round2(costBasis / feeFactor)

        val rating = when {
            netProfit <= 0.0 -> DealRating.PASS
            roiPct >= 80.0 && netProfit >= 25.0 -> DealRating.STRONG_FLIP
            roiPct >= 30.0 && netProfit >= 10.0 -> DealRating.MODERATE
            else -> DealRating.THIN_MARGIN
        }

        return FlipCalculationResult(
            grossSalePrice = round2(sale),
            platformFees = fees,
            totalCostBasis = costBasis,
            netProfit = netProfit,
            profitMarginPercent = marginPct,
            roiPercent = roiPct,
            breakevenSalePrice = breakeven,
            rating = rating,
        )
    }

    private fun round2(value: Double): Double {
        return (value * 100.0).roundToInt() / 100.0
    }
}
