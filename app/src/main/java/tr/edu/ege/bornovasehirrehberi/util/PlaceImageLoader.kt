package tr.edu.ege.bornovasehirrehberi.util

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.ImageView
import tr.edu.ege.bornovasehirrehberi.model.PlaceCategory

/**
 * Hafta 11 (Görsel Yükleme ve Bellek Dostu Bitmap Ölçekleme):
 * Kullanıcının galeriden seçtiği URI fotoğrafını güvenli biçimde küçülterek (inSampleSize) yükler;
 * özel fotoğraf seçilmemişse veya hazır (preset://) mekan ise kategoriye özel kapak görselini atar.
 */
object PlaceImageLoader {

    fun bindPlaceBanner(context: Context, imageView: ImageView, imageUri: String?, category: PlaceCategory) {
        if (imageUri.isNullOrBlank() || imageUri.startsWith("preset://")) {
            imageView.scaleType = ImageView.ScaleType.CENTER_CROP
            imageView.setImageResource(category.bannerRes)
            return
        }

        try {
            val uri = Uri.parse(imageUri)
            // Önce sadece görsel boyutlarını oku
            val boundsOptions = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOptions)
            }

            // Bellek taşmasını (OutOfMemoryError) önlemek için örnekleme katsayısı hesapla
            val sampleSize = calculateInSampleSize(boundsOptions, reqWidth = 900, reqHeight = 500)
            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
            }

            val bitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOptions)
            }

            if (bitmap != null) {
                imageView.scaleType = ImageView.ScaleType.CENTER_CROP
                imageView.setImageBitmap(bitmap)
            } else {
                imageView.setImageResource(category.bannerRes)
            }
        } catch (_: Exception) {
            imageView.setImageResource(category.bannerRes)
        }
    }

    private fun calculateInSampleSize(
        options: BitmapFactory.Options,
        reqWidth: Int,
        reqHeight: Int
    ): Int {
        val (height: Int, width: Int) = options.outHeight to options.outWidth
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2
            while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }
}
