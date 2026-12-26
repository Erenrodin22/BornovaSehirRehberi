package tr.edu.ege.bornovasehirrehberi.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import tr.edu.ege.bornovasehirrehberi.R
import tr.edu.ege.bornovasehirrehberi.data.BornovaSeedData
import tr.edu.ege.bornovasehirrehberi.data.CityGuideRepository
import tr.edu.ege.bornovasehirrehberi.data.SessionManager
import tr.edu.ege.bornovasehirrehberi.databinding.FragmentNearbyListBinding
import tr.edu.ege.bornovasehirrehberi.ui.adapter.PlaceAdapter
import tr.edu.ege.bornovasehirrehberi.ui.viewmodel.ExploreViewModel

/**
 * 3. Ekran - Yakındaki Mekan ve Etkinlikler Liste Ekranı (NearbyListScreen):
 * - Hafta 5 & Hafta 10: RecyclerView, LinearLayoutManager ve özel PlaceAdapter kullanımı.
 * - SwipeRefreshLayout ve sıralama çipleri (En Yakın, En Yüksek Puan, En Yeni) ile zengin widget kullanımı.
 * - Ekran döndürüldüğünde seçili sıralama modu ExploreViewModel üzerinden korunur.
 */
class NearbyListFragment : Fragment() {

    private var _binding: FragmentNearbyListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ExploreViewModel by activityViewModels()
    private lateinit var repository: CityGuideRepository
    private lateinit var sessionManager: SessionManager
    private lateinit var placeAdapter: PlaceAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNearbyListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = CityGuideRepository.getInstance(requireContext())
        sessionManager = SessionManager(requireContext())

        placeAdapter = PlaceAdapter(
            showOwnerActions = false,
            onPlaceClick = { place ->
                startActivity(PlaceDetailActivity.newIntent(requireContext(), place.id))
            },
            onToggleSaveClick = { place ->
                val savedNow = repository.toggleSavedPlace(sessionManager.loggedInUserId, place.id)
                Toast.makeText(
                    requireContext(),
                    if (savedNow) "Çevrimdışı favorilere kaydedildi" else "Favorilerden çıkarıldı",
                    Toast.LENGTH_SHORT
                ).show()
                viewModel.notifyDataChanged()
            }
        )

        binding.rvNearbyPlaces.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = placeAdapter
        }

        when (viewModel.sortMode.value) {
            ExploreViewModel.SortMode.RATING -> binding.chipSortRating.isChecked = true
            ExploreViewModel.SortMode.NEWEST -> binding.chipSortNewest.isChecked = true
            else -> binding.chipSortDistance.isChecked = true
        }

        binding.chipGroupSort.setOnCheckedStateChangeListener { _, checkedIds ->
            val mode = when (checkedIds.firstOrNull()) {
                R.id.chipSortRating -> ExploreViewModel.SortMode.RATING
                R.id.chipSortNewest -> ExploreViewModel.SortMode.NEWEST
                else -> ExploreViewModel.SortMode.DISTANCE
            }
            viewModel.setSortMode(mode)
        }

        binding.swipeRefreshNearby.setOnRefreshListener {
            refreshList()
            binding.swipeRefreshNearby.isRefreshing = false
        }

        viewModel.sortMode.observe(viewLifecycleOwner) { refreshList() }
        viewModel.selectedCategory.observe(viewLifecycleOwner) { refreshList() }
        viewModel.searchQuery.observe(viewLifecycleOwner) { refreshList() }
        viewModel.userLocation.observe(viewLifecycleOwner) { refreshList() }
        viewModel.refreshTrigger.observe(viewLifecycleOwner) { refreshList() }
    }

    private fun refreshList() {
        if (!isAdded || _binding == null) return

        val (userLat, userLng) = viewModel.userLocation.value
            ?: (BornovaSeedData.DEFAULT_EGE_CAMPUS_LAT to BornovaSeedData.DEFAULT_EGE_CAMPUS_LNG)

        val rawPlaces = repository.getPlaces(
            currentUserId = sessionManager.loggedInUserId,
            categoryFilter = viewModel.selectedCategory.value,
            searchQuery = viewModel.searchQuery.value.orEmpty()
        )

        val sorted = when (viewModel.sortMode.value) {
            ExploreViewModel.SortMode.RATING ->
                rawPlaces.sortedWith(
                    compareByDescending<tr.edu.ege.bornovasehirrehberi.model.Place> { it.averageRating }
                        .thenByDescending { it.reviewCount }
                )
            ExploreViewModel.SortMode.NEWEST ->
                rawPlaces.sortedByDescending { it.createdAt }
            else ->
                rawPlaces.sortedBy { it.distanceMetersFrom(userLat, userLng) }
        }

        placeAdapter.submitList(sorted, userLat, userLng)
        binding.tvEmptyNearby.visibility = if (sorted.isEmpty()) View.VISIBLE else View.GONE

        val activeCategoryName = viewModel.selectedCategory.value?.displayName ?: "Tüm Kategoriler"
        binding.tvListSubtitle.text = "$activeCategoryName • ${sorted.size} mekan ve etkinlik listeleniyor"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
