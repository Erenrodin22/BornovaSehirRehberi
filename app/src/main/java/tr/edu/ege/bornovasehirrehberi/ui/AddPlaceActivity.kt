package tr.edu.ege.bornovasehirrehberi.ui

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.MotionEvent
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import tr.edu.ege.bornovasehirrehberi.R
import tr.edu.ege.bornovasehirrehberi.data.BornovaSeedData
import tr.edu.ege.bornovasehirrehberi.data.CityGuideRepository
import tr.edu.ege.bornovasehirrehberi.data.SessionManager
import tr.edu.ege.bornovasehirrehberi.databinding.ActivityAddPlaceBinding
import tr.edu.ege.bornovasehirrehberi.model.PlaceCategory
import tr.edu.ege.bornovasehirrehberi.util.LocationHelper
import tr.edu.ege.bornovasehirrehberi.util.PlaceImageLoader
import java.util.Locale

/**
 * 5. Ekran - Yeni Mekan / Etkinlik Ekleme ve Düzenleme Ekranı (AddPlaceScreen):
 * - Harita üzerindeki + butonuna veya detay ekranındaki mekan sahibi Düzenle butonuna basıldığında açılır.
 * - Etkileşimli haritada NestedScrollView dokunma çakışması engellenmiştir; harita her yöne rahatça kaydırılıp
 *   dokunularak nokta seçilebilir veya "Mevcut Konumumu Kullan" ile GPS koordinatı alınabilir.
 */
class AddPlaceActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddPlaceBinding
    private lateinit var repository: CityGuideRepository
    private lateinit var sessionManager: SessionManager
    private lateinit var locationHelper: LocationHelper

    private var editPlaceId: Long = -1L
    private var selectedLat: Double = BornovaSeedData.DEFAULT_EGE_CAMPUS_LAT
    private var selectedLng: Double = BornovaSeedData.DEFAULT_EGE_CAMPUS_LNG
    private var selectedImageUri: String? = null
    private var selectedCategory: PlaceCategory = PlaceCategory.KAFE
    private var pinMarker: Marker? = null

    private val photoPickerLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
            }
            selectedImageUri = uri.toString()
            refreshPhotoPreview()
        }
    }

    private val gpsPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            applyCurrentGpsCoordinate()
        } else {
            Toast.makeText(this, "GPS izni verilmedi.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAddPlaceBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = CityGuideRepository.getInstance(this)
        sessionManager = SessionManager(this)
        locationHelper = LocationHelper(this)

        editPlaceId = intent.getLongExtra(EXTRA_EDIT_PLACE_ID, -1L)
        val (lastLat, lastLng) = sessionManager.getLastLocation()
        selectedLat = lastLat
        selectedLng = lastLng

        if (editPlaceId > 0L && savedInstanceState == null) {
            loadExistingPlaceForEdit(editPlaceId)
        } else if (savedInstanceState != null) {
            selectedLat = savedInstanceState.getDouble(KEY_LAT, selectedLat)
            selectedLng = savedInstanceState.getDouble(KEY_LNG, selectedLng)
            selectedImageUri = savedInstanceState.getString(KEY_IMAGE_URI)
            selectedCategory = PlaceCategory.fromDbKey(savedInstanceState.getString(KEY_CATEGORY))
        }

        if (editPlaceId > 0L) {
            binding.tvAddScreenTitle.text = "Mekanı / Etkinliği Düzenle"
            binding.btnSavePlace.text = "Değişiklikleri Kaydet"
        }

        setupInteractivePickerMap()
        setupCategoryChips()
        refreshPhotoPreview()
        updateSelectedPointOnMap(animate = false)

        binding.btnAddBack.setOnClickListener { finish() }

        binding.btnUseCurrentGps.setOnClickListener {
            if (locationHelper.hasLocationPermission()) {
                applyCurrentGpsCoordinate()
            } else {
                gpsPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        }

        binding.btnPickPhoto.setOnClickListener {
            photoPickerLauncher.launch(arrayOf("image/*"))
        }

        binding.btnSavePlace.setOnClickListener {
            saveOrUpdatePlace()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putDouble(KEY_LAT, selectedLat)
        outState.putDouble(KEY_LNG, selectedLng)
        outState.putString(KEY_IMAGE_URI, selectedImageUri)
        outState.putString(KEY_CATEGORY, selectedCategory.dbKey)
    }

    private fun loadExistingPlaceForEdit(placeId: Long) {
        val existing = repository.getPlaceById(placeId, sessionManager.loggedInUserId) ?: return
        selectedLat = existing.latitude
        selectedLng = existing.longitude
        selectedImageUri = existing.imageUri
        selectedCategory = existing.category

        binding.etPlaceTitle.setText(existing.title)
        binding.etPlaceHours.setText(existing.workingHours)
        binding.etPlaceAddress.setText(existing.address)
        binding.etPlaceDescription.setText(existing.description)
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupInteractivePickerMap() {
        binding.pickerMapView.apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            setBuiltInZoomControls(false)
            controller.setZoom(15.6)
            controller.setCenter(GeoPoint(selectedLat, selectedLng))

            // NestedScrollView içinde haritanın sağa/sola/yukarı/aşağı kesintisiz kaydırılabilmesi için:
            setOnTouchListener { v, event ->
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN,
                    MotionEvent.ACTION_MOVE,
                    MotionEvent.ACTION_POINTER_DOWN -> {
                        v.parent?.requestDisallowInterceptTouchEvent(true)
                    }
                    MotionEvent.ACTION_UP,
                    MotionEvent.ACTION_CANCEL -> {
                        v.parent?.requestDisallowInterceptTouchEvent(false)
                    }
                }
                false
            }
        }

        // Haritaya dokunulduğunda (sürükleme hariç tek dokunuş) tıklanan koordinatı seç
        val mapEventsReceiver = object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(p: GeoPoint): Boolean {
                selectedLat = p.latitude
                selectedLng = p.longitude
                updateSelectedPointOnMap(animate = true)
                return true
            }

            override fun longPressHelper(p: GeoPoint): Boolean {
                selectedLat = p.latitude
                selectedLng = p.longitude
                updateSelectedPointOnMap(animate = true)
                return true
            }
        }
        binding.pickerMapView.overlays.add(MapEventsOverlay(mapEventsReceiver))
    }

    private fun updateSelectedPointOnMap(animate: Boolean) {
        val geoPoint = GeoPoint(selectedLat, selectedLng)
        if (pinMarker == null) {
            pinMarker = Marker(binding.pickerMapView).apply {
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                icon = ContextCompat.getDrawable(
                    this@AddPlaceActivity,
                    R.drawable.pin_selected_location
                )
                title = "Seçilen Konum"
            }
            binding.pickerMapView.overlays.add(pinMarker)
        }
        pinMarker?.position = geoPoint
        if (animate) {
            binding.pickerMapView.controller.animateTo(geoPoint)
        } else {
            binding.pickerMapView.controller.setCenter(geoPoint)
        }
        binding.pickerMapView.invalidate()

        binding.tvSelectedCoordinates.text = String.format(
            Locale.US,
            "Seçilen Konum: %.5f, %.5f",
            selectedLat,
            selectedLng
        )
    }

    private fun setupCategoryChips() {
        when (selectedCategory) {
            PlaceCategory.KAFE -> binding.chipNewCafe.isChecked = true
            PlaceCategory.CALISMA_ALANI -> binding.chipNewStudy.isChecked = true
            PlaceCategory.KONSER -> binding.chipNewConcert.isChecked = true
            PlaceCategory.SERGI -> binding.chipNewExhibition.isChecked = true
            PlaceCategory.KULTUR_PARK -> binding.chipNewPark.isChecked = true
        }

        binding.chipGroupNewCategory.setOnCheckedStateChangeListener { _, checkedIds ->
            selectedCategory = when (checkedIds.firstOrNull()) {
                R.id.chipNewStudy -> PlaceCategory.CALISMA_ALANI
                R.id.chipNewConcert -> PlaceCategory.KONSER
                R.id.chipNewExhibition -> PlaceCategory.SERGI
                R.id.chipNewPark -> PlaceCategory.KULTUR_PARK
                else -> PlaceCategory.KAFE
            }
            refreshPhotoPreview()
        }
    }

    private fun refreshPhotoPreview() {
        PlaceImageLoader.bindPlaceBanner(
            context = this,
            imageView = binding.ivPhotoPreview,
            imageUri = selectedImageUri,
            category = selectedCategory
        )
    }

    private fun applyCurrentGpsCoordinate() {
        locationHelper.fetchCurrentLocation { lat, lng, isReal ->
            selectedLat = lat
            selectedLng = lng
            updateSelectedPointOnMap(animate = true)
            val msg = if (isReal) {
                "Mevcut GPS konumunuz haritada işaretlendi!"
            } else {
                "GPS sinyali alınamadı; haritadan dokunarak seçebilirsiniz."
            }
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveOrUpdatePlace() {
        val title = binding.etPlaceTitle.text?.toString()?.trim().orEmpty()
        val hours = binding.etPlaceHours.text?.toString()?.trim()
            .takeUnless { it.isNullOrEmpty() } ?: "Her gün 09:00 - 22:00"
        val address = binding.etPlaceAddress.text?.toString()?.trim()
            .takeUnless { it.isNullOrEmpty() } ?: "Bornova / İzmir"
        val description = binding.etPlaceDescription.text?.toString()?.trim().orEmpty()

        if (title.length < 3) {
            Toast.makeText(this, "Lütfen mekan veya etkinlik adını girin.", Toast.LENGTH_SHORT).show()
            return
        }
        if (description.length < 8) {
            Toast.makeText(this, "Lütfen kısa bir açıklama girin.", Toast.LENGTH_SHORT).show()
            return
        }

        if (editPlaceId > 0L) {
            repository.updatePlace(
                placeId = editPlaceId,
                title = title,
                category = selectedCategory,
                description = description,
                address = address,
                workingHours = hours,
                latitude = selectedLat,
                longitude = selectedLng,
                imageUri = selectedImageUri
            )
            Toast.makeText(this, "Mekan bilgileri güncellendi!", Toast.LENGTH_SHORT).show()
        } else {
            val newId = repository.addPlace(
                title = title,
                category = selectedCategory,
                description = description,
                address = address,
                workingHours = hours,
                latitude = selectedLat,
                longitude = selectedLng,
                imageUri = selectedImageUri,
                createdByUserId = sessionManager.loggedInUserId
            )
            if (newId > 0L) {
                Toast.makeText(this, "Yeni mekan haritaya eklendi!", Toast.LENGTH_SHORT).show()
            }
        }
        finish()
    }

    override fun onResume() {
        super.onResume()
        binding.pickerMapView.onResume()
    }

    override fun onPause() {
        binding.pickerMapView.onPause()
        super.onPause()
    }

    companion object {
        private const val EXTRA_EDIT_PLACE_ID = "extra_edit_place_id"
        private const val KEY_LAT = "key_selected_lat"
        private const val KEY_LNG = "key_selected_lng"
        private const val KEY_IMAGE_URI = "key_selected_image_uri"
        private const val KEY_CATEGORY = "key_selected_category"

        fun newAddIntent(context: Context): Intent {
            return Intent(context, AddPlaceActivity::class.java)
        }

        fun newEditIntent(context: Context, placeId: Long): Intent {
            return Intent(context, AddPlaceActivity::class.java).apply {
                putExtra(EXTRA_EDIT_PLACE_ID, placeId)
            }
        }
    }
}
