# T.C. EGE ÜNİVERSİTESİ MÜHENDİSLİK FAKÜLTESİ
## BİLGİSAYAR MÜHENDİSLİĞİ BÖLÜMÜ — 495 MOBİL PROGRAMLAMA PROJE RAPORU

- **Proje Adı:** Bornova Şehir Rehberi (Konum Tabanlı Sosyal Mekan ve Etkinlik Rehberi)
- **Ders Yürütücüsü:** Doç. Dr. Özgün YILMAZ
- **Teslim Tarihi:** 28 Aralık 2026
- **Grup Üyeleri:**
  - `05230000318` — **Eren Rodin**
  - `05230000387` — **Gökhan Tekin**
  - `05230000999` — **Serhat Er**

---

## 1. Sistem Özellikleri ve Mimari Yapı

**Bornova Şehir Rehberi**, kullanıcının bulunduğu GPS konumuna göre İzmir / Bornova ve Ege Üniversitesi Kampüsü çevresindeki ilgi noktalarını, çalışma alanlarını, kafeleri, konserleri, sergileri ve parkları **OSMDroid (OpenStreetMap)** haritası üzerinde her kategoriye özel pin ikonlarıyla gösteren; kullanıcıların yeni mekan ekleyip fotoğraf yükleyebildiği, 1–5 yıldız puan ve yorum bırakabildiği, **Google Maps** üzerinden yol tarifi alabildiği ve favorilerini **SQLite** üzerinde çevrimdışı (offline) saklayabildiği 6 ekranlı yerel (Kotlin) Android uygulamasıdır.

### 1.1. Karşılanan Gereksinimler Özeti

| Gereksinim | Uygulamadaki Karşılığı |
| :--- | :--- |
| **Giriş / Kayıt Ekranı (AuthScreen)** | AuthActivity: Kullanıcı adı/şifre ile kayıt, giriş doğrulaması, SharedPreferences kalıcı oturum ve hızlı proje kontrolü için tek tıkla hazır demo kullanıcı çipleri (eren, gokhan, misafir). |
| **Keşfet - Harita (ExploreMapScreen)** | ExploreMapFragment: OSMDroid (OpenStreetMap) üzerinde 5 farklı kategoriye özel renk ve sembolde pin ikonları, üstte arama çubuğu ve kategori filtre çipleri, pine tıklanınca açılan ve boşluğa tıklanınca gizlenen özet bilgi kartı. |
| **Yakındakiler Liste Görünümü** | NearbyListFragment: Mekanları GPS mesafesine (En Yakın), ortalama puana (En Yüksek Puan) ve tarihe (En Yeni) göre sıralayan RecyclerView + SwipeRefreshLayout ekranı. |
| **Mekan / Etkinlik Detay (PlaceDetailScreen)** | PlaceDetailActivity: Mekan fotoğrafı/kapak görseli, ortalama yıldız puanı (RatingBar), çalışma saatleri, açık adres, 'Yol Tarifi Al (Google Maps)', 'Paylaş', 'Hatırlatıcı Kur', 1–5 yıldız yorum ekleme ve mekan sahibine özel sağ üst ⋮ (Düzenle/Sil) açılır menüsü. |
| **Yeni Mekan Ekleme (AddPlaceScreen)** | AddPlaceActivity: Haritadaki mavi + butonuyla açılır. Etkileşimli haritadan kaydırıp dokunarak konum seçme veya 'Mevcut Konumumu Kullan' GPS butonu, galeriden fotoğraf seçimi, kategori ve açıklama ile kayıt/düzenleme. |
| **Kaydedilenler ve Profil (SavedPlacesScreen)** | SavedPlacesFragment: İnternet kapalıyken bile SQLite'tan açılan Çevrimdışı Favorilerim sekmesi, Eklediğim Noktalar yönetim sekmesi, kullanıcı istatistikleri ve Ön Plan Keşif Servisi anahtarı. |
| **En Az 5 Ekran Şartı** | Toplam 6 ayrı ekran (AuthActivity, ExploreMapFragment, NearbyListFragment, PlaceDetailActivity, AddPlaceActivity, SavedPlacesFragment). |
| **Ekran Döndürme Dayanıklılığı** | Yön kilidi kullanılmamıştır. ExploreViewModel, onSaveInstanceState, DialogFragment ve yatay moda özel res/layout-land/ sağ kare özet kart tasarımıyla tam döndürme dayanıklılığı sağlanmıştır. |
| **RecyclerView ve Widget Çeşitliliği** | PlaceAdapter ve ReviewAdapter (RecyclerView.Adapter + ViewHolder) ile 3 ekranda liste; ayrıca ConstraintLayout, MaterialCardView, ChipGroup, TabLayout, RatingBar, MaterialSwitch, BottomNavigationView, FAB ve DialogFragment. |
| **Örtülü Intent (Implicit Intent)** | Intent.ACTION_SEND (Intent.createChooser) ile harici uygulamalara mekan paylaşımı, google.navigation:/geo: ile Google Maps yol tarifi ve ACTION_OPEN_DOCUMENT ile galeri fotoğrafı seçimi. |
| **Hazır Kullanıcı ve Mekan Verisi** | BornovaSeedData: İlk kurulumda otomatik yüklenen 3 hazır kullanıcı, 10 gerçek koordinatlı Bornova/Ege Kampüs mekanı, 12 yorum ve örnek favori kayıtları. |
| **Ekstra Müfredat Özellikleri (Hafta 12-14)** | NearbyDiscoveryService (ForegroundService), EventReminderScheduler & EventReminderReceiver (AlarmManager + NotificationCompat) ve LocationProviderStateReceiver (BroadcastReceiver). |

### 1.2. Uygulama Ekranları (6 Ekran)

- **1. Giriş ve Kayıt Ekranı (AuthActivity):** Kullanıcıların sisteme yeni kayıt oluşturabildiği veya mevcut kullanıcı adı/şifreleriyle giriş yapabildiği ekrandır. TabLayout ile Giriş Yap ve Kayıt Ol modları arasında geçiş yapılır. Proje kontrolünün hızlı gerçekleştirilebilmesi için ekranın alt kısmında hazır kullanıcıları (eren, gokhan, misafir) tek dokunuşla doldurup giriş yapan çipler yer alır.
- **2. Keşfet Harita Ekranı (ExploreMapFragment — Dikey ve Yatay Özel Tasarım):** OSMDroid harita bileşeni üzerinde 5 farklı kategori (Kafe, Çalışma Alanı, Konser, Sergi & Müze, Park & Yaşam) kendine özgü renk ve vektör sembollü pinlerle gösterilir. Üst kısımda anlık arama çubuğu ve kategori filtreleme çipleri yer alır. Bir pine tıklandığında mekanın özet kartı açılır; haritada pin olmayan boş bir noktaya tek dokunulduğunda (singleTapConfirmedHelper) özet kart gizlenir. Cihaz yatay moda (landscape) çevrildiğinde res/layout-land/ tasarımı devreye girerek alt navigasyon barını inceltir ve mekan özet kartını haritayı kapatmayacak biçimde sağ tarafta kompakt kare kart olarak konumlandırır.
- **3. Yakındakiler Liste Ekranı (NearbyListFragment):** Haritadaki noktaları RecyclerView ve özel PlaceAdapter kullanarak kartlar halinde listeler. Kullanıcı konumuna olan kuş uçuşu mesafe (Location.distanceBetween ile metre/km), ortalama puan ve yorum sayısı her kartta gösterilir. En Yakın, En Yüksek Puan ve En Yeni çipleriyle sıralanabilir.
- **4. Mekan / Etkinlik Detay ve Yorum Ekranı (PlaceDetailActivity):** Mekan kapak fotoğrafı, ortalama puanı (RatingBar), çalışma saatleri, açık adresi ve ekleyen kullanıcı bilgisi sunulur. 'Yol Tarifi Al' butonu Google Maps navigasyonunu başlatır, 'Paylaş' butonu harici uygulamalara mekan bilgisini aktarır, 'Hatırlatıcı Kur' butonu DialogFragment ve AlarmManager ile zamanlanmış bildirim (10 saniyelik canlı sunum demosu dahil) kurar. Eğer mekanı görüntüleyen kişi mekanın sahibiyse sağ üstte Kaydet butonunun yanında aynı boyutta üç nokta (⋮) ikonu belirir; tıklandığında hemen altına Düzenle ve Sil ikonları açılır, tekrar tıklandığında gizlenir. Başkasının mekanında bu ikon görünmez.
- **5. Yeni Mekan / Etkinlik Ekleme ve Düzenleme Ekranı (AddPlaceActivity):** Harita üzerindeki mavi + butonuyla açılır. Etkileşimli haritada requestDisallowInterceptTouchEvent kullanılarak dış sayfa kaydırmasıyla çakışma engellenmiştir; harita her yöne serbestçe kaydırılıp dokunularak koordinat seçilebilir veya tam genişlikteki 'Mevcut Konumumu Kullan' butonuyla anlık GPS konumu alınabilir. Galeriden kalıcı URI izniyle fotoğraf seçilip mekan kaydedilir veya güncellenir.
- **6. Kaydedilenler ve Profil Ekranı (SavedPlacesFragment):** Kullanıcının profil bilgilerini, istatistiklerini (Kaydedilen, Eklenen, Yorum sayısı), Hafta 12 Ön Plan Keşif Servisi (NearbyDiscoveryService) anahtarını ve iki sekmeli (Çevrimdışı Favorilerim / Eklediğim Noktalar) RecyclerView listesini içerir. Tüm veriler SQLite üzerinde tutulduğu için uçak modunda / çevrimdışı durumda dahi eksiksiz çalışır.

### 1.3. SQLite Veritabanı Tabloları (`bornova_city_guide.db`)

- `users (_id, username UNIQUE, password, full_name, bio, created_at): Kayıtlı kullanıcı hesapları.`
- `places (_id, title, category, description, address, working_hours, latitude, longitude, image_uri, created_by_user_id FK, created_at): Mekan ve etkinlik kayıtları.`
- `reviews (_id, place_id FK CASCADE, user_id FK CASCADE, rating 1..5, comment, created_at): Yıldız puanları ve kullanıcı yorumları.`
- `saved_places (user_id FK CASCADE, place_id FK CASCADE, saved_at, PRIMARY KEY(user_id, place_id)): Çevrimdışı favori mekan eşleşmeleri.`

---
## 2. Uygulama Ekran Görüntüleri

### Şekil 1: Giriş ve Kayıt Ekranı (AuthActivity)
*Kullanıcı adı/şifre ile Giriş Yap ve Kayıt Ol sekmeleri ile hızlı proje kontrolü için hazır demo hesap çipleri.*

![Şekil 1: Giriş ve Kayıt Ekranı (AuthActivity)](../rapor/screenshots/sekil1_giris_ekrani.jpg)

### Şekil 2: Keşfet Harita Görünümü — Dikey Mod (ExploreMapFragment)
*Bornova ve Ege Üniversitesi Kampüsü üzerindeki 5 farklı kategorinin özel pinleri, GPS konumu, arama ve kategori filtre çipleri.*

![Şekil 2: Keşfet Harita Görünümü — Dikey Mod (ExploreMapFragment)](../rapor/screenshots/sekil2_kesfet_harita_dikey.jpg)

### Şekil 3: Keşfet Harita Görünümü — Yatay Mod / Landscape (layout-land)
*Cihaz yan çevrildiğinde daralan alt navigasyon barı ve haritayı kapatmadan sağ tarafta açılan kare mekan özet kartı.*

![Şekil 3: Keşfet Harita Görünümü — Yatay Mod / Landscape (layout-land)](../rapor/screenshots/sekil3_kesfet_harita_yatay.jpg)

### Şekil 4: Yakındakiler Liste Ekranı (NearbyListFragment)
*Kullanıcının GPS konumuna olan mesafeye, puana ve tarihe göre sıralanabilen RecyclerView mekan kartları.*

![Şekil 4: Yakındakiler Liste Ekranı (NearbyListFragment)](../rapor/screenshots/sekil4_yakindakiler_listesi.jpg)

### Şekil 5: Mekan Detay, Yorumlama ve Mekan Sahibi Üç Nokta (⋮) Menüsü (PlaceDetailActivity)
*Mekan bilgileri, Yol Tarifi Al (Google Maps), Paylaş, Hatırlatıcı Kur, 1–5 yıldız puanlama ve sağ üstte mekan sahibine açılan Düzenle/Sil ikonları.*

![Şekil 5: Mekan Detay, Yorumlama ve Mekan Sahibi Üç Nokta (⋮) Menüsü (PlaceDetailActivity)](../rapor/screenshots/sekil5_mekan_detay_sahip_menusu.jpg)

### Şekil 6: Yeni Mekan / Etkinlik Ekleme Ekranı (AddPlaceActivity)
*Etkileşimli haritadan kaydırıp dokunarak konum seçimi, Mevcut Konumumu Kullan GPS butonu, fotoğraf yükleme ve kategori seçimi.*

![Şekil 6: Yeni Mekan / Etkinlik Ekleme Ekranı (AddPlaceActivity)](../rapor/screenshots/sekil6_yeni_mekan_ekleme.jpg)

### Şekil 7: Çevrimdışı Kaydedilenler, Profil ve Ön Plan Servisi (SavedPlacesFragment)
*Kullanıcı istatistikleri, Yakın Mekan Keşif Radarı (ForegroundService) anahtarı ve çevrimdışı çalışan SQLite favori listesi.*

![Şekil 7: Çevrimdışı Kaydedilenler, Profil ve Ön Plan Servisi (SavedPlacesFragment)](../rapor/screenshots/sekil7_kaydedilenler_ve_profil.jpg)

---
## 3. Kaynak Kodları (Detaylı Türkçe Yorum Satırlarıyla)

### 3.1. `build.gradle.kts` — Gradle Modül Yapılandırması ve Bağımlılıklar
Dosya yolu: `app/build.gradle.kts`

```kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "tr.edu.ege.bornovasehirrehberi"
    compileSdk = 34

    defaultConfig {
        applicationId = "tr.edu.ege.bornovasehirrehberi"
        minSdk = 24
        targetSdk = 34
        versionCode = 3
        versionName = "1.0.2"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        viewBinding = true
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            all {
                it.systemProperty(
                    "robolectric.dependency.repo.url",
                    "https://maven-central.storage-download.googleapis.com/maven2/"
                )
            }
        }
    }
}

dependencies {
    // Temel AndroidX ve Material Design bileşenleri (Hafta 1-7)
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.cardview:cardview:1.0.0")
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")

    // Activity, Fragment ve Lifecycle / ViewModel (Ekran döndürme dayanıklılığı - Hafta 2-6)
    implementation("androidx.activity:activity-ktx:1.9.2")
    implementation("androidx.fragment:fragment-ktx:1.8.3")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.6")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.8.6")
    implementation("androidx.preference:preference-ktx:1.2.1")

    // Harita & GPS Konum Servisleri (OSMDroid + Google Play Services Location)
    implementation("org.osmdroid:osmdroid-android:6.1.18")
    implementation("com.google.android.gms:play-services-location:21.3.0")

    // Birim Testleri (Hafta 3-4 Debugging & Unit Testing)
    testImplementation("junit:junit:4.13.2")
    testImplementation("androidx.test:core:1.6.1")
    testImplementation("org.robolectric:robolectric:4.13")
}
```

### 3.2. `AndroidManifest.xml` — Uygulama İzinleri ve Bileşen Bildirimleri (Activity, Service, Receiver)
Dosya yolu: `app/src/main/AndroidManifest.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <!-- Harita karoları (OSMDroid) ve çevrimiçi harita önbelleği için ağ izinleri -->
    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />

    <!-- GPS ve Konum Servisi İzinleri (Android Location API & Vogella) -->
    <uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
    <uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />

    <!-- Hafta 12-13 Bildirim ve Ön Plan Servisi İzinleri -->
    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE_DATA_SYNC" />

    <application
        android:allowBackup="true"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.BornovaSehirRehberi">

        <!-- 1. Ekran: Giriş / Kayıt Ekranı (AuthScreen) - Ekran döndürmeye açık! -->
        <activity
            android:name=".ui.AuthActivity"
            android:exported="true"
            android:windowSoftInputMode="adjustResize">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

        <!-- Ana Kabuk: Keşfet Harita (2. Ekran), Yakındakiler Liste (3. Ekran), Kaydedilenler & Profil (6. Ekran) -->
        <activity
            android:name=".ui.MainActivity"
            android:exported="false"
            android:windowSoftInputMode="adjustPan" />

        <!-- 4. Ekran: Mekan / Etkinlik Detay ve Yorum/Puan Ekranı (PlaceDetailScreen) -->
        <activity
            android:name=".ui.PlaceDetailActivity"
            android:exported="false"
            android:windowSoftInputMode="adjustResize" />

        <!-- 5. Ekran: Yeni Mekan / Etkinlik Ekleme ve Düzenleme Ekranı (AddPlaceScreen) -->
        <activity
            android:name=".ui.AddPlaceActivity"
            android:exported="false"
            android:windowSoftInputMode="adjustResize" />

        <!-- Hafta 12: Yakın Mekan Keşif Ön Plan Servisi (ForegroundService) -->
        <service
            android:name=".service.NearbyDiscoveryService"
            android:exported="false"
            android:foregroundServiceType="dataSync" />

        <!-- Hafta 13-14: Etkinlik Hatırlatıcı AlarmManager Yayın Alıcısı (BroadcastReceiver) -->
        <receiver
            android:name=".service.EventReminderReceiver"
            android:exported="false">
            <intent-filter>
                <action android:name="tr.edu.ege.bornovasehirrehberi.ACTION_EVENT_REMINDER" />
            </intent-filter>
        </receiver>

    </application>

</manifest>
```

### 3.3. `PlaceCategory.kt` — Kategori Enum Sınıfı ve Özel Pin Eşleşmeleri
Dosya yolu: `app/src/main/java/tr/edu/ege/bornovasehirrehberi/model/PlaceCategory.kt`

```kotlin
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
```

### 3.4. `Models.kt` — Kullanıcı, Mekan ve Yorum Veri Modelleri + Mesafe Hesabı
Dosya yolu: `app/src/main/java/tr/edu/ege/bornovasehirrehberi/model/Models.kt`

```kotlin
package tr.edu.ege.bornovasehirrehberi.model

import android.location.Location
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Hafta 2 & Hafta 7 (Model Katmanı ve Kotlin Data Classes):
 * Uygulamanın temel veri modelleri: Kullanıcı (User), Mekan/Etkinlik (Place) ve Yorum (Review).
 */
data class User(
    val id: Long,
    val username: String,
    val fullName: String,
    val bio: String,
    val createdAt: Long
)

data class Place(
    val id: Long,
    val title: String,
    val category: PlaceCategory,
    val description: String,
    val address: String,
    val workingHours: String,
    val latitude: Double,
    val longitude: Double,
    val imageUri: String?,
    val createdByUserId: Long,
    val createdByName: String,
    val averageRating: Float,
    val reviewCount: Int,
    val isSaved: Boolean,
    val createdAt: Long
) {
    /**
     * Kullanıcının güncel GPS koordinatı ile mekan arasındaki kuş uçuşu mesafeyi metre cinsinden hesaplar.
     * Android Location.distanceBetween mevcut olmadığında (örn. saf JVM birim testlerinde) Haversine formülü kullanılır.
     */
    fun distanceMetersFrom(userLat: Double, userLng: Double): Float {
        return try {
            val results = FloatArray(1)
            Location.distanceBetween(userLat, userLng, latitude, longitude, results)
            if (results[0] > 0f || (userLat == latitude && userLng == longitude)) {
                results[0]
            } else {
                haversineMeters(userLat, userLng, latitude, longitude)
            }
        } catch (_: Throwable) {
            haversineMeters(userLat, userLng, latitude, longitude)
        }
    }

    /**
     * Mesafeyi kullanıcı dostu Türkçe metin olarak döndürür (Örn: "320 m" veya "1.4 km").
     */
    fun formattedDistanceFrom(userLat: Double, userLng: Double): String {
        val meters = distanceMetersFrom(userLat, userLng)
        return if (meters < 1000f) {
            "${meters.toInt()} m"
        } else {
            String.format(Locale.US, "%.1f km", meters / 1000f)
        }
    }

    companion object {
        private fun haversineMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Float {
            val earthRadius = 6371000.0
            val dLat = Math.toRadians(lat2 - lat1)
            val dLon = Math.toRadians(lon2 - lon1)
            val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
            val c = 2 * atan2(sqrt(a), sqrt(1 - a))
            return (earthRadius * c).toFloat()
        }
    }
}

data class Review(
    val id: Long,
    val placeId: Long,
    val userId: Long,
    val username: String,
    val userFullName: String,
    val rating: Int,
    val comment: String,
    val createdAt: Long
)
```

### 3.5. `CityGuideDbSchema.kt` — SQLite Veritabanı Tablo ve Sütun Şeması (Hafta 9)
Dosya yolu: `app/src/main/java/tr/edu/ege/bornovasehirrehberi/data/CityGuideDbSchema.kt`

```kotlin
package tr.edu.ege.bornovasehirrehberi.data

/**
 * Hafta 9 (SQLite Databases - Defining a Schema):
 * Derste incelenen CriminalIntent (CrimeDbSchema) yapısına birebir uygun olarak
 * tüm veritabanı tablo ve sütun isimlerini tek bir merkezi şema nesnesinde toplar.
 */
object CityGuideDbSchema {

    const val DATABASE_NAME = "bornova_city_guide.db"
    const val DATABASE_VERSION = 1

    object UsersTable {
        const val NAME = "users"

        object Cols {
            const val ID = "_id"
            const val USERNAME = "username"
            const val PASSWORD = "password"
            const val FULL_NAME = "full_name"
            const val BIO = "bio"
            const val CREATED_AT = "created_at"
        }
    }

    object PlacesTable {
        const val NAME = "places"

        object Cols {
            const val ID = "_id"
            const val TITLE = "title"
            const val CATEGORY = "category"
            const val DESCRIPTION = "description"
            const val ADDRESS = "address"
            const val WORKING_HOURS = "working_hours"
            const val LATITUDE = "latitude"
            const val LONGITUDE = "longitude"
            const val IMAGE_URI = "image_uri"
            const val CREATED_BY_USER_ID = "created_by_user_id"
            const val CREATED_AT = "created_at"
        }
    }

    object ReviewsTable {
        const val NAME = "reviews"

        object Cols {
            const val ID = "_id"
            const val PLACE_ID = "place_id"
            const val USER_ID = "user_id"
            const val RATING = "rating"
            const val COMMENT = "comment"
            const val CREATED_AT = "created_at"
        }
    }

    object SavedPlacesTable {
        const val NAME = "saved_places"

        object Cols {
            const val USER_ID = "user_id"
            const val PLACE_ID = "place_id"
            const val SAVED_AT = "saved_at"
        }
    }
}
```

### 3.6. `CityGuideDatabaseHelper.kt` — SQLiteOpenHelper Veritabanı Kurulum Sınıfı (Hafta 9)
Dosya yolu: `app/src/main/java/tr/edu/ege/bornovasehirrehberi/data/CityGuideDatabaseHelper.kt`

```kotlin
package tr.edu.ege.bornovasehirrehberi.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import tr.edu.ege.bornovasehirrehberi.data.CityGuideDbSchema.PlacesTable
import tr.edu.ege.bornovasehirrehberi.data.CityGuideDbSchema.ReviewsTable
import tr.edu.ege.bornovasehirrehberi.data.CityGuideDbSchema.SavedPlacesTable
import tr.edu.ege.bornovasehirrehberi.data.CityGuideDbSchema.UsersTable

/**
 * Hafta 9 (SQLiteOpenHelper - Building Your Initial Database):
 * Derste işlenen CrimeBaseHelper sınıfı gibi SQLite veritabanı dosyasını uygulama sandbox'ında
 * (/data/data/tr.edu.ege.bornovasehirrehberi/databases/) oluşturur, tabloları kurar ve
 * ilk açılışta Bornova/Ege Üniversitesi hazır verilerini yükler.
 */
class CityGuideDatabaseHelper(context: Context) : SQLiteOpenHelper(
    context.applicationContext,
    CityGuideDbSchema.DATABASE_NAME,
    null,
    CityGuideDbSchema.DATABASE_VERSION
) {

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        // Bir mekan silindiğinde ona ait yorumların ve favori kayıtlarının da tutarlı silinmesi için:
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        // 1. Kullanıcılar Tablosu
        db.execSQL(
            """
            CREATE TABLE ${UsersTable.NAME} (
                ${UsersTable.Cols.ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                ${UsersTable.Cols.USERNAME} TEXT NOT NULL UNIQUE COLLATE NOCASE,
                ${UsersTable.Cols.PASSWORD} TEXT NOT NULL,
                ${UsersTable.Cols.FULL_NAME} TEXT NOT NULL,
                ${UsersTable.Cols.BIO} TEXT NOT NULL DEFAULT '',
                ${UsersTable.Cols.CREATED_AT} INTEGER NOT NULL
            )
            """.trimIndent()
        )

        // 2. Mekanlar ve Etkinlikler Tablosu
        db.execSQL(
            """
            CREATE TABLE ${PlacesTable.NAME} (
                ${PlacesTable.Cols.ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                ${PlacesTable.Cols.TITLE} TEXT NOT NULL,
                ${PlacesTable.Cols.CATEGORY} TEXT NOT NULL,
                ${PlacesTable.Cols.DESCRIPTION} TEXT NOT NULL,
                ${PlacesTable.Cols.ADDRESS} TEXT NOT NULL,
                ${PlacesTable.Cols.WORKING_HOURS} TEXT NOT NULL,
                ${PlacesTable.Cols.LATITUDE} REAL NOT NULL,
                ${PlacesTable.Cols.LONGITUDE} REAL NOT NULL,
                ${PlacesTable.Cols.IMAGE_URI} TEXT,
                ${PlacesTable.Cols.CREATED_BY_USER_ID} INTEGER NOT NULL,
                ${PlacesTable.Cols.CREATED_AT} INTEGER NOT NULL,
                FOREIGN KEY(${PlacesTable.Cols.CREATED_BY_USER_ID})
                    REFERENCES ${UsersTable.NAME}(${UsersTable.Cols.ID}) ON DELETE CASCADE
            )
            """.trimIndent()
        )

        // 3. Yorumlar ve Yıldız Puanları Tablosu (1-5 Yıldız)
        db.execSQL(
            """
            CREATE TABLE ${ReviewsTable.NAME} (
                ${ReviewsTable.Cols.ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                ${ReviewsTable.Cols.PLACE_ID} INTEGER NOT NULL,
                ${ReviewsTable.Cols.USER_ID} INTEGER NOT NULL,
                ${ReviewsTable.Cols.RATING} INTEGER NOT NULL CHECK(${ReviewsTable.Cols.RATING} BETWEEN 1 AND 5),
                ${ReviewsTable.Cols.COMMENT} TEXT NOT NULL,
                ${ReviewsTable.Cols.CREATED_AT} INTEGER NOT NULL,
                FOREIGN KEY(${ReviewsTable.Cols.PLACE_ID})
                    REFERENCES ${PlacesTable.NAME}(${PlacesTable.Cols.ID}) ON DELETE CASCADE,
                FOREIGN KEY(${ReviewsTable.Cols.USER_ID})
                    REFERENCES ${UsersTable.NAME}(${UsersTable.Cols.ID}) ON DELETE CASCADE
            )
            """.trimIndent()
        )

        // 4. Çevrimdışı Kaydedilen Mekanlar (Favoriler) Tablosu
        db.execSQL(
            """
            CREATE TABLE ${SavedPlacesTable.NAME} (
                ${SavedPlacesTable.Cols.USER_ID} INTEGER NOT NULL,
                ${SavedPlacesTable.Cols.PLACE_ID} INTEGER NOT NULL,
                ${SavedPlacesTable.Cols.SAVED_AT} INTEGER NOT NULL,
                PRIMARY KEY (${SavedPlacesTable.Cols.USER_ID}, ${SavedPlacesTable.Cols.PLACE_ID}),
                FOREIGN KEY(${SavedPlacesTable.Cols.USER_ID})
                    REFERENCES ${UsersTable.NAME}(${UsersTable.Cols.ID}) ON DELETE CASCADE,
                FOREIGN KEY(${SavedPlacesTable.Cols.PLACE_ID})
                    REFERENCES ${PlacesTable.NAME}(${PlacesTable.Cols.ID}) ON DELETE CASCADE
            )
            """.trimIndent()
        )

        // İlk kurulumda Bornova & Ege Kampüs hazır veri setini tek transaction içinde yükle
        BornovaSeedData.seed(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS ${SavedPlacesTable.NAME}")
        db.execSQL("DROP TABLE IF EXISTS ${ReviewsTable.NAME}")
        db.execSQL("DROP TABLE IF EXISTS ${PlacesTable.NAME}")
        db.execSQL("DROP TABLE IF EXISTS ${UsersTable.NAME}")
        onCreate(db)
    }
}
```

### 3.7. `CursorWrappers.kt` — CursorWrapper Tip Güvenli Satır Dönüştürücüleri (Hafta 9)
Dosya yolu: `app/src/main/java/tr/edu/ege/bornovasehirrehberi/data/CursorWrappers.kt`

```kotlin
package tr.edu.ege.bornovasehirrehberi.data

import android.database.Cursor
import android.database.CursorWrapper
import tr.edu.ege.bornovasehirrehberi.data.CityGuideDbSchema.PlacesTable
import tr.edu.ege.bornovasehirrehberi.data.CityGuideDbSchema.ReviewsTable
import tr.edu.ege.bornovasehirrehberi.data.CityGuideDbSchema.UsersTable
import tr.edu.ege.bornovasehirrehberi.model.Place
import tr.edu.ege.bornovasehirrehberi.model.PlaceCategory
import tr.edu.ege.bornovasehirrehberi.model.Review
import tr.edu.ege.bornovasehirrehberi.model.User

/**
 * Hafta 9 (CursorWrapper Kullanımı - CrimeCursorWrapper Kalıbı):
 * SQLite sorgularından dönen ham Cursor satırlarını tip güvenli Kotlin model nesnelerine dönüştürür.
 */
class UserCursorWrapper(cursor: Cursor) : CursorWrapper(cursor) {
    fun getUser(): User {
        val id = getLong(getColumnIndexOrThrow(UsersTable.Cols.ID))
        val username = getString(getColumnIndexOrThrow(UsersTable.Cols.USERNAME))
        val fullName = getString(getColumnIndexOrThrow(UsersTable.Cols.FULL_NAME))
        val bio = getString(getColumnIndexOrThrow(UsersTable.Cols.BIO)) ?: ""
        val createdAt = getLong(getColumnIndexOrThrow(UsersTable.Cols.CREATED_AT))
        return User(
            id = id,
            username = username,
            fullName = fullName,
            bio = bio,
            createdAt = createdAt
        )
    }
}

class PlaceCursorWrapper(cursor: Cursor) : CursorWrapper(cursor) {
    fun getPlace(): Place {
        val id = getLong(getColumnIndexOrThrow(PlacesTable.Cols.ID))
        val title = getString(getColumnIndexOrThrow(PlacesTable.Cols.TITLE))
        val categoryKey = getString(getColumnIndexOrThrow(PlacesTable.Cols.CATEGORY))
        val description = getString(getColumnIndexOrThrow(PlacesTable.Cols.DESCRIPTION))
        val address = getString(getColumnIndexOrThrow(PlacesTable.Cols.ADDRESS))
        val workingHours = getString(getColumnIndexOrThrow(PlacesTable.Cols.WORKING_HOURS))
        val latitude = getDouble(getColumnIndexOrThrow(PlacesTable.Cols.LATITUDE))
        val longitude = getDouble(getColumnIndexOrThrow(PlacesTable.Cols.LONGITUDE))
        val imageIdx = getColumnIndexOrThrow(PlacesTable.Cols.IMAGE_URI)
        val imageUri = if (isNull(imageIdx)) null else getString(imageIdx)
        val createdByUserId = getLong(getColumnIndexOrThrow(PlacesTable.Cols.CREATED_BY_USER_ID))
        val createdAt = getLong(getColumnIndexOrThrow(PlacesTable.Cols.CREATED_AT))

        // JOIN sorgusundan gelen ek özet alanlar:
        val createdByNameIdx = getColumnIndex("creator_name")
        val createdByName = if (createdByNameIdx >= 0 && !isNull(createdByNameIdx)) {
            getString(createdByNameIdx)
        } else {
            "Kampüs Rehberi"
        }

        val avgIdx = getColumnIndex("avg_rating")
        val avgRating = if (avgIdx >= 0 && !isNull(avgIdx)) getFloat(avgIdx) else 0f

        val countIdx = getColumnIndex("review_count")
        val reviewCount = if (countIdx >= 0 && !isNull(countIdx)) getInt(countIdx) else 0

        val savedIdx = getColumnIndex("is_saved")
        val isSaved = savedIdx >= 0 && !isNull(savedIdx) && getInt(savedIdx) > 0

        return Place(
            id = id,
            title = title,
            category = PlaceCategory.fromDbKey(categoryKey),
            description = description,
            address = address,
            workingHours = workingHours,
            latitude = latitude,
            longitude = longitude,
            imageUri = imageUri,
            createdByUserId = createdByUserId,
            createdByName = createdByName,
            averageRating = avgRating,
            reviewCount = reviewCount,
            isSaved = isSaved,
            createdAt = createdAt
        )
    }
}

class ReviewCursorWrapper(cursor: Cursor) : CursorWrapper(cursor) {
    fun getReview(): Review {
        val id = getLong(getColumnIndexOrThrow(ReviewsTable.Cols.ID))
        val placeId = getLong(getColumnIndexOrThrow(ReviewsTable.Cols.PLACE_ID))
        val userId = getLong(getColumnIndexOrThrow(ReviewsTable.Cols.USER_ID))
        val rating = getInt(getColumnIndexOrThrow(ReviewsTable.Cols.RATING))
        val comment = getString(getColumnIndexOrThrow(ReviewsTable.Cols.COMMENT))
        val createdAt = getLong(getColumnIndexOrThrow(ReviewsTable.Cols.CREATED_AT))

        val usernameIdx = getColumnIndex("author_username")
        val username = if (usernameIdx >= 0 && !isNull(usernameIdx)) getString(usernameIdx) else "kullanici"

        val fullNameIdx = getColumnIndex("author_full_name")
        val fullName = if (fullNameIdx >= 0 && !isNull(fullNameIdx)) getString(fullNameIdx) else username

        return Review(
            id = id,
            placeId = placeId,
            userId = userId,
            username = username,
            userFullName = fullName,
            rating = rating,
            comment = comment,
            createdAt = createdAt
        )
    }
}
```

### 3.8. `BornovaSeedData.kt` — İzmir / Bornova ve Ege Kampüs Hazır Veri Seti
Dosya yolu: `app/src/main/java/tr/edu/ege/bornovasehirrehberi/data/BornovaSeedData.kt`

```kotlin
package tr.edu.ege.bornovasehirrehberi.data

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import tr.edu.ege.bornovasehirrehberi.data.CityGuideDbSchema.PlacesTable
import tr.edu.ege.bornovasehirrehberi.data.CityGuideDbSchema.ReviewsTable
import tr.edu.ege.bornovasehirrehberi.data.CityGuideDbSchema.SavedPlacesTable
import tr.edu.ege.bornovasehirrehberi.data.CityGuideDbSchema.UsersTable
import tr.edu.ege.bornovasehirrehberi.model.PlaceCategory

/**
 * Proje Şartnamesi Zorunlu İster:
 * "Proje kontrolünün hızlı yapılabilmesi için hazır yaratılmış; kullanıcılar,
 * mekan ve etkinlik noktaları oluşturunuz."
 *
 * İzmir / Bornova - Ege Üniversitesi Kampüsü ve çevresine ait gerçek koordinatlı
 * mekan, etkinlik, kullanıcı, yorum ve favori verilerini ilk veritabanı kurulumunda yükler.
 */
object BornovaSeedData {

    // GPS izni verilmediğinde veya emülatör varsayılan konumda olduğunda merkez alınacak Ege Kampüs koordinatı
    const val DEFAULT_EGE_CAMPUS_LAT = 38.4589
    const val DEFAULT_EGE_CAMPUS_LNG = 27.2280

    fun seed(db: SQLiteDatabase) {
        val now = System.currentTimeMillis()

        // 1) Hazır Demo Kullanıcılar (Şifre: 1234)
        val erenId = insertUser(
            db = db,
            username = "eren",
            password = "1234",
            fullName = "Eren Rodin",
            bio = "Ege Üniversitesi Bilgisayar Mühendisliği öğrencisi • Kampüs ve Bornova kaşifi",
            createdAt = now - 86_400_000L * 10
        )
        val gokhanId = insertUser(
            db = db,
            username = "gokhan",
            password = "1234",
            fullName = "Gökhan",
            bio = "Ege CENG • Kahve, çalışma mekanları ve açıkhava konserleri meraklısı",
            createdAt = now - 86_400_000L * 8
        )
        val misafirId = insertUser(
            db = db,
            username = "misafir",
            password = "1234",
            fullName = "Kampüs Misafiri",
            bio = "Bornova etkinlik ve kültür rehberi kullanıcısı",
            createdAt = now - 86_400_000L * 5
        )

        // 2) İzmir / Bornova & Ege Üniversitesi Kampüsü Hazır Mekan ve Etkinlik Noktaları (10 Nokta, 5 Kategori)
        val p1 = insertPlace(
            db = db,
            title = "Ege Üniversitesi Merkez Kütüphanesi",
            category = PlaceCategory.CALISMA_ALANI,
            description = "Geniş sessiz çalışma salonları, grup çalışma odaları, yüksek hızlı eduroam bağlantısı ve vize/final dönemlerinde 7/24 açık okuma salonu ile kampüsün kalbi.",
            address = "Ege Üniversitesi Kampüsü, Erzene Mah., 35040 Bornova/İzmir",
            workingHours = "Hafta içi 08:30 - 22:00 (Sınav haftası 7/24)",
            lat = 38.4589,
            lng = 27.2280,
            imageUri = "preset://study_library",
            creatorId = erenId,
            createdAt = now - 86_400_000L * 9
        )

        val p2 = insertPlace(
            db = db,
            title = "Küçükpark Roastery & Üçüncü Nesil Kahve",
            category = PlaceCategory.KAFE,
            description = "Taze kavrulmuş nitelikli kahve çekirdekleri, prizli geniş ahşap masaları ve öğrenci dostu atmosferiyle ders sonrası mola noktası.",
            address = "Kazımdirik Mah. 162. Sok. Küçükpark Meydanı No:14, Bornova/İzmir",
            workingHours = "Her gün 08:00 - 00:30",
            lat = 38.4628,
            lng = 27.2163,
            imageUri = "preset://cafe_roastery",
            creatorId = gokhanId,
            createdAt = now - 86_400_000L * 8
        )

        val p3 = insertPlace(
            db = db,
            title = "Ege Bilgisayar Müh. İnovasyon & Çalışma Alanı",
            category = PlaceCategory.CALISMA_ALANI,
            description = "Proje gruplarının bir araya gelip kod geliştirdiği, beyaz tahta ve çoklu priz donanımlı bölüm ortak çalışma ve seminer alanı.",
            address = "Ege Üniversitesi Mühendislik Fakültesi Bilgisayar Müh. Binası, Bornova/İzmir",
            workingHours = "Pazartesi - Cuma 08:30 - 19:00",
            lat = 38.4578,
            lng = 27.2314,
            imageUri = "preset://study_ceng",
            creatorId = erenId,
            createdAt = now - 86_400_000L * 7
        )

        val p4 = insertPlace(
            db = db,
            title = "Aşık Veysel Açıkhava Tiyatrosu Kampüs Konseri",
            category = PlaceCategory.KONSER,
            description = "5.000 kişilik amfi tiyatroda düzenlenen üniversite gençlik senfonisi ve alternatif rock grupları akşam konseri etkinliği.",
            address = "Aşık Veysel Rekreasyon Alanı, Kazımdirik Mah., Bornova/İzmir",
            workingHours = "Etkinlik Günleri 19:30 - 23:30",
            lat = 38.4547,
            lng = 27.2102,
            imageUri = "preset://concert_amphitheater",
            creatorId = gokhanId,
            createdAt = now - 86_400_000L * 6
        )

        val p5 = insertPlace(
            db = db,
            title = "Ege Kampüs Kültür Sanat & Dijital Sanat Sergisi",
            category = PlaceCategory.SERGI,
            description = "Güzel sanatlar ve mühendislik öğrencilerinin ortak hazırladığı etkileşimli dijital medya, fotoğraf ve çağdaş tasarım sergisi.",
            address = "Ege Üniversitesi Kampüs Kültür Merkezi (Mötbe), Bornova/İzmir",
            workingHours = "Salı - Pazar 10:00 - 18:30",
            lat = 38.4565,
            lng = 27.2238,
            imageUri = "preset://exhibition_motbe",
            creatorId = erenId,
            createdAt = now - 86_400_000L * 5
        )

        val p6 = insertPlace(
            db = db,
            title = "Bornova Büyükpark Kültür ve Dinlenme Alanı",
            category = PlaceCategory.KULTUR_PARK,
            description = "Asırlık çınar ağaçları, yürüyüş parkuru, Uğur Mumcu Kültür Merkezi ve açık hava etkinlikleriyle Bornova'nın merkez parkı.",
            address = "Erzene Mah. Fevzi Çakmak Cad. Büyükpark İçi, Bornova/İzmir",
            workingHours = "24 Saat Açık",
            lat = 38.4654,
            lng = 27.2198,
            imageUri = "preset://park_buyukpark",
            creatorId = misafirId,
            createdAt = now - 86_400_000L * 5
        )

        val p7 = insertPlace(
            db = db,
            title = "Dramalılar Köşkü Kent Arşivi ve Müzesi",
            category = PlaceCategory.SERGI,
            description = "Tarihi Levanten köşkünde Bornova'nın kent belleğini anlatan dönem fotoğrafları, etnografik eserler ve bahçe sergileri.",
            address = "Erzene Mah. 80. Sok. No:16, 35040 Bornova/İzmir",
            workingHours = "Hafta içi & Cumartesi 09:00 - 17:30",
            lat = 38.4641,
            lng = 27.2249,
            imageUri = "preset://exhibition_mansion",
            creatorId = misafirId,
            createdAt = now - 86_400_000L * 4
        )

        val p8 = insertPlace(
            db = db,
            title = "Süvari Caddesi Kitap & Plak Kafe",
            category = PlaceCategory.KAFE,
            description = "Sessiz arka bahçesi, plak koleksiyonu, ev yapımı tatlıları ve kitap değişim rafıyla sakin ders çalışma ve sohbet mekanı.",
            address = "Kazımdirik Mah. Süvari Cad. No:29, Bornova/İzmir",
            workingHours = "Her gün 09:30 - 23:30",
            lat = 38.4615,
            lng = 27.2144,
            imageUri = "preset://cafe_book",
            creatorId = erenId,
            createdAt = now - 86_400_000L * 3
        )

        val p9 = insertPlace(
            db = db,
            title = "Kampüs Bahar Şenliği Çim Alan Sahnesi",
            category = PlaceCategory.KONSER,
            description = "Öğrenci topluluklarının akustik performansları, kampüs müzik kulüpleri konserleri ve açık hava sinema gösterim alanı.",
            address = "Ege Üniversitesi Şölen Alanı, Kampüs İçi, Bornova/İzmir",
            workingHours = "Şenlik & Etkinlik Akşamları 18:00 - 23:00",
            lat = 38.4601,
            lng = 27.2254,
            imageUri = "preset://concert_campus",
            creatorId = gokhanId,
            createdAt = now - 86_400_000L * 2
        )

        val p10 = insertPlace(
            db = db,
            title = "Ege Botanik Bahçesi & Herbaryum Gezi Rotası",
            category = PlaceCategory.KULTUR_PARK,
            description = "Binlerce bitki türü, tropikal seralar ve yürüyüş patikalarıyla kampüs içinde doğa fotoğrafçılığı ve nefes alma durağı.",
            address = "Ege Üniversitesi Fen Fakültesi Yanı, Bornova/İzmir",
            workingHours = "Hafta içi 09:00 - 17:00",
            lat = 38.4618,
            lng = 27.2325,
            imageUri = "preset://park_botanic",
            creatorId = erenId,
            createdAt = now - 86_400_000L
        )

        // 3) Hazır Yorumlar ve Yıldız Puanları (1-5 arası)
        insertReview(db, p1, erenId, 5, "Final haftasında üst kattaki sessiz salon hayat kurtarıyor. İnternet hızı çok iyi.", now - 300_000_000L)
        insertReview(db, p1, gokhanId, 4, "Grup çalışma odalarını önceden ayırtırsanız ekip projeleri için harika oluyor.", now - 200_000_000L)
        insertReview(db, p2, erenId, 5, "V60 demlemeleri ve arka taraftaki prizli çalışma masası çok rahat.", now - 250_000_000L)
        insertReview(db, p2, misafirId, 4, "Akşam saatlerinde biraz kalabalık oluyor ama kahveleri Bornova'nın en iyilerinden.", now - 140_000_000L)
        insertReview(db, p3, gokhanId, 5, "Mobil programlama ve bitirme projelerini ekipçe burada geliştiriyoruz, ortam süper.", now - 120_000_000L)
        insertReview(db, p4, erenId, 5, "Akustiği ve akşam atmosferi muazzam, metroyla ulaşım da çok kolay.", now - 180_000_000L)
        insertReview(db, p5, misafirId, 5, "Öğrenci işlerinden oluşan interaktif dijital sergi kesinlikle görülmeli.", now - 90_000_000L)
        insertReview(db, p6, gokhanId, 4, "Ders çıkışı arkadaşlarla yürüyüş yapmak ve çay içmek için vazgeçilmez.", now - 85_000_000L)
        insertReview(db, p7, erenId, 5, "Bornova tarihini merak edenler için ücretsiz ve çok özenli bir müze.", now - 70_000_000L)
        insertReview(db, p8, misafirId, 5, "Arka bahçede plak dinleyerek kitap okumak çok keyifli.", now - 55_000_000L)
        insertReview(db, p9, erenId, 4, "Kampüs müzik topluluklarının canlı performansları çok enerjik geçiyor.", now - 40_000_000L)
        insertReview(db, p10, gokhanId, 5, "Kampüsün içinde böyle sakin bir botanik bahçesi olması büyük şans.", now - 20_000_000L)

        // 4) Çevrimdışı Kaydedilenler (Favoriler) Başlangıç Verisi
        insertSavedPlace(db, erenId, p1, now - 100_000_000L)
        insertSavedPlace(db, erenId, p2, now - 80_000_000L)
        insertSavedPlace(db, erenId, p4, now - 60_000_000L)
        insertSavedPlace(db, gokhanId, p2, now - 90_000_000L)
        insertSavedPlace(db, gokhanId, p3, now - 50_000_000L)
    }

    private fun insertUser(
        db: SQLiteDatabase,
        username: String,
        password: String,
        fullName: String,
        bio: String,
        createdAt: Long
    ): Long {
        val values = ContentValues().apply {
            put(UsersTable.Cols.USERNAME, username)
            put(UsersTable.Cols.PASSWORD, password)
            put(UsersTable.Cols.FULL_NAME, fullName)
            put(UsersTable.Cols.BIO, bio)
            put(UsersTable.Cols.CREATED_AT, createdAt)
        }
        return db.insert(UsersTable.NAME, null, values)
    }

    private fun insertPlace(
        db: SQLiteDatabase,
        title: String,
        category: PlaceCategory,
        description: String,
        address: String,
        workingHours: String,
        lat: Double,
        lng: Double,
        imageUri: String?,
        creatorId: Long,
        createdAt: Long
    ): Long {
        val values = ContentValues().apply {
            put(PlacesTable.Cols.TITLE, title)
            put(PlacesTable.Cols.CATEGORY, category.dbKey)
            put(PlacesTable.Cols.DESCRIPTION, description)
            put(PlacesTable.Cols.ADDRESS, address)
            put(PlacesTable.Cols.WORKING_HOURS, workingHours)
            put(PlacesTable.Cols.LATITUDE, lat)
            put(PlacesTable.Cols.LONGITUDE, lng)
            put(PlacesTable.Cols.IMAGE_URI, imageUri)
            put(PlacesTable.Cols.CREATED_BY_USER_ID, creatorId)
            put(PlacesTable.Cols.CREATED_AT, createdAt)
        }
        return db.insert(PlacesTable.NAME, null, values)
    }

    private fun insertReview(
        db: SQLiteDatabase,
        placeId: Long,
        userId: Long,
        rating: Int,
        comment: String,
        createdAt: Long
    ): Long {
        val values = ContentValues().apply {
            put(ReviewsTable.Cols.PLACE_ID, placeId)
            put(ReviewsTable.Cols.USER_ID, userId)
            put(ReviewsTable.Cols.RATING, rating)
            put(ReviewsTable.Cols.COMMENT, comment)
            put(ReviewsTable.Cols.CREATED_AT, createdAt)
        }
        return db.insert(ReviewsTable.NAME, null, values)
    }

    private fun insertSavedPlace(
        db: SQLiteDatabase,
        userId: Long,
        placeId: Long,
        savedAt: Long
    ) {
        val values = ContentValues().apply {
            put(SavedPlacesTable.Cols.USER_ID, userId)
            put(SavedPlacesTable.Cols.PLACE_ID, placeId)
            put(SavedPlacesTable.Cols.SAVED_AT, savedAt)
        }
        db.insertWithOnConflict(SavedPlacesTable.NAME, null, values, SQLiteDatabase.CONFLICT_IGNORE)
    }
}
```

### 3.9. `CityGuideRepository.kt` — Singleton SQLite CRUD, Yorum ve Çevrimdışı Favori Havuzu
Dosya yolu: `app/src/main/java/tr/edu/ege/bornovasehirrehberi/data/CityGuideRepository.kt`

```kotlin
package tr.edu.ege.bornovasehirrehberi.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import tr.edu.ege.bornovasehirrehberi.data.CityGuideDbSchema.PlacesTable
import tr.edu.ege.bornovasehirrehberi.data.CityGuideDbSchema.ReviewsTable
import tr.edu.ege.bornovasehirrehberi.data.CityGuideDbSchema.SavedPlacesTable
import tr.edu.ege.bornovasehirrehberi.data.CityGuideDbSchema.UsersTable
import tr.edu.ege.bornovasehirrehberi.model.Place
import tr.edu.ege.bornovasehirrehberi.model.PlaceCategory
import tr.edu.ege.bornovasehirrehberi.model.Review
import tr.edu.ege.bornovasehirrehberi.model.User

/**
 * Hafta 4 & Hafta 9 (Singleton Veri Havuzu - CrimeLab Kalıbı):
 * Uygulama genelinde kullanıcı kimlik doğrulama, mekan listeleme/filtreleme, yeni nokta ekleme,
 * yorum/puan bırakma ve çevrimdışı favori kaydetme işlemlerini ContentValues ve SQLite ile yönetir.
 */
class CityGuideRepository private constructor(context: Context) {

    private val dbHelper = CityGuideDatabaseHelper(context.applicationContext)
    private val database: SQLiteDatabase
        get() = dbHelper.writableDatabase

    // -------------------- KULLANICI GİRİŞ / KAYIT İŞLEMLERİ (AuthScreen) --------------------

    sealed class AuthResult {
        data class Success(val user: User) : AuthResult()
        data class Error(val message: String) : AuthResult()
    }

    /**
     * Kullanıcı adı ve şifre ile giriş doğrulaması yapar.
     */
    fun login(username: String, password: String): AuthResult {
        val cleanUser = username.trim()
        if (cleanUser.isEmpty() || password.isEmpty()) {
            return AuthResult.Error("Lütfen kullanıcı adı ve şifrenizi girin.")
        }

        val cursor = database.query(
            UsersTable.NAME,
            null,
            "${UsersTable.Cols.USERNAME} = ? COLLATE NOCASE AND ${UsersTable.Cols.PASSWORD} = ?",
            arrayOf(cleanUser, password),
            null,
            null,
            null
        )

        UserCursorWrapper(cursor).use { wrapper ->
            return if (wrapper.moveToFirst()) {
                AuthResult.Success(wrapper.getUser())
            } else {
                AuthResult.Error("Kullanıcı adı veya şifre hatalı.")
            }
        }
    }

    /**
     * Yeni kullanıcı kaydı oluşturur ve başarılıysa oluşturulan User nesnesini döndürür.
     */
    fun register(username: String, password: String, fullName: String, bio: String = ""): AuthResult {
        val cleanUser = username.trim()
        val cleanName = fullName.trim().ifEmpty { cleanUser }

        if (cleanUser.length < 3) {
            return AuthResult.Error("Kullanıcı adı en az 3 karakter olmalıdır.")
        }
        if (password.length < 4) {
            return AuthResult.Error("Şifre en az 4 karakter olmalıdır.")
        }

        // Aynı kullanıcı adı var mı kontrol et
        database.query(
            UsersTable.NAME,
            arrayOf(UsersTable.Cols.ID),
            "${UsersTable.Cols.USERNAME} = ? COLLATE NOCASE",
            arrayOf(cleanUser),
            null,
            null,
            null
        ).use { existing ->
            if (existing.moveToFirst()) {
                return AuthResult.Error("Bu kullanıcı adı zaten alınmış.")
            }
        }

        val now = System.currentTimeMillis()
        val values = ContentValues().apply {
            put(UsersTable.Cols.USERNAME, cleanUser)
            put(UsersTable.Cols.PASSWORD, password)
            put(UsersTable.Cols.FULL_NAME, cleanName)
            put(UsersTable.Cols.BIO, bio.trim().ifEmpty { "Bornova Şehir Rehberi üyesi" })
            put(UsersTable.Cols.CREATED_AT, now)
        }

        val newId = database.insert(UsersTable.NAME, null, values)
        if (newId <= 0L) {
            return AuthResult.Error("Kayıt sırasında bir veritabanı hatası oluştu.")
        }
        val created = getUserById(newId)
        return if (created != null) AuthResult.Success(created) else AuthResult.Error("Kullanıcı okunamadı.")
    }

    fun getUserById(userId: Long): User? {
        if (userId <= 0L) return null
        val cursor = database.query(
            UsersTable.NAME,
            null,
            "${UsersTable.Cols.ID} = ?",
            arrayOf(userId.toString()),
            null,
            null,
            null
        )
        UserCursorWrapper(cursor).use { wrapper ->
            return if (wrapper.moveToFirst()) wrapper.getUser() else null
        }
    }

    // -------------------- MEKAN & ETKİNLİK SORGULAMA VE CRUD İŞLEMLERİ --------------------

    /**
     * Mekanları ortalama yıldız puanı, yorum sayısı, ekleyen kullanıcı adı ve aktif kullanıcının
     * favori durumuyla birlikte tek bir verimli SQL sorgusuyla getirir.
     */
    fun getPlaces(
        currentUserId: Long,
        categoryFilter: PlaceCategory? = null,
        searchQuery: String = ""
    ): List<Place> {
        val whereClauses = mutableListOf<String>()
        val args = mutableListOf<String>()
        // İlk parametre is_saved alt sorgusundaki user_id için:
        args.add(currentUserId.toString())

        if (categoryFilter != null) {
            whereClauses.add("p.${PlacesTable.Cols.CATEGORY} = ?")
            args.add(categoryFilter.dbKey)
        }

        val trimmedQuery = searchQuery.trim()
        if (trimmedQuery.isNotEmpty()) {
            whereClauses.add(
                "(p.${PlacesTable.Cols.TITLE} LIKE ? OR p.${PlacesTable.Cols.DESCRIPTION} LIKE ? OR p.${PlacesTable.Cols.ADDRESS} LIKE ?)"
            )
            val pattern = "%$trimmedQuery%"
            args.add(pattern)
            args.add(pattern)
            args.add(pattern)
        }

        val whereSql = if (whereClauses.isEmpty()) "" else "WHERE " + whereClauses.joinToString(" AND ")
        val sql = """
            ${basePlaceSelectSql()}
            $whereSql
            ORDER BY p.${PlacesTable.Cols.CREATED_AT} DESC
        """.trimIndent()

        val list = mutableListOf<Place>()
        PlaceCursorWrapper(database.rawQuery(sql, args.toTypedArray())).use { wrapper ->
            while (wrapper.moveToNext()) {
                list.add(wrapper.getPlace())
            }
        }
        return list
    }

    fun getPlaceById(placeId: Long, currentUserId: Long): Place? {
        val sql = """
            ${basePlaceSelectSql()}
            WHERE p.${PlacesTable.Cols.ID} = ?
        """.trimIndent()

        PlaceCursorWrapper(
            database.rawQuery(sql, arrayOf(currentUserId.toString(), placeId.toString()))
        ).use { wrapper ->
            return if (wrapper.moveToFirst()) wrapper.getPlace() else null
        }
    }

    /**
     * Kullanıcının çevrimdışı görüntülemek üzere favorilerine kaydettiği mekanları listeler.
     */
    fun getSavedPlaces(userId: Long): List<Place> {
        val sql = """
            ${basePlaceSelectSql()}
            INNER JOIN ${SavedPlacesTable.NAME} sp_filter
                ON sp_filter.${SavedPlacesTable.Cols.PLACE_ID} = p.${PlacesTable.Cols.ID}
                AND sp_filter.${SavedPlacesTable.Cols.USER_ID} = ?
            ORDER BY sp_filter.${SavedPlacesTable.Cols.SAVED_AT} DESC
        """.trimIndent()

        val list = mutableListOf<Place>()
        PlaceCursorWrapper(
            database.rawQuery(sql, arrayOf(userId.toString(), userId.toString()))
        ).use { wrapper ->
            while (wrapper.moveToNext()) {
                list.add(wrapper.getPlace())
            }
        }
        return list
    }

    /**
     * Kullanıcının kendi eklediği mekan ve etkinlikleri profil ekranında yönetebilmesi için getirir.
     */
    fun getPlacesCreatedByUser(userId: Long): List<Place> {
        val sql = """
            ${basePlaceSelectSql()}
            WHERE p.${PlacesTable.Cols.CREATED_BY_USER_ID} = ?
            ORDER BY p.${PlacesTable.Cols.CREATED_AT} DESC
        """.trimIndent()

        val list = mutableListOf<Place>()
        PlaceCursorWrapper(
            database.rawQuery(sql, arrayOf(userId.toString(), userId.toString()))
        ).use { wrapper ->
            while (wrapper.moveToNext()) {
                list.add(wrapper.getPlace())
            }
        }
        return list
    }

    /**
     * Yeni mekan veya etkinlik noktası ekler (AddPlaceScreen).
     */
    fun addPlace(
        title: String,
        category: PlaceCategory,
        description: String,
        address: String,
        workingHours: String,
        latitude: Double,
        longitude: Double,
        imageUri: String?,
        createdByUserId: Long
    ): Long {
        val values = ContentValues().apply {
            put(PlacesTable.Cols.TITLE, title.trim())
            put(PlacesTable.Cols.CATEGORY, category.dbKey)
            put(PlacesTable.Cols.DESCRIPTION, description.trim())
            put(PlacesTable.Cols.ADDRESS, address.trim())
            put(PlacesTable.Cols.WORKING_HOURS, workingHours.trim())
            put(PlacesTable.Cols.LATITUDE, latitude)
            put(PlacesTable.Cols.LONGITUDE, longitude)
            put(PlacesTable.Cols.IMAGE_URI, imageUri)
            put(PlacesTable.Cols.CREATED_BY_USER_ID, createdByUserId)
            put(PlacesTable.Cols.CREATED_AT, System.currentTimeMillis())
        }
        return database.insert(PlacesTable.NAME, null, values)
    }

    /**
     * Kullanıcının kendi eklediği mekanı düzenlemesini sağlar (SavedPlacesScreen yönetimi).
     */
    fun updatePlace(
        placeId: Long,
        title: String,
        category: PlaceCategory,
        description: String,
        address: String,
        workingHours: String,
        latitude: Double,
        longitude: Double,
        imageUri: String?
    ): Boolean {
        val values = ContentValues().apply {
            put(PlacesTable.Cols.TITLE, title.trim())
            put(PlacesTable.Cols.CATEGORY, category.dbKey)
            put(PlacesTable.Cols.DESCRIPTION, description.trim())
            put(PlacesTable.Cols.ADDRESS, address.trim())
            put(PlacesTable.Cols.WORKING_HOURS, workingHours.trim())
            put(PlacesTable.Cols.LATITUDE, latitude)
            put(PlacesTable.Cols.LONGITUDE, longitude)
            put(PlacesTable.Cols.IMAGE_URI, imageUri)
        }
        val updated = database.update(
            PlacesTable.NAME,
            values,
            "${PlacesTable.Cols.ID} = ?",
            arrayOf(placeId.toString())
        )
        return updated > 0
    }

    /**
     * Kullanıcının eklediği bir noktayı siler.
     */
    fun deletePlace(placeId: Long, requestingUserId: Long): Boolean {
        val deleted = database.delete(
            PlacesTable.NAME,
            "${PlacesTable.Cols.ID} = ? AND ${PlacesTable.Cols.CREATED_BY_USER_ID} = ?",
            arrayOf(placeId.toString(), requestingUserId.toString())
        )
        return deleted > 0
    }

    /**
     * Favoriye ekle / çıkar (Toggle) işlemi. Yeni durumu (true = kaydedildi, false = çıkarıldı) döndürür.
     */
    fun toggleSavedPlace(userId: Long, placeId: Long): Boolean {
        val isCurrentlySaved = database.query(
            SavedPlacesTable.NAME,
            arrayOf(SavedPlacesTable.Cols.PLACE_ID),
            "${SavedPlacesTable.Cols.USER_ID} = ? AND ${SavedPlacesTable.Cols.PLACE_ID} = ?",
            arrayOf(userId.toString(), placeId.toString()),
            null,
            null,
            null
        ).use { it.moveToFirst() }

        return if (isCurrentlySaved) {
            database.delete(
                SavedPlacesTable.NAME,
                "${SavedPlacesTable.Cols.USER_ID} = ? AND ${SavedPlacesTable.Cols.PLACE_ID} = ?",
                arrayOf(userId.toString(), placeId.toString())
            )
            false
        } else {
            val values = ContentValues().apply {
                put(SavedPlacesTable.Cols.USER_ID, userId)
                put(SavedPlacesTable.Cols.PLACE_ID, placeId)
                put(SavedPlacesTable.Cols.SAVED_AT, System.currentTimeMillis())
            }
            database.insertWithOnConflict(
                SavedPlacesTable.NAME,
                null,
                values,
                SQLiteDatabase.CONFLICT_REPLACE
            )
            true
        }
    }

    // -------------------- YORUM VE YILDIZ PUANI İŞLEMLERİ (PlaceDetailScreen) --------------------

    fun getReviewsForPlace(placeId: Long): List<Review> {
        val sql = """
            SELECT r.*,
                   u.${UsersTable.Cols.USERNAME} AS author_username,
                   u.${UsersTable.Cols.FULL_NAME} AS author_full_name
            FROM ${ReviewsTable.NAME} r
            INNER JOIN ${UsersTable.NAME} u
                ON u.${UsersTable.Cols.ID} = r.${ReviewsTable.Cols.USER_ID}
            WHERE r.${ReviewsTable.Cols.PLACE_ID} = ?
            ORDER BY r.${ReviewsTable.Cols.CREATED_AT} DESC
        """.trimIndent()

        val reviews = mutableListOf<Review>()
        ReviewCursorWrapper(database.rawQuery(sql, arrayOf(placeId.toString()))).use { wrapper ->
            while (wrapper.moveToNext()) {
                reviews.add(wrapper.getReview())
            }
        }
        return reviews
    }

    /**
     * Bir mekana 1-5 arası yıldız puanı ve yorum ekler.
     */
    fun addReview(placeId: Long, userId: Long, rating: Int, comment: String): Long {
        val clampedRating = rating.coerceIn(1, 5)
        val values = ContentValues().apply {
            put(ReviewsTable.Cols.PLACE_ID, placeId)
            put(ReviewsTable.Cols.USER_ID, userId)
            put(ReviewsTable.Cols.RATING, clampedRating)
            put(ReviewsTable.Cols.COMMENT, comment.trim())
            put(ReviewsTable.Cols.CREATED_AT, System.currentTimeMillis())
        }
        return database.insert(ReviewsTable.NAME, null, values)
    }

    fun getUserReviewCount(userId: Long): Int {
        database.rawQuery(
            "SELECT COUNT(*) FROM ${ReviewsTable.NAME} WHERE ${ReviewsTable.Cols.USER_ID} = ?",
            arrayOf(userId.toString())
        ).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
    }

    private fun basePlaceSelectSql(): String = """
        SELECT p.*,
               u.${UsersTable.Cols.FULL_NAME} AS creator_name,
               COALESCE((SELECT AVG(r.${ReviewsTable.Cols.RATING})
                         FROM ${ReviewsTable.NAME} r
                         WHERE r.${ReviewsTable.Cols.PLACE_ID} = p.${PlacesTable.Cols.ID}), 0.0) AS avg_rating,
               (SELECT COUNT(*)
                FROM ${ReviewsTable.NAME} r2
                WHERE r2.${ReviewsTable.Cols.PLACE_ID} = p.${PlacesTable.Cols.ID}) AS review_count,
               EXISTS(SELECT 1
                      FROM ${SavedPlacesTable.NAME} sp
                      WHERE sp.${SavedPlacesTable.Cols.PLACE_ID} = p.${PlacesTable.Cols.ID}
                        AND sp.${SavedPlacesTable.Cols.USER_ID} = ?) AS is_saved
        FROM ${PlacesTable.NAME} p
        LEFT JOIN ${UsersTable.NAME} u
            ON u.${UsersTable.Cols.ID} = p.${PlacesTable.Cols.CREATED_BY_USER_ID}
    """.trimIndent()

    companion object {
        @Volatile
        private var INSTANCE: CityGuideRepository? = null

        fun getInstance(context: Context): CityGuideRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: CityGuideRepository(context.applicationContext).also { INSTANCE = it }
            }
        }

        /**
         * Birim testlerinde temiz veritabanı örneği ile çalışabilmek için tekil örneği sıfırlar.
         */
        internal fun resetForTesting() {
            synchronized(this) {
                INSTANCE?.dbHelper?.close()
                INSTANCE = null
            }
        }
    }
}
```

### 3.10. `SessionManager.kt` — SharedPreferences Kullanıcı Oturum ve Konum Yöneticisi
Dosya yolu: `app/src/main/java/tr/edu/ege/bornovasehirrehberi/data/SessionManager.kt`

```kotlin
package tr.edu.ege.bornovasehirrehberi.data

import android.content.Context

/**
 * Hafta 11-14 (SharedPreferences / QueryPreferences Kalıbı):
 * Aktif kullanıcı oturumunu, son bilinen GPS koordinatını ve arka plan keşif servisi tercihini
 * cihaz hafızasında anahtar-değer (key-value) çiftleri olarak kalıcı biçimde saklar.
 */
class SessionManager(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /** Giriş yapmış aktif kullanıcının veritabanı birincil anahtarı (yoksa -1L) */
    var loggedInUserId: Long
        get() = prefs.getLong(KEY_USER_ID, -1L)
        private set(value) = prefs.edit().putLong(KEY_USER_ID, value).apply()

    /** Giriş yapmış aktif kullanıcının kullanıcı adı */
    var loggedInUsername: String
        get() = prefs.getString(KEY_USERNAME, "") ?: ""
        private set(value) = prefs.edit().putString(KEY_USERNAME, value).apply()

    /** Hafta 12 Ön Plan Keşif Servisi (NearbyDiscoveryService) anahtarının açık/kapalı durumu */
    var isDiscoveryServiceEnabled: Boolean
        get() = prefs.getBoolean(KEY_DISCOVERY_SERVICE, false)
        set(value) = prefs.edit().putBoolean(KEY_DISCOVERY_SERVICE, value).apply()

    /** Geçerli bir kullanıcı oturumu olup olmadığını döndürür */
    val isLoggedIn: Boolean
        get() = loggedInUserId > 0L

    /** Başarılı giriş veya kayıt sonrasında kullanıcı oturumunu cihaz hafızasına yazar. */
    fun saveLoginSession(userId: Long, username: String) {
        prefs.edit()
            .putLong(KEY_USER_ID, userId)
            .putString(KEY_USERNAME, username)
            .apply()
    }

    /** Kullanıcı çıkış yaptığında oturum bilgilerini temizler. */
    fun clearSession() {
        prefs.edit()
            .remove(KEY_USER_ID)
            .remove(KEY_USERNAME)
            .putBoolean(KEY_DISCOVERY_SERVICE, false)
            .apply()
    }

    /** Alınan son geçerli GPS koordinatını çevrimdışı kullanım için kaydeder. */
    fun saveLastLocation(lat: Double, lng: Double) {
        prefs.edit()
            .putString(KEY_LAST_LAT, lat.toString())
            .putString(KEY_LAST_LNG, lng.toString())
            .apply()
    }

    /** Kayıtlı son konumu döndürür; daha önce konum kaydedilmemişse Ege Kampüs merkezini verir. */
    fun getLastLocation(): Pair<Double, Double> {
        val lat = prefs.getString(KEY_LAST_LAT, null)?.toDoubleOrNull()
            ?: BornovaSeedData.DEFAULT_EGE_CAMPUS_LAT
        val lng = prefs.getString(KEY_LAST_LNG, null)?.toDoubleOrNull()
            ?: BornovaSeedData.DEFAULT_EGE_CAMPUS_LNG
        return lat to lng
    }

    companion object {
        private const val PREFS_NAME = "bornova_rehber_prefs"
        private const val KEY_USER_ID = "logged_in_user_id"
        private const val KEY_USERNAME = "logged_in_username"
        private const val KEY_DISCOVERY_SERVICE = "discovery_service_enabled"
        private const val KEY_LAST_LAT = "last_lat"
        private const val KEY_LAST_LNG = "last_lng"
    }
}
```

### 3.11. `LocationHelper.kt` — Hibrit GPS Konum Servisi (FusedLocation + LocationManager)
Dosya yolu: `app/src/main/java/tr/edu/ege/bornovasehirrehberi/util/LocationHelper.kt`

```kotlin
package tr.edu.ege.bornovasehirrehberi.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import tr.edu.ege.bornovasehirrehberi.data.BornovaSeedData

/**
 * Hocanın Paylaştığı Yardımcı Kaynaklar (Android Developers Location & Vogella Location API):
 * Hem Google Play Services FusedLocationProviderClient hem de klasik Android LocationManager
 * (GPS_PROVIDER ve NETWORK_PROVIDER) API'lerini hibrit olarak kullanır.
 * Böylece Play Services bulunmayan emülatörlerde dahi konum sorunsuz alınır.
 */
class LocationHelper(private val context: Context) {

    private val appContext = context.applicationContext
    private val fusedClient = LocationServices.getFusedLocationProviderClient(appContext)
    private val locationManager =
        appContext.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    fun isGpsOrNetworkEnabled(): Boolean {
        return try {
            locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Güncel konumu ister; alınamazsa veya izin yoksa güvenli biçimde Ege Üniversitesi Kampüsü
     * varsayılan koordinatına (38.4589, 27.2280) geri döner.
     */
    @SuppressLint("MissingPermission")
    fun fetchCurrentLocation(onResult: (lat: Double, lng: Double, isRealGps: Boolean) -> Unit) {
        if (!hasLocationPermission()) {
            onResult(
                BornovaSeedData.DEFAULT_EGE_CAMPUS_LAT,
                BornovaSeedData.DEFAULT_EGE_CAMPUS_LNG,
                false
            )
            return
        }

        var delivered = false
        fun deliverOnce(lat: Double, lng: Double, isReal: Boolean) {
            if (!delivered) {
                delivered = true
                onResult(lat, lng, isReal)
            }
        }

        // 1. Önce FusedLocationProviderClient ile yüksek doğruluklu güncel konum dene
        try {
            val tokenSource = CancellationTokenSource()
            fusedClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, tokenSource.token)
                .addOnSuccessListener { loc: Location? ->
                    if (loc != null) {
                        deliverOnce(loc.latitude, loc.longitude, true)
                    } else {
                        tryLocationManagerFallback(::deliverOnce)
                    }
                }
                .addOnFailureListener {
                    tryLocationManagerFallback(::deliverOnce)
                }
        } catch (_: Throwable) {
            tryLocationManagerFallback(::deliverOnce)
        }
    }

    /**
     * Vogella Android Location API rehberindeki klasik LocationManager yedek mekanizması.
     */
    @SuppressLint("MissingPermission")
    private fun tryLocationManagerFallback(
        deliver: (lat: Double, lng: Double, isReal: Boolean) -> Unit
    ) {
        try {
            val gpsLast = if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            } else null

            val netLast = if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            } else null

            val bestLast = when {
                gpsLast != null && netLast != null ->
                    if (gpsLast.time >= netLast.time) gpsLast else netLast
                gpsLast != null -> gpsLast
                else -> netLast
            }

            if (bestLast != null) {
                deliver(bestLast.latitude, bestLast.longitude, true)
                return
            }

            val activeProvider = when {
                locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ->
                    LocationManager.GPS_PROVIDER
                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) ->
                    LocationManager.NETWORK_PROVIDER
                else -> null
            }

            if (activeProvider != null) {
                val singleUpdateListener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        locationManager.removeUpdates(this)
                        deliver(location.latitude, location.longitude, true)
                    }

                    @Deprecated("Deprecated in API")
                    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                    override fun onProviderEnabled(provider: String) {}
                    override fun onProviderDisabled(provider: String) {}
                }
                locationManager.requestLocationUpdates(
                    activeProvider,
                    0L,
                    0f,
                    singleUpdateListener,
                    Looper.getMainLooper()
                )
                // Emülatörde GPS sinyali hiç gönderilmezse kullanıcıyı bekletmemek için 2.5 sn sonra varsayılan konum:
                android.os.Handler(Looper.getMainLooper()).postDelayed({
                    try {
                        locationManager.removeUpdates(singleUpdateListener)
                    } catch (_: Exception) {
                    }
                    deliver(
                        BornovaSeedData.DEFAULT_EGE_CAMPUS_LAT,
                        BornovaSeedData.DEFAULT_EGE_CAMPUS_LNG,
                        false
                    )
                }, 2500L)
            } else {
                deliver(
                    BornovaSeedData.DEFAULT_EGE_CAMPUS_LAT,
                    BornovaSeedData.DEFAULT_EGE_CAMPUS_LNG,
                    false
                )
            }
        } catch (_: Exception) {
            deliver(
                BornovaSeedData.DEFAULT_EGE_CAMPUS_LAT,
                BornovaSeedData.DEFAULT_EGE_CAMPUS_LNG,
                false
            )
        }
    }

    companion object {
        /**
         * Android Studio emülatörleri varsayılan olarak California (37.42, -122.08) koordinatında açılır.
         * Kullanıcı İzmir dışında çok uzak bir emülatör koordinatındaysa haritanın Bornova pinlerini
         * ilk bakışta gösterebilmesi için İzmir çevresinde olup olmadığını kontrol eder.
         */
        fun isWithinIzmirRegion(lat: Double, lng: Double): Boolean {
            return lat in 37.8..39.4 && lng in 26.2..28.5
        }
    }
}
```

### 3.12. `IntentHelper.kt` — Örtülü Intent Yardımcıları (Google Maps Yol Tarifi ve Paylaşım)
Dosya yolu: `app/src/main/java/tr/edu/ege/bornovasehirrehberi/util/IntentHelper.kt`

```kotlin
package tr.edu.ege.bornovasehirrehberi.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import tr.edu.ege.bornovasehirrehberi.model.Place
import java.util.Locale

/**
 * Hafta 3 & Hafta 10 (Örtülü Intent / Implicit Intents):
 * Proje şartnamesindeki iki temel harici uygulama etkileşimini yerine getirir:
 * 1) "Yol Tarifi Al" butonu ile Google Maps uygulamasını tetikleme.
 * 2) Örtülü Intent (ACTION_SEND) ile mekan/etkinlik bilgilerini harici uygulamalarla paylaşma.
 */
object IntentHelper {

    /**
     * Önce Google Maps navigasyon URI'sini dener; cihazda Google Maps yüklü değilse
     * standart geo: URI'sine, o da yoksa tarayıcı üzerinden Google Maps yol tarifine düşer.
     */
    fun openGoogleMapsDirections(context: Context, place: Place) {
        val lat = place.latitude
        val lng = place.longitude
        val encodedTitle = Uri.encode(place.title)

        // 1. Doğrudan Google Maps yol tarifi örtülü intent'i
        val gmmIntentUri = Uri.parse("google.navigation:q=$lat,$lng")
        val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri).apply {
            setPackage("com.google.android.apps.maps")
        }

        try {
            context.startActivity(mapIntent)
            return
        } catch (_: ActivityNotFoundException) {
            // Cihazda veya emülatörde Google Maps paketi kurulu değilse genel harita intent'i dene
        }

        // 2. Herhangi bir harita uygulaması için geo: örtülü intent'i
        val geoUri = Uri.parse("geo:$lat,$lng?q=$lat,$lng($encodedTitle)")
        val genericMapIntent = Intent(Intent.ACTION_VIEW, geoUri)
        try {
            context.startActivity(genericMapIntent)
            return
        } catch (_: ActivityNotFoundException) {
            // 3. Web tarayıcı üzerinden Google Maps yol tarifi bağlantısı
        }

        val webUri = Uri.parse(
            "https://www.google.com/maps/dir/?api=1&destination=$lat,$lng"
        )
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
        } catch (_: Exception) {
            Toast.makeText(context, "Harita uygulaması bulunamadı.", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Hafta 10 (CriminalIntent & Örtülü Intent ile Veri Paylaşımı):
     * Seçilen mekanın detaylarını ve harita bağlantısını WhatsApp, Mesajlar, E-posta vb.
     * harici uygulamalarla paylaşır.
     */
    fun sharePlaceExternally(context: Context, place: Place) {
        val ratingText = if (place.reviewCount > 0) {
            String.format(Locale.US, "%.1f/5 (%d yorum)", place.averageRating, place.reviewCount)
        } else {
            "Henüz puanlanmadı"
        }
        val mapsUrl = "https://maps.google.com/?q=${place.latitude},${place.longitude}"

        val shareBody = buildString {
            appendLine("📍 ${place.title} (${place.category.displayName})")
            appendLine("⭐ Puan: $ratingText")
            appendLine("🕒 Saatler: ${place.workingHours}")
            appendLine("📫 Adres: ${place.address}")
            appendLine()
            appendLine(place.description)
            appendLine()
            append("🗺️ Konum: $mapsUrl")
        }

        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Bornova Şehir Rehberi: ${place.title}")
            putExtra(Intent.EXTRA_TEXT, shareBody)
        }

        val chooser = Intent.createChooser(sendIntent, "Mekanı Harici Uygulama ile Paylaş")
        context.startActivity(chooser)
    }
}
```

### 3.13. `PlaceImageLoader.kt` — Bellek Dostu Galeri Fotoğrafı Ölçekleyici (inSampleSize)
Dosya yolu: `app/src/main/java/tr/edu/ege/bornovasehirrehberi/util/PlaceImageLoader.kt`

```kotlin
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
```

### 3.14. `NearbyDiscoveryService.kt` — Yakın Mekan Keşif Ön Plan Servisi (ForegroundService - Hafta 12)
Dosya yolu: `app/src/main/java/tr/edu/ege/bornovasehirrehberi/service/NearbyDiscoveryService.kt`

```kotlin
package tr.edu.ege.bornovasehirrehberi.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import tr.edu.ege.bornovasehirrehberi.R
import tr.edu.ege.bornovasehirrehberi.data.CityGuideRepository
import tr.edu.ege.bornovasehirrehberi.data.SessionManager
import tr.edu.ege.bornovasehirrehberi.ui.MainActivity

/**
 * Hafta 12 (Services - ForegroundService Uygulaması):
 * Hocanın ForegorundApp örneğindeki yapıya uygun olarak geliştirilmiş Ön Plan Keşif Servisi.
 * Açıldığında kullanıcının Bornova'daki son bilinen konumuna 1.5 km mesafedeki mekan ve etkinliklerin
 * sayısını hesaplar ve durum çubuğunda kalıcı bir bildirim olarak sunar.
 */
class NearbyDiscoveryService : Service() {

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        createNotificationChannel()

        val session = SessionManager(this)
        val (userLat, userLng) = session.getLastLocation()
        val places = CityGuideRepository.getInstance(this).getPlaces(session.loggedInUserId)
        val nearbyPlaces = places.filter { it.distanceMetersFrom(userLat, userLng) <= 1500f }
        val topPlaceTitle = nearbyPlaces.maxByOrNull { it.averageRating }?.title
            ?: "Ege Üniversitesi Merkez Kütüphanesi"

        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            this.flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val contentText =
            "1.5 km çevrenizde ${nearbyPlaces.size} nokta aktif • Önerilen: $topPlaceTitle"

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Bornova Keşif Radarı Aktif")
            .setContentText(contentText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(contentText))
            .setSmallIcon(R.drawable.ic_my_location)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        } catch (_: Exception) {
            stopSelf()
        }

        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Bornova Yakın Mekan Keşif Servisi",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Yakındaki Bornova mekan ve etkinliklerinin özetini gösterir"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_ID = "bornova_discovery_foreground_channel"
        const val NOTIFICATION_ID = 49501

        fun start(context: Context) {
            val intent = Intent(context, NearbyDiscoveryService::class.java)
            ContextCompatStart.startForegroundSafe(context, intent)
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, NearbyDiscoveryService::class.java))
        }
    }
}

private object ContextCompatStart {
    fun startForegroundSafe(context: Context, intent: Intent) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        } catch (_: Exception) {
        }
    }
}
```

### 3.15. `EventReminderReceiver.kt` — AlarmManager Zamanlayıcı ve Bildirim Yayın Alıcısı (Hafta 13-14)
Dosya yolu: `app/src/main/java/tr/edu/ege/bornovasehirrehberi/service/EventReminderReceiver.kt`

```kotlin
package tr.edu.ege.bornovasehirrehberi.service

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import tr.edu.ege.bornovasehirrehberi.R
import tr.edu.ege.bornovasehirrehberi.ui.PlaceDetailActivity

/**
 * Hafta 13 & Hafta 14 (AlarmManager + BroadcastReceiver + Notification):
 * Hocanın NotificationApp / ReminderBroadcast örneğine uygun olarak kullanıcının seçtiği
 * bir etkinlik veya mekan ziyareti için zamanlanmış bildirim hatırlatıcısı üretir.
 */
class EventReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_EVENT_REMINDER) return

        val placeId = intent.getLongExtra(EXTRA_PLACE_ID, -1L)
        val placeTitle = intent.getStringExtra(EXTRA_PLACE_TITLE) ?: "Bornova Etkinliği"
        val placeCategory = intent.getStringExtra(EXTRA_PLACE_CATEGORY) ?: "Etkinlik"
        val placeAddress = intent.getStringExtra(EXTRA_PLACE_ADDRESS) ?: "Bornova / İzmir"

        createReminderChannel(context)

        // Bildirime tıklandığında doğrudan ilgili mekanın detay ekranını aç
        val detailIntent = PlaceDetailActivity.newIntent(context, placeId).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            placeId.toInt(),
            detailIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val message = "$placeCategory ziyareti zamanı geldi!\nKonum: $placeAddress"

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_alarm)
            .setContentTitle("Hatırlatıcı: $placeTitle")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(contentPendingIntent)
            .setAutoCancel(true)
            .build()

        // Android 13+ POST_NOTIFICATIONS izin kontrolü
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            NotificationManagerCompat.from(context)
                .notify(49600 + placeId.toInt(), notification)
        }
    }

    private fun createReminderChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Etkinlik ve Mekan Hatırlatıcıları",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Zamanlanmış mekan ve etkinlik ziyaret bildirimleri"
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val ACTION_EVENT_REMINDER = "tr.edu.ege.bornovasehirrehberi.ACTION_EVENT_REMINDER"
        const val CHANNEL_ID = "bornova_event_reminder_channel"
        const val EXTRA_PLACE_ID = "extra_place_id"
        const val EXTRA_PLACE_TITLE = "extra_place_title"
        const val EXTRA_PLACE_CATEGORY = "extra_place_category"
        const val EXTRA_PLACE_ADDRESS = "extra_place_address"
    }
}

/**
 * AlarmManager üzerinden hatırlatıcı planlayan yardımcı nesne (Hafta 13).
 */
object EventReminderScheduler {

    fun scheduleReminder(
        context: Context,
        placeId: Long,
        placeTitle: String,
        placeCategory: String,
        placeAddress: String,
        delayMillis: Long
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val triggerAtMillis = System.currentTimeMillis() + delayMillis

        val broadcastIntent = Intent(context, EventReminderReceiver::class.java).apply {
            action = EventReminderReceiver.ACTION_EVENT_REMINDER
            putExtra(EventReminderReceiver.EXTRA_PLACE_ID, placeId)
            putExtra(EventReminderReceiver.EXTRA_PLACE_TITLE, placeTitle)
            putExtra(EventReminderReceiver.EXTRA_PLACE_CATEGORY, placeCategory)
            putExtra(EventReminderReceiver.EXTRA_PLACE_ADDRESS, placeAddress)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            placeId.toInt(),
            broadcastIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Özel exact-alarm izni gerektirmeyen, Doze modunda da çalışan güvenli AlarmManager çağrısı:
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        } else {
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }
}
```

### 3.16. `LocationProviderStateReceiver.kt` — Dinamik GPS Durum Yayın Alıcısı (BroadcastReceiver - Hafta 14)
Dosya yolu: `app/src/main/java/tr/edu/ege/bornovasehirrehberi/service/LocationProviderStateReceiver.kt`

```kotlin
package tr.edu.ege.bornovasehirrehberi.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.location.LocationManager

/**
 * Hafta 14 (Dinamik BroadcastReceiver):
 * Kullanıcı cihazın GPS / Konum servisini açıp kapattığında sistem tarafından yayınlanan
 * LocationManager.PROVIDERS_CHANGED_ACTION yayınını yakalayarak harita ekranını bilgilendirir.
 */
class LocationProviderStateReceiver(
    private val onProviderChanged: (isLocationEnabled: Boolean) -> Unit
) : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == LocationManager.PROVIDERS_CHANGED_ACTION) {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val enabled = try {
                lm.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                    lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
            } catch (_: Exception) {
                false
            }
            onProviderChanged(enabled)
        }
    }
}
```

### 3.17. `ExploreViewModel.kt` — Ekran Döndürmeye Dayanıklı Paylaşımlı ViewModel
Dosya yolu: `app/src/main/java/tr/edu/ege/bornovasehirrehberi/ui/viewmodel/ExploreViewModel.kt`

```kotlin
package tr.edu.ege.bornovasehirrehberi.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import tr.edu.ege.bornovasehirrehberi.data.BornovaSeedData
import tr.edu.ege.bornovasehirrehberi.model.PlaceCategory

/**
 * Hafta 2-6 (Yaşam Döngüsü ve Ekran Döndürme / Configuration Change Dayanıklılığı):
 * Cihaz yatay veya dikey çevrildiğinde Activity ve Fragment'lar yeniden oluşturulsa bile
 * haritanın merkez koordinatını, zoom seviyesini, seçili pini, arama metnini, kategori filtresini
 * ve liste sıralama tercihini bellekte koruyan paylaşımlı ViewModel sınıfı.
 */
class ExploreViewModel : ViewModel() {

    /** Yakındakiler ekranındaki RecyclerView sıralama modları */
    enum class SortMode {
        DISTANCE, // Kullanıcının GPS konumuna en yakından uzağa
        RATING,   // Ortalama yıldız puanı en yüksekten düşüğe
        NEWEST    // Rehbere en son eklenenden eskiye
    }

    // Seçili kategori çipi filtresi (null = Tümü)
    private val _selectedCategory = MutableLiveData<PlaceCategory?>(null)
    val selectedCategory: LiveData<PlaceCategory?> = _selectedCategory

    // Üst arama çubuğuna girilen arama metni
    private val _searchQuery = MutableLiveData("")
    val searchQuery: LiveData<String> = _searchQuery

    // Haritada tıklanan pinin mekan ID'si (-1L = hiçbir pin seçili değil, özet kart gizli)
    private val _selectedPlaceId = MutableLiveData<Long>(-1L)
    val selectedPlaceId: LiveData<Long> = _selectedPlaceId

    // Liste ekranı aktif sıralama kriteri
    private val _sortMode = MutableLiveData(SortMode.DISTANCE)
    val sortMode: LiveData<SortMode> = _sortMode

    // Kullanıcının güncel veya son bilinen GPS koordinatı
    private val _userLocation = MutableLiveData(
        BornovaSeedData.DEFAULT_EGE_CAMPUS_LAT to BornovaSeedData.DEFAULT_EGE_CAMPUS_LNG
    )
    val userLocation: LiveData<Pair<Double, Double>> = _userLocation

    // Harita kamera durumu: Ekran döndürüldüğünde harita aynı koordinat ve zoom seviyesinde kalır
    var mapCenterLat: Double = BornovaSeedData.DEFAULT_EGE_CAMPUS_LAT
    var mapCenterLng: Double = BornovaSeedData.DEFAULT_EGE_CAMPUS_LNG
    var mapZoomLevel: Double = 15.3
    var hasInitializedCamera: Boolean = false

    // Mekan eklendiğinde, düzenlendiğinde, silindiğinde veya favori değiştiğinde ekranları uyaran tetikleyici
    private val _refreshTrigger = MutableLiveData(0)
    val refreshTrigger: LiveData<Int> = _refreshTrigger

    /** Kategori çipi değiştiğinde filtreyi günceller. */
    fun setCategoryFilter(category: PlaceCategory?) {
        if (_selectedCategory.value != category) {
            _selectedCategory.value = category
        }
    }

    /** Arama kutusundaki metin değiştikçe filtreyi günceller. */
    fun setSearchQuery(query: String) {
        if (_searchQuery.value != query) {
            _searchQuery.value = query
        }
    }

    /** Haritada bir pine tıklandığında ilgili mekanı seçer; boşluğa tıklanınca -1L ile seçimi temizler. */
    fun selectPlace(placeId: Long) {
        _selectedPlaceId.value = placeId
    }

    /** Yakındakiler listesinin sıralama modunu günceller. */
    fun setSortMode(mode: SortMode) {
        if (_sortMode.value != mode) {
            _sortMode.value = mode
        }
    }

    /** GPS'ten yeni konum alındığında tüm ekranlardaki mesafe hesaplarını tetikler. */
    fun updateUserLocation(lat: Double, lng: Double) {
        _userLocation.value = lat to lng
    }

    /** SQLite veritabanında değişiklik yapıldığında aktif Fragment'ların veriyi yeniden okumasını sağlar. */
    fun notifyDataChanged() {
        _refreshTrigger.value = (_refreshTrigger.value ?: 0) + 1
    }
}
```

### 3.18. `AuthActivity.kt` — 1. Ekran: Giriş ve Kayıt Ekranı
Dosya yolu: `app/src/main/java/tr/edu/ege/bornovasehirrehberi/ui/AuthActivity.kt`

```kotlin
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
```

### 3.19. `MainActivity.kt` — Ana Kabuk Activity ve Fragment Yöneticisi
Dosya yolu: `app/src/main/java/tr/edu/ege/bornovasehirrehberi/ui/MainActivity.kt`

```kotlin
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
```

### 3.20. `ExploreMapFragment.kt` — 2. Ekran: Keşfet Harita Görünümü
Dosya yolu: `app/src/main/java/tr/edu/ege/bornovasehirrehberi/ui/ExploreMapFragment.kt`

```kotlin
package tr.edu.ege.bornovasehirrehberi.ui

import android.Manifest
import android.content.IntentFilter
import android.location.LocationManager
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.google.android.material.snackbar.Snackbar
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import tr.edu.ege.bornovasehirrehberi.R
import tr.edu.ege.bornovasehirrehberi.data.BornovaSeedData
import tr.edu.ege.bornovasehirrehberi.data.CityGuideRepository
import tr.edu.ege.bornovasehirrehberi.data.SessionManager
import tr.edu.ege.bornovasehirrehberi.databinding.FragmentExploreMapBinding
import tr.edu.ege.bornovasehirrehberi.model.Place
import tr.edu.ege.bornovasehirrehberi.model.PlaceCategory
import tr.edu.ege.bornovasehirrehberi.service.LocationProviderStateReceiver
import tr.edu.ege.bornovasehirrehberi.ui.viewmodel.ExploreViewModel
import tr.edu.ege.bornovasehirrehberi.util.IntentHelper
import tr.edu.ege.bornovasehirrehberi.util.LocationHelper
import java.util.Locale

/**
 * 2. Ekran - Keşfet Harita Görünümü (ExploreMapScreen):
 * - Kullanıcının GPS konumunu alır ve çevredeki Bornova/Kampüs mekanlarını kategorilerine göre
 *   (Kafe, Çalışma Alanı, Konser, Sergi & Müze, Park & Yaşam) FARKLI PİN İKONLARIYLA haritada gösterir.
 * - Üstte arama çubuğu ve kategori çipleri; bir pine tıklanınca açılan özet bilgi kartı bulunur.
 * - Haritada pin olmayan boş bir yere tıklanınca (sürükleme hariç tek dokunuş) özet kart gizlenir.
 * - Dikey modda özet kart altta, yatay modda (layout-land) sağ tarafta kare kart olarak gösterilir.
 */
class ExploreMapFragment : Fragment() {

    private var _binding: FragmentExploreMapBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ExploreViewModel by activityViewModels()
    private lateinit var repository: CityGuideRepository
    private lateinit var sessionManager: SessionManager
    private lateinit var locationHelper: LocationHelper
    private var gpsStateReceiver: LocationProviderStateReceiver? = null

    private var currentPlaces: List<Place> = emptyList()
    private var selectedPlace: Place? = null

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            refreshUserGpsLocation(centerMapOnGps = false)
        } else if (isAdded && _binding != null) {
            Snackbar.make(
                binding.root,
                "Konum izni verilmedi; Ege Üniversitesi Kampüsü merkez alındı.",
                Snackbar.LENGTH_SHORT
            ).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentExploreMapBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = CityGuideRepository.getInstance(requireContext())
        sessionManager = SessionManager(requireContext())
        locationHelper = LocationHelper(requireContext())

        setupMapView()
        setupSearchAndCategoryFilters()
        setupButtonsAndSummaryCard()
        observeViewModel()

        if (locationHelper.hasLocationPermission()) {
            if (!viewModel.hasInitializedCamera) {
                refreshUserGpsLocation(centerMapOnGps = false)
            }
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun setupMapView() {
        binding.mapView.apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            setBuiltInZoomControls(false)
            controller.setZoom(viewModel.mapZoomLevel)
            controller.setCenter(GeoPoint(viewModel.mapCenterLat, viewModel.mapCenterLng))
        }
        viewModel.hasInitializedCamera = true
    }

    private fun setupSearchAndCategoryFilters() {
        val existingQuery = viewModel.searchQuery.value.orEmpty()
        if (binding.etSearchMap.text?.toString() != existingQuery) {
            binding.etSearchMap.setText(existingQuery)
        }

        when (viewModel.selectedCategory.value) {
            PlaceCategory.KAFE -> binding.chipCatCafe.isChecked = true
            PlaceCategory.CALISMA_ALANI -> binding.chipCatStudy.isChecked = true
            PlaceCategory.KONSER -> binding.chipCatConcert.isChecked = true
            PlaceCategory.SERGI -> binding.chipCatExhibition.isChecked = true
            PlaceCategory.KULTUR_PARK -> binding.chipCatPark.isChecked = true
            null -> binding.chipCatAll.isChecked = true
        }

        binding.etSearchMap.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.setSearchQuery(s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.chipGroupCategories.setOnCheckedStateChangeListener { _, checkedIds ->
            val category = when (checkedIds.firstOrNull()) {
                R.id.chipCatCafe -> PlaceCategory.KAFE
                R.id.chipCatStudy -> PlaceCategory.CALISMA_ALANI
                R.id.chipCatConcert -> PlaceCategory.KONSER
                R.id.chipCatExhibition -> PlaceCategory.SERGI
                R.id.chipCatPark -> PlaceCategory.KULTUR_PARK
                else -> null
            }
            viewModel.setCategoryFilter(category)
        }
    }

    private fun setupButtonsAndSummaryCard() {
        // Kullanıcının anlık GPS konumuna gitme
        binding.fabMyLocation.setOnClickListener {
            if (!locationHelper.hasLocationPermission()) {
                locationPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            } else {
                refreshUserGpsLocation(centerMapOnGps = true)
            }
        }

        // Mavi kutucuk içinde beyaz + butonu: Yeni Mekan / Etkinlik Ekleme ekranını açar
        binding.fabAddPlace.setOnClickListener {
            startActivity(AddPlaceActivity.newAddIntent(requireContext()))
        }

        // Özet karta tıklandığında Mekan Detay Ekranını (PlaceDetailScreen) aç
        val openDetailListener = View.OnClickListener {
            val place = selectedPlace ?: return@OnClickListener
            startActivity(PlaceDetailActivity.newIntent(requireContext(), place.id))
        }
        binding.cardSelectedPlaceSummary.setOnClickListener(openDetailListener)
        binding.btnSummaryOpenDetail.setOnClickListener(openDetailListener)

        // Özet karttan doğrudan Google Maps yol tarifi tetikleme
        binding.btnSummaryDirections.setOnClickListener {
            val place = selectedPlace ?: return@setOnClickListener
            IntentHelper.openGoogleMapsDirections(requireContext(), place)
        }
    }

    private fun observeViewModel() {
        viewModel.selectedCategory.observe(viewLifecycleOwner) { reloadPlacesAndPins() }
        viewModel.searchQuery.observe(viewLifecycleOwner) { reloadPlacesAndPins() }
        viewModel.userLocation.observe(viewLifecycleOwner) { reloadPlacesAndPins() }
        viewModel.refreshTrigger.observe(viewLifecycleOwner) { reloadPlacesAndPins() }
        viewModel.selectedPlaceId.observe(viewLifecycleOwner) { selectedId ->
            val match = if (selectedId != null && selectedId > 0L) {
                currentPlaces.firstOrNull { it.id == selectedId }
            } else {
                null
            }
            updateSummaryCard(match)
        }
    }

    private fun refreshUserGpsLocation(centerMapOnGps: Boolean) {
        locationHelper.fetchCurrentLocation { lat, lng, isRealGps ->
            if (!isAdded || _binding == null) return@fetchCurrentLocation

            if (isRealGps && LocationHelper.isWithinIzmirRegion(lat, lng)) {
                sessionManager.saveLastLocation(lat, lng)
                viewModel.updateUserLocation(lat, lng)
                if (centerMapOnGps) {
                    binding.mapView.controller.animateTo(GeoPoint(lat, lng), 16.0, 650L)
                }
            } else if (isRealGps && centerMapOnGps) {
                viewModel.updateUserLocation(lat, lng)
                binding.mapView.controller.animateTo(GeoPoint(lat, lng), 15.0, 650L)
                Snackbar.make(
                    binding.root,
                    "GPS konumunuz İzmir dışında (${String.format(Locale.US, "%.2f, %.2f", lat, lng)}).",
                    Snackbar.LENGTH_LONG
                ).setAction("Bornova'ya Dön") {
                    sessionManager.saveLastLocation(
                        BornovaSeedData.DEFAULT_EGE_CAMPUS_LAT,
                        BornovaSeedData.DEFAULT_EGE_CAMPUS_LNG
                    )
                    viewModel.updateUserLocation(
                        BornovaSeedData.DEFAULT_EGE_CAMPUS_LAT,
                        BornovaSeedData.DEFAULT_EGE_CAMPUS_LNG
                    )
                    binding.mapView.controller.animateTo(
                        GeoPoint(
                            BornovaSeedData.DEFAULT_EGE_CAMPUS_LAT,
                            BornovaSeedData.DEFAULT_EGE_CAMPUS_LNG
                        ),
                        15.5,
                        650L
                    )
                }.show()
            } else if (centerMapOnGps) {
                binding.mapView.controller.animateTo(
                    GeoPoint(
                        BornovaSeedData.DEFAULT_EGE_CAMPUS_LAT,
                        BornovaSeedData.DEFAULT_EGE_CAMPUS_LNG
                    ),
                    15.5,
                    650L
                )
            }
        }
    }

    private fun reloadPlacesAndPins() {
        if (!isAdded || _binding == null) return

        currentPlaces = repository.getPlaces(
            currentUserId = sessionManager.loggedInUserId,
            categoryFilter = viewModel.selectedCategory.value,
            searchQuery = viewModel.searchQuery.value.orEmpty()
        )
        binding.tvResultCountBadge.text = "${currentPlaces.size} nokta"

        binding.mapView.overlays.clear()

        // 0. Haritada pin olmayan boş bir alana tıklanınca (sürükleme hariç tek dokunuş) özet kartı gizle
        val emptyMapTapOverlay = MapEventsOverlay(object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean {
                if ((viewModel.selectedPlaceId.value ?: -1L) > 0L) {
                    viewModel.selectPlace(-1L)
                }
                return true
            }

            override fun longPressHelper(p: GeoPoint?): Boolean = false
        })
        binding.mapView.overlays.add(emptyMapTapOverlay)

        // 1. Kullanıcının Mevcut Konum İşaretçisi
        val (userLat, userLng) = viewModel.userLocation.value
            ?: (BornovaSeedData.DEFAULT_EGE_CAMPUS_LAT to BornovaSeedData.DEFAULT_EGE_CAMPUS_LNG)
        val userMarker = Marker(binding.mapView).apply {
            position = GeoPoint(userLat, userLng)
            title = "Konumunuz"
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
            icon = ContextCompat.getDrawable(requireContext(), R.drawable.ic_my_location)
            // Kullanıcı konum ikonuna tıklanınca mekan özet kartı açılmasın
            setOnMarkerClickListener { _, mapView ->
                mapView.controller.animateTo(position)
                true
            }
        }
        binding.mapView.overlays.add(userMarker)

        // 2. Mekan ve Etkinlik Pinleri (Her Kategori Kendi Özel İkon ve Rengiyle!)
        for (place in currentPlaces) {
            val marker = Marker(binding.mapView).apply {
                position = GeoPoint(place.latitude, place.longitude)
                title = place.title
                snippet = "${place.category.displayName} • ${place.workingHours}"
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                icon = ContextCompat.getDrawable(requireContext(), place.category.pinRes)
                setOnMarkerClickListener { clickedMarker, mapView ->
                    viewModel.selectPlace(place.id)
                    mapView.controller.animateTo(clickedMarker.position)
                    true
                }
            }
            binding.mapView.overlays.add(marker)
        }

        binding.mapView.invalidate()

        // Sadece kullanıcı bir pine tıkladıysa özet kartı göster; seçili pin silinmiş veya filtre dışıysa gizle
        val activeId = viewModel.selectedPlaceId.value ?: -1L
        val targetSelection = if (activeId > 0L) {
            currentPlaces.firstOrNull { it.id == activeId }
        } else {
            null
        }
        updateSummaryCard(targetSelection)
    }

    private fun updateSummaryCard(place: Place?) {
        selectedPlace = place
        if (place == null) {
            binding.cardSelectedPlaceSummary.visibility = View.GONE
            return
        }

        binding.cardSelectedPlaceSummary.visibility = View.VISIBLE
        val (userLat, userLng) = viewModel.userLocation.value
            ?: (BornovaSeedData.DEFAULT_EGE_CAMPUS_LAT to BornovaSeedData.DEFAULT_EGE_CAMPUS_LNG)

        binding.tvSummaryCategory.text = place.category.displayName
        binding.tvSummaryDistance.text = "${place.formattedDistanceFrom(userLat, userLng)} uzaklıkta"
        binding.tvSummaryRating.text = if (place.reviewCount > 0) {
            String.format(Locale.US, "★ %.1f (%d)", place.averageRating, place.reviewCount)
        } else {
            "★ Yeni"
        }
        binding.tvSummaryTitle.text = place.title
        binding.tvSummaryDescription.text = place.description
    }

    override fun onStart() {
        super.onStart()
        val receiver = LocationProviderStateReceiver { enabled ->
            if (isAdded && _binding != null && !enabled) {
                Snackbar.make(
                    binding.root,
                    "Cihazın GPS servisi kapatıldı; çevrimdışı veriler gösteriliyor.",
                    Snackbar.LENGTH_SHORT
                ).show()
            }
        }
        gpsStateReceiver = receiver
        try {
            ContextCompat.registerReceiver(
                requireContext(),
                receiver,
                IntentFilter(LocationManager.PROVIDERS_CHANGED_ACTION),
                ContextCompat.RECEIVER_EXPORTED
            )
        } catch (_: Exception) {
            gpsStateReceiver = null
        }
    }

    override fun onStop() {
        super.onStop()
        gpsStateReceiver?.let {
            try {
                requireContext().unregisterReceiver(it)
            } catch (_: Exception) {
            }
        }
        gpsStateReceiver = null
    }

    override fun onResume() {
        super.onResume()
        binding.mapView.onResume()
        reloadPlacesAndPins()
    }

    override fun onPause() {
        val center = binding.mapView.mapCenter
        viewModel.mapCenterLat = center.latitude
        viewModel.mapCenterLng = center.longitude
        viewModel.mapZoomLevel = binding.mapView.zoomLevelDouble
        binding.mapView.onPause()
        super.onPause()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
```

### 3.21. `NearbyListFragment.kt` — 3. Ekran: Yakındakiler RecyclerView Liste Görünümü
Dosya yolu: `app/src/main/java/tr/edu/ege/bornovasehirrehberi/ui/NearbyListFragment.kt`

```kotlin
package tr.edu.ege.bornovasehirrehberi.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import tr.edu.ege.bornovasehirrehberi.R
import tr.edu.ege.bornovasehirrehberi.data.BornovaSeedData
import tr.edu.ege.bornovasehirrehberi.data.CityGuideRepository
import tr.edu.ege.bornovasehirrehberi.data.SessionManager
import tr.edu.ege.bornovasehirrehberi.databinding.FragmentNearbyListBinding
import tr.edu.ege.bornovasehirrehberi.ui.adapter.PlaceAdapter
import tr.edu.ege.bornovasehirrehberi.ui.viewmodel.ExploreViewModel

/**
 * 3. Ekran - Yakındaki Mekan ve Etkinlikler Liste Ekranı (NearbyListScreen):
 * - Hafta 5 & Hafta 10: RecyclerView, LinearLayoutManager ve özel PlaceAdapter kullanımı.
 * - SwipeRefreshLayout ve sıralama çipleri (En Yakın, En Yüksek Puan, En Yeni) ile zengin widget kullanımı.
 * - Ekran döndürüldüğünde seçili sıralama modu ExploreViewModel üzerinden korunur.
 */
class NearbyListFragment : Fragment() {

    private var _binding: FragmentNearbyListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ExploreViewModel by activityViewModels()
    private lateinit var repository: CityGuideRepository
    private lateinit var sessionManager: SessionManager
    private lateinit var placeAdapter: PlaceAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNearbyListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = CityGuideRepository.getInstance(requireContext())
        sessionManager = SessionManager(requireContext())

        placeAdapter = PlaceAdapter(
            showOwnerActions = false,
            onPlaceClick = { place ->
                startActivity(PlaceDetailActivity.newIntent(requireContext(), place.id))
            },
            onToggleSaveClick = { place ->
                val savedNow = repository.toggleSavedPlace(sessionManager.loggedInUserId, place.id)
                Toast.makeText(
                    requireContext(),
                    if (savedNow) "Çevrimdışı favorilere kaydedildi" else "Favorilerden çıkarıldı",
                    Toast.LENGTH_SHORT
                ).show()
                viewModel.notifyDataChanged()
            }
        )

        binding.rvNearbyPlaces.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = placeAdapter
        }

        when (viewModel.sortMode.value) {
            ExploreViewModel.SortMode.RATING -> binding.chipSortRating.isChecked = true
            ExploreViewModel.SortMode.NEWEST -> binding.chipSortNewest.isChecked = true
            else -> binding.chipSortDistance.isChecked = true
        }

        binding.chipGroupSort.setOnCheckedStateChangeListener { _, checkedIds ->
            val mode = when (checkedIds.firstOrNull()) {
                R.id.chipSortRating -> ExploreViewModel.SortMode.RATING
                R.id.chipSortNewest -> ExploreViewModel.SortMode.NEWEST
                else -> ExploreViewModel.SortMode.DISTANCE
            }
            viewModel.setSortMode(mode)
        }

        binding.swipeRefreshNearby.setOnRefreshListener {
            refreshList()
            binding.swipeRefreshNearby.isRefreshing = false
        }

        viewModel.sortMode.observe(viewLifecycleOwner) { refreshList() }
        viewModel.selectedCategory.observe(viewLifecycleOwner) { refreshList() }
        viewModel.searchQuery.observe(viewLifecycleOwner) { refreshList() }
        viewModel.userLocation.observe(viewLifecycleOwner) { refreshList() }
        viewModel.refreshTrigger.observe(viewLifecycleOwner) { refreshList() }
    }

    private fun refreshList() {
        if (!isAdded || _binding == null) return

        val (userLat, userLng) = viewModel.userLocation.value
            ?: (BornovaSeedData.DEFAULT_EGE_CAMPUS_LAT to BornovaSeedData.DEFAULT_EGE_CAMPUS_LNG)

        val rawPlaces = repository.getPlaces(
            currentUserId = sessionManager.loggedInUserId,
            categoryFilter = viewModel.selectedCategory.value,
            searchQuery = viewModel.searchQuery.value.orEmpty()
        )

        val sorted = when (viewModel.sortMode.value) {
            ExploreViewModel.SortMode.RATING ->
                rawPlaces.sortedWith(
                    compareByDescending<tr.edu.ege.bornovasehirrehberi.model.Place> { it.averageRating }
                        .thenByDescending { it.reviewCount }
                )
            ExploreViewModel.SortMode.NEWEST ->
                rawPlaces.sortedByDescending { it.createdAt }
            else ->
                rawPlaces.sortedBy { it.distanceMetersFrom(userLat, userLng) }
        }

        placeAdapter.submitList(sorted, userLat, userLng)
        binding.tvEmptyNearby.visibility = if (sorted.isEmpty()) View.VISIBLE else View.GONE

        val activeCategoryName = viewModel.selectedCategory.value?.displayName ?: "Tüm Kategoriler"
        binding.tvListSubtitle.text = "$activeCategoryName • ${sorted.size} mekan ve etkinlik listeleniyor"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
```

### 3.22. `PlaceDetailActivity.kt` — 4. Ekran: Mekan Detay, Yorumlama ve Sahip Üç Nokta Menüsü
Dosya yolu: `app/src/main/java/tr/edu/ege/bornovasehirrehberi/ui/PlaceDetailActivity.kt`

```kotlin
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
```

### 3.23. `AddPlaceActivity.kt` — 5. Ekran: Haritadan Nokta Seçerek Mekan Ekleme ve Düzenleme
Dosya yolu: `app/src/main/java/tr/edu/ege/bornovasehirrehberi/ui/AddPlaceActivity.kt`

```kotlin
package tr.edu.ege.bornovasehirrehberi.ui

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.MotionEvent
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import tr.edu.ege.bornovasehirrehberi.R
import tr.edu.ege.bornovasehirrehberi.data.BornovaSeedData
import tr.edu.ege.bornovasehirrehberi.data.CityGuideRepository
import tr.edu.ege.bornovasehirrehberi.data.SessionManager
import tr.edu.ege.bornovasehirrehberi.databinding.ActivityAddPlaceBinding
import tr.edu.ege.bornovasehirrehberi.model.PlaceCategory
import tr.edu.ege.bornovasehirrehberi.util.LocationHelper
import tr.edu.ege.bornovasehirrehberi.util.PlaceImageLoader
import java.util.Locale

/**
 * 5. Ekran - Yeni Mekan / Etkinlik Ekleme ve Düzenleme Ekranı (AddPlaceScreen):
 * - Harita üzerindeki + butonuna veya detay ekranındaki mekan sahibi Düzenle butonuna basıldığında açılır.
 * - Etkileşimli haritada NestedScrollView dokunma çakışması engellenmiştir; harita her yöne rahatça kaydırılıp
 *   dokunularak nokta seçilebilir veya "Mevcut Konumumu Kullan" ile GPS koordinatı alınabilir.
 */
class AddPlaceActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddPlaceBinding
    private lateinit var repository: CityGuideRepository
    private lateinit var sessionManager: SessionManager
    private lateinit var locationHelper: LocationHelper

    private var editPlaceId: Long = -1L
    private var selectedLat: Double = BornovaSeedData.DEFAULT_EGE_CAMPUS_LAT
    private var selectedLng: Double = BornovaSeedData.DEFAULT_EGE_CAMPUS_LNG
    private var selectedImageUri: String? = null
    private var selectedCategory: PlaceCategory = PlaceCategory.KAFE
    private var pinMarker: Marker? = null

    private val photoPickerLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
            }
            selectedImageUri = uri.toString()
            refreshPhotoPreview()
        }
    }

    private val gpsPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            applyCurrentGpsCoordinate()
        } else {
            Toast.makeText(this, "GPS izni verilmedi.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAddPlaceBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = CityGuideRepository.getInstance(this)
        sessionManager = SessionManager(this)
        locationHelper = LocationHelper(this)

        editPlaceId = intent.getLongExtra(EXTRA_EDIT_PLACE_ID, -1L)
        val (lastLat, lastLng) = sessionManager.getLastLocation()
        selectedLat = lastLat
        selectedLng = lastLng

        if (editPlaceId > 0L && savedInstanceState == null) {
            loadExistingPlaceForEdit(editPlaceId)
        } else if (savedInstanceState != null) {
            selectedLat = savedInstanceState.getDouble(KEY_LAT, selectedLat)
            selectedLng = savedInstanceState.getDouble(KEY_LNG, selectedLng)
            selectedImageUri = savedInstanceState.getString(KEY_IMAGE_URI)
            selectedCategory = PlaceCategory.fromDbKey(savedInstanceState.getString(KEY_CATEGORY))
        }

        if (editPlaceId > 0L) {
            binding.tvAddScreenTitle.text = "Mekanı / Etkinliği Düzenle"
            binding.btnSavePlace.text = "Değişiklikleri Kaydet"
        }

        setupInteractivePickerMap()
        setupCategoryChips()
        refreshPhotoPreview()
        updateSelectedPointOnMap(animate = false)

        binding.btnAddBack.setOnClickListener { finish() }

        binding.btnUseCurrentGps.setOnClickListener {
            if (locationHelper.hasLocationPermission()) {
                applyCurrentGpsCoordinate()
            } else {
                gpsPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        }

        binding.btnPickPhoto.setOnClickListener {
            photoPickerLauncher.launch(arrayOf("image/*"))
        }

        binding.btnSavePlace.setOnClickListener {
            saveOrUpdatePlace()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putDouble(KEY_LAT, selectedLat)
        outState.putDouble(KEY_LNG, selectedLng)
        outState.putString(KEY_IMAGE_URI, selectedImageUri)
        outState.putString(KEY_CATEGORY, selectedCategory.dbKey)
    }

    private fun loadExistingPlaceForEdit(placeId: Long) {
        val existing = repository.getPlaceById(placeId, sessionManager.loggedInUserId) ?: return
        selectedLat = existing.latitude
        selectedLng = existing.longitude
        selectedImageUri = existing.imageUri
        selectedCategory = existing.category

        binding.etPlaceTitle.setText(existing.title)
        binding.etPlaceHours.setText(existing.workingHours)
        binding.etPlaceAddress.setText(existing.address)
        binding.etPlaceDescription.setText(existing.description)
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupInteractivePickerMap() {
        binding.pickerMapView.apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            setBuiltInZoomControls(false)
            controller.setZoom(15.6)
            controller.setCenter(GeoPoint(selectedLat, selectedLng))

            // NestedScrollView içinde haritanın sağa/sola/yukarı/aşağı kesintisiz kaydırılabilmesi için:
            setOnTouchListener { v, event ->
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN,
                    MotionEvent.ACTION_MOVE,
                    MotionEvent.ACTION_POINTER_DOWN -> {
                        v.parent?.requestDisallowInterceptTouchEvent(true)
                    }
                    MotionEvent.ACTION_UP,
                    MotionEvent.ACTION_CANCEL -> {
                        v.parent?.requestDisallowInterceptTouchEvent(false)
                    }
                }
                false
            }
        }

        // Haritaya dokunulduğunda (sürükleme hariç tek dokunuş) tıklanan koordinatı seç
        val mapEventsReceiver = object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(p: GeoPoint): Boolean {
                selectedLat = p.latitude
                selectedLng = p.longitude
                updateSelectedPointOnMap(animate = true)
                return true
            }

            override fun longPressHelper(p: GeoPoint): Boolean {
                selectedLat = p.latitude
                selectedLng = p.longitude
                updateSelectedPointOnMap(animate = true)
                return true
            }
        }
        binding.pickerMapView.overlays.add(MapEventsOverlay(mapEventsReceiver))
    }

    private fun updateSelectedPointOnMap(animate: Boolean) {
        val geoPoint = GeoPoint(selectedLat, selectedLng)
        if (pinMarker == null) {
            pinMarker = Marker(binding.pickerMapView).apply {
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                icon = ContextCompat.getDrawable(
                    this@AddPlaceActivity,
                    R.drawable.pin_selected_location
                )
                title = "Seçilen Konum"
            }
            binding.pickerMapView.overlays.add(pinMarker)
        }
        pinMarker?.position = geoPoint
        if (animate) {
            binding.pickerMapView.controller.animateTo(geoPoint)
        } else {
            binding.pickerMapView.controller.setCenter(geoPoint)
        }
        binding.pickerMapView.invalidate()

        binding.tvSelectedCoordinates.text = String.format(
            Locale.US,
            "Seçilen Konum: %.5f, %.5f",
            selectedLat,
            selectedLng
        )
    }

    private fun setupCategoryChips() {
        when (selectedCategory) {
            PlaceCategory.KAFE -> binding.chipNewCafe.isChecked = true
            PlaceCategory.CALISMA_ALANI -> binding.chipNewStudy.isChecked = true
            PlaceCategory.KONSER -> binding.chipNewConcert.isChecked = true
            PlaceCategory.SERGI -> binding.chipNewExhibition.isChecked = true
            PlaceCategory.KULTUR_PARK -> binding.chipNewPark.isChecked = true
        }

        binding.chipGroupNewCategory.setOnCheckedStateChangeListener { _, checkedIds ->
            selectedCategory = when (checkedIds.firstOrNull()) {
                R.id.chipNewStudy -> PlaceCategory.CALISMA_ALANI
                R.id.chipNewConcert -> PlaceCategory.KONSER
                R.id.chipNewExhibition -> PlaceCategory.SERGI
                R.id.chipNewPark -> PlaceCategory.KULTUR_PARK
                else -> PlaceCategory.KAFE
            }
            refreshPhotoPreview()
        }
    }

    private fun refreshPhotoPreview() {
        PlaceImageLoader.bindPlaceBanner(
            context = this,
            imageView = binding.ivPhotoPreview,
            imageUri = selectedImageUri,
            category = selectedCategory
        )
    }

    private fun applyCurrentGpsCoordinate() {
        locationHelper.fetchCurrentLocation { lat, lng, isReal ->
            selectedLat = lat
            selectedLng = lng
            updateSelectedPointOnMap(animate = true)
            val msg = if (isReal) {
                "Mevcut GPS konumunuz haritada işaretlendi!"
            } else {
                "GPS sinyali alınamadı; haritadan dokunarak seçebilirsiniz."
            }
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveOrUpdatePlace() {
        val title = binding.etPlaceTitle.text?.toString()?.trim().orEmpty()
        val hours = binding.etPlaceHours.text?.toString()?.trim()
            .takeUnless { it.isNullOrEmpty() } ?: "Her gün 09:00 - 22:00"
        val address = binding.etPlaceAddress.text?.toString()?.trim()
            .takeUnless { it.isNullOrEmpty() } ?: "Bornova / İzmir"
        val description = binding.etPlaceDescription.text?.toString()?.trim().orEmpty()

        if (title.length < 3) {
            Toast.makeText(this, "Lütfen mekan veya etkinlik adını girin.", Toast.LENGTH_SHORT).show()
            return
        }
        if (description.length < 8) {
            Toast.makeText(this, "Lütfen kısa bir açıklama girin.", Toast.LENGTH_SHORT).show()
            return
        }

        if (editPlaceId > 0L) {
            repository.updatePlace(
                placeId = editPlaceId,
                title = title,
                category = selectedCategory,
                description = description,
                address = address,
                workingHours = hours,
                latitude = selectedLat,
                longitude = selectedLng,
                imageUri = selectedImageUri
            )
            Toast.makeText(this, "Mekan bilgileri güncellendi!", Toast.LENGTH_SHORT).show()
        } else {
            val newId = repository.addPlace(
                title = title,
                category = selectedCategory,
                description = description,
                address = address,
                workingHours = hours,
                latitude = selectedLat,
                longitude = selectedLng,
                imageUri = selectedImageUri,
                createdByUserId = sessionManager.loggedInUserId
            )
            if (newId > 0L) {
                Toast.makeText(this, "Yeni mekan haritaya eklendi!", Toast.LENGTH_SHORT).show()
            }
        }
        finish()
    }

    override fun onResume() {
        super.onResume()
        binding.pickerMapView.onResume()
    }

    override fun onPause() {
        binding.pickerMapView.onPause()
        super.onPause()
    }

    companion object {
        private const val EXTRA_EDIT_PLACE_ID = "extra_edit_place_id"
        private const val KEY_LAT = "key_selected_lat"
        private const val KEY_LNG = "key_selected_lng"
        private const val KEY_IMAGE_URI = "key_selected_image_uri"
        private const val KEY_CATEGORY = "key_selected_category"

        fun newAddIntent(context: Context): Intent {
            return Intent(context, AddPlaceActivity::class.java)
        }

        fun newEditIntent(context: Context, placeId: Long): Intent {
            return Intent(context, AddPlaceActivity::class.java).apply {
                putExtra(EXTRA_EDIT_PLACE_ID, placeId)
            }
        }
    }
}
```

### 3.24. `SavedPlacesFragment.kt` — 6. Ekran: Çevrimdışı Kaydedilenler ve Kullanıcı Profili
Dosya yolu: `app/src/main/java/tr/edu/ege/bornovasehirrehberi/ui/SavedPlacesFragment.kt`

```kotlin
package tr.edu.ege.bornovasehirrehberi.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.tabs.TabLayout
import tr.edu.ege.bornovasehirrehberi.data.BornovaSeedData
import tr.edu.ege.bornovasehirrehberi.data.CityGuideRepository
import tr.edu.ege.bornovasehirrehberi.data.SessionManager
import tr.edu.ege.bornovasehirrehberi.databinding.FragmentSavedPlacesBinding
import tr.edu.ege.bornovasehirrehberi.service.NearbyDiscoveryService
import tr.edu.ege.bornovasehirrehberi.ui.adapter.PlaceAdapter
import tr.edu.ege.bornovasehirrehberi.ui.dialog.DeletePlaceDialogFragment
import tr.edu.ege.bornovasehirrehberi.ui.viewmodel.ExploreViewModel

/**
 * 6. Ekran - Kaydedilenler ve Profil Ekranı (SavedPlacesScreen):
 * - Kullanıcının favoriye aldığı mekanları SQLite üzerinden ÇEVRİMDIŞI (offline) görüntüler.
 * - Kullanıcının kendi eklediği noktaları düzenleyebilmesini ve DialogFragment onayı ile silebilmesini sağlar.
 * - Hafta 12: NearbyDiscoveryService (ForegroundService) anahtarını barındırır.
 */
class SavedPlacesFragment : Fragment() {

    private var _binding: FragmentSavedPlacesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ExploreViewModel by activityViewModels()
    private lateinit var repository: CityGuideRepository
    private lateinit var sessionManager: SessionManager
    private var selectedTabIndex: Int = 0

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ ->
        NearbyDiscoveryService.start(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSavedPlacesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = CityGuideRepository.getInstance(requireContext())
        sessionManager = SessionManager(requireContext())

        selectedTabIndex = savedInstanceState?.getInt(KEY_TAB_INDEX, 0) ?: 0
        binding.tabSavedOrCreated.getTabAt(selectedTabIndex)?.select()

        binding.rvSavedOrCreated.layoutManager = LinearLayoutManager(requireContext())

        // Hafta 6: DeletePlaceDialogFragment'tan dönen silme onayını dinle
        childFragmentManager.setFragmentResultListener(
            DeletePlaceDialogFragment.REQUEST_KEY_DELETE,
            viewLifecycleOwner
        ) { _, bundle ->
            val placeId = bundle.getLong(DeletePlaceDialogFragment.BUNDLE_KEY_PLACE_ID, -1L)
            if (placeId > 0L) {
                val deleted = repository.deletePlace(placeId, sessionManager.loggedInUserId)
                if (deleted) {
                    Toast.makeText(requireContext(), "Mekan silindi.", Toast.LENGTH_SHORT).show()
                    viewModel.notifyDataChanged()
                }
            }
        }

        binding.tabSavedOrCreated.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                selectedTabIndex = tab.position
                refreshProfileAndPlaces()
            }

            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })

        // Hafta 12: Ön Plan Keşif Servisi (ForegroundService) Kontrolü
        binding.switchDiscoveryService.isChecked = sessionManager.isDiscoveryServiceEnabled
        binding.switchDiscoveryService.setOnCheckedChangeListener { _, isChecked ->
            sessionManager.isDiscoveryServiceEnabled = isChecked
            if (isChecked) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    ContextCompat.checkSelfPermission(
                        requireContext(),
                        Manifest.permission.POST_NOTIFICATIONS
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    NearbyDiscoveryService.start(requireContext())
                }
                Toast.makeText(
                    requireContext(),
                    "Bornova Keşif Radarı ön plan servisi başlatıldı.",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                NearbyDiscoveryService.stop(requireContext())
                Toast.makeText(
                    requireContext(),
                    "Ön plan servisi durduruldu.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        binding.btnLogout.setOnClickListener {
            NearbyDiscoveryService.stop(requireContext())
            sessionManager.clearSession()
            startActivity(Intent(requireContext(), AuthActivity::class.java))
            requireActivity().finish()
        }

        viewModel.refreshTrigger.observe(viewLifecycleOwner) {
            refreshProfileAndPlaces()
        }
        refreshProfileAndPlaces()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_TAB_INDEX, selectedTabIndex)
    }

    private fun refreshProfileAndPlaces() {
        if (!isAdded || _binding == null) return

        val userId = sessionManager.loggedInUserId
        val user = repository.getUserById(userId) ?: return
        val savedPlaces = repository.getSavedPlaces(userId)
        val createdPlaces = repository.getPlacesCreatedByUser(userId)
        val reviewCount = repository.getUserReviewCount(userId)

        binding.tvProfileFullName.text = user.fullName
        binding.tvProfileUsername.text = "@${user.username} • Çevrimdışı SQLite Aktif"
        binding.tvProfileBio.text = user.bio
        binding.tvStatSaved.text = "${savedPlaces.size}\nKaydedilen"
        binding.tvStatCreated.text = "${createdPlaces.size}\nEklediğim"
        binding.tvStatReviews.text = "$reviewCount\nYorumum"

        val isOwnerTab = selectedTabIndex == 1
        val displayedList = if (isOwnerTab) createdPlaces else savedPlaces

        val adapter = PlaceAdapter(
            showOwnerActions = isOwnerTab,
            onPlaceClick = { place ->
                startActivity(PlaceDetailActivity.newIntent(requireContext(), place.id))
            },
            onToggleSaveClick = { place ->
                repository.toggleSavedPlace(userId, place.id)
                viewModel.notifyDataChanged()
            },
            onEditClick = { place ->
                startActivity(AddPlaceActivity.newEditIntent(requireContext(), place.id))
            },
            onDeleteClick = { place ->
                DeletePlaceDialogFragment.newInstance(place.id, place.title)
                    .show(childFragmentManager, "dialog_delete_place")
            }
        )

        val (userLat, userLng) = viewModel.userLocation.value
            ?: (BornovaSeedData.DEFAULT_EGE_CAMPUS_LAT to BornovaSeedData.DEFAULT_EGE_CAMPUS_LNG)

        binding.rvSavedOrCreated.adapter = adapter
        adapter.submitList(displayedList, userLat, userLng)

        if (displayedList.isEmpty()) {
            binding.tvEmptySavedOrCreated.visibility = View.VISIBLE
            binding.tvEmptySavedOrCreated.text = if (isOwnerTab) {
                "Henüz kendi eklediğiniz bir mekan veya etkinlik yok.\nHaritadaki + butonuyla yeni nokta ekleyebilirsiniz."
            } else {
                "Henüz çevrimdışı favorilerinize eklediğiniz bir mekan yok."
            }
        } else {
            binding.tvEmptySavedOrCreated.visibility = View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val KEY_TAB_INDEX = "key_saved_tab_index"
    }
}
```

### 3.25. `PlaceAdapter.kt` — Mekan Kartları RecyclerView Adaptörü ve ViewHolder
Dosya yolu: `app/src/main/java/tr/edu/ege/bornovasehirrehberi/ui/adapter/PlaceAdapter.kt`

```kotlin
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
```

### 3.26. `ReviewAdapter.kt` — Kullanıcı Yorumları RecyclerView Adaptörü ve ViewHolder
Dosya yolu: `app/src/main/java/tr/edu/ege/bornovasehirrehberi/ui/adapter/ReviewAdapter.kt`

```kotlin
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
```

### 3.27. `ReminderDialogFragment.kt` — Etkinlik Hatırlatıcı DialogFragment (Hafta 6)
Dosya yolu: `app/src/main/java/tr/edu/ege/bornovasehirrehberi/ui/dialog/ReminderDialogFragment.kt`

```kotlin
package tr.edu.ege.bornovasehirrehberi.ui.dialog

import android.app.Dialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import tr.edu.ege.bornovasehirrehberi.service.EventReminderScheduler

/**
 * Hafta 6 (DialogFragment & AlertDialog.Builder) + Hafta 13 (AlarmManager):
 * Dersteki DatePickerFragment yaklaşımına uygun olarak AlertDialog'u DialogFragment içine sarar.
 * Böylece ekran döndürüldüğünde (rotation) açık olan diyalog kaybolmaz veya çökmez.
 */
class ReminderDialogFragment : DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val placeId = requireArguments().getLong(ARG_PLACE_ID)
        val placeTitle = requireArguments().getString(ARG_PLACE_TITLE).orEmpty()
        val placeCategory = requireArguments().getString(ARG_PLACE_CATEGORY).orEmpty()
        val placeAddress = requireArguments().getString(ARG_PLACE_ADDRESS).orEmpty()

        val options = arrayOf(
            "10 Saniye Sonra (Canlı Sunum Demosu)",
            "15 Dakika Sonra",
            "1 Saat Sonra",
            "Yarın Bu Saatte (24 Saat)"
        )
        val delaysMillis = longArrayOf(
            10_000L,
            15 * 60_000L,
            60 * 60_000L,
            24 * 60 * 60_000L
        )

        return AlertDialog.Builder(requireContext())
            .setTitle("Etkinlik / Ziyaret Hatırlatıcısı")
            .setItems(options) { _, which ->
                EventReminderScheduler.scheduleReminder(
                    context = requireContext(),
                    placeId = placeId,
                    placeTitle = placeTitle,
                    placeCategory = placeCategory,
                    placeAddress = placeAddress,
                    delayMillis = delaysMillis[which]
                )
                Toast.makeText(
                    requireContext(),
                    "Hatırlatıcı kuruldu: ${options[which]}",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .setNegativeButton("İptal", null)
            .create()
    }

    companion object {
        private const val ARG_PLACE_ID = "arg_place_id"
        private const val ARG_PLACE_TITLE = "arg_place_title"
        private const val ARG_PLACE_CATEGORY = "arg_place_category"
        private const val ARG_PLACE_ADDRESS = "arg_place_address"

        fun newInstance(
            placeId: Long,
            placeTitle: String,
            placeCategory: String,
            placeAddress: String
        ): ReminderDialogFragment {
            return ReminderDialogFragment().apply {
                arguments = bundleOf(
                    ARG_PLACE_ID to placeId,
                    ARG_PLACE_TITLE to placeTitle,
                    ARG_PLACE_CATEGORY to placeCategory,
                    ARG_PLACE_ADDRESS to placeAddress
                )
            }
        }
    }
}
```

### 3.28. `DeletePlaceDialogFragment.kt` — Silme Onayı DialogFragment (Hafta 6)
Dosya yolu: `app/src/main/java/tr/edu/ege/bornovasehirrehberi/ui/dialog/DeletePlaceDialogFragment.kt`

```kotlin
package tr.edu.ege.bornovasehirrehberi.ui.dialog

import android.app.Dialog
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.setFragmentResult

/**
 * Hafta 6 (DialogFragment & İki Fragment Arası Veri Aktarımı):
 * Kullanıcının kendi eklediği bir mekanı silmeden önce onay alan ve sonucu FragmentResult API
 * ile SavedPlacesFragment'a döndüren ekran döndürmeye dayanıklı diyalog sınıfı.
 */
class DeletePlaceDialogFragment : DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val placeId = requireArguments().getLong(ARG_PLACE_ID)
        val placeTitle = requireArguments().getString(ARG_PLACE_TITLE).orEmpty()

        return AlertDialog.Builder(requireContext())
            .setTitle("Mekanı Sil")
            .setMessage("\"$placeTitle\" kaydını rehberden kalıcı olarak silmek istediğinize emin misiniz?")
            .setPositiveButton("Evet, Sil") { _, _ ->
                setFragmentResult(
                    REQUEST_KEY_DELETE,
                    bundleOf(BUNDLE_KEY_PLACE_ID to placeId)
                )
            }
            .setNegativeButton("Vazgeç", null)
            .create()
    }

    companion object {
        const val REQUEST_KEY_DELETE = "request_delete_place"
        const val BUNDLE_KEY_PLACE_ID = "bundle_place_id"
        private const val ARG_PLACE_ID = "arg_place_id"
        private const val ARG_PLACE_TITLE = "arg_place_title"

        fun newInstance(placeId: Long, placeTitle: String): DeletePlaceDialogFragment {
            return DeletePlaceDialogFragment().apply {
                arguments = bundleOf(
                    ARG_PLACE_ID to placeId,
                    ARG_PLACE_TITLE to placeTitle
                )
            }
        }
    }
}
```
