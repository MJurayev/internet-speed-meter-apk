# Internet Tezligi

Android uchun internet tezligi va trafik statistikasi ilovasi.

## Imkoniyatlar

- **Status bar bildirishnomasi** — chap tomonda mayda matn bilan ↓ yuklash va ↑ yuborish tezligi har soniyada yangilanadi.
- **Bugungi statistika** — kunlik yuklab olingan / yuborilgan / jami MB.
- **Kunlik tarix** — oxirgi 30 kun.
- **Oylik tarix** — oxirgi 12 oy.
- **90 kun avtomatik tozalash** — eski yozuvlar yo'qotiladi (DB kichik bo'ladi).
- **Boot da avtomatik ishga tushish** — telefon yoqilganda servis ishga tushadi.

## Texnik tafsilotlar

- Min Android: **7.0 (API 24)**.
- Til: **Kotlin** + **Jetpack Compose** + **Room** (KSP).
- Tezlik o'lchash: `TrafficStats.getTotalRxBytes()` / `getTotalTxBytes()` har 1s.
- Servis: `LifecycleService` + `FOREGROUND_SERVICE_TYPE_DATA_SYNC`.

## Build qilish

1. **Android Studio** (Iguana yoki yangiroq) bilan loyihani oching: `File → Open` → `internet speed meter` jildini tanlang.
2. Birinchi sinx Gradle wrapper'ni va kerakli SDK'larni avtomatik yuklab oladi (Internet kerak).
3. **Build → Make Project** xato bermasligi kerak.
4. APK yasash: **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
   - Yasalgan fayl: `app/build/outputs/apk/debug/app-debug.apk`.
5. Telefonga o'rnatish:
   - USB orqali: `Run → Run 'app'`.
   - Yoki APK'ni telefonga ko'chirib, file manager orqali ochib o'rnating (Settings → "Install unknown apps" ruxsat berilgan bo'lishi kerak).

## Ishga tushgandan keyin

- Birinchi marta ochilganda ilova **bildirishnoma ruxsati** so'raydi (Android 13+ uchun). Ruxsat bering — aks holda status bar'da tezlik ko'rinmaydi.
- Bildirishnoma "Ongoing" turida — uni surib o'chira olmaysiz (bu xato emas, bu maqsadli).
- Statistika yangilanishi uchun internetdan biror narsa yuklab olib ko'ring — keyin ilovaga qayting.

## Cheklov: "SIM yonida ko'rsatish"

Stock (root'siz) Android'da uchinchi tomon ilovalar status bar'ning **o'ng tomoniga** (SIM/signal/batareya yonida) hech narsa qo'sha olmaydi — bu joy faqat tizim ilovalari uchun. Shuning uchun bu ilova **chap tomonda**, oddiy notification icon sifatida tezlikni ko'rsatadi — bu standart yondashuv (*Internet Speed Meter Lite* va boshqalar shu usulda ishlaydi).

Agar haqiqatan SIM yonida ko'rsatmoqchi bo'lsangiz — telefon **root** qilingan bo'lishi va `SystemUI` o'zgartirilishi kerak (Xposed modul yoki maxsus ROM).

## Loyiha tuzilishi

```
app/src/main/
├── AndroidManifest.xml
├── java/uz/mansur/speedmeter/
│   ├── SpeedMeterApp.kt           # Application
│   ├── MainActivity.kt            # Compose entry
│   ├── service/
│   │   ├── SpeedMeterService.kt   # Foreground service + notification
│   │   └── BootReceiver.kt        # Boot auto-start
│   ├── data/
│   │   ├── AppDatabase.kt         # Room DB
│   │   ├── UsageDao.kt            # Queries
│   │   ├── UsageEntity.kt         # Daily row
│   │   └── UsageRepository.kt
│   ├── ui/
│   │   ├── HomeScreen.kt          # Compose UI
│   │   ├── StatsViewModel.kt
│   │   └── theme/...
│   └── util/Formatters.kt         # B/KB/MB/GB formatter
└── res/
    ├── values/strings.xml         # O'zbekcha matnlar
    ├── drawable/ic_speed.xml      # Status bar icon
    └── ...
```

## Sozlash / kengaytirish

- Yangilanish chastotasini o'zgartirish: `SpeedMeterService.TICK_MS` (default 1000ms).
- Saqlash davomiyligini o'zgartirish: `SpeedMeterService.RETENTION_DAYS` (default 90).
- Bildirishnoma rangini o'zgartirish: `SpeedMeterService.buildNotification` ichidagi `setColor`.
