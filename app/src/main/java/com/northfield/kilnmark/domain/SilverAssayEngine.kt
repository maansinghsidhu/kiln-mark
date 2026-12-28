package com.northfield.kilnmark.domain

object SilverAssayEngine {
    private val std20Letters = listOf(
        "A", "B", "C", "D", "E", "F", "G", "H", "I", "K",
        "L", "M", "N", "O", "P", "Q", "R", "S", "T", "U",
    )

    private val std20Lower = std20Letters.map { it.lowercase() }

    private val std25Letters = listOf(
        "A", "B", "C", "D", "E", "F", "G", "H", "I", "K",
        "L", "M", "N", "O", "P", "Q", "R", "S", "T", "U",
        "V", "W", "X", "Y", "Z",
    )

    private val std25Lower = std25Letters.map { it.lowercase() }

    private val londonCycles = listOf(
        DateCycle(
            1836,
            1855,
            std20Letters,
            ShieldStyle.ESCUTCHEON_NOTCHED,
            LetterFontStyle.BLACKLETTER_GOTHIC,
            "William IV / Victoria",
        ),
        DateCycle(
            1856,
            1875,
            std20Lower,
            ShieldStyle.CLIPPED_RECTANGLE,
            LetterFontStyle.BLACKLETTER_GOTHIC,
            "Queen Victoria",
        ),
        DateCycle(
            1876,
            1895,
            std20Letters,
            ShieldStyle.POINTED_SHIELD,
            LetterFontStyle.ROMAN_CAPITALS,
            "Queen Victoria",
        ),
        DateCycle(
            1896,
            1915,
            std20Lower,
            ShieldStyle.POINTED_SHIELD,
            LetterFontStyle.LOWERCASE_ROMAN,
            "Victoria / Edward VII / George V",
        ),
        DateCycle(
            1916,
            1935,
            std20Lower,
            ShieldStyle.CUSPED_OCTAGON,
            LetterFontStyle.LOWERCASE_ROMAN,
            "George V",
        ),
        DateCycle(
            1936,
            1955,
            std20Letters,
            ShieldStyle.CLIPPED_RECTANGLE,
            LetterFontStyle.ROMAN_CAPITALS,
            "George VI / Elizabeth II",
        ),
        DateCycle(
            1956,
            1974,
            std20Lower,
            ShieldStyle.CUSPED_OCTAGON,
            LetterFontStyle.LOWERCASE_ROMAN,
            "Elizabeth II",
        ),
        DateCycle(
            1975,
            1999,
            std25Letters,
            ShieldStyle.ESCUTCHEON_NOTCHED,
            LetterFontStyle.SANS_MODERN,
            "Elizabeth II",
        ),
    )

    private val birminghamCycles = listOf(
        DateCycle(
            1824,
            1848,
            std25Letters,
            ShieldStyle.CUSPED_OCTAGON,
            LetterFontStyle.BLACKLETTER_GOTHIC,
            "George IV / Victoria",
        ),
        DateCycle(
            1849,
            1874,
            std25Letters,
            ShieldStyle.OVAL_CARTOUCHE,
            LetterFontStyle.ROMAN_CAPITALS,
            "Queen Victoria",
        ),
        DateCycle(
            1875,
            1899,
            std25Lower,
            ShieldStyle.CLIPPED_RECTANGLE,
            LetterFontStyle.BLACKLETTER_GOTHIC,
            "Queen Victoria",
        ),
        DateCycle(
            1900,
            1924,
            std25Lower,
            ShieldStyle.POINTED_SHIELD,
            LetterFontStyle.LOWERCASE_ROMAN,
            "Victoria / Edward VII / George V",
        ),
        DateCycle(
            1925,
            1949,
            std25Letters,
            ShieldStyle.ESCUTCHEON_NOTCHED,
            LetterFontStyle.ROMAN_CAPITALS,
            "George V / George VI",
        ),
        DateCycle(
            1950,
            1974,
            std25Letters,
            ShieldStyle.CLIPPED_RECTANGLE,
            LetterFontStyle.LOMBARDIC,
            "George VI / Elizabeth II",
        ),
        DateCycle(
            1975,
            1999,
            std25Letters,
            ShieldStyle.ESCUTCHEON_NOTCHED,
            LetterFontStyle.SANS_MODERN,
            "Elizabeth II",
        ),
    )

    private val sheffieldCycles = listOf(
        DateCycle(
            1844,
            1867,
            std20Letters + listOf("V", "W", "X", "Y"),
            ShieldStyle.POINTED_SHIELD,
            LetterFontStyle.ROMAN_CAPITALS,
            "Queen Victoria",
        ),
        DateCycle(
            1868,
            1892,
            std25Letters,
            ShieldStyle.CLIPPED_RECTANGLE,
            LetterFontStyle.LOMBARDIC,
            "Queen Victoria",
        ),
        DateCycle(
            1893,
            1917,
            std25Lower,
            ShieldStyle.ESCUTCHEON_NOTCHED,
            LetterFontStyle.LOWERCASE_ROMAN,
            "Victoria / Edward VII / George V",
        ),
        DateCycle(
            1918,
            1942,
            std25Lower,
            ShieldStyle.CLIPPED_RECTANGLE,
            LetterFontStyle.BLACKLETTER_GOTHIC,
            "George V / George VI",
        ),
        DateCycle(
            1943,
            1967,
            std25Letters,
            ShieldStyle.CUSPED_OCTAGON,
            LetterFontStyle.ROMAN_CAPITALS,
            "George VI / Elizabeth II",
        ),
        DateCycle(
            1968,
            1974,
            std25Letters.take(7),
            ShieldStyle.OVAL_CARTOUCHE,
            LetterFontStyle.LOWERCASE_ROMAN,
            "Elizabeth II",
        ),
        DateCycle(
            1975,
            1999,
            std25Letters,
            ShieldStyle.ESCUTCHEON_NOTCHED,
            LetterFontStyle.SANS_MODERN,
            "Elizabeth II",
        ),
    )

    private val chesterCycles = listOf(
        DateCycle(
            1839,
            1863,
            std25Letters,
            ShieldStyle.CLIPPED_RECTANGLE,
            LetterFontStyle.BLACKLETTER_GOTHIC,
            "Queen Victoria",
        ),
        DateCycle(
            1864,
            1883,
            std20Letters,
            ShieldStyle.POINTED_SHIELD,
            LetterFontStyle.ROMAN_CAPITALS,
            "Queen Victoria",
        ),
        DateCycle(
            1884,
            1900,
            std20Letters.take(17),
            ShieldStyle.ESCUTCHEON_NOTCHED,
            LetterFontStyle.LOMBARDIC,
            "Queen Victoria",
        ),
        DateCycle(
            1901,
            1925,
            std25Letters,
            ShieldStyle.CUSPED_OCTAGON,
            LetterFontStyle.ROMAN_CAPITALS,
            "Edward VII / George V",
        ),
        DateCycle(
            1926,
            1950,
            std25Lower,
            ShieldStyle.CLIPPED_RECTANGLE,
            LetterFontStyle.LOWERCASE_ROMAN,
            "George V / George VI",
        ),
        DateCycle(
            1951,
            1962,
            std25Letters.take(12),
            ShieldStyle.POINTED_SHIELD,
            LetterFontStyle.ROMAN_CAPITALS,
            "George VI / Elizabeth II (Closed 1962)",
        ),
    )

    private val edinburghCycles = listOf(
        DateCycle(
            1832,
            1856,
            std25Letters,
            ShieldStyle.ESCUTCHEON_NOTCHED,
            LetterFontStyle.ROMAN_CAPITALS,
            "William IV / Victoria",
        ),
        DateCycle(
            1857,
            1881,
            std25Letters,
            ShieldStyle.CLIPPED_RECTANGLE,
            LetterFontStyle.BLACKLETTER_GOTHIC,
            "Queen Victoria",
        ),
        DateCycle(
            1882,
            1906,
            std25Lower,
            ShieldStyle.POINTED_SHIELD,
            LetterFontStyle.BLACKLETTER_GOTHIC,
            "Victoria / Edward VII",
        ),
        DateCycle(
            1907,
            1931,
            std25Lower,
            ShieldStyle.CUSPED_OCTAGON,
            LetterFontStyle.LOWERCASE_ROMAN,
            "Edward VII / George V",
        ),
        DateCycle(
            1932,
            1956,
            std25Letters,
            ShieldStyle.OVAL_CARTOUCHE,
            LetterFontStyle.LOMBARDIC,
            "George V / George VI / Elizabeth II",
        ),
        DateCycle(
            1957,
            1974,
            std25Lower.take(18),
            ShieldStyle.CLIPPED_RECTANGLE,
            LetterFontStyle.LOWERCASE_ROMAN,
            "Elizabeth II",
        ),
    )

    private val dublinCycles = listOf(
        DateCycle(
            1846,
            1870,
            std25Letters,
            ShieldStyle.OVAL_CARTOUCHE,
            LetterFontStyle.LOWERCASE_ROMAN,
            "Queen Victoria",
        ),
        DateCycle(
            1871,
            1895,
            std25Letters,
            ShieldStyle.POINTED_SHIELD,
            LetterFontStyle.ROMAN_CAPITALS,
            "Queen Victoria",
        ),
        DateCycle(
            1896,
            1915,
            std20Letters,
            ShieldStyle.CLIPPED_RECTANGLE,
            LetterFontStyle.ROMAN_CAPITALS,
            "Victoria / Edward VII / George V",
        ),
        DateCycle(
            1916,
            1941,
            std25Lower,
            ShieldStyle.CUSPED_OCTAGON,
            LetterFontStyle.BLACKLETTER_GOTHIC,
            "Irish Free State",
        ),
    )

    private val continentalCycles = listOf(
        DateCycle(
            1838,
            1972,
            listOf("M1", "M2"),
            ShieldStyle.CUSPED_OCTAGON,
            LetterFontStyle.ROMAN_CAPITALS,
            "French Minerva / German Crescent & Crown",
        ),
        DateCycle(
            1886,
            1980,
            listOf("800", "835", "925"),
            ShieldStyle.OVAL_CARTOUCHE,
            LetterFontStyle.SANS_MODERN,
            "German Reichsilbergesetz 1886+",
        ),
    )

    val offices: List<AssayOffice> = listOf(
        AssayOffice(
            id = "london",
            name = "London",
            region = "England",
            townMarkSymbol = "Leopard's Head",
            townMarkDescription = "Uncrowned leopard's head (1822 onward; crowned prior to 1821).",
            purityMarkDescription = "Lion Passant (.925 Sterling) or Britannia (.958).",
            defaultPurity = PurityStandard.STERLING_925,
            cycles = londonCycles,
        ),
        AssayOffice(
            id = "birmingham",
            name = "Birmingham",
            region = "England",
            townMarkSymbol = "Anchor",
            townMarkDescription = "Vertical anchor inside square or shield (founded 1773).",
            purityMarkDescription = "Lion Passant (.925 Sterling).",
            defaultPurity = PurityStandard.STERLING_925,
            cycles = birminghamCycles,
        ),
        AssayOffice(
            id = "sheffield",
            name = "Sheffield",
            region = "England",
            townMarkSymbol = "Crown / York Rose",
            townMarkDescription = "Crown (1773-1974); Tudor/York Rose (1975 onward).",
            purityMarkDescription = "Lion Passant (.925 Sterling).",
            defaultPurity = PurityStandard.STERLING_925,
            cycles = sheffieldCycles,
        ),
        AssayOffice(
            id = "chester",
            name = "Chester",
            region = "England",
            townMarkSymbol = "Sword & 3 Wheatsheaves",
            townMarkDescription = "Dagger upright between three wheatsheaves (closed 1962).",
            purityMarkDescription = "Lion Passant (.925 Sterling).",
            defaultPurity = PurityStandard.STERLING_925,
            cycles = chesterCycles,
        ),
        AssayOffice(
            id = "edinburgh",
            name = "Edinburgh",
            region = "Scotland",
            townMarkSymbol = "Three-Turreted Castle",
            townMarkDescription = "Triple-towered castle mark of Edinburgh Assay Office.",
            purityMarkDescription = "Thistle mark (.925 Sterling; Lion Rampant post-1975).",
            defaultPurity = PurityStandard.STERLING_925,
            cycles = edinburghCycles,
        ),
        AssayOffice(
            id = "dublin",
            name = "Dublin",
            region = "Ireland",
            townMarkSymbol = "Crowned Harp",
            townMarkDescription = "Crowned Irish harp paired with seated Hibernia mark.",
            purityMarkDescription = "Crowned Harp (.925 Sterling) + Hibernia.",
            defaultPurity = PurityStandard.STERLING_925,
            cycles = dublinCycles,
        ),
        AssayOffice(
            id = "continental",
            name = "Continental Europe",
            region = "France / Germany",
            townMarkSymbol = "Minerva / Crescent & Crown",
            townMarkDescription = "French Minerva head (1=.950, 2=.800) or German Crescent & Crown.",
            purityMarkDescription = "800 / 835 / 925 / 950 numeric purity punch.",
            defaultPurity = PurityStandard.CONTINENTAL_800,
            cycles = continentalCycles,
        ),
    )

    val electroplateMarks: List<ElectroplateMark> = listOf(
        ElectroplateMark(
            code = "EPNS",
            makerOrOrigin = "British / Commonwealth Electroplate",
            metalBase = "Nickel silver (copper-zinc-nickel) with silver plating",
            eraWindow = "1840-Present",
            warningNote = "Not solid silver. Value relies on maker/pattern (e.g. Mappin & Webb, Walker & Hall).",
        ),
        ElectroplateMark(
            code = "EPBM",
            makerOrOrigin = "Britannia Metal Electroplate",
            metalBase = "Pewter/tin-antimony alloy with silver electroplate",
            eraWindow = "1845-1930",
            warningNote = "Soft pewter base; often Victorian teapots. Never solid sterling.",
        ),
        ElectroplateMark(
            code = "A1 / Triple Plate",
            makerOrOrigin = "Elkington / Sheffield / Meriden",
            metalBase = "Heavy-grade electroplate on nickel or copper",
            eraWindow = "1850-1940",
            warningNote = "A1 denotes highest plating thickness, not .925 silver.",
        ),
        ElectroplateMark(
            code = "Crossed Keys / Arrows",
            makerOrOrigin = "Pseudo-Hallmarks (Sheffield / Birmingham Plate)",
            metalBase = "Copper-nickel or fused Old Sheffield Plate",
            eraWindow = "1780-1910",
            warningNote = "Designed to mimic sterling punch rows. Check for Lion Passant before pricing as silver.",
        ),
        ElectroplateMark(
            code = "WMF 90 / I/O",
            makerOrOrigin = "Württembergische Metallwarenfabrik (Germany)",
            metalBase = "90g silver deposit per 24 pieces (silverplate)",
            eraWindow = "1880-1970",
            warningNote = "90 or 100 in a square denotes plate thickness, NOT .900 silver fineness.",
        ),
        ElectroplateMark(
            code = "Christofle OC + Balance",
            makerOrOrigin = "Orfèvrerie Christofle (Paris)",
            metalBase = "High-luxury French silverplate on alfenide/nickel",
            eraWindow = "1844-Present",
            warningNote = "Plated unless stamped with French Minerva head in octagonal/clipped cartouche.",
        ),
    )

    fun officeById(id: String): AssayOffice {
        return offices.firstOrNull { it.id == id } ?: offices.first()
    }

    fun decodeByOfficeAndYear(officeId: String, year: Int): DecodedAssayResult {
        val office = officeById(officeId)
        val clampedYear = year.coerceIn(1824, 1999)
        val exactCycle = office.cycles.firstOrNull { clampedYear in it.startYear..it.endYear }
        val cycle = exactCycle ?: office.cycles.minByOrNull {
            kotlin.math.abs(clampedYear - ((it.startYear + it.endYear) / 2))
        } ?: office.cycles.first()

        val letter = cycle.letterForYear(clampedYear) ?: cycle.letters.first()
        val isEstimated = exactCycle == null || cycle.letterForYear(clampedYear) == null
        val dutyNote = dutyMarkForYear(office.id, clampedYear)

        return DecodedAssayResult(
            office = office,
            cycle = cycle,
            year = clampedYear,
            dateLetter = letter,
            dutyMarkNote = dutyNote,
            purity = office.defaultPurity,
            isEstimatedCycle = isEstimated,
        )
    }

    fun lookupMatchingYears(officeId: String, dateLetter: String): List<DecodedAssayResult> {
        val office = officeById(officeId)
        val results = mutableListOf<DecodedAssayResult>()
        for (cycle in office.cycles) {
            val year = cycle.yearForLetter(dateLetter)
            if (year != null) {
                results.add(decodeByOfficeAndYear(office.id, year))
            }
        }
        return results
    }

    fun dutyMarkForYear(officeId: String, year: Int): String {
        if (officeId == "continental") {
            return "National fineness punch (.800 / .950); British duty marks not applied."
        }
        return when {
            year in 1830..1837 -> "William IV sovereign profile duty mark (1830-1837)."
            year in 1838..1890 -> "Queen Victoria young head duty mark (abolished April 1890)."
            year in 1934..1935 -> "Optional George V & Queen Mary Silver Jubilee double-profile mark."
            year == 1953 -> "Optional Queen Elizabeth II Coronation commemorative profile mark."
            year == 1977 -> "Optional Queen Elizabeth II Silver Jubilee commemorative profile mark."
            else -> "No sovereign duty mark (post-1890 standard assay row)."
        }
    }

    fun searchElectroplate(query: String): List<ElectroplateMark> {
        val clean = query.trim()
        if (clean.isEmpty()) return electroplateMarks
        return electroplateMarks.filter {
            it.code.contains(clean, ignoreCase = true) ||
                it.makerOrOrigin.contains(clean, ignoreCase = true) ||
                it.warningNote.contains(clean, ignoreCase = true)
        }
    }
}
