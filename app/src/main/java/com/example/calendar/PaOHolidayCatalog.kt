package com.example.calendar

import com.example.model.HolidayCategory
import com.example.model.MoonPhase
import com.example.model.PaOHoliday
import com.example.model.PaOMonthInfo
import java.time.LocalDate
import kotlin.math.floor

internal object PaOHolidayCatalog {

    fun computeHolidays(
        date: LocalDate,
        jdn: Long,
        yearType: Int,
        monthIndex: Int,
        monthType: Int,
        moonPhase: MoonPhase,
        fortnightDay: Int
    ): List<PaOHoliday> {
        val list = mutableListOf<PaOHoliday>()

        when {
            monthIndex == 12 && moonPhase == MoonPhase.FULL_MOON -> {
                list.add(
                    PaOHoliday(
                        titlePao = "မွူးနီꩻခွိုꩻပအိုဝ်ႏ",
                        titleMm = "ပအိုဝ်းအမျိုးသားနေ့",
                        titleEn = "Pa'O National Day",
                        descriptionPao = "ဒဲဉ်သီႏလာဗွေ — ပအိုဝ်ႏစွိုးခွိုꩻမွူးနီꩻတန်",
                        descriptionEn = "Celebrated on the Full Moon of Tabaung (Dein-Thi) honoring Pa'O heritage and unity.",
                        category = HolidayCategory.PAO_CULTURAL
                    )
                )
            }
            monthIndex == 2 && moonPhase == MoonPhase.FULL_MOON -> {
                list.add(
                    PaOHoliday(
                        titlePao = "ဒဲဉ်ရုတ်ꩻလာဗွေ (ဗုဒ္ဓမွူးနီꩻ)",
                        titleMm = "ကဆုန်လပြည့် (ဗုဒ္ဓနေ့)",
                        titleEn = "Kason Full Moon (Buddha Day)",
                        descriptionPao = "သွဉ်းထီညောင်ႏမွူးပွယ်ꩻတန်",
                        descriptionEn = "Sacred Bodhi tree watering festival and Vesak observance.",
                        category = HolidayCategory.RELIGIOUS
                    )
                )
            }
            monthIndex == 4 && moonPhase == MoonPhase.FULL_MOON && (monthType == 1 || yearType == 0) -> {
                list.add(
                    PaOHoliday(
                        titlePao = "ဝါႏဆိုႏလာဗွေ (ဓမ္မစကျာႏမွူးနီꩻ)",
                        titleMm = "ဝါဆိုလပြည့် (ဓမ္မစကြာနေ့)",
                        titleEn = "Waso Full Moon (Dhammacakka Day)",
                        descriptionPao = "ပွယ်ꩻကပ်သင်္ကန်ꩻဝါႏဆိုႏတွမ်ႏ လွူးထိန်ꩻသာႏသနာႏ",
                        descriptionEn = "Marks the beginning of the Buddhist Rains Retreat (Vassa).",
                        category = HolidayCategory.RELIGIOUS
                    )
                )
            }
            monthIndex == 7 && moonPhase == MoonPhase.FULL_MOON -> {
                list.add(
                    PaOHoliday(
                        titlePao = "တင်ꩻကျွစ်လာဗွေ (ပွယ်ꩻလေမေႏ)",
                        titleMm = "သီတင်းကျွတ်လပြည့် (မီးထွန်းပွဲ)",
                        titleEn = "Thadingyut Full Moon (Festival of Lights)",
                        descriptionPao = "ပွယ်ꩻပူႏဇောႏမေႏတွမ်ႏ ကန်ႏတော့ꩻမွိုးဖါဆရာႏ",
                        descriptionEn = "End of Vassa, candle illuminations, and paying homage to elders.",
                        category = HolidayCategory.RELIGIOUS
                    )
                )
            }
            monthIndex == 8 && moonPhase == MoonPhase.FULL_MOON -> {
                list.add(
                    PaOHoliday(
                        titlePao = "တထိန်ႏလာဗွေ (ပွယ်ꩻကထိန်ႏ)",
                        titleMm = "တန်ဆောင်မုန်းလပြည့် (ကထိန်ပွဲ)",
                        titleEn = "Tazaungdaing Full Moon (Kathina)",
                        descriptionPao = "ပွယ်ꩻတထိန်ႏတွမ်ႏ မေႏဗိုပွယ်ꩻတန်",
                        descriptionEn = "Kathina robe offering and traditional hot-air balloon lighting festival.",
                        category = HolidayCategory.PAO_CULTURAL
                    )
                )
            }
            monthIndex == 9 && moonPhase == MoonPhase.WAXING && fortnightDay == 1 -> {
                list.add(
                    PaOHoliday(
                        titlePao = "ဒဲဉ်စေင်လာဆန်ꩻ (ပအိုဝ်ႏနေင်ႏတသာရွယ်ꩻ)",
                        titleMm = "နတ်တော်လဆန်း ၁ ရက် (ရှမ်း/တောင်ပေါ်နှစ်သစ်ကူး)",
                        titleEn = "Tai & Highland New Year (Nadaw Waxing 1)",
                        descriptionPao = "ခမ်းကောင်ဒေႏသ ရာႏသီႏဥတုတသာပွယ်ꩻ",
                        descriptionEn = "Traditional highland harvest and New Year observance in Shan State.",
                        category = HolidayCategory.PAO_CULTURAL
                    )
                )
            }
            monthIndex == 11 && moonPhase == MoonPhase.FULL_MOON -> {
                list.add(
                    PaOHoliday(
                        titlePao = "ဒဲဉ်သံလာဗွေ (ပွယ်ꩻထမနဲ)",
                        titleMm = "တပို့တွဲလပြည့် (ထမနဲပွဲ)",
                        titleEn = "Htamane Glutinous Rice Festival",
                        descriptionPao = "ပွယ်ꩻမာꩻဟူအီႏထမနဲ လူႏတန်ꩻဘုရာꩻ",
                        descriptionEn = "Traditional community Htamane sticky-rice harvest offering.",
                        category = HolidayCategory.RELIGIOUS
                    )
                )
            }
        }

        val thingyanYear = floor((jdn.toDouble() + 5 - PaOLunarMath.MO) / PaOLunarMath.SY).toInt()
        val atat = (PaOLunarMath.SY * thingyanYear + PaOLunarMath.MO).toLong()
        val newYearDay = atat + 1
        when (jdn) {
            atat - 3 -> list.add(
                PaOHoliday(
                    titlePao = "သွဉ်းထီအကျိုႏနီꩻ",
                    titleMm = "သင်္ကြန်အကြိုနေ့",
                    titleEn = "Thingyan Eve (Akyo)",
                    descriptionPao = "သွဉ်းထီပွယ်ꩻတန် အကျိုႏမွူးနီꩻ",
                    descriptionEn = "Eve of the traditional Water Festival.",
                    category = HolidayCategory.PUBLIC
                )
            )
            atat - 2 -> list.add(
                PaOHoliday(
                    titlePao = "သွဉ်းထီအကျနီꩻ",
                    titleMm = "သင်္ကြန်အကျနေ့",
                    titleEn = "Thingyan Akya Day",
                    descriptionPao = "သွဉ်းထီပွယ်ꩻတန် ပထမနီꩻ",
                    descriptionEn = "First official day of Thingyan Water Festival.",
                    category = HolidayCategory.PUBLIC
                )
            )
            atat - 1 -> list.add(
                PaOHoliday(
                    titlePao = "သွဉ်းထီအကျတ်နီꩻ",
                    titleMm = "သင်္ကြန်အကြတ်နေ့",
                    titleEn = "Thingyan Akyat Day",
                    descriptionPao = "သွဉ်းထီပွယ်ꩻတန်",
                    descriptionEn = "Middle day of Thingyan Water Festival.",
                    category = HolidayCategory.PUBLIC
                )
            )
            atat -> list.add(
                PaOHoliday(
                    titlePao = "သွဉ်းထီအတတ်နီꩻ",
                    titleMm = "သင်္ကြန်အတက်နေ့",
                    titleEn = "Thingyan Atat Day",
                    descriptionPao = "သွဉ်းထီပွယ်ꩻ အဆုဲင်ꩻသွတ်ꩻနီꩻ",
                    descriptionEn = "Final day of Thingyan Water Festival.",
                    category = HolidayCategory.PUBLIC
                )
            )
            newYearDay -> list.add(
                PaOHoliday(
                    titlePao = "ကောဇာႏနေင်ႏတသာမွူးနီꩻ",
                    titleMm = "မြန်မာနှစ်ဆန်းတစ်ရက်နေ့",
                    titleEn = "Pa'O / Myanmar New Year Day",
                    descriptionPao = "နေင်ႏတသာ ပထမနီꩻ — ကုသိုလ်ႏကံႏဟဝ်မွူးနီꩻ",
                    descriptionEn = "First day of the new Myanmar/Pa'O Era year.",
                    category = HolidayCategory.PAO_CULTURAL
                )
            )
        }

        when (date.monthValue to date.dayOfMonth) {
            1 to 1 -> list.add(
                PaOHoliday(
                    titlePao = "ခရစ်နေင်ႏတသာမွူးနီꩻ",
                    titleMm = "နှစ်သစ်ကူးနေ့",
                    titleEn = "International New Year's Day",
                    descriptionPao = "ခရစ်နေင်ႏတသာ ပထမနီꩻ",
                    descriptionEn = "First day of the Gregorian calendar year.",
                    category = HolidayCategory.PUBLIC
                )
            )
            1 to 4 -> list.add(
                PaOHoliday(
                    titlePao = "လွတ်လပ်ရေꩻမွူးနီꩻ",
                    titleMm = "လွတ်လပ်ရေးနေ့",
                    titleEn = "Independence Day",
                    descriptionPao = "ခမ်းထီလွတ်လပ်ရေꩻမွူးနီꩻ",
                    descriptionEn = "National Independence Day (January 4).",
                    category = HolidayCategory.PUBLIC
                )
            )
            2 to 7 -> list.add(
                PaOHoliday(
                    titlePao = "ခမ်းဖြဝ်ꩻမွူးနီꩻ (Shan State Day)",
                    titleMm = "ရှမ်းပြည်နယ်နေ့",
                    titleEn = "Shan State Day",
                    descriptionPao = "ခမ်းဖြဝ်ꩻတွမ်ႏ ခမ်းကောင်လိုꩻမျိုꩻဖုံႏမွူးနီꩻ",
                    descriptionEn = "Regional observance in Shan State where the Pa'O homeland is situated.",
                    category = HolidayCategory.PAO_CULTURAL
                )
            )
            2 to 12 -> list.add(
                PaOHoliday(
                    titlePao = "ပြည်ထောင်စုမွူးနီꩻ",
                    titleMm = "ပြည်ထောင်စုနေ့",
                    titleEn = "Union Day",
                    descriptionPao = "ခမ်းပေါင်ꩻစွုမ်ႏစွိုးခွိုꩻညီႏညွတ်ရေꩻမွူးနီꩻ",
                    descriptionEn = "Commemorating the Panglong Agreement (February 12).",
                    category = HolidayCategory.PUBLIC
                )
            )
            5 to 1 -> list.add(
                PaOHoliday(
                    titlePao = "ထာꩻမာꩻသားမွူးနီꩻ",
                    titleMm = "အလုပ်သမားနေ့",
                    titleEn = "International Workers' Day",
                    descriptionPao = "ကမ္ဘာႏထာꩻမာꩻသားမွူးနီꩻ",
                    descriptionEn = "May Day / Labour Day.",
                    category = HolidayCategory.PUBLIC
                )
            )
            7 to 19 -> list.add(
                PaOHoliday(
                    titlePao = "အာႏဇာႏနည်ႏမွူးနီꩻ",
                    titleMm = "အာဇာနည်နေ့",
                    titleEn = "Martyrs' Day",
                    descriptionPao = "ခမ်းထီအာႏဇာႏနည်ႏပုဂ္ဂိုလ်ႏဖုံႏမွူးနီꩻ",
                    descriptionEn = "National Martyrs' Remembrance Day.",
                    category = HolidayCategory.PUBLIC
                )
            )
            12 to 25 -> list.add(
                PaOHoliday(
                    titlePao = "ခရစ္စမတ်မွူးနီꩻ",
                    titleMm = "ခရစ္စမတ်နေ့",
                    titleEn = "Christmas Day",
                    descriptionPao = "ခရစ္စမတ်ပွယ်ꩻမွူးနီꩻ",
                    descriptionEn = "Christmas celebration day.",
                    category = HolidayCategory.PUBLIC
                )
            )
        }

        return list
    }

    fun getTwelvePaOMonths(): List<PaOMonthInfo> = listOf(
        PaOMonthInfo(1, "ဒဲဉ်ဟား", "တန်ခူး", "Tagu", "Mar – Apr", "သွဉ်းထီပွယ်ꩻတွမ်ႏ နေင်ႏတသာကာႏလ", "Thingyan Water Festival & Spring New Year"),
        PaOMonthInfo(2, "ဒဲဉ်ရုတ်ꩻ", "ကဆုန်", "Kason", "Apr – May", "ဗုဒ္ဓမွူးနီꩻတွမ်ႏ သွဉ်းထီညောင်ႏမွူးပွယ်ꩻ", "Vesak / Buddha Day & Bodhi Tree Watering"),
        PaOMonthInfo(3, "ဒဲဉ်စေတ်ꩻ", "နယုန်", "Nayon", "May – Jun", "စာပေပြန်ႏပွယ်ꩻတွမ်ႏ ခမ်းရာႏသီႏအစ", "Pali Examinations & Early Monsoon"),
        PaOMonthInfo(4, "ဝါႏဆိုႏ", "ဝါဆို", "Waso", "Jun – Jul", "ဝါႏဆိုႏလာဗွေ — ဓမ္မစကျာႏမွူးနီꩻ", "Dhammacakka Day & Beginning of Rains Retreat"),
        PaOMonthInfo(5, "ဝါႏခေါင်ႏ", "ဝါခေါင်", "Wagaung", "Jul – Aug", "မေတ္တာႏအခိန်ႏခါႏတွမ်ႏ စာရေးတံမဲပွယ်ꩻ", "Month of Loving-Kindness & Alms Drawing"),
        PaOMonthInfo(6, "တောႏလင်ꩻ", "တော်သလင်း", "Tawthalin", "Aug – Sep", "ဂရုဓမ္မအခိန်ႏတွမ်ႏ ခမ်းရာႏသီႏအဆုဲင်ꩻ", "Garudhamma Observance & Late Rains"),
        PaOMonthInfo(7, "တင်ꩻကျွစ်", "သီတင်းကျွတ်", "Thadingyut", "Sep – Oct", "ပွယ်ꩻလေမေႏတွမ်ႏ ကန်ႏတော့ꩻမွိုးဖါဆရာႏ", "Festival of Lights & End of Vassa"),
        PaOMonthInfo(8, "တထိန်ႏ", "တန်ဆောင်မုန်း", "Tazaungmon", "Oct – Nov", "ပွယ်ꩻကထိန်ႏတွမ်ႏ မေႏဗိုပွယ်ꩻတန်", "Kathina Robe Offering & Tazaungdaing Lights"),
        PaOMonthInfo(9, "ဒဲဉ်စေင်", "နတ်တော်", "Nadaw", "Nov – Dec", "စာႏပေႏမွူးနီꩻတွမ်ႏ ထာꩻခွꩻရာႏသီႏ", "Literature Season & Cool Highland Winter"),
        PaOMonthInfo(10, "ဒဲဉ်ကံ", "ပြာသို", "Pyatho", "Dec – Jan", "ထာꩻခွꩻသန်ရာႏသီႏတွမ်ႏ ခြံစာꩻရွယ်ꩻ", "Peak Cool Season & Harvest Gatherings"),
        PaOMonthInfo(11, "ဒဲဉ်သံ", "တပို့တွဲ", "Tabodwe", "Jan – Feb", "ပွယ်ꩻထမနဲတွမ်ႏ လူႏတန်ꩻဖွိုင်ꩻမေႏ", "Htamane Sticky Rice Festival"),
        PaOMonthInfo(12, "ဒဲဉ်သီႏ", "တပေါင်း", "Tabaung", "Feb – Mar", "ဒဲဉ်သီႏလာဗွေ — မွူးနီꩻခွိုꩻပအိုဝ်ႏ", "Pa'O National Day (Dein-Thi Full Moon)")
    )
}
