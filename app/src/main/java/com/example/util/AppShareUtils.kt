package com.example.util

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.BuildConfig
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

object AppShareUtils {
    const val DEVELOPER_EMAIL = "htunofficial9@gmail.com"

    fun shareDownloadLink(context: Context) {
        val downloadUrl = BuildConfig.APP_DOWNLOAD_URL
        val shareText = buildString {
            appendLine("ပအိုဝ်ႏပြက္ခဒိန် • Pa'O Calendar (Android APK)")
            appendLine("ပအိုဝ်ႏလာ၊ ဥပုသ်နီꩻ၊ ပွယ်ꩻတန်ဖုံႏတွမ်ႏ မွူးနီꩻဟဝ်/ကုဲင် အင်တာနက်မလိုႏဘဲ ထွားနွောင်ꩻဒါႏ ပြက္ခဒိန်အက်ပ်")
            appendLine()
            appendLine("အောက်ပါလင့်ခ်ကို ဘရောက်ဇာ (Chrome) ဖြင့် ဖွင့်၍ တိုက်ရိုက်ဒေါင်းလုဒ်ဆွဲပါ —")
            append(downloadUrl)
        }
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.app_name))
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        val chooser = Intent.createChooser(
            sendIntent,
            context.getString(R.string.share_chooser_title)
        )
        try {
            context.startActivity(chooser)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, R.string.share_unavailable, Toast.LENGTH_SHORT).show()
        }
    }

    fun shareApkFile(context: Context) {
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            val uri = runCatching {
                val sourceApk = File(appContext.applicationInfo.sourceDir)
                val shareDir = File(appContext.cacheDir, "share").apply { mkdirs() }
                val targetApk = File(shareDir, "PaO-Calendar.apk")
                if (!targetApk.exists() || targetApk.length() != sourceApk.length()) {
                    sourceApk.copyTo(targetApk, overwrite = true)
                }
                FileProvider.getUriForFile(
                    appContext,
                    "${appContext.packageName}.fileprovider",
                    targetApk
                )
            }.getOrNull()

            withContext(Dispatchers.Main) {
                if (uri != null) {
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "application/vnd.android.package-archive"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        putExtra(Intent.EXTRA_SUBJECT, "Pa'O Calendar (ပအိုဝ်ႏပြက္ခဒိန်)")
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "ပအိုဝ်ႏပြက္ခဒိန် • Pa'O Calendar APK"
                        )
                        clipData = ClipData.newUri(
                            appContext.contentResolver,
                            "PaO-Calendar.apk",
                            uri
                        )
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    val chooser = Intent.createChooser(
                        sendIntent,
                        context.getString(R.string.share_chooser_title)
                    )
                    try {
                        context.startActivity(chooser)
                    } catch (_: ActivityNotFoundException) {
                        Toast.makeText(context, R.string.share_unavailable, Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(context, R.string.share_unavailable, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    fun contactDeveloper(context: Context) {
        val emailUri = Uri.Builder()
            .scheme("mailto")
            .opaquePart(DEVELOPER_EMAIL)
            .build()
        val intent = Intent(Intent.ACTION_SENDTO, emailUri).apply {
            putExtra(Intent.EXTRA_SUBJECT, "Pa'O Calendar Feedback")
        }
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, DEVELOPER_EMAIL, Toast.LENGTH_LONG).show()
        }
    }
}
