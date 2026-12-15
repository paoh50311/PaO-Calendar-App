package com.example.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.calendar.PaOCalendarEngine
import com.example.data.PreferencesRepository
import com.example.model.DisplayLanguage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.Calendar

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = PreferencesRepository(context).preferencesFlow.first()
                ReminderScheduler.checkAndNotify(
                    context = context,
                    sabbathEnabled = prefs.sabbathReminderEnabled,
                    holidayEnabled = prefs.holidayReminderEnabled,
                    language = prefs.language
                )
            } finally {
                pendingResult.finish()
            }
        }
    }
}

object ReminderScheduler {
    private const val CHANNEL_ID = "pao_calendar_reminders"
    private const val REQUEST_CODE_DAILY = 9001
    private const val NOTIF_ID_SABBATH = 3101
    private const val NOTIF_ID_HOLIDAY = 3102

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Pa'O Sabbath & Holiday Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifications for Uposatha Sabbath days and Pa'O cultural holidays"
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun syncSchedule(context: Context, sabbathEnabled: Boolean, holidayEnabled: Boolean) {
        ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_DAILY,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (!sabbathEnabled && !holidayEnabled) {
            alarmManager.cancel(pending)
            return
        }

        val triggerAt = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 7)
            set(Calendar.MINUTE, 30)
            set(Calendar.SECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            triggerAt.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pending
        )
    }

    fun checkAndNotify(
        context: Context,
        sabbathEnabled: Boolean,
        holidayEnabled: Boolean,
        language: DisplayLanguage
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannel(context)

        val today = LocalDate.now()
        val tomorrow = today.plusDays(1)
        val todayLunar = PaOCalendarEngine.localDateToPaOLunarDate(today)
        val tomorrowLunar = PaOCalendarEngine.localDateToPaOLunarDate(tomorrow)

        if (sabbathEnabled) {
            val message = when {
                todayLunar.isSabbath -> when (language) {
                    DisplayLanguage.MYANMAR_BILINGUAL -> "ယနေ့သည် ဥပုသ်နေ့ ဖြစ်ပါသည်။"
                    DisplayLanguage.THAI -> "วันนี้เป็นวันพระ (วันอุโบสถ)"
                    DisplayLanguage.ENGLISH -> "Today is Uposatha Sabbath Day."
                    DisplayLanguage.PAO_ONLY, DisplayLanguage.PAO_BILINGUAL -> "ဟန်ႏနီꩻနဝ်ꩻ ဥပုသ်နီꩻသွူ (Today is Uposatha Sabbath)."
                    else -> "ယနေ့သည် ဥပုသ်နေ့ ဖြစ်ပါသည်။"
                }
                todayLunar.isSabbathEve || tomorrowLunar.isSabbath -> when (language) {
                    DisplayLanguage.MYANMAR_BILINGUAL -> "မနက်ဖြန်သည် ဥပုသ်နေ့ ဖြစ်ပါသည်။ (ယနေ့ အဖိတ်နေ့)"
                    DisplayLanguage.THAI -> "พรุ่งนี้เป็นวันพระ (วันนี้วันโกน)"
                    DisplayLanguage.ENGLISH -> "Tomorrow is Uposatha Sabbath Day (Today is Sabbath Eve)."
                    DisplayLanguage.PAO_ONLY, DisplayLanguage.PAO_BILINGUAL -> "မွူးရဝ်ꩻနီꩻနဝ်ꩻ ဥပုသ်နီꩻသွူ (Sabbath tomorrow)."
                    else -> "မနက်ဖြန်သည် ဥပုသ်နေ့ ဖြစ်ပါသည်။"
                }
                else -> null
            }
            if (message != null) {
                val notifTitle = when (language) {
                    DisplayLanguage.MYANMAR_BILINGUAL -> "ပအိုဝ်းပြက္ခဒိန် • ဥပုသ်နေ့"
                    DisplayLanguage.THAI -> "ปฏิทินปะโอ • แจ้งเตือนวันพระ"
                    DisplayLanguage.ENGLISH -> "Pa'O Calendar • Sabbath"
                    DisplayLanguage.PAO_ONLY, DisplayLanguage.PAO_BILINGUAL -> "ပအိုဝ်ႏပြက္ခဒိန် • ဥပုသ်နီꩻ"
                    else -> "ပြက္ခဒိန် • ဥပုသ်နေ့"
                }
                postNotification(
                    context = context,
                    notificationId = NOTIF_ID_SABBATH,
                    title = notifTitle,
                    body = message
                )
            }
        }

        if (holidayEnabled) {
            val todayH = todayLunar.holidays.firstOrNull()
            val tomorrowH = tomorrowLunar.holidays.firstOrNull()
            val message = when {
                todayH != null -> when (language) {
                    DisplayLanguage.MYANMAR_BILINGUAL -> "ယနေ့: ${todayH.titleMm} (${todayH.titleEn})"
                    DisplayLanguage.THAI -> "วันนี้: ${todayH.localizedTitleShort(language)}"
                    DisplayLanguage.ENGLISH -> "Today: ${todayH.titleEn}"
                    DisplayLanguage.PAO_ONLY, DisplayLanguage.PAO_BILINGUAL -> "ဟန်ႏနီꩻ: ${todayH.titlePao} (${todayH.titleEn})"
                    else -> "ယနေ့: ${todayH.titleMm} (${todayH.titleEn})"
                }
                tomorrowH != null -> when (language) {
                    DisplayLanguage.MYANMAR_BILINGUAL -> "မနက်ဖြန်: ${tomorrowH.titleMm} (${tomorrowH.titleEn})"
                    DisplayLanguage.THAI -> "พรุ่งนี้: ${tomorrowH.localizedTitleShort(language)}"
                    DisplayLanguage.ENGLISH -> "Tomorrow: ${tomorrowH.titleEn}"
                    DisplayLanguage.PAO_ONLY, DisplayLanguage.PAO_BILINGUAL -> "မွူးရဝ်ꩻနီꩻ: ${tomorrowH.titlePao} (${tomorrowH.titleEn})"
                    else -> "မနက်ဖြန်: ${tomorrowH.titleMm} (${tomorrowH.titleEn})"
                }
                else -> null
            }
            if (message != null) {
                val notifTitle = when (language) {
                    DisplayLanguage.MYANMAR_BILINGUAL -> "ပအိုဝ်းပြက္ခဒိန် • ပွဲတော်နှင့် ရုံးပိတ်ရက်"
                    DisplayLanguage.THAI -> "ปฏิทินปะโอ • วันสำคัญและวันหยุด"
                    DisplayLanguage.ENGLISH -> "Pa'O Calendar • Holiday"
                    DisplayLanguage.PAO_ONLY, DisplayLanguage.PAO_BILINGUAL -> "ပအိုဝ်ႏပြက္ခဒိန် • ပွယ်ꩻတန်/ရုံးပိတ်ရက်"
                    else -> "ပြက္ခဒိန် • ပွဲတော်နှင့် ရုံးပိတ်ရက်"
                }
                postNotification(
                    context = context,
                    notificationId = NOTIF_ID_HOLIDAY,
                    title = notifTitle,
                    body = message
                )
            }
        }
    }

    private fun postNotification(
        context: Context,
        notificationId: Int,
        title: String,
        body: String
    ) {
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPending = PendingIntent.getActivity(
            context,
            notificationId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(contentPending)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(notificationId, notification)
    }
}
