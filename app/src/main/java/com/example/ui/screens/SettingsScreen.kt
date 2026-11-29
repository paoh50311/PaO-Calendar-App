package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DisplayLanguage
import com.example.model.NumeralStyle
import com.example.model.ThemePreference
import com.example.model.UserPreferences
import com.example.ui.components.Sculpted3DCard
import com.example.util.AppShareUtils

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    onSelectLanguage: (DisplayLanguage) -> Unit,
    onSelectNumeralStyle: (NumeralStyle) -> Unit,
    onToggleAlmanac: (Boolean) -> Unit,
    onSelectTheme: (ThemePreference) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val language = preferences.language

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
                    Text(
                        text = if (language == DisplayLanguage.MYANMAR_BILINGUAL) {
                            "ပြင်ဆင်ချက်များ"
                        } else {
                            "အွဉ်ႏတိန်ႏချက် (Settings)"
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (language == DisplayLanguage.PAO_ONLY) {
                            "လွိုက်ရွေꩻ ဘာႏသာႏ၊ ဂဏန်ꩻတွမ်ႏ အရောင်ႏစနစ်"
                        } else {
                            "Customize script, numerals, almanac, and appearance"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            SettingsSectionCard3D(
                icon = Icons.Rounded.Language,
                title = if (language == DisplayLanguage.PAO_ONLY) "ဘာႏသာႏငဝ်းငွါ" else "Display Language & Script"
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
                title = if (language == DisplayLanguage.PAO_ONLY) "ဂဏန်ꩻပုံႏစံႏ" else "Numeral Format"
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
                title = if (language == DisplayLanguage.PAO_ONLY) "မွူးနီꩻရာႏသီႏချက်" else "Traditional Almanac"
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
                            text = if (language == DisplayLanguage.PAO_ONLY) {
                                "ပျꩻ ရက်ရာဇာ / ပြဿဒါး / နဂါးကတူႏ"
                            } else {
                                "Show Yatyaza, Pyathada & Nagahle"
                            },
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = if (language == DisplayLanguage.PAO_ONLY) {
                                "ဥပုသ်နီꩻတွမ်ႏ မွူးနီꩻဟဝ်/ကုဲင် အချက်အလက်"
                            } else {
                                "Display Sabbath, auspicious days, and Dragon Head direction"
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

            SettingsSectionCard3D(
                icon = Icons.Rounded.Palette,
                title = if (language == DisplayLanguage.PAO_ONLY) "အရောင်ႏစနစ်" else "Theme Appearance"
            ) {
                ThemePreference.entries.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectTheme(option) }
                            .padding(vertical = 6.dp)
                            .testTag("setting_theme_${option.name}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = preferences.themePreference == option,
                            onClick = { onSelectTheme(option) }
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
                icon = Icons.Rounded.Share,
                title = when (language) {
                    DisplayLanguage.PAO_ONLY -> "မျှဝေတွမ်ႏ ဆက်သွယ်ႏရန်ႏ"
                    DisplayLanguage.MYANMAR_BILINGUAL -> "မျှဝေရန်နှင့် ဆက်သွယ်ရန်"
                    DisplayLanguage.PAO_BILINGUAL -> "Share & Developer Contact"
                }
            ) {
                Button(
                    onClick = { AppShareUtils.shareDownloadLink(context) },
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
                            DisplayLanguage.MYANMAR_BILINGUAL -> "ဒေါင်းလုဒ်လင့်ခ် ပို့မည် (Messenger / Chat)"
                            DisplayLanguage.PAO_BILINGUAL -> "Share Download Link (Messenger)"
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
                            DisplayLanguage.PAO_BILINGUAL -> "Share APK File (Telegram / Bluetooth)"
                        }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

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
                            text = "ပအိုဝ်ႏပြက္ခဒိန် • Pa'O Calendar",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Calculates Pa'O lunisolar dates, Watat intercalary years, Uposatha days, and Pa'O National Day (ဒဲဉ်သီႏလာဗွေ) offline using traditional Thandeikta astronomical rules.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Developer: ${AppShareUtils.DEVELOPER_EMAIL}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Version 1.0 • 100% Offline • No permissions required and no personal data collected.",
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
    Sculpted3DCard(
        modifier = Modifier.fillMaxWidth(),
        depth = 4.dp,
        elevation = 8.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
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
