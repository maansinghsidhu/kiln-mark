package com.northfield.kilnmark.domain

enum class DiamondClass(val roman: String, val label: String) {
    CLASS_I_METAL("I", "Metalwork & Silver"),
    CLASS_II_WOOD("II", "Woodwork"),
    CLASS_III_GLASS("III", "Glassware"),
    CLASS_IV_EARTHENWARE("IV", "Porcelain & Earthenware"),
}

enum class DiamondPeriod(val label: String) {
    PERIOD_1_1842_1867("1842-1867 (Year at Top)"),
    PERIOD_2_1868_1883("1868-1883 (Year at Right)"),
}

enum class MotifCategory(val label: String) {
    CROWN("Crown"),
    ANCHOR("Anchor"),
    CROSSED_SWORDS("Crossed Swords"),
    DIAMOND_RD("Registry Diamond"),
    KNOT_WREATH("Knot / Wreath"),
    KILN_IMPRESS("Kiln Impress"),
}

data class DiamondCodeInput(
    val period: DiamondPeriod,
    val diamondClass: DiamondClass,
    val yearCode: String,
    val monthCode: String,
    val dayOfMonth: Int,
    val parcelNumber: Int,
)

data class DecodedDiamondResult(
    val period: DiamondPeriod,
    val diamondClass: DiamondClass,
    val year: Int,
    val yearCode: String,
    val monthNumber: Int,
    val monthName: String,
    val monthCode: String,
    val dayOfMonth: Int,
    val parcelNumber: Int,
    val ambiguityNote: String? = null,
)

data class PorcelainBackstampEntry(
    val id: String,
    val maker: String,
    val origin: String,
    val motif: MotifCategory,
    val eraWindow: String,
    val visualSignature: String,
    val kilnCodeTip: String,
    val reproductionAlert: String,
)

object PorcelainBackstampEngine {
    private val period1YearMap = linkedMapOf(
        "X" to 1842, "H" to 1843, "Y" to 1844, "I" to 1845, "U" to 1846,
        "W" to 1847, "Q" to 1848, "D" to 1849, "E" to 1850, "L" to 1851,
        "K" to 1852, "B" to 1853, "M" to 1854, "Z" to 1855, "F" to 1856,
        "R" to 1857, "O" to 1858, "G" to 1859, "N" to 1860, "J" to 1862,
        "S" to 1863, "P" to 1864, "T" to 1865, "V" to 1866, "C" to 1867,
    )

    private val period2YearMap = linkedMapOf(
        "X" to 1868, "H" to 1869, "C" to 1870, "A" to 1871,
        "I" to 1872, "F" to 1873, "U" to 1874, "S" to 1875,
        "V" to 1876, "P" to 1877, "D" to 1878, "Y" to 1879,
        "J" to 1880, "E" to 1881, "L" to 1882, "K" to 1883,
    )

    private val monthCodeToInfo = linkedMapOf(
        "C" to (1 to "January"),
        "G" to (2 to "February"),
        "W" to (3 to "March"),
        "H" to (4 to "April"),
        "E" to (5 to "May"),
        "M" to (6 to "June"),
        "I" to (7 to "July"),
        "R" to (8 to "August"),
        "D" to (9 to "September"),
        "B" to (10 to "October"),
        "K" to (11 to "November"),
        "A" to (12 to "December"),
    )

    val monthCodes: List<String> = monthCodeToInfo.keys.toList()

    val backstamps: List<PorcelainBackstampEntry> = listOf(
        PorcelainBackstampEntry(
            id = "wedgwood",
            maker = "Wedgwood (Etruria / Barlaston)",
            origin = "Staffordshire, England",
            motif = MotifCategory.KILN_IMPRESS,
            eraWindow = "1860-1960+",
            visualSignature = "Impressed WEDGWOOD with 3-letter kiln date code (O=1860..Z=1871); " +
                "ENGLAND added 1891.",
            kilnCodeTip = "3rd impressed letter is year code (1860-1929), 2nd is month (A-L), " +
                "1st is potter's mark.",
            reproductionAlert = "Check for 'MADE IN ENGLAND' (post-1920); modern transfers lack " +
                "crisp clay incision.",
        ),
        PorcelainBackstampEntry(
            id = "royal_worcester",
            maker = "Royal Worcester",
            origin = "Worcester, England",
            motif = MotifCategory.CROWN,
            eraWindow = "1862-1965",
            visualSignature = "Crowned circle enclosing 4 interlaced W's + 51; outer dots track " +
                "exact year 1891-1941.",
            kilnCodeTip = "1891 starts with 1 dot left of crown; count added dots up to 1915, " +
                "then stars through 1941.",
            reproductionAlert = "Post-1960 bone china drops the dot grid and uses printed Royal " +
                "Worcester crest.",
        ),
        PorcelainBackstampEntry(
            id = "meissen",
            maker = "Meissen Porzellan",
            origin = "Saxony, Germany",
            motif = MotifCategory.CROSSED_SWORDS,
            eraWindow = "1720-Present",
            visualSignature = "Underglaze cobalt Crossed Swords; Marcolini star (1774-1814), " +
                "pommels (1850-1923), dot (1924-1934).",
            kilnCodeTip = "1-4 wheel-cut cancellation lines across swords indicate factory seconds " +
                "or undecorated blanks.",
            reproductionAlert = "High forgery risk: check for overglaze printed swords, blurred " +
                "lines, or Dresden lookalikes.",
        ),
        PorcelainBackstampEntry(
            id = "spode_copeland",
            maker = "Spode / Copeland",
            origin = "Stoke-on-Trent, England",
            motif = MotifCategory.CROWN,
            eraWindow = "1833-1970",
            visualSignature = "COPELAND LATE SPODE (1847-1867), crowned Copeland & Garrett " +
                "(1833-1847), or SPODE England.",
            kilnCodeTip = "Pattern numbers (R-series or Y-series) and impressed year numerals " +
                "sit beneath the glaze.",
            reproductionAlert = "Modern transferware reissues say 'Fine Stone' or carry " +
                "dishwasher-safe icons post-1980.",
        ),
        PorcelainBackstampEntry(
            id = "minton",
            maker = "Minton & Co.",
            origin = "Stoke-on-Trent, England",
            motif = MotifCategory.KILN_IMPRESS,
            eraWindow = "1842-1942",
            visualSignature = "Impressed Minton cypher symbol (arrow, hourglass, triangle, key) " +
                "plus printed globe mark.",
            kilnCodeTip = "Each year 1842-1942 has a unique geometric impressed cipher paired " +
                "with 12 month symbols.",
            reproductionAlert = "Watch for erased or ground-down marks on unmarked Victorian " +
                "majolica.",
        ),
        PorcelainBackstampEntry(
            id = "chelsea_derby",
            maker = "Chelsea / Crown Derby",
            origin = "London & Derby, England",
            motif = MotifCategory.ANCHOR,
            eraWindow = "1755-1920",
            visualSignature = "Raised oval red/gold Anchor (Chelsea) or Crowned D / Crossed " +
                "Batons (Royal Crown Derby).",
            kilnCodeTip = "Royal Crown Derby added 'ROYAL' in 1890 and standardized year ciphers " +
                "from 1882 onward.",
            reproductionAlert = "19th-century Samson of Paris reproductions mimic the gold anchor; " +
                "verify paste translucency.",
        ),
        PorcelainBackstampEntry(
            id = "royal_doulton",
            maker = "Doulton / Royal Doulton",
            origin = "Lambeth & Burslem, England",
            motif = MotifCategory.CROWN,
            eraWindow = "1872-Present",
            visualSignature = "Lion standing atop Crown over interlaced D's ('ROYAL' granted 1901).",
            kilnCodeTip = "Small numeral right of Lion & Crown (1928+) adds to 1927 for exact " +
                "year (e.g. +5 = 1932).",
            reproductionAlert = "Pre-1901 Lambeth stoneware lacks 'ROYAL' wording and carries " +
                "impressed rosette ovals.",
        ),
        PorcelainBackstampEntry(
            id = "staffordshire_knot",
            maker = "Staffordshire Ironstone Potteries",
            origin = "Staffordshire, England",
            motif = MotifCategory.KNOT_WREATH,
            eraWindow = "1850-1915",
            visualSignature = "Three-loop Staffordshire Knot or Royal Arms shield over " +
                "IRONSTONE CHINA.",
            kilnCodeTip = "Often paired directly with an 1842-1883 Registration Diamond for " +
                "exact month/day patent dating.",
            reproductionAlert = "20th-century retro ironstone omits the registration diamond and " +
                "shows offset-printed arms.",
        ),
        PorcelainBackstampEntry(
            id = "rookwood",
            maker = "Rookwood Pottery",
            origin = "Cincinnati, Ohio, USA",
            motif = MotifCategory.KILN_IMPRESS,
            eraWindow = "1886-1967",
            visualSignature = "Impressed reversed RP monogram with up to 14 flame points " +
                "(1887-1900) + Roman numerals (1901+).",
            kilnCodeTip = "14 flames = 1900; from 1901 onward a Roman numeral below the flames " +
                "gives exact year (I=1901).",
            reproductionAlert = "Verify crisp incised clay impression and glaze pooling; cast " +
                "fakes feel chalky.",
        ),
        PorcelainBackstampEntry(
            id = "nippon_japan",
            maker = "Noritake / Nippon / Occupied Japan",
            origin = "Nagoya / Seto, Japan",
            motif = MotifCategory.KNOT_WREATH,
            eraWindow = "1891-1952",
            visualSignature = "Wreath enclosing M (Morimura), 'HAND PAINTED NIPPON' (1891-1921), " +
                "or 'OCCUPIED JAPAN' (1945-1952).",
            kilnCodeTip = "US Customs replaced 'Nippon' with 'Japan' in 1921; 'Made in Occupied " +
                "Japan' dates 1945-1952.",
            reproductionAlert = "Watch for late-20th-century green wreath transfers stamped over " +
                "old blanks without gilt wear.",
        ),
    )

    fun decodeDiamondForYear(
        year: Int,
        monthNumber: Int = 5,
        dayOfMonth: Int = 14,
        parcelNumber: Int = 3,
        diamondClass: DiamondClass = DiamondClass.CLASS_IV_EARTHENWARE,
    ): DecodedDiamondResult {
        val clampedYear = year.coerceIn(1842, 1883)
        val clampedMonth = monthNumber.coerceIn(1, 12)
        val clampedDay = dayOfMonth.coerceIn(1, 31)
        val period = if (clampedYear <= 1867) {
            DiamondPeriod.PERIOD_1_1842_1867
        } else {
            DiamondPeriod.PERIOD_2_1868_1883
        }

        val yearCode = when {
            clampedYear == 1861 -> "W"
            period == DiamondPeriod.PERIOD_1_1842_1867 ->
                period1YearMap.entries.firstOrNull { it.value == clampedYear }?.key ?: "X"
            else ->
                period2YearMap.entries.firstOrNull { it.value == clampedYear }?.key ?: "X"
        }

        val monthEntry = monthCodeToInfo.entries.firstOrNull { it.value.first == clampedMonth }
            ?: monthCodeToInfo.entries.first()

        val ambiguity = if (clampedYear == 1847 || clampedYear == 1861) {
            "Letter 'W' was used for both 1847 and 1861 in Period 1; verify glaze & style."
        } else {
            null
        }

        return DecodedDiamondResult(
            period = period,
            diamondClass = diamondClass,
            year = clampedYear,
            yearCode = yearCode,
            monthNumber = clampedMonth,
            monthName = monthEntry.value.second,
            monthCode = monthEntry.key,
            dayOfMonth = clampedDay,
            parcelNumber = parcelNumber.coerceIn(1, 99),
            ambiguityNote = ambiguity,
        )
    }

    fun decodeDiamondFromCodes(input: DiamondCodeInput): DecodedDiamondResult {
        val cleanYearCode = input.yearCode.trim().uppercase()
        val cleanMonthCode = input.monthCode.trim().uppercase()

        val year = if (input.period == DiamondPeriod.PERIOD_1_1842_1867) {
            period1YearMap[cleanYearCode] ?: 1851
        } else {
            period2YearMap[cleanYearCode] ?: 1872
        }

        val monthInfo = monthCodeToInfo[cleanMonthCode] ?: (5 to "May")
        val ambiguity = if (input.period == DiamondPeriod.PERIOD_1_1842_1867 &&
            cleanYearCode == "W"
        ) {
            "Letter 'W' represents 1847 (or 1861 reissue) in Period 1."
        } else {
            null
        }

        return DecodedDiamondResult(
            period = input.period,
            diamondClass = input.diamondClass,
            year = year,
            yearCode = cleanYearCode.ifEmpty { "X" },
            monthNumber = monthInfo.first,
            monthName = monthInfo.second,
            monthCode = cleanMonthCode.ifEmpty { "E" },
            dayOfMonth = input.dayOfMonth.coerceIn(1, 31),
            parcelNumber = input.parcelNumber.coerceIn(1, 99),
            ambiguityNote = ambiguity,
        )
    }

    fun yearCodesForPeriod(period: DiamondPeriod): List<Pair<String, Int>> {
        val source = if (period == DiamondPeriod.PERIOD_1_1842_1867) {
            period1YearMap
        } else {
            period2YearMap
        }
        return source.entries.map { it.key to it.value }
    }

    fun estimateRdNumberWindow(rdNumber: Int): String {
        return when {
            rdNumber <= 0 -> "Enter Rd. No. >= 1 (introduced Jan 1884)"
            rdNumber <= 19_753 -> "1884 (British Registered Design)"
            rdNumber <= 40_479 -> "1885 (British Registered Design)"
            rdNumber <= 141_272 -> "1886-1889 (Late Victorian)"
            rdNumber <= 366_000 -> "1890-1900 (Late Victorian)"
            rdNumber <= 575_000 -> "1901-1910 (Edwardian)"
            rdNumber <= 678_000 -> "1911-1920 (George V)"
            rdNumber <= 759_000 -> "1921-1930 (Interwar)"
            rdNumber <= 838_000 -> "1931-1939 (Pre-WWII)"
            else -> "1940+ (Mid-Century onward)"
        }
    }

    fun decodeWedgwoodThreeLetterCode(threeLetters: String): String {
        val clean = threeLetters.trim().uppercase()
        if (clean.length != 3 || !clean.all { it in 'A'..'Z' }) {
            return "Enter 3 impressed letters (e.g. OAA = 1872, WJL = 1883)."
        }
        val yearChar = clean[2]
        val monthChar = clean[1]
        val monthText = when (monthChar) {
            in 'A'..'L' -> "Month ${(monthChar - 'A') + 1}"
            else -> "Potter Month '$monthChar'"
        }
        val cycle1 = if (yearChar in 'O'..'Z') 1860 + (yearChar - 'O') else null
        val cycle2 = 1872 + (yearChar - 'A')
        val cycle3 = 1898 + (yearChar - 'A')
        val years = listOfNotNull(cycle1, cycle2, cycle3).joinToString(" / ")
        return "Wedgwood Year Letter '$yearChar' ($years) · $monthText · Potter '${clean[0]}'"
    }

    fun filterBackstamps(
        motif: MotifCategory? = null,
        query: String = "",
    ): List<PorcelainBackstampEntry> {
        val tokens = query.trim().lowercase().split(Regex("\\s+")).filter { it.length >= 2 }
        return backstamps.filter { entry ->
            val motifOk = motif == null || entry.motif == motif
            val haystack = "${entry.maker} ${entry.origin} ${entry.visualSignature}".lowercase()
            val textOk = tokens.isEmpty() || tokens.any { token -> haystack.contains(token) }
            motifOk && textOk
        }
    }
}
