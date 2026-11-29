package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.calendar.PaOCalendarEngine
import com.example.model.DisplayLanguage
import com.example.model.UserPreferences
import com.example.model.YearHolidayEntry
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HolidaySearchDialog(
    year: Int,
    preferences: UserPreferences,
    onSelectDate: (LocalDate) -> Unit,
    onDismiss: () -> Unit
) {
    val language = preferences.language
    var query by remember { mutableStateOf("") }
    val allEntries = remember(year) {
        (PaOCalendarEngine.getYearHolidays(year) + PaOCalendarEngine.getYearUposathaDays(year))
            .distinctBy { it.date }
            .sortedBy { it.date }
    }
    val filtered = remember(query, allEntries) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) allEntries
        else allEntries.filter { entry ->
            entry.holidays.any { h ->
                h.titleEn.lowercase().contains(q) ||
                    h.titleMm.lowercase().contains(q) ||
                    h.titlePao.lowercase().contains(q) ||
                    h.titleTh.lowercase().contains(q)
            } || entry.date.toString().contains(q)
        }
    }
    val dateFmt = remember(language) {
        DateTimeFormatter.ofPattern("dd MMM yyyy", if (language == DisplayLanguage.THAI) Locale("th", "TH") else Locale.ENGLISH)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = when (language) {
                    DisplayLanguage.MYANMAR_BILINGUAL -> "ပွဲတော်နှင့် ဥပုသ်ရက် ရှာရန်"
                    DisplayLanguage.PAO_ONLY -> "ထိုမ်ႏမွူးနီꩻထူꩻတွမ်ႏ ဥပုသ်နီꩻ ($year)"
                    DisplayLanguage.THAI -> "ค้นหาวันสำคัญและวันพระ ($year)"
                    DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Search Holidays & Uposatha ($year)"
                }
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    placeholder = {
                        Text(
                            when (language) {
                                DisplayLanguage.MYANMAR_BILINGUAL -> "ရှာဖွေရန် (ဥပမာ - သင်္ကြန်၊ ပအိုဝ်း)"
                                DisplayLanguage.PAO_ONLY -> "ထိုမ်ႏ (ဥပမာ - ပအိုဝ်ႏ၊ သင်္ကြန်)"
                                DisplayLanguage.THAI -> "ค้นหา (เช่น สงกรานต์, วันเพ็ญ)"
                                DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Search (e.g. Pa'O, Thingyan, Full Moon)"
                            }
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered, key = { it.date }) { entry ->
                        val mainTitle = entry.holidays.firstOrNull()?.localizedTitleShort(language).orEmpty()
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectDate(entry.date)
                                    onDismiss()
                                }
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = entry.date.format(dateFmt),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = mainTitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    when (language) {
                        DisplayLanguage.MYANMAR_BILINGUAL -> "ပိတ်မည်"
                        DisplayLanguage.PAO_ONLY -> "ပေ့ꩻ"
                        DisplayLanguage.THAI -> "ปิด"
                        DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Close"
                    }
                )
            }
        }
    )
}

@Composable
fun UpcomingEventsQuickDialog(
    preferences: UserPreferences,
    onJumpToDate: (LocalDate) -> Unit,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    val language = preferences.language
    val today = remember { LocalDate.now() }
    val upcoming = remember(today) {
        val list = mutableListOf<YearHolidayEntry>()
        var cursor = today
        val end = today.plusDays(60)
        while (!cursor.isAfter(end)) {
            val lunar = PaOCalendarEngine.localDateToPaOLunarDate(cursor)
            if (lunar.isSabbath || lunar.holidays.isNotEmpty()) {
                list.add(YearHolidayEntry(cursor, lunar, lunar.holidays))
            }
            cursor = cursor.plusDays(1)
        }
        list.take(8)
    }
    val fmt = remember(language) {
        DateTimeFormatter.ofPattern("EEE, dd MMM", if (language == DisplayLanguage.THAI) Locale("th", "TH") else Locale.ENGLISH)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = when (language) {
                        DisplayLanguage.MYANMAR_BILINGUAL -> "မကြာမီ ဥပုသ်နှင့် ပွဲတော်ရက်များ"
                        DisplayLanguage.PAO_ONLY -> "မွူးနီꩻထူꩻတွမ်ႏ ဥပုသ်နီꩻဖုံႏ"
                        DisplayLanguage.THAI -> "วันพระและวันสำคัญที่กำลังจะมาถึง"
                        DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Upcoming Sabbath & Holidays"
                    }
                )
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 280.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(upcoming, key = { it.date }) { entry ->
                    val label = entry.holidays.firstOrNull()?.localizedTitleShort(language)
                        ?: when (language) {
                            DisplayLanguage.MYANMAR_BILINGUAL -> "ဥပုသ်နေ့"
                            DisplayLanguage.PAO_ONLY -> "ဥပုသ်နီꩻ"
                            DisplayLanguage.THAI -> "วันพระ (อุโบสถ)"
                            DisplayLanguage.ENGLISH -> "Uposatha Sabbath"
                            DisplayLanguage.PAO_BILINGUAL -> "ဥပုသ်နီꩻ (Uposatha)"
                        }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onJumpToDate(entry.date)
                                onDismiss()
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = entry.date.format(fmt),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onDismiss()
                onOpenSettings()
            }) {
                Text(
                    when (language) {
                        DisplayLanguage.MYANMAR_BILINGUAL -> "သတိပေးချက် ပြင်ဆင်ရန်"
                        DisplayLanguage.PAO_ONLY -> "ပြင်ႏအသိပေးချက်"
                        DisplayLanguage.THAI -> "ตั้งค่าการแจ้งเตือน"
                        DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Alert Settings"
                    }
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    when (language) {
                        DisplayLanguage.MYANMAR_BILINGUAL -> "ပိတ်မည်"
                        DisplayLanguage.PAO_ONLY -> "ပေ့ꩻ"
                        DisplayLanguage.THAI -> "ปิด"
                        DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Close"
                    }
                )
            }
        }
    )
}
