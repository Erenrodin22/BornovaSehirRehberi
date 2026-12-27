package tr.edu.ege.bornovasehirrehberi.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import tr.edu.ege.bornovasehirrehberi.data.BornovaSeedData
import tr.edu.ege.bornovasehirrehberi.model.PlaceCategory

/**
 * Hafta 2-6 (Yaşam Döngüsü ve Ekran Döndürme / Configuration Change Dayanıklılığı):
 * Cihaz yatay veya dikey çevrildiğinde Activity ve Fragment'lar yeniden oluşturulsa bile
 * haritanın merkez koordinatını, zoom seviyesini, seçili pini, arama metnini, kategori filtresini
 * ve liste sıralama tercihini bellekte koruyan paylaşımlı ViewModel sınıfı.
 */
class ExploreViewModel : ViewModel() {

    /** Yakındakiler ekranındaki RecyclerView sıralama modları */
    enum class SortMode {
        DISTANCE, // Kullanıcının GPS konumuna en yakından uzağa
        RATING,   // Ortalama yıldız puanı en yüksekten düşüğe
        NEWEST    // Rehbere en son eklenenden eskiye
    }

    // Seçili kategori çipi filtresi (null = Tümü)
    private val _selectedCategory = MutableLiveData<PlaceCategory?>(null)
    val selectedCategory: LiveData<PlaceCategory?> = _selectedCategory

    // Üst arama çubuğuna girilen arama metni
    private val _searchQuery = MutableLiveData("")
    val searchQuery: LiveData<String> = _searchQuery

    // Haritada tıklanan pinin mekan ID'si (-1L = hiçbir pin seçili değil, özet kart gizli)
    private val _selectedPlaceId = MutableLiveData<Long>(-1L)
    val selectedPlaceId: LiveData<Long> = _selectedPlaceId

    // Liste ekranı aktif sıralama kriteri
    private val _sortMode = MutableLiveData(SortMode.DISTANCE)
    val sortMode: LiveData<SortMode> = _sortMode

    // Kullanıcının güncel veya son bilinen GPS koordinatı
    private val _userLocation = MutableLiveData(
        BornovaSeedData.DEFAULT_EGE_CAMPUS_LAT to BornovaSeedData.DEFAULT_EGE_CAMPUS_LNG
    )
    val userLocation: LiveData<Pair<Double, Double>> = _userLocation

    // Harita kamera durumu: Ekran döndürüldüğünde harita aynı koordinat ve zoom seviyesinde kalır
    var mapCenterLat: Double = BornovaSeedData.DEFAULT_EGE_CAMPUS_LAT
    var mapCenterLng: Double = BornovaSeedData.DEFAULT_EGE_CAMPUS_LNG
    var mapZoomLevel: Double = 15.3
    var hasInitializedCamera: Boolean = false

    // Mekan eklendiğinde, düzenlendiğinde, silindiğinde veya favori değiştiğinde ekranları uyaran tetikleyici
    private val _refreshTrigger = MutableLiveData(0)
    val refreshTrigger: LiveData<Int> = _refreshTrigger

    /** Kategori çipi değiştiğinde filtreyi günceller. */
    fun setCategoryFilter(category: PlaceCategory?) {
        if (_selectedCategory.value != category) {
            _selectedCategory.value = category
        }
    }

    /** Arama kutusundaki metin değiştikçe filtreyi günceller. */
    fun setSearchQuery(query: String) {
        if (_searchQuery.value != query) {
            _searchQuery.value = query
        }
    }

    /** Haritada bir pine tıklandığında ilgili mekanı seçer; boşluğa tıklanınca -1L ile seçimi temizler. */
    fun selectPlace(placeId: Long) {
        _selectedPlaceId.value = placeId
    }

    /** Yakındakiler listesinin sıralama modunu günceller. */
    fun setSortMode(mode: SortMode) {
        if (_sortMode.value != mode) {
            _sortMode.value = mode
        }
    }

    /** GPS'ten yeni konum alındığında tüm ekranlardaki mesafe hesaplarını tetikler. */
    fun updateUserLocation(lat: Double, lng: Double) {
        _userLocation.value = lat to lng
    }

    /** SQLite veritabanında değişiklik yapıldığında aktif Fragment'ların veriyi yeniden okumasını sağlar. */
    fun notifyDataChanged() {
        _refreshTrigger.value = (_refreshTrigger.value ?: 0) + 1
    }
}
