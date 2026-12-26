package tr.edu.ege.bornovasehirrehberi.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import tr.edu.ege.bornovasehirrehberi.data.CityGuideDbSchema.PlacesTable
import tr.edu.ege.bornovasehirrehberi.data.CityGuideDbSchema.ReviewsTable
import tr.edu.ege.bornovasehirrehberi.data.CityGuideDbSchema.SavedPlacesTable
import tr.edu.ege.bornovasehirrehberi.data.CityGuideDbSchema.UsersTable
import tr.edu.ege.bornovasehirrehberi.model.Place
import tr.edu.ege.bornovasehirrehberi.model.PlaceCategory
import tr.edu.ege.bornovasehirrehberi.model.Review
import tr.edu.ege.bornovasehirrehberi.model.User

/**
 * Hafta 4 & Hafta 9 (Singleton Veri Havuzu - CrimeLab Kalıbı):
 * Uygulama genelinde kullanıcı kimlik doğrulama, mekan listeleme/filtreleme, yeni nokta ekleme,
 * yorum/puan bırakma ve çevrimdışı favori kaydetme işlemlerini ContentValues ve SQLite ile yönetir.
 */
class CityGuideRepository private constructor(context: Context) {

    private val dbHelper = CityGuideDatabaseHelper(context.applicationContext)
    private val database: SQLiteDatabase
        get() = dbHelper.writableDatabase

    // -------------------- KULLANICI GİRİŞ / KAYIT İŞLEMLERİ (AuthScreen) --------------------

    sealed class AuthResult {
        data class Success(val user: User) : AuthResult()
        data class Error(val message: String) : AuthResult()
    }

    /**
     * Kullanıcı adı ve şifre ile giriş doğrulaması yapar.
     */
    fun login(username: String, password: String): AuthResult {
        val cleanUser = username.trim()
        if (cleanUser.isEmpty() || password.isEmpty()) {
            return AuthResult.Error("Lütfen kullanıcı adı ve şifrenizi girin.")
        }

        val cursor = database.query(
            UsersTable.NAME,
            null,
            "${UsersTable.Cols.USERNAME} = ? COLLATE NOCASE AND ${UsersTable.Cols.PASSWORD} = ?",
            arrayOf(cleanUser, password),
            null,
            null,
            null
        )

        UserCursorWrapper(cursor).use { wrapper ->
            return if (wrapper.moveToFirst()) {
                AuthResult.Success(wrapper.getUser())
            } else {
                AuthResult.Error("Kullanıcı adı veya şifre hatalı.")
            }
        }
    }

    /**
     * Yeni kullanıcı kaydı oluşturur ve başarılıysa oluşturulan User nesnesini döndürür.
     */
    fun register(username: String, password: String, fullName: String, bio: String = ""): AuthResult {
        val cleanUser = username.trim()
        val cleanName = fullName.trim().ifEmpty { cleanUser }

        if (cleanUser.length < 3) {
            return AuthResult.Error("Kullanıcı adı en az 3 karakter olmalıdır.")
        }
        if (password.length < 4) {
            return AuthResult.Error("Şifre en az 4 karakter olmalıdır.")
        }

        // Aynı kullanıcı adı var mı kontrol et
        database.query(
            UsersTable.NAME,
            arrayOf(UsersTable.Cols.ID),
            "${UsersTable.Cols.USERNAME} = ? COLLATE NOCASE",
            arrayOf(cleanUser),
            null,
            null,
            null
        ).use { existing ->
            if (existing.moveToFirst()) {
                return AuthResult.Error("Bu kullanıcı adı zaten alınmış.")
            }
        }

        val now = System.currentTimeMillis()
        val values = ContentValues().apply {
            put(UsersTable.Cols.USERNAME, cleanUser)
            put(UsersTable.Cols.PASSWORD, password)
            put(UsersTable.Cols.FULL_NAME, cleanName)
            put(UsersTable.Cols.BIO, bio.trim().ifEmpty { "Bornova Şehir Rehberi üyesi" })
            put(UsersTable.Cols.CREATED_AT, now)
        }

        val newId = database.insert(UsersTable.NAME, null, values)
        if (newId <= 0L) {
            return AuthResult.Error("Kayıt sırasında bir veritabanı hatası oluştu.")
        }
        val created = getUserById(newId)
        return if (created != null) AuthResult.Success(created) else AuthResult.Error("Kullanıcı okunamadı.")
    }

    fun getUserById(userId: Long): User? {
        if (userId <= 0L) return null
        val cursor = database.query(
            UsersTable.NAME,
            null,
            "${UsersTable.Cols.ID} = ?",
            arrayOf(userId.toString()),
            null,
            null,
            null
        )
        UserCursorWrapper(cursor).use { wrapper ->
            return if (wrapper.moveToFirst()) wrapper.getUser() else null
        }
    }

    // -------------------- MEKAN & ETKİNLİK SORGULAMA VE CRUD İŞLEMLERİ --------------------

    /**
     * Mekanları ortalama yıldız puanı, yorum sayısı, ekleyen kullanıcı adı ve aktif kullanıcının
     * favori durumuyla birlikte tek bir verimli SQL sorgusuyla getirir.
     */
    fun getPlaces(
        currentUserId: Long,
        categoryFilter: PlaceCategory? = null,
        searchQuery: String = ""
    ): List<Place> {
        val whereClauses = mutableListOf<String>()
        val args = mutableListOf<String>()
        // İlk parametre is_saved alt sorgusundaki user_id için:
        args.add(currentUserId.toString())

        if (categoryFilter != null) {
            whereClauses.add("p.${PlacesTable.Cols.CATEGORY} = ?")
            args.add(categoryFilter.dbKey)
        }

        val trimmedQuery = searchQuery.trim()
        if (trimmedQuery.isNotEmpty()) {
            whereClauses.add(
                "(p.${PlacesTable.Cols.TITLE} LIKE ? OR p.${PlacesTable.Cols.DESCRIPTION} LIKE ? OR p.${PlacesTable.Cols.ADDRESS} LIKE ?)"
            )
            val pattern = "%$trimmedQuery%"
            args.add(pattern)
            args.add(pattern)
            args.add(pattern)
        }

        val whereSql = if (whereClauses.isEmpty()) "" else "WHERE " + whereClauses.joinToString(" AND ")
        val sql = """
            ${basePlaceSelectSql()}
            $whereSql
            ORDER BY p.${PlacesTable.Cols.CREATED_AT} DESC
        """.trimIndent()

        val list = mutableListOf<Place>()
        PlaceCursorWrapper(database.rawQuery(sql, args.toTypedArray())).use { wrapper ->
            while (wrapper.moveToNext()) {
                list.add(wrapper.getPlace())
            }
        }
        return list
    }

    fun getPlaceById(placeId: Long, currentUserId: Long): Place? {
        val sql = """
            ${basePlaceSelectSql()}
            WHERE p.${PlacesTable.Cols.ID} = ?
        """.trimIndent()

        PlaceCursorWrapper(
            database.rawQuery(sql, arrayOf(currentUserId.toString(), placeId.toString()))
        ).use { wrapper ->
            return if (wrapper.moveToFirst()) wrapper.getPlace() else null
        }
    }

    /**
     * Kullanıcının çevrimdışı görüntülemek üzere favorilerine kaydettiği mekanları listeler.
     */
    fun getSavedPlaces(userId: Long): List<Place> {
        val sql = """
            ${basePlaceSelectSql()}
            INNER JOIN ${SavedPlacesTable.NAME} sp_filter
                ON sp_filter.${SavedPlacesTable.Cols.PLACE_ID} = p.${PlacesTable.Cols.ID}
                AND sp_filter.${SavedPlacesTable.Cols.USER_ID} = ?
            ORDER BY sp_filter.${SavedPlacesTable.Cols.SAVED_AT} DESC
        """.trimIndent()

        val list = mutableListOf<Place>()
        PlaceCursorWrapper(
            database.rawQuery(sql, arrayOf(userId.toString(), userId.toString()))
        ).use { wrapper ->
            while (wrapper.moveToNext()) {
                list.add(wrapper.getPlace())
            }
        }
        return list
    }

    /**
     * Kullanıcının kendi eklediği mekan ve etkinlikleri profil ekranında yönetebilmesi için getirir.
     */
    fun getPlacesCreatedByUser(userId: Long): List<Place> {
        val sql = """
            ${basePlaceSelectSql()}
            WHERE p.${PlacesTable.Cols.CREATED_BY_USER_ID} = ?
            ORDER BY p.${PlacesTable.Cols.CREATED_AT} DESC
        """.trimIndent()

        val list = mutableListOf<Place>()
        PlaceCursorWrapper(
            database.rawQuery(sql, arrayOf(userId.toString(), userId.toString()))
        ).use { wrapper ->
            while (wrapper.moveToNext()) {
                list.add(wrapper.getPlace())
            }
        }
        return list
    }

    /**
     * Yeni mekan veya etkinlik noktası ekler (AddPlaceScreen).
     */
    fun addPlace(
        title: String,
        category: PlaceCategory,
        description: String,
        address: String,
        workingHours: String,
        latitude: Double,
        longitude: Double,
        imageUri: String?,
        createdByUserId: Long
    ): Long {
        val values = ContentValues().apply {
            put(PlacesTable.Cols.TITLE, title.trim())
            put(PlacesTable.Cols.CATEGORY, category.dbKey)
            put(PlacesTable.Cols.DESCRIPTION, description.trim())
            put(PlacesTable.Cols.ADDRESS, address.trim())
            put(PlacesTable.Cols.WORKING_HOURS, workingHours.trim())
            put(PlacesTable.Cols.LATITUDE, latitude)
            put(PlacesTable.Cols.LONGITUDE, longitude)
            put(PlacesTable.Cols.IMAGE_URI, imageUri)
            put(PlacesTable.Cols.CREATED_BY_USER_ID, createdByUserId)
            put(PlacesTable.Cols.CREATED_AT, System.currentTimeMillis())
        }
        return database.insert(PlacesTable.NAME, null, values)
    }

    /**
     * Kullanıcının kendi eklediği mekanı düzenlemesini sağlar (SavedPlacesScreen yönetimi).
     */
    fun updatePlace(
        placeId: Long,
        title: String,
        category: PlaceCategory,
        description: String,
        address: String,
        workingHours: String,
        latitude: Double,
        longitude: Double,
        imageUri: String?
    ): Boolean {
        val values = ContentValues().apply {
            put(PlacesTable.Cols.TITLE, title.trim())
            put(PlacesTable.Cols.CATEGORY, category.dbKey)
            put(PlacesTable.Cols.DESCRIPTION, description.trim())
            put(PlacesTable.Cols.ADDRESS, address.trim())
            put(PlacesTable.Cols.WORKING_HOURS, workingHours.trim())
            put(PlacesTable.Cols.LATITUDE, latitude)
            put(PlacesTable.Cols.LONGITUDE, longitude)
            put(PlacesTable.Cols.IMAGE_URI, imageUri)
        }
        val updated = database.update(
            PlacesTable.NAME,
            values,
            "${PlacesTable.Cols.ID} = ?",
            arrayOf(placeId.toString())
        )
        return updated > 0
    }

    /**
     * Kullanıcının eklediği bir noktayı siler.
     */
    fun deletePlace(placeId: Long, requestingUserId: Long): Boolean {
        val deleted = database.delete(
            PlacesTable.NAME,
            "${PlacesTable.Cols.ID} = ? AND ${PlacesTable.Cols.CREATED_BY_USER_ID} = ?",
            arrayOf(placeId.toString(), requestingUserId.toString())
        )
        return deleted > 0
    }

    /**
     * Favoriye ekle / çıkar (Toggle) işlemi. Yeni durumu (true = kaydedildi, false = çıkarıldı) döndürür.
     */
    fun toggleSavedPlace(userId: Long, placeId: Long): Boolean {
        val isCurrentlySaved = database.query(
            SavedPlacesTable.NAME,
            arrayOf(SavedPlacesTable.Cols.PLACE_ID),
            "${SavedPlacesTable.Cols.USER_ID} = ? AND ${SavedPlacesTable.Cols.PLACE_ID} = ?",
            arrayOf(userId.toString(), placeId.toString()),
            null,
            null,
            null
        ).use { it.moveToFirst() }

        return if (isCurrentlySaved) {
            database.delete(
                SavedPlacesTable.NAME,
                "${SavedPlacesTable.Cols.USER_ID} = ? AND ${SavedPlacesTable.Cols.PLACE_ID} = ?",
                arrayOf(userId.toString(), placeId.toString())
            )
            false
        } else {
            val values = ContentValues().apply {
                put(SavedPlacesTable.Cols.USER_ID, userId)
                put(SavedPlacesTable.Cols.PLACE_ID, placeId)
                put(SavedPlacesTable.Cols.SAVED_AT, System.currentTimeMillis())
            }
            database.insertWithOnConflict(
                SavedPlacesTable.NAME,
                null,
                values,
                SQLiteDatabase.CONFLICT_REPLACE
            )
            true
        }
    }

    // -------------------- YORUM VE YILDIZ PUANI İŞLEMLERİ (PlaceDetailScreen) --------------------

    fun getReviewsForPlace(placeId: Long): List<Review> {
        val sql = """
            SELECT r.*,
                   u.${UsersTable.Cols.USERNAME} AS author_username,
                   u.${UsersTable.Cols.FULL_NAME} AS author_full_name
            FROM ${ReviewsTable.NAME} r
            INNER JOIN ${UsersTable.NAME} u
                ON u.${UsersTable.Cols.ID} = r.${ReviewsTable.Cols.USER_ID}
            WHERE r.${ReviewsTable.Cols.PLACE_ID} = ?
            ORDER BY r.${ReviewsTable.Cols.CREATED_AT} DESC
        """.trimIndent()

        val reviews = mutableListOf<Review>()
        ReviewCursorWrapper(database.rawQuery(sql, arrayOf(placeId.toString()))).use { wrapper ->
            while (wrapper.moveToNext()) {
                reviews.add(wrapper.getReview())
            }
        }
        return reviews
    }

    /**
     * Bir mekana 1-5 arası yıldız puanı ve yorum ekler.
     */
    fun addReview(placeId: Long, userId: Long, rating: Int, comment: String): Long {
        val clampedRating = rating.coerceIn(1, 5)
        val values = ContentValues().apply {
            put(ReviewsTable.Cols.PLACE_ID, placeId)
            put(ReviewsTable.Cols.USER_ID, userId)
            put(ReviewsTable.Cols.RATING, clampedRating)
            put(ReviewsTable.Cols.COMMENT, comment.trim())
            put(ReviewsTable.Cols.CREATED_AT, System.currentTimeMillis())
        }
        return database.insert(ReviewsTable.NAME, null, values)
    }

    fun getUserReviewCount(userId: Long): Int {
        database.rawQuery(
            "SELECT COUNT(*) FROM ${ReviewsTable.NAME} WHERE ${ReviewsTable.Cols.USER_ID} = ?",
            arrayOf(userId.toString())
        ).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
    }

    private fun basePlaceSelectSql(): String = """
        SELECT p.*,
               u.${UsersTable.Cols.FULL_NAME} AS creator_name,
               COALESCE((SELECT AVG(r.${ReviewsTable.Cols.RATING})
                         FROM ${ReviewsTable.NAME} r
                         WHERE r.${ReviewsTable.Cols.PLACE_ID} = p.${PlacesTable.Cols.ID}), 0.0) AS avg_rating,
               (SELECT COUNT(*)
                FROM ${ReviewsTable.NAME} r2
                WHERE r2.${ReviewsTable.Cols.PLACE_ID} = p.${PlacesTable.Cols.ID}) AS review_count,
               EXISTS(SELECT 1
                      FROM ${SavedPlacesTable.NAME} sp
                      WHERE sp.${SavedPlacesTable.Cols.PLACE_ID} = p.${PlacesTable.Cols.ID}
                        AND sp.${SavedPlacesTable.Cols.USER_ID} = ?) AS is_saved
        FROM ${PlacesTable.NAME} p
        LEFT JOIN ${UsersTable.NAME} u
            ON u.${UsersTable.Cols.ID} = p.${PlacesTable.Cols.CREATED_BY_USER_ID}
    """.trimIndent()

    companion object {
        @Volatile
        private var INSTANCE: CityGuideRepository? = null

        fun getInstance(context: Context): CityGuideRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: CityGuideRepository(context.applicationContext).also { INSTANCE = it }
            }
        }

        /**
         * Birim testlerinde temiz veritabanı örneği ile çalışabilmek için tekil örneği sıfırlar.
         */
        internal fun resetForTesting() {
            synchronized(this) {
                INSTANCE?.dbHelper?.close()
                INSTANCE = null
            }
        }
    }
}
