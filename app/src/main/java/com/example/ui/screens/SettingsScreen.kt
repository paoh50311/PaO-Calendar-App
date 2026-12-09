package com.example.ui.screens

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.model.DisplayLanguage
import com.example.model.NumeralStyle
import com.example.model.ThemePreference
import com.example.model.UserPreferences
import com.example.notifications.ReminderScheduler
import com.example.ui.components.AppUpdateDialog
import com.example.ui.components.Extruded3DText
import com.example.ui.components.Glossy3DIconBadge
import com.example.ui.components.Sculpted3DCard
import com.example.util.AppShareUtils
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    onSelectLanguage: (DisplayLanguage) -> Unit,
    onSelectNumeralStyle: (NumeralStyle) -> Unit,
    onToggleAlmanac: (Boolean) -> Unit,
    onSelectTheme: (ThemePreference) -> Unit,
    onChangeFontScale: (Float) -> Unit,
    onOpenThemeGallery: () -> Unit,
    onToggleSabbathReminder: (Boolean) -> Unit,
    onToggleHolidayReminder: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val language = preferences.language
    var pendingReminderKind by remember { mutableStateOf<String?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val pending = pendingReminderKind
        pendingReminderKind = null
        if (granted) {
            when (pending) {
                "sabbath" -> onToggleSabbathReminder(true)
                "holiday" -> onToggleHolidayReminder(true)
            }
        } else {
            Toast.makeText(
                context,
                when (language) {
                    DisplayLanguage.MYANMAR_BILINGUAL -> "အသိပေးချက်ပြသရန် ခွင့်ပြုချက် လိုအပ်ပါသည်"
                    DisplayLanguage.THAI -> "กรุณาอนุญาตการแจ้งเตือนเพื่อรับการเตือนรายวัน"
                    else -> "Notification permission is needed for daily reminders"
                },
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun requestReminderToggle(kind: String, enabled: Boolean) {
        if (!enabled) {
            if (kind == "sabbath") onToggleSabbathReminder(false) else onToggleHolidayReminder(false)
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !ReminderScheduler.hasNotificationPermission(context)
        ) {
            pendingReminderKind = kind
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            if (kind == "sabbath") onToggleSabbathReminder(true) else onToggleHolidayReminder(true)
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Sculpted3DCard(
                modifier = Modifier.fillMaxWidth(),
                depth = 4.dp,
                elevation = 8.dp
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Extruded3DText(
                        text = when (language) {
                            DisplayLanguage.MYANMAR_BILINGUAL -> "ဆက်တင်များ"
                            DisplayLanguage.PAO_ONLY -> "အွဉ်ႏတိန်ႏချက်"
                            DisplayLanguage.THAI -> "การตั้งค่า"
                            DisplayLanguage.ENGLISH -> "Settings"
                            DisplayLanguage.PAO_BILINGUAL -> "အွဉ်ႏတိန်ႏချက် (Settings)"
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        depthDp = 1.4.dp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = when (language) {
                            DisplayLanguage.PAO_ONLY -> "လွိုက်ရွေꩻ ဘာႏသာႏ၊ Theme၊ စာလုံးအရွယ်ႏတွမ်ႏ အသိပေးချက်"
                            DisplayLanguage.MYANMAR_BILINGUAL -> "ဘာသာစကား၊ Theme၊ စာလုံးအရွယ်နှင့် သတိပေးချက်များ"
                            DisplayLanguage.THAI -> "ภาษา ธีม ขนาดตัวอักษร การแจ้งเตือน และการแชร์"
                            DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Themes, font size, reminders, language, numerals & sharing"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Theme, Dark Mode & Phone Photo Background
            SettingsSectionCard3D(
                icon = Icons.Rounded.Palette,
                title = when (language) {
                    DisplayLanguage.MYANMAR_BILINGUAL -> "အသွင်အပြင်နှင့် နောက်ခံပုံ (Theme)"
                    DisplayLanguage.PAO_ONLY -> "Theme တွမ်ႏ နောက်ခံပုံႏ"
                    DisplayLanguage.THAI -> "ธีมและภาพพื้นหลัง"
                    DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Theme & Background"
                }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val next = if (preferences.themePreference == ThemePreference.DARK) {
                                ThemePreference.LIGHT
                            } else {
                                ThemePreference.DARK
                            }
                            onSelectTheme(next)
                        }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Rounded.DarkMode,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = when (language) {
                                    DisplayLanguage.MYANMAR_BILINGUAL -> "အမှောင်စနစ် (Dark Mode)"
                                    DisplayLanguage.THAI -> "โหมดมืด (Dark Mode)"
                                    else -> "Dark Mode"
                                },
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = preferences.themePreference.labelEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = preferences.themePreference == ThemePreference.DARK,
                        onCheckedChange = { isDark ->
                            onSelectTheme(if (isDark) ThemePreference.DARK else ThemePreference.LIGHT)
                        },
                        modifier = Modifier.testTag("setting_dark_mode_switch")
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                ThemePreference.entries.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectTheme(option) }
                            .padding(vertical = 4.dp)
                            .testTag("setting_theme_${option.name}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = preferences.themePreference == option,
                            onClick = { onSelectTheme(option) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(text = option.labelPao, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = option.labelEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                )

                FilledTonalButton(
                    onClick = onOpenThemeGallery,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("setting_open_theme_gallery")
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (language) {
                            DisplayLanguage.MYANMAR_BILINGUAL -> "Theme & ဖုန်းပုံနောက်ခံ (${preferences.themeBackground.labelMm})"
                            DisplayLanguage.THAI -> "ธีมและภาพพื้นหลัง (${preferences.themeBackground.labelTh})"
                            else -> "Theme & Photo Background (${preferences.themeBackground.labelEn})"
                        },
                        modifier = Modifier.weight(1f)
                    )
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                }
            }

            // Font Size Slider
            SettingsSectionCard3D(
                icon = Icons.Rounded.FormatSize,
                title = when (language) {
                    DisplayLanguage.MYANMAR_BILINGUAL -> "စာလုံးအရွယ်အစား (Font Size)"
                    DisplayLanguage.PAO_ONLY -> "စာလုံးအရွယ်ႏ (Font Size)"
                    DisplayLanguage.THAI -> "ขนาดตัวอักษร (Font Size)"
                    DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Font Size"
                }
            ) {
                val pct = (preferences.fontScale * 100f).roundToInt()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Extruded3DText(
                        text = when (language) {
                            DisplayLanguage.MYANMAR_BILINGUAL -> "လက်ရှိအရွယ်အစား: $pct%"
                            DisplayLanguage.THAI -> "ขนาดปัจจุบัน: $pct%"
                            else -> "Current Scale: $pct%"
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        depthDp = 1.dp
                    )
                    if (pct != 100) {
                        TextButton(onClick = { onChangeFontScale(1.0f) }) {
                            Text("Reset 100%")
                        }
                    }
                }
                Slider(
                    value = preferences.fontScale,
                    onValueChange = onChangeFontScale,
                    valueRange = 0.85f..1.25f,
                    steps = 7,
                    modifier = Modifier.testTag("setting_font_scale_slider")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = when (language) {
                            DisplayLanguage.THAI -> "เล็ก (85%)"
                            DisplayLanguage.ENGLISH -> "Small (85%)"
                            else -> "သေး (85%)"
                        },
                        style = MaterialTheme.typography.labelSmall
                    )
                    Text(
                        text = when (language) {
                            DisplayLanguage.THAI -> "ปกติ (100%)"
                            DisplayLanguage.ENGLISH -> "Normal (100%)"
                            else -> "ပုံမှန် (100%)"
                        },
                        style = MaterialTheme.typography.labelSmall
                    )
                    Text(
                        text = when (language) {
                            DisplayLanguage.THAI -> "ใหญ่ (125%)"
                            DisplayLanguage.ENGLISH -> "Large (125%)"
                            else -> "ကြီး (125%)"
                        },
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            // Notifications (Sabbath & Holiday Reminders)
            SettingsSectionCard3D(
                icon = Icons.Rounded.NotificationsActive,
                title = when (language) {
                    DisplayLanguage.MYANMAR_BILINGUAL -> "နေ့ထူး/ဥပုသ် အသိပေးချက်များ"
                    DisplayLanguage.PAO_ONLY -> "ဥပုသ်နီꩻတွမ်ႏ မွူးနီꩻထူꩻ အသိပေးချက်"
                    DisplayLanguage.THAI -> "แจ้งเตือนวันพระและวันหยุด"
                    DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Sabbath & Holiday Reminders"
                }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { requestReminderToggle("sabbath", !preferences.sabbathReminderEnabled) }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when (language) {
                                DisplayLanguage.MYANMAR_BILINGUAL -> "ဥပုသ်နေ့ ကြိုတင်သတိပေးချက်"
                                DisplayLanguage.PAO_ONLY -> "ဥပုသ်နီꩻ သတိပေးချက်"
                                DisplayLanguage.THAI -> "แจ้งเตือนวันพระ (วันโกน & วันพระ)"
                                DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Uposatha Sabbath Reminder"
                            },
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = when (language) {
                                DisplayLanguage.MYANMAR_BILINGUAL -> "အဖိတ်နေ့နှင့် ဥပုသ်နေ့များတွင် နံနက် ၇:၃၀ အသိပေးမည်"
                                DisplayLanguage.THAI -> "แจ้งเตือนเวลา 07:30 น. ในวันโกนและวันพระ"
                                else -> "Notifies on Sabbath Eve & Sabbath Days (7:30 AM)"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = preferences.sabbathReminderEnabled,
                        onCheckedChange = { requestReminderToggle("sabbath", it) },
                        modifier = Modifier.testTag("setting_sabbath_reminder_switch")
                    )
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 6.dp),
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { requestReminderToggle("holiday", !preferences.holidayReminderEnabled) }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when (language) {
                                DisplayLanguage.MYANMAR_BILINGUAL -> "ရုံးပိတ်ရက်နှင့် ပွဲတော်နေ့ သတိပေးချက်"
                                DisplayLanguage.PAO_ONLY -> "ပွယ်ꩻတန်တွမ်ႏ ရုံးပိတ်ရက် သတိပေးချက်"
                                DisplayLanguage.THAI -> "แจ้งเตือนวันสำคัญและวันหยุด"
                                DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Public & Pa'O Holiday Reminder"
                            },
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = when (language) {
                                DisplayLanguage.MYANMAR_BILINGUAL -> "ပအိုဝ်းအမျိုးသားနေ့နှင့် အများပြည်သူရုံးပိတ်ရက်များ အသိပေးမည်"
                                DisplayLanguage.THAI -> "แจ้งเตือนวันชาติปะโอและวันหยุดนักขัตฤกษ์"
                                else -> "Notifies for Pa'O National Day & public holidays"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = preferences.holidayReminderEnabled,
                        onCheckedChange = { requestReminderToggle("holiday", it) },
                        modifier = Modifier.testTag("setting_holiday_reminder_switch")
                    )
                }
            }

            SettingsSectionCard3D(
                icon = Icons.Rounded.Language,
                title = when (language) {
                    DisplayLanguage.PAO_ONLY -> "ဘာႏသာႏငဝ်းငွါ (မြန်မာ • ပအိုဝ်ႏ • ไทย • EN)"
                    DisplayLanguage.MYANMAR_BILINGUAL -> "ဘာသာစကား (မြန်မာ • ပအိုဝ်း • ထိုင်း • English)"
                    DisplayLanguage.THAI -> "ภาษาที่แสดง (พม่า • ปะโอ • ไทย • อังกฤษ)"
                    DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Display Language (Myanmar • Pa'O • Thai • English)"
                }
            ) {
                DisplayLanguage.entries.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectLanguage(option) }
                            .padding(vertical = 6.dp)
                            .testTag("setting_lang_${option.name}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = preferences.language == option,
                            onClick = { onSelectLanguage(option) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(text = option.labelPao, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                text = option.labelEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            SettingsSectionCard3D(
                icon = Icons.Rounded.Numbers,
                title = when (language) {
                    DisplayLanguage.PAO_ONLY -> "ဂဏန်ꩻပုံႏစံႏ"
                    DisplayLanguage.MYANMAR_BILINGUAL -> "ဂဏန်းပုံစံ (Numeral Format)"
                    DisplayLanguage.THAI -> "รูปแบบตัวเลข (Numeral Format)"
                    DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Numeral Format"
                }
            ) {
                NumeralStyle.entries.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectNumeralStyle(option) }
                            .padding(vertical = 6.dp)
                            .testTag("setting_numeral_${option.name}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = preferences.numeralStyle == option,
                            onClick = { onSelectNumeralStyle(option) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(text = option.labelPao, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                text = option.labelEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            SettingsSectionCard3D(
                icon = Icons.Rounded.AutoAwesome,
                title = when (language) {
                    DisplayLanguage.PAO_ONLY -> "မွူးနီꩻရာႏသီႏချက်"
                    DisplayLanguage.MYANMAR_BILINGUAL -> "ရက်ရာဇာ / ပြဿဒါး"
                    DisplayLanguage.THAI -> "โหราศาสตร์และฤกษ์มงคล"
                    DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Traditional Almanac"
                }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleAlmanac(!preferences.showAlmanacDetails) }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when (language) {
                                DisplayLanguage.PAO_ONLY -> "ပျꩻ ရက်ရာဇာ / ပြဿဒါး / နဂါးကတူႏ"
                                DisplayLanguage.MYANMAR_BILINGUAL -> "ရက်ရာဇာ / ပြဿဒါး / နဂါးလှည့် ပြသရန်"
                                DisplayLanguage.THAI -> "แสดงวันธงชัย วันโลกาวินาศ และทิศพญานาค"
                                DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Show Yatyaza, Pyathada & Nagahle"
                            },
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = when (language) {
                                DisplayLanguage.PAO_ONLY -> "ဥပုသ်နီꩻတွမ်ႏ မွူးနီꩻဟဝ်/ကုဲင် အချက်အလက်"
                                DisplayLanguage.MYANMAR_BILINGUAL -> "ဥပုသ်နေ့နှင့် နေ့ကောင်း/နေ့ဆိုး အချက်အလက်များ"
                                DisplayLanguage.THAI -> "แสดงวันพระ ฤกษ์มงคล และทิศพญานาคประจำวัน"
                                DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Display Sabbath, auspicious days, and Dragon Head direction"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = preferences.showAlmanacDetails,
                        onCheckedChange = onToggleAlmanac,
                        modifier = Modifier.testTag("setting_almanac_switch")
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

            SettingsSectionCard3D(
                icon = Icons.Rounded.Share,
                title = when (language) {
                    DisplayLanguage.PAO_ONLY -> "Update ၊ မျှဝေ တွမ်ႏ ဆက်သွယ်ႏရန်ႏ"
                    DisplayLanguage.MYANMAR_BILINGUAL -> "Update ၊ မျှဝေရန်နှင့် ဆက်သွယ်ရန်"
                    DisplayLanguage.THAI -> "อัปเดต แชร์แอป และติดต่อผู้พัฒนา"
                    DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Update, Share & Contact"
                }
            ) {
                Button(
                    onClick = { showUpdateDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF147A46),
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("settings_update_app_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = stringResource(R.string.cd_check_update)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (language) {
                            DisplayLanguage.PAO_ONLY -> "Pa'O Calendar Update (စစ်ဆေꩻဗားသျှင်းအသစ်)"
                            DisplayLanguage.MYANMAR_BILINGUAL -> "Pa'O Calendar Update (ဗားရှင်းအသစ်စစ်ရန်)"
                            DisplayLanguage.THAI -> "อัปเดต Pa'O Calendar (ตรวจสอบเวอร์ชันใหม่)"
                            DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Pa'O Calendar Update"
                        }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = { AppShareUtils.shareToFacebook(context, language) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1877F2),
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("settings_share_facebook_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Public,
                        contentDescription = stringResource(R.string.cd_share_app)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (language) {
                            DisplayLanguage.PAO_ONLY -> "မျှဝေဖေႏ ဖေ့ဘုတ်လောင်း (Facebook)"
                            DisplayLanguage.MYANMAR_BILINGUAL -> "ဖေ့ဘုတ်ပေါ် မျှဝေမည် (Facebook)"
                            DisplayLanguage.THAI -> "แชร์ไปยัง Facebook"
                            DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Share on Facebook"
                        }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                FilledTonalButton(
                    onClick = { AppShareUtils.shareDownloadLink(context, language) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("settings_share_link_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Link,
                        contentDescription = stringResource(R.string.cd_share_app)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (language) {
                            DisplayLanguage.PAO_ONLY -> "ပို့ဖေႏ ဒေါင်းလုဒ်လင့်ခ် (Messenger / Chat)"
                            DisplayLanguage.MYANMAR_BILINGUAL -> "အခြား App သို့ ပို့မည် (Messenger / Chat)"
                            DisplayLanguage.THAI -> "แชร์ลิงก์ให้เพื่อน (Messenger / Line)"
                            DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Share Download Link (All Apps)"
                        }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = { AppShareUtils.copyDownloadLink(context, language) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("settings_copy_link_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (language) {
                            DisplayLanguage.PAO_ONLY -> "ကူꩻယူႏလင့်ခ် (Copy Link)"
                            DisplayLanguage.MYANMAR_BILINGUAL -> "လင့်ခ်ကူးယူမည် (Copy Link)"
                            DisplayLanguage.THAI -> "คัดลอกลิงก์ดาวน์โหลด"
                            DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Copy Download Link"
                        }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                FilledTonalButton(
                    onClick = { AppShareUtils.shareApkFile(context) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("settings_share_apk_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FileUpload,
                        contentDescription = stringResource(R.string.cd_share_app)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (language) {
                            DisplayLanguage.PAO_ONLY -> "ပို့ဖေႏ APK ဖိုင် (Telegram / Bluetooth)"
                            DisplayLanguage.MYANMAR_BILINGUAL -> "APK ဖိုင်တိုက်ရိုက် ပို့မည် (Telegram / Bluetooth)"
                            DisplayLanguage.THAI -> "ส่งไฟล์ APK โดยตรง (Telegram / Bluetooth)"
                            DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Share APK File (Telegram / Bluetooth)"
                        }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = { AppShareUtils.contactDeveloper(context) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("settings_contact_email_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Email,
                        contentDescription = stringResource(R.string.cd_contact_developer)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = AppShareUtils.DEVELOPER_EMAIL)
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = { AppShareUtils.openDeveloperFacebook(context) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("settings_contact_facebook_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Public,
                        contentDescription = stringResource(R.string.cd_contact_facebook),
                        tint = Color(0xFF1877F2)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (language) {
                            DisplayLanguage.MYANMAR_BILINGUAL -> "Facebook မှ ဆက်သွယ်ရန်"
                            DisplayLanguage.PAO_ONLY -> "ဆက်သွယ်ႏ Facebook ကို"
                            DisplayLanguage.THAI -> "ติดต่อผ่าน Facebook"
                            DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Contact on Facebook"
                        }
                    )
                }
            }

            Sculpted3DCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                depth = 4.dp,
                elevation = 8.dp
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = when (language) {
                                DisplayLanguage.THAI -> "ปฏิทินปะโอ • Pa'O Calendar"
                                DisplayLanguage.MYANMAR_BILINGUAL -> "ပအိုဝ်းပြက္ခဒိန် • Pa'O Calendar"
                                else -> "ပအိုဝ်ႏပြက္ခဒိန် • Pa'O Calendar"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = when (language) {
                                DisplayLanguage.THAI -> "คำนวณปฏิทินจันทรคติปะโอ ปีอธิกมาส วันพระ มุมมองรายปี บันทึกส่วนตัว และโหราศาสตร์แบบออฟไลน์"
                                DisplayLanguage.MYANMAR_BILINGUAL -> "မြန်မာ/ပအိုဝ်း လဆန်းလဆုတ်၊ ဝါထပ်နှစ်၊ ဥပုသ်ရက်၊ နှစ်စဉ်ပြက္ခဒိန်၊ မှတ်စုနှင့် ဗေဒင်တွက်ချက်မှုများကို အင်တာနက်မလိုဘဲ အသုံးပြုနိုင်သည်။"
                                else -> "Calculates Pa'O lunisolar dates, Watat intercalary years, Uposatha days, yearly view, personal notes, astrology tools, and Pa'O National Day offline using traditional Thandeikta astronomical rules."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Contact: ${AppShareUtils.DEVELOPER_EMAIL}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Version ${BuildConfig.VERSION_NAME} (Build #${BuildConfig.APP_BUILD_NUMBER}) • Offline Calendar",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SettingsSectionCard3D(
    icon: ImageVector,
    title: String,
    content: @Composable () -> Unit
) {
    val (topColor, bottomColor) = when (icon) {
        Icons.Rounded.Palette -> Color(0xFF7B4AC9) to Color(0xFF4F288C)
        Icons.Rounded.FormatSize -> Color(0xFF3E64B5) to Color(0xFF233E7D)
        Icons.Rounded.NotificationsActive -> Color(0xFFE79D1B) to Color(0xFFB36D04)
        Icons.Rounded.Language -> Color(0xFF1F7A4D) to Color(0xFF0E492C)
        Icons.Rounded.Numbers -> Color(0xFFD6543A) to Color(0xFF9C2E19)
        Icons.Rounded.AutoAwesome -> Color(0xFF147D73) to Color(0xFF0A4D46)
        else -> Color(0xFFC24D33) to Color(0xFF832A16)
    }

    Sculpted3DCard(
        modifier = Modifier.fillMaxWidth(),
        depth = 4.dp,
        elevation = 8.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Glossy3DIconBadge(
                    icon = icon,
                    contentDescription = null,
                    size = 34.dp,
                    topColor = topColor,
                    bottomColor = bottomColor,
                    lipColor = Color.Black.copy(alpha = 0.34f)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Extruded3DText(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    depthDp = 1.dp
                )
            }
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
            )
            content()
        }
    }
}
