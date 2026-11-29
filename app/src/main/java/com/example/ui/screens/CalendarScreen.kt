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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.calendar.PaOCalendarEngine
import com.example.model.CalendarDayCell
import com.example.model.DisplayLanguage
import com.example.model.HolidayCategory
import com.example.model.MoonPhase
import com.example.model.UserPreferences
import com.example.ui.components.DayDetailPanel
import com.example.ui.components.MonthYearPickerDialog
import com.example.ui.components.PaoWovenDiamondStrip
import com.example.ui.components.Sculpted3DCard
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
    onSelectDate: (LocalDate) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectMonthYear: (YearMonth) -> Unit,
    onJumpToToday: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showMonthPicker by remember { mutableStateOf(false) }

    if (showMonthPicker) {
        MonthYearPickerDialog(
            initialMonth = state.displayedMonth,
            language = preferences.language,
            numeralStyle = preferences.numeralStyle,
            onSelectMonth = onSelectMonthYear,
            onDismiss = { showMonthPicker = false }
        )
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 720.dp

        if (isWideScreen) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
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
                        .verticalScroll(rememberScrollState())
                ) {
                    DayDetailPanel(
                        selectedDate = state.selectedDate,
                        lunarDate = state.selectedLunarDate,
                        preferences = preferences
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 10.dp)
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
                Spacer(modifier = Modifier.height(14.dp))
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
                        DisplayLanguage.PAO_BILINGUAL -> "Share Pa'O Calendar"
                    }
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            showShareDialog = false
                            AppShareUtils.shareDownloadLink(context)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("dialog_share_link_button")
                    ) {
                        Icon(imageVector = Icons.Rounded.Link, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (language == DisplayLanguage.MYANMAR_BILINGUAL) {
                                "ဒေါင်းလုဒ်လင့်ခ် ပို့မည် (Messenger / Chat)"
                            } else {
                                "Share Download Link (Messenger)"
                            }
                        )
                    }
                    FilledTonalButton(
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
                            text = if (language == DisplayLanguage.MYANMAR_BILINGUAL) {
                                "APK ဖိုင်တိုက်ရိုက် ပို့မည် (Telegram / Bluetooth)"
                            } else {
                                "Share APK File (Telegram / Bluetooth)"
                            }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showShareDialog = false }) {
                    Text(if (language == DisplayLanguage.MYANMAR_BILINGUAL) "ပိတ်မည်" else "Close")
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
                            Text(
                                text = if (language == DisplayLanguage.MYANMAR_BILINGUAL) {
                                    "မြန်မာပြက္ခဒိန်"
                                } else {
                                    "ပအိုဝ်ႏပြက္ခဒိန်"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFFF6C85F),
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
                                Text(
                                    text = PaOCalendarEngine.formatGregorianMonthTitle(
                                        state.displayedMonth,
                                        language,
                                        numerals
                                    ),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color(0xFFFFFAF0)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Rounded.ExpandMore,
                                    contentDescription = stringResource(R.string.cd_select_month_year),
                                    tint = Color(0xFFE7DCCB)
                                )
                            }
                            if (lunarMonthSpan.isNotEmpty()) {
                                val myYear = PaOCalendarEngine.formatDigits(state.selectedLunarDate.myanmarYear, numerals)
                                Text(
                                    text = if (language == DisplayLanguage.MYANMAR_BILINGUAL) {
                                        "$lunarMonthSpan • $myYear ခုနှစ်"
                                    } else {
                                        "$lunarMonthSpan • နေင်ႏ $myYear ဗာႏ"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFEBDCCB)
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.16f),
                                shadowElevation = 4.dp
                            ) {
                                IconButton(
                                    onClick = { showShareDialog = true },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("share_app_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Share,
                                        contentDescription = stringResource(R.string.cd_share_app),
                                        tint = Color(0xFFFFFAF0),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            FilledTonalButton(
                                onClick = onJumpToToday,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .shadow(6.dp, RoundedCornerShape(50))
                                    .testTag("today_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarToday,
                                    contentDescription = stringResource(R.string.cd_jump_today),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (language == DisplayLanguage.PAO_ONLY) "ဟန်ႏနီꩻ" else "Today",
                                    style = MaterialTheme.typography.labelMedium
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
                            color = Color.White.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = if (language == DisplayLanguage.MYANMAR_BILINGUAL) {
                                    "သာသနာနှစ် $sasana"
                                } else {
                                    "သာသနာႏနေင်ႏ $sasana"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFFFF1D0),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.16f),
                                shadowElevation = 4.dp
                            ) {
                                IconButton(
                                    onClick = onPreviousMonth,
                                    modifier = Modifier.testTag("previous_month_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronLeft,
                                        contentDescription = stringResource(R.string.cd_previous_month),
                                        tint = Color.White
                                    )
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.16f),
                                shadowElevation = 4.dp
                            ) {
                                IconButton(
                                    onClick = onNextMonth,
                                    modifier = Modifier.testTag("next_month_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = stringResource(R.string.cd_next_month),
                                        tint = Color.White
                                    )
                                }
                            }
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
                    Text(
                        text = PaOCalendarEngine.getWeekdayShort(dayIdx, language),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isSunday) SundayCrimson else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 4.dp)
                    )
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
                    label = if (language == DisplayLanguage.MYANMAR_BILINGUAL) "လပြည့်" else "လာဗွေ"
                )
                LegendDot3D(
                    color = NewMoonIndigo,
                    label = if (language == DisplayLanguage.MYANMAR_BILINGUAL) "လကွယ်" else "လာမား"
                )
                LegendDot3D(
                    color = SabbathTeal,
                    label = if (language == DisplayLanguage.MYANMAR_BILINGUAL) "ဥပုသ်" else "ဥပုသ်"
                )
                LegendDot3D(
                    color = MaterialTheme.colorScheme.primary,
                    label = if (language == DisplayLanguage.PAO_ONLY) "မွူးနီꩻထူꩻ" else "Holiday"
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
                .height(58.dp)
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
                .padding(horizontal = 2.dp, vertical = 4.dp)
                .testTag("day_cell_${cell.date}"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = PaOCalendarEngine.formatDigits(cell.date.dayOfMonth, preferences.numeralStyle),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (cell.isToday || isSelected) FontWeight.Bold else FontWeight.SemiBold,
                color = primaryTextColor
            )

            Text(
                text = lunarLabel,
                fontSize = 9.5.sp,
                lineHeight = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = secondaryTextColor,
                textAlign = TextAlign.Center
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.height(6.dp)
            ) {
                if (lunar.moonPhase == MoonPhase.FULL_MOON) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) MaterialTheme.colorScheme.onPrimary else FullMoonGold)
                    )
                } else if (lunar.moonPhase == MoonPhase.NEW_MOON) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) MaterialTheme.colorScheme.onPrimary else NewMoonIndigo)
                    )
                } else if (lunar.isSabbath) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) MaterialTheme.colorScheme.onPrimary else SabbathTeal)
                    )
                }
                if (hasAnyHoliday) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary)
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendDot3D(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .shadow(2.dp, CircleShape)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
