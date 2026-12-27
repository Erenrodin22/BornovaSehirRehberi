package tr.edu.ege.bornovasehirrehberi.ui

import android.Manifest
import android.content.IntentFilter
import android.location.LocationManager
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.google.android.material.snackbar.Snackbar
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import tr.edu.ege.bornovasehirrehberi.R
import tr.edu.ege.bornovasehirrehberi.data.BornovaSeedData
import tr.edu.ege.bornovasehirrehberi.data.CityGuideRepository
import tr.edu.ege.bornovasehirrehberi.data.SessionManager
import tr.edu.ege.bornovasehirrehberi.databinding.FragmentExploreMapBinding
import tr.edu.ege.bornovasehirrehberi.model.Place
import tr.edu.ege.bornovasehirrehberi.model.PlaceCategory
import tr.edu.ege.bornovasehirrehberi.service.LocationProviderStateReceiver
import tr.edu.ege.bornovasehirrehberi.ui.viewmodel.ExploreViewModel
import tr.edu.ege.bornovasehirrehberi.util.IntentHelper
import tr.edu.ege.bornovasehirrehberi.util.LocationHelper
import java.util.Locale

/**
 * 2. Ekran - Keşfet Harita Görünümü (ExploreMapScreen):
 * - Kullanıcının GPS konumunu alır ve çevredeki Bornova/Kampüs mekanlarını kategorilerine göre
 *   (Kafe, Çalışma Alanı, Konser, Sergi & Müze, Park & Yaşam) FARKLI PİN İKONLARIYLA haritada gösterir.
 * - Üstte arama çubuğu ve kategori çipleri; bir pine tıklanınca açılan özet bilgi kartı bulunur.
 * - Haritada pin olmayan boş bir yere tıklanınca (sürükleme hariç tek dokunuş) özet kart gizlenir.
 * - Dikey modda özet kart altta, yatay modda (layout-land) sağ tarafta kare kart olarak gösterilir.
 */
class ExploreMapFragment : Fragment() {

    private var _binding: FragmentExploreMapBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ExploreViewModel by activityViewModels()
    private lateinit var repository: CityGuideRepository
    private lateinit var sessionManager: SessionManager
    private lateinit var locationHelper: LocationHelper
    private var gpsStateReceiver: LocationProviderStateReceiver? = null

    private var currentPlaces: List<Place> = emptyList()
    private var selectedPlace: Place? = null

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            refreshUserGpsLocation(centerMapOnGps = false)
        } else if (isAdded && _binding != null) {
            Snackbar.make(
                binding.root,
                "Konum izni verilmedi; Ege Üniversitesi Kampüsü merkez alındı.",
                Snackbar.LENGTH_SHORT
            ).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentExploreMapBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = CityGuideRepository.getInstance(requireContext())
        sessionManager = SessionManager(requireContext())
        locationHelper = LocationHelper(requireContext())

        setupMapView()
        setupSearchAndCategoryFilters()
        setupButtonsAndSummaryCard()
        observeViewModel()

        if (locationHelper.hasLocationPermission()) {
            if (!viewModel.hasInitializedCamera) {
                refreshUserGpsLocation(centerMapOnGps = false)
            }
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun setupMapView() {
        binding.mapView.apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            setBuiltInZoomControls(false)
            controller.setZoom(viewModel.mapZoomLevel)
            controller.setCenter(GeoPoint(viewModel.mapCenterLat, viewModel.mapCenterLng))
        }
        viewModel.hasInitializedCamera = true
    }

    private fun setupSearchAndCategoryFilters() {
        val existingQuery = viewModel.searchQuery.value.orEmpty()
        if (binding.etSearchMap.text?.toString() != existingQuery) {
            binding.etSearchMap.setText(existingQuery)
        }

        when (viewModel.selectedCategory.value) {
            PlaceCategory.KAFE -> binding.chipCatCafe.isChecked = true
            PlaceCategory.CALISMA_ALANI -> binding.chipCatStudy.isChecked = true
            PlaceCategory.KONSER -> binding.chipCatConcert.isChecked = true
            PlaceCategory.SERGI -> binding.chipCatExhibition.isChecked = true
            PlaceCategory.KULTUR_PARK -> binding.chipCatPark.isChecked = true
            null -> binding.chipCatAll.isChecked = true
        }

        binding.etSearchMap.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.setSearchQuery(s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.chipGroupCategories.setOnCheckedStateChangeListener { _, checkedIds ->
            val category = when (checkedIds.firstOrNull()) {
                R.id.chipCatCafe -> PlaceCategory.KAFE
                R.id.chipCatStudy -> PlaceCategory.CALISMA_ALANI
                R.id.chipCatConcert -> PlaceCategory.KONSER
                R.id.chipCatExhibition -> PlaceCategory.SERGI
                R.id.chipCatPark -> PlaceCategory.KULTUR_PARK
                else -> null
            }
            viewModel.setCategoryFilter(category)
        }
    }

    private fun setupButtonsAndSummaryCard() {
        // Kullanıcının anlık GPS konumuna gitme
        binding.fabMyLocation.setOnClickListener {
            if (!locationHelper.hasLocationPermission()) {
                locationPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            } else {
                refreshUserGpsLocation(centerMapOnGps = true)
            }
        }

        // Mavi kutucuk içinde beyaz + butonu: Yeni Mekan / Etkinlik Ekleme ekranını açar
        binding.fabAddPlace.setOnClickListener {
            startActivity(AddPlaceActivity.newAddIntent(requireContext()))
        }

        // Özet karta tıklandığında Mekan Detay Ekranını (PlaceDetailScreen) aç
        val openDetailListener = View.OnClickListener {
            val place = selectedPlace ?: return@OnClickListener
            startActivity(PlaceDetailActivity.newIntent(requireContext(), place.id))
        }
        binding.cardSelectedPlaceSummary.setOnClickListener(openDetailListener)
        binding.btnSummaryOpenDetail.setOnClickListener(openDetailListener)

        // Özet karttan doğrudan Google Maps yol tarifi tetikleme
        binding.btnSummaryDirections.setOnClickListener {
            val place = selectedPlace ?: return@setOnClickListener
            IntentHelper.openGoogleMapsDirections(requireContext(), place)
        }
    }

    private fun observeViewModel() {
        viewModel.selectedCategory.observe(viewLifecycleOwner) { reloadPlacesAndPins() }
        viewModel.searchQuery.observe(viewLifecycleOwner) { reloadPlacesAndPins() }
        viewModel.userLocation.observe(viewLifecycleOwner) { reloadPlacesAndPins() }
        viewModel.refreshTrigger.observe(viewLifecycleOwner) { reloadPlacesAndPins() }
        viewModel.selectedPlaceId.observe(viewLifecycleOwner) { selectedId ->
            val match = if (selectedId != null && selectedId > 0L) {
                currentPlaces.firstOrNull { it.id == selectedId }
            } else {
                null
            }
            updateSummaryCard(match)
        }
    }

    private fun refreshUserGpsLocation(centerMapOnGps: Boolean) {
        locationHelper.fetchCurrentLocation { lat, lng, isRealGps ->
            if (!isAdded || _binding == null) return@fetchCurrentLocation

            if (isRealGps && LocationHelper.isWithinIzmirRegion(lat, lng)) {
                sessionManager.saveLastLocation(lat, lng)
                viewModel.updateUserLocation(lat, lng)
                if (centerMapOnGps) {
                    binding.mapView.controller.animateTo(GeoPoint(lat, lng), 16.0, 650L)
                }
            } else if (isRealGps && centerMapOnGps) {
                viewModel.updateUserLocation(lat, lng)
                binding.mapView.controller.animateTo(GeoPoint(lat, lng), 15.0, 650L)
                Snackbar.make(
                    binding.root,
                    "GPS konumunuz İzmir dışında (${String.format(Locale.US, "%.2f, %.2f", lat, lng)}).",
                    Snackbar.LENGTH_LONG
                ).setAction("Bornova'ya Dön") {
                    sessionManager.saveLastLocation(
                        BornovaSeedData.DEFAULT_EGE_CAMPUS_LAT,
                        BornovaSeedData.DEFAULT_EGE_CAMPUS_LNG
                    )
                    viewModel.updateUserLocation(
                        BornovaSeedData.DEFAULT_EGE_CAMPUS_LAT,
                        BornovaSeedData.DEFAULT_EGE_CAMPUS_LNG
                    )
                    binding.mapView.controller.animateTo(
                        GeoPoint(
                            BornovaSeedData.DEFAULT_EGE_CAMPUS_LAT,
                            BornovaSeedData.DEFAULT_EGE_CAMPUS_LNG
                        ),
                        15.5,
                        650L
                    )
                }.show()
            } else if (centerMapOnGps) {
                binding.mapView.controller.animateTo(
                    GeoPoint(
                        BornovaSeedData.DEFAULT_EGE_CAMPUS_LAT,
                        BornovaSeedData.DEFAULT_EGE_CAMPUS_LNG
                    ),
                    15.5,
                    650L
                )
            }
        }
    }

    private fun reloadPlacesAndPins() {
        if (!isAdded || _binding == null) return

        currentPlaces = repository.getPlaces(
            currentUserId = sessionManager.loggedInUserId,
            categoryFilter = viewModel.selectedCategory.value,
            searchQuery = viewModel.searchQuery.value.orEmpty()
        )
        binding.tvResultCountBadge.text = "${currentPlaces.size} nokta"

        binding.mapView.overlays.clear()

        // 0. Haritada pin olmayan boş bir alana tıklanınca (sürükleme hariç tek dokunuş) özet kartı gizle
        val emptyMapTapOverlay = MapEventsOverlay(object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean {
                if ((viewModel.selectedPlaceId.value ?: -1L) > 0L) {
                    viewModel.selectPlace(-1L)
                }
                return true
            }

            override fun longPressHelper(p: GeoPoint?): Boolean = false
        })
        binding.mapView.overlays.add(emptyMapTapOverlay)

        // 1. Kullanıcının Mevcut Konum İşaretçisi
        val (userLat, userLng) = viewModel.userLocation.value
            ?: (BornovaSeedData.DEFAULT_EGE_CAMPUS_LAT to BornovaSeedData.DEFAULT_EGE_CAMPUS_LNG)
        val userMarker = Marker(binding.mapView).apply {
            position = GeoPoint(userLat, userLng)
            title = "Konumunuz"
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
            icon = ContextCompat.getDrawable(requireContext(), R.drawable.ic_my_location)
            // Kullanıcı konum ikonuna tıklanınca mekan özet kartı açılmasın
            setOnMarkerClickListener { _, mapView ->
                mapView.controller.animateTo(position)
                true
            }
        }
        binding.mapView.overlays.add(userMarker)

        // 2. Mekan ve Etkinlik Pinleri (Her Kategori Kendi Özel İkon ve Rengiyle!)
        for (place in currentPlaces) {
            val marker = Marker(binding.mapView).apply {
                position = GeoPoint(place.latitude, place.longitude)
                title = place.title
                snippet = "${place.category.displayName} • ${place.workingHours}"
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                icon = ContextCompat.getDrawable(requireContext(), place.category.pinRes)
                setOnMarkerClickListener { clickedMarker, mapView ->
                    viewModel.selectPlace(place.id)
                    mapView.controller.animateTo(clickedMarker.position)
                    true
                }
            }
            binding.mapView.overlays.add(marker)
        }

        binding.mapView.invalidate()

        // Sadece kullanıcı bir pine tıkladıysa özet kartı göster; seçili pin silinmiş veya filtre dışıysa gizle
        val activeId = viewModel.selectedPlaceId.value ?: -1L
        val targetSelection = if (activeId > 0L) {
            currentPlaces.firstOrNull { it.id == activeId }
        } else {
            null
        }
        updateSummaryCard(targetSelection)
    }

    private fun updateSummaryCard(place: Place?) {
        selectedPlace = place
        if (place == null) {
            binding.cardSelectedPlaceSummary.visibility = View.GONE
            return
        }

        binding.cardSelectedPlaceSummary.visibility = View.VISIBLE
        val (userLat, userLng) = viewModel.userLocation.value
            ?: (BornovaSeedData.DEFAULT_EGE_CAMPUS_LAT to BornovaSeedData.DEFAULT_EGE_CAMPUS_LNG)

        binding.tvSummaryCategory.text = place.category.displayName
        binding.tvSummaryDistance.text = "${place.formattedDistanceFrom(userLat, userLng)} uzaklıkta"
        binding.tvSummaryRating.text = if (place.reviewCount > 0) {
            String.format(Locale.US, "★ %.1f (%d)", place.averageRating, place.reviewCount)
        } else {
            "★ Yeni"
        }
        binding.tvSummaryTitle.text = place.title
        binding.tvSummaryDescription.text = place.description
    }

    override fun onStart() {
        super.onStart()
        val receiver = LocationProviderStateReceiver { enabled ->
            if (isAdded && _binding != null && !enabled) {
                Snackbar.make(
                    binding.root,
                    "Cihazın GPS servisi kapatıldı; çevrimdışı veriler gösteriliyor.",
                    Snackbar.LENGTH_SHORT
                ).show()
            }
        }
        gpsStateReceiver = receiver
        try {
            ContextCompat.registerReceiver(
                requireContext(),
                receiver,
                IntentFilter(LocationManager.PROVIDERS_CHANGED_ACTION),
                ContextCompat.RECEIVER_EXPORTED
            )
        } catch (_: Exception) {
            gpsStateReceiver = null
        }
    }

    override fun onStop() {
        super.onStop()
        gpsStateReceiver?.let {
            try {
                requireContext().unregisterReceiver(it)
            } catch (_: Exception) {
            }
        }
        gpsStateReceiver = null
    }

    override fun onResume() {
        super.onResume()
        binding.mapView.onResume()
        reloadPlacesAndPins()
    }

    override fun onPause() {
        val center = binding.mapView.mapCenter
        viewModel.mapCenterLat = center.latitude
        viewModel.mapCenterLng = center.longitude
        viewModel.mapZoomLevel = binding.mapView.zoomLevelDouble
        binding.mapView.onPause()
        super.onPause()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
