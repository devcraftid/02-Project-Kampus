<p align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher_round.webp" width="150" alt="VehiCare Logo">
</p>
<h1 align="center">VehiCare (Vehicle Reminder) 🚗🔧</h1>

<p align="center">
  <strong>VehiCare</strong> adalah aplikasi Android komprehensif yang dirancang untuk membantu pemilik kendaraan mengelola dan merawat kendaraan mereka dengan mudah. Aplikasi ini menyediakan fitur manajemen kendaraan, pengingat servis berkala, pengingat pajak, pencatatan BBM, serta pelacakan lokasi.
</p>

## 🌟 Fitur Utama

- 🚗 **Manajemen Kendaraan:** Tambahkan dan kelola profil berbagai kendaraan Anda (Mobil, Motor).
- 🛠️ **Pengingat Servis (Service Reminder):** Jangan pernah telat ganti oli atau servis rutin. Aplikasi memberikan notifikasi saat jadwal servis sudah dekat atau jarak tempuh telah tercapai.
- 📅 **Pengingat Pajak (Tax Reminder):** Catat dan dapatkan peringatan sebelum masa berlaku pajak tahunan atau pajak 5 tahunan (plat nomor) kendaraan Anda habis.
- ⛽ **Pencatatan BBM (Fuel Logging):** Pantau pengeluaran konsumsi bahan bakar kendaraan, hitung rata-rata konsumsi harian/bulanan.
- 📍 **Pelacakan Lokasi (Location Tracking):** Lacak posisi terkini kendaraan Anda menggunakan integrasi OpenStreetMap (OSMDroid) dengan dukungan *background location tracking*.
- 📱 **Widget Home Screen:** Pantau status kendaraan, seperti sisa waktu pajak dan servis langsung dari layar utama HP tanpa harus membuka aplikasi.
- 📊 **Skor Kesehatan Kendaraan:** Dapatkan penilaian otomatis berdasarkan riwayat perawatan dan rutinitas servis.
- 💾 **Backup & Restore Data:** Amankan data Anda dengan fitur pencadangan lokal atau awan (opsional).

## 📸 Cuplikan Aplikasi (Screenshots)

*(Tambahkan screenshot aplikasi di sini dengan meletakkan gambar di folder `screenshots` dan merujuknya seperti di bawah)*
<!-- <p align="center">
  <img src="screenshots/home.png" width="200">
  <img src="screenshots/service.png" width="200">
  <img src="screenshots/tax.png" width="200">
</p> -->

## 🛠️ Teknologi & Arsitektur

Aplikasi ini dibangun menggunakan bahasa pemrograman **Kotlin** dan mengimplementasikan arsitektur modern **MVVM** (Model-View-ViewModel) untuk memastikan kode yang bersih, mudah diuji (testable), dan mudah dikembangkan.

**Tech Stack yang digunakan:**
- **UI & Layouting:** XML dengan **ViewBinding** untuk manipulasi view yang aman.
- **Navigasi:** [Jetpack Navigation Component](https://developer.android.com/guide/navigation) (Single Activity Architecture).
- **State Management:** [ViewModel](https://developer.android.com/topic/libraries/architecture/viewmodel) & [LiveData](https://developer.android.com/topic/libraries/architecture/livedata).
- **Background Processing:** [WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager) untuk notifikasi pengingat terjadwal yang handal bahkan saat aplikasi ditutup.
- **Location Services:** [Google Play Services Location](https://developers.google.com/android/reference/com/google/android/gms/location/package-summary) (Fused Location Provider).
- **Maps / Peta:** [OSMDroid](https://github.com/osmdroid/osmdroid) (Alternatif Google Maps yang ringan, hemat baterai, dan open-source).
- **Data Parsing:** [Gson](https://github.com/google/gson) untuk serialisasi & deserialisasi JSON.

## 📋 Prasyarat (Requirements)

- **Android Studio:** Versi Ladybug atau terbaru (direkomendasikan)
- **Minimum SDK:** 24 (Android 7.0 Nougat)
- **Target SDK:** 37
- **JDK:** Java 17

## 🚀 Cara Menjalankan Project

1. Lakukan *clone* repository ini ke mesin lokal Anda melalui terminal:
   ```bash
   git clone https://github.com/devcraftid/VehiCare-Vehicle-Reminder--Aplikasi.git
   ```
2. Buka **Android Studio**.
3. Pilih **Open an existing Android Studio project** dan pilih folder `VehiCare-Vehicle-Reminder--Aplikasi` hasil *clone*.
4. Tunggu hingga proses sinkronisasi Gradle (download dependencies) selesai.
5. Klik tombol **Run** (segitiga hijau) atau tekan `Shift + F10` untuk menjalankan aplikasi di emulator atau *physical device* (HP Android Anda).

## 📱 Perizinan (Permissions)

Aplikasi ini membutuhkan beberapa perizinan (*permissions*) agar dapat berjalan dengan maksimal:
- `INTERNET` & `ACCESS_NETWORK_STATE`: Untuk memuat tile peta (OSMDroid).
- `POST_NOTIFICATIONS`: Untuk menampilkan notifikasi pengingat servis/pajak (wajib untuk Android 13+).
- `SCHEDULE_EXACT_ALARM`: Untuk menjadwalkan alarm notifikasi dengan presisi tinggi di waktu tertentu.
- `ACCESS_FINE_LOCATION` & `ACCESS_COARSE_LOCATION`: Untuk mendapatkan koordinat GPS kendaraan.
- `FOREGROUND_SERVICE` & `FOREGROUND_SERVICE_LOCATION`: Untuk menjalankan pelacakan lokasi secara *background* tanpa dihentikan sistem.

## 🤝 Kontribusi

Kontribusi selalu diterima! Jika Anda menemukan *bug* atau memiliki ide fitur baru:
1. *Fork* repository ini.
2. Buat *branch* fitur Anda (`git checkout -b fitur-keren`).
3. Lakukan *commit* perubahan Anda (`git commit -m 'Menambahkan fitur keren'`).
4. *Push* ke *branch* tersebut (`git push origin fitur-keren`).
5. Buka **Pull Request**.

---
<p align="center">
  <em>Dibuat dengan ❤️ untuk kemudahan mobilitas Anda.</em>
</p>
