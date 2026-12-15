package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import com.example.ui.components.ChooseLanguageModal
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.NoteAlt
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.calendar.PaOCalendarEngine
import com.example.model.CalendarDayCell
import com.example.model.CalendarNote
import com.example.model.DisplayLanguage
import com.example.model.HolidayCategory
import com.example.model.MoonPhase
import com.example.model.UserPreferences
import com.example.ui.components.DayDetailPanel
import com.example.ui.components.Extruded3DText
import com.example.ui.components.Glossy3DIconBadge
import com.example.ui.components.HolidaySearchDialog
import com.example.ui.components.MiniGem3D
import com.example.ui.components.MonthYearPickerDialog
import com.example.ui.components.PaoWovenDiamondStrip
import com.example.ui.components.Sculpted3DCard
import com.example.ui.components.UpcomingEventsQuickDialog
import com.example.ui.theme.FullMoonGold
import com.example.ui.theme.NewMoonIndigo
import com.example.ui.theme.SabbathTeal
import com.example.ui.theme.SundayCrimson
import com.example.util.AppShareUtils
import com.example.viewmodel.CalendarUiState
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun CalendarScreen(
    state: CalendarUiState,
    preferences: UserPreferences,
    notes: List<CalendarNote>,
    onOpenDrawer: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectMonthYear: (YearMonth) -> Unit,
    onJumpToToday: () -> Unit,
    onSelectLanguage: (DisplayLanguage) -> Unit,
    onAddNote: (LocalDate, String, String) -> Unit,
    onDeleteNote: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showMonthPicker by remember { mutableStateOf(false) }
    var showSearchDialog by remember { mutableStateOf(false) }
    var showUpcomingDialog by remember { mutableStateOf(false) }

    val selectedDateNotes = remember(notes, state.selectedDate) {
        val iso = state.selectedDate.toString()
        notes.filter { it.dateIso == iso }
    }

    if (showMonthPicker) {
        MonthYearPickerDialog(
            initialMonth = state.displayedMonth,
            language = preferences.language,
            numeralStyle = preferences.numeralStyle,
            onSelectMonth = onSelectMonthYear,
            onJumpToToday = onJumpToToday,
            onDismiss = { showMonthPicker = false }
        )
    }

    if (showSearchDialog) {
        HolidaySearchDialog(
            year = state.displayedMonth.year,
            preferences = preferences,
            onSelectDate = onSelectDate,
            onDismiss = { showSearchDialog = false }
        )
    }

    if (showUpcomingDialog) {
        UpcomingEventsQuickDialog(
            preferences = preferences,
            onJumpToDate = onSelectDate,
            onOpenSettings = onOpenNotificationSettings,
            onDismiss = { showUpcomingDialog = false }
        )
    }

    var showLanguageModal by remember { mutableStateOf(false) }

    if (showLanguageModal) {
        ChooseLanguageModal(
            currentLanguage = preferences.language,
            onSelectLanguage = onSelectLanguage,
            onDismiss = { showLanguageModal = false }
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        CalendarUtilityTopBar(
            state = state,
            preferences = preferences,
            onOpenDrawer = onOpenDrawer,
            onOpenNotifications = { showUpcomingDialog = true },
            onOpenSearch = { showSearchDialog = true },
            onOpenMonthPicker = { showMonthPicker = true }
        )

        QuickLanguageSwitcherBar3D(
            selectedLanguage = preferences.language,
            onSelectLanguage = onSelectLanguage,
            onOpenFullSelector = { showLanguageModal = true }
        )

        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val isWideScreen = maxWidth >= 720.dp

            if (isWideScreen) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1.25f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                    ) {
                        CalendarHeroHeader3D(
                            state = state,
                            preferences = preferences,
                            onPreviousMonth = onPreviousMonth,
                            onNextMonth = onNextMonth,
                            onOpenPicker = { showMonthPicker = true },
                            onJumpToToday = onJumpToToday
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        CalendarMonthGridCard3D(
                            state = state,
                            preferences = preferences,
                            onSelectDate = onSelectDate
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(0.95f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DayDetailPanel(
                            selectedDate = state.selectedDate,
                            lunarDate = state.selectedLunarDate,
                            preferences = preferences
                        )
                        SelectedDateNotesCard(
                            selectedDate = state.selectedDate,
                            notes = selectedDateNotes,
                            language = preferences.language,
                            onAddNote = onAddNote,
                            onDeleteNote = onDeleteNote
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    CalendarHeroHeader3D(
                        state = state,
                        preferences = preferences,
                        onPreviousMonth = onPreviousMonth,
                        onNextMonth = onNextMonth,
                        onOpenPicker = { showMonthPicker = true },
                        onJumpToToday = onJumpToToday
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    CalendarMonthGridCard3D(
                        state = state,
                        preferences = preferences,
                        onSelectDate = onSelectDate
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    DayDetailPanel(
                        selectedDate = state.selectedDate,
                        lunarDate = state.selectedLunarDate,
                        preferences = preferences
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    SelectedDateNotesCard(
                        selectedDate = state.selectedDate,
                        notes = selectedDateNotes,
                        language = preferences.language,
                        onAddNote = onAddNote,
                        onDeleteNote = onDeleteNote
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }
        }
    }
}

@Composable
private fun CalendarUtilityTopBar(
    state: CalendarUiState,
    preferences: UserPreferences,
    onOpenDrawer: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenMonthPicker: () -> Unit
) {
    val language = preferences.language
    val numerals = preferences.numeralStyle
    val lunar = state.selectedLunarDate
    val monthStr = PaOCalendarEngine.getMonthName(
        lunar.monthIndex,
        lunar.monthType,
        lunar.yearType,
        language
    )
    val phaseStr = PaOCalendarEngine.getMoonPhaseShort(lunar.moonPhase, language)
    val dayStr = PaOCalendarEngine.formatDigits(lunar.fortnightDay, numerals)

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.94f),
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Glossy3DIconBadge(
                icon = Icons.Rounded.Menu,
                contentDescription = "Open menu",
                size = 38.dp,
                topColor = Color(0xFF1F7A4D),
                bottomColor = Color(0xFF0E492C),
                lipColor = Color(0xFF072B1A),
                onClick = onOpenDrawer,
                testTagName = "open_drawer_button"
            )

            Column(modifier = Modifier.weight(1f).padding(horizontal = 4.dp)) {
                Extruded3DText(
                    text = "$monthStr $phaseStr $dayStr",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    depthDp = 1.1.dp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = PaOCalendarEngine.getWeekdayName(lunar.weekday, language),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }

            Glossy3DIconBadge(
                icon = Icons.Rounded.Notifications,
                contentDescription = "Upcoming Sabbath & Holidays",
                size = 36.dp,
                topColor = Color(0xFFE79D1B),
                bottomColor = Color(0xFFB36D04),
                lipColor = Color(0xFF6B3F00),
                onClick = onOpenNotifications,
                testTagName = "top_notifications_button"
            )
            Glossy3DIconBadge(
                icon = Icons.Rounded.Search,
                contentDescription = "Search holidays",
                size = 36.dp,
                topColor = Color(0xFF3E64B5),
                bottomColor = Color(0xFF233E7D),
                lipColor = Color(0xFF12234D),
                onClick = onOpenSearch,
                testTagName = "top_search_button"
            )
            Glossy3DIconBadge(
                icon = Icons.Rounded.CalendarMonth,
                contentDescription = stringResource(R.string.cd_select_month_year),
                size = 36.dp,
                topColor = Color(0xFFD6543A),
                bottomColor = Color(0xFF9E2F1A),
                lipColor = Color(0xFF5D190C),
                onClick = onOpenMonthPicker,
                testTagName = "top_month_picker_button"
            )
        }
    }
}

@Composable
private fun QuickLanguageSwitcherBar3D(
    selectedLanguage: DisplayLanguage,
    onSelectLanguage: (DisplayLanguage) -> Unit,
    onOpenFullSelector: () -> Unit
) {
    val quickLanguages = remember {
        listOf(
            DisplayLanguage.MYANMAR_BILINGUAL to "မြန်မာ",
            DisplayLanguage.PAO_ONLY to "ပအိုဝ်ႏ",
            DisplayLanguage.MON to "မွန်",
            DisplayLanguage.SHAN to "ရှမ်း",
            DisplayLanguage.KAREN to "ကရင်",
            DisplayLanguage.THAI to "ไทย",
            DisplayLanguage.ENGLISH to "English"
        )
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        quickLanguages.forEach { (lang, label) ->
            val isSelected = selectedLanguage == lang ||
                (selectedLanguage == DisplayLanguage.PAO_BILINGUAL && lang == DisplayLanguage.PAO_ONLY)
            val pillShape = RoundedCornerShape(50)
            val lipColor = if (isSelected) Color(0xFF7D2111) else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            val faceColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh
            val textColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface

            Box(
                modifier = Modifier
                    .shadow(if (isSelected) 5.dp else 2.dp, pillShape)
                    .clip(pillShape)
                    .background(lipColor)
                    .padding(bottom = if (isSelected) 2.5.dp else 1.5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(pillShape)
                        .background(faceColor)
                        .border(
                            width = 0.8.dp,
                            color = Color.White.copy(alpha = if (isSelected) 0.35f else 0.45f),
                            shape = pillShape
                        )
                        .clickable { onSelectLanguage(lang) }
                        .padding(vertical = 7.dp, horizontal = 12.dp)
                        .testTag("quick_lang_${lang.name}"),
                    contentAlignment = Alignment.Center
                ) {
                    Extruded3DText(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                        color = textColor,
                        extrudeColor = if (isSelected) Color(0xFF4D1308) else Color.Black.copy(alpha = 0.14f),
                        depthDp = if (isSelected) 1.dp else 0.6.dp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // More languages globe icon button
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shadowElevation = 2.dp,
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .clickable { onOpenFullSelector() }
                .testTag("quick_lang_more_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Public,
                    contentDescription = "All Languages",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun CalendarHeroHeader3D(
    state: CalendarUiState,
    preferences: UserPreferences,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onOpenPicker: () -> Unit,
    onJumpToToday: () -> Unit
) {
    val context = LocalContext.current
    var showShareDialog by remember { mutableStateOf(false) }
    val language = preferences.language

    if (showShareDialog) {
        AlertDialog(
            onDismissRequest = { showShareDialog = false },
            title = {
                Text(
                    text = when (language) {
                        DisplayLanguage.PAO_ONLY -> "မျှဝေနယ်ꩻ လွိုက်ရွေꩻ"
                        DisplayLanguage.MYANMAR_BILINGUAL -> "မျှဝေမည့်နည်းလမ်း ရွေးချယ်ပါ"
                        DisplayLanguage.THAI -> "เลือกวิธีแชร์แอป"
                        DisplayLanguage.MON, DisplayLanguage.SHAN, DisplayLanguage.KAREN -> "မျှဝေရန်"
                        else -> "Share Pa'O Calendar"
                    }
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            showShareDialog = false
                            AppShareUtils.shareToFacebook(context, language)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF1877F2),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("dialog_share_facebook_button")
                    ) {
                        Icon(imageVector = Icons.Rounded.Public, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when (language) {
                                DisplayLanguage.MYANMAR_BILINGUAL -> "ဖေ့ဘုတ်ပေါ် မျှဝေမည် (Facebook)"
                                DisplayLanguage.PAO_ONLY -> "မျှဝေဖေႏ ဖေ့ဘုတ်လောင်း (Facebook)"
                                DisplayLanguage.THAI -> "แชร์ไปยัง Facebook"
                                DisplayLanguage.MON, DisplayLanguage.SHAN, DisplayLanguage.KAREN -> "Facebook သို့ မျှဝေမည်"
                                else -> "Share on Facebook"
                            }
                        )
                    }
                    FilledTonalButton(
                        onClick = {
                            showShareDialog = false
                            AppShareUtils.shareDownloadLink(context, language)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("dialog_share_link_button")
                    ) {
                        Icon(imageVector = Icons.Rounded.Link, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when (language) {
                                DisplayLanguage.MYANMAR_BILINGUAL -> "အခြား App သို့ ပို့မည် (Messenger / Chat)"
                                DisplayLanguage.PAO_ONLY -> "ပို့ဖေႏ ဒေါင်းလုဒ်လင့်ခ် (Messenger / Chat)"
                                DisplayLanguage.THAI -> "แชร์ลิงก์ให้เพื่อน (Messenger / Line)"
                                DisplayLanguage.MON, DisplayLanguage.SHAN, DisplayLanguage.KAREN -> "လင့်ခ် ပို့မည် (Messenger / Chat)"
                                else -> "Share Download Link (All Apps)"
                            }
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            showShareDialog = false
                            AppShareUtils.copyDownloadLink(context, language)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("dialog_copy_link_button")
                    ) {
                        Icon(imageVector = Icons.Rounded.ContentCopy, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when (language) {
                                DisplayLanguage.MYANMAR_BILINGUAL -> "လင့်ခ်ကူးယူမည် (Copy Link)"
                                DisplayLanguage.PAO_ONLY -> "ကူꩻယူႏလင့်ခ် (Copy Link)"
                                DisplayLanguage.THAI -> "คัดลอกลิงก์ดาวน์โหลด"
                                DisplayLanguage.MON, DisplayLanguage.SHAN, DisplayLanguage.KAREN -> "လင့်ခ် ကူးယူမည်"
                                else -> "Copy Download Link"
                            }
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            showShareDialog = false
                            AppShareUtils.shareApkFile(context)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("dialog_share_apk_button")
                    ) {
                        Icon(imageVector = Icons.Rounded.FileUpload, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when (language) {
                                DisplayLanguage.MYANMAR_BILINGUAL -> "APK ဖိုင်တိုက်ရိုက် ပို့မည် (Telegram / Bluetooth)"
                                DisplayLanguage.PAO_ONLY -> "ပို့ဖေႏ APK ဖိုင် (Telegram / Bluetooth)"
                                DisplayLanguage.THAI -> "ส่งไฟล์ APK โดยตรง (Telegram / Bluetooth)"
                                DisplayLanguage.MON, DisplayLanguage.SHAN, DisplayLanguage.KAREN -> "APK ဖိုင် ပို့မည်"
                                else -> "Share APK File (Telegram / Bluetooth)"
                            }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showShareDialog = false }) {
                    Text(
                        when (language) {
                            DisplayLanguage.MYANMAR_BILINGUAL -> "ပိတ်မည်"
                            DisplayLanguage.PAO_ONLY -> "ပေ့ꩻ"
                            DisplayLanguage.THAI -> "ปิด"
                            DisplayLanguage.MON, DisplayLanguage.SHAN, DisplayLanguage.KAREN -> "ပိတ်မည်"
                            else -> "Close"
                        }
                    )
                }
            }
        )
    }
    val numerals = preferences.numeralStyle
    val firstDayCell = state.monthGrid.firstOrNull { it.isCurrentMonth }?.lunarDate
    val lastDayCell = state.monthGrid.lastOrNull { it.isCurrentMonth }?.lunarDate

    val lunarMonthSpan = remember(firstDayCell, lastDayCell, language) {
        if (firstDayCell == null || lastDayCell == null) ""
        else {
            val m1 = PaOCalendarEngine.getMonthName(
                firstDayCell.monthIndex,
                firstDayCell.monthType,
                firstDayCell.yearType,
                language
            )
            val m2 = PaOCalendarEngine.getMonthName(
                lastDayCell.monthIndex,
                lastDayCell.monthType,
                lastDayCell.yearType,
                language
            )
            if (m1 == m2) m1 else "$m1 – $m2"
        }
    }

    Sculpted3DCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = Color(0xFF0A2416),
        lipColor = Color(0xFF04140B),
        depth = 6.dp,
        elevation = 14.dp
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_pao_flag_banner),
                contentDescription = "Pa'O National Flag",
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF080D1B).copy(alpha = 0.72f),
                                Color(0xFF0C1524).copy(alpha = 0.42f),
                                Color(0xFF0A1D12).copy(alpha = 0.25f)
                            )
                        )
                    )
            )

            Column {
                Column(modifier = Modifier.padding(start = 16.dp, end = 12.dp, top = 14.dp, bottom = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Extruded3DText(
                                text = when (language) {
                                    DisplayLanguage.MYANMAR_BILINGUAL -> "မြန်မာပြက္ခဒိန်"
                                    DisplayLanguage.THAI -> "ปฏิทินปะโอ • พม่า"
                                    DisplayLanguage.ENGLISH -> "Pa'O Calendar"
                                    DisplayLanguage.MON -> "ပြက္ခဒိန်မန်"
                                    DisplayLanguage.SHAN -> "ပၵ်းယဵမ်ႈဝၼ်းတႆး"
                                    DisplayLanguage.KAREN -> "ကညီပျက္ခဒါ"
                                    else -> "ပအိုဝ်ႏပြက္ခဒိန်"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFFFFD86B),
                                extrudeColor = Color(0xFF3E2200),
                                depthDp = 1.2.dp,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(onClick = onOpenPicker)
                                    .padding(vertical = 2.dp, horizontal = 2.dp)
                                    .testTag("month_year_picker_button"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Extruded3DText(
                                    text = PaOCalendarEngine.formatGregorianMonthTitle(
                                        state.displayedMonth,
                                        language,
                                        numerals
                                    ),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color(0xFFFFFAF0),
                                    extrudeColor = Color(0xFF0A1410),
                                    depthDp = 1.8.dp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Rounded.ExpandMore,
                                    contentDescription = stringResource(R.string.cd_select_month_year),
                                    tint = Color(0xFFFFE5B4)
                                )
                            }
                            if (lunarMonthSpan.isNotEmpty()) {
                                val myYear = PaOCalendarEngine.formatDigits(state.selectedLunarDate.myanmarYear, numerals)
                                Extruded3DText(
                                    text = when (language) {
                                        DisplayLanguage.MYANMAR_BILINGUAL -> "$lunarMonthSpan • $myYear ခုနှစ်"
                                        DisplayLanguage.THAI -> "$lunarMonthSpan • จ.ศ. ${state.selectedLunarDate.myanmarYear}"
                                        DisplayLanguage.ENGLISH -> "$lunarMonthSpan • ME ${state.selectedLunarDate.myanmarYear}"
                                        DisplayLanguage.MON -> "$lunarMonthSpan • $myYear သၞာံ"
                                        DisplayLanguage.SHAN -> "$lunarMonthSpan • ပီ $myYear"
                                        DisplayLanguage.KAREN -> "$lunarMonthSpan • $myYear နံၣ်"
                                        else -> "$lunarMonthSpan • နေင်ႏ $myYear ဗာႏ"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFFBE9D2),
                                    extrudeColor = Color(0xFF09140E),
                                    depthDp = 1.1.dp
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Glossy3DIconBadge(
                                icon = Icons.Rounded.Share,
                                contentDescription = stringResource(R.string.cd_share_app),
                                size = 40.dp,
                                shape = CircleShape,
                                topColor = Color(0xFF288E5B),
                                bottomColor = Color(0xFF145635),
                                lipColor = Color(0xFF072818),
                                onClick = { showShareDialog = true },
                                testTagName = "share_app_button"
                            )

                            FilledTonalButton(
                                onClick = onJumpToToday,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .shadow(8.dp, RoundedCornerShape(50))
                                    .testTag("today_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarToday,
                                    contentDescription = stringResource(R.string.cd_jump_today),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Extruded3DText(
                                    text = when (language) {
                                        DisplayLanguage.PAO_ONLY -> "ဟန်ႏနီꩻ"
                                        DisplayLanguage.MYANMAR_BILINGUAL -> "ယနေ့"
                                        DisplayLanguage.THAI -> "วันนี้"
                                        DisplayLanguage.MON -> "တ္ၚဲဏအ်"
                                        DisplayLanguage.SHAN -> "မိူဝ်ႈၼႆႉ"
                                        DisplayLanguage.KAREN -> "မုၢ်မဆါတနံၤ"
                                        else -> "Today"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    depthDp = 0.9.dp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val sasana = PaOCalendarEngine.formatDigits(state.selectedLunarDate.sasanaYear, numerals)
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.16f),
                            shadowElevation = 3.dp
                        ) {
                            Extruded3DText(
                                text = when (language) {
                                    DisplayLanguage.MYANMAR_BILINGUAL -> "သာသနာနှစ် $sasana"
                                    DisplayLanguage.THAI -> "พ.ศ. ${state.selectedLunarDate.sasanaYear}"
                                    DisplayLanguage.ENGLISH -> "BE ${state.selectedLunarDate.sasanaYear}"
                                    DisplayLanguage.MON -> "သာသနာ $sasana"
                                    DisplayLanguage.SHAN -> "သႃႇသၼႃႇ $sasana"
                                    DisplayLanguage.KAREN -> "သာသနာ $sasana"
                                    else -> "သာသနာႏနေင်ႏ $sasana"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFFFF1D0),
                                extrudeColor = Color(0xFF0A140F),
                                depthDp = 1.dp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Glossy3DIconBadge(
                                icon = Icons.Rounded.ChevronLeft,
                                contentDescription = stringResource(R.string.cd_previous_month),
                                size = 38.dp,
                                shape = CircleShape,
                                topColor = Color(0xFFD6543A),
                                bottomColor = Color(0xFF9E2F1A),
                                lipColor = Color(0xFF561509),
                                onClick = onPreviousMonth,
                                testTagName = "previous_month_button"
                            )
                            Glossy3DIconBadge(
                                icon = Icons.Rounded.ChevronRight,
                                contentDescription = stringResource(R.string.cd_next_month),
                                size = 38.dp,
                                shape = CircleShape,
                                topColor = Color(0xFFD6543A),
                                bottomColor = Color(0xFF9E2F1A),
                                lipColor = Color(0xFF561509),
                                onClick = onNextMonth,
                                testTagName = "next_month_button"
                            )
                        }
                    }
                }

                PaoWovenDiamondStrip(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp),
                    primaryColor = Color(0xFFF07A62),
                    accentColor = Color(0xFFF3C355)
                )
            }
        }
    }
}

@Composable
private fun CalendarMonthGridCard3D(
    state: CalendarUiState,
    preferences: UserPreferences,
    onSelectDate: (LocalDate) -> Unit
) {
    val language = preferences.language

    Sculpted3DCard(
        modifier = Modifier.fillMaxWidth(),
        depth = 6.dp,
        elevation = 12.dp
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                for (dayIdx in 0..6) {
                    val isSunday = dayIdx == 0
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Extruded3DText(
                            text = PaOCalendarEngine.getWeekdayShort(dayIdx, language),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isSunday) SundayCrimson else MaterialTheme.colorScheme.onSurfaceVariant,
                            depthDp = 0.9.dp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 3D Page Turn Transition when switching months
            AnimatedContent(
                targetState = state.displayedMonth to state.monthGrid,
                transitionSpec = {
                    val forward = targetState.first.isAfter(initialState.first)
                    val enter = slideInHorizontally(tween(240)) { if (forward) it / 4 else -it / 4 } +
                        fadeIn(tween(240))
                    val exit = slideOutHorizontally(tween(220)) { if (forward) -it / 4 else it / 4 } +
                        fadeOut(tween(180))
                    enter togetherWith exit
                },
                label = "calendar_3d_month_flip"
            ) { (_, grid) ->
                val weeks = grid.chunked(7)
                Column {
                    weeks.forEach { week ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            week.forEach { cell ->
                                CalendarDayTile3D(
                                    cell = cell,
                                    isSelected = cell.date == state.selectedDate,
                                    preferences = preferences,
                                    onClick = { onSelectDate(cell.date) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(5.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendDot3D(
                    color = FullMoonGold,
                    label = when (language) {
                        DisplayLanguage.MYANMAR_BILINGUAL -> "လပြည့်"
                        DisplayLanguage.THAI -> "วันเพ็ญ"
                        DisplayLanguage.ENGLISH -> "Full"
                        DisplayLanguage.MON -> "ပေင်"
                        DisplayLanguage.SHAN -> "မူၼ်း"
                        DisplayLanguage.KAREN -> "ပှဲၤ"
                        else -> "လာဗွေ"
                    }
                )
                LegendDot3D(
                    color = NewMoonIndigo,
                    label = when (language) {
                        DisplayLanguage.MYANMAR_BILINGUAL -> "လကွယ်"
                        DisplayLanguage.THAI -> "วันดับ"
                        DisplayLanguage.ENGLISH -> "New"
                        DisplayLanguage.MON -> "အိုတ်"
                        DisplayLanguage.SHAN -> "လပ်း"
                        DisplayLanguage.KAREN -> "တုၤ"
                        else -> "လာမား"
                    }
                )
                LegendDot3D(
                    color = SabbathTeal,
                    label = when (language) {
                        DisplayLanguage.MYANMAR_BILINGUAL -> "ဥပုသ်"
                        DisplayLanguage.THAI -> "วันพระ"
                        DisplayLanguage.ENGLISH -> "Sabbath"
                        DisplayLanguage.MON -> "သဳလ်"
                        DisplayLanguage.SHAN -> "သိၼ်"
                        DisplayLanguage.KAREN -> "ဘူၣ်"
                        else -> "ဥပုသ်"
                    }
                )
                LegendDot3D(
                    color = MaterialTheme.colorScheme.primary,
                    label = when (language) {
                        DisplayLanguage.MYANMAR_BILINGUAL -> "နေ့ထူး"
                        DisplayLanguage.PAO_ONLY -> "မွူးနီꩻထူꩻ"
                        DisplayLanguage.THAI -> "วันสำคัญ"
                        DisplayLanguage.MON -> "တ္ၚဲထၟိက်"
                        DisplayLanguage.SHAN -> "ဝၼ်းၶိုၵ်ႉ"
                        DisplayLanguage.KAREN -> "မုၢ်နံၤလီၤဆီ"
                        else -> "Holiday"
                    }
                )
            }
        }
    }
}

@Composable
private fun CalendarDayTile3D(
    cell: CalendarDayCell,
    isSelected: Boolean,
    preferences: UserPreferences,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lunar = cell.lunarDate
    val isSunday = lunar.weekday == 1
    val hasPaoHoliday = lunar.holidays.any { it.category == HolidayCategory.PAO_CULTURAL }
    val hasAnyHoliday = lunar.holidays.isNotEmpty()
    val alpha = if (cell.isCurrentMonth) 1f else 0.35f

    val popScale by animateFloatAsState(
        targetValue = if (isSelected) 1.06f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "tile_scale"
    )
    val tileElevation by animateDpAsState(
        targetValue = when {
            isSelected -> 8.dp
            cell.isCurrentMonth -> 2.dp
            else -> 0.dp
        },
        label = "tile_elev"
    )

    val faceColor = when {
        isSelected -> MaterialTheme.colorScheme.primary
        cell.isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
        lunar.moonPhase == MoonPhase.FULL_MOON && cell.isCurrentMonth -> FullMoonGold.copy(alpha = 0.22f)
        hasPaoHoliday && cell.isCurrentMonth -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        cell.isCurrentMonth -> MaterialTheme.colorScheme.surface
        else -> Color.Transparent
    }

    val lipColor = when {
        isSelected -> Color(0xFF7D2111)
        cell.isToday -> MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
        cell.isCurrentMonth -> MaterialTheme.colorScheme.outline.copy(alpha = 0.38f)
        else -> Color.Transparent
    }

    val primaryTextColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary
        isSunday || hasAnyHoliday -> SundayCrimson.copy(alpha = alpha)
        else -> MaterialTheme.colorScheme.onSurface.copy(alpha = alpha)
    }

    val secondaryTextColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.92f)
        lunar.moonPhase == MoonPhase.FULL_MOON -> MaterialTheme.colorScheme.secondary.copy(alpha = alpha)
        lunar.isSabbath -> SabbathTeal.copy(alpha = alpha)
        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha)
    }

    val lunarLabel = when (lunar.moonPhase) {
        MoonPhase.FULL_MOON -> PaOCalendarEngine.getMoonPhaseShort(MoonPhase.FULL_MOON, preferences.language)
        MoonPhase.NEW_MOON -> PaOCalendarEngine.getMoonPhaseShort(MoonPhase.NEW_MOON, preferences.language)
        else -> {
            val phaseShort = PaOCalendarEngine.getMoonPhaseShort(lunar.moonPhase, preferences.language)
            val d = PaOCalendarEngine.formatDigits(lunar.fortnightDay, preferences.numeralStyle)
            if (lunar.fortnightDay == 1 && lunar.moonPhase == MoonPhase.WAXING) {
                PaOCalendarEngine.getMonthName(
                    lunar.monthIndex,
                    lunar.monthType,
                    lunar.yearType,
                    preferences.language
                )
            } else {
                "$phaseShort$d"
            }
        }
    }

    val shape = RoundedCornerShape(13.dp)
    val lipDepth = if (isSelected) 3.5.dp else if (cell.isCurrentMonth) 2.dp else 0.dp

    Box(
        modifier = modifier
            .zIndex(if (isSelected) 2f else 0f)
            .graphicsLayer {
                scaleX = popScale
                scaleY = popScale
            }
            .shadow(tileElevation, shape)
            .clip(shape)
            .background(lipColor)
            .padding(bottom = lipDepth)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .height(62.dp)
                .clip(shape)
                .background(faceColor)
                .then(
                    if (cell.isCurrentMonth) {
                        Modifier.border(
                            width = if (cell.isToday && !isSelected) 1.5.dp else 0.8.dp,
                            color = if (cell.isToday && !isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                Color.White.copy(alpha = 0.4f)
                            },
                            shape = shape
                        )
                    } else {
                        Modifier
                    }
                )
                .clickable(onClick = onClick)
                .padding(horizontal = 1.dp, vertical = 4.dp)
                .testTag("day_cell_${cell.date}"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Extruded3DText(
                text = PaOCalendarEngine.formatDigits(cell.date.dayOfMonth, preferences.numeralStyle),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (cell.isToday || isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                color = primaryTextColor,
                extrudeColor = if (isSelected) Color(0xFF5A160B) else Color.Black.copy(alpha = 0.16f * alpha),
                depthDp = if (isSelected) 1.5.dp else 1.1.dp
            )

            Text(
                text = lunarLabel,
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                lineHeight = 13.sp,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip,
                color = secondaryTextColor,
                textAlign = TextAlign.Center
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.height(7.dp)
            ) {
                if (lunar.moonPhase == MoonPhase.FULL_MOON) {
                    MiniGem3D(
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else FullMoonGold,
                        size = 6.dp
                    )
                } else if (lunar.moonPhase == MoonPhase.NEW_MOON) {
                    MiniGem3D(
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else NewMoonIndigo,
                        size = 6.dp
                    )
                } else if (lunar.isSabbath) {
                    MiniGem3D(
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else SabbathTeal,
                        size = 6.dp
                    )
                }
                if (hasAnyHoliday) {
                    MiniGem3D(
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                        size = 6.dp
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendDot3D(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        MiniGem3D(color = color, size = 10.dp)
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun SelectedDateNotesCard(
    selectedDate: LocalDate,
    notes: List<CalendarNote>,
    language: DisplayLanguage,
    onAddNote: (LocalDate, String, String) -> Unit,
    onDeleteNote: (String) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var noteTitle by remember { mutableStateOf("") }
    var noteBody by remember { mutableStateOf("") }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = {
                Text(
                    when (language) {
                        DisplayLanguage.MYANMAR_BILINGUAL -> "မှတ်စုထည့်ရန် ($selectedDate)"
                        DisplayLanguage.PAO_ONLY -> "သော့ꩻမှတ်စု ($selectedDate)"
                        DisplayLanguage.THAI -> "เพิ่มบันทึก ($selectedDate)"
                        DisplayLanguage.MON, DisplayLanguage.SHAN, DisplayLanguage.KAREN -> "မှတ်စု ($selectedDate)"
                        else -> "Add Note ($selectedDate)"
                    }
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = noteTitle,
                        onValueChange = { noteTitle = it },
                        label = {
                            Text(
                                when (language) {
                                    DisplayLanguage.MYANMAR_BILINGUAL -> "ခေါင်းစဉ်"
                                    DisplayLanguage.PAO_ONLY -> "ခေါင်ꩻစဲဉ်ႏ"
                                    DisplayLanguage.THAI -> "หัวข้อ"
                                    DisplayLanguage.MON, DisplayLanguage.SHAN, DisplayLanguage.KAREN -> "ခေါင်းစဉ်"
                                    else -> "Title"
                                }
                            )
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = noteBody,
                        onValueChange = { noteBody = it },
                        label = {
                            Text(
                                when (language) {
                                    DisplayLanguage.MYANMAR_BILINGUAL -> "အကြောင်းအရာ"
                                    DisplayLanguage.PAO_ONLY -> "အကျောင်ꩻခရာႏ"
                                    DisplayLanguage.THAI -> "รายละเอียด"
                                    DisplayLanguage.MON, DisplayLanguage.SHAN, DisplayLanguage.KAREN -> "အကြောင်းအရာ"
                                    else -> "Details"
                                }
                            )
                        },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onAddNote(selectedDate, noteTitle, noteBody)
                    noteTitle = ""
                    noteBody = ""
                    showAddDialog = false
                }) {
                    Text(
                        when (language) {
                            DisplayLanguage.MYANMAR_BILINGUAL -> "သိမ်းမည်"
                            DisplayLanguage.PAO_ONLY -> "သိမ်ꩻ"
                            DisplayLanguage.THAI -> "บันทึก"
                            DisplayLanguage.MON, DisplayLanguage.SHAN, DisplayLanguage.KAREN -> "သိမ်းဆည်းမည်"
                            else -> "Save"
                        }
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text(
                        when (language) {
                            DisplayLanguage.MYANMAR_BILINGUAL -> "မလုပ်တော့ပါ"
                            DisplayLanguage.THAI -> "ยกเลิก"
                            else -> "Cancel"
                        }
                    )
                }
            }
        )
    }

    Sculpted3DCard(
        modifier = Modifier.fillMaxWidth(),
        depth = 4.dp,
        elevation = 8.dp
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Glossy3DIconBadge(
                        icon = Icons.Rounded.NoteAlt,
                        contentDescription = null,
                        size = 30.dp,
                        shape = RoundedCornerShape(9.dp),
                        topColor = Color(0xFF4772C8),
                        bottomColor = Color(0xFF28478E),
                        lipColor = Color(0xFF162958)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Extruded3DText(
                        text = when (language) {
                            DisplayLanguage.MYANMAR_BILINGUAL -> "ကိုယ်ပိုင်မှတ်စုများ"
                            DisplayLanguage.PAO_ONLY -> "နမ်းတုဲင်မှတ်စု"
                            DisplayLanguage.THAI -> "บันทึกส่วนตัว"
                            DisplayLanguage.ENGLISH -> "Personal Notes"
                            DisplayLanguage.MON, DisplayLanguage.SHAN, DisplayLanguage.KAREN -> "ကိုယ်ပိုင်မှတ်စုများ"
                            else -> "နမ်းတုဲင်မှတ်စု (Notes)"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        depthDp = 0.9.dp
                    )
                }
                OutlinedButton(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.testTag("inline_add_note_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        when (language) {
                            DisplayLanguage.MYANMAR_BILINGUAL -> "ထည့်မည်"
                            DisplayLanguage.PAO_ONLY -> "သော့ꩻ"
                            DisplayLanguage.THAI -> "เพิ่ม"
                            DisplayLanguage.MON, DisplayLanguage.SHAN, DisplayLanguage.KAREN -> "ထည့်မည်"
                            else -> "Add Note"
                        }
                    )
                }
            }

            if (notes.isEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = when (language) {
                        DisplayLanguage.MYANMAR_BILINGUAL -> "ဤနေ့အတွက် မှတ်စုမရှိသေးပါ။"
                        DisplayLanguage.PAO_ONLY -> "မွူးနီꩻယိုတာႏ မှတ်စုအဲဉ်ထဝ်းဒွိုန်း။"
                        DisplayLanguage.THAI -> "ยังไม่มีบันทึกสำหรับวันนี้"
                        DisplayLanguage.MON, DisplayLanguage.SHAN, DisplayLanguage.KAREN -> "မှတ်စုမရှိသေးပါ။"
                        else -> "No notes saved for this date."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Spacer(modifier = Modifier.height(8.dp))
                notes.forEach { note ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = note.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (note.content.isNotBlank()) {
                                Text(
                                    text = note.content,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(onClick = { onDeleteNote(note.id) }) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = "Delete note",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
