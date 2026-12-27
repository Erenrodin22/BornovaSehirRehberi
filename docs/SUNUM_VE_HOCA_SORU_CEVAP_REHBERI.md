# 🎓 Sunum Akışı ve Hoca Soru-Cevap Çalışma Rehberi
**(28 Aralık 2026 Pazartesi — Bilgisayar Başında Proje Kontrolü İçin)**

Bu rehber, **Doç. Dr. Özgün Yılmaz**'ın bilgisayar başında yapacağı proje kontrolünde hem uygulamayı 3–4 dakikada eksiksiz göstermeniz hem de grup üyelerine tek tek sorabileceği teknik sorulara net cevap vermeniz için hazırlanmıştır.

---

## 1. Kontrol Sırasında 4 Dakikalık Canlı Sunum Sırası

1. **Giriş Ekranı (`AuthActivity`):**
   - *"Hocam hızlı kontrol için hazır demo hesap çipleri ekledik, ayrıca yeni kayıt da olunabiliyor"* diyerek **`Eren (eren / 1234)`** çipine tıklayın.
2. **Keşfet Harita (`ExploreMapFragment`):**
   - Bornova ve Ege Üniversitesi Kampüsü üzerindeki **5 farklı kategorinin farklı renk ve semboldeki pinlerini** gösterin.
   - Üstteki **kategori çiplerinden** `Çalışma Alanı` veya `Kafe` seçip filtrelemeyi ve arama çubuğuna `"Kütüphane"` yazmayı gösterin.
   - Bir pine tıklayıp alttaki **Özet Bilgi Kartının** güncellendiğini gösterin; **cihazı/emülatörü yan çevirin (Ctrl+Left/Right)** ve harita merkezinin/seçili pinin kaybolmadığını gösterin!
3. **Detay, Google Maps, Paylaşım ve AlarmManager (`PlaceDetailActivity`):**
   - Özet karta tıklayıp detay ekranını açın.
   - **"Yol Tarifi Al (Google Maps)"** butonuna basarak örtülü intent ile Google Maps'in tetiklendiğini gösterin.
   - **"Paylaş"** butonuna basarak `Intent.ACTION_SEND` paylaşım menüsünü gösterin.
   - **"Hatırlatıcı Kur" -> "10 Saniye Sonra (Canlı Sunum Demosu)"** seçin; 10 saniye sonra üstten düşen bildirime tıklayıp tekrar mekana gittiğini gösterin (Hafta 6 `DialogFragment` + Hafta 13 `AlarmManager` + Hafta 14 `BroadcastReceiver`!).
   - Yıldız verip yeni yorum ekleyin; ortalamanın ve `RecyclerView` listesinin anında güncellendiğini gösterin.
4. **Yeni Mekan Ekleme (`AddPlaceActivity`):**
   - Haritadaki **`+`** butonuna basın. Mini haritaya dokunarak veya **"Mevcut Konumumu Kullan"** diyerek koordinat seçin, fotoğraf/kategori seçip kaydedin.
5. **Yakındakiler (`NearbyListFragment`) & Kaydedilenler/Profil (`SavedPlacesFragment`):**
   - Alt menüden **Yakındakiler** sekmesine geçip mesafeye ve puana göre `RecyclerView` sıralamasını gösterin.
   - **Kaydedilenler** sekmesine geçip internet kapalıyken bile SQLite üzerinden çevrimdışı favorilerin açıldığını, **Eklediğim Noktalar** sekmesinden kendi eklediğiniz mekanı düzenleyip/silebildiğinizi ve **Ön Plan Keşif Servisi (`ForegroundService`)** anahtarını gösterin.

---

## 2. Hocanın Sorabileceği 12 Muhtemel Soru ve Net Cevapları

### Soru 1: "Ekran çevrildiğinde (rotation) uygulamanız neden sıfırlanmıyor, bunu nerede sağladınız?" (Hafta 2–6)
- **Cevap:** İki katmanlı koruma kullandık:
  1. `MainActivity` ve içindeki 3 Fragment ortak bir `ExploreViewModel` (`activityViewModels()`) paylaşıyor. Haritanın merkez koordinatı, zoom seviyesi, seçili pin ID'si, arama metni ve kategori filtresi `ViewModel` içinde tutulduğu için Activity yeniden oluşsa da bellekte korunuyor.
  2. Form ekranlarında (`AuthActivity`, `AddPlaceActivity`, `PlaceDetailActivity`) ve alt navigasyon sekme seçiminde `onSaveInstanceState(outState: Bundle)` kullanarak seçili koordinatı, fotoğraf URI'sini, aktif sekmeyi ve yıldız puanını `Bundle`'a kaydedip `onCreate` içinde geri yüklüyoruz. Ayrıca açık diyalogları `AlertDialog` yerine `DialogFragment` içine sardık.

### Soru 2: "Verileri nerede tutuyorsunuz? Çevrimdışı (offline) favoriler nasıl çalışıyor?" (Hafta 9)
- **Cevap:** Derste Hafta 9'da işlediğimiz `CriminalIntent` mimarisine uygun olarak yerel **SQLite** veritabanı (`SQLiteOpenHelper`) kullandık:
  - `CityGuideDbSchema.kt`: `users`, `places`, `reviews` ve `saved_places` tablo/sütun sabitlerini tutuyor.
  - `CityGuideDatabaseHelper.kt`: İlk kurulumda `onCreate` içinde 4 tabloyu oluşturup `BornovaSeedData` ile 3 hazır kullanıcıyı ve 10 Bornova mekanını yüklüyor.
  - `CursorWrappers.kt`: Sorgudan dönen `Cursor` satırlarını `PlaceCursorWrapper`, `ReviewCursorWrapper` ve `UserCursorWrapper` ile Kotlin `data class` nesnelerine dönüştürüyor.
  - `CityGuideRepository.kt`: Singleton (`getInstance`) yapısıyla `ContentValues` üzerinden ekleme/güncelleme/silme yapıyor. `saved_places` tablosu cihaz içindeki SQLite dosyasında durduğu için internet tamamen kapalıyken bile favoriler ve yorumlar çalışıyor.

### Soru 3: "Neden Google Maps SDK yerine OSMDroid kullandınız?"
- **Cevap:** Proje dokümanında *"Google Maps SDK (başka kütüphane de olabilir)"* belirtilmişti. Google Maps SDK bulut faturalandırma hesabı ve cihaza/SHA-1'e bağlı API anahtarı gerektiriyor; farklı bir bilgisayarda derlendiğinde haritanın gri görünme riski oluyor. **OSMDroid (OpenStreetMap)** açık kaynaklı olduğu için API anahtarı gerektirmeden her bilgisayarda doğrudan gerçek harita karolarını açıyor. Yol tarifi için ise örtülü intent ile doğrudan cihazdaki gerçek **Google Maps** uygulamasını çağırıyoruz.

### Soru 4: "GPS konumunu nasıl alıyorsunuz? İzin verilmezse ne oluyor?" (Konum Servisleri)
- **Cevap:** `LocationHelper.kt` içinde hem `ActivityResultContracts.RequestMultiplePermissions()` ile çalışma zamanında `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION` izni istiyoruz, hem de hibrit bir yapı kullanıyoruz: Önce `FusedLocationProviderClient.getCurrentLocation(...)` ile yüksek doğruluklu konum istiyoruz; cihazda Google Play Services yoksa Vogella rehberindeki gibi klasik `LocationManager` (`GPS_PROVIDER` ve `NETWORK_PROVIDER`) devreye giriyor. Kullanıcı izni reddederse uygulama çökmüyor, varsayılan merkez olarak Ege Üniversitesi Kampüsü (`38.4589, 27.2280`) seçiliyor.

### Soru 5: "İki nokta arasındaki mesafeyi nasıl hesapladınız?"
- **Cevap:** `Models.kt` içindeki `Place.distanceMetersFrom(userLat, userLng)` metodunda Android'in `Location.distanceBetween(...)` fonksiyonunu (ve birim testleri için Haversine küresel mesafe formülünü) kullandık; 1000 metrenin altını `"350 m"`, üstünü `"1.4 km"` şeklinde biçimlendiriyoruz.

### Soru 6: "Örtülü Intent (Implicit Intent) nerede kullandınız?" (Hafta 3 & Hafta 10)
- **Cevap:** Üç farklı yerde kullandık:
  1. `IntentHelper.sharePlaceExternally`: `Intent(Intent.ACTION_SEND)` (`type = "text/plain"`) ve `Intent.createChooser(...)` ile mekanın adını, puanını, adresini ve harita linkini WhatsApp, Mesajlar, E-posta gibi harici uygulamalara paylaşıyoruz.
  2. `IntentHelper.openGoogleMapsDirections`: `Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=$lat,$lng"))` ile Google Maps yol tarifini başlatıyoruz; Google Maps yüklü değilse `ActivityNotFoundException` yakalayıp `geo:` URI'sine düşüyoruz.
  3. `AddPlaceActivity`: `ActivityResultContracts.OpenDocument()` (`ACTION_OPEN_DOCUMENT`) ile sistem dosya/galeri seçicisinden fotoğraf seçiyoruz.

### Soru 7: "Açık (Explicit) Intent nerede kullandınız?" (Hafta 3)
- **Cevap:** Uygulama içi ekran geçişlerinde: `AuthActivity`'den `MainActivity`'ye geçerken, haritadaki özet karttan `PlaceDetailActivity.newIntent(context, placeId)` ile detay ekranına `placeId` extra'sı gönderirken ve `+` butonuyla `AddPlaceActivity`'yi başlatırken açık intent kullandık.

### Soru 8: "RecyclerView nasıl çalışıyor, neden ListView yerine RecyclerView kullandınız?" (Hafta 5 & 10)
- **Cevap:** `RecyclerView`, ekrandan kayıp çıkan satır görünümlerini yok etmek yerine `ViewHolder` nesneleri içinde geri dönüştürerek (recycle) bellek ve kaydırma performansı sağlar. Biz iki ayrı adaptör yazdık: mekan kartları için `PlaceAdapter` (`PlaceViewHolder`) ve detay ekranındaki yorumlar için `ReviewAdapter` (`ReviewViewHolder`). Düzen yöneticisi olarak da `LinearLayoutManager` kullandık.

### Soru 9: "Kategorilere göre farklı pin ikonlarını nasıl gösterdiniz?"
- **Cevap:** `PlaceCategory.kt` enum sınıfında 5 kategorinin her birine özel vektör pin kaynağı (`pin_cafe.xml`, `pin_study.xml`, `pin_concert.xml`, `pin_exhibition.xml`, `pin_park.xml`) tanımladık. `ExploreMapFragment.reloadPlacesAndPins()` içinde her mekan için OSMDroid `Marker` oluştururken `marker.icon = ContextCompat.getDrawable(requireContext(), place.category.pinRes)` ataması yapıyoruz.

### Soru 10: "DialogFragment neden kullandınız, normal AlertDialog açmakla farkı ne?" (Hafta 6)
- **Cevap:** Hafta 6'da işlediğimiz gibi düz `AlertDialog` ekran yan çevrildiğinde yok olur ve durumunu kaybeder. `ReminderDialogFragment` ve `DeletePlaceDialogFragment` sınıflarını `DialogFragment`'tan türettiğimiz için `FragmentManager` yaşam döngüsünü yönetiyor ve cihaz çevrilse bile diyalog ekranda kalıyor. Silme onayını da `setFragmentResult` ile üst Fragment'a iletiyoruz.

### Soru 11: "Son haftalarda işlediğimiz Service, AlarmManager ve BroadcastReceiver konularını kullandınız mı?" (Hafta 12–14)
- **Cevap:** Evet, üçünü de projeye entegre ettik:
  - **Hafta 12 (`ForegroundService`):** `NearbyDiscoveryService.kt`, Profil ekranındaki anahtarla açıldığında 1.5 km çevredeki aktif mekan sayısını bildirim kanalında (`startForeground`) canlı gösteriyor.
  - **Hafta 13 (`AlarmManager`):** `EventReminderScheduler`, seçilen süre sonunda tetiklenmek üzere `AlarmManager.setAndAllowWhileIdle` ve `PendingIntent.getBroadcast` kuruyor.
  - **Hafta 14 (`BroadcastReceiver`):** Hem alarm tetiklendiğinde bildirim basan manifest kayıtlı `EventReminderReceiver`, hem de harita açıkken GPS'in kapatılıp açılmasını dinleyen dinamik `LocationProviderStateReceiver` (`PROVIDERS_CHANGED_ACTION`) mevcut.

### Soru 12: "Grup üyeleri arasında iş bölümünü nasıl anlatabiliriz?"
- **3 Kişilik Dengeli İş Bölümü:**
  - **Eren Rodin (`05230000318`):** Harita entegrasyonu (`ExploreMapFragment`, dikey ve `layout-land` yatay sağ kare özet kart tasarımı), GPS hibrit konum servisi (`LocationHelper`), mekan ekleme/konum seçme ekranı (`AddPlaceActivity`) ve örtülü intent'ler (`IntentHelper`).
  - **Gökhan Tekin (`05230000387`):** SQLite veritabanı mimarisi (`CityGuideDbSchema`, `CityGuideDatabaseHelper`, `CursorWrappers`, `CityGuideRepository`), Bornova hazır verisi (`BornovaSeedData`) ve Giriş/Kayıt oturum katmanı (`AuthActivity`, `SessionManager`).
  - **Serhat Er (`05230000999`):** Detay, yorumlama ve mekan sahibi üç nokta yönetim ekranı (`PlaceDetailActivity`, `ReviewAdapter`), Yakındakiler & Kaydedilenler/Profil ekranları (`NearbyListFragment`, `SavedPlacesFragment`, `PlaceAdapter`) ve Servis/Alarm/Diyalog bileşenleri (`NearbyDiscoveryService`, `EventReminderReceiver`, `DialogFragment`'lar).
