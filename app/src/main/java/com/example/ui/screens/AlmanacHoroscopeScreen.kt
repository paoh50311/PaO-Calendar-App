package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.calendar.MonthlyAlmanacSummary
import com.example.calendar.PaOAstrologyEngine
import com.example.calendar.PaOCalendarEngine
import com.example.model.DisplayLanguage
import com.example.model.NumeralStyle
import com.example.model.UserPreferences
import com.example.ui.components.Extruded3DText
import com.example.ui.components.Glossy3DIconBadge
import com.example.ui.components.Nagahle3DCompass
import com.example.ui.components.Sculpted3DCard
import com.example.ui.theme.FullMoonGold
import com.example.ui.theme.SabbathTeal
import com.example.ui.theme.SundayCrimson
import com.example.viewmodel.SecondaryDestination
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun AlmanacHoroscopeScreen(
    selectedSubTab: Int,
    preferences: UserPreferences,
    onSelectSubTab: (Int) -> Unit,
    onOpenTool: (SecondaryDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val language = preferences.language
    val numerals = preferences.numeralStyle
    val monthlyList = remember { PaOAstrologyEngine.getMonthlyAlmanacList() }

    val tabTitles = when (language) {
        DisplayLanguage.PAO_ONLY -> listOf("၁၂ လာ & နဂါး", "မွူးနီꩻဟဝ်/ကုဲင်", "တွက်ချက် & ဗေဒင်")
        DisplayLanguage.MYANMAR_BILINGUAL -> listOf("၁၂ လာ / နဂါးလှည့်", "ရက်ရာဇာ / ပြဿဒါး", "တွက်ချက်မှု & ဗေဒင်")
        DisplayLanguage.THAI -> listOf("12 เดือน & นาค", "วันดี / วันเสีย", "คำนวณ & พยากรณ์")
        DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> listOf("12 Months & Nagahle", "Yatyaza / Pyathada", "Calculators")
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
        ) {
            TabRow(
                selectedTabIndex = selectedSubTab,
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                tabTitles.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedSubTab == index,
                        onClick = { onSelectSubTab(index) },
                        text = {
                            Text(
                                text = title,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        modifier = Modifier.testTag("almanac_subtab_$index")
                    )
                }
            }

            when (selectedSubTab) {
                0 -> MonthlySunAndNagahleList(
                    items = monthlyList,
                    language = language,
                    numerals = numerals
                )
                1 -> MonthlyYatyazaPyathadaList(
                    items = monthlyList,
                    language = language,
                    numerals = numerals
                )
                else -> CalculatorsAndToolsTab(
                    language = language,
                    numerals = numerals,
                    onOpenTool = onOpenTool
                )
            }
        }
    }
}

@Composable
private fun MonthlySunAndNagahleList(
    items: List<MonthlyAlmanacSummary>,
    language: DisplayLanguage,
    numerals: NumeralStyle
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(items, key = { it.monthIndex }) { item ->
            val monthNo = PaOCalendarEngine.formatDigits(item.monthIndex, numerals)
            val dragon = PaOCalendarEngine.getDragonDirectionLabel(item.dragonDirection, language)
            val title = when (language) {
                DisplayLanguage.PAO_ONLY -> "$monthNo။ ${item.namePao}"
                DisplayLanguage.MYANMAR_BILINGUAL -> "$monthNo။ ${item.nameMm} (${item.namePao})"
                DisplayLanguage.THAI -> "${item.monthIndex}. ${item.nameTh}"
                DisplayLanguage.ENGLISH -> "${item.monthIndex}. ${item.nameEn}"
                DisplayLanguage.PAO_BILINGUAL -> "$monthNo. ${item.namePao} • ${item.nameEn}"
            }

            Sculpted3DCard(
                modifier = Modifier.fillMaxWidth(),
                depth = 4.dp,
                elevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Extruded3DText(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            depthDp = 1.1.dp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.WbTwilight,
                                contentDescription = null,
                                tint = FullMoonGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when (language) {
                                    DisplayLanguage.MYANMAR_BILINGUAL -> "အာရုဏ်တက်: ${item.dawnTime}  •  နေထွက်: ${item.sunriseTime}"
                                    DisplayLanguage.THAI -> "รุ่งอรุณ: ${item.dawnTime}  •  อาทิตย์ขึ้น: ${item.sunriseTime}"
                                    DisplayLanguage.ENGLISH -> "Dawn: ${item.dawnTime}  •  Sunrise: ${item.sunriseTime}"
                                    DisplayLanguage.PAO_ONLY, DisplayLanguage.PAO_BILINGUAL -> "အာရုဏ်ႏ: ${item.dawnTime}  •  မွူးထန်ႏ: ${item.sunriseTime}"
                                },
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.WbSunny,
                                contentDescription = null,
                                tint = SundayCrimson,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when (language) {
                                    DisplayLanguage.MYANMAR_BILINGUAL -> "နေဝင်: ${item.sunsetTime}  •  နဂါးဦးခေါင်း: ${dragon.first}"
                                    DisplayLanguage.THAI -> "อาทิตย์ตก: ${item.sunsetTime}  •  พญานาคหันหัว: ${dragon.first}"
                                    DisplayLanguage.ENGLISH -> "Sunset: ${item.sunsetTime}  •  Dragon Head: ${dragon.second}"
                                    DisplayLanguage.PAO_ONLY, DisplayLanguage.PAO_BILINGUAL -> "မွူးပြွတ်: ${item.sunsetTime}  •  နဂါးကတူႏ: ${dragon.first}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Nagahle3DCompass(
                            direction = item.dragonDirection,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = dragon.second,
                            style = MaterialTheme.typography.labelSmall,
                            color = SabbathTeal,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthlyYatyazaPyathadaList(
    items: List<MonthlyAlmanacSummary>,
    language: DisplayLanguage,
    numerals: NumeralStyle
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(items, key = { it.monthIndex }) { item ->
            val monthNo = PaOCalendarEngine.formatDigits(item.monthIndex, numerals)
            val yatyazaStr = PaOAstrologyEngine.formatWeekdayShortComma(item.yatyazaWeekdays, language)
            val pyathadaStr = PaOAstrologyEngine.formatWeekdayShortComma(item.pyathadaWeekdays, language)

            Sculpted3DCard(
                modifier = Modifier.fillMaxWidth(),
                depth = 4.dp,
                elevation = 8.dp
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Extruded3DText(
                        text = when (language) {
                            DisplayLanguage.PAO_ONLY -> "$monthNo။ ${item.namePao}"
                            DisplayLanguage.MYANMAR_BILINGUAL -> "$monthNo။ ${item.nameMm} (${item.namePao})"
                            DisplayLanguage.THAI -> "${item.monthIndex}. ${item.nameTh}"
                            DisplayLanguage.ENGLISH -> "${item.monthIndex}. ${item.nameEn}"
                            DisplayLanguage.PAO_BILINGUAL -> "$monthNo. ${item.namePao} (${item.nameEn})"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        depthDp = 1.1.dp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(SabbathTeal.copy(alpha = 0.12f))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = when (language) {
                                DisplayLanguage.THAI -> "วันธงชัย"
                                DisplayLanguage.ENGLISH -> "Yatyaza"
                                else -> "ရက်ရာဇာ"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = SabbathTeal,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = yatyazaStr,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(SundayCrimson.copy(alpha = 0.10f))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = when (language) {
                                DisplayLanguage.THAI -> "วันโลกาวินาศ"
                                DisplayLanguage.ENGLISH -> "Pyathada"
                                else -> "ပြဿဒါး"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = SundayCrimson,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = pyathadaStr,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalculatorsAndToolsTab(
    language: DisplayLanguage,
    numerals: NumeralStyle,
    onOpenTool: (SecondaryDestination) -> Unit
) {
    var startDate by remember { mutableStateOf(LocalDate.now()) }
    var endDate by remember { mutableStateOf(LocalDate.now().plusMonths(1)) }
    var pickingStart by remember { mutableStateOf<Boolean?>(null) }

    if (pickingStart != null) {
        val initialDate = if (pickingStart == true) startDate else endDate
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { pickingStart = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            val picked = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                            if (pickingStart == true) startDate = picked else endDate = picked
                        }
                        pickingStart = null
                    }
                ) {
                    Text(
                        when (language) {
                            DisplayLanguage.MYANMAR_BILINGUAL -> "ရွေးမည်"
                            DisplayLanguage.THAI -> "ตกลง"
                            else -> "OK"
                        }
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { pickingStart = null }) {
                    Text(
                        when (language) {
                            DisplayLanguage.MYANMAR_BILINGUAL -> "မလုပ်တော့ပါ"
                            DisplayLanguage.THAI -> "ยกเลิก"
                            else -> "Cancel"
                        }
                    )
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    val diff = remember(startDate, endDate) {
        PaOAstrologyEngine.calculateDateDifference(startDate, endDate)
    }
    val formatter = remember(language) {
        DateTimeFormatter.ofPattern("dd MMM yyyy", if (language == DisplayLanguage.THAI) Locale("th", "TH") else Locale.ENGLISH)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Sculpted3DCard(
            modifier = Modifier.fillMaxWidth(),
            depth = 5.dp,
            elevation = 10.dp
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = when (language) {
                        DisplayLanguage.MYANMAR_BILINGUAL -> "ရက်ကွာခြားချက် တွက်ချက်ရန်"
                        DisplayLanguage.PAO_ONLY -> "တွက်ချက်မွူးနီꩻ"
                        DisplayLanguage.THAI -> "คำนวณระยะห่างระหว่างวันที่"
                        DisplayLanguage.ENGLISH -> "Date Difference Calculator"
                        DisplayLanguage.PAO_BILINGUAL -> "တွက်ချက်မွူးနီꩻ (Date Difference)"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = { pickingStart = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    val startPrefix = if (language == DisplayLanguage.THAI) "เริ่มต้น" else "Start"
                    Text("$startPrefix: ${startDate.format(formatter)}")
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { pickingStart = false },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    val endPrefix = if (language == DisplayLanguage.THAI) "สิ้นสุด" else "End"
                    Text("$endPrefix: ${endDate.format(formatter)}")
                }

                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        val y = PaOCalendarEngine.formatDigits(diff.years, numerals)
                        val m = PaOCalendarEngine.formatDigits(diff.months, numerals)
                        val d = PaOCalendarEngine.formatDigits(diff.days, numerals)
                        val totalD = PaOCalendarEngine.formatDigits(diff.totalDays.toInt(), numerals)
                        val weeks = PaOCalendarEngine.formatDigits(diff.totalWeeks.toInt(), numerals)

                        Extruded3DText(
                            text = when (language) {
                                DisplayLanguage.MYANMAR_BILINGUAL -> "$y နှစ်၊ $m လ၊ $d ရက်"
                                DisplayLanguage.THAI -> "${diff.years} ปี ${diff.months} เดือน ${diff.days} วัน"
                                DisplayLanguage.ENGLISH -> "${diff.years} yrs, ${diff.months} mos, ${diff.days} days"
                                DisplayLanguage.PAO_ONLY, DisplayLanguage.PAO_BILINGUAL -> "$y နေင်ႏ၊ $m လာ၊ $d နီꩻ"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            depthDp = 1.4.dp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = when (language) {
                                DisplayLanguage.THAI -> "รวม ${diff.totalDays} วัน (${diff.totalWeeks} สัปดาห์ + ${diff.remainingDays} วัน)"
                                DisplayLanguage.ENGLISH -> "Total: ${diff.totalDays} days (${diff.totalWeeks} weeks + ${diff.remainingDays} days)"
                                else -> "Total: $totalD days ($weeks weeks + ${PaOCalendarEngine.formatDigits(diff.remainingDays.toInt(), numerals)} days)"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Sculpted3DCard(
            modifier = Modifier.fillMaxWidth(),
            depth = 4.dp,
            elevation = 8.dp
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = when (language) {
                        DisplayLanguage.MYANMAR_BILINGUAL -> "ဗေဒင်နှင့် အထူးတွက်ချက်မှုများ"
                        DisplayLanguage.PAO_ONLY -> "ဗေဒင်တွမ်ႏ အထူꩻတွက်ချက်မူ"
                        DisplayLanguage.THAI -> "เครื่องมือโหราศาสตร์และคำนวณ"
                        DisplayLanguage.ENGLISH -> "Astrology & Utility Tools"
                        DisplayLanguage.PAO_BILINGUAL -> "ဗေဒင်တွမ်ႏ အထူꩻတွက်ချက်မူ"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                ToolLaunchRow(
                    icon = Icons.Rounded.SwapHoriz,
                    topColor = Color(0xFF1F7A4D),
                    bottomColor = Color(0xFF0E492C),
                    title = when (language) {
                        DisplayLanguage.MYANMAR_BILINGUAL -> "ရက်စွဲပြောင်းရန်"
                        DisplayLanguage.PAO_ONLY -> "ပြောင်ꩻမွူးနီꩻ"
                        DisplayLanguage.THAI -> "แปลงวันที่"
                        DisplayLanguage.ENGLISH -> "Date Converter"
                        DisplayLanguage.PAO_BILINGUAL -> "ပြောင်ꩻနီꩻ (Date Converter)"
                    },
                    subtitle = when (language) {
                        DisplayLanguage.THAI -> "สากล ↔ จันทรคติปะโอ"
                        else -> "Gregorian ↔ Pa'O Lunar Date"
                    },
                    onClick = { onOpenTool(SecondaryDestination.CONVERTER) }
                )
                ToolLaunchRow(
                    icon = Icons.Rounded.Cake,
                    topColor = Color(0xFFD6543A),
                    bottomColor = Color(0xFF9C2E19),
                    title = when (language) {
                        DisplayLanguage.MYANMAR_BILINGUAL -> "အသက်တွက်ချက်ခြင်း"
                        DisplayLanguage.PAO_ONLY -> "တွက်ချက်အသက်"
                        DisplayLanguage.THAI -> "คำนวณอายุ"
                        DisplayLanguage.ENGLISH -> "Age Calculator"
                        DisplayLanguage.PAO_BILINGUAL -> "တွက်ချက်အသက် (Age Calculator)"
                    },
                    subtitle = when (language) {
                        DisplayLanguage.THAI -> "อายุที่แท้จริง วันเกิด และวันครบรอบถัดไป"
                        else -> "Exact age, birth weekday & next birthday"
                    },
                    onClick = { onOpenTool(SecondaryDestination.AGE_CALCULATOR) }
                )
                ToolLaunchRow(
                    icon = Icons.Rounded.Schedule,
                    topColor = Color(0xFFE79D1B),
                    bottomColor = Color(0xFFB36D04),
                    title = when (language) {
                        DisplayLanguage.MYANMAR_BILINGUAL -> "မင်္ဂလာအချိန်များ"
                        DisplayLanguage.PAO_ONLY -> "မင်္ဂလာႏအခါႏ"
                        DisplayLanguage.THAI -> "ฤกษ์งามยามดี"
                        DisplayLanguage.ENGLISH -> "Auspicious Times"
                        DisplayLanguage.PAO_BILINGUAL -> "မင်္ဂလာႏအခါႏ (Auspicious Times)"
                    },
                    subtitle = when (language) {
                        DisplayLanguage.THAI -> "ช่วงเวลาเป็นมงคลประจำวันเกิดทั้ง 7 วัน"
                        else -> "Daily auspicious hours by weekday"
                    },
                    onClick = { onOpenTool(SecondaryDestination.AUSPICIOUS_TIMES) }
                )
                ToolLaunchRow(
                    icon = Icons.Rounded.Stars,
                    topColor = Color(0xFF4772C8),
                    bottomColor = Color(0xFF28478E),
                    title = when (language) {
                        DisplayLanguage.MYANMAR_BILINGUAL -> "သက်ရောက် တွက်ချက်ရန်"
                        DisplayLanguage.PAO_ONLY -> "သက်ရောက် တွက်ချက်မူ"
                        DisplayLanguage.THAI -> "ทักษา / ดวงชะตาตามอายุ"
                        DisplayLanguage.ENGLISH -> "Thet Yauk Astrology"
                        DisplayLanguage.PAO_BILINGUAL -> "သက်ရောက် (Thet Yauk)"
                    },
                    subtitle = when (language) {
                        DisplayLanguage.THAI -> "ตรวจดวงชะตาประจำปีแบบ 8 เรือน"
                        else -> "Traditional 8-house planetary cycle"
                    },
                    onClick = { onOpenTool(SecondaryDestination.THET_YAUK) }
                )
            }
        }
    }
}

@Composable
private fun ToolLaunchRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    topColor: Color,
    bottomColor: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Glossy3DIconBadge(
            icon = icon,
            contentDescription = null,
            size = 38.dp,
            topColor = topColor,
            bottomColor = bottomColor,
            lipColor = Color.Black.copy(alpha = 0.36f)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Extruded3DText(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                depthDp = 0.8.dp
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
