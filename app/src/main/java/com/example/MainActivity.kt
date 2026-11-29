package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.DisplayLanguage
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.ConverterScreen
import com.example.ui.screens.FestivalsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.PaOCalendarTheme
import com.example.viewmodel.AppTab
import com.example.viewmodel.PaOCalendarViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: PaOCalendarViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val preferences by viewModel.preferences.collectAsStateWithLifecycle()

            PaOCalendarTheme(themePreference = preferences.themePreference) {
                PaOCalendarApp(
                    viewModel = viewModel,
                    uiState = uiState,
                    preferences = preferences
                )
            }
        }
    }
}

private data class NavDestination(
    val tab: AppTab,
    val labelPao: String,
    val labelMm: String,
    val labelEn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val navDestinations = listOf(
    NavDestination(
        tab = AppTab.CALENDAR,
        labelPao = "ပြက္ခဒိန်",
        labelMm = "ပြက္ခဒိန်",
        labelEn = "Calendar",
        selectedIcon = Icons.Filled.CalendarMonth,
        unselectedIcon = Icons.Outlined.CalendarMonth,
        testTag = "nav_calendar"
    ),
    NavDestination(
        tab = AppTab.FESTIVALS,
        labelPao = "ပွယ်ꩻတန်",
        labelMm = "ပွဲတော်",
        labelEn = "Festivals",
        selectedIcon = Icons.Filled.Celebration,
        unselectedIcon = Icons.Outlined.Celebration,
        testTag = "nav_festivals"
    ),
    NavDestination(
        tab = AppTab.CONVERTER,
        labelPao = "ပြောင်ꩻနီꩻ",
        labelMm = "ပြောင်းလဲ",
        labelEn = "Convert",
        selectedIcon = Icons.Filled.SwapHoriz,
        unselectedIcon = Icons.Outlined.SwapHoriz,
        testTag = "nav_converter"
    ),
    NavDestination(
        tab = AppTab.SETTINGS,
        labelPao = "တိန်ႏချက်",
        labelMm = "ပြင်ဆင်",
        labelEn = "Settings",
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_settings"
    )
)

@Composable
private fun PaOCalendarApp(
    viewModel: PaOCalendarViewModel,
    uiState: com.example.viewmodel.CalendarUiState,
    preferences: com.example.model.UserPreferences
) {
    BackHandler(enabled = uiState.currentTab != AppTab.CALENDAR) {
        viewModel.selectTab(AppTab.CALENDAR)
    }

    val language = preferences.language

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail) {
                    val barShape = RoundedCornerShape(26.dp)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .shadow(14.dp, barShape)
                            .clip(barShape)
                            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                            .padding(bottom = 3.dp)
                    ) {
                        NavigationBar(
                            windowInsets = WindowInsets(0.dp),
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier
                                .clip(barShape)
                                .border(
                                    width = 1.dp,
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.65f),
                                            MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                                        )
                                    ),
                                    shape = barShape
                                )
                        ) {
                            navDestinations.forEach { dest ->
                                val selected = uiState.currentTab == dest.tab
                                val labelText = when (language) {
                                    DisplayLanguage.PAO_ONLY -> dest.labelPao
                                    DisplayLanguage.PAO_BILINGUAL -> dest.labelEn
                                    DisplayLanguage.MYANMAR_BILINGUAL -> dest.labelMm
                                }
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.labelEn
                                        )
                                    },
                                    label = { Text(labelText, maxLines = 1) },
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.shadow(6.dp)
                    ) {
                        navDestinations.forEach { dest ->
                            val selected = uiState.currentTab == dest.tab
                            val labelText = when (language) {
                                DisplayLanguage.PAO_ONLY -> dest.labelPao
                                DisplayLanguage.PAO_BILINGUAL -> dest.labelEn
                                DisplayLanguage.MYANMAR_BILINGUAL -> dest.labelMm
                            }
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.labelEn
                                    )
                                },
                                label = { Text(labelText, maxLines = 1) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    Crossfade(targetState = uiState.currentTab, label = "tab_crossfade") { tab ->
                        when (tab) {
                            AppTab.CALENDAR -> CalendarScreen(
                                state = uiState,
                                preferences = preferences,
                                onSelectDate = viewModel::selectDate,
                                onPreviousMonth = viewModel::previousMonth,
                                onNextMonth = viewModel::nextMonth,
                                onSelectMonthYear = viewModel::setDisplayedMonth,
                                onJumpToToday = viewModel::jumpToToday
                            )

                            AppTab.FESTIVALS -> FestivalsScreen(
                                state = uiState,
                                preferences = preferences,
                                entries = viewModel.filteredFestivalEntries(uiState),
                                onChangeYear = viewModel::setFestivalYear,
                                onSelectFilter = viewModel::setFestivalFilter,
                                onJumpToDate = viewModel::jumpToDateInCalendar
                            )

                            AppTab.CONVERTER -> ConverterScreen(
                                state = uiState,
                                preferences = preferences,
                                onUpdateGregorian = viewModel::updateConverterGregorian,
                                onUpdateLunar = viewModel::updateConverterLunar,
                                onOpenInCalendar = viewModel::jumpToDateInCalendar
                            )

                            AppTab.SETTINGS -> SettingsScreen(
                                preferences = preferences,
                                onSelectLanguage = viewModel::setLanguage,
                                onSelectNumeralStyle = viewModel::setNumeralStyle,
                                onToggleAlmanac = viewModel::setShowAlmanac,
                                onSelectTheme = viewModel::setThemePreference
                            )
                        }
                    }
                }
            }
        }
    }
}
