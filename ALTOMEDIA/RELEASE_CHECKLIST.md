# ✅ PHONESET — RELEASE CHECKLIST PLAY STORE

> Centang setiap item sebelum submit ke Google Play

---

## 🔧 TEKNIS (APK / AAB)

- [ ] APK/AAB berhasil di-build tanpa error
- [ ] Signed dengan keystore release (`phoneset.jks`)
- [ ] `versionCode` di-increment dari versi sebelumnya
- [ ] `versionName` diperbarui (format: x.x.x)
- [ ] `minSdk = 26`, `targetSdk = 34`
- [ ] ProGuard/R8 minification aktif
- [ ] Tidak ada `debuggable = true` di release build
- [ ] `allowBackup = false` untuk keamanan data

**Build:**
```bash
cd phoneset-android
ANDROID_HOME=/home/runner/android-sdk bash gradlew assembleRelease bundleRelease --no-daemon
```

**File Output:**
- APK: `app/build/outputs/apk/release/app-release.apk` (≈4.9MB)
- AAB: `app/build/outputs/bundle/release/app-release.aab` (≈5.1MB)

---

## 📱 FIREBASE & BACKEND

- [ ] Firebase project aktif: `altomedia-8f793`
- [ ] Firebase Auth diaktifkan (Email/Password)
- [ ] Firebase Realtime Database rules sudah dikonfigurasi
- [ ] Firebase Storage rules sudah dikonfigurasi
- [ ] `google-services.json` sudah up-to-date di `app/`
- [ ] SHA-1 release keystore terdaftar di Firebase:
  `A6:A7:3D:74:38:B0:F0:39:0E:E3:0D:BE:09:D2:D8:E8:1B:2D:FB:CE`
- [ ] SHA-1 Play App Signing terdaftar di Firebase (setelah upload pertama ke Play)

---

## 🎨 ASET GRAFIS

- [ ] **App Icon** 512×512 PNG (`graphics/icon_512x512.png`) — max 1MB, tidak ada alpha
- [ ] **Feature Graphic** 1024×500 PNG/JPG (`graphics/feature_graphic_1024x500.png`)
- [ ] **Screenshot 1** — Login screen (`graphics/screenshot_1_login.png`)
- [ ] **Screenshot 2** — Dashboard aktif (`graphics/screenshot_2_dashboard.png`)
- [ ] **Screenshot 3** — GPS tracking (`graphics/screenshot_3_gps.png`)
- [ ] **Screenshot 4** — Remote camera (`graphics/screenshot_4_camera.png`)
- [ ] **Screenshot 5** — SMS monitoring (`graphics/screenshot_5_sms.png`)
- [ ] **Screenshot 6** — Remote controls (`graphics/screenshot_6_controls.png`)

> Minimal 2 screenshot diperlukan, maksimal 8 screenshot per device type

---

## 📝 STORE LISTING

- [ ] **Nama App** (≤30 karakter): `PhoneSet - Anti Theft Guard`
- [ ] **Deskripsi singkat** (≤80 karakter): sudah diisi
- [ ] **Deskripsi lengkap** (≤4000 karakter): sudah diisi (lihat `metadata_indonesia.txt`)
- [ ] **Kategori:** Tools
- [ ] **Tag:** security, anti-theft, GPS tracker
- [ ] **Email dukungan:** `support@altomedia.id`
- [ ] **Website:** `https://altomedia.id`
- [ ] **URL Kebijakan Privasi:** `https://altomedia.id/phoneset/privacy` (**WAJIB**)

---

## 📋 KEPATUHAN (POLICY COMPLIANCE)

- [ ] **Privacy Policy** sudah di-host dan accessible (URL aktif)
- [ ] **Terms of Service** sudah di-host
- [ ] **Data Safety Form** sudah diisi lengkap di Play Console
- [ ] **Content Rating** questionnaire sudah diselesaikan
- [ ] **Target Audience:** 18+ (bukan konten anak-anak)
- [ ] **Ads declaration:** Ya (menggunakan AdMob)
- [ ] **Prominent Disclosure** dialog sudah ada di app (untuk permission sensitif)
- [ ] Tidak ada izin `READ_CALL_LOG` tanpa justifikasi yang jelas
- [ ] Izin `MANAGE_EXTERNAL_STORAGE` membutuhkan justifikasi khusus di formulir
- [ ] Izin `BACKGROUND_LOCATION` membutuhkan form deklarasi khusus

---

## 🔐 KEAMANAN

- [ ] Tidak ada hardcoded credential/API key di source code
- [ ] Firebase API key di `google-services.json` (bukan di source code biasa)
- [ ] AdMob App ID di `AndroidManifest.xml` meta-data
- [ ] Keystore file TIDAK dicommit ke repository publik
- [ ] Tidak ada log sensitif di release build

---

## 🧪 TESTING SEBELUM RILIS

- [ ] Install APK di perangkat fisik (bukan emulator)
- [ ] Test login dengan akun Firebase yang valid
- [ ] Test semua permission diminta dengan benar
- [ ] Test fitur GPS tracking berfungsi
- [ ] Test kamera remote (foto depan & belakang)
- [ ] Test monitoring SMS dan kontak
- [ ] Test kunci layar dari panel
- [ ] Test iklan AdMob tampil (banner di login & main screen)
- [ ] Test rewarded ad setelah 10 menit
- [ ] Test pada Android 8.0 (minSdk) dan Android 14 (targetSdk)

---

## 📤 UPLOAD KE PLAY CONSOLE

- [ ] Buat release baru di **Production**
- [ ] Upload file `phoneset.aab`
- [ ] Isi release notes (Indonesia & English)
- [ ] Review warnings dan error
- [ ] Submit untuk review
- [ ] Tunggu email konfirmasi dari Google (1-3 hari kerja)

---

## 🎯 POST-RELEASE

- [ ] Pantau crash rate di Android Vitals
- [ ] Monitor review pengguna
- [ ] Catat SHA-1 dari Play App Signing
- [ ] Daftarkan SHA Play ke Firebase Console
- [ ] Test download dari Play Store di perangkat baru
- [ ] Aktifkan notifikasi Play Console untuk review baru

---

## 📊 INFO VERSI SAAT INI

| Field | Nilai |
|-------|-------|
| Version Code | 2 |
| Version Name | 1.1.0 |
| Build Date | 5 Mei 2026 |
| APK Size | ~4.9 MB |
| AAB Size | ~5.1 MB |
| Min Android | 8.0 (API 26) |
| Target Android | 14 (API 34) |

---

*Checklist ini dibuat oleh Altomedia untuk rilis PhoneSet v1.1.0*
