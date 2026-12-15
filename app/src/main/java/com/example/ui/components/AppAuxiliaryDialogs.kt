package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.DisplayLanguage
import com.example.ui.theme.FullMoonGold
import com.example.util.AppShareUtils

@Composable
fun WidgetGuideDialog(
    language: DisplayLanguage,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Widgets,
                    contentDescription = null,
                    tint = Color(0xFF64B5F6),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Add Widget (ဝစ်ဂျက်)",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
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
                    border = BorderStroke(1.dp, FullMoonGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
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

@Composable
fun FAQDialog(
    language: DisplayLanguage,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.HelpOutline,
                    contentDescription = null,
                    tint = Color(0xFF64B5F6),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "FAQ (မေးလေ့ရှိသောမေးခွန်းများ)",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FaqItem(
                    q = "၁။ အင်တာနက်မရှိဘဲ သုံးလို့ရပါသလား?",
                    a = "ဟုတ်ကဲ့၊ Pa'O Calendar သည် ၁၀၀% Offline အသုံးပြုနိုင်ရန် ဖန်တီးထားပါသည်။ ရက်စွဲ၊ လဆန်းလဆုတ်၊ ဥပုသ်နေ့၊ ဗေဒင်တွက်ချက်မှုအားလုံး အင်တာနက်မလိုဘဲ တိကျစွာ အလုပ်လုပ်ပါသည်။"
                )
                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                FaqItem(
                    q = "၂။ ဘာသာစကား မည်သို့ပြောင်းရမလဲ?",
                    a = "ပြက္ခဒိန်မျက်နှာပြင် အပေါ်ဆုံးရှိ ဘာသာစကားခလုတ်များ (မြန်မာ၊ ပအိုဝ်ႏ၊ မွန်၊ ရှမ်း၊ ကရင်၊ English) ကို နှိပ်၍ အချိန်မရွေး လျင်မြန်စွာ ပြောင်းလဲနိုင်ပါသည်။"
                )
                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                FaqItem(
                    q = "၃။ ဥပုသ်နေ့နှင့် ပိတ်ရက် အသိပေးချက် မည်သို့ဖွင့်ရမလဲ?",
                    a = "Settings (ဆက်တင်) မျက်နှာပြင်ရှိ Notifications ကဏ္ဍတွင် 'Holiday Alerts' နှင့် 'Holiday Notifications' ကို ဖွင့်ထားနိုင်ပါသည်။"
                )
                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                FaqItem(
                    q = "၄။ Version အသစ် မည်သို့ရယူနိုင်မလဲ?",
                    a = "Drawer မီနူး သို့မဟုတ် Settings ရှိ 'Pa'O Calendar Update' ခလုတ်ကို နှိပ်၍ နောက်ဆုံးထွက် ဗားရှင်းကို တိုက်ရိုက် စစ်ဆေးဒေါင်းလုဒ် ရယူနိုင်ပါသည်။"
                )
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

@Composable
private fun FaqItem(q: String, a: String) {
    Column {
        Text(
            text = q,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF90CAF9)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = a,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun MoreAppsDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Apps,
                    contentDescription = null,
                    tint = Color(0xFF64B5F6),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "More Apps (အခြားဆော့ဖ်ဝဲလ်များ)",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Pa'O Software & Utilities by @paoh50311",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = FullMoonGold
                )
                Text(
                    text = "ပအိုဝ်းလူငယ်များနှင့် အများပြည်သူအတွက် နည်းပညာနှင့် ရိုးရာယဉ်ကျေးမှုဆိုင်ရာ ဆော့ဖ်ဝဲလ်များ ဖန်တီးပေးလျက်ရှိပါသည်။",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = {
                        onDismiss()
                        AppShareUtils.openDeveloperFacebook(context)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1877F2),
                        contentColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Rounded.Public, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Visit Developer Facebook Page")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", fontWeight = FontWeight.Bold)
            }
        },
        shape = RoundedCornerShape(20.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
    )
}
