package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.calendar.PaOCalendarEngine
import com.example.model.DisplayLanguage
import com.example.model.NumeralStyle
import java.time.Month
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun MonthYearPickerDialog(
    initialMonth: YearMonth,
    language: DisplayLanguage,
    numeralStyle: NumeralStyle,
    onSelectMonth: (YearMonth) -> Unit,
    onJumpToToday: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    var selectedYear by remember { mutableIntStateOf(initialMonth.year) }
    val months = remember { Month.entries }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = when (language) {
                    DisplayLanguage.PAO_ONLY -> "လွိုက်ရွေꩻ နေင်ႏတွမ်ႏလာ"
                    DisplayLanguage.MYANMAR_BILINGUAL -> "နှစ်နှင့် လ ရွေးချယ်ရန်"
                    DisplayLanguage.THAI -> "เลือกปีและเดือน"
                    DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Select Year & Month"
                },
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { if (selectedYear > 1900) selectedYear-- },
                        modifier = Modifier.testTag("picker_prev_year")
                    ) {
                        Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous year")
                    }

                    Text(
                        text = PaOCalendarEngine.formatDigits(selectedYear, numeralStyle),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )

                    IconButton(
                        onClick = { if (selectedYear < 2100) selectedYear++ },
                        modifier = Modifier.testTag("picker_next_year")
                    ) {
                        Icon(Icons.Rounded.ChevronRight, contentDescription = "Next year")
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(220.dp)
                ) {
                    items(months) { month ->
                        val isSelected = selectedYear == initialMonth.year && month == initialMonth.month
                        val labelLocale = if (language == DisplayLanguage.THAI) Locale("th", "TH") else Locale.ENGLISH
                        val label = month.getDisplayName(TextStyle.SHORT, labelLocale)
                        if (isSelected) {
                            FilledTonalButton(
                                onClick = {
                                    onSelectMonth(YearMonth.of(selectedYear, month))
                                    onDismiss()
                                },
                                modifier = Modifier.padding(0.dp)
                            ) {
                                Text(label, maxLines = 1)
                            }
                        } else {
                            OutlinedButton(
                                onClick = {
                                    onSelectMonth(YearMonth.of(selectedYear, month))
                                    onDismiss()
                                },
                                modifier = Modifier.padding(0.dp)
                            ) {
                                Text(label, maxLines = 1)
                            }
                        }
                    }
                }
            }
        },
        dismissButton = if (onJumpToToday != null) {
            {
                TextButton(
                    onClick = {
                        onJumpToToday()
                        onDismiss()
                    }
                ) {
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
        } else {
            null
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    when (language) {
                        DisplayLanguage.PAO_ONLY -> "ပေ့ꩻ"
                        DisplayLanguage.MYANMAR_BILINGUAL -> "ပိတ်မည်"
                        DisplayLanguage.THAI -> "ปิด"
                        DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Close"
                    }
                )
            }
        }
    )
}
