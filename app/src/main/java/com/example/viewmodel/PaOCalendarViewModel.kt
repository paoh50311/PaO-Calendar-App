package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.calendar.PaOCalendarEngine
import com.example.data.PreferencesRepository
import com.example.model.CalendarDayCell
import com.example.model.DisplayLanguage
import com.example.model.HolidayCategory
import com.example.model.MoonPhase
import com.example.model.NumeralStyle
import com.example.model.PaOLunarDate
import com.example.model.ThemePreference
import com.example.model.UserPreferences
import com.example.model.YearHolidayEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

enum class AppTab {
    CALENDAR,
    FESTIVALS,
    CONVERTER,
    SETTINGS
}

enum class FestivalFilter {
    ALL,
    PAO_CULTURAL,
    UPOSATHA_FULL_MOON
}

data class CalendarUiState(
    val currentTab: AppTab = AppTab.CALENDAR,
    val displayedMonth: YearMonth = YearMonth.now(),
    val selectedDate: LocalDate = LocalDate.now(),
    val monthGrid: List<CalendarDayCell> = PaOCalendarEngine.getMonthGrid(YearMonth.now()),
    val selectedLunarDate: PaOLunarDate = PaOCalendarEngine.localDateToPaOLunarDate(LocalDate.now()),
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

    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(currentTab = tab) }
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
        _uiState.update { it.copy(currentTab = AppTab.CALENDAR) }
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
        val today = LocalDate.now()
        selectDate(today)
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
        viewModelScope.launch { prefsRepo.setLanguage(language) }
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
