package tr.edu.ege.bornovasehirrehberi.service

import android.Manifest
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
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import tr.edu.ege.bornovasehirrehberi.R
import tr.edu.ege.bornovasehirrehberi.ui.PlaceDetailActivity

/**
 * Hafta 13 & Hafta 14 (AlarmManager + BroadcastReceiver + Notification):
 * Hocanın NotificationApp / ReminderBroadcast örneğine uygun olarak kullanıcının seçtiği
 * bir etkinlik veya mekan ziyareti için zamanlanmış bildirim hatırlatıcısı üretir.
 */
class EventReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_EVENT_REMINDER) return

        val placeId = intent.getLongExtra(EXTRA_PLACE_ID, -1L)
        val placeTitle = intent.getStringExtra(EXTRA_PLACE_TITLE) ?: "Bornova Etkinliği"
        val placeCategory = intent.getStringExtra(EXTRA_PLACE_CATEGORY) ?: "Etkinlik"
        val placeAddress = intent.getStringExtra(EXTRA_PLACE_ADDRESS) ?: "Bornova / İzmir"

        createReminderChannel(context)

        // Bildirime tıklandığında doğrudan ilgili mekanın detay ekranını aç
        val detailIntent = PlaceDetailActivity.newIntent(context, placeId).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            placeId.toInt(),
            detailIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val message = "$placeCategory ziyareti zamanı geldi!\nKonum: $placeAddress"

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_alarm)
            .setContentTitle("Hatırlatıcı: $placeTitle")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(contentPendingIntent)
            .setAutoCancel(true)
            .build()

        // Android 13+ POST_NOTIFICATIONS izin kontrolü
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            NotificationManagerCompat.from(context)
                .notify(49600 + placeId.toInt(), notification)
        }
    }

    private fun createReminderChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Etkinlik ve Mekan Hatırlatıcıları",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Zamanlanmış mekan ve etkinlik ziyaret bildirimleri"
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val ACTION_EVENT_REMINDER = "tr.edu.ege.bornovasehirrehberi.ACTION_EVENT_REMINDER"
        const val CHANNEL_ID = "bornova_event_reminder_channel"
        const val EXTRA_PLACE_ID = "extra_place_id"
        const val EXTRA_PLACE_TITLE = "extra_place_title"
        const val EXTRA_PLACE_CATEGORY = "extra_place_category"
        const val EXTRA_PLACE_ADDRESS = "extra_place_address"
    }
}

/**
 * AlarmManager üzerinden hatırlatıcı planlayan yardımcı nesne (Hafta 13).
 */
object EventReminderScheduler {

    fun scheduleReminder(
        context: Context,
        placeId: Long,
        placeTitle: String,
        placeCategory: String,
        placeAddress: String,
        delayMillis: Long
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val triggerAtMillis = System.currentTimeMillis() + delayMillis

        val broadcastIntent = Intent(context, EventReminderReceiver::class.java).apply {
            action = EventReminderReceiver.ACTION_EVENT_REMINDER
            putExtra(EventReminderReceiver.EXTRA_PLACE_ID, placeId)
            putExtra(EventReminderReceiver.EXTRA_PLACE_TITLE, placeTitle)
            putExtra(EventReminderReceiver.EXTRA_PLACE_CATEGORY, placeCategory)
            putExtra(EventReminderReceiver.EXTRA_PLACE_ADDRESS, placeAddress)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            placeId.toInt(),
            broadcastIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Özel exact-alarm izni gerektirmeyen, Doze modunda da çalışan güvenli AlarmManager çağrısı:
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        } else {
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }
}
