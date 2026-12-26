package tr.edu.ege.bornovasehirrehberi.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import tr.edu.ege.bornovasehirrehberi.model.Place
import java.util.Locale

/**
 * Hafta 3 & Hafta 10 (Örtülü Intent / Implicit Intents):
 * Proje şartnamesindeki iki temel harici uygulama etkileşimini yerine getirir:
 * 1) "Yol Tarifi Al" butonu ile Google Maps uygulamasını tetikleme.
 * 2) Örtülü Intent (ACTION_SEND) ile mekan/etkinlik bilgilerini harici uygulamalarla paylaşma.
 */
object IntentHelper {

    /**
     * Önce Google Maps navigasyon URI'sini dener; cihazda Google Maps yüklü değilse
     * standart geo: URI'sine, o da yoksa tarayıcı üzerinden Google Maps yol tarifine düşer.
     */
    fun openGoogleMapsDirections(context: Context, place: Place) {
        val lat = place.latitude
        val lng = place.longitude
        val encodedTitle = Uri.encode(place.title)

        // 1. Doğrudan Google Maps yol tarifi örtülü intent'i
        val gmmIntentUri = Uri.parse("google.navigation:q=$lat,$lng")
        val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri).apply {
            setPackage("com.google.android.apps.maps")
        }

        try {
            context.startActivity(mapIntent)
            return
        } catch (_: ActivityNotFoundException) {
            // Cihazda veya emülatörde Google Maps paketi kurulu değilse genel harita intent'i dene
        }

        // 2. Herhangi bir harita uygulaması için geo: örtülü intent'i
        val geoUri = Uri.parse("geo:$lat,$lng?q=$lat,$lng($encodedTitle)")
        val genericMapIntent = Intent(Intent.ACTION_VIEW, geoUri)
        try {
            context.startActivity(genericMapIntent)
            return
        } catch (_: ActivityNotFoundException) {
            // 3. Web tarayıcı üzerinden Google Maps yol tarifi bağlantısı
        }

        val webUri = Uri.parse(
            "https://www.google.com/maps/dir/?api=1&destination=$lat,$lng"
        )
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
        } catch (_: Exception) {
            Toast.makeText(context, "Harita uygulaması bulunamadı.", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Hafta 10 (CriminalIntent & Örtülü Intent ile Veri Paylaşımı):
     * Seçilen mekanın detaylarını ve harita bağlantısını WhatsApp, Mesajlar, E-posta vb.
     * harici uygulamalarla paylaşır.
     */
    fun sharePlaceExternally(context: Context, place: Place) {
        val ratingText = if (place.reviewCount > 0) {
            String.format(Locale.US, "%.1f/5 (%d yorum)", place.averageRating, place.reviewCount)
        } else {
            "Henüz puanlanmadı"
        }
        val mapsUrl = "https://maps.google.com/?q=${place.latitude},${place.longitude}"

        val shareBody = buildString {
            appendLine("📍 ${place.title} (${place.category.displayName})")
            appendLine("⭐ Puan: $ratingText")
            appendLine("🕒 Saatler: ${place.workingHours}")
            appendLine("📫 Adres: ${place.address}")
            appendLine()
            appendLine(place.description)
            appendLine()
            append("🗺️ Konum: $mapsUrl")
        }

        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Bornova Şehir Rehberi: ${place.title}")
            putExtra(Intent.EXTRA_TEXT, shareBody)
        }

        val chooser = Intent.createChooser(sendIntent, "Mekanı Harici Uygulama ile Paylaş")
        context.startActivity(chooser)
    }
}
