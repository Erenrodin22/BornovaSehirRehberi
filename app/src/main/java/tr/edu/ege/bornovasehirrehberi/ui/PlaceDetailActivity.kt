package tr.edu.ege.bornovasehirrehberi.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import tr.edu.ege.bornovasehirrehberi.R
import tr.edu.ege.bornovasehirrehberi.data.CityGuideRepository
import tr.edu.ege.bornovasehirrehberi.data.SessionManager
import tr.edu.ege.bornovasehirrehberi.databinding.ActivityPlaceDetailBinding
import tr.edu.ege.bornovasehirrehberi.model.Place
import tr.edu.ege.bornovasehirrehberi.ui.adapter.ReviewAdapter
import tr.edu.ege.bornovasehirrehberi.ui.dialog.DeletePlaceDialogFragment
import tr.edu.ege.bornovasehirrehberi.ui.dialog.ReminderDialogFragment
import tr.edu.ege.bornovasehirrehberi.util.IntentHelper
import tr.edu.ege.bornovasehirrehberi.util.PlaceImageLoader
import java.util.Locale

/**
 * 4. Ekran - Mekan / Etkinlik Detay Ekranı (PlaceDetailScreen):
 * - Mekan fotoğrafı, ortalama puanı (RatingBar), çalışma saatleri, açık adresi, ekleyen kullanıcı
 *   ve kullanıcı yorumları (RecyclerView + ReviewAdapter) listelenir.
 * - Mekan sahibi uygulamayı kullanan aktif kullanıcıysa sağ üstte Kaydet butonunun yanında aynı boyutta
 *   üç nokta (⋮) ikonu çıkar; tıklanınca altına Düzenle ve Sil ikonları açılır, tekrar tıklanınca kapanır.
 */
class PlaceDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPlaceDetailBinding
    private lateinit var repository: CityGuideRepository
    private lateinit var sessionManager: SessionManager
    private lateinit var reviewAdapter: ReviewAdapter

    private var placeId: Long = -1L
    private var currentPlace: Place? = null
    private var isOwnerDropdownExpanded: Boolean = false

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ ->
        showReminderDialog()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityPlaceDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = CityGuideRepository.getInstance(this)
        sessionManager = SessionManager(this)
        placeId = intent.getLongExtra(EXTRA_PLACE_ID, -1L)

        if (placeId <= 0L) {
            finish()
            return
        }

        savedInstanceState?.let { state ->
            binding.rbNewReviewRating.rating = state.getFloat(KEY_DRAFT_RATING, 5f)
            isOwnerDropdownExpanded = state.getBoolean(KEY_OWNER_MENU_OPEN, false)
        }

        reviewAdapter = ReviewAdapter()
        binding.rvReviews.apply {
            layoutManager = LinearLayoutManager(this@PlaceDetailActivity)
            adapter = reviewAdapter
        }

        // Silme onay diyaloğu sonucu dinleyicisi
        supportFragmentManager.setFragmentResultListener(
            DeletePlaceDialogFragment.REQUEST_KEY_DELETE,
            this
        ) { _, bundle ->
            val targetId = bundle.getLong(DeletePlaceDialogFragment.BUNDLE_KEY_PLACE_ID, -1L)
            if (targetId == placeId) {
                val deleted = repository.deletePlace(placeId, sessionManager.loggedInUserId)
                if (deleted) {
                    Toast.makeText(this, "Mekan silindi.", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }

        binding.btnDetailBack.setOnClickListener { finish() }

        binding.btnDetailSave.setOnClickListener {
            val saved = repository.toggleSavedPlace(sessionManager.loggedInUserId, placeId)
            Toast.makeText(
                this,
                if (saved) "Çevrimdışı favorilere eklendi" else "Favorilerden çıkarıldı",
                Toast.LENGTH_SHORT
            ).show()
            loadPlaceAndReviews()
        }

        // Mekan sahibi üç nokta (⋮) açılır/kapanır ikon menüsü
        binding.btnDetailOwnerMore.setOnClickListener {
            isOwnerDropdownExpanded = !isOwnerDropdownExpanded
            binding.layoutOwnerDropdown.visibility =
                if (isOwnerDropdownExpanded) View.VISIBLE else View.GONE
        }

        binding.btnDetailEditPlace.setOnClickListener {
            isOwnerDropdownExpanded = false
            binding.layoutOwnerDropdown.visibility = View.GONE
            startActivity(AddPlaceActivity.newEditIntent(this, placeId))
        }

        binding.btnDetailDeletePlace.setOnClickListener {
            val place = currentPlace ?: return@setOnClickListener
            isOwnerDropdownExpanded = false
            binding.layoutOwnerDropdown.visibility = View.GONE
            DeletePlaceDialogFragment.newInstance(place.id, place.title)
                .show(supportFragmentManager, "dialog_delete_from_detail")
        }

        binding.btnDirections.setOnClickListener {
            currentPlace?.let { IntentHelper.openGoogleMapsDirections(this, it) }
        }

        binding.btnSharePlace.setOnClickListener {
            currentPlace?.let { IntentHelper.sharePlaceExternally(this, it) }
        }

        binding.btnScheduleReminder.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                showReminderDialog()
            }
        }

        binding.btnSubmitReview.setOnClickListener {
            submitUserReview()
        }

        loadPlaceAndReviews()
    }

    override fun onResume() {
        super.onResume()
        // Düzenleme ekranından dönüldüğünde güncel isim, açıklama ve konumu anında yükle
        if (placeId > 0L) {
            loadPlaceAndReviews()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        if (::binding.isInitialized) {
            outState.putFloat(KEY_DRAFT_RATING, binding.rbNewReviewRating.rating)
            outState.putBoolean(KEY_OWNER_MENU_OPEN, isOwnerDropdownExpanded)
        }
    }

    private fun loadPlaceAndReviews() {
        val place = repository.getPlaceById(placeId, sessionManager.loggedInUserId)
        if (place == null) {
            finish()
            return
        }
        currentPlace = place

        val (userLat, userLng) = sessionManager.getLastLocation()

        PlaceImageLoader.bindPlaceBanner(
            context = this,
            imageView = binding.ivDetailBanner,
            imageUri = place.imageUri,
            category = place.category
        )

        binding.tvDetailCategory.text = "${place.category.displayName} • ${place.category.shortBadge}"
        binding.tvDetailTitle.text = place.title
        binding.rbDetailAverage.rating = place.averageRating
        binding.tvDetailRatingSummary.text = if (place.reviewCount > 0) {
            String.format(Locale.US, "%.1f / 5 (%d değerlendirme)", place.averageRating, place.reviewCount)
        } else {
            "Henüz değerlendirme yok"
        }
        binding.tvDetailDistance.text = "${place.formattedDistanceFrom(userLat, userLng)} uzaklıkta"
        binding.tvDetailHours.text = "🕒 Çalışma / Etkinlik Saatleri: ${place.workingHours}"
        binding.tvDetailAddress.text = "📍 Açık Adres: ${place.address}"
        binding.tvDetailCreator.text = "👤 Rehbere Ekleyen: ${place.createdByName}"
        binding.tvDetailDescription.text = place.description

        binding.btnDetailSave.setImageResource(
            if (place.isSaved) R.drawable.ic_bookmark_filled_amber else R.drawable.ic_bookmark_border_white
        )

        // Sadece mekan sahibi uygulamayı kullanan kişiyse üç nokta menüsünü göster
        val isOwner = place.createdByUserId == sessionManager.loggedInUserId
        if (isOwner) {
            binding.layoutOwnerMenuContainer.visibility = View.VISIBLE
            binding.layoutOwnerDropdown.visibility =
                if (isOwnerDropdownExpanded) View.VISIBLE else View.GONE
        } else {
            isOwnerDropdownExpanded = false
            binding.layoutOwnerMenuContainer.visibility = View.GONE
            binding.layoutOwnerDropdown.visibility = View.GONE
        }

        val reviews = repository.getReviewsForPlace(placeId)
        binding.tvReviewsSectionHeader.text = "Kullanıcı Yorumları (${reviews.size})"
        reviewAdapter.submitList(reviews)
    }

    private fun submitUserReview() {
        val rating = binding.rbNewReviewRating.rating.toInt().coerceIn(1, 5)
        val comment = binding.etNewReviewComment.text?.toString()?.trim().orEmpty()

        if (comment.length < 3) {
            Toast.makeText(this, "Lütfen en az 3 karakterlik bir yorum yazın.", Toast.LENGTH_SHORT).show()
            return
        }

        val userId = sessionManager.loggedInUserId
        if (userId <= 0L) {
            Toast.makeText(this, "Yorum yapmak için giriş yapmalısınız.", Toast.LENGTH_SHORT).show()
            return
        }

        repository.addReview(
            placeId = placeId,
            userId = userId,
            rating = rating,
            comment = comment
        )
        binding.etNewReviewComment.setText("")
        binding.rbNewReviewRating.rating = 5f
        Toast.makeText(this, "Puanınız ve yorumunuz kaydedildi!", Toast.LENGTH_SHORT).show()
        loadPlaceAndReviews()
    }

    private fun showReminderDialog() {
        val place = currentPlace ?: return
        ReminderDialogFragment.newInstance(
            placeId = place.id,
            placeTitle = place.title,
            placeCategory = place.category.displayName,
            placeAddress = place.address
        ).show(supportFragmentManager, "dialog_event_reminder")
    }

    companion object {
        private const val EXTRA_PLACE_ID = "extra_place_id"
        private const val KEY_DRAFT_RATING = "key_draft_rating"
        private const val KEY_OWNER_MENU_OPEN = "key_owner_menu_open"

        fun newIntent(context: Context, placeId: Long): Intent {
            return Intent(context, PlaceDetailActivity::class.java).apply {
                putExtra(EXTRA_PLACE_ID, placeId)
            }
        }
    }
}
