package tr.edu.ege.bornovasehirrehberi.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.preference.PreferenceManager
import org.osmdroid.config.Configuration
import tr.edu.ege.bornovasehirrehberi.R
import tr.edu.ege.bornovasehirrehberi.data.CityGuideRepository
import tr.edu.ege.bornovasehirrehberi.data.SessionManager
import tr.edu.ege.bornovasehirrehberi.databinding.ActivityMainBinding
import tr.edu.ege.bornovasehirrehberi.ui.viewmodel.ExploreViewModel

/**
 * Hafta 4-6 (UI Fragments ve FragmentManager Yönetimi):
 * Uygulamanın ana kabuk (host) Activity sınıfıdır.
 * Alt navigasyon çubuğu (BottomNavigationView) yardımıyla üç ana Fragment ekranı arasında geçiş sağlar:
 * 1) ExploreMapFragment (Keşfet Harita ana ekranı)
 * 2) NearbyListFragment (Yakındakiler RecyclerView liste ekranı)
 * 3) SavedPlacesFragment (Çevrimdışı Kaydedilenler ve Kullanıcı Profili ekranı)
 *
 * Cihaz yan çevrildiğinde (configuration change) aktif sekmeyi onSaveInstanceState ile korur ve
 * yatay modda otomatik olarak res/layout-land/activity_main.xml kompakt düzenini yükler.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var sessionManager: SessionManager

    // Üç Fragment arasında harita merkezi, seçili pin ve filtre durumunu paylaşan ortak ViewModel
    private val exploreViewModel: ExploreViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Oturum doğrulaması: Giriş yapılmamışsa güvenli biçimde AuthActivity ekranına yönlendir
        sessionManager = SessionManager(this)
        val repository = CityGuideRepository.getInstance(this)
        if (!sessionManager.isLoggedIn || repository.getUserById(sessionManager.loggedInUserId) == null) {
            sessionManager.clearSession()
            startActivity(Intent(this, AuthActivity::class.java))
            finish()
            return
        }

        // OSMDroid harita karolarının (tile) sorunsuz indirilmesi ve önbelleklenmesi için User-Agent ayarı
        Configuration.getInstance().load(
            applicationContext,
            PreferenceManager.getDefaultSharedPreferences(applicationContext)
        )
        Configuration.getInstance().userAgentValue = packageName

        // İlk açılışta kullanıcının son bilinen GPS konumunu ViewModel'e yükle
        if (savedInstanceState == null) {
            val (lastLat, lastLng) = sessionManager.getLastLocation()
            exploreViewModel.updateUserLocation(lastLat, lastLng)
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Ekran döndürüldüyse önceki seçili alt menü sekmesini geri yükle; ilk açılışsa Harita sekmesini aç
        val initialNavId = savedInstanceState?.getInt(KEY_SELECTED_NAV_ID, R.id.menu_explore_map)
            ?: R.id.menu_explore_map

        if (savedInstanceState == null) {
            switchFragment(R.id.menu_explore_map)
        }

        binding.bottomNavigation.selectedItemId = initialNavId
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            switchFragment(item.itemId)
            true
        }
    }

    override fun onResume() {
        super.onResume()
        // Detay veya yeni mekan ekleme/düzenleme ekranından geri dönüldüğünde harita ve listeleri yenile
        exploreViewModel.notifyDataChanged()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        // Ekran döndürme öncesinde seçili alt menü öğesinin ID'sini Bundle içine kaydet
        if (::binding.isInitialized) {
            outState.putInt(KEY_SELECTED_NAV_ID, binding.bottomNavigation.selectedItemId)
        }
    }

    /**
     * FragmentManager transaction kullanarak seçilen sekmeye ait Fragment'ı ekrana yerleştirir.
     * Tag kontrolü sayesinde ekran döndürüldüğünde mevcut Fragment örneği yeniden kullanılır.
     */
    private fun switchFragment(menuItemId: Int) {
        val tag = when (menuItemId) {
            R.id.menu_nearby_list -> TAG_LIST
            R.id.menu_saved_profile -> TAG_SAVED
            else -> TAG_MAP
        }

        val existing = supportFragmentManager.findFragmentByTag(tag)
        val targetFragment: Fragment = existing ?: when (menuItemId) {
            R.id.menu_nearby_list -> NearbyListFragment()
            R.id.menu_saved_profile -> SavedPlacesFragment()
            else -> ExploreMapFragment()
        }

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, targetFragment, tag)
            .commit()
    }

    companion object {
        private const val KEY_SELECTED_NAV_ID = "key_selected_nav_id"
        private const val TAG_MAP = "tag_explore_map"
        private const val TAG_LIST = "tag_nearby_list"
        private const val TAG_SAVED = "tag_saved_places"
    }
}
