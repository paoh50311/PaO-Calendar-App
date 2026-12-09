package com.example.util

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.BuildConfig
import com.example.R
import com.example.model.DisplayLanguage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.URLEncoder

object AppShareUtils {
    const val DEVELOPER_EMAIL = "htunofficial9@gmail.com"
    const val DEVELOPER_FACEBOOK_URL = "https://www.facebook.com/share/1F6WQShpdN/"

    private fun buildShareCaption(language: DisplayLanguage): String = when (language) {
        DisplayLanguage.PAO_ONLY ->
            "ပအိုဝ်ႏပြက္ခဒိန် • Pa'O Calendar (Android App)\n" +
                "မြန်မာ၊ ပအိုဝ်ႏ၊ ไทย၊ English ၄ ဘာႏသာႏ တွမ်ႏ လာဆန်ꩻ/လာဗွေ/ဥပုသ်နီꩻ/မွူးနီꩻဟဝ် အင်တာနက်မလိုႏဘဲ ထွားနွောင်ꩻဒါႏ အက်ပ်။\n" +
                "ဒေါင်းလုဒ်ဆွဲရန် — ${BuildConfig.APP_RELEASE_PAGE_URL}"
        DisplayLanguage.THAI ->
            "ปฏิทินปะโอ • Pa'O Calendar (Android App)\n" +
                "ใช้งานได้ 4 ภาษา (พม่า ปะโอ ไทย อังกฤษ) พร้อมวันพระ วันข้างขึ้น-ข้างแรม และปฏิทินออฟไลน์ 100%\n" +
                "ดาวน์โหลดฟรี — ${BuildConfig.APP_RELEASE_PAGE_URL}"
        DisplayLanguage.ENGLISH, DisplayLanguage.PAO_BILINGUAL ->
            "Pa'O Calendar • ပအိုဝ်ႏပြက္ခဒိန် (Android App)\n" +
                "100% Offline traditional calendar in Myanmar, Pa'O, Thai & English with moon phases, Uposatha days, festivals & almanac.\n" +
                "Download APK — ${BuildConfig.APP_RELEASE_PAGE_URL}"
        DisplayLanguage.MYANMAR_BILINGUAL ->
            "ပအိုဝ်းပြက္ခဒိန် • Pa'O Calendar (Android App)\n" +
                "မြန်မာ၊ ပအိုဝ်ႏ၊ ထိုင်း၊ English ၄ ဘာသာဖြင့် ဥပုသ်နေ့၊ လဆန်း/လဆုတ်၊ ရက်ရာဇာ/ပြဿဒါးနှင့် ပွဲတော်ရက်များကို အင်တာနက်မလိုဘဲ အခမဲ့ကြည့်ရှုနိုင်သော အက်ပ်။\n" +
                "ဖုန်းထဲထည့်သွင်းရန် လင့်ခ် — ${BuildConfig.APP_RELEASE_PAGE_URL}"
    }

    fun shareToFacebook(
        context: Context,
        language: DisplayLanguage = DisplayLanguage.MYANMAR_BILINGUAL
    ) {
        val pageUrl = BuildConfig.APP_RELEASE_PAGE_URL
        val caption = buildShareCaption(language)

        // Copy caption + link to clipboard so user can easily paste caption on Facebook
        copyToClipboard(context, caption)

        // Try native Facebook or Facebook Lite first (expects a single clean URL in EXTRA_TEXT)
        val facebookPackages = listOf("com.facebook.katana", "com.facebook.lite")
        for (pkg in facebookPackages) {
            val fbIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                setPackage(pkg)
                putExtra(Intent.EXTRA_TEXT, pageUrl)
            }
            try {
                context.startActivity(fbIntent)
                Toast.makeText(
                    context,
                    when (language) {
                        DisplayLanguage.THAI -> "คัดลอกข้อความแนะนำแอปแล้ว สามารถวางในโพสต์ Facebook ได้เลย"
                        DisplayLanguage.ENGLISH -> "App caption copied — paste it into your Facebook post if desired!"
                        DisplayLanguage.PAO_ONLY -> "ကူꩻခါꩻလဲဉ်း စာသား တွမ်ႏ လင့်ခ် — Paste လုပ်ꩻတင်ႏနွောင်ꩻဒျာႏ ဖေ့ဘုတ်လောင်း"
                        else -> "စာသားနှင့်လင့်ခ် ကူးယူပြီးပါပြီ — ဖေ့ဘုတ်ပို့စ်တွင် Paste လုပ်၍ တင်နိုင်ပါသည်"
                    },
                    Toast.LENGTH_LONG
                ).show()
                return
            } catch (_: ActivityNotFoundException) {
                // Try next package or web sharer fallback
            }
        }

        // Fallback: open Facebook Web Sharer in browser
        val encodedUrl = URLEncoder.encode(pageUrl, "UTF-8")
        val encodedQuote = URLEncoder.encode(caption, "UTF-8")
        val sharerUri = Uri.parse(
            "https://www.facebook.com/sharer/sharer.php?u=$encodedUrl&quote=$encodedQuote"
        )
        val browserIntent = Intent(Intent.ACTION_VIEW, sharerUri)
        try {
            context.startActivity(browserIntent)
        } catch (_: ActivityNotFoundException) {
            shareDownloadLink(context, language)
        }
    }

    fun copyDownloadLink(
        context: Context,
        language: DisplayLanguage = DisplayLanguage.MYANMAR_BILINGUAL
    ) {
        val text = buildShareCaption(language)
        copyToClipboard(context, text)
        Toast.makeText(
            context,
            when (language) {
                DisplayLanguage.THAI -> "คัดลอกลิงก์ดาวน์โหลดแล้ว สามารถนำไปวางใน Facebook หรือแชทได้เลย"
                DisplayLanguage.ENGLISH -> "Download link copied! Paste it on Facebook or any chat."
                DisplayLanguage.PAO_ONLY -> "ကူꩻယူႏထွူလဲဉ်း ဒေါင်းလုဒ်လင့်ခ် — ဖေ့ဘုတ်လောင်း Paste လုပ်ꩻတင်ႏနွောင်ꩻ"
                else -> "ဒေါင်းလုဒ်လင့်ခ်ကို ကူးယူပြီးပါပြီ — ဖေ့ဘုတ်ပို့စ် / Comment တွင် Paste ချ၍ မျှဝေနိုင်ပါသည်"
            },
            Toast.LENGTH_LONG
        ).show()
    }

    private fun copyToClipboard(context: Context, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("Pa'O Calendar Download Link", text))
    }

    fun shareDownloadLink(
        context: Context,
        language: DisplayLanguage = DisplayLanguage.MYANMAR_BILINGUAL
    ) {
        val shareText = buildString {
            appendLine(buildShareCaption(language))
            appendLine()
            append("Direct APK: ${BuildConfig.APP_DOWNLOAD_URL}")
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
            copyToClipboard(context, DEVELOPER_EMAIL)
            Toast.makeText(context, DEVELOPER_EMAIL, Toast.LENGTH_LONG).show()
        }
    }

    fun openDeveloperFacebook(context: Context) {
        openExternalUrl(context, DEVELOPER_FACEBOOK_URL)
    }

    fun openUpdateDownload(
        context: Context,
        url: String = BuildConfig.APP_DOWNLOAD_URL
    ) {
        openExternalUrl(context, url.ifBlank { BuildConfig.APP_DOWNLOAD_URL })
    }

    fun openReleasePage(
        context: Context,
        url: String = BuildConfig.APP_RELEASE_PAGE_URL
    ) {
        openExternalUrl(context, url.ifBlank { BuildConfig.APP_RELEASE_PAGE_URL })
    }

    private fun openExternalUrl(context: Context, url: String) {
        val safeUrl = if (url.startsWith("https://") || url.startsWith("http://")) {
            url
        } else {
            return
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl))
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            copyToClipboard(context, safeUrl)
            Toast.makeText(context, safeUrl, Toast.LENGTH_LONG).show()
        }
    }
}
