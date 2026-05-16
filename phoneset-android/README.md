# PhoneSet Android App

Anti-theft Android application yang sinkron sepenuhnya dengan Firebase dan panel kontrol PhoneSet.

## Firebase Project
- **Project ID**: altomedia-8f793
- **Database URL**: https://altomedia-8f793-default-rtdb.asia-southeast1.firebasedatabase.app
- **Package**: com.altomedia.phoneset

## Cara Build APK

### Opsi 1: GitHub Actions (Otomatis)
1. Upload folder ini ke repository GitHub
2. GitHub Actions akan otomatis build APK
3. Download APK dari tab "Actions" → "Artifacts"

### Opsi 2: Android Studio (Manual)
1. Buka folder ini di Android Studio
2. Tunggu Gradle sync selesai
3. Build → Generate Signed APK (atau Build → Build APK for debug)

### Opsi 3: Command Line
```bash
chmod +x gradlew
./gradlew assembleDebug
# APK ada di: app/build/outputs/apk/debug/app-debug.apk
```

## Cara Pakai APK

1. Install APK di perangkat Android target
2. Buka aplikasi PhoneSet
3. Masukkan **email** dan **PIN** yang sama seperti saat daftar di panel kontrol
4. Setujui semua izin yang diminta
5. Aktifkan "Device Administrator" saat diminta
6. Perangkat sekarang terhubung ke panel kontrol

## Sinkronisasi Data

APK secara otomatis menyinkronkan ke Firebase:

| Data | Lokasi Firebase |
|------|-----------------|
| Info perangkat | `phoneset/users/{uid}/devices/{id}/info` |
| Kontak | `phoneset/users/{uid}/devices/{id}/contacts` |
| SMS | `phoneset/users/{uid}/devices/{id}/sms` |
| Log Panggilan | `phoneset/users/{uid}/devices/{id}/calls` |
| Galeri | `phoneset/users/{uid}/devices/{id}/gallery` |
| File | `phoneset/users/{uid}/devices/{id}/files` |
| Lokasi GPS | `phoneset/users/{uid}/devices/{id}/location` |
| Hasil Kamera | `phoneset/users/{uid}/devices/{id}/camera_results` |

## Perintah dari Panel Kontrol

Panel kontrol menulis perintah ke `commands/`, APK membaca dan mengeksekusi:

| Perintah | Fungsi |
|----------|--------|
| `camera` | Foto kamera depan/belakang |
| `screen/lock` | Kunci layar |
| `screen/on` | Nyalakan layar |
| `send_sms` | Kirim SMS dari perangkat |
| `delete_contact` | Hapus kontak |
| `delete_sms` | Hapus SMS |
| `delete_gallery` | Hapus foto/video |
| `request_file` | Upload file ke Firebase Storage |
| `backup` | Sinkronisasi ulang semua data |
| `ringtone` | Mainkan alarm (max 60 detik) |
| `wipe` | Hapus semua data perangkat |

## Izin yang Diperlukan

- Kontak, SMS, Log Panggilan
- Lokasi (termasuk background)
- Kamera
- Penyimpanan
- Admin Perangkat (untuk kunci layar & hapus data)
