package com.example

import com.example.calendar.PaOCalendarEngine
import com.example.model.DisplayLanguage
import com.example.model.HolidayCategory
import com.example.model.MoonPhase
import com.example.model.NumeralStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class PaOCalendarEngineTest {

    @Test
    fun `verify November 27 2026 is Tazaungmon Waning 3 ME 1388`() {
        val date = LocalDate.of(2026, 11, 27)
        val lunar = PaOCalendarEngine.localDateToPaOLunarDate(date)
        assertEquals(1388, lunar.myanmarYear)
        assertEquals(8, lunar.monthIndex) // Tazaungmon / Ta-Htein
        assertEquals(MoonPhase.WANING, lunar.moonPhase)
        assertEquals(3, lunar.fortnightDay)
        assertEquals(2, lunar.yearType) // 1388 is Big Watat
    }

    @Test
    fun `verify July 29 2026 is Second Waso Full Moon ME 1388`() {
        val date = LocalDate.of(2026, 7, 29)
        val lunar = PaOCalendarEngine.localDateToPaOLunarDate(date)
        assertEquals(1388, lunar.myanmarYear)
        assertEquals(4, lunar.monthIndex)
        assertEquals(1, lunar.monthType) // Second Waso
        assertEquals(MoonPhase.FULL_MOON, lunar.moonPhase)
        assertEquals(15, lunar.fortnightDay)
    }

    @Test
    fun `verify PaO National Day 2026 on March 2 2026`() {
        val date = LocalDate.of(2026, 3, 2)
        val lunar = PaOCalendarEngine.localDateToPaOLunarDate(date)
        assertEquals(1387, lunar.myanmarYear)
        assertEquals(12, lunar.monthIndex) // Tabaung / Dein-Thi
        assertEquals(MoonPhase.FULL_MOON, lunar.moonPhase)
        assertTrue(lunar.holidays.any { it.category == HolidayCategory.PAO_CULTURAL && it.titleEn.contains("Pa'O National Day") })
    }

    @Test
    fun `verify PaO National Day 2025 on March 13 2025`() {
        val date = LocalDate.of(2025, 3, 13)
        val lunar = PaOCalendarEngine.localDateToPaOLunarDate(date)
        assertEquals(1386, lunar.myanmarYear)
        assertEquals(12, lunar.monthIndex)
        assertEquals(MoonPhase.FULL_MOON, lunar.moonPhase)
        assertTrue(lunar.holidays.any { it.titleEn.contains("Pa'O National Day") })
    }

    @Test
    fun `verify August 1 2023 is Second Waso Full Moon ME 1385`() {
        val date = LocalDate.of(2023, 8, 1)
        val lunar = PaOCalendarEngine.localDateToPaOLunarDate(date)
        assertEquals(1385, lunar.myanmarYear)
        assertEquals(4, lunar.monthIndex)
        assertEquals(1, lunar.monthType)
        assertEquals(MoonPhase.FULL_MOON, lunar.moonPhase)
    }

    @Test
    fun `verify July 31 2015 is Second Waso Full Moon ME 1377`() {
        val date = LocalDate.of(2015, 7, 31)
        val lunar = PaOCalendarEngine.localDateToPaOLunarDate(date)
        assertEquals(1377, lunar.myanmarYear)
        assertEquals(4, lunar.monthIndex)
        assertEquals(1, lunar.monthType)
        assertEquals(MoonPhase.FULL_MOON, lunar.moonPhase)
    }

    @Test
    fun `verify lunar to gregorian round trip for Tabaung Full Moon 1387`() {
        val jdn = PaOCalendarEngine.lunarToJdn(
            myanmarYear = 1387,
            monthIndex = 12,
            isSecondWaso = false,
            moonPhase = MoonPhase.FULL_MOON,
            fortnightDay = 15
        )
        val gregorian = PaOCalendarEngine.jdnToLocalDate(jdn)
        assertEquals(LocalDate.of(2026, 3, 2), gregorian)
    }

    @Test
    fun `verify Thai localization month weekday dragon and lunar date`() {
        val lunar = PaOCalendarEngine.localDateToPaOLunarDate(LocalDate.of(2026, 11, 27))
        assertEquals("เดือน ๑๒", PaOCalendarEngine.getMonthName(8, 0, 2, DisplayLanguage.THAI))
        assertEquals("วันอาทิตย์", PaOCalendarEngine.getWeekdayName(1, DisplayLanguage.THAI))
        assertEquals("ตะวันออก", PaOCalendarEngine.getDragonDirectionLabel(2, DisplayLanguage.THAI).first)
        val formatted = PaOCalendarEngine.formatFullLunarDate(lunar, DisplayLanguage.THAI, NumeralStyle.PAO_MYANMAR)
        assertTrue(formatted.contains("จ.ศ."))
        assertTrue(formatted.contains("เดือน ๑๒"))
        assertTrue(formatted.contains("แรม 3 ค่ำ"))
    }

    @Test
    fun `verify English localization month weekday dragon and lunar date`() {
        val lunar = PaOCalendarEngine.localDateToPaOLunarDate(LocalDate.of(2026, 3, 2))
        assertEquals("Tabaung", PaOCalendarEngine.getMonthName(12, 0, 0, DisplayLanguage.ENGLISH))
        assertEquals("Sunday", PaOCalendarEngine.getWeekdayName(1, DisplayLanguage.ENGLISH))
        assertEquals("East", PaOCalendarEngine.getDragonDirectionLabel(2, DisplayLanguage.ENGLISH).first)
        val formatted = PaOCalendarEngine.formatFullLunarDate(lunar, DisplayLanguage.ENGLISH, NumeralStyle.WESTERN)
        assertEquals("ME 1387 • Tabaung Full Moon", formatted)
    }

    @Test
    fun `verify Myanmar and PaO localization month names and weekdays`() {
        assertEquals("တန်ဆောင်မုန်း", PaOCalendarEngine.getMonthName(8, 0, 2, DisplayLanguage.MYANMAR_BILINGUAL))
        assertEquals("တထိန်ႏ", PaOCalendarEngine.getMonthName(8, 0, 2, DisplayLanguage.PAO_ONLY))
        assertEquals("တနင်္ဂနွေနေ့", PaOCalendarEngine.getWeekdayName(1, DisplayLanguage.MYANMAR_BILINGUAL))
        assertEquals("တနင်္ဂနွေႏ", PaOCalendarEngine.getWeekdayName(1, DisplayLanguage.PAO_ONLY))
    }
}
