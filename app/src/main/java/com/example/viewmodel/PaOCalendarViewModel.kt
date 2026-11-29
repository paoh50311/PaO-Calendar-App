package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.calendar.MiniMonthSummary
import com.example.calendar.PaOAstrologyEngine
import com.example.calendar.PaOCalendarEngine
import com.example.data.PreferencesRepository
import com.example.model.CalendarDayCell
import com.example.model.CalendarNote
import com.example.model.DisplayLanguage
import com.example.model.HolidayCategory
import com.example.model.MoonPhase
import com.example.model.NumeralStyle
import com.example.model.PaOLunarDate
import com.example.model.ThemeBackgroundPreset
import com.example.model.ThemePreference
import com.example.model.UserPreferences
import com.example.model.YearHolidayEntry
import com.example.notifications.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate
import java.time.YearMonth
import java.util.UUID

enum class AppTab {
    CALENDAR,
    YEARLY,
    ALMANAC,
    SETTINGS
}

enum class SecondaryDestination {
    NONE,
    NOTES,
    FESTIVALS,
    CONVERTER,
    THEMES,
    AGE_CALCULATOR,
    AUSPICIOUS_TIMES,
    THET_YAUK,
    ABOUT
}

enum class FestivalFilter {
    ALL,
    PAO_CULTURAL,
    UPOSATHA_FULL_MOON
}

data class CalendarUiState(
    val currentTab: AppTab = AppTab.CALENDAR,
    val secondaryDestination: SecondaryDestination = SecondaryDestination.NONE,
    val almanacSubTab: Int = 0, // 0 = 12 Months Sun/Nagahle, 1 = Yatyaza/Pyathada, 2 = Calculators
    val displayedMonth: YearMonth = YearMonth.now(),
    val selectedDate: LocalDate = LocalDate.now(),
    val monthGrid: List<CalendarDayCell> = PaOCalendarEngine.getMonthGrid(YearMonth.now()),
    val selectedLunarDate: PaOLunarDate = PaOCalendarEngine.localDateToPaOLunarDate(LocalDate.now()),
    val yearlyYear: Int = LocalDate.now().year,
    val yearlyMiniMonths: List<MiniMonthSummary> = PaOAstrologyEngine.getYearlyMiniMonths(
        LocalDate.now().year,
        DisplayLanguage.PAO_BILINGUAL
    ),
    val festivalYear: Int = LocalDate.now().year,
    val festivalFilter: FestivalFilter = FestivalFilter.ALL,
    val yearHolidays: List<YearHolidayEntry> = PaOCalendarEngine.getYearHolidays(LocalDate.now().year),
    val yearUposatha: List<YearHolidayEntry> = PaOCalendarEngine.getYearUposathaDays(LocalDate.now().year),
    // Converter states
    val converterGregorianDate: LocalDate = LocalDate.now(),
    val converterGregorianResult: PaOLunarDate = PaOCalendarEngine.localDateToPaOLunarDate(LocalDate.now()),
    val converterLunarYear: Int = PaOCalendarEngine.localDateToPaOLunarDate(LocalDate.now()).myanmarYear,
    val converterLunarMonth: Int = PaOCalendarEngine.localDateToPaOLunarDate(LocalDate.now()).monthIndex,
    val converterIsSecondWaso: Boolean = false,
    val converterMoonPhase: MoonPhase = PaOCalendarEngine.localDateToPaOLunarDate(LocalDate.now()).moonPhase,
    val converterFortnightDay: Int = PaOCalendarEngine.localDateToPaOLunarDate(LocalDate.now()).fortnightDay,
    val converterLunarResultDate: LocalDate = LocalDate.now(),
    val converterLunarResultInfo: PaOLunarDate = PaOCalendarEngine.localDateToPaOLunarDate(LocalDate.now())
)

class PaOCalendarViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = PreferencesRepository(application.applicationContext)

    val preferences: StateFlow<UserPreferences> = prefsRepo.preferencesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserPreferences()
    )

    val notes: StateFlow<List<CalendarNote>> = prefsRepo.notesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    fun selectTab(tab: AppTab) {
        _uiState.update {
            it.copy(
                currentTab = tab,
                secondaryDestination = SecondaryDestination.NONE
            )
        }
    }

    fun openSecondary(destination: SecondaryDestination) {
        _uiState.update { it.copy(secondaryDestination = destination) }
    }

    fun closeSecondary() {
        _uiState.update { it.copy(secondaryDestination = SecondaryDestination.NONE) }
    }

    fun selectAlmanacSubTab(index: Int) {
        _uiState.update { it.copy(almanacSubTab = index.coerceIn(0, 2)) }
    }

    fun selectDate(date: LocalDate) {
        val targetMonth = YearMonth.from(date)
        _uiState.update { state ->
            val updatedGrid = if (targetMonth != state.displayedMonth) {
                PaOCalendarEngine.getMonthGrid(targetMonth)
            } else {
                state.monthGrid
            }
            state.copy(
                displayedMonth = targetMonth,
                selectedDate = date,
                monthGrid = updatedGrid,
                selectedLunarDate = PaOCalendarEngine.localDateToPaOLunarDate(date)
            )
        }
    }

    fun jumpToDateInCalendar(date: LocalDate) {
        selectDate(date)
        _uiState.update {
            it.copy(
                currentTab = AppTab.CALENDAR,
                secondaryDestination = SecondaryDestination.NONE
            )
        }
    }

    fun jumpToMonthInCalendar(yearMonth: YearMonth) {
        setDisplayedMonth(yearMonth)
        _uiState.update {
            it.copy(
                currentTab = AppTab.CALENDAR,
                secondaryDestination = SecondaryDestination.NONE
            )
        }
    }

    fun previousMonth() {
        val prev = _uiState.value.displayedMonth.minusMonths(1)
        setDisplayedMonth(prev)
    }

    fun nextMonth() {
        val next = _uiState.value.displayedMonth.plusMonths(1)
        setDisplayedMonth(next)
    }

    fun setDisplayedMonth(yearMonth: YearMonth) {
        _uiState.update { state ->
            val newSelected = if (YearMonth.from(state.selectedDate) == yearMonth) {
                state.selectedDate
            } else {
                val clampedDay = state.selectedDate.dayOfMonth.coerceAtMost(yearMonth.lengthOfMonth())
                yearMonth.atDay(clampedDay)
            }
            state.copy(
                displayedMonth = yearMonth,
                selectedDate = newSelected,
                monthGrid = PaOCalendarEngine.getMonthGrid(yearMonth),
                selectedLunarDate = PaOCalendarEngine.localDateToPaOLunarDate(newSelected)
            )
        }
    }

    fun jumpToToday() {
        selectDate(LocalDate.now())
    }

    fun setYearlyYear(year: Int) {
        val safeYear = year.coerceIn(1900, 2100)
        val lang = preferences.value.language
        _uiState.update {
            it.copy(
                yearlyYear = safeYear,
                yearlyMiniMonths = PaOAstrologyEngine.getYearlyMiniMonths(safeYear, lang)
            )
        }
    }

    fun setFestivalYear(year: Int) {
        val safeYear = year.coerceIn(1900, 2100)
        _uiState.update {
            it.copy(
                festivalYear = safeYear,
                yearHolidays = PaOCalendarEngine.getYearHolidays(safeYear),
                yearUposatha = PaOCalendarEngine.getYearUposathaDays(safeYear)
            )
        }
    }

    fun setFestivalFilter(filter: FestivalFilter) {
        _uiState.update { it.copy(festivalFilter = filter) }
    }

    fun updateConverterGregorian(date: LocalDate) {
        _uiState.update {
            it.copy(
                converterGregorianDate = date,
                converterGregorianResult = PaOCalendarEngine.localDateToPaOLunarDate(date)
            )
        }
    }

    fun updateConverterLunar(
        year: Int = _uiState.value.converterLunarYear,
        monthIndex: Int = _uiState.value.converterLunarMonth,
        isSecondWaso: Boolean = _uiState.value.converterIsSecondWaso,
        moonPhase: MoonPhase = _uiState.value.converterMoonPhase,
        fortnightDay: Int = _uiState.value.converterFortnightDay
    ) {
        val safeYear = year.coerceIn(1260, 1460)
        val safeDay = when (moonPhase) {
            MoonPhase.FULL_MOON -> 15
            MoonPhase.NEW_MOON -> 15
            MoonPhase.WAXING -> fortnightDay.coerceIn(1, 14)
            MoonPhase.WANING -> fortnightDay.coerceIn(1, 14)
        }
        val jdn = PaOCalendarEngine.lunarToJdn(
            myanmarYear = safeYear,
            monthIndex = monthIndex,
            isSecondWaso = isSecondWaso,
            moonPhase = moonPhase,
            fortnightDay = safeDay
        )
        val gregorian = PaOCalendarEngine.jdnToLocalDate(jdn)
        val lunar = PaOCalendarEngine.jdnToPaOLunarDate(jdn)
        _uiState.update {
            it.copy(
                converterLunarYear = safeYear,
                converterLunarMonth = monthIndex,
                converterIsSecondWaso = isSecondWaso,
                converterMoonPhase = moonPhase,
                converterFortnightDay = safeDay,
                converterLunarResultDate = gregorian,
                converterLunarResultInfo = lunar
            )
        }
    }

    fun setLanguage(language: DisplayLanguage) {
        viewModelScope.launch {
            prefsRepo.setLanguage(language)
            _uiState.update { state ->
                state.copy(
                    yearlyMiniMonths = PaOAstrologyEngine.getYearlyMiniMonths(state.yearlyYear, language)
                )
            }
        }
    }

    fun setNumeralStyle(style: NumeralStyle) {
        viewModelScope.launch { prefsRepo.setNumeralStyle(style) }
    }

    fun setShowAlmanac(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowAlmanac(show) }
    }

    fun setThemePreference(theme: ThemePreference) {
        viewModelScope.launch { prefsRepo.setThemePreference(theme) }
    }

    fun setFontScale(scale: Float) {
        viewModelScope.launch { prefsRepo.setFontScale(scale) }
    }

    fun setThemeBackground(preset: ThemeBackgroundPreset) {
        viewModelScope.launch { prefsRepo.setThemeBackground(preset) }
    }

    fun saveCustomBackgroundUri(uri: Uri) {
        val appContext = getApplication<Application>().applicationContext
        viewModelScope.launch(Dispatchers.IO) {
            val savedPath = runCatching {
                val outFile = File(appContext.filesDir, "custom_theme_bg.jpg")
                appContext.contentResolver.openInputStream(uri)?.use { input ->
                    outFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                outFile.absolutePath
            }.getOrNull()
            if (!savedPath.isNullOrBlank()) {
                prefsRepo.setThemeBackground(ThemeBackgroundPreset.CUSTOM_PHOTO, savedPath)
            }
        }
    }

    fun setSabbathReminder(enabled: Boolean) {
        val appContext = getApplication<Application>().applicationContext
        viewModelScope.launch {
            prefsRepo.setSabbathReminder(enabled)
            val current = preferences.value
            ReminderScheduler.syncSchedule(appContext, enabled, current.holidayReminderEnabled)
            if (enabled) {
                ReminderScheduler.checkAndNotify(
                    appContext,
                    sabbathEnabled = true,
                    holidayEnabled = current.holidayReminderEnabled,
                    language = current.language
                )
            }
        }
    }

    fun setHolidayReminder(enabled: Boolean) {
        val appContext = getApplication<Application>().applicationContext
        viewModelScope.launch {
            prefsRepo.setHolidayReminder(enabled)
            val current = preferences.value
            ReminderScheduler.syncSchedule(appContext, current.sabbathReminderEnabled, enabled)
            if (enabled) {
                ReminderScheduler.checkAndNotify(
                    appContext,
                    sabbathEnabled = current.sabbathReminderEnabled,
                    holidayEnabled = true,
                    language = current.language
                )
            }
        }
    }

    fun addNote(date: LocalDate, title: String, content: String) {
        if (title.isBlank() && content.isBlank()) return
        val note = CalendarNote(
            id = UUID.randomUUID().toString(),
            dateIso = date.toString(),
            title = title.trim().ifBlank { "မှတ်စု" },
            content = content.trim()
        )
        viewModelScope.launch { prefsRepo.addNote(note) }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch { prefsRepo.deleteNote(noteId) }
    }

    fun filteredFestivalEntries(state: CalendarUiState): List<YearHolidayEntry> {
        return when (state.festivalFilter) {
            FestivalFilter.ALL -> state.yearHolidays
            FestivalFilter.PAO_CULTURAL -> state.yearHolidays.filter { entry ->
                entry.holidays.any { it.category == HolidayCategory.PAO_CULTURAL }
            }
            FestivalFilter.UPOSATHA_FULL_MOON -> state.yearUposatha
        }
    }
}
