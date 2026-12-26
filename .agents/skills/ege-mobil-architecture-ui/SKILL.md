---
name: ege-mobil-architecture-ui
description: >-
  Ege Üniversitesi Bilgisayar Mühendisliği Mobil Programlama (Hafta 1-7) UI,
  Activity/Fragment yaşam döngüsü, ekran döndürme dayanıklılığı, ConstraintLayout,
  RecyclerView, DialogFragment ve Kotlin mimari kuralları. Android ekranları ve
  widget'ları geliştirirken bu skill'i kullan.
---

# Ege Mobil Programlama: Mimari, Yaşam Döngüsü ve Zengin UI (Hafta 1-7)

Bu skill, Doç. Dr. Özgün Yılmaz'ın Mobil Programlama dersinin ilk 7 haftasındaki slaytları, örnek projeleri (`GeoQuiz`, `CriminalIntent`) ve proje değerlendirme kriterlerini temel alır.

## Zorunlu Proje Kriterleri

1. **En Az 5 Ekran**: `AuthActivity`, `ExploreMapFragment`, `NearbyListFragment`, `SavedPlacesFragment`, `PlaceDetailActivity`, `AddPlaceActivity`.
2. **Ekran Döndürme Dayanıklılığı**: `screenOrientation` kilitlenmez; `onSaveInstanceState` ve `ViewModel` ile harita merkezi, seçili pin, arama/kategori filtreleri ve form durumları korunur.
3. **RecyclerView Zorunluluğu**: Özel `Adapter` ve `ViewHolder` ile yorumlar, yakındaki mekanlar ve kaydedilen/eklenen noktalar listelenir.
4. **Widget Çeşitliliği & DialogFragment**: `ConstraintLayout`, `MaterialCardView`, `ChipGroup`, `SearchView`, `RatingBar`, `BottomNavigationView`, `FloatingActionButton`, `TabLayout`, `SwitchMaterial` ve `DialogFragment` kullanılır.
5. **Detaylı Türkçe Yorumlar**: Her sınıf ve kritik metot üzerinde ilgili ders haftasını belirten Türkçe açıklamalar yer alır.