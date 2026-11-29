package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.R

object AppShareUtils {
    const val DEVELOPER_EMAIL = "htunofficial9@gmail.com"

    fun shareApp(context: Context) {
        val playStoreUrl = "https://play.google.com/store/apps/details?id=${context.packageName}"
        val shareText = buildString {
            appendLine("ပအိုဝ်ႏပြက္ခဒိန် • Pa'O Calendar")
            appendLine("ပအိုဝ်ႏလာ၊ ဥပုသ်နီꩻ၊ ပွယ်ꩻတန်ဖုံႏတွမ်ႏ မွူးနီꩻဟဝ်/ကုဲင် အင်တာနက်မလိုႏဘဲ ထွားနွောင်ꩻဒါႏ ပြက္ခဒိန်အက်ပ်")
            appendLine()
            append("Download: $playStoreUrl")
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
