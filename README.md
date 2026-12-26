# Floating Apps

Android app (Android 8.0+) na may floating bubble para sa mga paborito mong app.

## Features
- Loading screen
- Pumili kung aling apps ang nasa floating panel
- Overlay ng FPS, RAM, battery % at temperatura
- Themes: Dark, Light, Neon, Purple
- Laki at opacity ng bubble

## Paano kunin ang APK
1. I-upload ang lahat ng files sa isang GitHub repo (kasama ang `.github` folder).
2. Buksan ang **Actions** tab at hintayin ang **Build APK**.
3. I-download ang **FloatingApps-apk**, i-unzip, at i-install ang APK.

## Shizuku (kailangan para sa floating windows at real-time FPS)
1. I-install ang Shizuku at i-start ito gamit ang Wireless debugging (Android 11+).
2. Sa app, i-tap ang **Floating windows and real FPS** at pindutin ang Allow.
3. I-tap ulit para i-enable ang floating windows, tapos i-restart ang phone.
4. Pagkatapos ng restart, i-start ulit ang Shizuku.

Binabago nito ang dalawang system settings: `enable_freeform_support` at
`force_resizable_activities`. Para ibalik, itakda ang mga ito sa 0.

## Mga limitasyon
- Depende sa phone kung gagana ang freeform windows.
- Kung bukas na ang app, isara muna ito sa Recents bago i-float.
- Kung walang Shizuku, "Screen Hz" lang ang lalabas sa halip na FPS.
