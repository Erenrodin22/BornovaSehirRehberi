# 📍 Bornova Şehir Rehberi (Ege Kampüs & Bornova Sosyal Keşif Uygulaması)

**Ege Üniversitesi Mühendislik Fakültesi — Bilgisayar Mühendisliği Bölümü**  
**495 Mobil Programlama Dersi Projesi (Doç. Dr. Özgün Yılmaz)**

Kullanıcının bulunduğu GPS konumuna göre İzmir / Bornova ve **Ege Üniversitesi Kampüsü** çevresindeki ilgi noktalarını, çalışma alanlarını, kafeleri, sergileri ve konser etkinliklerini **OSMDroid (OpenStreetMap)** haritası üzerinde kategoriye özel pin ikonlarıyla gösteren; kullanıcıların mekan ekleyebildiği, 1–5 yıldız puan/yorum bırakabildiği, **Google Maps** üzerinden yol tarifi alabildiği ve favorilerini **SQLite** ile çevrimdışı (offline) saklayabildiği sosyal şehir rehberi uygulamasıdır.

---

## ✨ Proje Gereksinimleri ve Karşılanan Özellikler

| Şartname Gereksinimi | Uygulamadaki Karşılığı | İlgili Ders Haftası |
| :--- | :--- | :--- |
| **Giriş / Kayıt Ekranı (`AuthScreen`)** | `AuthActivity` — Kullanıcı adı/şifre ile giriş, yeni kayıt ve tek tıkla hızlı demo hesap çipleri (`eren`, `gokhan`, `misafir`) | Hafta 1–3, Hafta 9 |
| **Keşfet - Harita (`ExploreMapScreen`)** | `ExploreMapFragment` — OSMDroid harita, GPS konumu, 5 farklı kategoriye özel renkli pin ikonu, üstte arama çubuğu ve kategori çipleri, altta seçili pin özet kartı | Konum API & Hafta 4–5 |
| **Yakındakiler Liste Görünümü** | `NearbyListFragment` — Mesafe, puan ve tarihe göre sıralanabilen `RecyclerView` + `SwipeRefreshLayout` ekranı | Hafta 5 & Hafta 10 |
| **Mekan / Etkinlik Detay (`PlaceDetailScreen`)** | `PlaceDetailActivity` — Mekan görseli, ortalama puan (`RatingBar`), çalışma saatleri, açık adres, **Yol Tarifi Al (Google Maps)**, **Paylaş**, **Hatırlatıcı Kur** ve 1–5 yıldız yorum ekleme/listeleme | Hafta 3, 5, 6, 10, 13 |
| **Yeni Mekan Ekleme (`AddPlaceScreen`)** | `AddPlaceActivity` — Haritaya dokunarak konum seçme veya **"Mevcut Konumumu Kullan"**, galeriden fotoğraf yükleme, kategori ve açıklama ile kayıt/düzenleme | Hafta 3, 5, 11 |
| **Kaydedilenler ve Profil (`SavedPlacesScreen`)** | `SavedPlacesFragment` — Çevrimdışı SQLite favorileri, kendi eklediği noktaları düzenleme/silme (`DialogFragment`) ve Ön Plan Keşif Servisi anahtarı | Hafta 6, 9, 12 |
| **En Az 5 Ekran Şartı** | Toplam **6 ayrı ekran** (`AuthActivity`, `ExploreMapFragment`, `NearbyListFragment`, `PlaceDetailActivity`, `AddPlaceActivity`, `SavedPlacesFragment`) | Hafta 2–6 |
| **Ekran Döndürme Dayanıklılığı** | `screenOrientation` kilitlenmemiştir; `ExploreViewModel` ve `onSaveInstanceState` ile harita kamerası, seçili pin, filtreler ve formlar korunur | Hafta 2–4 |
| **RecyclerView Zorunluluğu** | `PlaceAdapter` ve `ReviewAdapter` (`RecyclerView.Adapter` + `ViewHolder`) ile 3 farklı ekranda aktif kullanım | Hafta 5 & Hafta 10 |
| **Örtülü Intent ile Paylaşım & Navigasyon** | `Intent.ACTION_SEND` (`Intent.createChooser`) ile harici uygulamalara mekan paylaşımı + `google.navigation:` / `geo:` ile Google Maps tetikleme | Hafta 3 & Hafta 10 |
| **Hazır Kullanıcı, Mekan ve Etkinlik Verisi** | `BornovaSeedData` — İlk kurulumda otomatik yüklenen 3 hazır kullanıcı, 10 gerçek Bornova/Ege Kampüs noktası, 12 yorum ve örnek favoriler | Hafta 9 |
| **Ekstra Müfredat Özellikleri (Bonus)** | `NearbyDiscoveryService` (`ForegroundService`), `EventReminderReceiver` (`AlarmManager` + `NotificationCompat`), `LocationProviderStateReceiver` (`BroadcastReceiver`) | Hafta 12, 13, 14 |

---

## 🔑 Hızlı Kontrol İçin Hazır Demo Hesapları

Uygulama ilk açıldığında veritabanı otomatik olarak hazır verilerle oluşturulur. Giriş ekranındaki çiplere dokunarak tek tıkla giriş yapabilirsiniz:

- **Kullanıcı 1:** `eren` / Şifre: `1234`
- **Kullanıcı 2:** `gokhan` / Şifre: `1234`
- **Kullanıcı 3:** `misafir` / Şifre: `1234`

> **Harita Notu:** Google Maps SDK yerine API anahtarı veya kredi kartı tanımlaması gerektirmeyen **OSMDroid (OpenStreetMap)** kullanılmıştır. Bu sayede proje herhangi bir bilgisayarda Android Studio ile açıldığı anda ek API Key ayarı yapmadan gerçek Bornova haritasını doğrudan yükler. **"Yol Tarifi Al"** butonu ise cihazdaki gerçek **Google Maps** uygulamasını örtülü intent ile başlatır.

---

## 🚀 Android Studio ile Çalıştırma

1. Repoyu klonlayın:
   ```bash
   git clone https://github.com/Erenrodin22/BornovaSehirRehberi.git
   ```
2. **Android Studio** -> **Open** diyerek `BornovaSehirRehberi` klasörünü seçin.
3. Gradle senkronizasyonu tamamlandıktan sonra bir emülatör (API 24–35) veya fiziksel Android cihaz seçip **Run (▶)** tuşuna basın.
4. *(İsteğe Bağlı Emülatör GPS İpucu)*: Emülatörün sağ menüsündeki **`...` (Extended Controls) > Location** kısmından koordinatı `38.4589, 27.2280` (Ege Üniversitesi Kampüsü) olarak ayarlayabilirsiniz. Ayarlamasanız bile harita üzerindeki **Kampüs (🎓)** butonu tek tıkla Ege Üniversitesi Kampüsü'ne odaklar.

### Komut Satırından Test ve APK Derleme

```bash
./gradlew testDebugUnitTest assembleDebug
```

Üretilen APK dosyası: `app/build/outputs/apk/debug/app-debug.apk`

---

## 🧠 Antigravity Ders Skill'leri (`.agents/skills/`)

Bu repo içinde 14 haftalık Mobil Programlama ders notlarından üretilmiş 4 adet özel Antigravity skill'i yer alır:
- `ege-mobil-architecture-ui` (Hafta 1–7)
- `ege-mobil-sqlite-offline` (Hafta 9)
- `ege-mobil-location-maps-intents` (Konum API & Hafta 3, 10)
- `ege-mobil-services-alarms-broadcasts` (Hafta 12–14)
