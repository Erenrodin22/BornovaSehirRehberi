package tr.edu.ege.bornovasehirrehberi.model

import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import tr.edu.ege.bornovasehirrehberi.R

/**
 * Hafta 7 (Kotlin Classes & Enums):
 * Harita üzerindeki ilgi noktalarını ve etkinlikleri temsil eden kategori enum sınıfı.
 * Proje şartnamesi gereği her kategori haritada farklı bir pin ikonu ve renk ile gösterilir.
 */
enum class PlaceCategory(
    val dbKey: String,
    val displayName: String,
    val shortBadge: String,
    @DrawableRes val iconRes: Int,
    @DrawableRes val pinRes: Int,
    @DrawableRes val bannerRes: Int,
    @ColorRes val colorRes: Int
) {
    KAFE(
        dbKey = "KAFE",
        displayName = "Kafe",
        shortBadge = "Sosyal Mekan",
        iconRes = R.drawable.ic_cat_cafe,
        pinRes = R.drawable.pin_cafe,
        bannerRes = R.drawable.bg_banner_cafe,
        colorRes = R.color.cat_cafe
    ),
    CALISMA_ALANI(
        dbKey = "CALISMA_ALANI",
        displayName = "Çalışma Alanı",
        shortBadge = "Kampüs & Kütüphane",
        iconRes = R.drawable.ic_cat_study,
        pinRes = R.drawable.pin_study,
        bannerRes = R.drawable.bg_banner_study,
        colorRes = R.color.cat_study
    ),
    KONSER(
        dbKey = "KONSER",
        displayName = "Konser",
        shortBadge = "Canlı Etkinlik",
        iconRes = R.drawable.ic_cat_concert,
        pinRes = R.drawable.pin_concert,
        bannerRes = R.drawable.bg_banner_concert,
        colorRes = R.color.cat_concert
    ),
    SERGI(
        dbKey = "SERGI",
        displayName = "Sergi & Müze",
        shortBadge = "Kültür & Sanat",
        iconRes = R.drawable.ic_cat_exhibition,
        pinRes = R.drawable.pin_exhibition,
        bannerRes = R.drawable.bg_banner_exhibition,
        colorRes = R.color.cat_exhibition
    ),
    KULTUR_PARK(
        dbKey = "KULTUR_PARK",
        displayName = "Park & Yaşam",
        shortBadge = "Açık Alan",
        iconRes = R.drawable.ic_cat_park,
        pinRes = R.drawable.pin_park,
        bannerRes = R.drawable.bg_banner_park,
        colorRes = R.color.cat_park
    );

    companion object {
        /**
         * Veritabanından okunan kategori anahtarını güvenli biçimde PlaceCategory nesnesine çevirir.
         */
        fun fromDbKey(key: String?): PlaceCategory {
            return entries.firstOrNull { it.dbKey.equals(key, ignoreCase = true) } ?: KAFE
        }
    }
}
