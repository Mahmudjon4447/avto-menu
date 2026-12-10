# Avto Menyu — BYD DiLink uchun o'zbekcha launcher

Katta tugmalar: YouTube, Yandex Navigator, Yandex Music, Yandex Xaritalar, Alisa, Barcha ilovalar, Sozlamalar.
Tepada soat va sana.

## 1. Avval rasmiy ilovalarni o'rnating
- YouTube — APKMirror (com.google.android.youtube)
- Yandex Navigator, Yandex Xaritalar, Yandex Music — RuStore yoki Yandex rasmiy sayti

## 2. APK yig'ish (kompyuterda)
1. Android Studio'ni o'rnating (developer.android.com/studio).
2. File → Open → shu "DiLinkLauncher" papkasini tanlang. Gradle sync tugashini kuting.
3. Build → Build App Bundle(s) / APK(s) → Build APK(s).
4. Tayyor fayl: app/build/outputs/apk/debug/app-debug.apk

## 3. Mashinaga o'rnatish
APK'ni FAT32 fleshkaga yozing → mashinada fayl menejeri orqali oching → o'rnating.
Ilovalar ro'yxatida "Avto Menyu" paydo bo'ladi.

## O'zgartirish
Plitkalar MainActivity.kt ichidagi `tiles` ro'yxatida. Yangi ilova qo'shish uchun
paket nomini yozing, masalan: Tile("Telegram", "#229ED9", listOf("org.telegram.messenger"))
