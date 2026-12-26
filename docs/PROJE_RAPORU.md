# EGE ÜNİVERSİTESİ MÜHENDİSLİK FAKÜLTESİ
## BİLGİSAYAR MÜHENDİSLİĞİ BÖLÜMÜ — MOBİL PROGRAMLAMA DERSİ PROJE RAPORU

- **Proje Adı:** Bornova Şehir Rehberi (Konum Tabanlı Sosyal Mekan ve Etkinlik Rehberi)
- **Ders Yürütücüsü:** Doç. Dr. Özgün Yılmaz
- **Teslim Tarihi:** 28 Aralık 2026
- **Grup Üyeleri:** *(Öğrenci Numarası - Ad Soyad bilgilerinizi buraya ekleyiniz)*
  - `05XXXXXXXXX` — Eren Rodin
  - `05XXXXXXXXX` — Gökhan ...
  - *(Varsa 3. grup üyesi)*

> **EgeDers Teslim Notu:** Bu raporu Word/PDF formatına aktarıp uygulama ekran görüntülerini ekledikten sonra, proje klasörü (`build` klasörü temizlenmiş halde) + rapor dosyasını grup üyelerinin numaraları alt çizgi ile birleşecek şekilde sıkıştırınız: `05XXXXXXXXX_05XXXXXXXXX.zip`.

---

## 1. Sistemin Amacı ve Genel Özellikleri

**Bornova Şehir Rehberi**, kullanıcıların bulundukları GPS konumuna göre İzmir / Bornova ve Ege Üniversitesi Kampüsü çevresindeki ilgi noktalarını, çalışma alanlarını, kafeleri, konserleri, sergileri ve parkları harita üzerinde keşfetmelerini sağlayan konum tabanlı sosyal bir Android uygulamasıdır.

### Temel Sistem Özellikleri
1. **Kullanıcı Kayıt ve Oturum Yönetimi (`AuthActivity` & `SessionManager`):**
   - Kullanıcı adı ve şifre ile kayıt olma ve giriş yapma.
   - `SharedPreferences` tabanlı kalıcı oturum yönetimi ve hızlı proje kontrolü için tek dokunuşla demo kullanıcı (`eren`, `gokhan`, `misafir`) girişi.
2. **Kategori Bazlı Özel Pinli Harita ve GPS Konum Servisi (`ExploreMapFragment` & `LocationHelper`):**
   - **OSMDroid (OpenStreetMap)** harita motoru üzerinde 5 farklı kategoriye (`Kafe`, `Çalışma Alanı`, `Konser`, `Sergi & Müze`, `Park & Yaşam`) özel renk ve vektör ikonlu harita pinleri.
   - Google Play Services `FusedLocationProviderClient` ve klasik Android `LocationManager` (`GPS_PROVIDER` / `NETWORK_PROVIDER`) hibrit konum okuma yapısı ve metre/kilometre cinsinden kuş uçuşu mesafe hesabı.
   - Üst bölümde anlık metin arama çubuğu ve kategori filtreleme çipleri (`ChipGroup`); alt bölümde seçilen pine ait özet bilgi kartı (`MaterialCardView`).
3. **Yakındakiler Liste Ekranı (`NearbyListFragment`):**
   - Mekan ve etkinliklerin `RecyclerView` (`PlaceAdapter` + `PlaceViewHolder`) ile kartlar halinde listelenmesi; **En Yakın**, **En Yüksek Puan** ve **En Yeni** kriterlerine göre sıralama ve `SwipeRefreshLayout` desteği.
4. **Mekan / Etkinlik Detay, Yol Tarifi, Paylaşım ve Yorumlama (`PlaceDetailActivity`):**
   - Mekan kapak fotoğrafı, ortalama yıldız puanı (`RatingBar`), çalışma saatleri, açık adres ve açıklama gösterimi.
   - **"Yol Tarifi Al"** butonu ile Google Maps navigasyonunun örtülü intent (`google.navigation:q=lat,lng` ve `geo:` yedekli) üzerinden başlatılması.
   - **"Paylaş"** butonu ile `Intent.ACTION_SEND` ve `Intent.createChooser` kullanılarak mekan bilgilerinin WhatsApp, E-posta, Mesajlar gibi harici uygulamalara aktarılması.
   - Kullanıcıların 1–5 arası yıldız puanı ve yorum ekleyebilmesi; yorumların `RecyclerView` (`ReviewAdapter`) ile listelenmesi ve ortalama puanın SQLite üzerinden dinamik hesaplanması.
5. **Yeni Mekan / Etkinlik Ekleme ve Düzenleme (`AddPlaceActivity`):**
   - Etkileşimli haritaya dokunarak (`MapEventsOverlay`) nokta seçme veya **"Mevcut Konumumu Kullan"** butonu ile anlık GPS koordinatını alma.
   - Cihaz galerisinden kalıcı okuma izniyle (`ACTION_OPEN_DOCUMENT`) fotoğraf yükleme, kategori seçimi ve mekan kaydetme/güncelleme.
6. **Çevrimdışı Kaydedilenler, Profil ve Mekan Yönetimi (`SavedPlacesFragment`):**
   - Favoriye alınan mekanların internet bağlantısı olmasa dahi yerel **SQLite** veritabanından çevrimdışı görüntülenmesi.
   - Kullanıcının kendi eklediği mekanları düzenleyebilmesi ve `DeletePlaceDialogFragment` (`DialogFragment` + `AlertDialog`) onayı ile silebilmesi.
7. **Arka Plan Servisi, AlarmManager ve BroadcastReceiver Entegrasyonu (Hafta 12–14):**
   - `NearbyDiscoveryService` (`ForegroundService`): Kullanıcının 1.5 km çevresindeki aktif mekan sayısını bildirim çubuğunda canlı gösterir.
   - `EventReminderScheduler` & `EventReminderReceiver` (`AlarmManager` + `BroadcastReceiver`): Seçilen etkinlik/mekan için zamanlanmış hatırlatıcı bildirimi (`NotificationCompat.BigTextStyle`) gönderir.
   - `LocationProviderStateReceiver` (`BroadcastReceiver`): GPS sağlayıcısının açılıp kapanma durumunu dinamik olarak dinler.
8. **Ekran Döndürme (Rotation) Dayanıklılığı:**
   - Hiçbir ekranda yön kilidi kullanılmamıştır. `ExploreViewModel` (`ViewModel` + `LiveData`), `onSaveInstanceState` ve `NestedScrollView` sayesinde ekran yatay/dikey çevrildiğinde harita merkezi, seçili pin, filtreler, açık diyaloglar ve form verileri kaybolmaz.

---

## 2. Mimari Yapı ve Veritabanı Şeması (SQLite)

Veri katmanı derste işlenen Hafta 9 `SQLiteOpenHelper` mimarisine (`CityGuideDbSchema`, `CityGuideDatabaseHelper`, `CursorWrapper`, `CityGuideRepository`) birebir uygun tasarlanmıştır:

- **`users` Tablosu:** `_id`, `username` (UNIQUE), `password`, `full_name`, `bio`, `created_at`
- **`places` Tablosu:** `_id`, `title`, `category`, `description`, `address`, `working_hours`, `latitude`, `longitude`, `image_uri`, `created_by_user_id` (FK), `created_at`
- **`reviews` Tablosu:** `_id`, `place_id` (FK, CASCADE), `user_id` (FK, CASCADE), `rating` (1..5), `comment`, `created_at`
- **`saved_places` Tablosu:** `(user_id, place_id)` birleşik birincil anahtar (Composite PK) ve `saved_at`

---

## 3. Paket ve Kaynak Kod Özeti

- `tr.edu.ege.bornovasehirrehberi.model`
  - `PlaceCategory.kt`: 5 kategori ve her birine özel harita pini, rozet ikonu ve kapak görseli tanımları.
  - `Models.kt`: `User`, `Place` (GPS mesafe hesaplayıcılı) ve `Review` veri sınıfları.
- `tr.edu.ege.bornovasehirrehberi.data`
  - `CityGuideDbSchema.kt`: Veritabanı tablo ve sütun sabitleri.
  - `CityGuideDatabaseHelper.kt`: `SQLiteOpenHelper` tablo oluşturma ve yabancı anahtar yapılandırması.
  - `CursorWrappers.kt`: `UserCursorWrapper`, `PlaceCursorWrapper`, `ReviewCursorWrapper`.
  - `BornovaSeedData.kt`: 3 demo kullanıcı, 10 Bornova/Ege Kampüs mekanı, 12 yorum ve örnek favoriler.
  - `CityGuideRepository.kt`: `ContentValues` ve SQL `JOIN` sorgularıyla tüm CRUD işlemleri.
  - `SessionManager.kt`: `SharedPreferences` oturum ve son konum yöneticisi.
- `tr.edu.ege.bornovasehirrehberi.util`
  - `LocationHelper.kt`: `FusedLocationProviderClient` + `LocationManager` hibrit GPS yöneticisi.
  - `IntentHelper.kt`: Google Maps yol tarifi ve harici uygulama paylaşım örtülü intent'leri.
  - `PlaceImageLoader.kt`: Bellek dostu (`inSampleSize`) galeri fotoğrafı yükleyici.
- `tr.edu.ege.bornovasehirrehberi.service`
  - `NearbyDiscoveryService.kt`: Ön plan keşif servisi (`ForegroundService`).
  - `EventReminderReceiver.kt`: `AlarmManager` zamanlayıcısı ve bildirim yayın alıcısı.
  - `LocationProviderStateReceiver.kt`: GPS durum değişikliği yayın alıcısı.
- `tr.edu.ege.bornovasehirrehberi.ui`
  - `AuthActivity.kt`, `MainActivity.kt`, `ExploreMapFragment.kt`, `NearbyListFragment.kt`, `PlaceDetailActivity.kt`, `AddPlaceActivity.kt`, `SavedPlacesFragment.kt`
  - `adapter/PlaceAdapter.kt`, `adapter/ReviewAdapter.kt`
  - `dialog/ReminderDialogFragment.kt`, `dialog/DeletePlaceDialogFragment.kt`
  - `viewmodel/ExploreViewModel.kt`

---

## 4. Uygulama Ekran Görüntüleri

*(Android Studio Emülatöründe uygulamayı çalıştırıp aşağıdaki 6 ekranın ekran görüntüsünü bu bölüme ekleyiniz:)*

1. **Giriş ve Kayıt Ekranı (`AuthActivity`)** — Demo kullanıcı çipleri ve kayıt sekmesi.
2. **Keşfet Harita Ekranı (`ExploreMapFragment`)** — Bornova üzerinde farklı renkli kategori pinleri, üst filtre çipleri ve alt özet kartı.
3. **Yakındakiler Liste Ekranı (`NearbyListFragment`)** — Mesafeye ve puana göre sıralı `RecyclerView` kartları.
4. **Mekan Detay ve Yorum Ekranı (`PlaceDetailActivity`)** — Yol Tarifi Al, Paylaş, Hatırlatıcı Kur ve 1–5 yıldız yorum listesi.
5. **Yeni Mekan Ekleme Ekranı (`AddPlaceActivity`)** — Etkileşimli konum seçici harita ve fotoğraf yükleme alanı.
6. **Kaydedilenler ve Profil Ekranı (`SavedPlacesFragment`)** — Çevrimdışı favoriler, eklenen mekanları düzenleme/silme ve Ön Plan Servisi anahtarı.
