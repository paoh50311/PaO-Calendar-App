package com.example.model

import java.time.LocalDate

enum class MoonPhase(val code: Int) {
    WAXING(0),
    FULL_MOON(1),
    WANING(2),
    NEW_MOON(3)
}

enum class DisplayLanguage(val labelPao: String, val labelEn: String) {
    PAO_BILINGUAL("ပအိုဝ်ႏ + English", "Pa'O + English"),
    PAO_ONLY("ပအိုဝ်ႏလွုမ်ꩻ", "Pa'O Only"),
    MYANMAR_BILINGUAL("မြန်မာ + English", "Myanmar + English")
}

enum class NumeralStyle(val labelPao: String, val labelEn: String) {
    PAO_MYANMAR("ဂဏန်ꩻပအိုဝ်ႏ (၁၂၃)", "Myanmar/Pa'O Numerals (၁၂၃)"),
    WESTERN("ဂဏန်ꩻအင်္ဂလိပ် (123)", "Western Numerals (123)")
}

enum class ThemePreference(val labelPao: String, val labelEn: String) {
    SYSTEM("စနစ်အတွိုင်ꩻ", "System Default"),
    LIGHT("အလင်း", "Light Mode"),
    DARK("အခေ့ꩻ", "Dark Mode")
}

enum class HolidayCategory {
    PAO_CULTURAL,
    RELIGIOUS,
    PUBLIC
}

data class PaOHoliday(
    val titlePao: String,
    val titleMm: String,
    val titleEn: String,
    val descriptionPao: String,
    val descriptionEn: String,
    val category: HolidayCategory
)

data class PaOMonthInfo(
    val monthIndex: Int,
    val namePao: String,
    val nameMm: String,
    val nameEn: String,
    val gregorianApprox: String,
    val significancePao: String,
    val significanceEn: String
)

data class PaOLunarDate(
    val sasanaYear: Int,
    val myanmarYear: Int,
    val monthIndex: Int,
    val monthType: Int, // 0 = normal, 1 = Second Waso (when year is watat & monthIndex == 4)
    val yearType: Int,  // 0 = common, 1 = little watat, 2 = big watat
    val monthLength: Int,
    val moonPhase: MoonPhase,
    val fortnightDay: Int, // 1..15
    val monthDay: Int,     // 1..30
    val weekday: Int,      // 0 = Sat, 1 = Sun, 2 = Mon, 3 = Tue, 4 = Wed, 5 = Thu, 6 = Fri
    val jdn: Long,
    val isSabbath: Boolean,
    val isSabbathEve: Boolean,
    val isYatyaza: Boolean,
    val isPyathada: Boolean,
    val isThamaphyu: Boolean,
    val isAmYeikTaSote: Boolean,
    val dragonHeadDirection: Int, // 0 = West, 1 = North, 2 = East, 3 = South
    val mahaboteIndex: Int,       // 0..6
    val holidays: List<PaOHoliday>
)

data class CalendarDayCell(
    val date: LocalDate,
    val isCurrentMonth: Boolean,
    val isToday: Boolean,
    val lunarDate: PaOLunarDate
)

data class YearHolidayEntry(
    val date: LocalDate,
    val lunarDate: PaOLunarDate,
    val holidays: List<PaOHoliday>
)

data class UserPreferences(
    val language: DisplayLanguage = DisplayLanguage.PAO_BILINGUAL,
    val numeralStyle: NumeralStyle = NumeralStyle.PAO_MYANMAR,
    val showAlmanacDetails: Boolean = true,
    val themePreference: ThemePreference = ThemePreference.SYSTEM
)
