package tr.edu.ege.bornovasehirrehberi.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import tr.edu.ege.bornovasehirrehberi.R
import tr.edu.ege.bornovasehirrehberi.data.CityGuideRepository
import tr.edu.ege.bornovasehirrehberi.data.SessionManager
import tr.edu.ege.bornovasehirrehberi.ui.MainActivity

/**
 * Hafta 12 (Services - ForegroundService Uygulaması):
 * Hocanın ForegorundApp örneğindeki yapıya uygun olarak geliştirilmiş Ön Plan Keşif Servisi.
 * Açıldığında kullanıcının Bornova'daki son bilinen konumuna 1.5 km mesafedeki mekan ve etkinliklerin
 * sayısını hesaplar ve durum çubuğunda kalıcı bir bildirim olarak sunar.
 */
class NearbyDiscoveryService : Service() {

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        createNotificationChannel()

        val session = SessionManager(this)
        val (userLat, userLng) = session.getLastLocation()
        val places = CityGuideRepository.getInstance(this).getPlaces(session.loggedInUserId)
        val nearbyPlaces = places.filter { it.distanceMetersFrom(userLat, userLng) <= 1500f }
        val topPlaceTitle = nearbyPlaces.maxByOrNull { it.averageRating }?.title
            ?: "Ege Üniversitesi Merkez Kütüphanesi"

        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            this.flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val contentText =
            "1.5 km çevrenizde ${nearbyPlaces.size} nokta aktif • Önerilen: $topPlaceTitle"

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Bornova Keşif Radarı Aktif")
            .setContentText(contentText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(contentText))
            .setSmallIcon(R.drawable.ic_my_location)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        } catch (_: Exception) {
            stopSelf()
        }

        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Bornova Yakın Mekan Keşif Servisi",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Yakındaki Bornova mekan ve etkinliklerinin özetini gösterir"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_ID = "bornova_discovery_foreground_channel"
        const val NOTIFICATION_ID = 49501

        fun start(context: Context) {
            val intent = Intent(context, NearbyDiscoveryService::class.java)
            ContextCompatStart.startForegroundSafe(context, intent)
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, NearbyDiscoveryService::class.java))
        }
    }
}

private object ContextCompatStart {
    fun startForegroundSafe(context: Context, intent: Intent) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        } catch (_: Exception) {
        }
    }
}
