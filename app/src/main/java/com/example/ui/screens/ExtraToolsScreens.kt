package com.example.ui.screens

import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.NoteAlt
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.calendar.PaOAstrologyEngine
import com.example.calendar.PaOCalendarEngine
import com.example.model.CalendarNote
import com.example.model.DisplayLanguage
import com.example.model.ThemeBackgroundPreset
import com.example.model.UserPreferences
import com.example.ui.components.AppUpdateDialog
import com.example.ui.components.Extruded3DText
import com.example.ui.components.Glossy3DIconBadge
import com.example.ui.components.Sculpted3DCard
import com.example.ui.theme.FullMoonGold
import com.example.ui.theme.SabbathTeal
import com.example.util.AppShareUtils
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
private fun SecondaryTopBar(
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
                shape = CircleShape,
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonalNotesScreen(
    notes: List<CalendarNote>,
    preferences: UserPreferences,
    initialDate: LocalDate,
    onAddNote: (LocalDate, String, String) -> Unit,
    onDeleteNote: (String) -> Unit,
    onJumpToDate: (LocalDate) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val language = preferences.language
    var showAddDialog by remember { mutableStateOf(false) }
    var noteDate by remember { mutableStateOf(initialDate) }
    var showDatePicker by remember { mutableStateOf(false) }
    var noteTitle by remember { mutableStateOf("") }
    var noteContent by remember { mutableStateOf("") }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = noteDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        noteDate = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                    }
                    showDatePicker = false
                }) {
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
                TextButton(onClick = { showDatePicker = false }) {
                    Text(
                        when (language) {
                            DisplayLanguage.MYANMAR_BILINGUAL -> "မလုပ်တော့ပါ"
                            DisplayLanguage.THAI -> "ยกเลิก"
                            else -> "Cancel"
                        }
                    )
                }
            }
        ) { DatePicker(state = pickerState) }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = {
                Text(
                    when (language) {
                        DisplayLanguage.MYANMAR_BILINGUAL -> "မှတ်စုအသစ် ထည့်ရန်"
                        DisplayLanguage.PAO_ONLY -> "သော့ꩻမှတ်စုအသစ်"
                        DisplayLanguage.THAI -> "เพิ่มบันทึกใหม่"
                        DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Add Note"
                    }
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        val fmtLocale = if (language == DisplayLanguage.THAI) Locale("th", "TH") else Locale.ENGLISH
                        Text(noteDate.format(DateTimeFormatter.ofPattern("dd MMM yyyy", fmtLocale)))
                    }
                    OutlinedTextField(
                        value = noteTitle,
                        onValueChange = { noteTitle = it },
                        label = {
                            Text(
                                when (language) {
                                    DisplayLanguage.MYANMAR_BILINGUAL -> "ခေါင်းစဉ်"
                                    DisplayLanguage.PAO_ONLY -> "ခေါင်ꩻစဲဉ်ႏ"
                                    DisplayLanguage.THAI -> "หัวข้อ"
                                    DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Title"
                                }
                            )
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = noteContent,
                        onValueChange = { noteContent = it },
                        label = {
                            Text(
                                when (language) {
                                    DisplayLanguage.MYANMAR_BILINGUAL -> "အကြောင်းအရာ"
                                    DisplayLanguage.PAO_ONLY -> "အကျောင်ꩻခရာႏ"
                                    DisplayLanguage.THAI -> "รายละเอียด"
                                    DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Details"
                                }
                            )
                        },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onAddNote(noteDate, noteTitle, noteContent)
                    noteTitle = ""
                    noteContent = ""
                    showAddDialog = false
                }) {
                    Text(
                        when (language) {
                            DisplayLanguage.MYANMAR_BILINGUAL -> "သိမ်းမည်"
                            DisplayLanguage.PAO_ONLY -> "သိမ်ꩻ"
                            DisplayLanguage.THAI -> "บันทึก"
                            DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Save"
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

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            SecondaryTopBar(
                title = when (language) {
                    DisplayLanguage.MYANMAR_BILINGUAL -> "ကိုယ်ပိုင်မှတ်စုများ"
                    DisplayLanguage.PAO_ONLY -> "နမ်းတုဲင်မှတ်စု"
                    DisplayLanguage.THAI -> "บันทึกส่วนตัว"
                    DisplayLanguage.ENGLISH -> "Personal Notes"
                    DisplayLanguage.PAO_BILINGUAL -> "နမ်းတုဲင်မှတ်စု (Notes)"
                },
                onBack = onBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                modifier = Modifier.testTag("add_note_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add note")
            }
        }
    ) { padding ->
        if (notes.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.NoteAlt,
                        contentDescription = null,
                        modifier = Modifier.size(56.dp),
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = when (language) {
                            DisplayLanguage.MYANMAR_BILINGUAL -> "မှတ်စုများ မရှိသေးပါ — + ခလုတ်ကိုနှိပ်၍ ထည့်နိုင်ပါသည်။"
                            DisplayLanguage.PAO_ONLY -> "မှတ်စုအဲဉ်ထဝ်းဒွိုန်း — နျꩻ + ခလုတ်တဲင် သော့ꩻလꩻ။"
                            DisplayLanguage.THAI -> "ยังไม่มีบันทึก — แตะ + เพื่อเพิ่มบันทึก"
                            DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "No personal notes yet. Tap + to add a reminder."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(notes, key = { it.id }) { note ->
                    val parsedDate = runCatching { LocalDate.parse(note.dateIso) }.getOrNull()
                    Sculpted3DCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = parsedDate != null) {
                                parsedDate?.let(onJumpToDate)
                            },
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
                                Text(
                                    text = note.dateIso,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = note.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                if (note.content.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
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
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ThemeGalleryScreen(
    preferences: UserPreferences,
    onSelectPreset: (ThemeBackgroundPreset) -> Unit,
    onPickCustomPhoto: (android.net.Uri) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val language = preferences.language

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPickCustomPhoto(uri)
        }
    }

    val customBitmap = remember(preferences.customBackgroundPath) {
        if (preferences.customBackgroundPath.isNotBlank() && File(preferences.customBackgroundPath).exists()) {
            BitmapFactory.decodeFile(preferences.customBackgroundPath)?.asImageBitmap()
        } else {
            null
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SecondaryTopBar(
            title = when (language) {
                DisplayLanguage.MYANMAR_BILINGUAL -> "Theme ပြောင်းရန်"
                DisplayLanguage.PAO_ONLY -> "ပွိုင်ႏဖျင် Theme"
                DisplayLanguage.THAI -> "ธีมและภาพพื้นหลัง"
                DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Themes & Background"
            },
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Sculpted3DCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                depth = 5.dp,
                elevation = 10.dp
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (preferences.themeBackground == ThemeBackgroundPreset.CUSTOM_PHOTO && customBitmap != null) {
                        Image(
                            bitmap = customBitmap,
                            contentDescription = "Custom theme background",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(themePresetBrush(preferences.themeBackground))
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.28f))
                            .padding(16.dp),
                        contentAlignment = Alignment.BottomStart
                    ) {
                        Column {
                            Text(
                                text = when (language) {
                                    DisplayLanguage.THAI -> "ปฏิทินปะโอ • Pa'O Calendar"
                                    DisplayLanguage.MYANMAR_BILINGUAL -> "ပအိုဝ်းပြက္ခဒိန် • Pa'O Calendar"
                                    else -> "ပအိုဝ်ႏပြက္ခဒိန် • Pa'O Calendar"
                                },
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when (language) {
                                    DisplayLanguage.THAI -> preferences.themeBackground.labelTh
                                    DisplayLanguage.MYANMAR_BILINGUAL -> preferences.themeBackground.labelMm
                                    DisplayLanguage.PAO_ONLY -> preferences.themeBackground.labelPao
                                    DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> preferences.themeBackground.labelEn
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = FullMoonGold
                            )
                        }
                    }
                }
            }

            Button(
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("pick_gallery_theme_button")
            ) {
                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = when (language) {
                        DisplayLanguage.MYANMAR_BILINGUAL -> "ဖုန်းထဲမှ ပုံရွေးမည်"
                        DisplayLanguage.PAO_ONLY -> "လွိုက်ရွေꩻပုံႏ ဖုန်းကို"
                        DisplayLanguage.THAI -> "เลือกรูปภาพจากเครื่อง"
                        DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Choose Background Photo from Phone"
                    }
                )
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(ThemeBackgroundPreset.entries.filter { it != ThemeBackgroundPreset.CUSTOM_PHOTO }) { preset ->
                    val selected = preferences.themeBackground == preset
                    Sculpted3DCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(106.dp)
                            .border(
                                width = if (selected) 2.5.dp else 0.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable { onSelectPreset(preset) },
                        depth = 4.dp,
                        elevation = 8.dp
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(themePresetBrush(preset))
                                .padding(12.dp)
                        ) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Selected",
                                    tint = Color.White,
                                    modifier = Modifier.align(Alignment.TopEnd)
                                )
                            }
                            Column(modifier = Modifier.align(Alignment.BottomStart)) {
                                Text(
                                    text = when (language) {
                                        DisplayLanguage.MYANMAR_BILINGUAL -> preset.labelMm
                                        DisplayLanguage.THAI -> preset.labelTh
                                        DisplayLanguage.ENGLISH -> preset.labelEn
                                        DisplayLanguage.PAO_ONLY, DisplayLanguage.PAO_BILINGUAL -> preset.labelPao
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = preset.labelEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

fun themePresetBrush(preset: ThemeBackgroundPreset): Brush = when (preset) {
    ThemeBackgroundPreset.DEFAULT -> Brush.linearGradient(
        listOf(Color(0xFF1F4D36), Color(0xFF123022))
    )
    ThemeBackgroundPreset.EMERALD_PEAK -> Brush.linearGradient(
        listOf(Color(0xFF0A6C42), Color(0xFF073A26))
    )
    ThemeBackgroundPreset.NIGHT_INDIGO -> Brush.linearGradient(
        listOf(Color(0xFF1D2951), Color(0xFF0D1326))
    )
    ThemeBackgroundPreset.ROYAL_GOLD -> Brush.linearGradient(
        listOf(Color(0xFF8C5B0A), Color(0xFF472C04))
    )
    ThemeBackgroundPreset.SUNRISE_CRIMSON -> Brush.linearGradient(
        listOf(Color(0xFF8E1F28), Color(0xFF420D14))
    )
    ThemeBackgroundPreset.CUSTOM_PHOTO -> Brush.linearGradient(
        listOf(Color(0xFF1F4D36), Color(0xFF123022))
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgeCalculatorScreen(
    preferences: UserPreferences,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val language = preferences.language
    val numerals = preferences.numeralStyle
    var birthDate by remember { mutableStateOf(LocalDate.of(2000, 1, 1)) }
    var showPicker by remember { mutableStateOf(false) }

    if (showPicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = birthDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        birthDate = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                    }
                    showPicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showPicker = false }) { Text("Cancel") } }
        ) { DatePicker(state = pickerState) }
    }

    val age = remember(birthDate) { PaOAstrologyEngine.calculateAge(birthDate) }
    val weekdayName = PaOCalendarEngine.getWeekdayName(age.birthWeekday, language)

    Column(modifier = Modifier.fillMaxSize()) {
        SecondaryTopBar(
            title = when (language) {
                DisplayLanguage.MYANMAR_BILINGUAL -> "အသက်တွက်ချက်ခြင်း"
                DisplayLanguage.PAO_ONLY -> "တွက်ချက်အသက်"
                DisplayLanguage.THAI -> "คำนวณอายุ"
                DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Age Calculator"
            },
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Sculpted3DCard(modifier = Modifier.fillMaxWidth(), depth = 5.dp, elevation = 10.dp) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Glossy3DIconBadge(
                            icon = Icons.Rounded.Cake,
                            contentDescription = null,
                            size = 34.dp,
                            topColor = Color(0xFFD6543A),
                            bottomColor = Color(0xFF9C2E19)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Extruded3DText(
                            text = when (language) {
                                DisplayLanguage.MYANMAR_BILINGUAL -> "မွေးသက္ကရာဇ် ရွေးပါ"
                                DisplayLanguage.PAO_ONLY -> "လွိုက်ရွေꩻမွူးနီꩻလွူး"
                                DisplayLanguage.THAI -> "เลือกวันเดือนปีเกิด"
                                DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Select Birth Date"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            depthDp = 1.dp
                        )
                    }
                    OutlinedButton(
                        onClick = { showPicker = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        val bFmtLocale = if (language == DisplayLanguage.THAI) Locale("th", "TH") else Locale.ENGLISH
                        Text(birthDate.format(DateTimeFormatter.ofPattern("dd MMMM yyyy", bFmtLocale)))
                    }

                    val y = PaOCalendarEngine.formatDigits(age.years, numerals)
                    val m = PaOCalendarEngine.formatDigits(age.months, numerals)
                    val d = PaOCalendarEngine.formatDigits(age.days, numerals)
                    val daysTotal = PaOCalendarEngine.formatDigits(age.totalDaysLived.toInt(), numerals)
                    val nextBday = PaOCalendarEngine.formatDigits(age.daysUntilNextBirthday.toInt(), numerals)

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Extruded3DText(
                                text = when (language) {
                                    DisplayLanguage.MYANMAR_BILINGUAL -> "အသက်: $y နှစ်၊ $m လ၊ $d ရက်"
                                    DisplayLanguage.THAI -> "อายุ: ${age.years} ปี ${age.months} เดือน ${age.days} วัน"
                                    DisplayLanguage.ENGLISH -> "Age: ${age.years} yrs, ${age.months} mos, ${age.days} days"
                                    DisplayLanguage.PAO_ONLY, DisplayLanguage.PAO_BILINGUAL -> "အသက်: $y နေင်ႏ၊ $m လာ၊ $d နီꩻ"
                                },
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                depthDp = 1.5.dp
                            )
                            Text(
                                text = when (language) {
                                    DisplayLanguage.THAI -> "วันเกิด: $weekdayName"
                                    DisplayLanguage.ENGLISH -> "Birth Day: $weekdayName"
                                    else -> "မွေးနံ / Birth Day: $weekdayName"
                                },
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = when (language) {
                                    DisplayLanguage.THAI -> "มีชีวิตผ่านมาแล้ว: ${age.totalDaysLived} วัน"
                                    DisplayLanguage.ENGLISH -> "Total Days Lived: ${age.totalDaysLived} days"
                                    else -> "Total Days Lived: $daysTotal days"
                                },
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = when (language) {
                                    DisplayLanguage.THAI -> "อีก ${age.daysUntilNextBirthday} วันถึงวันเกิดถัดไป"
                                    DisplayLanguage.ENGLISH -> "Next Birthday in: ${age.daysUntilNextBirthday} days"
                                    else -> "Next Birthday in: $nextBday days"
                                },
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AuspiciousTimesScreen(
    preferences: UserPreferences,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val language = preferences.language
    val todayWeekday = PaOCalendarEngine.localDateToPaOLunarDate(LocalDate.now()).weekday
    var selectedWeekday by remember { mutableIntStateOf(todayWeekday) }
    val weekdayOrder = listOf(1, 2, 3, 4, 5, 6, 0)
    val slots = remember(selectedWeekday) { PaOAstrologyEngine.getAuspiciousHoursForWeekday(selectedWeekday) }

    Column(modifier = Modifier.fillMaxSize()) {
        SecondaryTopBar(
            title = when (language) {
                DisplayLanguage.MYANMAR_BILINGUAL -> "မင်္ဂလာအချိန်များ"
                DisplayLanguage.PAO_ONLY -> "မင်္ဂလာႏအခါႏ"
                DisplayLanguage.THAI -> "ฤกษ์งามยามดี"
                DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Auspicious Times"
            },
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                weekdayOrder.forEach { wd ->
                    val sundayIdx = if (wd == 0) 6 else wd - 1
                    FilterChip(
                        selected = selectedWeekday == wd,
                        onClick = { selectedWeekday = wd },
                        label = {
                            Text(
                                text = PaOCalendarEngine.getWeekdayShort(sundayIdx, language),
                                maxLines = 1
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            slots.forEach { slot ->
                Sculpted3DCard(modifier = Modifier.fillMaxWidth(), depth = 4.dp, elevation = 8.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Glossy3DIconBadge(
                                icon = Icons.Rounded.Schedule,
                                contentDescription = null,
                                size = 34.dp,
                                topColor = if (slot.isBest) Color(0xFF147D73) else Color(0xFF3E64B5),
                                bottomColor = if (slot.isBest) Color(0xFF0A4D46) else Color(0xFF233E7D)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Extruded3DText(
                                    text = slot.timeRange,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    depthDp = 1.dp
                                )
                                Text(
                                    text = when (language) {
                                        DisplayLanguage.MYANMAR_BILINGUAL -> slot.labelMm
                                        DisplayLanguage.THAI -> slot.labelTh
                                        DisplayLanguage.ENGLISH -> slot.labelEn
                                        DisplayLanguage.PAO_ONLY, DisplayLanguage.PAO_BILINGUAL -> slot.labelPao
                                    },
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                if (language == DisplayLanguage.MYANMAR_BILINGUAL || language == DisplayLanguage.PAO_BILINGUAL) {
                                    Text(
                                        text = slot.labelEn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        if (slot.isBest) {
                            Surface(
                                shape = CircleShape,
                                color = SabbathTeal.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = if (language == DisplayLanguage.THAI) "★ ฤกษ์ดี" else "★ Best",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SabbathTeal,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ThetYaukScreen(
    preferences: UserPreferences,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val language = preferences.language
    val numerals = preferences.numeralStyle
    var birthWeekday by remember { mutableIntStateOf(1) }
    var age by remember { mutableIntStateOf(25) }
    val weekdayOrder = listOf(1, 2, 3, 4, 5, 6, 0)
    val result = remember(birthWeekday, age) { PaOAstrologyEngine.calculateThetYauk(birthWeekday, age) }

    Column(modifier = Modifier.fillMaxSize()) {
        SecondaryTopBar(
            title = when (language) {
                DisplayLanguage.MYANMAR_BILINGUAL -> "သက်ရောက်"
                DisplayLanguage.PAO_ONLY -> "သက်ရောက်"
                DisplayLanguage.THAI -> "ทักษา / ดวงชะตาตามอายุ"
                DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Thet Yauk Astrology"
            },
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Sculpted3DCard(modifier = Modifier.fillMaxWidth(), depth = 4.dp, elevation = 8.dp) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = when (language) {
                            DisplayLanguage.MYANMAR_BILINGUAL -> "မွေးနံ ရွေးချယ်ပါ"
                            DisplayLanguage.PAO_ONLY -> "လွိုက်ရွေꩻမွူးနီꩻလွူး"
                            DisplayLanguage.THAI -> "เลือกวันเกิด"
                            DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Select Birth Weekday"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        weekdayOrder.forEach { wd ->
                            val sundayIdx = if (wd == 0) 6 else wd - 1
                            FilterChip(
                                selected = birthWeekday == wd,
                                onClick = { birthWeekday = wd },
                                label = { Text(PaOCalendarEngine.getWeekdayShort(sundayIdx, language), maxLines = 1) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Extruded3DText(
                        text = when (language) {
                            DisplayLanguage.MYANMAR_BILINGUAL -> "အသက်: ${PaOCalendarEngine.formatDigits(age, numerals)}"
                            DisplayLanguage.THAI -> "อายุ: $age ปี"
                            DisplayLanguage.ENGLISH -> "Age: $age"
                            DisplayLanguage.PAO_ONLY, DisplayLanguage.PAO_BILINGUAL -> "အသက် / Age: ${PaOCalendarEngine.formatDigits(age, numerals)}"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        depthDp = 1.dp
                    )
                    Slider(
                        value = age.toFloat(),
                        onValueChange = { age = it.toInt().coerceIn(1, 100) },
                        valueRange = 1f..100f
                    )
                }
            }

            Sculpted3DCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                depth = 5.dp,
                elevation = 10.dp
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Glossy3DIconBadge(
                            icon = Icons.Rounded.Stars,
                            contentDescription = null,
                            size = 36.dp,
                            topColor = Color(0xFFE79D1B),
                            bottomColor = Color(0xFFB36D04)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Extruded3DText(
                            text = when (language) {
                                DisplayLanguage.MYANMAR_BILINGUAL -> "${result.planetMm} သက်ရောက်"
                                DisplayLanguage.THAI -> "พระเสวยอายุ: ${result.planetTh}"
                                DisplayLanguage.ENGLISH -> "${result.planetEn} Cycle"
                                DisplayLanguage.PAO_ONLY, DisplayLanguage.PAO_BILINGUAL -> "${result.planetPao} သက်ရောက်"
                            },
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            depthDp = 1.4.dp
                        )
                    }
                    Text(
                        text = when (language) {
                            DisplayLanguage.THAI -> "ทิศประจำดวง: ${result.directionTh}"
                            DisplayLanguage.MYANMAR_BILINGUAL -> "${result.planetEn} • အရပ်မျက်နှာ: ${result.directionMm}"
                            DisplayLanguage.ENGLISH -> "${result.planetEn} • Direction: ${result.directionMm}"
                            DisplayLanguage.PAO_ONLY, DisplayLanguage.PAO_BILINGUAL -> "${result.planetEn} • Direction: ${result.directionPao}"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = when (language) {
                            DisplayLanguage.PAO_ONLY -> result.outlookPao
                            DisplayLanguage.MYANMAR_BILINGUAL -> "${result.outlookMm}\n${result.outlookEn}"
                            DisplayLanguage.PAO_BILINGUAL -> "${result.outlookPao}\n${result.outlookEn}"
                            DisplayLanguage.THAI -> result.outlookTh
                            DisplayLanguage.ENGLISH -> result.outlookEn
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
fun AboutAppScreen(
    language: DisplayLanguage = DisplayLanguage.PAO_BILINGUAL,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize()) {
        SecondaryTopBar(
            title = when (language) {
                DisplayLanguage.MYANMAR_BILINGUAL -> "အကြောင်းအရာ"
                DisplayLanguage.PAO_ONLY -> "အကျောင်ꩻခရာႏ"
                DisplayLanguage.THAI -> "เกี่ยวกับแอป"
                DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "About"
            },
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Sculpted3DCard(modifier = Modifier.fillMaxWidth(), depth = 5.dp, elevation = 10.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_pao_flag_icon),
                        contentDescription = "Pa'O Calendar Icon",
                        modifier = Modifier
                            .size(84.dp)
                            .clip(RoundedCornerShape(20.dp))
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = when (language) {
                            DisplayLanguage.THAI -> "ปฏิทินปะโอ • Pa'O Calendar"
                            DisplayLanguage.MYANMAR_BILINGUAL -> "ပအိုဝ်းပြက္ခဒိန် • Pa'O Calendar"
                            else -> "ပအိုဝ်ႏပြက္ခဒိန် • Pa'O Calendar"
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (language == DisplayLanguage.THAI) {
                            "เวอร์ชัน ${BuildConfig.VERSION_NAME} (Build #${BuildConfig.APP_BUILD_NUMBER}) • ปฏิทินออฟไลน์"
                        } else {
                            "Version ${BuildConfig.VERSION_NAME} (Build #${BuildConfig.APP_BUILD_NUMBER}) • Offline Calendar"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = when (language) {
                            DisplayLanguage.THAI -> "ปฏิทินจันทรคติปะโอ-พม่าแบบดั้งเดิม ใช้งานปฏิทินแบบออฟไลน์ได้เต็มรูปแบบ รองรับ 4 ภาษา และมีแบนเนอร์โฆษณา Google AdMob เพื่อสนับสนุนการพัฒนา"
                            DisplayLanguage.MYANMAR_BILINGUAL -> "မြန်မာနှင့် ပအိုဝ်းရိုးရာပြက္ခဒိန်ကို အင်တာနက်မလိုဘဲ အခမဲ့ အသုံးပြုနိုင်ပါသည်။ ဖွံ့ဖြိုးတိုးတက်မှု ပံ့ပိုးရန် အင်တာနက်ရှိချိန်တွင် အောက်ခြေ Banner ကြော်ငြာ ပြသပါသည်။"
                            else -> "Traditional Pa'O lunisolar calendar powered by Thandeikta astronomical calculations. All calendar features work offline, supported by a lightweight Google AdMob bottom banner when online."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            var showUpdateDialog by remember { mutableStateOf(false) }
            if (showUpdateDialog) {
                AppUpdateDialog(
                    language = language,
                    onDismiss = { showUpdateDialog = false }
                )
            }

            Button(
                onClick = { showUpdateDialog = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF147A46),
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("about_update_app_button")
            ) {
                Icon(Icons.Rounded.SystemUpdate, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    when (language) {
                        DisplayLanguage.MYANMAR_BILINGUAL -> "Pa'O Calendar Update (ဗားရှင်းအသစ်စစ်ရန်)"
                        DisplayLanguage.PAO_ONLY -> "Pa'O Calendar Update (စစ်ဆေꩻဗားသျှင်းအသစ်)"
                        DisplayLanguage.THAI -> "อัปเดต Pa'O Calendar"
                        DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Pa'O Calendar Update"
                    }
                )
            }

            Button(
                onClick = { AppShareUtils.shareToFacebook(context, language) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF1877F2),
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Rounded.Public, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    when (language) {
                        DisplayLanguage.MYANMAR_BILINGUAL -> "ဖေ့ဘုတ်ပေါ် မျှဝေမည် (Facebook)"
                        DisplayLanguage.PAO_ONLY -> "မျှဝေဖေႏ ဖေ့ဘုတ်လောင်း (Facebook)"
                        DisplayLanguage.THAI -> "แชร์ไปยัง Facebook"
                        DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Share on Facebook"
                    }
                )
            }

            FilledTonalButton(
                onClick = { AppShareUtils.shareDownloadLink(context, language) },
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Rounded.Link, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    when (language) {
                        DisplayLanguage.MYANMAR_BILINGUAL -> "အခြား App သို့ ပို့မည် (Messenger / Chat)"
                        DisplayLanguage.PAO_ONLY -> "ပို့ဖေႏ ဒေါင်းလုဒ်လင့်ခ် (Messenger / Chat)"
                        DisplayLanguage.THAI -> "แชร์ลิงก์ให้เพื่อน (Messenger / Line)"
                        DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Share Download Link (All Apps)"
                    }
                )
            }

            OutlinedButton(
                onClick = { AppShareUtils.copyDownloadLink(context, language) },
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    when (language) {
                        DisplayLanguage.MYANMAR_BILINGUAL -> "လင့်ခ်ကူးယူမည် (Copy Link)"
                        DisplayLanguage.PAO_ONLY -> "ကူꩻယူႏလင့်ခ် (Copy Link)"
                        DisplayLanguage.THAI -> "คัดลอกลิงก์ดาวน์โหลด"
                        DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Copy Download Link"
                    }
                )
            }

            FilledTonalButton(
                onClick = { AppShareUtils.shareApkFile(context) },
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Rounded.FileUpload, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    when (language) {
                        DisplayLanguage.MYANMAR_BILINGUAL -> "APK ဖိုင်တိုက်ရိုက် ပို့မည် (Telegram / Bluetooth)"
                        DisplayLanguage.PAO_ONLY -> "ပို့ဖေႏ APK ဖိုင် (Telegram / Bluetooth)"
                        DisplayLanguage.THAI -> "ส่งไฟล์ APK โดยตรง (Telegram / Bluetooth)"
                        DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Share APK File (Telegram / Bluetooth)"
                    }
                )
            }

            OutlinedButton(
                onClick = { AppShareUtils.contactDeveloper(context) },
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("about_contact_email_button")
            ) {
                Icon(Icons.Rounded.Email, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Email: ${AppShareUtils.DEVELOPER_EMAIL}")
            }

            OutlinedButton(
                onClick = { AppShareUtils.openDeveloperFacebook(context) },
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("about_contact_facebook_button")
            ) {
                Icon(
                    Icons.Rounded.Public,
                    contentDescription = null,
                    tint = Color(0xFF1877F2)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    when (language) {
                        DisplayLanguage.MYANMAR_BILINGUAL -> "Facebook မှ ဆက်သွယ်ရန်"
                        DisplayLanguage.PAO_ONLY -> "ဆက်သွယ်ႏ Facebook ကို"
                        DisplayLanguage.THAI -> "ติดต่อผ่าน Facebook"
                        DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Contact on Facebook"
                    }
                )
            }
        }
    }
}
