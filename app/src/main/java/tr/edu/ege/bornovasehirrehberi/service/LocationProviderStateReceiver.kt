package tr.edu.ege.bornovasehirrehberi.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.location.LocationManager

/**
 * Hafta 14 (Dinamik BroadcastReceiver):
 * Kullanıcı cihazın GPS / Konum servisini açıp kapattığında sistem tarafından yayınlanan
 * LocationManager.PROVIDERS_CHANGED_ACTION yayınını yakalayarak harita ekranını bilgilendirir.
 */
class LocationProviderStateReceiver(
    private val onProviderChanged: (isLocationEnabled: Boolean) -> Unit
) : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == LocationManager.PROVIDERS_CHANGED_ACTION) {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val enabled = try {
                lm.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                    lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
            } catch (_: Exception) {
                false
            }
            onProviderChanged(enabled)
        }
    }
}
