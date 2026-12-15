package com.example.model

import java.time.LocalDate

enum class MoonPhase(val code: Int) {
    WAXING(0),
    FULL_MOON(1),
    WANING(2),
    NEW_MOON(3)
}

enum class DisplayLanguage(
    val shortLabel: String,
    val labelPao: String,
    val labelEn: String,
    val nativeName: String = labelEn
) {
    MYANMAR_BILINGUAL("မြန်မာ", "မြန်မာဘာသာ", "Myanmar", "မြန်မာ (Myanmar)"),
    PAO_ONLY("ပအိုဝ်ႏ", "ပအိုဝ်ႏဘာႏသာႏ", "Pa'O", "ပအိုဝ်ႏ (Pa'O)"),
    MON("မွန်", "ဘာသာမန် (မွန်)", "Mon", "မွန် (Mon)"),
    SHAN("ရှမ်း", "လိၵ်ႈတႆး (ရှမ်း)", "Shan", "ရှမ်း (Shan)"),
    KAREN("ကရင်", "ကညီကျိာ် (ကရင်)", "Sgaw Karen", "ကရင် (Sgaw Karen)"),
    THAI("ไทย", "ภาษาไทย (ထိုင်း)", "Thai", "ไทย (Thai)"),
    ENGLISH("EN", "English", "English", "English"),
    PAO_BILINGUAL("ပအိုဝ်ႏ+EN", "ပအိုဝ်ႏ + English", "Pa'O + English", "ပအိုဝ်ႏ + English")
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

enum class ThemeBackgroundPreset(
    val labelPao: String,
    val labelMm: String,
    val labelEn: String,
    val labelTh: String = labelEn
) {
    DEFAULT("မူလအရောင်ႏ", "မူလအရောင်", "Classic Parchment", "สีดั้งเดิม"),
    CHARCOAL_EMERALD("မီးခိုးရောင်ႏ-လိတ်ချို", "မီးခိုးရောင် စာလုံးအစိမ်း", "Charcoal & Green", "เทาเข้ม-อักษรเขียว"),
    EMERALD_PEAK("ကောင်ရွေꩻချို", "တောင်တန်းစိမ်း", "Shan Emerald", "เขียวมรกต"),
    NIGHT_INDIGO("မွူးဟာခေ့ꩻ", "ညဉ့်နက်ပြာ", "Midnight Indigo", "ฟ้าครามยามค่ำ"),
    ROYAL_GOLD("ခံꩻရောင်ႏတင်ႏ", "ရွှေဝါရောင်", "Heritage Gold", "ทองอร่าม"),
    SUNRISE_CRIMSON("မွူးထန်ႏတနျာႏ", "နံနက်ခင်းနီ", "Dawn Crimson", "แดงรุ่งอรุณ"),
    CUSTOM_PHOTO("ဖုန်းကိုပုံႏ", "ဖုန်းထဲမှပုံ", "Phone Photo", "รูปจากเครื่อง")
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
    val category: HolidayCategory,
    val titleTh: String = titleEn,
    val descriptionTh: String = descriptionEn
) {
    fun localizedTitle(language: DisplayLanguage): String = when (language) {
        DisplayLanguage.PAO_ONLY -> titlePao
        DisplayLanguage.PAO_BILINGUAL -> "$titlePao ($titleEn)"
        DisplayLanguage.MYANMAR_BILINGUAL -> "$titleMm ($titleEn)"
        DisplayLanguage.MON -> "$titleMm ($titleEn)"
        DisplayLanguage.SHAN -> "$titleMm ($titleEn)"
        DisplayLanguage.KAREN -> "$titleMm ($titleEn)"
        DisplayLanguage.THAI -> titleTh.ifBlank { titleEn }
        DisplayLanguage.ENGLISH -> titleEn
    }

    fun localizedTitleShort(language: DisplayLanguage): String = when (language) {
        DisplayLanguage.PAO_ONLY -> titlePao
        DisplayLanguage.PAO_BILINGUAL -> "$titlePao • $titleEn"
        DisplayLanguage.MYANMAR_BILINGUAL -> titleMm
        DisplayLanguage.MON -> titleMm
        DisplayLanguage.SHAN -> titleMm
        DisplayLanguage.KAREN -> titleMm
        DisplayLanguage.THAI -> titleTh.ifBlank { titleEn }
        DisplayLanguage.ENGLISH -> titleEn
    }

    fun localizedDescription(language: DisplayLanguage): String = when (language) {
        DisplayLanguage.PAO_ONLY -> descriptionPao
        DisplayLanguage.PAO_BILINGUAL -> "$descriptionPao\n$descriptionEn"
        DisplayLanguage.MYANMAR_BILINGUAL -> descriptionEn
        DisplayLanguage.MON, DisplayLanguage.SHAN, DisplayLanguage.KAREN -> descriptionEn
        DisplayLanguage.THAI -> descriptionTh.ifBlank { descriptionEn }
        DisplayLanguage.ENGLISH -> descriptionEn
    }
}

data class PaOMonthInfo(
    val monthIndex: Int,
    val namePao: String,
    val nameMm: String,
    val nameEn: String,
    val gregorianApprox: String,
    val significancePao: String,
    val significanceEn: String,
    val nameTh: String = nameEn,
    val significanceTh: String = significanceEn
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

data class CalendarNote(
    val id: String,
    val dateIso: String,
    val title: String,
    val content: String
)

data class UserPreferences(
    val language: DisplayLanguage = DisplayLanguage.PAO_BILINGUAL,
    val numeralStyle: NumeralStyle = NumeralStyle.PAO_MYANMAR,
    val showAlmanacDetails: Boolean = true,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val fontScale: Float = 1.0f,
    val themeBackground: ThemeBackgroundPreset = ThemeBackgroundPreset.DEFAULT,
    val customBackgroundPath: String = "",
    val sabbathReminderEnabled: Boolean = false,
    val holidayReminderEnabled: Boolean = false
)
