# PhoneSet — Informasi Keystore & SHA Fingerprint

## Detail Keystore

| Field | Value |
|-------|-------|
| File Keystore | `app/phoneset.jks` |
| Store Password | `altomedia2024` |
| Key Alias | `phoneset` |
| Key Password | `altomedia2024` |
| Algorithm | RSA 2048-bit |
| Validity | 5 Mei 2026 — 20 September 2053 |
| Common Name | Altomedia |
| Organization | Altomedia |
| Location | Jakarta, DKI Jakarta, ID |
| Serial Number | b988af5ad3ee853c |

---

## SHA Fingerprints (Release Keystore)

### SHA-1
```
A6:A7:3D:74:38:B0:F0:39:0E:E3:0D:BE:09:D2:D8:E8:1B:2D:FB:CE
```

### SHA-256
```
77:71:EC:94:0F:77:DC:F7:BF:42:24:97:01:FE:92:7B:F6:FA:03:F2:DE:F0:F3:81:C7:63:8E:C4:24:B5:29:90
```

---

## Cara Mendaftarkan SHA ke Firebase Console

1. Buka [Firebase Console](https://console.firebase.google.com)
2. Pilih project **altomedia-8f793**
3. Klik ⚙️ **Project Settings**
4. Scroll ke bagian **Your apps** → pilih Android app
5. Klik **Add fingerprint**
6. Masukkan SHA-1: `A6:A7:3D:74:38:B0:F0:39:0E:E3:0D:BE:09:D2:D8:E8:1B:2D:FB:CE`
7. Klik **Save**
8. (Opsional) Tambahkan juga SHA-256

---

## Cara Mendapatkan SHA dari Play Console (setelah upload ke Play Store)

Setelah AAB pertama diupload ke Play Console, Google Play akan mengelola kunci signing (Play App Signing). Anda perlu:

1. Buka [Play Console](https://play.google.com/console)
2. Pilih app → **Setup → App signing**
3. Salin **SHA-1 certificate fingerprint** (App signing key certificate)
4. Daftarkan SHA baru ini ke Firebase Console

> ⚠️ **Penting:** Jika menggunakan Play App Signing, SHA dari Play Console berbeda dari SHA keystore lokal. Daftarkan **keduanya** ke Firebase!

---

## Cara Re-generate SHA dari Keystore (Command)

```bash
keytool -list -v \
  -keystore app/phoneset.jks \
  -alias phoneset \
  -storepass altomedia2024 \
  -keypass altomedia2024
```

---

## App Info untuk Play Console

| Field | Value |
|-------|-------|
| Package Name | `com.altomedia.phoneset` |
| Version Code | 2 |
| Version Name | 1.1.0 |
| Min SDK | 26 (Android 8.0 Oreo) |
| Target SDK | 34 (Android 14) |
| Compile SDK | 34 |

---

*Simpan file ini dengan aman. Jangan upload keystore ke repository publik.*
