# Kelas Manager

<p align="center">
  <img src="app/src/main/res/drawable/logo.png" width="150" alt="Kelas Manager Logo">
</p>

Aplikasi Android untuk manajemen kelas dan mahasiswa, dibangun dengan **Jetpack Compose** dan **SQLite**. Aplikasi ini merupakan pemenuhan dari tugas perkuliahan Mobile Programming.

---

## 📌 Informasi Tugas
- **Mata Kuliah:** Mobile Programmer Semester 6
- **Dosen Pengampu:** Muhammad Ikhwan Bayu Handono
- **Tugas:** Pertemuan 15

---

## 🌟 Fitur Utama
- **CRUD Penuh:** Tambah, baca, perbarui, dan hapus data siswa.
- **Pencarian Real-Time:** Filter siswa berdasarkan Nama atau NIM.
- **Validasi Input:** Form input dilindungi dari input kosong dan IPK di luar batas (0.0 - 4.0).
- **Statistik Cerdas:** Perhitungan otomatis jumlah siswa, rata-rata IPK, dan siswa aktif.
- **UI Modern & Responsif:** Dibangun secara deklaratif menggunakan Jetpack Compose dengan arsitektur coroutines untuk operasi non-blocking.
- **Aman dari Injeksi SQL:** Semua *query* database dirancang dengan `ContentValues` dan *parameterized queries*.

## 🛠 Teknologi yang Digunakan
- **Kotlin** (Versi 2.0.0+)
- **Jetpack Compose** (Material 3)
- **SQLiteOpenHelper**
- **Coroutines** (Kotlinx)

## 🚀 Cara Menjalankan Aplikasi
1. Buka proyek ini menggunakan Android Studio versi terbaru.
2. Tunggu proses **Gradle Sync** hingga selesai.
3. Jalankan aplikasi menggunakan emulator (API 24+) atau *device* fisik dengan menekan tombol **Run (▶️)**.

---

## 📸 Screenshots

Berikut adalah pratinjau tampilan aplikasi:

<p align="center">
  <img src="screenshots/main_screen.png" width="300" alt="Halaman Utama">
  &nbsp;&nbsp;&nbsp;&nbsp;
  <img src="screenshots/form_dialog.png" width="300" alt="Form Tambah/Edit">
</p>

