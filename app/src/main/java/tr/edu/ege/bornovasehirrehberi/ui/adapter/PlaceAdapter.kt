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
 * kartlar halinde listeleyen özel RecyclerView adaptörü.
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

    fun submitList(newItems: List<Place>, currentLat: Double, currentLng: Double) {
        items.clear()
        items.addAll(newItems)
        userLat = currentLat
        userLng = currentLng
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlaceViewHolder {
        val binding = ItemPlaceCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PlaceViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PlaceViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class PlaceViewHolder(
        private val binding: ItemPlaceCardBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(place: Place) {
            val context = binding.root.context
            binding.tvPlaceTitle.text = place.title
            binding.tvCategoryBadge.text = place.category.displayName
            binding.ivCategoryIcon.setImageResource(place.category.iconRes)
            binding.tvPlaceDesc.text = place.description

            val distanceText = place.formattedDistanceFrom(userLat, userLng)
            binding.tvPlaceMeta.text = "$distanceText uzaklıkta • ${place.address}"

            binding.tvPlaceRating.text = if (place.reviewCount > 0) {
                String.format(Locale.US, "★ %.1f (%d)", place.averageRating, place.reviewCount)
            } else {
                "★ Yeni"
            }

            PlaceImageLoader.bindPlaceBanner(
                context = context,
                imageView = binding.ivPlaceBanner,
                imageUri = place.imageUri,
                category = place.category
            )

            binding.btnToggleSave.setImageResource(
                if (place.isSaved) R.drawable.ic_bookmark_filled_amber else R.drawable.ic_bookmark_border_white
            )

            binding.root.setOnClickListener { onPlaceClick(place) }
            binding.btnToggleSave.setOnClickListener { onToggleSaveClick(place) }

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
