---
name: ege-mobil-services-alarms-broadcasts
description: >-
  Ege Üniversitesi Mobil Programlama Hafta 12-14 konuları: ForegroundService,
  AlarmManager ile bildirimli etkinlik hatırlatıcı ve BroadcastReceiver
  uygulama kuralları. Arka plan servisi, bildirim ve yayın alıcı eklerken kullan.
---

# Ege Mobil Programlama: Servisler, AlarmManager ve BroadcastReceiver (Hafta 12-14)

1. **`NearbyDiscoveryService` (Hafta 12)**: Yakındaki yüksek puanlı mekan/etkinlik sayısını kalıcı bildirimle gösteren `ForegroundService`.
2. **`EventReminderScheduler` & `EventReminderReceiver` (Hafta 13)**: `AlarmManager` + `PendingIntent` + `NotificationCompat.Builder` ile etkinlik/ziyaret hatırlatıcı.
3. **`LocationProviderStateReceiver` (Hafta 14)**: GPS durum değişikliklerini dinleyen dinamik `BroadcastReceiver`.