package tr.edu.ege.bornovasehirrehberi.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import tr.edu.ege.bornovasehirrehberi.data.BornovaSeedData
import tr.edu.ege.bornovasehirrehberi.model.PlaceCategory

/**
 * Hafta 2-6 (Yaşam Döngüsü ve Ekran Döndürme / Configuration Change Dayanıklılığı):
 * Cihaz yan çevrildiğinde Activity ve Fragment yeniden oluşturulsa bile haritanın merkez koordinatını,
 * zoom seviyesini, seçili pini, arama metnini, kategori filtresini ve sıralama tercihini bellekte korur.
 */
class ExploreViewModel : ViewModel() {

    enum class SortMode {
        DISTANCE,
        RATING,
        NEWEST
    }

    private val _selectedCategory = MutableLiveData<PlaceCategory?>(null)
    val selectedCategory: LiveData<PlaceCategory?> = _selectedCategory

    private val _searchQuery = MutableLiveData("")
    val searchQuery: LiveData<String> = _searchQuery

    private val _selectedPlaceId = MutableLiveData<Long>(-1L)
    val selectedPlaceId: LiveData<Long> = _selectedPlaceId

    private val _sortMode = MutableLiveData(SortMode.DISTANCE)
    val sortMode: LiveData<SortMode> = _sortMode

    private val _userLocation = MutableLiveData(
        BornovaSeedData.DEFAULT_EGE_CAMPUS_LAT to BornovaSeedData.DEFAULT_EGE_CAMPUS_LNG
    )
    val userLocation: LiveData<Pair<Double, Double>> = _userLocation

    // Harita kamera durumu (Ekran döndürüldüğünde harita aynı noktada ve zoom seviyesinde kalır)
    var mapCenterLat: Double = BornovaSeedData.DEFAULT_EGE_CAMPUS_LAT
    var mapCenterLng: Double = BornovaSeedData.DEFAULT_EGE_CAMPUS_LNG
    var mapZoomLevel: Double = 15.3
    var hasInitializedCamera: Boolean = false

    // Veri değiştiğinde tüm sekmelerin yenilenmesini tetikleyen sayaç
    private val _refreshTrigger = MutableLiveData(0)
    val refreshTrigger: LiveData<Int> = _refreshTrigger

    fun setCategoryFilter(category: PlaceCategory?) {
        if (_selectedCategory.value != category) {
            _selectedCategory.value = category
        }
    }

    fun setSearchQuery(query: String) {
        if (_searchQuery.value != query) {
            _searchQuery.value = query
        }
    }

    fun selectPlace(placeId: Long) {
        _selectedPlaceId.value = placeId
    }

    fun setSortMode(mode: SortMode) {
        if (_sortMode.value != mode) {
            _sortMode.value = mode
        }
    }

    fun updateUserLocation(lat: Double, lng: Double) {
        _userLocation.value = lat to lng
    }

    fun notifyDataChanged() {
        _refreshTrigger.value = (_refreshTrigger.value ?: 0) + 1
    }
}
