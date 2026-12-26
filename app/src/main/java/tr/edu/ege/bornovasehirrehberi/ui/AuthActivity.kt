package tr.edu.ege.bornovasehirrehberi.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.tabs.TabLayout
import tr.edu.ege.bornovasehirrehberi.R
import tr.edu.ege.bornovasehirrehberi.data.CityGuideRepository
import tr.edu.ege.bornovasehirrehberi.data.SessionManager
import tr.edu.ege.bornovasehirrehberi.databinding.ActivityAuthBinding

/**
 * 1. Ekran - Giriş ve Kayıt Ekranı (AuthScreen):
 * - Hafta 1-3: AppCompatActivity yaşam döngüsü, onSaveInstanceState ile ekran döndürme dayanıklılığı
 *   ve Explicit Intent ile MainActivity'ye geçiş.
 * - Hafta 9: SQLite üzerinden kullanıcı kaydı ve giriş doğrulaması + SharedPreferences oturum kaydı.
 * - Proje kontrolünün hızlı yapılabilmesi için tek dokunuşla hazır demo kullanıcı (eren, gokhan, misafir) girişi.
 */
class AuthActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAuthBinding
    private lateinit var repository: CityGuideRepository
    private lateinit var sessionManager: SessionManager
    private var isRegisterMode: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        repository = CityGuideRepository.getInstance(this)
        sessionManager = SessionManager(this)

        // Kullanıcı zaten giriş yapmışsa doğrudan Keşfet Harita ana ekranına geç
        if (sessionManager.isLoggedIn && repository.getUserById(sessionManager.loggedInUserId) != null) {
            navigateToMain()
            return
        }

        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Ekran döndürüldüyse seçili sekmeyi (Giriş / Kayıt) geri yükle
        isRegisterMode = savedInstanceState?.getBoolean(KEY_IS_REGISTER_MODE, false) ?: false
        applyAuthModeUi(isRegisterMode)
        binding.tabAuthMode.getTabAt(if (isRegisterMode) 1 else 0)?.select()

        binding.tabAuthMode.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                isRegisterMode = tab.position == 1
                applyAuthModeUi(isRegisterMode)
            }

            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })

        binding.btnSubmitAuth.setOnClickListener {
            handleAuthSubmit()
        }

        // Hızlı Demo Giriş Çipleri (Proje kontrolünde saniyeler içinde test imkanı)
        binding.chipDemoEren.setOnClickListener { performQuickDemoLogin("eren", "1234") }
        binding.chipDemoGokhan.setOnClickListener { performQuickDemoLogin("gokhan", "1234") }
        binding.chipDemoMisafir.setOnClickListener { performQuickDemoLogin("misafir", "1234") }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KEY_IS_REGISTER_MODE, isRegisterMode)
    }

    private fun applyAuthModeUi(registerMode: Boolean) {
        binding.tilFullName.visibility = if (registerMode) View.VISIBLE else View.GONE
        binding.tilBio.visibility = if (registerMode) View.VISIBLE else View.GONE
        binding.btnSubmitAuth.setText(if (registerMode) R.string.btn_register else R.string.btn_login)
    }

    private fun handleAuthSubmit() {
        val username = binding.etUsername.text?.toString().orEmpty()
        val password = binding.etPassword.text?.toString().orEmpty()

        val result = if (isRegisterMode) {
            val fullName = binding.etFullName.text?.toString().orEmpty()
            val bio = binding.etBio.text?.toString().orEmpty()
            repository.register(username, password, fullName, bio)
        } else {
            repository.login(username, password)
        }

        when (result) {
            is CityGuideRepository.AuthResult.Success -> {
                sessionManager.saveLoginSession(result.user.id, result.user.username)
                Toast.makeText(
                    this,
                    "Hoş geldin, ${result.user.fullName}!",
                    Toast.LENGTH_SHORT
                ).show()
                navigateToMain()
            }

            is CityGuideRepository.AuthResult.Error -> {
                Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun performQuickDemoLogin(username: String, password: String) {
        binding.tabAuthMode.getTabAt(0)?.select()
        binding.etUsername.setText(username)
        binding.etPassword.setText(password)
        handleAuthSubmit()
    }

    private fun navigateToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    companion object {
        private const val KEY_IS_REGISTER_MODE = "key_is_register_mode"
    }
}
