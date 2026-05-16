# 📁 ALTOMEDIA — PhoneSet Play Store Release Package

> **Paket lengkap untuk upload PhoneSet ke Google Play Store**  
> Versi: 1.1.0 | Package: com.altomedia.phoneset | Build: 5 Mei 2026

---

## 📂 STRUKTUR FOLDER

```
ALTOMEDIA/
├── 📖 README.md                        ← File ini
├── ✅ RELEASE_CHECKLIST.md             ← Checklist sebelum upload
├── 🚀 PANDUAN_UPLOAD_PLAYSTORE.md      ← Tutorial lengkap step-by-step
│
├── 🎨 graphics/                        ← Semua aset visual Play Store
│   ├── icon_512x512.png                ← App icon (512×512, Play Store hi-res)
│   ├── feature_graphic_1024x500.png    ← Feature graphic banner (1024×500)
│   ├── screenshot_1_login.png          ← Screenshot: Login screen
│   ├── screenshot_2_dashboard.png      ← Screenshot: Dashboard aktif
│   ├── screenshot_3_gps.png            ← Screenshot: GPS tracking
│   ├── screenshot_4_camera.png         ← Screenshot: Remote camera
│   ├── screenshot_5_sms.png            ← Screenshot: SMS monitoring
│   └── screenshot_6_controls.png       ← Screenshot: Panel kontrol
│
├── 📝 store_listing/                   ← Metadata teks untuk Play Store
│   ├── metadata_indonesia.txt          ← Deskripsi & info (Bahasa Indonesia)
│   └── metadata_english.txt            ← Description & info (English)
│
├── ⚖️ legal/                           ← Dokumen hukum
│   ├── privacy_policy.html             ← Kebijakan Privasi (host di server Anda)
│   └── terms_of_service.html           ← Syarat & Ketentuan
│
└── 🔐 keystore/                        ← Info SHA & keystore (JANGAN share)
    └── SHA_FINGERPRINTS.md             ← SHA-1, SHA-256, panduan Firebase
```

---

## 🚀 CARA CEPAT MULAI

### 1. Siapkan URL Legal
Host file berikut di server Anda:
- `legal/privacy_policy.html` → `https://altomedia.id/phoneset/privacy`
- `legal/terms_of_service.html` → `https://altomedia.id/phoneset/terms`

### 2. Buka Play Console
https://play.google.com/console → Buat app baru

### 3. Ikuti Tutorial
Buka `PANDUAN_UPLOAD_PLAYSTORE.md` untuk panduan lengkap step-by-step

### 4. Cek Sebelum Submit
Gunakan `RELEASE_CHECKLIST.md` untuk memastikan tidak ada yang terlewat

---

## 📦 FILE RILIS (ada di folder panel)

| File | Ukuran | Keterangan |
|------|--------|------------|
| `phoneset.apk` | ~4.9 MB | APK untuk sideload/testing |
| `phoneset.aab` | ~5.1 MB | **AAB untuk upload ke Play Store** |
| `phoneset-android.zip` | ~529 KB | Source code zip |

> **Gunakan `.aab` untuk Play Store** (bukan `.apk`)

---

## 🔑 INFO TEKNIS PENTING

```
Package:      com.altomedia.phoneset
Version:      1.1.0 (code: 2)
SHA-1:        A6:A7:3D:74:38:B0:F0:39:0E:E3:0D:BE:09:D2:D8:E8:1B:2D:FB:CE
SHA-256:      77:71:EC:94:0F:77:DC:F7:BF:42:24:97:01:FE:92:7B:F6:FA:03:F2:DE:F0:F3:81:C7:63:8E:C4:24:B5:29:90
Firebase:     altomedia-8f793
AdMob App:    ca-app-pub-6881903056221433~8626101684
Keystore:     phoneset-android/app/phoneset.jks (pw: altomedia2024)
```

---

## ⚠️ CATATAN PENTING

1. **Privacy Policy WAJIB** di-host di URL yang aktif sebelum submit
2. **SHA dari Play App Signing** (setelah upload pertama) harus didaftarkan ke Firebase
3. **Izin sensitif** (BACKGROUND_LOCATION, MANAGE_EXTERNAL_STORAGE) memerlukan form justifikasi di Play Console
4. **AdMob** sudah aktif — pastikan akun AdMob terhubung dengan Play Console
5. **Keystore** (`phoneset.jks`) jangan pernah di-upload ke repository publik

---

*© 2026 Altomedia — PhoneSet Anti-Theft Protection*
