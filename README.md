# HealthCare Mobile — Aplikasi Android (`0140_HealthCareMobile`)

Klien Android untuk **HealthCare Mobile** (SRS `HealthCareMobile-SRS-0140`).
- **Nama / NIM**: Randi Rozikin (`20240140140`)
- **Stack**: **Kotlin 2.0.21**, **Jetpack Compose** + **Material 3** (tema Emerald / Teal-Mint), arsitektur **MVVM** (`UI`, `ViewModel`, `Repository`, `Data Source`), **Navigation Compose**, **Retrofit + OkHttp**, **kotlinx.serialization**.

---

## 1. Prasyarat

- **Android Studio Ladybug (2024.2)** atau lebih baru (JDK 17+).
- Emulator atau perangkat fisik Android 8.0 (API 26) atau lebih baru.
- Backend API (`0140_API_HealthCareMobile`) sudah berjalan di `http://localhost:3000` (atau URL Vercel produksi).

## 2. Cara Menjalankan

1. Jalankan backend terlebih dahulu (`npm install`, `npm run seed`, `npm run dev`).
2. Buka folder proyek ini di Android Studio → **File > Sync Project with Gradle Files**.
3. Pilih emulator lalu tekan **Run (▶)**. Default debug `API_BASE_URL` mengarah ke `http://10.0.2.2:3000/`.
4. Login dengan akun demo:
   - **Pasien**: `pasien@healthcare.local` / `Pasien12345`
   - **Dokter**: `budi.santoso@healthcare.local` / `Dokter12345`
   - **Admin**: `admin@healthcare.local` / `Admin12345`

Untuk terhubung ke API yang sudah di-deploy di **Vercel**, ubah `API_BASE_URL` di `app/build.gradle.kts` menjadi `https://<nama-project>.vercel.app/`.

## 3. Struktur Proyek

```text
app/src/main/java/com/example/healthcaremobile/
  HealthCareApp.kt                Application & AppContainer (wiring manual)
  MainActivity.kt                 Titik masuk, HealthCareTheme, AppNavGraph
  data/
    Models.kt                     DTO & wrapper ApiResponse<T>
    Api.kt                        Antarmuka Retrofit per modul
    Network.kt                    OkHttp + interceptor Bearer + TokenAuthenticator
    SessionStore.kt               Sesi terenkripsi AES-GCM (Android Keystore)
    Repositories.kt               Repository, AppResult, penanganan 401/403/409
    FileSaver.kt                  Unduh & buka berkas PDF/hasil pemeriksaan
  ui/
    theme/                        Color.kt, Type.kt (tabular numerals), Theme.kt
    components/                   DoctorCard, DateStripPicker, TimeSlotGrid, Shimmer, dll.
    auth/AuthScreens.kt           Login & Registrasi dengan validasi inline
    navigation/AppNavGraph.kt     Navigasi beranimasi & redirect otomatis sesuai role
    home/                         PatientHome, FindDoctorScreen, DoctorHome, AdminHome, ProfileTab
    booking/BookingScreen.kt      Profil dokter, kalender horizontal, slot jam, keluhan
    record/RecordScreens.kt       Form/detail rekam medis, inbox, unduh resep PDF
```

---

## 4. Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan aplikasi Android **HealthCare Mobile** (Pertemuan 9 – 16) berdasarkan riwayat `git commit`:

### 📅 Pertemuan 9
- **Inisialisasi Proyek & Konfigurasi Gradle** ( `c9c4ac1` , `16a1bd6` ): Setup proyek Android Studio, Version Catalog (`libs.versions.toml`), `.gitignore`, `app/build.gradle.kts` (`API_BASE_URL`), `AndroidManifest.xml`, `FileProvider`, dan `network_security_config.xml`.

### 📅 Pertemuan 10
- **Design System Emerald & Komponen UI Reusable** ( `858c74d` , `588c9a3` ): Implementasi palet warna Emerald / Teal-Mint (`#168F79`, `#1AA68C`, `#E6F4F0`, `#F7FAFA`) di `Color.kt`, tipografi tabular numerals di `Type.kt`, `HealthCareTheme` di `Theme.kt`, serta komponen reusable (`DoctorCard`, `DateStripPicker`, `TimeOfDaySelector`, `TimeSlotGrid`, `AppointmentStatusBadge`, `ShimmerBox`, `EmptyState`, `ErrorBanner`, `PatientBottomNavBar`) lengkap dengan `@Preview`.

### 📅 Pertemuan 11
- **Layer Data, Networking & Keamanan Token** ( `bf96827` , `af6d877` ): Pemodelan DTO `ApiResponse<T>` (`Models.kt`), antarmuka Retrofit (`Api.kt`), enkripsi sesi **AES-GCM** dengan Android Keystore (`SessionStore.kt`), interceptor Bearer & auto-refresh `TokenAuthenticator` (`Network.kt`), repository dengan penanganan error `401`/`403`/`409` (`Repositories.kt`), serta `FileSaver.kt` untuk penyimpanan lokal.

### 📅 Pertemuan 12
- **Autentikasi & Navigasi Berbasis Role** ( `7f697e2` , `a8129c3` ): Implementasi halaman Login & Registrasi dengan validasi input inline (`AuthScreens.kt`), serta `AppNavGraph.kt` dengan transisi layar halus (`fade` + `slide`) dan pengalihan otomatis ke Dashboard Pasien, Dokter, atau Admin berdasarkan role pengguna.

### 📅 Pertemuan 13
- **Dashboard Pasien, Pencarian Dokter & Profil** ( `7c46542` , `0a17d49` ): Pembuatan ViewModel berbasis `StateFlow` (`HomeViewModels.kt`), kartu janji temu & `ProfileTab` dengan header hijau melengkung dan metrik ringkas (`HomeCommon.kt`), `PatientHome.kt` (banner janji terdekat, kategori poliklinik horizontal, dokter populer, filter *Riwayat/Mendatang/Dibatalkan*), serta `FindDoctorScreen.kt` (grid ikon mint, search bar, filter chip).

### 📅 Pertemuan 14
- **Halaman Booking Konsultasi Interaktif** ( `a1df320` ): Implementasi `BookingScreen.kt` dengan ringkasan profil & biografi dokter, kalender horizontal 14 hari (`DateStripPicker`), segmented time-of-day (`Pagi/Siang/Sore`), grid slot jam interaktif/disabled (`TimeSlotGrid`), kolom keluhan, sticky bottom button konfirmasi, dan reload otomatis saat konflik slot (`409`).

### 📅 Pertemuan 15
- **Modul Rekam Medis, Resep Digital PDF & Unduhan** ( `5cdec91` ): Implementasi formulir rekam medis dokter, `RecordDetailScreen`, `RecordsInboxScreen`, unggah berkas pemeriksaan (PDF/JPG/PNG), dan unduh resep digital PDF ke penyimpanan lokal perangkat.

### 📅 Pertemuan 16
- **Dashboard Dokter, Admin & Master Data** ( `0959a27` ): Implementasi `DoctorHome.kt` (ringkasan status, konfirmasi janji, tombol isi rekam medis) dan `AdminHome.kt` (ringkasan klinik, pemantauan janji temu, manajemen dokter, poliklinik, dan pasien tanpa akses isi klinis rekam medis).

---

## 5. Status Build
- Build Android Studio (`healthcare-mobile-android`) telah berhasil diselesaikan tanpa error kompilasi.
