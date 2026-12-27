package tr.edu.ege.bornovasehirrehberi.data

import android.content.Context

/**
 * Hafta 11-14 (SharedPreferences / QueryPreferences Kalıbı):
 * Aktif kullanıcı oturumunu, son bilinen GPS koordinatını ve arka plan keşif servisi tercihini
 * cihaz hafızasında anahtar-değer (key-value) çiftleri olarak kalıcı biçimde saklar.
 */
class SessionManager(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /** Giriş yapmış aktif kullanıcının veritabanı birincil anahtarı (yoksa -1L) */
    var loggedInUserId: Long
        get() = prefs.getLong(KEY_USER_ID, -1L)
        private set(value) = prefs.edit().putLong(KEY_USER_ID, value).apply()

    /** Giriş yapmış aktif kullanıcının kullanıcı adı */
    var loggedInUsername: String
        get() = prefs.getString(KEY_USERNAME, "") ?: ""
        private set(value) = prefs.edit().putString(KEY_USERNAME, value).apply()

    /** Hafta 12 Ön Plan Keşif Servisi (NearbyDiscoveryService) anahtarının açık/kapalı durumu */
    var isDiscoveryServiceEnabled: Boolean
        get() = prefs.getBoolean(KEY_DISCOVERY_SERVICE, false)
        set(value) = prefs.edit().putBoolean(KEY_DISCOVERY_SERVICE, value).apply()

    /** Geçerli bir kullanıcı oturumu olup olmadığını döndürür */
    val isLoggedIn: Boolean
        get() = loggedInUserId > 0L

    /** Başarılı giriş veya kayıt sonrasında kullanıcı oturumunu cihaz hafızasına yazar. */
    fun saveLoginSession(userId: Long, username: String) {
        prefs.edit()
            .putLong(KEY_USER_ID, userId)
            .putString(KEY_USERNAME, username)
            .apply()
    }

    /** Kullanıcı çıkış yaptığında oturum bilgilerini temizler. */
    fun clearSession() {
        prefs.edit()
            .remove(KEY_USER_ID)
            .remove(KEY_USERNAME)
            .putBoolean(KEY_DISCOVERY_SERVICE, false)
            .apply()
    }

    /** Alınan son geçerli GPS koordinatını çevrimdışı kullanım için kaydeder. */
    fun saveLastLocation(lat: Double, lng: Double) {
        prefs.edit()
            .putString(KEY_LAST_LAT, lat.toString())
            .putString(KEY_LAST_LNG, lng.toString())
            .apply()
    }

    /** Kayıtlı son konumu döndürür; daha önce konum kaydedilmemişse Ege Kampüs merkezini verir. */
    fun getLastLocation(): Pair<Double, Double> {
        val lat = prefs.getString(KEY_LAST_LAT, null)?.toDoubleOrNull()
            ?: BornovaSeedData.DEFAULT_EGE_CAMPUS_LAT
        val lng = prefs.getString(KEY_LAST_LNG, null)?.toDoubleOrNull()
            ?: BornovaSeedData.DEFAULT_EGE_CAMPUS_LNG
        return lat to lng
    }

    companion object {
        private const val PREFS_NAME = "bornova_rehber_prefs"
        private const val KEY_USER_ID = "logged_in_user_id"
        private const val KEY_USERNAME = "logged_in_username"
        private const val KEY_DISCOVERY_SERVICE = "discovery_service_enabled"
        private const val KEY_LAST_LAT = "last_lat"
        private const val KEY_LAST_LNG = "last_lng"
    }
}
