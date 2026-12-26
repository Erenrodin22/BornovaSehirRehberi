---
name: ege-mobil-sqlite-offline
description: >-
  Ege Üniversitesi Mobil Programlama Hafta 9 yerel veri depolama, SQLiteOpenHelper,
  DbSchema, ContentValues, CursorWrapper, çevrimdışı favoriler ve İzmir/Bornova
  hazır seed verisi kuralları. Veritabanı, kullanıcı oturumu ve veri katmanı yazarken kullan.
---

# Ege Mobil Programlama: SQLite Veritabanı, Çevrimdışı Depolama ve Hazır Veri (Hafta 9)

1. **`CityGuideDbSchema`**: `UsersTable`, `PlacesTable`, `ReviewsTable`, `SavedPlacesTable` tablo ve sütun sabitleri.
2. **`CityGuideDatabaseHelper : SQLiteOpenHelper`**: Tablo kurulumu ve ilk açılışta Bornova / Ege Kampüs hazır kullanıcı, mekan, etkinlik ve yorumlarının eklenmesi.
3. **`CursorWrapper` Sınıfları**: `UserCursorWrapper`, `PlaceCursorWrapper`, `ReviewCursorWrapper`.
4. **`CityGuideRepository`**: `ContentValues` ile CRUD işlemleri ve çevrimdışı favori yönetimi.
5. **`SessionManager`**: `SharedPreferences` ile oturum yönetimi.