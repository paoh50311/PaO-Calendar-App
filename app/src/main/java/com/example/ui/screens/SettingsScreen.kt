package com.example.ui.screens

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EditCalendar
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.R
import com.example.model.DisplayLanguage
import com.example.model.NumeralStyle
import com.example.model.ThemePreference
import com.example.model.UserPreferences
import com.example.notifications.ReminderScheduler
import com.example.ui.components.AppUpdateDialog
import com.example.ui.components.CalendarLanguageRadioDialog
import com.example.ui.components.ChooseLanguageModal
import com.example.ui.components.Extruded3DText
import com.example.ui.components.Glossy3DIconBadge
import com.example.ui.theme.FullMoonGold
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
    onOpenDrawer: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val language = preferences.language
    var pendingReminderKind by remember { mutableStateOf<String?>(null) }
    var showChooseLanguageModal by remember { mutableStateOf(false) }
    var showCalendarLanguageDialog by remember { mutableStateOf(false) }
    var showUpdateDialog by remember { mutableStateOf(false) }
    var showWidgetGuideDialog by remember { mutableStateOf(false) }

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
                    else -> "Notification permission is needed for reminders"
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

    if (showChooseLanguageModal) {
        ChooseLanguageModal(
            currentLanguage = preferences.language,
            onSelectLanguage = onSelectLanguage,
            onDismiss = { showChooseLanguageModal = false }
        )
    }

    if (showCalendarLanguageDialog) {
        CalendarLanguageRadioDialog(
            currentLanguage = preferences.language,
            onSelectLanguage = onSelectLanguage,
            onDismiss = { showCalendarLanguageDialog = false }
        )
    }

    if (showUpdateDialog) {
        AppUpdateDialog(
            language = language,
            onDismiss = { showUpdateDialog = false }
        )
    }

    if (showWidgetGuideDialog) {
        WidgetStylePreviewDialog(
            language = language,
            onDismiss = { showWidgetGuideDialog = false }
        )
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Bar with Hamburger menu matching Screenshot 4
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onOpenDrawer != null) {
                    IconButton(
                        onClick = onOpenDrawer,
                        modifier = Modifier.testTag("settings_drawer_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Menu,
                            contentDescription = "Menu",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // SECTION 1: General
            SettingsCategoryHeader(title = "General")
            SettingsCardContainer {
                // 1. Dark Mode
                SettingsToggleRow(
                    icon = Icons.Rounded.DarkMode,
                    iconTint = Color(0xFF64B5F6),
                    title = "Dark Mode",
                    subtitle = "Reduce eye strain",
                    checked = preferences.themePreference == ThemePreference.DARK,
                    onCheckedChange = { isDark ->
                        onSelectTheme(if (isDark) ThemePreference.DARK else ThemePreference.LIGHT)
                    },
                    testTag = "setting_dark_mode_switch"
                )

                SettingsRowDivider()

                // 2. Language -> opens ChooseLanguageModal
                SettingsNavigationRow(
                    icon = Icons.Rounded.Translate,
                    iconTint = Color(0xFF64B5F6),
                    title = "Language",
                    subtitle = "Change app language",
                    onClick = { showChooseLanguageModal = true },
                    testTag = "setting_row_language"
                )

                SettingsRowDivider()

                // 3. Calendar Language -> opens CalendarLanguageRadioDialog
                SettingsNavigationRow(
                    icon = Icons.Rounded.Language,
                    iconTint = Color(0xFF64B5F6),
                    title = "Calendar Language",
                    subtitle = "English, Myanmar, Pa'O, Mon, Shan, S'gaw",
                    onClick = { showCalendarLanguageDialog = true },
                    testTag = "setting_row_calendar_language"
                )

                SettingsRowDivider()

                // 4. Calendar Style -> opens Theme Gallery
                SettingsNavigationRow(
                    icon = Icons.Rounded.Palette,
                    iconTint = Color(0xFF64B5F6),
                    title = "Calendar Style",
                    subtitle = "Customize calendar text and highlights (${preferences.themeBackground.labelEn})",
                    onClick = onOpenThemeGallery,
                    testTag = "setting_row_calendar_style"
                )
            }

            // SECTION 2: Notifications
            SettingsCategoryHeader(title = "Notifications")
            SettingsCardContainer {
                // 1. Holiday Alerts
                SettingsToggleRow(
                    icon = Icons.Rounded.EventNote,
                    iconTint = Color(0xFF64B5F6),
                    title = "Holiday Alerts",
                    subtitle = "Get notified on special days",
                    checked = preferences.holidayReminderEnabled,
                    onCheckedChange = { requestReminderToggle("holiday", it) },
                    testTag = "setting_holiday_alerts_switch"
                )

                SettingsRowDivider()

                // 2. Holiday Notifications (Notes/Sabbaths)
                SettingsToggleRow(
                    icon = Icons.Rounded.NotificationsActive,
                    iconTint = Color(0xFF64B5F6),
                    title = "Holiday Notifications",
                    subtitle = "Get reminded for your notes & sabbaths",
                    checked = preferences.sabbathReminderEnabled,
                    onCheckedChange = { requestReminderToggle("sabbath", it) },
                    testTag = "setting_sabbath_notifications_switch"
                )
            }

            // SECTION 3: Appearance
            SettingsCategoryHeader(title = "Appearance")
            SettingsCardContainer {
                // 1. Edit Widget with [Style] button chip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showWidgetGuideDialog = true }
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                        .testTag("setting_edit_widget_row"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Widgets,
                        contentDescription = null,
                        tint = Color(0xFF64B5F6),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Edit Widget",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Customize widget style & color",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF1E3A5F),
                        modifier = Modifier.clickable { showWidgetGuideDialog = true }
                    ) {
                        Text(
                            text = "Style",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF90CAF9),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }

                SettingsRowDivider()

                // 2. Font Size with Dots Step Slider matching Screenshot 4
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.FormatSize,
                            contentDescription = null,
                            tint = Color(0xFF64B5F6),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = "Font Size",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        val pct = (preferences.fontScale * 100f).roundToInt()
                        Text(
                            text = "$pct%",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF64B5F6)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Slider(
                        value = preferences.fontScale,
                        onValueChange = onChangeFontScale,
                        valueRange = 0.85f..1.25f,
                        steps = 3, // 4 segments with dot markers
                        colors = SliderDefaults.colors(
                            thumbColor = Color(0xFF2196F3),
                            activeTrackColor = Color(0xFF2196F3),
                            inactiveTrackColor = Color(0xFF2C384A),
                            activeTickColor = Color.White,
                            inactiveTickColor = Color(0xFF78909C)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("setting_font_scale_slider")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Small", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Default", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Large", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // SECTION 4: App Update & Contact Developer
            SettingsCategoryHeader(title = "App Update & Contact")
            SettingsCardContainer {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { showUpdateDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF147A46),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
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
                        Text("Pa'O Calendar Update (v2.1 • Build ${BuildConfig.APP_BUILD_NUMBER})")
                    }

                    OutlinedButton(
                        onClick = { AppShareUtils.openDeveloperFacebook(context) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("settings_contact_facebook_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Public,
                            contentDescription = null,
                            tint = Color(0xFF1877F2)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Facebook: @paoh50311 (ဆက်သွယ်ရန်)")
                    }

                    OutlinedButton(
                        onClick = { AppShareUtils.contactDeveloper(context) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("settings_contact_email_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Email,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(AppShareUtils.DEVELOPER_EMAIL)
                    }

                    FilledTonalButton(
                        onClick = { AppShareUtils.shareDownloadLink(context, language) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("settings_share_link_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Share App to Friends (မျှဝေရန်)")
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@Composable
private fun SettingsCategoryHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF42A5F5), // Electric blue accent header matching screenshot
        modifier = Modifier.padding(start = 4.dp, top = 2.dp)
    )
}

@Composable
private fun SettingsCardContainer(
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFF151D28), // Dark navy slate container matching Screenshot 4
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 0.8.dp,
                color = Color.White.copy(alpha = 0.08f),
                shape = RoundedCornerShape(20.dp)
            )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}

@Composable
private fun SettingsRowDivider() {
    HorizontalDivider(
        color = Color.White.copy(alpha = 0.06f),
        thickness = 0.8.dp,
        modifier = Modifier.padding(horizontal = 16.dp)
    )
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Color(0xFF1E88E5),
                uncheckedThumbColor = Color(0xFFB0BEC5),
                uncheckedTrackColor = Color(0xFF37474F)
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun SettingsNavigationRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.45f),
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun WidgetStylePreviewDialog(
    language: DisplayLanguage,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Home Screen Widget",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = when (language) {
                        DisplayLanguage.MYANMAR_BILINGUAL -> "သင့်ဖုန်း Home Screen ပေါ်တွင် Pa'O Calendar Widget ထည့်သွင်းရန် Home Screen နေရာလွတ်ကို ဖိနှိပ်၍ Widgets > Pa'O Calendar ကို ရွေးချယ်ပါ။"
                        DisplayLanguage.PAO_ONLY -> "နမ်းဖုန်း Home Screen လောင်း Pa'O Calendar Widget သော့ꩻရန်ႏတာႏ Home Screen ခင်ႏလမ်းခြေင်ကို နိပ်ထွူ Widgets > Pa'O Calendar ကို လွိုက်သွော့။"
                        DisplayLanguage.THAI -> "แตะที่ว่างบนหน้าจอหลักค้างไว้ แล้วเลือก วิดเจ็ต > Pa'O Calendar เพื่อเพิ่มลงในหน้าจอ"
                        else -> "To add the Pa'O Calendar widget, long-press any empty space on your phone's Home Screen, tap Widgets, and select Pa'O Calendar."
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF10281E),
                    border = androidx.compose.foundation.BorderStroke(1.dp, FullMoonGold),
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "ပအိုဝ်ႏပြက္ခဒိန် • Widget Preview",
                            style = MaterialTheme.typography.labelSmall,
                            color = FullMoonGold,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "ဒဲဉ်ဟား — လာဗွေနီꩻ",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "ဥပုသ်နီꩻ • ရက်ရာဇာ • နဂါးကတူႏ - တွို့ꩻ",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF81C784)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("OK", fontWeight = FontWeight.Bold)
            }
        },
        shape = RoundedCornerShape(20.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
    )
}
