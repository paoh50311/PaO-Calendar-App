package com.example

import com.example.calendar.PaOAstrologyEngine
import com.example.model.DisplayLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class PaOAstrologyEngineTest {

    @Test
    fun `verify 12 monthly almanac summaries are generated with valid sun times and directions`() {
        val list = PaOAstrologyEngine.getMonthlyAlmanacList()
        assertEquals(12, list.size)
        assertTrue(list.all { it.dawnTime.isNotBlank() && it.sunriseTime.isNotBlank() && it.sunsetTime.isNotBlank() })
        assertTrue(list.all { it.dragonDirection in 0..3 })
        assertTrue(list.all { it.yatyazaWeekdays.isNotEmpty() || it.pyathadaWeekdays.isNotEmpty() })
    }

    @Test
    fun `verify yearly mini months returns all 12 months for 2026`() {
        val months = PaOAstrologyEngine.getYearlyMiniMonths(2026, DisplayLanguage.PAO_BILINGUAL)
        assertEquals(12, months.size)
        assertEquals(1, months.first().yearMonth.monthValue)
        assertEquals(12, months.last().yearMonth.monthValue)
        assertTrue(months.all { it.cells.size in listOf(35, 42) })
    }

    @Test
    fun `verify date difference calculation regardless of order`() {
        val a = LocalDate.of(2020, 1, 15)
        val b = LocalDate.of(2026, 3, 20)
        val forward = PaOAstrologyEngine.calculateDateDifference(a, b)
        val reverse = PaOAstrologyEngine.calculateDateDifference(b, a)

        assertEquals(forward.totalDays, reverse.totalDays)
        assertEquals(6, forward.years)
        assertEquals(2, forward.months)
        assertEquals(5, forward.days)
        assertEquals(forward.totalDays / 7, forward.totalWeeks)
    }

    @Test
    fun `verify age calculation`() {
        val birth = LocalDate.of(2000, 3, 2)
        val asOf = LocalDate.of(2026, 3, 2)
        val age = PaOAstrologyEngine.calculateAge(birth, asOf)
        assertEquals(26, age.years)
        assertEquals(0, age.months)
        assertEquals(0, age.days)
        assertEquals(0L, age.daysUntilNextBirthday)
    }

    @Test
    fun `verify Thet Yauk and auspicious hours return non-empty entries`() {
        val thetYauk = PaOAstrologyEngine.calculateThetYauk(birthWeekday = 1, age = 26)
        assertTrue(thetYauk.planetEn.isNotBlank())
        assertTrue(thetYauk.outlookEn.isNotBlank())

        (0..6).forEach { weekday ->
            val slots = PaOAstrologyEngine.getAuspiciousHoursForWeekday(weekday)
            assertTrue(slots.isNotEmpty())
            assertTrue(slots.any { it.isBest })
        }
    }
}
