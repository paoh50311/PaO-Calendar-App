package com.example.calendar

import com.example.model.MoonPhase
import java.time.LocalDate
import kotlin.math.floor
import kotlin.math.roundToLong

internal object PaOLunarMath {

    // Core Myanmar Astronomical Constants (Dr. Yan Naing Aye / Thandeikta)
    const val SY = 1577917828.0 / 4320000.0 // Solar Year = 365.2587564814815 days
    const val LM = 1577917828.0 / 53433336.0 // Lunar Month = 29.53058794607172 days
    const val MO = 1954168.050623 // Myanmar Era 0 Julian Date epoch

    private val watatExceptions = mapOf(
        1263 to 1,
        1264 to 0,
        1344 to 1,
        1345 to 0
    )

    private val fullMoonExceptions = mapOf(
        1234 to 1,
        1261 to -1,
        1377 to 1
    )

    private data class EraParams(val nm: Int, val wo: Double)
    private data class WatatInfo(val watat: Int, val fm: Long)
    data class YearInfo(val my: Int, val myt: Int, val tg1: Long, val fm: Long, val yl: Int)

    private fun getEraParams(my: Int): EraParams = when {
        my >= 1312 -> EraParams(nm = 8, wo = -0.5)
        my >= 1217 -> EraParams(nm = 4, wo = -1.0)
        my >= 1100 -> EraParams(nm = 2, wo = -0.85)
        else -> EraParams(nm = -1, wo = -1.0)
    }

    private fun calWatat(my: Int): WatatInfo {
        val era = getEraParams(my)
        val ta = (SY / 12.0 - LM) * (12 - era.nm)
        var ed = (SY * (my + 3739)) % LM
        if (ed < ta) ed += LM
        val tw = LM - (SY / 12.0 - LM) * era.nm
        val watat = watatExceptions[my] ?: if (ed >= tw) 1 else 0
        val fm = (SY * my + MO - ed + 4.5 * LM + era.wo).roundToLong() + (fullMoonExceptions[my] ?: 0)
        return WatatInfo(watat = watat, fm = fm)
    }

    fun calYearInfo(my: Int): YearInfo {
        val current = calWatat(my)
        var prevMy = my - 1
        var prev = calWatat(prevMy)
        var guard = 0
        while (prev.watat == 0 && guard < 6) {
            prevMy--
            prev = calWatat(prevMy)
            guard++
        }

        val myt: Int
        val tg1: Long
        if (current.watat == 1) {
            val yd = my - prevMy
            val nd = (current.fm - prev.fm).toInt() - 354 * yd
            myt = if (nd == 31) 2 else 1
            tg1 = current.fm - 132L - if (myt == 2) 1L else 0L
        } else {
            myt = 0
            var pPrevMy = prevMy - 1
            var pPrev = calWatat(pPrevMy)
            var pGuard = 0
            while (pPrev.watat == 0 && pGuard < 6) {
                pPrevMy--
                pPrev = calWatat(pPrevMy)
                pGuard++
            }
            val prevYd = prevMy - pPrevMy
            val prevNd = (prev.fm - pPrev.fm).toInt() - 354 * prevYd
            val prevMyt = if (prevNd == 31) 2 else 1
            val prevTg1 = prev.fm - 132L - if (prevMyt == 2) 1L else 0L
            val prevYl = if (prevMyt == 2) 385L else 384L
            tg1 = prevTg1 + prevYl + 354L * (my - prevMy - 1)
        }

        val yl = when (myt) {
            2 -> 385
            1 -> 384
            else -> 354
        }
        return YearInfo(my = my, myt = myt, tg1 = tg1, fm = current.fm, yl = yl)
    }

    fun gregorianToJdn(year: Int, month: Int, day: Int): Long {
        val a = (14 - month) / 12
        val y = year + 4800 - a
        val m = month + 12 * a - 3
        return day.toLong() +
            (153 * m + 2) / 5 +
            365L * y +
            y / 4 -
            y / 100 +
            y / 400 -
            32045L
    }

    fun jdnToLocalDate(jdn: Long): LocalDate {
        val a = jdn + 32044
        val b = (4 * a + 3) / 146097
        val c = a - (146097 * b) / 4
        val d = (4 * c + 3) / 1461
        val e = c - (1461 * d) / 4
        val m = (5 * e + 2) / 153
        val day = (e - (153 * m + 2) / 5 + 1).toInt()
        val month = (m + 3 - 12 * (m / 10)).toInt()
        val year = (100 * b + d - 4800 + (m / 10)).toInt()
        return LocalDate.of(year, month, day)
    }

    fun getMonthSlots(yearType: Int): List<Triple<Int, Int, Int>> {
        val nayonLen = if (yearType == 2) 30 else 29
        val list = mutableListOf(
            Triple(1, 0, 29),
            Triple(2, 0, 30),
            Triple(3, 0, nayonLen)
        )
        if (yearType > 0) {
            list.add(Triple(4, 0, 30))
            list.add(Triple(4, 1, 30))
        } else {
            list.add(Triple(4, 0, 30))
        }
        list.addAll(
            listOf(
                Triple(5, 0, 29),
                Triple(6, 0, 30),
                Triple(7, 0, 29),
                Triple(8, 0, 30),
                Triple(9, 0, 29),
                Triple(10, 0, 30),
                Triple(11, 0, 29),
                Triple(12, 0, 30)
            )
        )
        return list
    }

    fun lunarToJdn(
        myanmarYear: Int,
        monthIndex: Int,
        isSecondWaso: Boolean,
        moonPhase: MoonPhase,
        fortnightDay: Int
    ): Long {
        val yearInfo = calYearInfo(myanmarYear)
        val slots = getMonthSlots(yearInfo.myt)

        val targetSlot = slots.find { (idx, mType, _) ->
            if (monthIndex == 4 && yearInfo.myt > 0) {
                idx == 4 && (if (isSecondWaso) mType == 1 else mType == 0)
            } else {
                idx == monthIndex
            }
        } ?: slots.first { it.first == monthIndex || (monthIndex == 4 && it.first == 4) }

        var offsetDays = 0
        for (slot in slots) {
            if (slot == targetSlot) break
            offsetDays += slot.third
        }

        val mLen = targetSlot.third
        val monthDay = when (moonPhase) {
            MoonPhase.WAXING -> fortnightDay.coerceIn(1, 14)
            MoonPhase.FULL_MOON -> 15
            MoonPhase.WANING -> (15 + fortnightDay).coerceIn(16, mLen - 1)
            MoonPhase.NEW_MOON -> mLen
        }

        return yearInfo.tg1 + offsetDays + (monthDay - 1)
    }

    fun calYatyaza(mm: Int, wd: Int): Boolean {
        val m1 = mm % 4
        val w1 = when (m1) {
            1 -> 4
            2 -> 6
            3 -> 0
            else -> 2
        }
        val w2 = (w1 + 4) % 7
        return wd == w1 || wd == w2
    }

    fun calPyathada(mm: Int, wd: Int): Boolean {
        val m1 = mm % 4
        val w1 = when (m1) {
            1 -> 2
            2 -> 3
            3 -> 4
            else -> 5
        }
        return wd == w1 || (m1 == 1 && wd == 0)
    }

    fun calThamaphyu(fd: Int, wd: Int): Boolean = when (wd) {
        1 -> fd == 12 || fd == 1 || fd == 7
        2 -> fd == 13 || fd == 2 || fd == 8
        3 -> fd == 14 || fd == 3 || fd == 9
        4 -> fd == 4 || fd == 10
        5 -> fd == 5 || fd == 11
        6 -> fd == 6 || fd == 12
        else -> fd == 7 || fd == 13
    }

    fun calAmYeikTaSote(fd: Int, wd: Int): Boolean = when (wd) {
        1 -> fd == 6 || fd == 13
        2 -> fd == 7 || fd == 14
        3 -> fd == 8 || fd == 15
        4 -> fd == 9 || fd == 1
        5 -> fd == 10 || fd == 2
        6 -> fd == 11 || fd == 3
        else -> fd == 12 || fd == 4
    }

    fun calNagahle(mm: Int): Int {
        var m1 = mm % 12
        if (m1 <= 0) m1 += 12
        return when (m1) {
            1, 2, 3 -> 0
            4, 5, 6 -> 1
            7, 8, 9 -> 2
            else -> 3
        }
    }

    fun displayMyanmarYear(jdn: Long): Int = floor((jdn.toDouble() - 0.5 - MO) / SY).toInt()
}
