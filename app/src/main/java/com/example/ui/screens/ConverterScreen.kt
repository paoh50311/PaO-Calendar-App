package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.calendar.PaOCalendarEngine
import com.example.model.DisplayLanguage
import com.example.model.MoonPhase
import com.example.model.NumeralStyle
import com.example.model.UserPreferences
import com.example.ui.components.DayDetailPanel
import com.example.ui.components.Extruded3DText
import com.example.ui.components.Glossy3DIconBadge
import com.example.ui.components.Sculpted3DCard
import com.example.viewmodel.CalendarUiState
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ConverterScreen(
    state: CalendarUiState,
    preferences: UserPreferences,
    onUpdateGregorian: (LocalDate) -> Unit,
    onUpdateLunar: (year: Int, monthIndex: Int, isSecondWaso: Boolean, moonPhase: MoonPhase, fortnightDay: Int) -> Unit,
    onOpenInCalendar: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    var modeIndex by remember { mutableIntStateOf(0) }
    val language = preferences.language
    val numerals = preferences.numeralStyle

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Sculpted3DCard(
                modifier = Modifier.fillMaxWidth(),
                depth = 4.dp,
                elevation = 8.dp
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Extruded3DText(
                        text = when (language) {
                            DisplayLanguage.MYANMAR_BILINGUAL -> "နေ့ရက်ပြောင်းလဲရန်"
                            DisplayLanguage.PAO_ONLY -> "ပြောင်ꩻမွူးနီꩻ"
                            DisplayLanguage.THAI -> "แปลงวันที่"
                            DisplayLanguage.ENGLISH -> "Date Converter"
                            DisplayLanguage.PAO_BILINGUAL -> "ပြောင်ꩻမွူးနီꩻ (Date Converter)"
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        depthDp = 1.3.dp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = when (language) {
                            DisplayLanguage.PAO_ONLY -> "ပြောင်ꩻလုဲင်ႏ ခရစ်မွူးနီꩻ တွမ်ႏ ပအိုဝ်ႏလာမွူးနီꩻ"
                            DisplayLanguage.MYANMAR_BILINGUAL -> "ခရစ်နှစ်နှင့် မြန်မာ/ပအိုဝ်း ရက်စွဲ အပြန်အလှန်ပြောင်းရန်"
                            DisplayLanguage.THAI -> "แปลงระหว่างวันที่สากลกับจันทรคติปะโอ"
                            DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Convert between Gregorian & Pa'O Lunar Dates"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(4.dp, RoundedCornerShape(50))
            ) {
                SegmentedButton(
                    selected = modeIndex == 0,
                    onClick = { modeIndex = 0 },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    modifier = Modifier.testTag("converter_mode_greg_to_pao")
                ) {
                    Text(
                        when (language) {
                            DisplayLanguage.PAO_ONLY -> "ခရစ် → ပအိုဝ်ႏ"
                            DisplayLanguage.MYANMAR_BILINGUAL -> "အင်္ဂလိပ် → မြန်မာ"
                            DisplayLanguage.THAI -> "สากล → ปะโอ"
                            DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Gregorian → Pa'O"
                        }
                    )
                }
                SegmentedButton(
                    selected = modeIndex == 1,
                    onClick = { modeIndex = 1 },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    modifier = Modifier.testTag("converter_mode_pao_to_greg")
                ) {
                    Text(
                        when (language) {
                            DisplayLanguage.PAO_ONLY -> "ပအိုဝ်ႏ → ခရစ်"
                            DisplayLanguage.MYANMAR_BILINGUAL -> "မြန်မာ → အင်္ဂလိပ်"
                            DisplayLanguage.THAI -> "ปะโอ → สากล"
                            DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Pa'O → Gregorian"
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            val viewCalendarLabel = when (language) {
                DisplayLanguage.PAO_ONLY -> "ထွားပြက္ခဒိန်ကို"
                DisplayLanguage.MYANMAR_BILINGUAL -> "ပြက္ခဒိန်တွင် ကြည့်မည်"
                DisplayLanguage.THAI -> "ดูในปฏิทิน"
                DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "View in Calendar"
            }

            if (modeIndex == 0) {
                GregorianToPaoPanel3D(
                    date = state.converterGregorianDate,
                    numerals = numerals,
                    language = language,
                    onDateChange = onUpdateGregorian
                )

                Spacer(modifier = Modifier.height(14.dp))

                DayDetailPanel(
                    selectedDate = state.converterGregorianDate,
                    lunarDate = state.converterGregorianResult,
                    preferences = preferences
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { onOpenInCalendar(state.converterGregorianDate) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(6.dp, RoundedCornerShape(50))
                        .testTag("open_converted_greg_in_calendar")
                ) {
                    Icon(Icons.Rounded.OpenInNew, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(viewCalendarLabel)
                }
            } else {
                PaoToGregorianPanel3D(
                    state = state,
                    language = language,
                    numerals = numerals,
                    onUpdateLunar = onUpdateLunar
                )

                Spacer(modifier = Modifier.height(14.dp))

                DayDetailPanel(
                    selectedDate = state.converterLunarResultDate,
                    lunarDate = state.converterLunarResultInfo,
                    preferences = preferences
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { onOpenInCalendar(state.converterLunarResultDate) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(6.dp, RoundedCornerShape(50))
                        .testTag("open_converted_lunar_in_calendar")
                ) {
                    Icon(Icons.Rounded.OpenInNew, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(viewCalendarLabel)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun GregorianToPaoPanel3D(
    date: LocalDate,
    numerals: NumeralStyle,
    language: DisplayLanguage,
    onDateChange: (LocalDate) -> Unit
) {
    Sculpted3DCard(
        modifier = Modifier.fillMaxWidth(),
        depth = 5.dp,
        elevation = 10.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when (language) {
                        DisplayLanguage.PAO_ONLY -> "ခရစ်မွူးနီꩻ"
                        DisplayLanguage.MYANMAR_BILINGUAL -> "အင်္ဂလိပ်ရက်စွဲ"
                        DisplayLanguage.THAI -> "วันที่สากล (ค.ศ.)"
                        DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Gregorian Date"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                OutlinedButton(
                    onClick = { onDateChange(LocalDate.now()) },
                    modifier = Modifier.testTag("converter_reset_today")
                ) {
                    Icon(Icons.Rounded.CalendarToday, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        when (language) {
                            DisplayLanguage.PAO_ONLY -> "ဟန်ႏနီꩻ"
                            DisplayLanguage.MYANMAR_BILINGUAL -> "ယနေ့"
                            DisplayLanguage.THAI -> "วันนี้"
                            DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Today"
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            StepperRow3D(
                label = when (language) {
                    DisplayLanguage.PAO_ONLY -> "နေင်ႏ (Year)"
                    DisplayLanguage.MYANMAR_BILINGUAL -> "ခုနှစ်"
                    DisplayLanguage.THAI -> "ปี (ค.ศ.)"
                    DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Year"
                },
                valueText = PaOCalendarEngine.formatDigits(date.year, numerals),
                onDecrement = {
                    val y = (date.year - 1).coerceAtLeast(1900)
                    val maxD = YearMonth.of(y, date.monthValue).lengthOfMonth()
                    onDateChange(LocalDate.of(y, date.monthValue, date.dayOfMonth.coerceAtMost(maxD)))
                },
                onIncrement = {
                    val y = (date.year + 1).coerceAtMost(2100)
                    val maxD = YearMonth.of(y, date.monthValue).lengthOfMonth()
                    onDateChange(LocalDate.of(y, date.monthValue, date.dayOfMonth.coerceAtMost(maxD)))
                },
                tagPrefix = "greg_year"
            )

            val monthLocale = if (language == DisplayLanguage.THAI) Locale("th", "TH") else Locale.ENGLISH
            StepperRow3D(
                label = when (language) {
                    DisplayLanguage.PAO_ONLY -> "လာ (Month)"
                    DisplayLanguage.MYANMAR_BILINGUAL -> "လ"
                    DisplayLanguage.THAI -> "เดือน"
                    DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Month"
                },
                valueText = date.month.getDisplayName(TextStyle.FULL, monthLocale),
                onDecrement = { onDateChange(date.minusMonths(1)) },
                onIncrement = { onDateChange(date.plusMonths(1)) },
                tagPrefix = "greg_month"
            )

            StepperRow3D(
                label = when (language) {
                    DisplayLanguage.PAO_ONLY -> "မွူးနီꩻ (Day)"
                    DisplayLanguage.MYANMAR_BILINGUAL -> "ရက်"
                    DisplayLanguage.THAI -> "วัน"
                    DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Day"
                },
                valueText = PaOCalendarEngine.formatDigits(date.dayOfMonth, numerals),
                onDecrement = { onDateChange(date.minusDays(1)) },
                onIncrement = { onDateChange(date.plusDays(1)) },
                tagPrefix = "greg_day"
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PaoToGregorianPanel3D(
    state: CalendarUiState,
    language: DisplayLanguage,
    numerals: NumeralStyle,
    onUpdateLunar: (year: Int, monthIndex: Int, isSecondWaso: Boolean, moonPhase: MoonPhase, fortnightDay: Int) -> Unit
) {
    val months = remember { PaOCalendarEngine.getTwelvePaOMonths() }
    val selectedYear = state.converterLunarYear
    val selectedMonth = state.converterLunarMonth
    val isSecondWaso = state.converterIsSecondWaso
    val selectedPhase = state.converterMoonPhase
    val selectedDay = state.converterFortnightDay

    Sculpted3DCard(
        modifier = Modifier.fillMaxWidth(),
        depth = 5.dp,
        elevation = 10.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = when (language) {
                        DisplayLanguage.MYANMAR_BILINGUAL -> "မြန်မာသက္ကရာဇ် ရွေးချယ်ရန်"
                        DisplayLanguage.THAI -> "เลือกวันที่จันทรคติ (จ.ศ.)"
                        DisplayLanguage.ENGLISH -> "Select Pa'O Lunar Era"
                        DisplayLanguage.PAO_ONLY, DisplayLanguage.PAO_BILINGUAL -> "ပအိုဝ်ႏ / ကောဇာႏနေင်ႏ"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            StepperRow3D(
                label = when (language) {
                    DisplayLanguage.PAO_ONLY -> "ကောဇာႏနေင်ႏ"
                    DisplayLanguage.MYANMAR_BILINGUAL -> "မြန်မာနှစ်"
                    DisplayLanguage.THAI -> "ปี จ.ศ."
                    DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Era Year"
                },
                valueText = PaOCalendarEngine.formatDigits(selectedYear, numerals),
                onDecrement = { onUpdateLunar(selectedYear - 1, selectedMonth, isSecondWaso, selectedPhase, selectedDay) },
                onIncrement = { onUpdateLunar(selectedYear + 1, selectedMonth, isSecondWaso, selectedPhase, selectedDay) },
                tagPrefix = "lunar_year"
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

            Text(
                text = when (language) {
                    DisplayLanguage.PAO_ONLY -> "လွိုက်ပအိုဝ်ႏလာ"
                    DisplayLanguage.MYANMAR_BILINGUAL -> "မြန်မာလ ရွေးချယ်ရန်"
                    DisplayLanguage.THAI -> "เดือนจันทรคติ"
                    DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Pa'O Month"
                },
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                months.forEach { m ->
                    val label = when (language) {
                        DisplayLanguage.MYANMAR_BILINGUAL -> m.nameMm
                        DisplayLanguage.THAI -> m.nameTh
                        DisplayLanguage.ENGLISH -> m.nameEn
                        DisplayLanguage.PAO_ONLY, DisplayLanguage.PAO_BILINGUAL -> m.namePao
                    }
                    FilterChip(
                        selected = selectedMonth == m.monthIndex,
                        onClick = { onUpdateLunar(selectedYear, m.monthIndex, isSecondWaso, selectedPhase, selectedDay) },
                        label = { Text(label) }
                    )
                }
            }

            if (selectedMonth == 4 && state.converterLunarResultInfo.yearType > 0) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when (language) {
                            DisplayLanguage.MYANMAR_BILINGUAL -> "ဒုတိယဝါဆိုလ"
                            DisplayLanguage.THAI -> "เดือน ๘ หลัง (อธิกมาส)"
                            DisplayLanguage.ENGLISH -> "2nd Waso (Intercalary)"
                            DisplayLanguage.PAO_ONLY, DisplayLanguage.PAO_BILINGUAL -> "ဒုဝါႏဆိုႏလာ (2nd Waso)"
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Switch(
                        checked = isSecondWaso,
                        onCheckedChange = { onUpdateLunar(selectedYear, selectedMonth, it, selectedPhase, selectedDay) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = when (language) {
                    DisplayLanguage.PAO_ONLY -> "လာအခေႏအနေႏ"
                    DisplayLanguage.MYANMAR_BILINGUAL -> "လဆန်း/လဆုတ်"
                    DisplayLanguage.THAI -> "ข้างขึ้น / ข้างแรม"
                    DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Moon Phase"
                },
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                MoonPhase.entries.forEach { phase ->
                    FilterChip(
                        selected = selectedPhase == phase,
                        onClick = { onUpdateLunar(selectedYear, selectedMonth, isSecondWaso, phase, selectedDay) },
                        label = { Text(PaOCalendarEngine.getMoonPhaseLabel(phase, language)) }
                    )
                }
            }

            if (selectedPhase == MoonPhase.WAXING || selectedPhase == MoonPhase.WANING) {
                Spacer(modifier = Modifier.height(8.dp))
                StepperRow3D(
                    label = when (language) {
                        DisplayLanguage.PAO_ONLY -> "မွူးနီꩻ (၁–၁၄)"
                        DisplayLanguage.MYANMAR_BILINGUAL -> "ရက် (၁–၁၄)"
                        DisplayLanguage.THAI -> "ค่ำ (1–14)"
                        DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Fortnight Day (1–14)"
                    },
                    valueText = PaOCalendarEngine.formatDigits(selectedDay, numerals),
                    onDecrement = {
                        val nextD = if (selectedDay <= 1) 14 else selectedDay - 1
                        onUpdateLunar(selectedYear, selectedMonth, isSecondWaso, selectedPhase, nextD)
                    },
                    onIncrement = {
                        val nextD = if (selectedDay >= 14) 1 else selectedDay + 1
                        onUpdateLunar(selectedYear, selectedMonth, isSecondWaso, selectedPhase, nextD)
                    },
                    tagPrefix = "lunar_day"
                )
            }
        }
    }
}

@Composable
private fun StepperRow3D(
    label: String,
    valueText: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    tagPrefix: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Glossy3DIconBadge(
                icon = Icons.Rounded.Remove,
                contentDescription = "Decrease $label",
                size = 36.dp,
                shape = CircleShape,
                topColor = Color(0xFF3E64B5),
                bottomColor = Color(0xFF233E7D),
                lipColor = Color(0xFF12234D),
                onClick = onDecrement,
                testTagName = "${tagPrefix}_dec"
            )
            Extruded3DText(
                text = valueText,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                depthDp = 1.1.dp,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
            Glossy3DIconBadge(
                icon = Icons.Rounded.Add,
                contentDescription = "Increase $label",
                size = 36.dp,
                shape = CircleShape,
                topColor = Color(0xFF1F7A4D),
                bottomColor = Color(0xFF0E492C),
                lipColor = Color(0xFF072B1A),
                onClick = onIncrement,
                testTagName = "${tagPrefix}_inc"
            )
        }
    }
}
