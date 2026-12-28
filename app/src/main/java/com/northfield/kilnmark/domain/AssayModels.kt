package com.northfield.kilnmark.domain

import kotlinx.serialization.Serializable

enum class AtlasMode {
    SILVER_ASSAY,
    PORCELAIN_DIAMOND,
}

enum class ShieldStyle {
    POINTED_SHIELD,
    CLIPPED_RECTANGLE,
    CUSPED_OCTAGON,
    OVAL_CARTOUCHE,
    ESCUTCHEON_NOTCHED,
}

enum class LetterFontStyle {
    ROMAN_CAPITALS,
    BLACKLETTER_GOTHIC,
    LOMBARDIC,
    LOWERCASE_ROMAN,
    SANS_MODERN,
}

enum class PurityStandard(val fineness: String, val displayLabel: String) {
    STERLING_925(".925", "Sterling Silver (.925)"),
    BRITANNIA_958(".958", "Britannia Silver (.958)"),
    CONTINENTAL_800(".800", "Continental (.800)"),
    MINERVA_950(".950", "French Minerva (.950)"),
    ELECTROPLATE("EPNS", "Electroplated Nickel Silver"),
}

data class DateCycle(
    val startYear: Int,
    val endYear: Int,
    val letters: List<String>,
    val shieldStyle: ShieldStyle,
    val fontStyle: LetterFontStyle,
    val monarchHint: String,
) {
    fun letterForYear(year: Int): String? {
        if (year < startYear || year > endYear) return null
        val index = year - startYear
        return letters.getOrNull(index)
    }

    fun yearForLetter(letter: String): Int? {
        val idx = letters.indexOfFirst { it.equals(letter.trim(), ignoreCase = false) }
        return if (idx >= 0) startYear + idx else null
    }
}

data class AssayOffice(
    val id: String,
    val name: String,
    val region: String,
    val townMarkSymbol: String,
    val townMarkDescription: String,
    val purityMarkDescription: String,
    val defaultPurity: PurityStandard,
    val cycles: List<DateCycle>,
)

data class DecodedAssayResult(
    val office: AssayOffice,
    val cycle: DateCycle,
    val year: Int,
    val dateLetter: String,
    val dutyMarkNote: String,
    val purity: PurityStandard,
    val isEstimatedCycle: Boolean,
)

data class ElectroplateMark(
    val code: String,
    val makerOrOrigin: String,
    val metalBase: String,
    val eraWindow: String,
    val warningNote: String,
)

@Serializable
enum class ItemCategory {
    SILVER,
    PORCELAIN,
    STONEWARE,
    ELECTROPLATE,
}
