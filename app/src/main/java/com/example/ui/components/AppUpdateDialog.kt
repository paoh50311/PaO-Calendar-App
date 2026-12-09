package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.model.DisplayLanguage
import com.example.util.AppShareUtils
import com.example.util.AppUpdateChecker
import com.example.util.UpdateCheckResult

@Composable
fun AppUpdateDialog(
    language: DisplayLanguage,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var checkNonce by remember { mutableIntStateOf(0) }
    var result by remember { mutableStateOf<UpdateCheckResult>(UpdateCheckResult.Checking) }

    LaunchedEffect(checkNonce) {
        result = UpdateCheckResult.Checking
        result = AppUpdateChecker.checkForUpdate()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Glossy3DIconBadge(
                icon = Icons.Rounded.SystemUpdate,
                contentDescription = null,
                size = 44.dp,
                shape = RoundedCornerShape(14.dp),
                topColor = Color(0xFF1F7A4D),
                bottomColor = Color(0xFF0E492C),
                lipColor = Color(0xFF072B1A)
            )
        },
        title = {
            Text(
                text = when (language) {
                    DisplayLanguage.MYANMAR_BILINGUAL -> "Pa'O Calendar Update"
                    DisplayLanguage.PAO_ONLY -> "Pa'O Calendar Update (ဗားသျှင်းအသစ်)"
                    DisplayLanguage.THAI -> "อัปเดต Pa'O Calendar"
                    DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Pa'O Calendar Update"
                },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = when (language) {
                            DisplayLanguage.MYANMAR_BILINGUAL ->
                                "လက်ရှိဗားရှင်း: v${BuildConfig.VERSION_NAME} (Build #${BuildConfig.APP_BUILD_NUMBER})"
                            DisplayLanguage.PAO_ONLY ->
                                "ယိုခါဗားသျှင်း: v${BuildConfig.VERSION_NAME} (Build #${BuildConfig.APP_BUILD_NUMBER})"
                            DisplayLanguage.THAI ->
                                "เวอร์ชันปัจจุบัน: v${BuildConfig.VERSION_NAME} (Build #${BuildConfig.APP_BUILD_NUMBER})"
                            DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL ->
                                "Current Version: v${BuildConfig.VERSION_NAME} (Build #${BuildConfig.APP_BUILD_NUMBER})"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }

                when (val state = result) {
                    UpdateCheckResult.Checking -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = when (language) {
                                    DisplayLanguage.MYANMAR_BILINGUAL -> "ဗားရှင်းအသစ် စစ်ဆေးနေပါသည်..."
                                    DisplayLanguage.PAO_ONLY -> "အဝ်ႏစစ်ဆေꩻ ဗားသျှင်းအသစ်..."
                                    DisplayLanguage.THAI -> "กำลังตรวจสอบเวอร์ชันใหม่..."
                                    DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Checking for updates..."
                                },
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    is UpdateCheckResult.UpdateAvailable -> {
                        Text(
                            text = when (language) {
                                DisplayLanguage.MYANMAR_BILINGUAL -> "ဗားရှင်းအသစ် ထွက်ရှိနေပါပြီ!"
                                DisplayLanguage.PAO_ONLY -> "ဗားသျှင်းအသစ် ထန်ႏလွဉ်လဲဉ်း!"
                                DisplayLanguage.THAI -> "มีเวอร์ชันใหม่พร้อมให้ดาวน์โหลดแล้ว!"
                                DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "A new update is available!"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = buildString {
                                append(state.latestTitle)
                                if (state.publishedDate.isNotBlank()) {
                                    append(" • ${state.publishedDate}")
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (state.releaseNotes.isNotBlank()) {
                            val cleanNotes = state.releaseNotes
                                .replace("### ", "")
                                .replace("**", "")
                                .take(280)
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = cleanNotes,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        Button(
                            onClick = { AppShareUtils.openUpdateDownload(context, state.downloadUrl) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF147A46),
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("update_dialog_download_apk_button")
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when (language) {
                                    DisplayLanguage.MYANMAR_BILINGUAL -> "Update ဒေါင်းလုဒ်ဆွဲမည် (APK)"
                                    DisplayLanguage.PAO_ONLY -> "ဒေါင်းလုဒ်ဆွဲ Update (APK)"
                                    DisplayLanguage.THAI -> "ดาวน์โหลดอัปเดต (APK)"
                                    DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Download Update (APK)"
                                }
                            )
                        }

                        OutlinedButton(
                            onClick = { AppShareUtils.openReleasePage(context, state.releasePageUrl) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("update_dialog_release_page_button")
                        ) {
                            Icon(Icons.Rounded.OpenInBrowser, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when (language) {
                                    DisplayLanguage.MYANMAR_BILINGUAL -> "Release စာမျက်နှာ ဖွင့်ကြည့်မည်"
                                    DisplayLanguage.PAO_ONLY -> "ဗွောင်ထွား Release လိတ်မဲ့ငါ"
                                    DisplayLanguage.THAI -> "เปิดหน้าดาวน์โหลด Release"
                                    DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Open Release Page"
                                }
                            )
                        }
                    }

                    is UpdateCheckResult.UpToDate -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF147A46)
                            )
                            Text(
                                text = when (language) {
                                    DisplayLanguage.MYANMAR_BILINGUAL ->
                                        "နောက်ဆုံးထွက်ဗားရှင်း (${state.latestTag}) ကို အသုံးပြုနေပါသည်။"
                                    DisplayLanguage.PAO_ONLY ->
                                        "အဝ်ႏသုံꩻဒျာႏ ဗားသျှင်းအသစ်သွတ်ꩻ (${state.latestTag}) သွူ။"
                                    DisplayLanguage.THAI ->
                                        "คุณกำลังใช้งานเวอร์ชันล่าสุดอยู่แล้ว (${state.latestTag})"
                                    DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL ->
                                        "You are already on the latest version (${state.latestTag})."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        OutlinedButton(
                            onClick = { AppShareUtils.openReleasePage(context, state.releasePageUrl) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("update_dialog_release_page_button")
                        ) {
                            Icon(Icons.Rounded.OpenInBrowser, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when (language) {
                                    DisplayLanguage.MYANMAR_BILINGUAL -> "Release စာမျက်နှာ ဖွင့်ကြည့်မည်"
                                    DisplayLanguage.PAO_ONLY -> "ဗွောင်ထွား Release လိတ်မဲ့ငါ"
                                    DisplayLanguage.THAI -> "เปิดหน้าดาวน์โหลด"
                                    DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Open Release Page"
                                }
                            )
                        }
                    }

                    is UpdateCheckResult.Error -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = when (language) {
                                    DisplayLanguage.MYANMAR_BILINGUAL ->
                                        "အင်တာနက်ချိတ်ဆက်မှု စစ်ဆေး၍မရပါ။ ဘရောက်ဇာမှ တိုက်ရိုက်စစ်ဆေး/ဒေါင်းလုဒ်ဆွဲနိုင်ပါသည်။"
                                    DisplayLanguage.PAO_ONLY ->
                                        "စစ်ဆေꩻအင်တာနက်လꩻတဝ်း။ ဗွောင်ဘရောက်ဇာကို ဒေါင်းလုဒ်ဆွဲနွောင်ꩻဒျာႏ။"
                                    DisplayLanguage.THAI ->
                                        "ไม่สามารถตรวจสอบอัปเดตได้ กรุณาตรวจสอบอินเทอร์เน็ต หรือเปิดหน้าดาวน์โหลดในเบราว์เซอร์"
                                    DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL ->
                                        "Could not check automatically. Check your connection or open the download page directly."
                                },
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        Button(
                            onClick = { AppShareUtils.openReleasePage(context, state.releasePageUrl) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("update_dialog_release_page_button")
                        ) {
                            Icon(Icons.Rounded.OpenInBrowser, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when (language) {
                                    DisplayLanguage.MYANMAR_BILINGUAL -> "ဘရောက်ဇာမှ Update ကြည့်မည်"
                                    DisplayLanguage.PAO_ONLY -> "ထွား Update ဘရောက်ဇာကို"
                                    DisplayLanguage.THAI -> "เปิดหน้าอัปเดตในเบราว์เซอร์"
                                    DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Open Update Page in Browser"
                                }
                            )
                        }

                        FilledTonalButton(
                            onClick = { checkNonce++ },
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("update_dialog_retry_button")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when (language) {
                                    DisplayLanguage.MYANMAR_BILINGUAL -> "ပြန်စစ်ဆေးမည်"
                                    DisplayLanguage.PAO_ONLY -> "စစ်ဆေꩻချာ"
                                    DisplayLanguage.THAI -> "ลองใหม่อีกครั้ง"
                                    DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Retry Check"
                                }
                            )
                        }
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(top = 4.dp))

                Text(
                    text = when (language) {
                        DisplayLanguage.MYANMAR_BILINGUAL -> "အကူအညီ / ဆက်သွယ်ရန်"
                        DisplayLanguage.PAO_ONLY -> "ဆက်သွယ်ႏရန်ႏ"
                        DisplayLanguage.THAI -> "ติดต่อผู้พัฒนา"
                        DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL -> "Contact Developer"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { AppShareUtils.contactDeveloper(context) },
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("update_dialog_contact_email_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Email,
                            contentDescription = "Email developer",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Email", maxLines = 1)
                    }
                    FilledTonalButton(
                        onClick = { AppShareUtils.openDeveloperFacebook(context) },
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("update_dialog_contact_facebook_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Public,
                            contentDescription = "Developer Facebook",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Facebook", maxLines = 1)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = when (language) {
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
