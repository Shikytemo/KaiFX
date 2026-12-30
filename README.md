# KaiFX — MLBB Hero Companion (V1)

Aplikasi Android **native Java** (tanpa WebView) untuk Mobile Legends: Bang Bang.
Package: `com.kaifx` · Version `V1` (versionCode 13) · minSdk 32 · targetSdk 36.
UI **silver-black premium**, logo KaiFX, komunitas `https://t.me/kaifxid`.

Semua fitur **Pro aktif default**: tanpa billing, tanpa iklan, tanpa Play Services, tanpa WebView.

## Kelebihan

- **Pro default** — semua fitur terbuka sejak instal, tidak ada paywall, subscribe, atau iklan.
- **Native Java** — bukan WebView; UI, overlay, dan OCR berjalan langsung di Android.
- **Offline-first** — data hero, skin, emote, item, emblem, dan combo tersedia di perangkat; Cloud Sync memperbarui dari endpoint OTA.
- **Ringan & hemat** — tanpa SDK iklan/Play Services, `extractNativeLibs=false`, `.so` uncompressed + 16 KB aligned, signature scheme v3.
- **Universal** — mendukung 4 arsitektur: `arm64-v8a`, `armeabi-v7a`, `x86`, `x86_64` (APK terpisah per ABI atau satu APK universal).
- **Overlay in-game** — Floating Assistant bisa dibuka di atas game untuk melihat counter, combo, build, dan emblem.
- **Update OTA** — cek versi terbaru langsung dari aplikasi (Settings → Check for Updates).

## Fitur Lengkap

### Hero Database
- 134 hero MLBB lengkap dengan foto, role, lane, tier, win rate, pick rate, ban rate, dan statistik dasar.
- Detail skill, **133 skill combo & skill guide**, strong/weak matchup, partner terbaik, dan link story resmi.
- Pencarian & filter role/lane, tampilan statistik dan ranking hero.

### Skin Suite
- **1.352 skin** hero dengan filter rarity.
- Active Injected Skins (pasang / lepas / reset stok), model scale 0.8x–1.4x.
- WALK FX dan Skin VFX Graphics Quality: FPS BOOST / BALANCED / RICH FX / MAX ULTRA.
- Backup, repair, dan import profil; Mini-Patch Shield.
- **Auto-Hide for MLBB** — sembunyikan KaiFX dari Recents dan keluar background otomatis saat membuka MLBB.
- **Turbo Inject Mode** — engine paralel 8-core dan RAM cache cepat untuk injeksi lebih responsif.
- **Radiant Kit / Legend Battle HUD** — HUD pertempuran kustom dan efek joystick.

### Cosmetics
- **671 battle emote & emoji**, **136 recall effect**, **31 tower skin & statue**.
- Custom Emote Creator (gambar + audio).
- Pasang / aktifkan / reset kapan saja.

### Equipment & Emblem
- **105 equipment entries** dengan tag & counter.
- **7 emblem set** dan **26 talent**, TALENT SETUP lengkap.
- Counter Item Build 6 slot sesuai hero musuh.
- Rekomendasi build, emblem, dan talent otomatis untuk matchup terpilih.

### Draft, Counter & Assistant
- **Draft Assistant** — pilih hero sendiri + draft musuh (hingga 5 hero), dapatkan rekomendasi build, emblem, talent, dan combo.
- **Manual Matchup** dan **Auto Detect** — pengenalan draft on-device (SMART DRAFT SCAN) untuk mendeteksi hero lawan dari layar.
- **Counter Item Build** dan **Best Partner for Your Hero**.
- **Floating Assistant** — Assistant Sidebar & Assistant Menu di atas game: Counters, Combos, Counter Build, Emblem.
- **ON-DEVICE RECOGNITION** — scan draft langsung di perangkat.

### Cloud, Data & Lainnya
- **Cloud Vault / Cloud Sync** — sinkronisasi data hero & patch dari endpoint OTA, dengan cache offline.
- **MLBB Resources Repair** — perbaiki resource game yang bermasalah.
- **Performance Mode**, **Appearance** (Light / Dark / System), **Notifications**, **Check for Updates**.
- **ADB Pairing Helper / Service**.
- **Community & Support** — Feedback, Privacy & Data Sources, About.

## Data & Konten (aktual)

| Konten | Jumlah |
| --- | --- |
| Hero | 134 |
| Skill combo & guide | 133 |
| Equipment | 105 |
| Emblem set | 7 |
| Talent | 26 |
| Skin | 1.352 |
| Battle emote & emoji | 671 |
| Recall effect | 136 |
| Tower skin & statue | 31 |
| Slot draft musuh | 5 |
| Slot counter item build | 6 |

Ranked data • Rone Arena community API. Peringkat & matchup dihitung dari data komunitas.

## Arsitektur & Kompatibilitas

| APK | ABI | Ukuran |
| --- | --- | --- |
| `KaiFX-V1-arm64-v8a.apk` | ARM64 (mayoritas HP modern) | ~45 MB |
| `KaiFX-V1-armeabi-v7a.apk` | ARM 32-bit | ~35 MB |
| `KaiFX-V1-x86.apk` | x86 32-bit (emulator) | ~52 MB |
| `KaiFX-V1-x86_64.apk` | x86 64-bit (emulator) | ~53 MB |
| `KaiFX-V1-universal.apk` | Semua ABI (Release) | ~161 MB |

Library native: ONNX Runtime 1.32.0 untuk semua ABI. Library guard native hanya tersedia untuk `arm64-v8a`; di ABI lain aplikasi otomatis fallback (tanpa crash).
Semua `.so` disimpan uncompressed dan 16 KB aligned (`extractNativeLibs="false"`), signature scheme v3.

## OTA

Endpoint metadata: `https://raw.githubusercontent.com/Shikytemo/KaiFX-OTA/main/ota.json`
APK universal: `https://github.com/Shikytemo/KaiFX-OTA/releases/download/v1/KaiFX-V1-universal.apk`

## Checksum APK (SHA-256)

```text
a596361bc6231e82452848036ee4667511c3514cfa93a0021350ed61dddf0d6c  KaiFX-V1-arm64-v8a.apk
e8ffa4e31a993fb65088fb2fc24205504e07c4fd4090378fff818863cad8a318  KaiFX-V1-armeabi-v7a.apk
b5be40c9aef4cdb938cddd63000b74bf6abbb9a75e2a6b67e24c88326271a4da  KaiFX-V1-x86.apk
ca8669c8735c17adf281ecd72ae15362fe9990d3a14d603b28b34673851d6984  KaiFX-V1-x86_64.apk
25b0a60f0e8f22cdd37012750786f7b0cad9fe21a12629135ebb89c3c77d0731  KaiFX-V1-universal.apk
```

## Instalasi

Download APK per-ABI dari [Releases v1](https://github.com/Shikytemo/KaiFX/releases/tag/v1) atau universal dari [KaiFX-OTA](https://github.com/Shikytemo/KaiFX-OTA/releases/tag/v1).

Package `com.kaifx` independen, bisa terpasang berdampingan dengan aplikasi lain.

```bash
# pilih sesuai arsitektur perangkat
adb install KaiFX-V1-arm64-v8a.apk
# atau universal
adb install KaiFX-V1-universal.apk
```

## Build

Proyek apktool (`project/work_kaifx`) dibangun ulang dengan:

```bash
cd project
apktool b work_kaifx -o ../dist/KaiFX-V1-unsigned.apk
cd ../tools
python3 zipalign_fix.py ../dist/KaiFX-V1-unsigned.apk ../dist/KaiFX-V1-aligned.apk
java -jar apksigner.jar sign --ks kaifx_signing.keystore --ks-pass pass:android \
  --ks-key-alias kaifx --out ../dist/KaiFX-V1-arm64-v8a.apk ../dist/KaiFX-V1-aligned.apk
```
