package tr.edu.ege.bornovasehirrehberi.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.tabs.TabLayout
import tr.edu.ege.bornovasehirrehberi.data.BornovaSeedData
import tr.edu.ege.bornovasehirrehberi.data.CityGuideRepository
import tr.edu.ege.bornovasehirrehberi.data.SessionManager
import tr.edu.ege.bornovasehirrehberi.databinding.FragmentSavedPlacesBinding
import tr.edu.ege.bornovasehirrehberi.service.NearbyDiscoveryService
import tr.edu.ege.bornovasehirrehberi.ui.adapter.PlaceAdapter
import tr.edu.ege.bornovasehirrehberi.ui.dialog.DeletePlaceDialogFragment
import tr.edu.ege.bornovasehirrehberi.ui.viewmodel.ExploreViewModel

/**
 * 6. Ekran - Kaydedilenler ve Profil Ekranı (SavedPlacesScreen):
 * - Kullanıcının favoriye aldığı mekanları SQLite üzerinden ÇEVRİMDIŞI (offline) görüntüler.
 * - Kullanıcının kendi eklediği noktaları düzenleyebilmesini ve DialogFragment onayı ile silebilmesini sağlar.
 * - Hafta 12: NearbyDiscoveryService (ForegroundService) anahtarını barındırır.
 */
class SavedPlacesFragment : Fragment() {

    private var _binding: FragmentSavedPlacesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ExploreViewModel by activityViewModels()
    private lateinit var repository: CityGuideRepository
    private lateinit var sessionManager: SessionManager
    private var selectedTabIndex: Int = 0

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ ->
        NearbyDiscoveryService.start(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSavedPlacesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = CityGuideRepository.getInstance(requireContext())
        sessionManager = SessionManager(requireContext())

        selectedTabIndex = savedInstanceState?.getInt(KEY_TAB_INDEX, 0) ?: 0
        binding.tabSavedOrCreated.getTabAt(selectedTabIndex)?.select()

        binding.rvSavedOrCreated.layoutManager = LinearLayoutManager(requireContext())

        // Hafta 6: DeletePlaceDialogFragment'tan dönen silme onayını dinle
        childFragmentManager.setFragmentResultListener(
            DeletePlaceDialogFragment.REQUEST_KEY_DELETE,
            viewLifecycleOwner
        ) { _, bundle ->
            val placeId = bundle.getLong(DeletePlaceDialogFragment.BUNDLE_KEY_PLACE_ID, -1L)
            if (placeId > 0L) {
                val deleted = repository.deletePlace(placeId, sessionManager.loggedInUserId)
                if (deleted) {
                    Toast.makeText(requireContext(), "Mekan silindi.", Toast.LENGTH_SHORT).show()
                    viewModel.notifyDataChanged()
                }
            }
        }

        binding.tabSavedOrCreated.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                selectedTabIndex = tab.position
                refreshProfileAndPlaces()
            }

            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })

        // Hafta 12: Ön Plan Keşif Servisi (ForegroundService) Kontrolü
        binding.switchDiscoveryService.isChecked = sessionManager.isDiscoveryServiceEnabled
        binding.switchDiscoveryService.setOnCheckedChangeListener { _, isChecked ->
            sessionManager.isDiscoveryServiceEnabled = isChecked
            if (isChecked) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    ContextCompat.checkSelfPermission(
                        requireContext(),
                        Manifest.permission.POST_NOTIFICATIONS
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    NearbyDiscoveryService.start(requireContext())
                }
                Toast.makeText(
                    requireContext(),
                    "Bornova Keşif Radarı ön plan servisi başlatıldı.",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                NearbyDiscoveryService.stop(requireContext())
                Toast.makeText(
                    requireContext(),
                    "Ön plan servisi durduruldu.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        binding.btnLogout.setOnClickListener {
            NearbyDiscoveryService.stop(requireContext())
            sessionManager.clearSession()
            startActivity(Intent(requireContext(), AuthActivity::class.java))
            requireActivity().finish()
        }

        viewModel.refreshTrigger.observe(viewLifecycleOwner) {
            refreshProfileAndPlaces()
        }
        refreshProfileAndPlaces()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_TAB_INDEX, selectedTabIndex)
    }

    private fun refreshProfileAndPlaces() {
        if (!isAdded || _binding == null) return

        val userId = sessionManager.loggedInUserId
        val user = repository.getUserById(userId) ?: return
        val savedPlaces = repository.getSavedPlaces(userId)
        val createdPlaces = repository.getPlacesCreatedByUser(userId)
        val reviewCount = repository.getUserReviewCount(userId)

        binding.tvProfileFullName.text = user.fullName
        binding.tvProfileUsername.text = "@${user.username} • Çevrimdışı SQLite Aktif"
        binding.tvProfileBio.text = user.bio
        binding.tvStatSaved.text = "${savedPlaces.size}\nKaydedilen"
        binding.tvStatCreated.text = "${createdPlaces.size}\nEklediğim"
        binding.tvStatReviews.text = "$reviewCount\nYorumum"

        val isOwnerTab = selectedTabIndex == 1
        val displayedList = if (isOwnerTab) createdPlaces else savedPlaces

        val adapter = PlaceAdapter(
            showOwnerActions = isOwnerTab,
            onPlaceClick = { place ->
                startActivity(PlaceDetailActivity.newIntent(requireContext(), place.id))
            },
            onToggleSaveClick = { place ->
                repository.toggleSavedPlace(userId, place.id)
                viewModel.notifyDataChanged()
            },
            onEditClick = { place ->
                startActivity(AddPlaceActivity.newEditIntent(requireContext(), place.id))
            },
            onDeleteClick = { place ->
                DeletePlaceDialogFragment.newInstance(place.id, place.title)
                    .show(childFragmentManager, "dialog_delete_place")
            }
        )

        val (userLat, userLng) = viewModel.userLocation.value
            ?: (BornovaSeedData.DEFAULT_EGE_CAMPUS_LAT to BornovaSeedData.DEFAULT_EGE_CAMPUS_LNG)

        binding.rvSavedOrCreated.adapter = adapter
        adapter.submitList(displayedList, userLat, userLng)

        if (displayedList.isEmpty()) {
            binding.tvEmptySavedOrCreated.visibility = View.VISIBLE
            binding.tvEmptySavedOrCreated.text = if (isOwnerTab) {
                "Henüz kendi eklediğiniz bir mekan veya etkinlik yok.\nHaritadaki + butonuyla yeni nokta ekleyebilirsiniz."
            } else {
                "Henüz çevrimdışı favorilerinize eklediğiniz bir mekan yok."
            }
        } else {
            binding.tvEmptySavedOrCreated.visibility = View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val KEY_TAB_INDEX = "key_saved_tab_index"
    }
}
