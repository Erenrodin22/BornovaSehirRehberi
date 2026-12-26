package tr.edu.ege.bornovasehirrehberi.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import tr.edu.ege.bornovasehirrehberi.data.BornovaSeedData

/**
 * Hocanın Paylaştığı Yardımcı Kaynaklar (Android Developers Location & Vogella Location API):
 * Hem Google Play Services FusedLocationProviderClient hem de klasik Android LocationManager
 * (GPS_PROVIDER ve NETWORK_PROVIDER) API'lerini hibrit olarak kullanır.
 * Böylece Play Services bulunmayan emülatörlerde dahi konum sorunsuz alınır.
 */
class LocationHelper(private val context: Context) {

    private val appContext = context.applicationContext
    private val fusedClient = LocationServices.getFusedLocationProviderClient(appContext)
    private val locationManager =
        appContext.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    fun isGpsOrNetworkEnabled(): Boolean {
        return try {
            locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Güncel konumu ister; alınamazsa veya izin yoksa güvenli biçimde Ege Üniversitesi Kampüsü
     * varsayılan koordinatına (38.4589, 27.2280) geri döner.
     */
    @SuppressLint("MissingPermission")
    fun fetchCurrentLocation(onResult: (lat: Double, lng: Double, isRealGps: Boolean) -> Unit) {
        if (!hasLocationPermission()) {
            onResult(
                BornovaSeedData.DEFAULT_EGE_CAMPUS_LAT,
                BornovaSeedData.DEFAULT_EGE_CAMPUS_LNG,
                false
            )
            return
        }

        var delivered = false
        fun deliverOnce(lat: Double, lng: Double, isReal: Boolean) {
            if (!delivered) {
                delivered = true
                onResult(lat, lng, isReal)
            }
        }

        // 1. Önce FusedLocationProviderClient ile yüksek doğruluklu güncel konum dene
        try {
            val tokenSource = CancellationTokenSource()
            fusedClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, tokenSource.token)
                .addOnSuccessListener { loc: Location? ->
                    if (loc != null) {
                        deliverOnce(loc.latitude, loc.longitude, true)
                    } else {
                        tryLocationManagerFallback(::deliverOnce)
                    }
                }
                .addOnFailureListener {
                    tryLocationManagerFallback(::deliverOnce)
                }
        } catch (_: Throwable) {
            tryLocationManagerFallback(::deliverOnce)
        }
    }

    /**
     * Vogella Android Location API rehberindeki klasik LocationManager yedek mekanizması.
     */
    @SuppressLint("MissingPermission")
    private fun tryLocationManagerFallback(
        deliver: (lat: Double, lng: Double, isReal: Boolean) -> Unit
    ) {
        try {
            val gpsLast = if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            } else null

            val netLast = if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            } else null

            val bestLast = when {
                gpsLast != null && netLast != null ->
                    if (gpsLast.time >= netLast.time) gpsLast else netLast
                gpsLast != null -> gpsLast
                else -> netLast
            }

            if (bestLast != null) {
                deliver(bestLast.latitude, bestLast.longitude, true)
                return
            }

            val activeProvider = when {
                locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ->
                    LocationManager.GPS_PROVIDER
                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) ->
                    LocationManager.NETWORK_PROVIDER
                else -> null
            }

            if (activeProvider != null) {
                val singleUpdateListener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        locationManager.removeUpdates(this)
                        deliver(location.latitude, location.longitude, true)
                    }

                    @Deprecated("Deprecated in API")
                    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                    override fun onProviderEnabled(provider: String) {}
                    override fun onProviderDisabled(provider: String) {}
                }
                locationManager.requestLocationUpdates(
                    activeProvider,
                    0L,
                    0f,
                    singleUpdateListener,
                    Looper.getMainLooper()
                )
                // Emülatörde GPS sinyali hiç gönderilmezse kullanıcıyı bekletmemek için 2.5 sn sonra varsayılan konum:
                android.os.Handler(Looper.getMainLooper()).postDelayed({
                    try {
                        locationManager.removeUpdates(singleUpdateListener)
                    } catch (_: Exception) {
                    }
                    deliver(
                        BornovaSeedData.DEFAULT_EGE_CAMPUS_LAT,
                        BornovaSeedData.DEFAULT_EGE_CAMPUS_LNG,
                        false
                    )
                }, 2500L)
            } else {
                deliver(
                    BornovaSeedData.DEFAULT_EGE_CAMPUS_LAT,
                    BornovaSeedData.DEFAULT_EGE_CAMPUS_LNG,
                    false
                )
            }
        } catch (_: Exception) {
            deliver(
                BornovaSeedData.DEFAULT_EGE_CAMPUS_LAT,
                BornovaSeedData.DEFAULT_EGE_CAMPUS_LNG,
                false
            )
        }
    }

    companion object {
        /**
         * Android Studio emülatörleri varsayılan olarak California (37.42, -122.08) koordinatında açılır.
         * Kullanıcı İzmir dışında çok uzak bir emülatör koordinatındaysa haritanın Bornova pinlerini
         * ilk bakışta gösterebilmesi için İzmir çevresinde olup olmadığını kontrol eder.
         */
        fun isWithinIzmirRegion(lat: Double, lng: Double): Boolean {
            return lat in 37.8..39.4 && lng in 26.2..28.5
        }
    }
}
