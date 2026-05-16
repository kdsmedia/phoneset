# 🚀 PANDUAN LENGKAP UPLOAD PHONESET KE GOOGLE PLAY STORE

> **Pengembang:** Altomedia  
> **Aplikasi:** PhoneSet Anti-Theft Protection  
> **Package:** `com.altomedia.phoneset`  
> **Versi:** 1.1.0 (versionCode 2)

---

## 📋 PRASYARAT SEBELUM MULAI

Sebelum upload ke Play Store, pastikan Anda memiliki:

- [ ] Akun Google Play Console (biaya pendaftaran $25 sekali bayar)
- [ ] File `phoneset.aab` (Android App Bundle) — ada di folder panel
- [ ] Semua aset grafis (ada di folder `ALTOMEDIA/graphics/`)
- [ ] URL Kebijakan Privasi yang sudah live
- [ ] Email support aktif

---

## 🔗 STEP 1 — BUAT AKUN GOOGLE PLAY CONSOLE

1. Buka **https://play.google.com/console**
2. Klik **"Get started"** → Login dengan akun Google
3. Bayar biaya registrasi **$25 USD** (sekali seumur hidup)
4. Isi profil pengembang:
   - **Account type:** Individual atau Organization
   - **Developer name:** `Altomedia`
   - **Contact email:** `support@altomedia.id`
   - **Website:** `https://altomedia.id`
5. Tunggu verifikasi (biasanya 1-2 hari)

---

## 📱 STEP 2 — BUAT APLIKASI BARU

1. Di dashboard Play Console, klik **"Create app"**
2. Isi form:
   - **App name:** `PhoneSet - Anti Theft Guard`
   - **Default language:** `Indonesian - Bahasa Indonesia`
   - **App or game:** `App`
   - **Free or paid:** `Free`
3. Centang semua pernyataan kepatuhan
4. Klik **"Create app"**

---

## 📝 STEP 3 — ISI INFORMASI TOKO (STORE LISTING)

### A. Detail Utama
Navigasi ke **Grow → Store presence → Main store listing**

**Nama aplikasi (30 karakter max):**
```
PhoneSet - Anti Theft Guard
```

**Deskripsi singkat (80 karakter max):**
```
Lindungi Android Anda dari pencurian dengan kontrol penuh via panel web.
```

**Deskripsi lengkap (4000 karakter max):**
→ Salin dari file `store_listing/metadata_indonesia.txt`

### B. Upload Grafis

| Aset | Spesifikasi | File |
|------|-------------|------|
| App icon | 512×512 PNG, max 1MB | `graphics/icon_512x512.png` |
| Feature graphic | 1024×500 PNG/JPG | `graphics/feature_graphic_1024x500.png` |
| Phone screenshot 1 | min 320px, max 3840px, 9:16 | `graphics/screenshot_1_login.png` |
| Phone screenshot 2 | min 320px, max 3840px, 9:16 | `graphics/screenshot_2_dashboard.png` |
| Phone screenshot 3 | min 320px, max 3840px, 9:16 | `graphics/screenshot_3_gps.png` |
| Phone screenshot 4 | min 320px, max 3840px, 9:16 | `graphics/screenshot_4_camera.png` |
| Phone screenshot 5 | min 320px, max 3840px, 9:16 | `graphics/screenshot_5_sms.png` |
| Phone screenshot 6 | min 320px, max 3840px, 9:16 | `graphics/screenshot_6_controls.png` |

> **Cara upload:** Klik area upload → pilih file dari komputer Anda

### C. Kategorisasi
- **App category:** `Tools`
- **Tags:** `security`, `anti-theft`, `phone tracker`

### D. Informasi Kontak
- **Email:** `support@altomedia.id`
- **Website:** `https://altomedia.id`
- **Privacy Policy URL:** `https://altomedia.id/phoneset/privacy`

---

## ⚙️ STEP 4 — KONFIGURASI APLIKASI

### A. App Content (Policy → App content)

#### 1. Privacy Policy
- Masukkan URL: `https://altomedia.id/phoneset/privacy`
- (Host file `legal/privacy_policy.html` di server/hosting Anda)

#### 2. Ads Declaration
- Pilih **"Yes, my app contains ads"** (karena menggunakan AdMob)

#### 3. Content Rating
Klik **"Start questionnaire"**, isi sesuai:
- Category: **Utility / Productivity**
- Pertanyaan kekerasan: **Tidak ada**
- Berbagi lokasi pengguna: **Ya** (untuk GPS tracking)
- Data yang dikumpulkan: **Ya** (SMS, kontak, lokasi, kamera)
- Hasil: **Mature 16+** (kemungkinan)

#### 4. Target Audience
- **Target age:** 18 and over
- Jangan pilih children (karena mengakses data sensitif)

#### 5. News App Declaration
- Pilih **"No"**

#### 6. Data Safety
Isi form Data Safety secara lengkap:

| Data | Dikumpulkan | Dibagikan | Tujuan |
|------|-------------|-----------|--------|
| Location (precise) | Ya | Tidak | App functionality |
| SMS messages | Ya | Tidak | App functionality |
| Contacts | Ya | Tidak | App functionality |
| Call logs | Ya | Tidak | App functionality |
| Photos & videos | Ya | Tidak | App functionality |
| Audio files | Ya | Tidak | App functionality |
| Files | Ya | Tidak | App functionality |
| Device/other IDs | Ya | Tidak | Analytics |
| Email address | Ya | Tidak | Account management |

---

## 📦 STEP 5 — SETUP PLAY APP SIGNING

1. Navigasi ke **Setup → App signing**
2. Play Console akan **otomatis mengelola kunci signing** Anda
3. Upload keystore existing untuk migrasi:
   - Klik **"Export and upload a key from Java keystore"**
   - Jalankan perintah ini di terminal:

```bash
java -jar pepk.jar \
  --keystore=app/phoneset.jks \
  --alias=phoneset \
  --output=output.zip \
  --include-cert \
  --rsa-aes-encryption \
  --encryption-key-path=<PATH_TO_ENCRYPTION_KEY>
```

4. Upload file `output.zip` yang dihasilkan
5. Setelah upload, catat **SHA-1 baru dari Play App Signing Certificate**
6. Daftarkan SHA-1 baru tersebut ke Firebase Console!

> ⚠️ **Penting:** SHA di Play Console berbeda dari SHA keystore lokal. Daftarkan keduanya ke Firebase!

---

## 🚀 STEP 6 — UPLOAD AAB (RELEASE)

### A. Buat Release Baru
1. Navigasi ke **Release → Production**
2. Klik **"Create new release"**
3. Di bagian **"App bundles"**, klik **"Upload"**
4. Pilih file: `phoneset.aab` (ada di folder panel, ukuran ~5.1MB)
5. Tunggu proses upload dan processing

### B. Release Notes
Isi catatan rilis (What's new):

**Bahasa Indonesia:**
```
Versi 1.1.0
• Integrasi AdMob (banner dan iklan rewarded)
• Izin aplikasi diperlengkap untuk keamanan maksimal
• Tambah fitur Zona Bahaya (Wipe dengan konfirmasi ganda)
• Tombol Stop Nada/Alarm di panel
• Peningkatan stabilitas dan performa
• UI login diperbarui
```

**English (default):**
```
Version 1.1.0
• AdMob integration (banner and rewarded ads)
• Comprehensive app permissions for maximum security
• Added Danger Zone feature (Wipe with double confirmation)
• Stop Ringtone/Alarm button in control panel
• Stability and performance improvements
• Updated login UI
```

### C. Review Release
1. Klik **"Review release"**
2. Periksa semua warning dan error
3. Jika ada error, perbaiki dan upload ulang AAB
4. Klik **"Start rollout to Production"**

---

## ✅ STEP 7 — REVIEW OLEH GOOGLE

Setelah submit, Google akan melakukan review:
- **Waktu review:** Biasanya 1-3 hari kerja
- **Status email:** Anda akan dapat email notifikasi
- **Kemungkinan penolakan:** Aplikasi keamanan/monitoring lebih ketat diawasi

### Jika Ditolak — Alasan Umum & Solusi:

| Alasan Penolakan | Solusi |
|-----------------|--------|
| Privacy policy tidak memadai | Perbarui privacy policy, tambahkan detail lebih |
| Missing prominent disclosure | Tambahkan dialog info saat pertama install |
| Permissions tidak sesuai | Jelaskan setiap permission di Data Safety |
| Deceptive behavior | Pastikan nama/deskripsi tidak menyesatkan |

### Prominent Disclosure (Wajib untuk Permission Sensitif!)
Google **mewajibkan** notifikasi jelas kepada pengguna bahwa app mengakses:
- Lokasi latar belakang
- Kamera
- Mikrofon
- SMS
- Kontak

Tambahkan dialog saat pertama kali buka app:
```
"PhoneSet memerlukan akses ke [lokasi, kamera, SMS, kontak, mikrofon] untuk fitur 
keamanan anti-pencurian. Data hanya diakses oleh Anda melalui panel kontrol 
yang terenkripsi. Dengan melanjutkan, Anda menyetujui Kebijakan Privasi kami."
```

---

## 🔥 STEP 8 — DAFTARKAN SHA KE FIREBASE

Setelah aplikasi live di Play Store:

1. Buka [Firebase Console](https://console.firebase.google.com) → project **altomedia-8f793**
2. ⚙️ Project Settings → Your apps → Android app
3. Klik **"Add fingerprint"**

**Daftarkan 2 SHA:**

**SHA-1 (Keystore Lokal — untuk debug/development):**
```
A6:A7:3D:74:38:B0:F0:39:0E:E3:0D:BE:09:D2:D8:E8:1B:2D:FB:CE
```

**SHA-1 (Play App Signing — untuk production):**
→ Ambil dari Play Console → Setup → App signing → "App signing key certificate"

---

## 📊 STEP 9 — MONITORING PASCA RILIS

Setelah aplikasi live, pantau:

1. **Play Console → Android Vitals** — Crash rate, ANR, battery usage
2. **Play Console → Reviews** — Tanggapan pengguna
3. **Firebase Console → Crashlytics** — Error log
4. **Play Console → Statistics** — Download dan install rate
5. **AdMob Dashboard** — Revenue iklan

---

## 📋 INFORMASI TEKNIS LENGKAP

```
Package Name:     com.altomedia.phoneset
Version Code:     2
Version Name:     1.1.0
Min SDK:          26 (Android 8.0 Oreo)
Target SDK:       34 (Android 14)
Compile SDK:      34
Build Type:       Release (signed)
Keystore:         app/phoneset.jks
Key Alias:        phoneset
SHA-1:            A6:A7:3D:74:38:B0:F0:39:0E:E3:0D:BE:09:D2:D8:E8:1B:2D:FB:CE
SHA-256:          77:71:EC:94:0F:77:DC:F7:BF:42:24:97:01:FE:92:7B:F6:FA:03:F2:DE:F0:F3:81:C7:63:8E:C4:24:B5:29:90
Firebase Project: altomedia-8f793
DB URL:           https://altomedia-8f793-default-rtdb.asia-southeast1.firebasedatabase.app
AdMob App ID:     ca-app-pub-6881903056221433~8626101684
```

---

*Dibuat oleh Altomedia — 5 Mei 2026*
