package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calendar.MiniMonthSummary
import com.example.calendar.PaOCalendarEngine
import com.example.model.DisplayLanguage
import com.example.model.NumeralStyle
import com.example.model.UserPreferences
import com.example.ui.components.Extruded3DText
import com.example.ui.components.Glossy3DIconBadge
import com.example.ui.components.Sculpted3DCard
import com.example.ui.theme.FullMoonGold
import com.example.ui.theme.SabbathTeal
import com.example.ui.theme.SundayCrimson
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun YearlyScreen(
    year: Int,
    miniMonths: List<MiniMonthSummary>,
    preferences: UserPreferences,
    onChangeYear: (Int) -> Unit,
    onSelectMonth: (YearMonth) -> Unit,
    modifier: Modifier = Modifier
) {
    val language = preferences.language
    val numerals = preferences.numeralStyle
    val yearStr = PaOCalendarEngine.formatDigits(year, numerals)
    val startLunarYear = PaOCalendarEngine.localDateToPaOLunarDate(
        java.time.LocalDate.of(year, 1, 1)
    ).myanmarYear
    val endLunarYear = PaOCalendarEngine.localDateToPaOLunarDate(
        java.time.LocalDate.of(year, 12, 31)
    ).myanmarYear

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Sculpted3DCard(
            modifier = Modifier.fillMaxWidth(),
            depth = 4.dp,
            elevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Glossy3DIconBadge(
                    icon = Icons.Rounded.ChevronLeft,
                    contentDescription = "Previous year",
                    size = 38.dp,
                    shape = CircleShape,
                    topColor = Color(0xFFD6543A),
                    bottomColor = Color(0xFF9E2F1A),
                    lipColor = Color(0xFF561509),
                    onClick = { onChangeYear(year - 1) },
                    testTagName = "yearly_prev_year"
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Extruded3DText(
                        text = when (language) {
                            DisplayLanguage.MYANMAR_BILINGUAL -> "နှစ်စဉ် ပြက္ခဒိန် • $yearStr"
                            DisplayLanguage.THAI -> "ปฏิทินรายปี • $year"
                            DisplayLanguage.ENGLISH -> "Yearly Calendar • $year"
                            DisplayLanguage.PAO_ONLY, DisplayLanguage.PAO_BILINGUAL -> "တနေင်ႏလုမ်း ပြက္ခဒိန် • $yearStr"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        depthDp = 1.3.dp
                    )
                    val myStart = PaOCalendarEngine.formatDigits(startLunarYear, numerals)
                    val myEnd = PaOCalendarEngine.formatDigits(endLunarYear, numerals)
                    Text(
                        text = when (language) {
                            DisplayLanguage.MYANMAR_BILINGUAL -> "မြန်မာသက္ကရာဇ် $myStart – $myEnd"
                            DisplayLanguage.THAI -> "จ.ศ. $startLunarYear – $endLunarYear"
                            DisplayLanguage.ENGLISH -> "Myanmar Era $startLunarYear – $endLunarYear"
                            DisplayLanguage.PAO_ONLY, DisplayLanguage.PAO_BILINGUAL -> "နေင်ႏ $myStart – $myEnd ဗာႏ"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Glossy3DIconBadge(
                    icon = Icons.Rounded.ChevronRight,
                    contentDescription = "Next year",
                    size = 38.dp,
                    shape = CircleShape,
                    topColor = Color(0xFFD6543A),
                    bottomColor = Color(0xFF9E2F1A),
                    lipColor = Color(0xFF561509),
                    onClick = { onChangeYear(year + 1) },
                    testTagName = "yearly_next_year"
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val columns = if (maxWidth >= 720.dp) 3 else 2

            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(miniMonths, key = { it.yearMonth.monthValue }) { summary ->
                    MiniMonthCard3D(
                        summary = summary,
                        language = language,
                        numerals = numerals,
                        onClick = { onSelectMonth(summary.yearMonth) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniMonthCard3D(
    summary: MiniMonthSummary,
    language: DisplayLanguage,
    numerals: NumeralStyle,
    onClick: () -> Unit
) {
    val monthLocale = if (language == DisplayLanguage.THAI) Locale("th", "TH") else Locale.ENGLISH
    val monthTitle = summary.yearMonth.month.getDisplayName(TextStyle.SHORT, monthLocale)
    val monthNum = if (language == DisplayLanguage.THAI || language == DisplayLanguage.ENGLISH) {
        summary.yearMonth.monthValue.toString()
    } else {
        PaOCalendarEngine.formatDigits(summary.yearMonth.monthValue, numerals)
    }
    val dragonLabel = PaOCalendarEngine.getDragonDirectionLabel(summary.dragonDirection, language)

    Sculpted3DCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("mini_month_${summary.yearMonth.monthValue}"),
        depth = 4.dp,
        elevation = 8.dp
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Extruded3DText(
                    text = "$monthTitle • $monthNum",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    depthDp = 1.dp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = summary.primaryLunarMonthName,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            val miniWeekdays = if (language == DisplayLanguage.THAI) {
                listOf("อา", "จ", "อ", "พ", "พฤ", "ศ", "ส")
            } else {
                listOf("S", "M", "T", "W", "T", "F", "S")
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                miniWeekdays.forEachIndexed { idx, letter ->
                    Text(
                        text = letter,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (idx == 0) SundayCrimson else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(3.dp))

            // Mini 7-column weeks
            val weeks = summary.cells.chunked(7)
            weeks.forEach { week ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 1.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    week.forEach { cell ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (cell.isCurrentMonth) {
                                val isSunday = cell.date.dayOfWeek.value == 7
                                val hasHoliday = cell.lunarDate.holidays.isNotEmpty()
                                val isSabbath = cell.lunarDate.isSabbath

                                if (cell.isToday) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary)
                                    )
                                } else if (hasHoliday) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(FullMoonGold.copy(alpha = 0.25f))
                                    )
                                }

                                Text(
                                    text = PaOCalendarEngine.formatDigits(cell.date.dayOfMonth, numerals),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = if (cell.isToday || hasHoliday || isSabbath) FontWeight.Bold else FontWeight.SemiBold,
                                        shadow = Shadow(
                                            color = Color.Black.copy(alpha = if (cell.isToday) 0.4f else 0.16f),
                                            offset = Offset(0.8f, 1.2f),
                                            blurRadius = 1.5f
                                        )
                                    ),
                                    color = when {
                                        cell.isToday -> MaterialTheme.colorScheme.onPrimary
                                        isSunday || hasHoliday -> SundayCrimson
                                        isSabbath -> SabbathTeal
                                        else -> MaterialTheme.colorScheme.onSurface
                                    },
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Explore,
                        contentDescription = null,
                        tint = SabbathTeal,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = when (language) {
                            DisplayLanguage.THAI -> "นาค: ${dragonLabel.first}"
                            DisplayLanguage.ENGLISH -> "Dragon: ${dragonLabel.second}"
                            else -> "နဂါး: ${dragonLabel.first}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                Text(
                    text = "${PaOCalendarEngine.formatDigits(summary.holidayCount, numerals)} ★",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
