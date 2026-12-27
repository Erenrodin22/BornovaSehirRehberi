package tr.edu.ege.bornovasehirrehberi

import android.content.Context
import android.content.Intent
import android.widget.EditText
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

/**
 * Tüm 6 ekranın, sekmelerin, diyalogların, servislerin ve ekran döndürme (recreate)
 * yaşam döngülerinin gerçek XML şişirme (inflation) ile hatasız çalıştığını doğrulayan uçtan uca UI testi.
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
                val chip = activity.findViewById<android.view.View>(R.id.chipDemoEren)
                chip.performClick()
                assertTrue(SessionManager(activity).isLoggedIn)
            }
        }
    }

    @Test
    fun launchMainActivity_switchAllFragments_toggleService_andRotate() {
        val repo = CityGuideRepository.getInstance(context)
        val user = (repo.login("eren", "1234") as CityGuideRepository.AuthResult.Success).user
        SessionManager(context).saveLoginSession(user.id, user.username)

        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val nav = activity.findViewById<BottomNavigationView>(R.id.bottomNavigation)

                // Kategori filtresi seçimi
                activity.findViewById<android.view.View>(R.id.chipCatStudy)?.performClick()

                // 3. Ekran: Yakındakiler
                nav.selectedItemId = R.id.menu_nearby_list
                activity.supportFragmentManager.executePendingTransactions()
                activity.findViewById<android.view.View>(R.id.chipSortRating)?.performClick()

                // 6. Ekran: Kaydedilenler & Profil
                nav.selectedItemId = R.id.menu_saved_profile
                activity.supportFragmentManager.executePendingTransactions()
                val savedTabs = activity.findViewById<TabLayout>(R.id.tabSavedOrCreated)
                assertEquals(2, savedTabs.tabCount)
                savedTabs.getTabAt(1)?.select()
                activity.findViewById<MaterialSwitch>(R.id.switchDiscoveryService)?.isChecked = true

                // 2. Ekran: Keşfet Harita
                nav.selectedItemId = R.id.menu_explore_map
                activity.supportFragmentManager.executePendingTransactions()
            }
            // Cihaz döndürme testi
            scenario.recreate()
        }
    }

    @Test
    fun launchPlaceDetail_submitReview_openReminderDialog_andAddOrEditPlace() {
        val repo = CityGuideRepository.getInstance(context)
        val user = (repo.login("eren", "1234") as CityGuideRepository.AuthResult.Success).user
        SessionManager(context).saveLoginSession(user.id, user.username)
        val firstPlace = repo.getPlaces(user.id).first()

        // 4. Ekran: Detay, yorum gönderme, hatırlatıcı diyaloğu ve döndürme
        ActivityScenario.launch<PlaceDetailActivity>(
            PlaceDetailActivity.newIntent(context, firstPlace.id)
        ).use { scenario ->
            scenario.onActivity { activity ->
                activity.findViewById<EditText>(R.id.etNewReviewComment)
                    .setText("Harika bir çalışma ortamı!")
                activity.findViewById<android.view.View>(R.id.btnSubmitReview).performClick()
                activity.findViewById<android.view.View>(R.id.btnScheduleReminder).performClick()
                activity.supportFragmentManager.executePendingTransactions()
            }
            scenario.recreate()
        }

        // Hatırlatıcı BroadcastReceiver testi
        val reminderIntent = Intent(context, EventReminderReceiver::class.java).apply {
            action = EventReminderReceiver.ACTION_EVENT_REMINDER
            putExtra(EventReminderReceiver.EXTRA_PLACE_ID, firstPlace.id)
            putExtra(EventReminderReceiver.EXTRA_PLACE_TITLE, firstPlace.title)
        }
        EventReminderReceiver().onReceive(context, reminderIntent)

        // 5. Ekran: Yeni Mekan Ekleme ve Düzenleme + Döndürme
        ActivityScenario.launch<AddPlaceActivity>(
            AddPlaceActivity.newAddIntent(context)
        ).use { scenario ->
            scenario.onActivity { activity ->
                activity.findViewById<EditText>(R.id.etPlaceTitle).setText("Küçükpark Yeni Kafe")
                activity.findViewById<EditText>(R.id.etPlaceDescription)
                    .setText("Öğrenci dostu sakin çalışma ve kahve noktası.")
                activity.findViewById<android.view.View>(R.id.chipNewStudy).performClick()
            }
            scenario.recreate()
            scenario.onActivity { activity ->
                activity.findViewById<android.view.View>(R.id.btnSavePlace).performClick()
            }
        }
        assertEquals(11, repo.getPlaces(user.id).size)
    }
}
