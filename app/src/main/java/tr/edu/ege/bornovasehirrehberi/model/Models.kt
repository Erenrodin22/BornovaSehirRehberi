package tr.edu.ege.bornovasehirrehberi.model

import android.location.Location
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Hafta 2 & Hafta 7 (Model Katmanı ve Kotlin Data Classes):
 * Uygulamanın temel veri modelleri: Kullanıcı (User), Mekan/Etkinlik (Place) ve Yorum (Review).
 */
data class User(
    val id: Long,
    val username: String,
    val fullName: String,
    val bio: String,
    val createdAt: Long
)

data class Place(
    val id: Long,
    val title: String,
    val category: PlaceCategory,
    val description: String,
    val address: String,
    val workingHours: String,
    val latitude: Double,
    val longitude: Double,
    val imageUri: String?,
    val createdByUserId: Long,
    val createdByName: String,
    val averageRating: Float,
    val reviewCount: Int,
    val isSaved: Boolean,
    val createdAt: Long
) {
    /**
     * Kullanıcının güncel GPS koordinatı ile mekan arasındaki kuş uçuşu mesafeyi metre cinsinden hesaplar.
     * Android Location.distanceBetween mevcut olmadığında (örn. saf JVM birim testlerinde) Haversine formülü kullanılır.
     */
    fun distanceMetersFrom(userLat: Double, userLng: Double): Float {
        return try {
            val results = FloatArray(1)
            Location.distanceBetween(userLat, userLng, latitude, longitude, results)
            if (results[0] > 0f || (userLat == latitude && userLng == longitude)) {
                results[0]
            } else {
                haversineMeters(userLat, userLng, latitude, longitude)
            }
        } catch (_: Throwable) {
            haversineMeters(userLat, userLng, latitude, longitude)
        }
    }

    /**
     * Mesafeyi kullanıcı dostu Türkçe metin olarak döndürür (Örn: "320 m" veya "1.4 km").
     */
    fun formattedDistanceFrom(userLat: Double, userLng: Double): String {
        val meters = distanceMetersFrom(userLat, userLng)
        return if (meters < 1000f) {
            "${meters.toInt()} m"
        } else {
            String.format(Locale.US, "%.1f km", meters / 1000f)
        }
    }

    companion object {
        private fun haversineMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Float {
            val earthRadius = 6371000.0
            val dLat = Math.toRadians(lat2 - lat1)
            val dLon = Math.toRadians(lon2 - lon1)
            val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
            val c = 2 * atan2(sqrt(a), sqrt(1 - a))
            return (earthRadius * c).toFloat()
        }
    }
}

data class Review(
    val id: Long,
    val placeId: Long,
    val userId: Long,
    val username: String,
    val userFullName: String,
    val rating: Int,
    val comment: String,
    val createdAt: Long
)
