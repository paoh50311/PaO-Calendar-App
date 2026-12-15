package com.example

import android.graphics.BitmapFactory
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Help
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NoteAlt
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material.icons.rounded.Widgets
import com.example.BuildConfig
import com.example.ui.components.FAQDialog
import com.example.ui.components.MoreAppsDialog
import com.example.ui.components.WidgetGuideDialog
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ads.AdMobManager
import com.example.model.CalendarNote
import com.example.model.DisplayLanguage
import com.example.model.ThemeBackgroundPreset
import com.example.model.UserPreferences
import com.example.notifications.ReminderScheduler
import com.example.ui.components.AdMobBannerBar
import com.example.ui.components.AppUpdateDialog
import com.example.ui.components.Extruded3DText
import com.example.ui.components.Glossy3DIconBadge
import com.example.ui.screens.AboutAppScreen
import com.example.ui.screens.AgeCalculatorScreen
import com.example.ui.screens.AlmanacHoroscopeScreen
import com.example.ui.screens.AuspiciousTimesScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.ConverterScreen
import com.example.ui.screens.FestivalsScreen
import com.example.ui.screens.PersonalNotesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ThemeGalleryScreen
import com.example.ui.screens.ThetYaukScreen
import com.example.ui.screens.YearlyScreen
import com.example.ui.screens.themePresetBrush
import com.example.ui.theme.FullMoonGold
import com.example.ui.theme.PaOCalendarTheme
import com.example.util.AppShareUtils
import com.example.viewmodel.AppTab
import com.example.viewmodel.CalendarUiState
import com.example.viewmodel.PaOCalendarViewModel
import com.example.viewmodel.SecondaryDestination
import kotlinx.coroutines.launch
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        AdMobManager.initialize(applicationContext)
        setContent {
            val viewModel: PaOCalendarViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val preferences by viewModel.preferences.collectAsStateWithLifecycle()
            val notes by viewModel.notes.collectAsStateWithLifecycle()

            val currentDensity = LocalDensity.current
            val scaledDensity = remember(currentDensity, preferences.fontScale) {
                Density(
                    density = currentDensity.density,
                    fontScale = currentDensity.fontScale * preferences.fontScale
                )
            }

            PaOCalendarTheme(
                themePreference = preferences.themePreference,
                isCharcoalEmerald = preferences.themeBackground == ThemeBackgroundPreset.CHARCOAL_EMERALD
            ) {
                CompositionLocalProvider(LocalDensity provides scaledDensity) {
                    PaOCalendarApp(
                        viewModel = viewModel,
                        uiState = uiState,
                        preferences = preferences,
                        notes = notes
                    )
                }
            }
        }
    }
}

private data class NavDestination(
    val tab: AppTab,
    val labelPao: String,
    val labelMm: String,
    val labelTh: String,
    val labelEn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val badgeTopColor: Color,
    val badgeBottomColor: Color,
    val testTag: String
)

private val navDestinations = listOf(
    NavDestination(
        tab = AppTab.CALENDAR,
        labelPao = "ပြက္ခဒိန်",
        labelMm = "ပြက္ခဒိန်",
        labelTh = "ปฏิทิน",
        labelEn = "Calendar",
        selectedIcon = Icons.Filled.CalendarMonth,
        unselectedIcon = Icons.Outlined.CalendarMonth,
        badgeTopColor = Color(0xFFD6543A),
        badgeBottomColor = Color(0xFF9C2E19),
        testTag = "nav_calendar"
    ),
    NavDestination(
        tab = AppTab.YEARLY,
        labelPao = "နေင်ႏစဲဉ်ႏ",
        labelMm = "နှစ်စဉ်",
        labelTh = "รายปี",
        labelEn = "Yearly",
        selectedIcon = Icons.Filled.GridView,
        unselectedIcon = Icons.Outlined.GridView,
        badgeTopColor = Color(0xFF1F7A4D),
        badgeBottomColor = Color(0xFF0E492C),
        testTag = "nav_yearly"
    ),
    NavDestination(
        tab = AppTab.ALMANAC,
        labelPao = "ဗေဒင်",
        labelMm = "နေ့ထူး/ဗေဒင်",
        labelTh = "พยากรณ์",
        labelEn = "Almanac",
        selectedIcon = Icons.Filled.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        badgeTopColor = Color(0xFFE79D1B),
        badgeBottomColor = Color(0xFFB36D04),
        testTag = "nav_almanac"
    ),
    NavDestination(
        tab = AppTab.SETTINGS,
        labelPao = "တိန်ႏချက်",
        labelMm = "ဆက်တင်",
        labelTh = "ตั้งค่า",
        labelEn = "Settings",
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        badgeTopColor = Color(0xFF3E64B5),
        badgeBottomColor = Color(0xFF233E7D),
        testTag = "nav_settings"
    )
)

@Composable
private fun PaOCalendarApp(
    viewModel: PaOCalendarViewModel,
    uiState: CalendarUiState,
    preferences: UserPreferences,
    notes: List<CalendarNote>
) {
    val context = LocalContext.current
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()
    val language = preferences.language
    val isAdsInitialized by AdMobManager.isInitialized.collectAsStateWithLifecycle()
    var showUpdateDialog by remember { mutableStateOf(false) }
    var showWidgetDialog by remember { mutableStateOf(false) }
    var showFaqDialog by remember { mutableStateOf(false) }
    var showMoreAppsDialog by remember { mutableStateOf(false) }

    if (showUpdateDialog) {
        AppUpdateDialog(
            language = language,
            onDismiss = { showUpdateDialog = false }
        )
    }

    if (showWidgetDialog) {
        WidgetGuideDialog(
            language = language,
            onDismiss = { showWidgetDialog = false }
        )
    }

    if (showFaqDialog) {
        FAQDialog(
            language = language,
            onDismiss = { showFaqDialog = false }
        )
    }

    if (showMoreAppsDialog) {
        MoreAppsDialog(
            onDismiss = { showMoreAppsDialog = false }
        )
    }

    LaunchedEffect(preferences.sabbathReminderEnabled, preferences.holidayReminderEnabled) {
        ReminderScheduler.syncSchedule(
            context = context,
            sabbathEnabled = preferences.sabbathReminderEnabled,
            holidayEnabled = preferences.holidayReminderEnabled
        )
    }

    BackHandler(
        enabled = drawerState.isOpen ||
            uiState.secondaryDestination != SecondaryDestination.NONE ||
            uiState.currentTab != AppTab.CALENDAR
    ) {
        when {
            drawerState.isOpen -> coroutineScope.launch { drawerState.close() }
            uiState.secondaryDestination != SecondaryDestination.NONE -> viewModel.closeSecondary()
            uiState.currentTab != AppTab.CALENDAR -> viewModel.selectTab(AppTab.CALENDAR)
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            PaODrawerContent(
                language = language,
                currentTab = uiState.currentTab,
                secondaryDestination = uiState.secondaryDestination,
                onSelectHome = {
                    viewModel.selectTab(AppTab.CALENDAR)
                    coroutineScope.launch { drawerState.close() }
                },
                onOpenSecondary = { dest ->
                    viewModel.openSecondary(dest)
                    coroutineScope.launch { drawerState.close() }
                },
                onCheckUpdate = {
                    coroutineScope.launch { drawerState.close() }
                    showUpdateDialog = true
                },
                onShareApp = {
                    coroutineScope.launch { drawerState.close() }
                    AppShareUtils.shareDownloadLink(context, language)
                },
                onAddWidget = {
                    coroutineScope.launch { drawerState.close() }
                    showWidgetDialog = true
                },
                onFAQ = {
                    coroutineScope.launch { drawerState.close() }
                    showFaqDialog = true
                },
                onMoreApps = {
                    coroutineScope.launch { drawerState.close() }
                    showMoreAppsDialog = true
                }
            )
        }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            ThemeBackgroundBackdrop(preferences = preferences)

            Column(modifier = Modifier.fillMaxSize()) {
                val topHorizontalInsets = WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Top + WindowInsetsSides.Horizontal
                )
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                val useRail = maxWidth >= 600.dp

                if (uiState.secondaryDestination != SecondaryDestination.NONE) {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = Color.Transparent,
                        contentWindowInsets = topHorizontalInsets
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            Crossfade(
                                targetState = uiState.secondaryDestination,
                                label = "secondary_crossfade"
                            ) { dest ->
                                when (dest) {
                                    SecondaryDestination.NOTES -> PersonalNotesScreen(
                                        notes = notes,
                                        preferences = preferences,
                                        initialDate = uiState.selectedDate,
                                        onAddNote = viewModel::addNote,
                                        onDeleteNote = viewModel::deleteNote,
                                        onJumpToDate = viewModel::jumpToDateInCalendar,
                                        onBack = viewModel::closeSecondary
                                    )

                                    SecondaryDestination.THEMES -> ThemeGalleryScreen(
                                        preferences = preferences,
                                        onSelectPreset = viewModel::setThemeBackground,
                                        onPickCustomPhoto = viewModel::saveCustomBackgroundUri,
                                        onBack = viewModel::closeSecondary
                                    )

                                    SecondaryDestination.AGE_CALCULATOR -> AgeCalculatorScreen(
                                        preferences = preferences,
                                        onBack = viewModel::closeSecondary
                                    )

                                    SecondaryDestination.AUSPICIOUS_TIMES -> AuspiciousTimesScreen(
                                        preferences = preferences,
                                        onBack = viewModel::closeSecondary
                                    )

                                    SecondaryDestination.THET_YAUK -> ThetYaukScreen(
                                        preferences = preferences,
                                        onBack = viewModel::closeSecondary
                                    )

                                    SecondaryDestination.ABOUT -> AboutAppScreen(
                                        language = language,
                                        onBack = viewModel::closeSecondary
                                    )

                                    SecondaryDestination.FESTIVALS -> {
                                        BackHandler { viewModel.closeSecondary() }
                                        Column(modifier = Modifier.fillMaxSize()) {
                                            EmbeddedSecondaryTopBar(
                                                title = when (language) {
                                                    DisplayLanguage.MYANMAR_BILINGUAL -> "ရုံးပိတ်ရက်နှင့် ပွဲတော်များ"
                                                    DisplayLanguage.PAO_ONLY -> "ပွယ်ꩻတန်တွမ်ႏ မွူးနီꩻထူꩻဖုံႏ"
                                                    DisplayLanguage.THAI -> "วันสำคัญและเทศกาล"
                                                    DisplayLanguage.ENGLISH -> "Public & Pa'O Holidays"
                                                    DisplayLanguage.PAO_BILINGUAL -> "ပွယ်ꩻတန် & Holidays"
                                                    DisplayLanguage.MON -> "တ္ၚဲကၟာတ်ရုင် ကေုာံ သဘင်ဂမၠိုင်"
                                                    DisplayLanguage.SHAN -> "ဝၼ်းလိုဝ်ႈ လႄႈ ပွႆးထုင်းစံ"
                                                    DisplayLanguage.KAREN -> "မုၢ်နံၤအိၣ်ဘှံး ဒီး ဘူၣ်လဲၤပွဲဖုံ"
                                                },
                                                onBack = viewModel::closeSecondary
                                            )
                                            FestivalsScreen(
                                                state = uiState,
                                                preferences = preferences,
                                                entries = viewModel.filteredFestivalEntries(uiState),
                                                onChangeYear = viewModel::setFestivalYear,
                                                onSelectFilter = viewModel::setFestivalFilter,
                                                onJumpToDate = viewModel::jumpToDateInCalendar,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }

                                    SecondaryDestination.CONVERTER -> {
                                        BackHandler { viewModel.closeSecondary() }
                                        Column(modifier = Modifier.fillMaxSize()) {
                                            EmbeddedSecondaryTopBar(
                                                title = when (language) {
                                                    DisplayLanguage.MYANMAR_BILINGUAL -> "ရက်စွဲပြောင်းရန်"
                                                    DisplayLanguage.PAO_ONLY -> "ပြောင်ꩻမွူးနီꩻ"
                                                    DisplayLanguage.THAI -> "แปลงวันที่"
                                                    DisplayLanguage.ENGLISH -> "Date Converter"
                                                    DisplayLanguage.PAO_BILINGUAL -> "ပြောင်ꩻနီꩻ • Date Converter"
                                                    DisplayLanguage.MON -> "သၠာဲစၠောအ်စၟတ်တ္ၚဲ"
                                                    DisplayLanguage.SHAN -> "လႅၵ်ႈလၢႆႈဝၼ်းထိ"
                                                    DisplayLanguage.KAREN -> "ဆီတလဲ မုၢ်နံၤမုၢ်သီ"
                                                },
                                                onBack = viewModel::closeSecondary
                                            )
                                            ConverterScreen(
                                                state = uiState,
                                                preferences = preferences,
                                                onUpdateGregorian = viewModel::updateConverterGregorian,
                                                onUpdateLunar = viewModel::updateConverterLunar,
                                                onOpenInCalendar = viewModel::jumpToDateInCalendar,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }

                                    SecondaryDestination.NONE -> Unit
                                }
                            }
                        }
                    }
                } else {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = Color.Transparent,
                        contentWindowInsets = topHorizontalInsets,
                        bottomBar = {
                            if (!useRail) {
                                val barShape = RoundedCornerShape(26.dp)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 6.dp)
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
                                                DisplayLanguage.THAI -> dest.labelTh
                                                DisplayLanguage.ENGLISH -> dest.labelEn
                                                else -> dest.labelMm
                                            }
                                            NavigationBarItem(
                                                selected = selected,
                                                onClick = { viewModel.selectTab(dest.tab) },
                                                icon = {
                                                    if (selected) {
                                                        Glossy3DIconBadge(
                                                            icon = dest.selectedIcon,
                                                            contentDescription = dest.labelEn,
                                                            size = 34.dp,
                                                            iconSize = 19.dp,
                                                            shape = RoundedCornerShape(11.dp),
                                                            topColor = dest.badgeTopColor,
                                                            bottomColor = dest.badgeBottomColor,
                                                            lipColor = Color.Black.copy(alpha = 0.35f)
                                                        )
                                                    } else {
                                                        Icon(
                                                            imageVector = dest.unselectedIcon,
                                                            contentDescription = dest.labelEn
                                                        )
                                                    }
                                                },
                                                label = {
                                                    if (selected) {
                                                        Extruded3DText(
                                                            text = labelText,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.Bold,
                                                            depthDp = 0.7.dp,
                                                            maxLines = 1
                                                        )
                                                    } else {
                                                        Text(labelText, maxLines = 1)
                                                    }
                                                },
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
                                            DisplayLanguage.THAI -> dest.labelTh
                                            DisplayLanguage.ENGLISH -> dest.labelEn
                                            else -> dest.labelMm
                                        }
                                        NavigationRailItem(
                                            selected = selected,
                                            onClick = { viewModel.selectTab(dest.tab) },
                                            icon = {
                                                if (selected) {
                                                    Glossy3DIconBadge(
                                                        icon = dest.selectedIcon,
                                                        contentDescription = dest.labelEn,
                                                        size = 34.dp,
                                                        iconSize = 19.dp,
                                                        shape = RoundedCornerShape(11.dp),
                                                        topColor = dest.badgeTopColor,
                                                        bottomColor = dest.badgeBottomColor,
                                                        lipColor = Color.Black.copy(alpha = 0.35f)
                                                    )
                                                } else {
                                                    Icon(
                                                        imageVector = dest.unselectedIcon,
                                                        contentDescription = dest.labelEn
                                                    )
                                                }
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
                                            notes = notes,
                                            onOpenDrawer = {
                                                coroutineScope.launch { drawerState.open() }
                                            },
                                            onOpenNotificationSettings = {
                                                viewModel.selectTab(AppTab.SETTINGS)
                                            },
                                            onSelectDate = viewModel::selectDate,
                                            onPreviousMonth = viewModel::previousMonth,
                                            onNextMonth = viewModel::nextMonth,
                                            onSelectMonthYear = viewModel::setDisplayedMonth,
                                            onJumpToToday = viewModel::jumpToToday,
                                            onSelectLanguage = viewModel::setLanguage,
                                            onAddNote = viewModel::addNote,
                                            onDeleteNote = viewModel::deleteNote
                                        )

                                        AppTab.YEARLY -> YearlyScreen(
                                            year = uiState.yearlyYear,
                                            miniMonths = uiState.yearlyMiniMonths,
                                            preferences = preferences,
                                            onChangeYear = viewModel::setYearlyYear,
                                            onSelectMonth = viewModel::jumpToMonthInCalendar
                                        )

                                        AppTab.ALMANAC -> AlmanacHoroscopeScreen(
                                            selectedSubTab = uiState.almanacSubTab,
                                            preferences = preferences,
                                            onSelectSubTab = viewModel::selectAlmanacSubTab,
                                            onOpenTool = viewModel::openSecondary,
                                            onOpenDrawer = {
                                                coroutineScope.launch { drawerState.open() }
                                            }
                                        )

                                        AppTab.SETTINGS -> SettingsScreen(
                                            preferences = preferences,
                                            onSelectLanguage = viewModel::setLanguage,
                                            onSelectNumeralStyle = viewModel::setNumeralStyle,
                                            onToggleAlmanac = viewModel::setShowAlmanac,
                                            onSelectTheme = viewModel::setThemePreference,
                                            onChangeFontScale = viewModel::setFontScale,
                                            onOpenThemeGallery = {
                                                viewModel.openSecondary(SecondaryDestination.THEMES)
                                            },
                                            onToggleSabbathReminder = viewModel::setSabbathReminder,
                                            onToggleHolidayReminder = viewModel::setHolidayReminder,
                                            onOpenDrawer = {
                                                coroutineScope.launch { drawerState.open() }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                ) {
                    AdMobBannerBar(
                        isSdkInitialized = isAdsInitialized,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun ThemeBackgroundBackdrop(preferences: UserPreferences) {
    val preset = preferences.themeBackground
    val customBitmap = remember(preferences.customBackgroundPath, preset) {
        if (preset == ThemeBackgroundPreset.CUSTOM_PHOTO &&
            preferences.customBackgroundPath.isNotBlank() &&
            File(preferences.customBackgroundPath).exists()
        ) {
            BitmapFactory.decodeFile(preferences.customBackgroundPath)?.asImageBitmap()
        } else {
            null
        }
    }

    when {
        preset == ThemeBackgroundPreset.CUSTOM_PHOTO && customBitmap != null -> {
            Image(
                bitmap = customBitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.80f))
            )
        }

        preset != ThemeBackgroundPreset.DEFAULT -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(themePresetBrush(preset))
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.82f))
            )
        }

        else -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            )
        }
    }
}

@Composable
private fun EmbeddedSecondaryTopBar(
    title: String,
    onBack: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Glossy3DIconBadge(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                size = 36.dp,
                shape = androidx.compose.foundation.shape.CircleShape,
                topColor = Color(0xFFD6543A),
                bottomColor = Color(0xFF9E2F1A),
                lipColor = Color(0xFF561509),
                onClick = onBack
            )
            Spacer(modifier = Modifier.width(10.dp))
            Extruded3DText(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                depthDp = 1.2.dp
            )
        }
    }
}

@Composable
private fun PaODrawerContent(
    language: DisplayLanguage,
    currentTab: AppTab,
    secondaryDestination: SecondaryDestination,
    onSelectHome: () -> Unit,
    onOpenSecondary: (SecondaryDestination) -> Unit,
    onCheckUpdate: () -> Unit,
    onShareApp: () -> Unit,
    onAddWidget: () -> Unit,
    onFAQ: () -> Unit,
    onMoreApps: () -> Unit
) {
    ModalDrawerSheet(
        modifier = Modifier.width(300.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF1F4D36), Color(0xFF0E2B1E))
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White,
                        shadowElevation = 8.dp,
                        modifier = Modifier.size(54.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(13.dp)
                                    .background(Color(0xFFC62828))
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "၁၀၀",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFFE65100)
                            )
                            Text(
                                text = "ပြက္ခဒိန်",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF455A64)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column {
                        Extruded3DText(
                            text = "Pa'O Calendar",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            extrudeColor = Color(0xFF07150E),
                            depthDp = 1.4.dp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "v2.1 • 100% Offline",
                            style = MaterialTheme.typography.bodySmall,
                            color = FullMoonGold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            NavigationDrawerItem(
                label = {
                    Extruded3DText(
                        text = "Home",
                        depthDp = 0.7.dp,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                selected = secondaryDestination == SecondaryDestination.NONE && currentTab == AppTab.CALENDAR,
                onClick = onSelectHome,
                icon = {
                    Glossy3DIconBadge(
                        icon = Icons.Rounded.Home,
                        contentDescription = null,
                        size = 30.dp,
                        shape = RoundedCornerShape(9.dp),
                        topColor = Color(0xFFD6543A),
                        bottomColor = Color(0xFF9C2E19)
                    )
                },
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            NavigationDrawerItem(
                label = {
                    Extruded3DText(
                        text = "My Notes",
                        depthDp = 0.7.dp,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                selected = secondaryDestination == SecondaryDestination.NOTES,
                onClick = { onOpenSecondary(SecondaryDestination.NOTES) },
                icon = {
                    Glossy3DIconBadge(
                        icon = Icons.Rounded.NoteAlt,
                        contentDescription = null,
                        size = 30.dp,
                        shape = RoundedCornerShape(9.dp),
                        topColor = Color(0xFF3E64B5),
                        bottomColor = Color(0xFF233E7D)
                    )
                },
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .testTag("drawer_notes")
            )

            NavigationDrawerItem(
                label = {
                    Extruded3DText(
                        text = "Holidays",
                        depthDp = 0.7.dp,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                selected = secondaryDestination == SecondaryDestination.FESTIVALS,
                onClick = { onOpenSecondary(SecondaryDestination.FESTIVALS) },
                icon = {
                    Glossy3DIconBadge(
                        icon = Icons.Rounded.Celebration,
                        contentDescription = null,
                        size = 30.dp,
                        shape = RoundedCornerShape(9.dp),
                        topColor = Color(0xFFE79D1B),
                        bottomColor = Color(0xFFB36D04)
                    )
                },
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .testTag("drawer_festivals")
            )

            NavigationDrawerItem(
                label = {
                    Extruded3DText(
                        text = "Change Theme",
                        depthDp = 0.7.dp,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                selected = secondaryDestination == SecondaryDestination.THEMES,
                onClick = { onOpenSecondary(SecondaryDestination.THEMES) },
                icon = {
                    Glossy3DIconBadge(
                        icon = Icons.Rounded.Palette,
                        contentDescription = null,
                        size = 30.dp,
                        shape = RoundedCornerShape(9.dp),
                        topColor = Color(0xFF7B4AC9),
                        bottomColor = Color(0xFF4F288C)
                    )
                },
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .testTag("drawer_themes")
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp, horizontal = 16.dp))

            Text(
                text = "Astrology & Others",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF90CAF9),
                modifier = Modifier.padding(start = 18.dp, top = 2.dp, bottom = 4.dp)
            )

            NavigationDrawerItem(
                label = {
                    Extruded3DText(
                        text = "Date Converter",
                        depthDp = 0.7.dp,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                selected = secondaryDestination == SecondaryDestination.CONVERTER,
                onClick = { onOpenSecondary(SecondaryDestination.CONVERTER) },
                icon = {
                    Glossy3DIconBadge(
                        icon = Icons.Rounded.SwapHoriz,
                        contentDescription = null,
                        size = 30.dp,
                        shape = RoundedCornerShape(9.dp),
                        topColor = Color(0xFF1F7A4D),
                        bottomColor = Color(0xFF0E492C)
                    )
                },
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .testTag("drawer_converter")
            )

            NavigationDrawerItem(
                label = {
                    Extruded3DText(
                        text = "Age Calculator",
                        depthDp = 0.7.dp,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                selected = secondaryDestination == SecondaryDestination.AGE_CALCULATOR,
                onClick = { onOpenSecondary(SecondaryDestination.AGE_CALCULATOR) },
                icon = {
                    Glossy3DIconBadge(
                        icon = Icons.Rounded.Cake,
                        contentDescription = null,
                        size = 30.dp,
                        shape = RoundedCornerShape(9.dp),
                        topColor = Color(0xFFD6543A),
                        bottomColor = Color(0xFF9C2E19)
                    )
                },
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .testTag("drawer_age")
            )

            NavigationDrawerItem(
                label = {
                    Extruded3DText(
                        text = "Auspicious Times",
                        depthDp = 0.7.dp,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                selected = secondaryDestination == SecondaryDestination.AUSPICIOUS_TIMES,
                onClick = { onOpenSecondary(SecondaryDestination.AUSPICIOUS_TIMES) },
                icon = {
                    Glossy3DIconBadge(
                        icon = Icons.Rounded.Schedule,
                        contentDescription = null,
                        size = 30.dp,
                        shape = RoundedCornerShape(9.dp),
                        topColor = Color(0xFFE79D1B),
                        bottomColor = Color(0xFFB36D04)
                    )
                },
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .testTag("drawer_auspicious")
            )

            NavigationDrawerItem(
                label = {
                    Extruded3DText(
                        text = "Thet Yoke",
                        depthDp = 0.7.dp,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                selected = secondaryDestination == SecondaryDestination.THET_YAUK,
                onClick = { onOpenSecondary(SecondaryDestination.THET_YAUK) },
                icon = {
                    Glossy3DIconBadge(
                        icon = Icons.Rounded.Stars,
                        contentDescription = null,
                        size = 30.dp,
                        shape = RoundedCornerShape(9.dp),
                        topColor = Color(0xFF4772C8),
                        bottomColor = Color(0xFF28478E)
                    )
                },
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .testTag("drawer_thet_yauk")
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp, horizontal = 16.dp))

            Text(
                text = "Other",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF90CAF9),
                modifier = Modifier.padding(start = 18.dp, top = 2.dp, bottom = 4.dp)
            )

            NavigationDrawerItem(
                label = {
                    Extruded3DText(
                        text = "Add Widget",
                        depthDp = 0.7.dp,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                selected = false,
                onClick = onAddWidget,
                icon = {
                    Glossy3DIconBadge(
                        icon = Icons.Rounded.Widgets,
                        contentDescription = null,
                        size = 30.dp,
                        shape = RoundedCornerShape(9.dp),
                        topColor = Color(0xFF2E7D32),
                        bottomColor = Color(0xFF1B5E20)
                    )
                },
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .testTag("drawer_widget")
            )

            NavigationDrawerItem(
                label = {
                    Extruded3DText(
                        text = "More Apps",
                        depthDp = 0.7.dp,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                selected = false,
                onClick = onMoreApps,
                icon = {
                    Glossy3DIconBadge(
                        icon = Icons.Rounded.Apps,
                        contentDescription = null,
                        size = 30.dp,
                        shape = RoundedCornerShape(9.dp),
                        topColor = Color(0xFF00838F),
                        bottomColor = Color(0xFF006064)
                    )
                },
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .testTag("drawer_more_apps")
            )

            NavigationDrawerItem(
                label = {
                    Extruded3DText(
                        text = "FAQ",
                        depthDp = 0.7.dp,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                selected = false,
                onClick = onFAQ,
                icon = {
                    Glossy3DIconBadge(
                        icon = Icons.Rounded.Help,
                        contentDescription = null,
                        size = 30.dp,
                        shape = RoundedCornerShape(9.dp),
                        topColor = Color(0xFFE65100),
                        bottomColor = Color(0xFFBF360C)
                    )
                },
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .testTag("drawer_faq")
            )

            NavigationDrawerItem(
                label = {
                    Extruded3DText(
                        text = "About",
                        depthDp = 0.7.dp,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                selected = secondaryDestination == SecondaryDestination.ABOUT,
                onClick = { onOpenSecondary(SecondaryDestination.ABOUT) },
                icon = {
                    Glossy3DIconBadge(
                        icon = Icons.Rounded.Info,
                        contentDescription = null,
                        size = 30.dp,
                        shape = RoundedCornerShape(9.dp),
                        topColor = Color(0xFF5C6C7D),
                        bottomColor = Color(0xFF35404D)
                    )
                },
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .testTag("drawer_about")
            )

            NavigationDrawerItem(
                label = {
                    Extruded3DText(
                        text = "Pa'O Calendar Update",
                        depthDp = 0.7.dp,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                selected = false,
                onClick = onCheckUpdate,
                icon = {
                    Glossy3DIconBadge(
                        icon = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        size = 30.dp,
                        shape = RoundedCornerShape(9.dp),
                        topColor = Color(0xFF1F7A4D),
                        bottomColor = Color(0xFF0E492C)
                    )
                },
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .testTag("drawer_update")
            )

            NavigationDrawerItem(
                label = {
                    Extruded3DText(
                        text = "Share App",
                        depthDp = 0.7.dp,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                selected = false,
                onClick = onShareApp,
                icon = {
                    Glossy3DIconBadge(
                        icon = Icons.Rounded.Share,
                        contentDescription = null,
                        size = 30.dp,
                        shape = RoundedCornerShape(9.dp),
                        topColor = Color(0xFF147D73),
                        bottomColor = Color(0xFF0A4D46)
                    )
                },
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
