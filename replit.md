# PhoneSet — Android Anti-Theft App + Web Control Panel

## Ringkasan Proyek
Aplikasi anti-theft Android yang membackup seluruh data perangkat ke Firebase Realtime Database dan mengizinkan pengelolaan penuh melalui web panel kontrol.

## Arsitektur

### 1. Web Panel Kontrol (`index.html`)
- Single-page app yang terhubung langsung ke Firebase
- Auth via Firebase Auth (email/password only — Google login dihapus)
- Membaca & menulis ke Firebase Realtime Database
- Fitur: Kontak, SMS, Galeri, File Manager, GPS, Kamera, Log Panggilan, Screenshot, Ringtone/Alarm, Screen Lock, Remote Wipe

### 2. Server Node.js (`server.js`)
- Express server di port 5000
- Melayani `index.html` di `/` dan `/panel`
- Melayani APK untuk download di `/panel/phoneset.apk`
- Proxy endpoint `/api/download` untuk menghindari CORS saat download dari Firebase Storage
- Health check di `/api/health`

### 3. Android APK (`phoneset.apk`)
- Package: `com.altomedia.phoneset`
- Min SDK: 26 (Android 8), Target SDK: 34 (Android 14)
- Signed dengan `phoneset.jks` (alias: `phoneset`, password: `altomedia2024`)
- Firebase DB: `https://altomedia-8f793-default-rtdb.asia-southeast1.firebasedatabase.app`

## Struktur Firebase Database
```
phoneset/
  users/{uid}/
    profile/
      name, email, createdAt, provider
    devices/{deviceId}/
      info/
        name, model, brand, android, battery, lastSeen, status, connected
      contacts/{contactId}/
        name, phone, email
      sms/{threadId}/
        address, lastDate, messages/{msgId}/{id,body,date,type}
      calls/{callId}/
        number, name, duration, date, type (string: incoming/outgoing/missed)
      gallery/{id}/
        id, name, type (image/video), size, date, uri, url (Firebase Storage)
      files/{safePath}/{fileId}/
        id, name, size, isDir, path, modified, url (Firebase Storage jika sudah diupload)
      location/
        lat, lng, accuracy, timestamp
      camera_results/{cmdId}/
        url, timestamp, camera (front/back)
      screenshots/{id}/
        url, timestamp
      commands/{cmdId}/
        type, value, status (pending/processing/done/error), timestamp
      backup_timestamp
```

## Alur Penggunaan
1. Pasang APK di perangkat Android
2. Login dengan akun Firebase yang sama dengan panel web
3. Izinkan semua permisi (kontak, SMS, telepon, lokasi, kamera, penyimpanan)
4. Aktifkan Device Admin saat diminta
5. Untuk Android 11+: izinkan akses ke semua file di Settings
6. Buka panel web, login, dan pilih perangkat

## Bug yang Diperbaiki

### Android APK
1. **Crash Android 14**: `startForeground()` kini menyertakan `ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC` pada Android 10+
2. **Tipe panggilan**: Dikonversi dari integer (1/2/3) ke string (`incoming`/`outgoing`/`missed`) agar cocok dengan panel
3. **Query SMS**: Perbaikan error handling dan limit yang benar (iterasi cursor, bukan LIMIT di sortOrder)
4. **Sinkronisasi galeri**: Pengecekan permission yang tepat untuk Android 13+ (`READ_MEDIA_IMAGES`/`READ_MEDIA_VIDEO`) vs lama (`READ_EXTERNAL_STORAGE`)
5. **Sinkronisasi file**: Cek `Environment.isExternalStorageManager()` di Android 11+ sebelum akses file
6. **SmsReceiver**: Dihapus `android:permission="android.permission.BROADCAST_SMS"` yang memblokir SMS broadcast
7. **LoginActivity**: Permission `ACCESS_BACKGROUND_LOCATION` diminta terpisah (wajib di Android 11+), `MANAGE_EXTERNAL_STORAGE` via Settings Intent untuk Android 11+
8. **syncContacts**: Ditambahkan permission check dan error handling
9. **Error handling**: Semua fungsi sync dibungkus try-catch
10. **Camera thread leak**: Setiap panggilan `takePhoto()` sekarang membuat `HandlerThread` unik dengan nama `camera_thread_{cmdId}` dan memanggil `quitSafely()` di semua path
11. **playRingtone() deprecated API**: Ganti `setAudioStreamType(STREAM_ALARM)` dengan `setAudioAttributes(AudioAttributes.USAGE_ALARM)`
12. **wakeScreen() wake lock**: Hapus `wl.release()` manual setelah `wl.acquire(3000L)` yang membatalkan wake sebelum layar menyala
13. **AndroidManifest.xml – SEMBUNYIKAN ikon**: Pindahkan LAUNCHER ke `activity-alias` `.LauncherAlias`
14. **MainActivity.kt – setIconVisible()**: Diperbarui untuk menarget `.LauncherAlias`
15. **GPS Looper crash**: `startLocationUpdates()` kini melewatkan `Looper.getMainLooper()` agar tidak crash dari IO coroutine thread
16. **GPS foreground service**: `startForeground()` kini menyertakan `FOREGROUND_SERVICE_TYPE_LOCATION` + tambah permission `FOREGROUND_SERVICE_LOCATION` di manifest
17. **File manager subfolder**: Perintah `sync_files` dikirim ke APK saat navigasi subfolder; `executeCommand()` menangani kasus `sync_files` untuk memanggil `syncFiles(path)`
18. **uploadFileToStorage path salah**: Perbaiki agar URL ditulis ke `files/$safePath/$targetId/url` menggunakan ID yang dikirim panel
19. **Battery optimization**: Tambah `requestBatteryExemption()` di `MainActivity.onCreate()` agar service tidak dibunuh Android

### Panel Web (index.html)
1. **Filter log panggilan**: Fungsi `normalizeCallType()` menangani baik tipe integer (data lama) maupun string (data baru)
2. **XSS di badan SMS**: Semua konten dari pengguna di-escape dengan `htmlEscape()` sebelum disisipkan ke `innerHTML`
3. **XSS di bubble SMS yang dikirim**: Input balasan pesan juga di-escape
4. **GPS state awal**: `loadGPS()` sekarang menampilkan placeholder informatif sebelum data masuk; jika tidak ada data memandu user untuk tekan Perbarui GPS
5. **File manager real-time**: `loadFiles()` pakai `attachDataListener` (real-time) bukan `once()` — folder langsung update tanpa refresh
6. **navigateFolder() sync**: Sekarang mengirim perintah `sync_files` ke APK secara silent sebelum menampilkan isi folder
7. **Galeri info bar**: Panel menampilkan berapa file sudah diupload vs total, dan petunjuk untuk file yang belum ada URL-nya

## Perintah dari Panel ke APK
Panel mengirim perintah ke Firebase yang dibaca oleh service di perangkat:
- `backup` — Sync semua data ke Firebase
- `camera` — Ambil foto via kamera depan/belakang
- `send_sms` — Kirim SMS ke nomor tertentu
- `get_location` — Update GPS sekarang
- `delete_contact/sms/gallery/call/file` — Hapus data
- `upload_gallery/request_file` — Upload file ke Firebase Storage
- `ring_mode` — Ubah mode dering (ring/vibrate/silent/alarm)
- `ringtone` — Putar/hentikan alarm
- `screen` — Kunci/nyalakan layar
- `wipe` — Factory reset perangkat

## Stack Teknologi
- **Android**: Kotlin, Firebase SDK, Camera2, FusedLocationProvider, Foreground Service
- **Panel**: Vanilla JS + Firebase Web SDK v9 compat
- **Server**: Node.js + Express

## Catatan Build
- APK: Debug build (signed sama dengan release, tidak ada minifikasi)
- Build command:
  ```
  export JAVA_HOME=/nix/store/0zjj9k6wz5hl4jizcfrkr0i4l8q45v51-zulu-ca-jdk-17.0.8.1
  export PATH=$JAVA_HOME/bin:/home/runner/android-sdk/cmdline-tools/latest/bin:$PATH
  export ANDROID_HOME=/home/runner/android-sdk
  cd phoneset-android && java -Xmx1024m -classpath gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain assembleDebug --no-daemon
  # Sign:
  apksigner sign --ks ../phoneset.jks --ks-pass pass:altomedia2024 --key-pass pass:altomedia2024 --out ../phoneset.apk app/build/outputs/apk/debug/app-debug.apk
  ```
- Android SDK: `/home/runner/android-sdk` (perlu install sdkmanager jika fresh environment)
- Java: Zulu JDK 17 (`/nix/store/0zjj9k6wz5hl4jizcfrkr0i4l8q45v51-zulu-ca-jdk-17.0.8.1`)
- Setup SDK (jika belum ada): `sdkmanager "platforms;android-34" "build-tools;34.0.0"`
