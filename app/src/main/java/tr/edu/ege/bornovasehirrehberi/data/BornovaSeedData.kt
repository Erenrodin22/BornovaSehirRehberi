package tr.edu.ege.bornovasehirrehberi.data

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import tr.edu.ege.bornovasehirrehberi.data.CityGuideDbSchema.PlacesTable
import tr.edu.ege.bornovasehirrehberi.data.CityGuideDbSchema.ReviewsTable
import tr.edu.ege.bornovasehirrehberi.data.CityGuideDbSchema.SavedPlacesTable
import tr.edu.ege.bornovasehirrehberi.data.CityGuideDbSchema.UsersTable
import tr.edu.ege.bornovasehirrehberi.model.PlaceCategory

/**
 * Proje Şartnamesi Zorunlu İster:
 * "Proje kontrolünün hızlı yapılabilmesi için hazır yaratılmış; kullanıcılar,
 * mekan ve etkinlik noktaları oluşturunuz."
 *
 * İzmir / Bornova - Ege Üniversitesi Kampüsü ve çevresine ait gerçek koordinatlı
 * mekan, etkinlik, kullanıcı, yorum ve favori verilerini ilk veritabanı kurulumunda yükler.
 */
object BornovaSeedData {

    // GPS izni verilmediğinde veya emülatör varsayılan konumda olduğunda merkez alınacak Ege Kampüs koordinatı
    const val DEFAULT_EGE_CAMPUS_LAT = 38.4589
    const val DEFAULT_EGE_CAMPUS_LNG = 27.2280

    fun seed(db: SQLiteDatabase) {
        val now = System.currentTimeMillis()

        // 1) Hazır Demo Kullanıcılar (Şifre: 1234)
        val erenId = insertUser(
            db = db,
            username = "eren",
            password = "1234",
            fullName = "Eren Rodin",
            bio = "Ege Üniversitesi Bilgisayar Mühendisliği öğrencisi • Kampüs ve Bornova kaşifi",
            createdAt = now - 86_400_000L * 10
        )
        val gokhanId = insertUser(
            db = db,
            username = "gokhan",
            password = "1234",
            fullName = "Gökhan",
            bio = "Ege CENG • Kahve, çalışma mekanları ve açıkhava konserleri meraklısı",
            createdAt = now - 86_400_000L * 8
        )
        val misafirId = insertUser(
            db = db,
            username = "misafir",
            password = "1234",
            fullName = "Kampüs Misafiri",
            bio = "Bornova etkinlik ve kültür rehberi kullanıcısı",
            createdAt = now - 86_400_000L * 5
        )

        // 2) İzmir / Bornova & Ege Üniversitesi Kampüsü Hazır Mekan ve Etkinlik Noktaları (10 Nokta, 5 Kategori)
        val p1 = insertPlace(
            db = db,
            title = "Ege Üniversitesi Merkez Kütüphanesi",
            category = PlaceCategory.CALISMA_ALANI,
            description = "Geniş sessiz çalışma salonları, grup çalışma odaları, yüksek hızlı eduroam bağlantısı ve vize/final dönemlerinde 7/24 açık okuma salonu ile kampüsün kalbi.",
            address = "Ege Üniversitesi Kampüsü, Erzene Mah., 35040 Bornova/İzmir",
            workingHours = "Hafta içi 08:30 - 22:00 (Sınav haftası 7/24)",
            lat = 38.4589,
            lng = 27.2280,
            imageUri = "preset://study_library",
            creatorId = erenId,
            createdAt = now - 86_400_000L * 9
        )

        val p2 = insertPlace(
            db = db,
            title = "Küçükpark Roastery & Üçüncü Nesil Kahve",
            category = PlaceCategory.KAFE,
            description = "Taze kavrulmuş nitelikli kahve çekirdekleri, prizli geniş ahşap masaları ve öğrenci dostu atmosferiyle ders sonrası mola noktası.",
            address = "Kazımdirik Mah. 162. Sok. Küçükpark Meydanı No:14, Bornova/İzmir",
            workingHours = "Her gün 08:00 - 00:30",
            lat = 38.4628,
            lng = 27.2163,
            imageUri = "preset://cafe_roastery",
            creatorId = gokhanId,
            createdAt = now - 86_400_000L * 8
        )

        val p3 = insertPlace(
            db = db,
            title = "Ege Bilgisayar Müh. İnovasyon & Çalışma Alanı",
            category = PlaceCategory.CALISMA_ALANI,
            description = "Proje gruplarının bir araya gelip kod geliştirdiği, beyaz tahta ve çoklu priz donanımlı bölüm ortak çalışma ve seminer alanı.",
            address = "Ege Üniversitesi Mühendislik Fakültesi Bilgisayar Müh. Binası, Bornova/İzmir",
            workingHours = "Pazartesi - Cuma 08:30 - 19:00",
            lat = 38.4578,
            lng = 27.2314,
            imageUri = "preset://study_ceng",
            creatorId = erenId,
            createdAt = now - 86_400_000L * 7
        )

        val p4 = insertPlace(
            db = db,
            title = "Aşık Veysel Açıkhava Tiyatrosu Kampüs Konseri",
            category = PlaceCategory.KONSER,
            description = "5.000 kişilik amfi tiyatroda düzenlenen üniversite gençlik senfonisi ve alternatif rock grupları akşam konseri etkinliği.",
            address = "Aşık Veysel Rekreasyon Alanı, Kazımdirik Mah., Bornova/İzmir",
            workingHours = "Etkinlik Günleri 19:30 - 23:30",
            lat = 38.4547,
            lng = 27.2102,
            imageUri = "preset://concert_amphitheater",
            creatorId = gokhanId,
            createdAt = now - 86_400_000L * 6
        )

        val p5 = insertPlace(
            db = db,
            title = "Ege Kampüs Kültür Sanat & Dijital Sanat Sergisi",
            category = PlaceCategory.SERGI,
            description = "Güzel sanatlar ve mühendislik öğrencilerinin ortak hazırladığı etkileşimli dijital medya, fotoğraf ve çağdaş tasarım sergisi.",
            address = "Ege Üniversitesi Kampüs Kültür Merkezi (Mötbe), Bornova/İzmir",
            workingHours = "Salı - Pazar 10:00 - 18:30",
            lat = 38.4565,
            lng = 27.2238,
            imageUri = "preset://exhibition_motbe",
            creatorId = erenId,
            createdAt = now - 86_400_000L * 5
        )

        val p6 = insertPlace(
            db = db,
            title = "Bornova Büyükpark Kültür ve Dinlenme Alanı",
            category = PlaceCategory.KULTUR_PARK,
            description = "Asırlık çınar ağaçları, yürüyüş parkuru, Uğur Mumcu Kültür Merkezi ve açık hava etkinlikleriyle Bornova'nın merkez parkı.",
            address = "Erzene Mah. Fevzi Çakmak Cad. Büyükpark İçi, Bornova/İzmir",
            workingHours = "24 Saat Açık",
            lat = 38.4654,
            lng = 27.2198,
            imageUri = "preset://park_buyukpark",
            creatorId = misafirId,
            createdAt = now - 86_400_000L * 5
        )

        val p7 = insertPlace(
            db = db,
            title = "Dramalılar Köşkü Kent Arşivi ve Müzesi",
            category = PlaceCategory.SERGI,
            description = "Tarihi Levanten köşkünde Bornova'nın kent belleğini anlatan dönem fotoğrafları, etnografik eserler ve bahçe sergileri.",
            address = "Erzene Mah. 80. Sok. No:16, 35040 Bornova/İzmir",
            workingHours = "Hafta içi & Cumartesi 09:00 - 17:30",
            lat = 38.4641,
            lng = 27.2249,
            imageUri = "preset://exhibition_mansion",
            creatorId = misafirId,
            createdAt = now - 86_400_000L * 4
        )

        val p8 = insertPlace(
            db = db,
            title = "Süvari Caddesi Kitap & Plak Kafe",
            category = PlaceCategory.KAFE,
            description = "Sessiz arka bahçesi, plak koleksiyonu, ev yapımı tatlıları ve kitap değişim rafıyla sakin ders çalışma ve sohbet mekanı.",
            address = "Kazımdirik Mah. Süvari Cad. No:29, Bornova/İzmir",
            workingHours = "Her gün 09:30 - 23:30",
            lat = 38.4615,
            lng = 27.2144,
            imageUri = "preset://cafe_book",
            creatorId = erenId,
            createdAt = now - 86_400_000L * 3
        )

        val p9 = insertPlace(
            db = db,
            title = "Kampüs Bahar Şenliği Çim Alan Sahnesi",
            category = PlaceCategory.KONSER,
            description = "Öğrenci topluluklarının akustik performansları, kampüs müzik kulüpleri konserleri ve açık hava sinema gösterim alanı.",
            address = "Ege Üniversitesi Şölen Alanı, Kampüs İçi, Bornova/İzmir",
            workingHours = "Şenlik & Etkinlik Akşamları 18:00 - 23:00",
            lat = 38.4601,
            lng = 27.2254,
            imageUri = "preset://concert_campus",
            creatorId = gokhanId,
            createdAt = now - 86_400_000L * 2
        )

        val p10 = insertPlace(
            db = db,
            title = "Ege Botanik Bahçesi & Herbaryum Gezi Rotası",
            category = PlaceCategory.KULTUR_PARK,
            description = "Binlerce bitki türü, tropikal seralar ve yürüyüş patikalarıyla kampüs içinde doğa fotoğrafçılığı ve nefes alma durağı.",
            address = "Ege Üniversitesi Fen Fakültesi Yanı, Bornova/İzmir",
            workingHours = "Hafta içi 09:00 - 17:00",
            lat = 38.4618,
            lng = 27.2325,
            imageUri = "preset://park_botanic",
            creatorId = erenId,
            createdAt = now - 86_400_000L
        )

        // 3) Hazır Yorumlar ve Yıldız Puanları (1-5 arası)
        insertReview(db, p1, erenId, 5, "Final haftasında üst kattaki sessiz salon hayat kurtarıyor. İnternet hızı çok iyi.", now - 300_000_000L)
        insertReview(db, p1, gokhanId, 4, "Grup çalışma odalarını önceden ayırtırsanız ekip projeleri için harika oluyor.", now - 200_000_000L)
        insertReview(db, p2, erenId, 5, "V60 demlemeleri ve arka taraftaki prizli çalışma masası çok rahat.", now - 250_000_000L)
        insertReview(db, p2, misafirId, 4, "Akşam saatlerinde biraz kalabalık oluyor ama kahveleri Bornova'nın en iyilerinden.", now - 140_000_000L)
        insertReview(db, p3, gokhanId, 5, "Mobil programlama ve bitirme projelerini ekipçe burada geliştiriyoruz, ortam süper.", now - 120_000_000L)
        insertReview(db, p4, erenId, 5, "Akustiği ve akşam atmosferi muazzam, metroyla ulaşım da çok kolay.", now - 180_000_000L)
        insertReview(db, p5, misafirId, 5, "Öğrenci işlerinden oluşan interaktif dijital sergi kesinlikle görülmeli.", now - 90_000_000L)
        insertReview(db, p6, gokhanId, 4, "Ders çıkışı arkadaşlarla yürüyüş yapmak ve çay içmek için vazgeçilmez.", now - 85_000_000L)
        insertReview(db, p7, erenId, 5, "Bornova tarihini merak edenler için ücretsiz ve çok özenli bir müze.", now - 70_000_000L)
        insertReview(db, p8, misafirId, 5, "Arka bahçede plak dinleyerek kitap okumak çok keyifli.", now - 55_000_000L)
        insertReview(db, p9, erenId, 4, "Kampüs müzik topluluklarının canlı performansları çok enerjik geçiyor.", now - 40_000_000L)
        insertReview(db, p10, gokhanId, 5, "Kampüsün içinde böyle sakin bir botanik bahçesi olması büyük şans.", now - 20_000_000L)

        // 4) Çevrimdışı Kaydedilenler (Favoriler) Başlangıç Verisi
        insertSavedPlace(db, erenId, p1, now - 100_000_000L)
        insertSavedPlace(db, erenId, p2, now - 80_000_000L)
        insertSavedPlace(db, erenId, p4, now - 60_000_000L)
        insertSavedPlace(db, gokhanId, p2, now - 90_000_000L)
        insertSavedPlace(db, gokhanId, p3, now - 50_000_000L)
    }

    private fun insertUser(
        db: SQLiteDatabase,
        username: String,
        password: String,
        fullName: String,
        bio: String,
        createdAt: Long
    ): Long {
        val values = ContentValues().apply {
            put(UsersTable.Cols.USERNAME, username)
            put(UsersTable.Cols.PASSWORD, password)
            put(UsersTable.Cols.FULL_NAME, fullName)
            put(UsersTable.Cols.BIO, bio)
            put(UsersTable.Cols.CREATED_AT, createdAt)
        }
        return db.insert(UsersTable.NAME, null, values)
    }

    private fun insertPlace(
        db: SQLiteDatabase,
        title: String,
        category: PlaceCategory,
        description: String,
        address: String,
        workingHours: String,
        lat: Double,
        lng: Double,
        imageUri: String?,
        creatorId: Long,
        createdAt: Long
    ): Long {
        val values = ContentValues().apply {
            put(PlacesTable.Cols.TITLE, title)
            put(PlacesTable.Cols.CATEGORY, category.dbKey)
            put(PlacesTable.Cols.DESCRIPTION, description)
            put(PlacesTable.Cols.ADDRESS, address)
            put(PlacesTable.Cols.WORKING_HOURS, workingHours)
            put(PlacesTable.Cols.LATITUDE, lat)
            put(PlacesTable.Cols.LONGITUDE, lng)
            put(PlacesTable.Cols.IMAGE_URI, imageUri)
            put(PlacesTable.Cols.CREATED_BY_USER_ID, creatorId)
            put(PlacesTable.Cols.CREATED_AT, createdAt)
        }
        return db.insert(PlacesTable.NAME, null, values)
    }

    private fun insertReview(
        db: SQLiteDatabase,
        placeId: Long,
        userId: Long,
        rating: Int,
        comment: String,
        createdAt: Long
    ): Long {
        val values = ContentValues().apply {
            put(ReviewsTable.Cols.PLACE_ID, placeId)
            put(ReviewsTable.Cols.USER_ID, userId)
            put(ReviewsTable.Cols.RATING, rating)
            put(ReviewsTable.Cols.COMMENT, comment)
            put(ReviewsTable.Cols.CREATED_AT, createdAt)
        }
        return db.insert(ReviewsTable.NAME, null, values)
    }

    private fun insertSavedPlace(
        db: SQLiteDatabase,
        userId: Long,
        placeId: Long,
        savedAt: Long
    ) {
        val values = ContentValues().apply {
            put(SavedPlacesTable.Cols.USER_ID, userId)
            put(SavedPlacesTable.Cols.PLACE_ID, placeId)
            put(SavedPlacesTable.Cols.SAVED_AT, savedAt)
        }
        db.insertWithOnConflict(SavedPlacesTable.NAME, null, values, SQLiteDatabase.CONFLICT_IGNORE)
    }
}
