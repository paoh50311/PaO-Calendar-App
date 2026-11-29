package com.example.calendar

import com.example.model.CalendarDayCell
import com.example.model.DisplayLanguage
import com.example.model.HolidayCategory
import com.example.model.MoonPhase
import com.example.model.NumeralStyle
import com.example.model.PaOHoliday
import com.example.model.PaOLunarDate
import com.example.model.PaOMonthInfo
import com.example.model.YearHolidayEntry
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

object PaOCalendarEngine {

    fun gregorianToJdn(year: Int, month: Int, day: Int): Long =
        PaOLunarMath.gregorianToJdn(year, month, day)

    fun jdnToLocalDate(jdn: Long): LocalDate =
        PaOLunarMath.jdnToLocalDate(jdn)

    fun localDateToJdn(date: LocalDate): Long =
        PaOLunarMath.gregorianToJdn(date.year, date.monthValue, date.dayOfMonth)

    fun localDateToPaOLunarDate(date: LocalDate): PaOLunarDate =
        jdnToPaOLunarDate(localDateToJdn(date))

    fun lunarToJdn(
        myanmarYear: Int,
        monthIndex: Int,
        isSecondWaso: Boolean,
        moonPhase: MoonPhase,
        fortnightDay: Int
    ): Long = PaOLunarMath.lunarToJdn(myanmarYear, monthIndex, isSecondWaso, moonPhase, fortnightDay)

    fun jdnToPaOLunarDate(jdn: Long): PaOLunarDate {
        val displayMy = PaOLunarMath.displayMyanmarYear(jdn)
        var yearInfo = PaOLunarMath.calYearInfo(displayMy)
        if (jdn < yearInfo.tg1) {
            yearInfo = PaOLunarMath.calYearInfo(displayMy - 1)
        } else {
            val nextInfo = PaOLunarMath.calYearInfo(displayMy + 1)
            if (jdn >= nextInfo.tg1) {
                yearInfo = nextInfo
            }
        }

        val dayInYear = (jdn - yearInfo.tg1).toInt() + 1
        val months = PaOLunarMath.getMonthSlots(yearInfo.myt)

        var remaining = dayInYear
        var foundMonthIndex = 1
        var foundMonthType = 0
        var foundMonthLength = 29
        var foundMonthDay = 1

        for ((mIdx, mType, mLen) in months) {
            if (remaining <= mLen) {
                foundMonthIndex = mIdx
                foundMonthType = mType
                foundMonthLength = mLen
                foundMonthDay = remaining
                break
            }
            remaining -= mLen
        }

        val moonPhase = when {
            foundMonthDay < 15 -> MoonPhase.WAXING
            foundMonthDay == 15 -> MoonPhase.FULL_MOON
            foundMonthDay == foundMonthLength -> MoonPhase.NEW_MOON
            else -> MoonPhase.WANING
        }

        val fortnightDay = if (foundMonthDay <= 15) foundMonthDay else foundMonthDay - 15
        val weekday = ((jdn + 2) % 7).toInt()

        val sasanaYear = if (
            yearInfo.my > displayMy ||
            foundMonthIndex > 2 ||
            (foundMonthIndex == 2 && foundMonthDay > 15)
        ) {
            displayMy + 1182
        } else {
            displayMy + 1181
        }

        val isSabbath = foundMonthDay == 8 ||
            foundMonthDay == 15 ||
            foundMonthDay == 23 ||
            foundMonthDay == foundMonthLength
        val isSabbathEve = foundMonthDay == 7 ||
            foundMonthDay == 14 ||
            foundMonthDay == 22 ||
            foundMonthDay == (foundMonthLength - 1)

        val effectiveMonthForAstro = if (foundMonthIndex == 0) 4 else foundMonthIndex
        val localDate = jdnToLocalDate(jdn)
        val holidays = PaOHolidayCatalog.computeHolidays(
            date = localDate,
            jdn = jdn,
            yearType = yearInfo.myt,
            monthIndex = foundMonthIndex,
            monthType = foundMonthType,
            moonPhase = moonPhase,
            fortnightDay = fortnightDay
        )

        return PaOLunarDate(
            sasanaYear = sasanaYear,
            myanmarYear = displayMy,
            monthIndex = foundMonthIndex,
            monthType = foundMonthType,
            yearType = yearInfo.myt,
            monthLength = foundMonthLength,
            moonPhase = moonPhase,
            fortnightDay = fortnightDay,
            monthDay = foundMonthDay,
            weekday = weekday,
            jdn = jdn,
            isSabbath = isSabbath,
            isSabbathEve = isSabbathEve,
            isYatyaza = PaOLunarMath.calYatyaza(effectiveMonthForAstro, weekday),
            isPyathada = PaOLunarMath.calPyathada(effectiveMonthForAstro, weekday),
            isThamaphyu = PaOLunarMath.calThamaphyu(fortnightDay, weekday),
            isAmYeikTaSote = PaOLunarMath.calAmYeikTaSote(fortnightDay, weekday),
            dragonHeadDirection = PaOLunarMath.calNagahle(effectiveMonthForAstro),
            mahaboteIndex = (displayMy - weekday + 7) % 7,
            holidays = holidays
        )
    }

    fun getMonthGrid(yearMonth: YearMonth, today: LocalDate = LocalDate.now()): List<CalendarDayCell> {
        val firstOfMonth = yearMonth.atDay(1)
        val firstDaySundayBased = firstOfMonth.dayOfWeek.value % 7
        val startDate = firstOfMonth.minusDays(firstDaySundayBased.toLong())
        val totalDays = firstDaySundayBased + yearMonth.lengthOfMonth()
        val cellCount = if (totalDays > 35) 42 else 35

        return (0 until cellCount).map { offset ->
            val date = startDate.plusDays(offset.toLong())
            CalendarDayCell(
                date = date,
                isCurrentMonth = date.year == yearMonth.year && date.monthValue == yearMonth.monthValue,
                isToday = date == today,
                lunarDate = localDateToPaOLunarDate(date)
            )
        }
    }

    fun getYearHolidays(gregorianYear: Int): List<YearHolidayEntry> {
        val start = LocalDate.of(gregorianYear, 1, 1)
        val end = LocalDate.of(gregorianYear, 12, 31)
        val results = mutableListOf<YearHolidayEntry>()
        var cursor = start
        while (!cursor.isAfter(end)) {
            val lunar = localDateToPaOLunarDate(cursor)
            if (lunar.holidays.isNotEmpty()) {
                results.add(YearHolidayEntry(date = cursor, lunarDate = lunar, holidays = lunar.holidays))
            }
            cursor = cursor.plusDays(1)
        }
        return results
    }

    fun getYearUposathaDays(gregorianYear: Int): List<YearHolidayEntry> {
        val start = LocalDate.of(gregorianYear, 1, 1)
        val end = LocalDate.of(gregorianYear, 12, 31)
        val results = mutableListOf<YearHolidayEntry>()
        var cursor = start
        while (!cursor.isAfter(end)) {
            val lunar = localDateToPaOLunarDate(cursor)
            if (lunar.moonPhase == MoonPhase.FULL_MOON) {
                val monthNamePao = getMonthName(lunar.monthIndex, lunar.monthType, lunar.yearType, DisplayLanguage.PAO_ONLY)
                val monthNameEn = getMonthNameEn(lunar.monthIndex, lunar.monthType, lunar.yearType)
                val sabbathHoliday = PaOHoliday(
                    titlePao = "$monthNamePao လာဗွေနီꩻ",
                    titleMm = "${getMonthName(lunar.monthIndex, lunar.monthType, lunar.yearType, DisplayLanguage.MYANMAR_BILINGUAL)} လပြည့်နေ့",
                    titleEn = "Full Moon of $monthNameEn",
                    descriptionPao = "ဥပုသ်နီꩻ — လာဗွေမွူးနီꩻမျတ်",
                    descriptionEn = "Uposatha Sabbath & Full Moon Observance",
                    category = HolidayCategory.RELIGIOUS,
                    titleTh = "วันเพ็ญ${getMonthName(lunar.monthIndex, lunar.monthType, lunar.yearType, DisplayLanguage.THAI)} (วันพระ)",
                    descriptionTh = "วันพระใหญ่ (วันเพ็ญอุโบสถศีล)"
                )
                results.add(
                    YearHolidayEntry(
                        date = cursor,
                        lunarDate = lunar,
                        holidays = (lunar.holidays + sabbathHoliday).distinctBy { it.titleEn }
                    )
                )
            }
            cursor = cursor.plusDays(1)
        }
        return results
    }

    fun formatDigits(number: Int, style: NumeralStyle): String {
        val raw = number.toString()
        if (style == NumeralStyle.WESTERN) return raw
        val map = charArrayOf('၀', '၁', '၂', '၃', '၄', '၅', '၆', '၇', '၈', '၉')
        return buildString {
            for (ch in raw) {
                if (ch in '0'..'9') append(map[ch - '0']) else append(ch)
            }
        }
    }

    fun getMonthName(monthIndex: Int, monthType: Int, yearType: Int, language: DisplayLanguage): String {
        val isSecondWaso = monthIndex == 4 && yearType > 0 && monthType == 1
        val isFirstWaso = monthIndex == 4 && yearType > 0 && monthType == 0
        return when (language) {
            DisplayLanguage.MYANMAR_BILINGUAL -> when {
                isFirstWaso -> "ပထမဝါဆို"
                isSecondWaso -> "ဒုတိယဝါဆို"
                else -> when (monthIndex) {
                    1 -> "တန်ခူး"
                    2 -> "ကဆုန်"
                    3 -> "နယုန်"
                    4 -> "ဝါဆို"
                    5 -> "ဝါခေါင်"
                    6 -> "တော်သလင်း"
                    7 -> "သီတင်းကျွတ်"
                    8 -> "တန်ဆောင်မုန်း"
                    9 -> "နတ်တော်"
                    10 -> "ပြာသို"
                    11 -> "တပို့တွဲ"
                    else -> "တပေါင်း"
                }
            }
            DisplayLanguage.THAI -> when {
                isFirstWaso -> "เดือน ๘ แรก"
                isSecondWaso -> "เดือน ๘ หลัง"
                else -> when (monthIndex) {
                    1 -> "เดือน ๕"
                    2 -> "เดือน ๖"
                    3 -> "เดือน ๗"
                    4 -> "เดือน ๘"
                    5 -> "เดือน ๙"
                    6 -> "เดือน ๑๐"
                    7 -> "เดือน ๑๑"
                    8 -> "เดือน ๑๒"
                    9 -> "เดือนอ้าย"
                    10 -> "เดือนยี่"
                    11 -> "เดือน ๓"
                    else -> "เดือน ๔"
                }
            }
            DisplayLanguage.ENGLISH -> when {
                isFirstWaso -> "1st Waso"
                isSecondWaso -> "2nd Waso"
                else -> when (monthIndex) {
                    1 -> "Tagu"
                    2 -> "Kason"
                    3 -> "Nayon"
                    4 -> "Waso"
                    5 -> "Wagaung"
                    6 -> "Tawthalin"
                    7 -> "Thadingyut"
                    8 -> "Tazaungmon"
                    9 -> "Nadaw"
                    10 -> "Pyatho"
                    11 -> "Tabodwe"
                    else -> "Tabaung"
                }
            }
            DisplayLanguage.PAO_ONLY, DisplayLanguage.PAO_BILINGUAL -> when {
                isFirstWaso -> "ပဝါႏဆိုႏ"
                isSecondWaso -> "ဒုဝါႏဆိုႏ"
                else -> when (monthIndex) {
                    1 -> "ဒဲဉ်ဟား"
                    2 -> "ဒဲဉ်ရုတ်ꩻ"
                    3 -> "ဒဲဉ်စေတ်ꩻ"
                    4 -> "ဝါႏဆိုႏ"
                    5 -> "ဝါႏခေါင်ႏ"
                    6 -> "တောႏလင်ꩻ"
                    7 -> "တင်ꩻကျွစ်"
                    8 -> "တထိန်ႏ"
                    9 -> "ဒဲဉ်စေင်"
                    10 -> "ဒဲဉ်ကံ"
                    11 -> "ဒဲဉ်သံ"
                    else -> "ဒဲဉ်သီႏ"
                }
            }
        }
    }

    fun getMonthNameEn(monthIndex: Int, monthType: Int, yearType: Int): String {
        val isSecondWaso = monthIndex == 4 && yearType > 0 && monthType == 1
        val isFirstWaso = monthIndex == 4 && yearType > 0 && monthType == 0
        return when {
            isFirstWaso -> "1st Waso"
            isSecondWaso -> "2nd Waso"
            else -> when (monthIndex) {
                1 -> "Tagu (Dein-Ha)"
                2 -> "Kason (Dein-Yut)"
                3 -> "Nayon (Dein-Seit)"
                4 -> "Waso (Wa-Hso)"
                5 -> "Wagaung (Wa-Khaung)"
                6 -> "Tawthalin (Taw-Lin)"
                7 -> "Thadingyut (Tin-Kyut)"
                8 -> "Tazaungmon (Ta-Htein)"
                9 -> "Nadaw (Dein-Cein)"
                10 -> "Pyatho (Dein-Kan)"
                11 -> "Tabodwe (Dein-San)"
                else -> "Tabaung (Dein-Thi)"
            }
        }
    }

    fun getWeekdayName(weekday: Int, language: DisplayLanguage): String {
        return when (language) {
            DisplayLanguage.MYANMAR_BILINGUAL -> when (weekday) {
                1 -> "တနင်္ဂနွေနေ့"
                2 -> "တနင်္လာနေ့"
                3 -> "အင်္ဂါနေ့"
                4 -> "ဗုဒ္ဓဟူးနေ့"
                5 -> "ကြာသပတေးနေ့"
                6 -> "သောကြာနေ့"
                else -> "စနေနေ့"
            }
            DisplayLanguage.THAI -> when (weekday) {
                1 -> "วันอาทิตย์"
                2 -> "วันจันทร์"
                3 -> "วันอังคาร"
                4 -> "วันพุธ"
                5 -> "วันพฤหัสบดี"
                6 -> "วันศุกร์"
                else -> "วันเสาร์"
            }
            DisplayLanguage.ENGLISH -> when (weekday) {
                1 -> "Sunday"
                2 -> "Monday"
                3 -> "Tuesday"
                4 -> "Wednesday"
                5 -> "Thursday"
                6 -> "Friday"
                else -> "Saturday"
            }
            DisplayLanguage.PAO_ONLY, DisplayLanguage.PAO_BILINGUAL -> when (weekday) {
                1 -> "တနင်္ဂနွေႏ"
                2 -> "တနင်္လာႏ"
                3 -> "အင်္ဂါႏ"
                4 -> "ဗုဒ္ဓဟူꩻ"
                5 -> "ကျာႏသပတေꩻ"
                6 -> "သောကျာႏ"
                else -> "စနေႏ"
            }
        }
    }

    fun getWeekdayShort(sundayBasedIndex: Int, language: DisplayLanguage): String {
        return when (language) {
            DisplayLanguage.MYANMAR_BILINGUAL -> listOf("နွေ", "လာ", "ဂါ", "ဟူး", "တေး", "ကြာ", "နေ")[sundayBasedIndex]
            DisplayLanguage.THAI -> listOf("อา", "จ", "อ", "พ", "พฤ", "ศ", "ส")[sundayBasedIndex]
            DisplayLanguage.ENGLISH -> listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")[sundayBasedIndex]
            DisplayLanguage.PAO_ONLY, DisplayLanguage.PAO_BILINGUAL -> listOf("နွေႏ", "လာႏ", "ဂါႏ", "ဟူꩻ", "တေꩻ", "ကျာႏ", "နေႏ")[sundayBasedIndex]
        }
    }

    fun getMoonPhaseLabel(phase: MoonPhase, language: DisplayLanguage): String {
        return when (language) {
            DisplayLanguage.MYANMAR_BILINGUAL -> when (phase) {
                MoonPhase.WAXING -> "လဆန်း"
                MoonPhase.FULL_MOON -> "လပြည့်"
                MoonPhase.WANING -> "လဆုတ်"
                MoonPhase.NEW_MOON -> "လကွယ်"
            }
            DisplayLanguage.THAI -> when (phase) {
                MoonPhase.WAXING -> "ขึ้น"
                MoonPhase.FULL_MOON -> "เพ็ญ"
                MoonPhase.WANING -> "แรม"
                MoonPhase.NEW_MOON -> "ดับ"
            }
            DisplayLanguage.ENGLISH -> when (phase) {
                MoonPhase.WAXING -> "Waxing"
                MoonPhase.FULL_MOON -> "Full Moon"
                MoonPhase.WANING -> "Waning"
                MoonPhase.NEW_MOON -> "New Moon"
            }
            DisplayLanguage.PAO_ONLY, DisplayLanguage.PAO_BILINGUAL -> when (phase) {
                MoonPhase.WAXING -> "လာဆန်ꩻ"
                MoonPhase.FULL_MOON -> "လာဗွေ"
                MoonPhase.WANING -> "လာလောင်း"
                MoonPhase.NEW_MOON -> "လာမား"
            }
        }
    }

    fun getMoonPhaseShort(phase: MoonPhase, language: DisplayLanguage): String {
        return when (language) {
            DisplayLanguage.MYANMAR_BILINGUAL -> when (phase) {
                MoonPhase.WAXING -> "ဆန်း"
                MoonPhase.FULL_MOON -> "ပြည့်"
                MoonPhase.WANING -> "ဆုတ်"
                MoonPhase.NEW_MOON -> "ကွယ်"
            }
            DisplayLanguage.THAI -> when (phase) {
                MoonPhase.WAXING -> "ขึ้น"
                MoonPhase.FULL_MOON -> "เพ็ญ"
                MoonPhase.WANING -> "แรม"
                MoonPhase.NEW_MOON -> "ดับ"
            }
            DisplayLanguage.ENGLISH -> when (phase) {
                MoonPhase.WAXING -> "Wx"
                MoonPhase.FULL_MOON -> "Full"
                MoonPhase.WANING -> "Wn"
                MoonPhase.NEW_MOON -> "New"
            }
            DisplayLanguage.PAO_ONLY, DisplayLanguage.PAO_BILINGUAL -> when (phase) {
                MoonPhase.WAXING -> "ဆန်ꩻ"
                MoonPhase.FULL_MOON -> "ဗွေ"
                MoonPhase.WANING -> "လောင်း"
                MoonPhase.NEW_MOON -> "မား"
            }
        }
    }

    fun formatFullLunarDate(
        lunar: PaOLunarDate,
        language: DisplayLanguage,
        numeralStyle: NumeralStyle
    ): String {
        val yearStr = formatDigits(lunar.myanmarYear, numeralStyle)
        val monthStr = getMonthName(lunar.monthIndex, lunar.monthType, lunar.yearType, language)
        val phaseStr = getMoonPhaseLabel(lunar.moonPhase, language)
        val dayStr = formatDigits(lunar.fortnightDay, numeralStyle)

        return when (language) {
            DisplayLanguage.MYANMAR_BILINGUAL -> when (lunar.moonPhase) {
                MoonPhase.FULL_MOON, MoonPhase.NEW_MOON -> "$yearStr ခုနှစ်၊ $monthStr${phaseStr}နေ့"
                else -> "$yearStr ခုနှစ်၊ $monthStr$phaseStr $dayStr ရက်"
            }
            DisplayLanguage.THAI -> when (lunar.moonPhase) {
                MoonPhase.FULL_MOON -> "จ.ศ. $yearStr • $monthStr วันเพ็ญ ๑๕ ค่ำ"
                MoonPhase.NEW_MOON -> "จ.ศ. $yearStr • $monthStr วันดับ ๑๕ ค่ำ"
                else -> "จ.ศ. $yearStr • $monthStr $phaseStr ${lunar.fortnightDay} ค่ำ"
            }
            DisplayLanguage.ENGLISH -> when (lunar.moonPhase) {
                MoonPhase.FULL_MOON, MoonPhase.NEW_MOON -> "ME ${lunar.myanmarYear} • $monthStr $phaseStr"
                else -> "ME ${lunar.myanmarYear} • $monthStr $phaseStr ${lunar.fortnightDay}"
            }
            DisplayLanguage.PAO_ONLY, DisplayLanguage.PAO_BILINGUAL -> when (lunar.moonPhase) {
                MoonPhase.FULL_MOON, MoonPhase.NEW_MOON -> "နေင်ႏ $yearStr ဗာႏ၊ $monthStr${phaseStr}နီꩻ"
                else -> "နေင်ႏ $yearStr ဗာႏ၊ $monthStr$phaseStr $dayStr နီꩻ"
            }
        }
    }

    fun formatGregorianMonthTitle(yearMonth: YearMonth, language: DisplayLanguage, numeralStyle: NumeralStyle): String {
        val locale = if (language == DisplayLanguage.THAI) Locale("th", "TH") else Locale.ENGLISH
        val monthName = yearMonth.month.getDisplayName(TextStyle.FULL, locale)
        val yearStr = if (language == DisplayLanguage.THAI || language == DisplayLanguage.ENGLISH) {
            yearMonth.year.toString()
        } else {
            formatDigits(yearMonth.year, numeralStyle)
        }
        return "$monthName $yearStr"
    }

    fun getDragonDirectionLabel(direction: Int, language: DisplayLanguage): Pair<String, String> = when (direction) {
        0 -> when (language) {
            DisplayLanguage.MYANMAR_BILINGUAL -> "အနောက်" to "West"
            DisplayLanguage.THAI -> "ตะวันตก" to "West"
            DisplayLanguage.ENGLISH -> "West" to "West"
            else -> "တွို့ꩻ" to "West"
        }
        1 -> when (language) {
            DisplayLanguage.MYANMAR_BILINGUAL -> "မြောက်" to "North"
            DisplayLanguage.THAI -> "เหนือ" to "North"
            DisplayLanguage.ENGLISH -> "North" to "North"
            else -> "ထင်ꩻ" to "North"
        }
        2 -> when (language) {
            DisplayLanguage.MYANMAR_BILINGUAL -> "အရှေ့" to "East"
            DisplayLanguage.THAI -> "ตะวันออก" to "East"
            DisplayLanguage.ENGLISH -> "East" to "East"
            else -> "ကွဉ်ႏ" to "East"
        }
        else -> when (language) {
            DisplayLanguage.MYANMAR_BILINGUAL -> "တောင်" to "South"
            DisplayLanguage.THAI -> "ใต้" to "South"
            DisplayLanguage.ENGLISH -> "South" to "South"
            else -> "နဝ်" to "South"
        }
    }

    fun getMahaboteLabel(index: Int, language: DisplayLanguage): String = when (language) {
        DisplayLanguage.THAI -> listOf("ภังคะ", "มรณะ", "อะทุน", "ไทก์", "ราชา", "ปุติ", "อธิบดี")[index]
        DisplayLanguage.ENGLISH -> listOf("Binga", "Marana", "Ahtun", "Thaik", "Yaza", "Puti", "Adipati")[index]
        else -> listOf("ဘင်္ဂ", "မရဏ", "အထွန်း", "သိုက်", "ရာဇ", "ပုတိ", "အဓိပတိ")[index]
    }

    fun getTwelvePaOMonths(): List<PaOMonthInfo> = PaOHolidayCatalog.getTwelvePaOMonths()
}
