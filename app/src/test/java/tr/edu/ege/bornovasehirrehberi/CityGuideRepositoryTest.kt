package tr.edu.ege.bornovasehirrehberi

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import tr.edu.ege.bornovasehirrehberi.data.BornovaSeedData
import tr.edu.ege.bornovasehirrehberi.data.CityGuideDbSchema
import tr.edu.ege.bornovasehirrehberi.data.CityGuideRepository
import tr.edu.ege.bornovasehirrehberi.model.PlaceCategory

/**
 * Hafta 3-4 (Debugging, Testing & Unit Tests):
 * SQLite veritabanı kurulumu, Bornova hazır verisi, giriş/kayıt, kategori filtreleme,
 * mekan ekleme/düzenleme/silme, yorum/puan ortalaması ve çevrimdışı favorileri doğrulayan birim testleri.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CityGuideRepositoryTest {

    private lateinit var context: Context
    private lateinit var repository: CityGuideRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        CityGuideRepository.resetForTesting()
        context.deleteDatabase(CityGuideDbSchema.DATABASE_NAME)
        repository = CityGuideRepository.getInstance(context)
    }

    @After
    fun tearDown() {
        CityGuideRepository.resetForTesting()
        context.deleteDatabase(CityGuideDbSchema.DATABASE_NAME)
    }

    @Test
    fun seedData_createsDemoUsersAndTenBornovaPlaces() {
        val loginResult = repository.login("eren", "1234")
        assertTrue(loginResult is CityGuideRepository.AuthResult.Success)
        val eren = (loginResult as CityGuideRepository.AuthResult.Success).user
        assertEquals("Eren Rodin", eren.fullName)

        val allPlaces = repository.getPlaces(currentUserId = eren.id)
        assertEquals(10, allPlaces.size)

        // Tüm 5 kategoriden en az birer mekan mevcut olmalı
        val categoriesPresent = allPlaces.map { it.category }.toSet()
        assertEquals(PlaceCategory.entries.toSet(), categoriesPresent)

        // Başlangıç çevrimdışı favorileri yüklü olmalı
        val savedPlaces = repository.getSavedPlaces(eren.id)
        assertEquals(3, savedPlaces.size)
    }

    @Test
    fun registerAndLogin_validatesAndPersistsNewUser() {
        val regResult = repository.register(
            username = "ozgun_hoca",
            password = "4950",
            fullName = "Doç. Dr. Özgün Yılmaz",
            bio = "Ege Bilgisayar Mühendisliği"
        )
        assertTrue(regResult is CityGuideRepository.AuthResult.Success)

        // Aynı kullanıcı adıyla ikinci kayıt engellenmeli
        val duplicate = repository.register("ozgun_hoca", "4950", "Tekrar")
        assertTrue(duplicate is CityGuideRepository.AuthResult.Error)

        val loginOk = repository.login("ozgun_hoca", "4950")
        assertTrue(loginOk is CityGuideRepository.AuthResult.Success)
    }

    @Test
    fun placeCrud_categoryFilter_search_reviews_andOfflineFavorites_workEndToEnd() {
        val eren = (repository.login("eren", "1234") as CityGuideRepository.AuthResult.Success).user

        val newPlaceId = repository.addPlace(
            title = "Bornova Metro Meydan Sahnesi",
            category = PlaceCategory.KONSER,
            description = "Kampüs girişinde öğrenci müzik toplulukları açık hava etkinliği.",
            address = "Bornova Metro İstasyonu Çıkışı, İzmir",
            workingHours = "Cuma 18:00 - 21:00",
            latitude = 38.4581,
            longitude = 27.2139,
            imageUri = null,
            createdByUserId = eren.id
        )
        assertTrue(newPlaceId > 0L)

        // Kategori ve arama filtresi doğrulaması
        val concertMatches = repository.getPlaces(
            currentUserId = eren.id,
            categoryFilter = PlaceCategory.KONSER,
            searchQuery = "Metro Meydan"
        )
        assertEquals(1, concertMatches.size)
        assertEquals("Bornova Metro Meydan Sahnesi", concertMatches.first().title)

        // 1-5 arası yıldız puanı ve yorum ekleme -> ortalama hesaplama
        repository.addReview(newPlaceId, eren.id, 5, "Ses sistemi ve ortam harika!")
        val gokhan = (repository.login("gokhan", "1234") as CityGuideRepository.AuthResult.Success).user
        repository.addReview(newPlaceId, gokhan.id, 3, "Kalabalık ama keyifliydi.")

        val updated = repository.getPlaceById(newPlaceId, eren.id)
        assertNotNull(updated)
        assertEquals(2, updated!!.reviewCount)
        assertEquals(4.0f, updated.averageRating, 0.01f)

        // Çevrimdışı favorilere ekleme ve çıkarma
        assertTrue(repository.toggleSavedPlace(eren.id, newPlaceId))
        assertTrue(repository.getPlaceById(newPlaceId, eren.id)!!.isSaved)
        assertFalse(repository.toggleSavedPlace(eren.id, newPlaceId))
        assertFalse(repository.getPlaceById(newPlaceId, eren.id)!!.isSaved)

        // Mesafe hesaplaması kontrolü
        val distanceMeters = updated.distanceMetersFrom(
            BornovaSeedData.DEFAULT_EGE_CAMPUS_LAT,
            BornovaSeedData.DEFAULT_EGE_CAMPUS_LNG
        )
        assertTrue(distanceMeters in 500f..2500f)

        // Silme kontrolü
        assertTrue(repository.deletePlace(newPlaceId, eren.id))
        assertEquals(null, repository.getPlaceById(newPlaceId, eren.id))
    }
}
