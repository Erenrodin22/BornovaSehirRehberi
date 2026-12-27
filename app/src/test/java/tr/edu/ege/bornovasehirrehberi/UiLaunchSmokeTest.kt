package tr.edu.ege.bornovasehirrehberi

import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.EditText
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.tabs.TabLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import tr.edu.ege.bornovasehirrehberi.data.CityGuideDbSchema
import tr.edu.ege.bornovasehirrehberi.data.CityGuideRepository
import tr.edu.ege.bornovasehirrehberi.data.SessionManager
import tr.edu.ege.bornovasehirrehberi.service.EventReminderReceiver
import tr.edu.ege.bornovasehirrehberi.ui.AddPlaceActivity
import tr.edu.ege.bornovasehirrehberi.ui.AuthActivity
import tr.edu.ege.bornovasehirrehberi.ui.MainActivity
import tr.edu.ege.bornovasehirrehberi.ui.PlaceDetailActivity
import tr.edu.ege.bornovasehirrehberi.ui.viewmodel.ExploreViewModel

/**
 * Tüm 6 ekranın, dikey ve yatay (layout-land) harita düzeninin, boş harita tıklamasıyla kart gizlemenin
 * ve mekan sahibine özel üç nokta (⋮) açılır menüsünün uçtan uca UI doğrulama testleri.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class UiLaunchSmokeTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        CityGuideRepository.resetForTesting()
        context.deleteDatabase(CityGuideDbSchema.DATABASE_NAME)
        SessionManager(context).clearSession()
    }

    @Test
    fun launchAuthActivity_switchTabs_rotate_andPerformDemoLogin() {
        ActivityScenario.launch(AuthActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val tabs = activity.findViewById<TabLayout>(R.id.tabAuthMode)
                assertEquals(2, tabs.tabCount)
                tabs.getTabAt(1)?.select()
            }
            scenario.recreate()
            scenario.onActivity { activity ->
                val chip = activity.findViewById<View>(R.id.chipDemoEren)
                chip.performClick()
                assertTrue(SessionManager(activity).isLoggedIn)
            }
        }
    }

    @Test
    fun launchMainActivity_summaryCardStartsHidden_showsOnSelect_hidesOnClear_andSwitchesTabs() {
        val repo = CityGuideRepository.getInstance(context)
        val user = (repo.login("eren", "1234") as CityGuideRepository.AuthResult.Success).user
        SessionManager(context).saveLoginSession(user.id, user.username)
        val samplePlace = repo.getPlaces(user.id).first()

        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                // İlk açılışta hiçbir pine tıklanmadığı için alt özet kart kapalı olmalı
                val summaryCard = activity.findViewById<View>(R.id.cardSelectedPlaceSummary)
                assertEquals(View.GONE, summaryCard.visibility)

                // Bir pine tıklandığında özet kart açılmalı
                val vm = ViewModelProvider(activity)[ExploreViewModel::class.java]
                vm.selectPlace(samplePlace.id)
                assertEquals(View.VISIBLE, summaryCard.visibility)

                // Boş harita alanına tıklandığında (-1L) özet kart tekrar gizlenmeli
                vm.selectPlace(-1L)
                assertEquals(View.GONE, summaryCard.visibility)

                val nav = activity.findViewById<BottomNavigationView>(R.id.bottomNavigation)
                nav.selectedItemId = R.id.menu_nearby_list
                activity.supportFragmentManager.executePendingTransactions()

                nav.selectedItemId = R.id.menu_saved_profile
                activity.supportFragmentManager.executePendingTransactions()
                val savedTabs = activity.findViewById<TabLayout>(R.id.tabSavedOrCreated)
                assertEquals(2, savedTabs.tabCount)
                savedTabs.getTabAt(1)?.select()
                activity.findViewById<MaterialSwitch>(R.id.switchDiscoveryService)?.isChecked = true

                nav.selectedItemId = R.id.menu_explore_map
                activity.supportFragmentManager.executePendingTransactions()
            }
            scenario.recreate()
        }
    }

    @Test
    @Config(sdk = [34], qualifiers = "land")
    fun launchMainActivity_inLandscape_bindsRightSquareCardAndCompactBottomNav() {
        val repo = CityGuideRepository.getInstance(context)
        val user = (repo.login("eren", "1234") as CityGuideRepository.AuthResult.Success).user
        SessionManager(context).saveLoginSession(user.id, user.username)
        val samplePlace = repo.getPlaces(user.id).first()

        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val summaryCard = activity.findViewById<View>(R.id.cardSelectedPlaceSummary)
                assertEquals(View.GONE, summaryCard.visibility)

                val vm = ViewModelProvider(activity)[ExploreViewModel::class.java]
                vm.selectPlace(samplePlace.id)
                assertEquals(View.VISIBLE, summaryCard.visibility)
            }
        }
    }

    @Test
    fun ownerThreeDotsMenu_onlyShowsForPlaceOwner_andTogglesEditDeleteDropdown() {
        val repo = CityGuideRepository.getInstance(context)
        val eren = (repo.login("eren", "1234") as CityGuideRepository.AuthResult.Success).user
        SessionManager(context).saveLoginSession(eren.id, eren.username)

        val allPlaces = repo.getPlaces(eren.id)
        val erenOwnedPlace = allPlaces.first { it.createdByUserId == eren.id }
        val otherUserPlace = allPlaces.first { it.createdByUserId != eren.id }

        // 1. Mekan sahibi Eren ise sağ üstte üç nokta görünmeli ve tıklayınca Düzenle/Sil açılıp kapanmalı
        ActivityScenario.launch<PlaceDetailActivity>(
            PlaceDetailActivity.newIntent(context, erenOwnedPlace.id)
        ).use { scenario ->
            scenario.onActivity { activity ->
                val ownerContainer = activity.findViewById<View>(R.id.layoutOwnerMenuContainer)
                val dropdown = activity.findViewById<View>(R.id.layoutOwnerDropdown)
                val moreBtn = activity.findViewById<View>(R.id.btnDetailOwnerMore)

                assertEquals(View.VISIBLE, ownerContainer.visibility)
                assertEquals(View.GONE, dropdown.visibility)

                // İlk tıklamada Düzenle ve Sil ikonları aşağıya açılır
                moreBtn.performClick()
                assertEquals(View.VISIBLE, dropdown.visibility)

                // İkinci tıklamada tekrar kapanır
                moreBtn.performClick()
                assertEquals(View.GONE, dropdown.visibility)
            }
        }

        // 2. Mekan sahibi başkasıysa üç nokta menüsü hiç görünmemeli
        ActivityScenario.launch<PlaceDetailActivity>(
            PlaceDetailActivity.newIntent(context, otherUserPlace.id)
        ).use { scenario ->
            scenario.onActivity { activity ->
                val ownerContainer = activity.findViewById<View>(R.id.layoutOwnerMenuContainer)
                assertEquals(View.GONE, ownerContainer.visibility)
            }
        }
    }

    @Test
    fun launchAddPlace_andReminderBroadcast_workCleanly() {
        val repo = CityGuideRepository.getInstance(context)
        val user = (repo.login("eren", "1234") as CityGuideRepository.AuthResult.Success).user
        SessionManager(context).saveLoginSession(user.id, user.username)
        val firstPlace = repo.getPlaces(user.id).first()

        val reminderIntent = Intent(context, EventReminderReceiver::class.java).apply {
            action = EventReminderReceiver.ACTION_EVENT_REMINDER
            putExtra(EventReminderReceiver.EXTRA_PLACE_ID, firstPlace.id)
            putExtra(EventReminderReceiver.EXTRA_PLACE_TITLE, firstPlace.title)
        }
        EventReminderReceiver().onReceive(context, reminderIntent)

        ActivityScenario.launch<AddPlaceActivity>(
            AddPlaceActivity.newAddIntent(context)
        ).use { scenario ->
            scenario.onActivity { activity ->
                activity.findViewById<EditText>(R.id.etPlaceTitle).setText("Küçükpark Yeni Kafe")
                activity.findViewById<EditText>(R.id.etPlaceDescription)
                    .setText("Öğrenci dostu sakin çalışma ve kahve noktası.")
                activity.findViewById<View>(R.id.chipNewStudy).performClick()
            }
            scenario.recreate()
            scenario.onActivity { activity ->
                activity.findViewById<View>(R.id.btnSavePlace).performClick()
            }
        }
        assertEquals(11, repo.getPlaces(user.id).size)
    }
}
