package com.example.calendar

import com.example.model.CalendarDayCell
import com.example.model.DisplayLanguage
import com.example.model.NumeralStyle
import java.time.LocalDate
import java.time.Period
import java.time.YearMonth
import java.time.temporal.ChronoUnit

data class MonthlyAlmanacSummary(
    val monthIndex: Int,
    val namePao: String,
    val nameMm: String,
    val nameEn: String,
    val dawnTime: String,
    val sunriseTime: String,
    val sunsetTime: String,
    val dragonDirection: Int,
    val yatyazaWeekdays: List<Int>,
    val pyathadaWeekdays: List<Int>,
    val nameTh: String = nameEn
)

data class MiniMonthSummary(
    val yearMonth: YearMonth,
    val cells: List<CalendarDayCell>,
    val primaryLunarMonthName: String,
    val dragonDirection: Int,
    val holidayCount: Int
)

data class DateDiffResult(
    val startDate: LocalDate,
    val endDate: LocalDate,
    val years: Int,
    val months: Int,
    val days: Int,
    val totalDays: Long,
    val totalWeeks: Long,
    val remainingDays: Long
)

data class AgeResult(
    val birthDate: LocalDate,
    val asOfDate: LocalDate,
    val years: Int,
    val months: Int,
    val days: Int,
    val totalDaysLived: Long,
    val birthWeekday: Int,
    val daysUntilNextBirthday: Long
)

data class ThetYaukResult(
    val age: Int,
    val birthWeekday: Int,
    val currentPlanetIndex: Int, // 0..7
    val planetPao: String,
    val planetMm: String,
    val planetEn: String,
    val directionPao: String,
    val directionMm: String,
    val outlookPao: String,
    val outlookMm: String,
    val outlookEn: String,
    val planetTh: String = planetEn,
    val directionTh: String = directionMm,
    val outlookTh: String = outlookEn
)

data class AuspiciousHourEntry(
    val timeRange: String,
    val labelPao: String,
    val labelMm: String,
    val labelEn: String,
    val isBest: Boolean,
    val labelTh: String = labelEn
)

object PaOAstrologyEngine {

    private val monthlySunTimes = mapOf(
        1 to Triple("4:35", "5:40", "6:15"),
        2 to Triple("4:25", "5:25", "6:25"),
        3 to Triple("4:20", "5:20", "6:35"),
        4 to Triple("4:30", "5:30", "6:38"),
        5 to Triple("4:42", "5:42", "6:28"),
        6 to Triple("4:50", "5:50", "6:10"),
        7 to Triple("4:55", "5:55", "5:48"),
        8 to Triple("5:05", "6:08", "5:30"),
        9 to Triple("5:18", "6:22", "5:22"),
        10 to Triple("5:28", "6:32", "5:32"),
        11 to Triple("5:20", "6:25", "5:48"),
        12 to Triple("5:00", "6:02", "6:02")
    )

    fun getMonthlyAlmanacList(): List<MonthlyAlmanacSummary> {
        val months = PaOCalendarEngine.getTwelvePaOMonths()
        return months.map { info ->
            val sun = monthlySunTimes[info.monthIndex] ?: Triple("5:00", "6:00", "6:00")
            val yatyazaDays = (0..6).filter { wd ->
                PaOLunarMath.calYatyaza(info.monthIndex, wd)
            }
            val pyathadaDays = (0..6).filter { wd ->
                PaOLunarMath.calPyathada(info.monthIndex, wd)
            }
            MonthlyAlmanacSummary(
                monthIndex = info.monthIndex,
                namePao = info.namePao,
                nameMm = info.nameMm,
                nameEn = info.nameEn,
                dawnTime = sun.first,
                sunriseTime = sun.second,
                sunsetTime = sun.third,
                dragonDirection = PaOLunarMath.calNagahle(info.monthIndex),
                yatyazaWeekdays = yatyazaDays,
                pyathadaWeekdays = pyathadaDays,
                nameTh = info.nameTh
            )
        }
    }

    fun getYearlyMiniMonths(year: Int, language: DisplayLanguage): List<MiniMonthSummary> {
        return (1..12).map { m ->
            val ym = YearMonth.of(year, m)
            val cells = PaOCalendarEngine.getMonthGrid(ym)
            val midLunar = cells.firstOrNull { it.isCurrentMonth && it.date.dayOfMonth == 15 }?.lunarDate
                ?: cells.first { it.isCurrentMonth }.lunarDate
            val monthName = PaOCalendarEngine.getMonthName(
                midLunar.monthIndex,
                midLunar.monthType,
                midLunar.yearType,
                language
            )
            val holidays = cells.count { it.isCurrentMonth && (it.lunarDate.holidays.isNotEmpty() || it.lunarDate.isSabbath) }
            MiniMonthSummary(
                yearMonth = ym,
                cells = cells,
                primaryLunarMonthName = monthName,
                dragonDirection = midLunar.dragonHeadDirection,
                holidayCount = holidays
            )
        }
    }

    fun calculateDateDifference(first: LocalDate, second: LocalDate): DateDiffResult {
        val (start, end) = if (!first.isAfter(second)) first to second else second to first
        val period = Period.between(start, end)
        val totalDays = ChronoUnit.DAYS.between(start, end)
        return DateDiffResult(
            startDate = start,
            endDate = end,
            years = period.years,
            months = period.months,
            days = period.days,
            totalDays = totalDays,
            totalWeeks = totalDays / 7,
            remainingDays = totalDays % 7
        )
    }

    fun calculateAge(birthDate: LocalDate, asOfDate: LocalDate = LocalDate.now()): AgeResult {
        val safeBirth = if (birthDate.isAfter(asOfDate)) asOfDate else birthDate
        val period = Period.between(safeBirth, asOfDate)
        val totalDays = ChronoUnit.DAYS.between(safeBirth, asOfDate)
        val birthJdn = PaOCalendarEngine.localDateToJdn(safeBirth)
        val weekday = ((birthJdn + 2) % 7).toInt()

        var nextBirthday = safeBirth.withYear(asOfDate.year)
        if (!nextBirthday.isAfter(asOfDate) && nextBirthday != asOfDate) {
            nextBirthday = nextBirthday.plusYears(1)
        }
        val daysUntil = ChronoUnit.DAYS.between(asOfDate, nextBirthday)

        return AgeResult(
            birthDate = safeBirth,
            asOfDate = asOfDate,
            years = period.years,
            months = period.months,
            days = period.days,
            totalDaysLived = totalDays,
            birthWeekday = weekday,
            daysUntilNextBirthday = daysUntil
        )
    }

    // Clockwise 8-house sequence: Sun(0), Mon(1), Tue(2), Wed(3), Sat(4), Thu(5), Rahu(6), Fri(7)
    private val thetYaukHouses = listOf(
        Triple("တနင်္ဂနွေႏ (နေ)", "တနင်္ဂနွေ", "Sun (1)"),
        Triple("တနင်္လာႏ (လာ)", "တနင်္လာ", "Moon (2)"),
        Triple("အင်္ဂါႏ (စေတ်)", "အင်္ဂါ", "Mars (3)"),
        Triple("ဗုဒ္ဓဟူꩻ (ပုဒ်)", "ဗုဒ္ဓဟူး", "Mercury (4)"),
        Triple("စနေႏ (စနေ)", "စနေ", "Saturn (7)"),
        Triple("ကျာႏသပတေꩻ (ကြာ)", "ကြာသပတေး", "Jupiter (5)"),
        Triple("ရာဟု (ရာဟု)", "ရာဟု", "Rahu (8)"),
        Triple("သောကျာႏ (သော)", "သောကြာ", "Venus (6)")
    )

    private val houseDirections = listOf(
        "အီသာန (ကွဉ်ႏထင်ꩻ)" to "အရှေ့မြောက်",
        "ပုဗ္ဗ (ကွဉ်ႏ)" to "အရှေ့",
        "အဂ္ဂိ (ကွဉ်ႏနဝ်)" to "အရှေ့တောင်",
        "ဒက္ခိဏ (နဝ်)" to "တောင်",
        "နေရတိ (တွို့ꩻနဝ်)" to "အနောက်တောင်",
        "ပစ္ဆိမ (တွို့ꩻ)" to "အနောက်",
        "ဝါယပ္ပ (တွို့ꩻထင်ꩻ)" to "အနောက်မြောက်",
        "ဥတ္တရ (ထင်ꩻ)" to "မြောက်"
    )

    private val houseOutlooks = listOf(
        Triple("မေတ္တာႏတွမ်ႏ ကံႏဟဝ်တိုꩻတက်၊ ထာꩻမာꩻအောင်ႏမျင်ႏ", "ကံဇာတာတက်ပြီး အကြံအစည်အောင်မြင်တတ်သည်", "Favorable leadership & steady progress"),
        Triple("သꩻရေꩻပျောႏသွင်ႏ၊ ထာꩻမာꩻအကျိုꩻအဝ်ႏ", "စိတ်ချမ်းသာရပြီး လုပ်ငန်းအကျိုးပေးသည်", "Peaceful growth & emotional harmony"),
        Triple("ကျိုꩻစာꩻအာႏထုတ်ဗာႏ၊ ထိန်ꩻသိမ်ꩻသတိꩻဟဝ်", "ဝီရိယစိုက်ထုတ်ရန်နှင့် စိတ်လောကြီးမှုထိန်းရန်", "Active effort required; stay patient"),
        Triple("ပညာႏ၊ မိတ်ဆွေႏတွမ်ႏ စီꩻပွာꩻတိုꩻတက်", "မိတ်ဆွေကူညီမှုနှင့် စီးပွားတိုးတက်နိုင်သည်", "Communication, friends & commerce thrive"),
        Triple("အခက်အခဲႏထွာနွောင်ꩻ၊ ကုသိုလ်ႏမာꩻအာအာ", "ကျန်းမာရေးဂရုစိုက်ပြီး ကုသိုလ်ပွားများသင့်သည်", "Steady endurance; focus on charity & health"),
        Triple("ပညာႏဉာဏ်ႏထက်မျက်၊ လာဘ်လာဘဟဝ်", "ပညာဉာဏ်ပွင့်လင်းပြီး လာဘ်ရွှင်တတ်သည်", "Wisdom, blessings & good fortune"),
        Triple("ခရီးတွမ်ႏ အပြောင်ꩻအလဲႏအာ၊ သတိꩻဟဝ်", "ခရီးသွားခြင်းနှင့် အပြောင်းအလဲများ ကြုံရတတ်သည်", "Travel & unexpected shifts; stay mindful"),
        Triple("ထာꩻပျောႏသွင်ႏ၊ ဥစ္စာႏဓနတွမ်ႏ မေတ္တာႏဟဝ်", "စီးပွားလာဘ်လာဘနှင့် မေတ္တာရေးကောင်းမွန်သည်", "Prosperity, creativity & warm relationships")
    )

    private val thetYaukHousesTh = listOf(
        "พระอาทิตย์ (๑)",
        "พระจันทร์ (๒)",
        "พระอังคาร (๓)",
        "พระพุธ (๔)",
        "พระเสาร์ (๗)",
        "พระพฤหัสบดี (๕)",
        "พระราหู (๘)",
        "พระศุกร์ (๖)"
    )

    private val houseDirectionsTh = listOf(
        "อีสาน (ตะวันออกเฉียงเหนือ)",
        "บูรพา (ตะวันออก)",
        "อาคเนย์ (ตะวันออกเฉียงใต้)",
        "ทักษิณ (ใต้)",
        "หรดี (ตะวันตกเฉียงใต้)",
        "ประจิม (ตะวันตก)",
        "พายัพ (ตะวันตกเฉียงเหนือ)",
        "อุดร (เหนือ)"
    )

    private val houseOutlooksTh = listOf(
        "ดวงชะตาโดดเด่น มีความก้าวหน้าและความสำเร็จ",
        "จิตใจสงบร่มเย็น การงานราบรื่นและสมหวัง",
        "ต้องใช้ความเพียรพยายามและรอบคอบเป็นพิเศษ",
        "การเจรจา การค้า และมิตรสหายเกื้อหนุนดี",
        "ควรดูแลสุขภาพและหมั่นทำบุญกุศลสม่ำเสมอ",
        "สติปัญญาแจ่มใส มีโชคลาภและผู้ใหญ่เมตตา",
        "มีเกณฑ์เดินทางหรือเปลี่ยนแปลง ควรมีสติเสมอ",
        "โชคลาภ การเงิน และความรักราบรื่นสดใส"
    )

    fun calculateThetYauk(birthWeekday: Int, age: Int): ThetYaukResult {
        // Map weekday (0=Sat, 1=Sun, 2=Mon, 3=Tue, 4=Wed, 5=Thu, 6=Fri) to 8-house index
        val startHouse = when (birthWeekday) {
            1 -> 0 // Sun
            2 -> 1 // Mon
            3 -> 2 // Tue
            4 -> 3 // Wed
            0 -> 4 // Sat
            5 -> 5 // Thu
            else -> 7 // Fri
        }
        val safeAge = age.coerceAtLeast(1)
        val houseIndex = (startHouse + (safeAge - 1)) % 8
        val planet = thetYaukHouses[houseIndex]
        val dir = houseDirections[houseIndex]
        val outlook = houseOutlooks[houseIndex]
        return ThetYaukResult(
            age = safeAge,
            birthWeekday = birthWeekday,
            currentPlanetIndex = houseIndex,
            planetPao = planet.first,
            planetMm = planet.second,
            planetEn = planet.third,
            directionPao = dir.first,
            directionMm = dir.second,
            outlookPao = outlook.first,
            outlookMm = outlook.second,
            outlookEn = outlook.third,
            planetTh = thetYaukHousesTh[houseIndex],
            directionTh = houseDirectionsTh[houseIndex],
            outlookTh = houseOutlooksTh[houseIndex]
        )
    }

    fun getAuspiciousHoursForWeekday(weekday: Int): List<AuspiciousHourEntry> {
        return when (weekday) {
            1 -> listOf(
                AuspiciousHourEntry("06:00 – 07:30", "အခါႏဟဝ် (မွူးရဝ်ꩻ)", "နံနက် မင်္ဂလာအခါ", "Morning Blessing", true, "ฤกษ์ดีช่วงเช้า (สิริมงคล)"),
                AuspiciousHourEntry("10:30 – 12:00", "စီꩻပွာꩻရေꩻအခါႏ", "စီးပွားတိုးတက်အခါ", "Commerce & Work", true, "ฤกษ์การค้าและการงาน"),
                AuspiciousHourEntry("15:00 – 16:30", "မိတ်ဆွေႏထွာအခါႏ", "မိတ်ဆွေဆုံစည်းအခါ", "Social & Travel", false, "ฤกษ์พบปะและเดินทาง")
            )
            2 -> listOf(
                AuspiciousHourEntry("07:30 – 09:00", "လာဘ်လာဘအခါႏ", "လာဘ်ရွှင်အခါ", "Good Fortune", true, "ฤกษ์โชคลาภรุ่งเรือง"),
                AuspiciousHourEntry("12:00 – 13:30", "အောင်ႏမျင်ႏအခါႏ", "အောင်မြင်အခါ", "Success & Planning", true, "ฤกษ์ความสำเร็จและวางแผน"),
                AuspiciousHourEntry("16:30 – 18:00", "သꩻချမ်ꩻသာႏအခါႏ", "အေးချမ်းသာယာအခါ", "Peaceful Evening", false, "ฤกษ์สงบร่มเย็น")
            )
            3 -> listOf(
                AuspiciousHourEntry("06:00 – 07:30", "အာႏရဲင်ꩻထင်ႏအခါႏ", "အားသစ်လောင်းအခါ", "Fresh Start", true, "ฤกษ์เริ่มต้นใหม่"),
                AuspiciousHourEntry("13:30 – 15:00", "ထာꩻမာꩻစအခါႏ", "လုပ်ငန်းစတင်အခါ", "Project Launch", true, "ฤกษ์เปิดกิจการ/เริ่มงาน"),
                AuspiciousHourEntry("18:00 – 19:30", "မေတ္တာႏအခါႏ", "မေတ္တာတရားအခါ", "Family Harmony", false, "ฤกษ์เมตตามหานิยม")
            )
            4 -> listOf(
                AuspiciousHourEntry("09:00 – 10:30", "ပညာႏတွမ်ႏ ကုန်ႏသယ်ႏအခါႏ", "ပညာနှင့် ကုန်သွယ်အခါ", "Study & Trade", true, "ฤกษ์การศึกษาและค้าขาย"),
                AuspiciousHourEntry("13:30 – 15:00", "အခါႏဟဝ်တန်", "မင်္ဂလာအခါကြီး", "Prime Auspicious", true, "มหาฤกษ์มงคล"),
                AuspiciousHourEntry("16:30 – 18:00", "ခရီးထန်ႏအခါႏ", "ခရီးသွားအခါ", "Journey & Meetings", false, "ฤกษ์เดินทางและเจรจา")
            )
            5 -> listOf(
                AuspiciousHourEntry("06:00 – 07:30", "ကုသိုလ်ႏမင်္ဂလာႏအခါႏ", "ကုသိုလ်မင်္ဂလာအခါ", "Merit & Blessing", true, "ฤกษ์ทำบุญและสิริมงคล"),
                AuspiciousHourEntry("10:30 – 12:00", "ပညာႏအခါႏဟဝ်", "ပညာရေးအခါကောင်း", "Wisdom & Teaching", true, "ฤกษ์สติปัญญาและการเรียนรู้"),
                AuspiciousHourEntry("15:00 – 16:30", "လာဘ်ထွာအခါႏ", "လာဘ်ပွင့်အခါ", "Prosperity", false, "ฤกษ์เปิดทรัพย์รับโชค")
            )
            6 -> listOf(
                AuspiciousHourEntry("07:30 – 09:00", "မေတ္တာႏတွမ်ႏ အလှူအခါႏ", "မေတ္တာနှင့် အလှူအခါ", "Charity & Warmth", true, "ฤกษ์ทำทานและความเมตตา"),
                AuspiciousHourEntry("12:00 – 13:30", "စီꩻပွာꩻအခါႏ", "စီးပွားရေးအခါ", "Business & Deals", true, "ฤกษ์ธุรกิจและการเจรจา"),
                AuspiciousHourEntry("16:30 – 18:00", "ပျောႏသွင်ႏအခါႏ", "ပျော်ရွှင်ဖွယ်အခါ", "Celebration", false, "ฤกษ์มงคลเฉลิมฉลอง")
            )
            else -> listOf(
                AuspiciousHourEntry("09:00 – 10:30", "တိန်ႏခွေါင်အခါႏ", "ခိုင်မြဲတည်တံ့အခါ", "Stability & Grounding", true, "ฤกษ์มั่นคงถาวร"),
                AuspiciousHourEntry("13:30 – 15:00", "ကိစ္စထွူအောင်ႏအခါႏ", "လုပ်ငန်းပြီးမြောက်အခါ", "Completion", true, "ฤกษ์สำเร็จลุล่วง"),
                AuspiciousHourEntry("18:00 – 19:30", "ဘာႏဝနာႏအခါႏ", "တရားဘာဝနာအခါ", "Mindfulness", false, "ฤกษ์เจริญสติภาวนา")
            )
        }
    }

    fun formatWeekdayShortComma(weekdays: List<Int>, language: DisplayLanguage): String {
        val sep = if (language == DisplayLanguage.ENGLISH || language == DisplayLanguage.THAI) ", " else "၊ "
        return weekdays.joinToString(sep) { wd ->
            PaOCalendarEngine.getWeekdayName(wd, language)
        }
    }

    fun formatNumber(value: Int, numerals: NumeralStyle): String =
        PaOCalendarEngine.formatDigits(value, numerals)
}
