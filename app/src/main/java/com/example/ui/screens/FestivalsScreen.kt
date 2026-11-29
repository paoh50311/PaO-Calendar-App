package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.calendar.PaOCalendarEngine
import com.example.model.DisplayLanguage
import com.example.model.HolidayCategory
import com.example.model.PaOMonthInfo
import com.example.model.UserPreferences
import com.example.model.YearHolidayEntry
import com.example.ui.components.Extruded3DText
import com.example.ui.components.Glossy3DIconBadge
import com.example.ui.components.Sculpted3DCard
import com.example.ui.theme.FullMoonGold
import com.example.ui.theme.SabbathTeal
import com.example.viewmodel.CalendarUiState
import com.example.viewmodel.FestivalFilter
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun FestivalsScreen(
    state: CalendarUiState,
    preferences: UserPreferences,
    entries: List<YearHolidayEntry>,
    onChangeYear: (Int) -> Unit,
    onSelectFilter: (FestivalFilter) -> Unit,
    onJumpToDate: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    var showMonthsGuide by remember { mutableStateOf(false) }
    val language = preferences.language
    val numerals = preferences.numeralStyle
    val twelveMonths = remember { PaOCalendarEngine.getTwelvePaOMonths() }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            // Top Pa'O Flag 3D Banner Header
            Sculpted3DCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = Color(0xFF0A2416),
                lipColor = Color(0xFF04140B),
                depth = 5.dp,
                elevation = 10.dp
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
                                        Color(0xFF080D1B).copy(alpha = 0.75f),
                                        Color(0xFF0C1524).copy(alpha = 0.42f)
                                    )
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Extruded3DText(
                                text = when (language) {
                                    DisplayLanguage.MYANMAR_BILINGUAL -> "ပွဲတော်များနှင့် ရက်ထူးရက်မြတ်"
                                    DisplayLanguage.THAI -> "วันสำคัญและเทศกาลประจำปี"
                                    DisplayLanguage.ENGLISH -> "Holidays & Cultural Festivals"
                                    DisplayLanguage.PAO_ONLY, DisplayLanguage.PAO_BILINGUAL -> "ပွယ်ꩻတန်တွမ်ႏ မွူးနီꩻထူꩻဖုံႏ"
                                },
                                style = MaterialTheme.typography.titleLarge,
                                color = Color(0xFFFFFAF0),
                                extrudeColor = Color(0xFF0A1410),
                                depthDp = 1.5.dp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when (language) {
                                    DisplayLanguage.PAO_ONLY -> "နျꩻမွူးနီꩻတဲင် ထွားချာပြက္ခဒိန်ကိုလꩻ"
                                    DisplayLanguage.MYANMAR_BILINGUAL -> "နေ့ရက်ကိုနှိပ်၍ ပြက္ခဒိန်တွင် ကြည့်ရှုနိုင်သည်"
                                    DisplayLanguage.THAI -> "ประเพณีปะโอ วันพระ และปฏิทินจันทรคติ 12 เดือน"
                                    DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Pa'O Festivals, Uposatha & 12 Lunar Months"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFE7DCCB)
                            )
                        }

                        if (!showMonthsGuide) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.16f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                ) {
                                    Glossy3DIconBadge(
                                        icon = Icons.Rounded.ChevronLeft,
                                        contentDescription = "Previous year",
                                        size = 34.dp,
                                        shape = androidx.compose.foundation.shape.CircleShape,
                                        topColor = Color(0xFFD6543A),
                                        bottomColor = Color(0xFF9E2F1A),
                                        lipColor = Color(0xFF561509),
                                        onClick = { onChangeYear(state.festivalYear - 1) },
                                        testTagName = "festival_prev_year"
                                    )
                                    Extruded3DText(
                                        text = PaOCalendarEngine.formatDigits(state.festivalYear, numerals),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFF6C85F),
                                        extrudeColor = Color(0xFF3E2200),
                                        depthDp = 1.2.dp,
                                        modifier = Modifier.padding(horizontal = 6.dp)
                                    )
                                    Glossy3DIconBadge(
                                        icon = Icons.Rounded.ChevronRight,
                                        contentDescription = "Next year",
                                        size = 34.dp,
                                        shape = androidx.compose.foundation.shape.CircleShape,
                                        topColor = Color(0xFFD6543A),
                                        bottomColor = Color(0xFF9E2F1A),
                                        lipColor = Color(0xFF561509),
                                        onClick = { onChangeYear(state.festivalYear + 1) },
                                        testTagName = "festival_next_year"
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = !showMonthsGuide && state.festivalFilter == FestivalFilter.ALL,
                    onClick = {
                        showMonthsGuide = false
                        onSelectFilter(FestivalFilter.ALL)
                    },
                    label = {
                        Text(
                            when (language) {
                                DisplayLanguage.PAO_ONLY -> "ကားကအဝ်ႏ"
                                DisplayLanguage.MYANMAR_BILINGUAL -> "အားလုံး"
                                DisplayLanguage.THAI -> "ทั้งหมด"
                                DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "All Holidays"
                            }
                        )
                    },
                    modifier = Modifier.testTag("filter_all_holidays")
                )
                FilterChip(
                    selected = !showMonthsGuide && state.festivalFilter == FestivalFilter.PAO_CULTURAL,
                    onClick = {
                        showMonthsGuide = false
                        onSelectFilter(FestivalFilter.PAO_CULTURAL)
                    },
                    label = {
                        Text(
                            when (language) {
                                DisplayLanguage.PAO_ONLY -> "ပအိုဝ်ႏယေန်ႏငဲ"
                                DisplayLanguage.MYANMAR_BILINGUAL -> "ပအိုဝ်းရိုးရာ"
                                DisplayLanguage.THAI -> "วัฒนธรรมปะโอ"
                                DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Pa'O Heritage"
                            }
                        )
                    },
                    modifier = Modifier.testTag("filter_pao_cultural")
                )
                FilterChip(
                    selected = !showMonthsGuide && state.festivalFilter == FestivalFilter.UPOSATHA_FULL_MOON,
                    onClick = {
                        showMonthsGuide = false
                        onSelectFilter(FestivalFilter.UPOSATHA_FULL_MOON)
                    },
                    label = {
                        Text(
                            when (language) {
                                DisplayLanguage.PAO_ONLY -> "လာဗွေ/ဥပုသ်"
                                DisplayLanguage.MYANMAR_BILINGUAL -> "လပြည့်/ဥပုသ်"
                                DisplayLanguage.THAI -> "วันเพ็ญ/วันพระ"
                                DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Full Moon"
                            }
                        )
                    },
                    modifier = Modifier.testTag("filter_full_moon")
                )
                FilterChip(
                    selected = showMonthsGuide,
                    onClick = { showMonthsGuide = true },
                    label = {
                        Text(
                            when (language) {
                                DisplayLanguage.PAO_ONLY -> "ပအိုဝ်ႏလာ ၁၂ လာ"
                                DisplayLanguage.MYANMAR_BILINGUAL -> "၁၂ လရာသီ"
                                DisplayLanguage.THAI -> "เดือนปะโอ 12 เดือน"
                                DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "12 Pa'O Months"
                            }
                        )
                    },
                    modifier = Modifier.testTag("filter_twelve_months")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (showMonthsGuide) {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 18.dp)
                ) {
                    items(twelveMonths, key = { it.monthIndex }) { monthInfo ->
                        PaOMonthGuideCard3D(monthInfo = monthInfo, preferences = preferences)
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 18.dp)
                ) {
                    items(entries, key = { it.date.toEpochDay() }) { entry ->
                        HolidayListCard3D(
                            entry = entry,
                            preferences = preferences,
                            onClick = { onJumpToDate(entry.date) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HolidayListCard3D(
    entry: YearHolidayEntry,
    preferences: UserPreferences,
    onClick: () -> Unit
) {
    val language = preferences.language
    val numerals = preferences.numeralStyle
    val dateLocale = if (language == DisplayLanguage.THAI) Locale("th", "TH") else Locale.ENGLISH
    val dateFmt = DateTimeFormatter.ofPattern("d MMM yyyy (EEE)", dateLocale)
    val mainHoliday = entry.holidays.first()
    val isPaoCultural = entry.holidays.any { it.category == HolidayCategory.PAO_CULTURAL }
    val isReligious = mainHoliday.category == HolidayCategory.RELIGIOUS

    val accentColor = when {
        isPaoCultural -> MaterialTheme.colorScheme.primary
        isReligious -> SabbathTeal
        else -> MaterialTheme.colorScheme.secondary
    }

    Sculpted3DCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("holiday_card_${entry.date}"),
        containerColor = if (isPaoCultural) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.48f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        depth = 4.dp,
        elevation = 8.dp,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 3D Physical Tear-Off Calendar Block
            Box(
                modifier = Modifier
                    .size(width = 58.dp, height = 62.dp)
                    .shadow(5.dp, RoundedCornerShape(14.dp))
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    .padding(bottom = 3.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surface),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(accentColor)
                            .padding(vertical = 3.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = entry.date.month.name.take(3),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = PaOCalendarEngine.formatDigits(entry.date.dayOfMonth, numerals),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = mainHoliday.localizedTitleShort(language),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = PaOCalendarEngine.formatFullLunarDate(entry.lunarDate, language, numerals),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = entry.date.format(dateFmt),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                imageVector = if (isPaoCultural) Icons.Rounded.Celebration else if (isReligious) Icons.Rounded.SelfImprovement else Icons.Rounded.ArrowForward,
                contentDescription = "Open date",
                tint = accentColor,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun PaOMonthGuideCard3D(
    monthInfo: PaOMonthInfo,
    preferences: UserPreferences
) {
    val language = preferences.language
    val numStr = PaOCalendarEngine.formatDigits(monthInfo.monthIndex, preferences.numeralStyle)
    val isNationalMonth = monthInfo.monthIndex == 12

    Sculpted3DCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = if (isNationalMonth) {
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.52f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        lipColor = if (isNationalMonth) FullMoonGold.copy(alpha = 0.65f) else null,
        depth = 4.dp,
        elevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .size(48.dp)
                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = numStr,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = when (language) {
                        DisplayLanguage.PAO_ONLY -> "${monthInfo.namePao}လာ"
                        DisplayLanguage.PAO_BILINGUAL -> "${monthInfo.namePao}လာ (${monthInfo.nameMm} • ${monthInfo.nameEn})"
                        DisplayLanguage.MYANMAR_BILINGUAL -> "${monthInfo.nameMm} (${monthInfo.namePao} • ${monthInfo.nameEn})"
                        DisplayLanguage.THAI -> monthInfo.nameTh
                        DisplayLanguage.ENGLISH -> "${monthInfo.nameEn} (${monthInfo.namePao})"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = when (language) {
                        DisplayLanguage.PAO_ONLY -> monthInfo.significancePao
                        DisplayLanguage.THAI -> monthInfo.significanceTh
                        DisplayLanguage.ENGLISH -> monthInfo.significanceEn
                        else -> "${monthInfo.significancePao}\n${monthInfo.significanceEn}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = monthInfo.gregorianApprox,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
