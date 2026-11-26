# 📺 Live TV App untuk MiTV

Aplikasi Live TV Android untuk Smart TV (MiTV/Android TV) dengan ribuan channel IPTV dari seluruh dunia.

## ✨ Fitur
- **Tampilan seperti referensi**: Sidebar kategori kiri + Grid channel kanan
- **Indonesia di urutan pertama** dalam kategori Negara
- **Multi-kategori**: Negara, Sports, Movies, Berita, Hiburan, Musik, Anak-anak
- **Sub-kategori Sports**: Football/Soccer, Badminton, Boxing, Basketball, MotoGP/F1, dll
- **Sub-kategori Movies**: HBO, Cinemax, Disney, Fox Movies, Hallmark, dll
- **Source IPTV**: [iptv-org.github.io](https://iptv-org.github.io/iptv/index.m3u) (ribuan channel gratis)
- **Player**: ExoPlayer (HLS/M3U8 support)
- **Remote-friendly**: Navigasi D-pad TV remote

## 📋 Kategori Channel

### 🌏 Negara (Urutan Prioritas)
1. 🇮🇩 **Indonesia** (paling atas)
2. 🇰🇷 **Korea**
3. 🇲🇾 **Malaysia**
4. 🇯🇵 **Japan**
5. 🇹🇭 Thailand
6. 🇵🇭 Philippines
7. 🇸🇬 Singapore
8. 🇮🇳 India
9. 🇨🇳 China
10. 🇺🇸 USA
11. 🇬🇧 UK
12. 🇸🇦 Saudi Arabia

### ⚽ Sports
- All Sports
- Football/Soccer
- Badminton
- Boxing
- Basketball
- Tennis
- MotoGP/F1
- Cricket

### 🎬 Movies
- All Movies
- HBO
- Cinemax
- Netflix
- Disney
- Fox Movies
- Hallmark

### 📺 Lainnya
- Berita (News)
- Hiburan (Entertainment)
- Musik (Music)
- Anak-anak (Kids)
- Dokumenter

## 🔨 Cara Build APK

### Metode 1: Otomatis (PowerShell Script)
```powershell
# Buka PowerShell sebagai Administrator
Set-ExecutionPolicy -Scope Process Bypass
.\BUILD_LIVETV_APK.ps1
```
Script akan otomatis:
- Install Java 17 (via winget)
- Install Android SDK
- Build APK
- Install ke MiTV via ADB

### Metode 2: Android Studio
1. Install [Android Studio](https://developer.android.com/studio)
2. Buka folder `LiveTVApp`
3. Tunggu Gradle sync
4. `Build → Build Bundle(s)/APK(s) → Build APK(s)`
5. APK ada di `app/build/outputs/apk/debug/`

### Metode 3: GitHub Actions (Cloud Build)
1. Upload folder `LiveTVApp` ke GitHub repository
2. Push ke branch `main`
3. Download APK dari tab `Actions → Artifacts`

## 📱 Install ke MiTV

### Aktifkan ADB di MiTV
1. **Pengaturan** → **Info perangkat** → tekan **Build Number** 7 kali → Developer Mode aktif
2. **Pengaturan** → **Developer Options** → **ADB Debugging** = ON
3. **Developer Options** → **Network debugging** = ON
4. Catat IP Address MiTV: **Pengaturan** → **Status jaringan**

### Install APK via ADB
```bash
# Hubungkan ke MiTV (ganti dengan IP MiTV Anda)
adb connect 192.168.1.XXX:5555

# Install APK
adb install -r app/build/outputs/apk/debug/app-debug.apk

# Atau install langsung via USB
adb install -r app-debug.apk
```

### Install via USB Flash Drive
1. Copy `app-debug.apk` ke USB flash drive
2. Colok ke MiTV
3. Buka file manager MiTV
4. Pilih file APK → Install

## 🛠️ Teknologi
- **Language**: Kotlin
- **Player**: Media3 ExoPlayer
- **Network**: OkHttp + Coroutines
- **Image**: Glide
- **UI**: RecyclerView + Custom Adapter
- **Target**: Android 5.0+ (API 21+), Android TV

## 📡 Source IPTV
- Semua channel dari [iptv-org](https://github.com/iptv-org/iptv) (open source, gratis)
- Channel diload secara real-time dari internet
- Beberapa channel mungkin offline karena sumber yang berubah

---
*Dibuat dengan ❤️ untuk MiTV*
