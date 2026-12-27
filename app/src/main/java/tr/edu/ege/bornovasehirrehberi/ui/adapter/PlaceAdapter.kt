package tr.edu.ege.bornovasehirrehberi.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import tr.edu.ege.bornovasehirrehberi.R
import tr.edu.ege.bornovasehirrehberi.databinding.ItemPlaceCardBinding
import tr.edu.ege.bornovasehirrehberi.model.Place
import tr.edu.ege.bornovasehirrehberi.util.PlaceImageLoader
import java.util.Locale

/**
 * Hafta 5 & Hafta 10 (RecyclerView.Adapter ve ViewHolder Zorunlu Bileşeni):
 * Yakındakiler listesi, çevrimdışı favoriler ve kullanıcının kendi eklediği mekanları
 * kartlar halinde listeleyen özel RecyclerView adaptörüdür.
 * Ekrandan kayarak çıkan görünüm nesnelerini ViewHolder içinde geri dönüştürerek (recycle)
 * yüksek kaydırma performansı ve düşük bellek tüketimi sağlar.
 */
class PlaceAdapter(
    private val showOwnerActions: Boolean = false,
    private val onPlaceClick: (Place) -> Unit,
    private val onToggleSaveClick: (Place) -> Unit,
    private val onEditClick: ((Place) -> Unit)? = null,
    private val onDeleteClick: ((Place) -> Unit)? = null
) : RecyclerView.Adapter<PlaceAdapter.PlaceViewHolder>() {

    private val items = mutableListOf<Place>()
    private var userLat: Double = 38.4589
    private var userLng: Double = 27.2280

    /** Yeni mekan listesini ve kullanıcının güncel konumunu adaptöre yükleyerek ekranı tazeler. */
    fun submitList(newItems: List<Place>, currentLat: Double, currentLng: Double) {
        items.clear()
        items.addAll(newItems)
        userLat = currentLat
        userLng = currentLng
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlaceViewHolder {
        // item_place_card.xml tasarımını şişirerek yeni bir ViewHolder oluşturur
        val binding = ItemPlaceCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PlaceViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PlaceViewHolder, position: Int) {
        // İlgili sıradaki Place nesnesini geri dönüştürülmüş ViewHolder görünümüne bağlar
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class PlaceViewHolder(
        private val binding: ItemPlaceCardBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        /** Tek bir mekan kartının başlık, kategori, puan, mesafe, görsel ve butonlarını doldurur. */
        fun bind(place: Place) {
            val context = binding.root.context
            binding.tvPlaceTitle.text = place.title
            binding.tvCategoryBadge.text = place.category.displayName
            binding.ivCategoryIcon.setImageResource(place.category.iconRes)
            binding.tvPlaceDesc.text = place.description

            // Kullanıcının GPS konumuna olan kuş uçuşu mesafeyi hesaplayıp adresle birleştir
            val distanceText = place.formattedDistanceFrom(userLat, userLng)
            binding.tvPlaceMeta.text = "$distanceText uzaklıkta • ${place.address}"

            binding.tvPlaceRating.text = if (place.reviewCount > 0) {
                String.format(Locale.US, "★ %.1f (%d)", place.averageRating, place.reviewCount)
            } else {
                "★ Yeni"
            }

            // Galeri fotoğrafı varsa ölçekleyerek yükle, yoksa kategori kapak görselini göster
            PlaceImageLoader.bindPlaceBanner(
                context = context,
                imageView = binding.ivPlaceBanner,
                imageUri = place.imageUri,
                category = place.category
            )

            // Çevrimdışı favori durumuna göre yer imi ikonunu güncelle
            binding.btnToggleSave.setImageResource(
                if (place.isSaved) R.drawable.ic_bookmark_filled_amber else R.drawable.ic_bookmark_border_white
            )

            binding.root.setOnClickListener { onPlaceClick(place) }
            binding.btnToggleSave.setOnClickListener { onToggleSaveClick(place) }

            // Profil > Eklediğim Noktalar sekmesinde Düzenle ve Sil yönetim butonlarını göster
            if (showOwnerActions) {
                binding.layoutOwnerActions.visibility = View.VISIBLE
                binding.btnEditPlace.setOnClickListener { onEditClick?.invoke(place) }
                binding.btnDeletePlace.setOnClickListener { onDeleteClick?.invoke(place) }
            } else {
                binding.layoutOwnerActions.visibility = View.GONE
            }
        }
    }
}
