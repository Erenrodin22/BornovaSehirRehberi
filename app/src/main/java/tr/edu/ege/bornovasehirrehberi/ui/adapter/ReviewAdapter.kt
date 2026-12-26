package tr.edu.ege.bornovasehirrehberi.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import tr.edu.ege.bornovasehirrehberi.databinding.ItemReviewCardBinding
import tr.edu.ege.bornovasehirrehberi.model.Review
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Hafta 5 (RecyclerView.Adapter & ViewHolder):
 * Mekan detay ekranında kullanıcı yorumlarını ve 1-5 yıldız puanlarını listeleyen adaptör.
 */
class ReviewAdapter : RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder>() {

    private val reviews = mutableListOf<Review>()
    private val dateFormatter = SimpleDateFormat("dd MMM yyyy • HH:mm", Locale("tr", "TR"))

    fun submitList(newReviews: List<Review>) {
        reviews.clear()
        reviews.addAll(newReviews)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReviewViewHolder {
        val binding = ItemReviewCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ReviewViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ReviewViewHolder, position: Int) {
        holder.bind(reviews[position])
    }

    override fun getItemCount(): Int = reviews.size

    inner class ReviewViewHolder(
        private val binding: ItemReviewCardBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(review: Review) {
            binding.tvReviewAuthor.text = "${review.userFullName} (@${review.username})"
            val filledStars = "★".repeat(review.rating.coerceIn(1, 5))
            val emptyStars = "☆".repeat((5 - review.rating).coerceIn(0, 4))
            binding.tvReviewStars.text = "$filledStars$emptyStars (${review.rating}/5)"
            binding.tvReviewDate.text = dateFormatter.format(Date(review.createdAt))
            binding.tvReviewComment.text = review.comment
        }
    }
}
