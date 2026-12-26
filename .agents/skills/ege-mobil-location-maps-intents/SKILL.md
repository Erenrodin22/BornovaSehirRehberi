---
name: ege-mobil-location-maps-intents
description: >-
  Ege Üniversitesi Mobil Programlama Konum Servisleri (GPS / FusedLocation /
  LocationManager), OSMDroid harita ve kategori bazlı özel pinler, haritadan
  nokta seçimi ve Örtülü Intent (Google Maps yol tarifi, mekan paylaşımı,
  fotoğraf seçimi) uygulama kuralları.
---

# Ege Mobil Programlama: GPS Konum, Harita ve Örtülü Intent'ler (Hafta 3, 10 & Konum Rehberi)

1. **`LocationHelper`**: `FusedLocationProviderClient` ve `LocationManager` (`GPS_PROVIDER` / `NETWORK_PROVIDER`) birlikte kullanılır; izin verilmezse Ege Üniversitesi Kampüsü merkez alınır.
2. **OSMDroid Harita**: Kategorilere göre (`KAFE`, `CALISMA_ALANI`, `KONSER`, `SERGI`, `KULTUR_PARK`) özel renkli ikonlu pinler, alt özet kartı ve haritaya dokunarak konum seçimi (`MapEventsOverlay`).
3. **Örtülü Intent'ler**: `google.navigation:` / `geo:` ile Google Maps yol tarifi, `Intent.ACTION_SEND` + `Intent.createChooser` ile harici uygulamalara paylaşım ve `ACTION_OPEN_DOCUMENT` ile fotoğraf seçimi.