package com.northfield.kilnmark

import com.northfield.kilnmark.domain.DiamondClass
import com.northfield.kilnmark.domain.DiamondCodeInput
import com.northfield.kilnmark.domain.DiamondPeriod
import com.northfield.kilnmark.domain.PorcelainBackstampEngine
import com.northfield.kilnmark.domain.SilverAssayEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SilverAssayAndPorcelainTest {
    @Test
    fun london_1887_decodes_to_roman_capital_M_with_victoria_duty_mark() {
        val result = SilverAssayEngine.decodeByOfficeAndYear("london", 1887)
        assertEquals("London", result.office.name)
        assertEquals("M", result.dateLetter)
        assertEquals(1887, result.year)
        assertTrue(result.dutyMarkNote.contains("Victoria"))
    }

    @Test
    fun birmingham_1900_starts_lowercase_cycle_with_no_duty_mark() {
        val result = SilverAssayEngine.decodeByOfficeAndYear("birmingham", 1900)
        assertEquals("a", result.dateLetter)
        assertTrue(result.dutyMarkNote.contains("post-1890"))
    }

    @Test
    fun lookup_matching_years_finds_multiple_cycles_for_letter_A() {
        val matches = SilverAssayEngine.lookupMatchingYears("london", "A")
        assertTrue(matches.any { it.year == 1836 })
        assertTrue(matches.any { it.year == 1876 })
        assertTrue(matches.any { it.year == 1936 })
    }

    @Test
    fun electroplate_search_flags_epns_and_wmf() {
        val epns = SilverAssayEngine.searchElectroplate("EPNS")
        val wmf = SilverAssayEngine.searchElectroplate("WMF")
        assertTrue(epns.isNotEmpty())
        assertTrue(wmf.any { it.code.contains("WMF") })
    }

    @Test
    fun registry_diamond_switches_period_between_1867_and_1868() {
        val p1 = PorcelainBackstampEngine.decodeDiamondForYear(
            year = 1851,
            monthNumber = 5,
            dayOfMonth = 14,
            diamondClass = DiamondClass.CLASS_IV_EARTHENWARE,
        )
        assertEquals(DiamondPeriod.PERIOD_1_1842_1867, p1.period)
        assertEquals("L", p1.yearCode)
        assertEquals("E", p1.monthCode)
        assertNull(p1.ambiguityNote)

        val p1Ambiguous = PorcelainBackstampEngine.decodeDiamondForYear(1847)
        assertNotNull(p1Ambiguous.ambiguityNote)

        val p2 = PorcelainBackstampEngine.decodeDiamondForYear(1868)
        assertEquals(DiamondPeriod.PERIOD_2_1868_1883, p2.period)
        assertEquals("X", p2.yearCode)
    }

    @Test
    fun registry_diamond_from_codes_decodes_1876_november() {
        val decoded = PorcelainBackstampEngine.decodeDiamondFromCodes(
            DiamondCodeInput(
                period = DiamondPeriod.PERIOD_2_1868_1883,
                diamondClass = DiamondClass.CLASS_I_METAL,
                yearCode = "V",
                monthCode = "K",
                dayOfMonth = 22,
                parcelNumber = 4,
            ),
        )
        assertEquals(1876, decoded.year)
        assertEquals("November", decoded.monthName)
        assertEquals(22, decoded.dayOfMonth)
    }

    @Test
    fun rd_number_and_wedgwood_three_letter_decoder_work_accurately() {
        assertTrue(PorcelainBackstampEngine.estimateRdNumberWindow(15_000).contains("1884"))
        assertTrue(PorcelainBackstampEngine.estimateRdNumberWindow(250_000).contains("1890-1900"))

        val wedgwood = PorcelainBackstampEngine.decodeWedgwoodThreeLetterCode("WJL")
        assertTrue(wedgwood.contains("1883"))
        assertTrue(wedgwood.contains("Month 10"))
    }
}
