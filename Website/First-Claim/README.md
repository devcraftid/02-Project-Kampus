# First-Claim - Sistem Informasi Pengelolaan Data Klaim Kerusakan Paket

Sistem Informasi Pengelolaan Data Klaim dan Kerusakan Paket Berbasis Web pada **PT First Logistik Indonesia** (Gudang Operasional: Jl. Camat Pd. Aren No.25, Pd. Pucung, Kec. Pd. Aren, Kota Tangerang Selatan, Banten 15229).

---

## 🚀 Fitur Utama

- **2 Peran Operasional**:
  - **Publik / Kurir & Karyawan Lapangan**: Pelaporan barang rusak langsung dari hub/armada saat penemuan paket cacat/rusak.
  - **Admin Logistik**: Verifikasi foto investigasi, penentuan kelayakan klaim, penetapan nominal ganti rugi, dan penerbitan Berita Acara Kerusakan Barang (BAKB).
- **Dual Input Resi**:
  - Input ketik manual nomor resi (AWB).
  - Pemindaian barcode otomatis live kamera / unggah foto (`html5-qrcode`).
- **Dokumentasi Kerusakan**:
  - Jepret langsung via live camera smartphone/webcam.
  - Unggah foto dari galeri HP / file explorer dengan kompresi cerdas di sisi browser.
  - Fitur **Zoom In-Out Lightbox** (zoom 1x-4x, pan/drag, putar 90°, keyboard shortcut & touch support).
- **Penerbitan Dokumen Resmi**:
  - Cetak Berita Acara Kerusakan Barang (BAKB) format A4 standar beserta lampiran bukti foto fisik.
  - Cetak Laporan Rekapitulasi Klaim Bulanan & Ekspor CSV.
- **Penyimpanan Terpadu**:
  - Terhubung langsung dengan database **Supabase** secara real-time.
- **Tampilan Responsif Mobile-First**:
  - Dilengkapi *Bottom Navigation Bar* dan *Mobile Menu Drawer* untuk penggunaan kurir di lapangan.

---

## 🛠️ Teknologi yang Digunakan

- **Frontend**: React 19, Vite, Tailwind CSS
- **Icons**: Lucide React
- **Database & Backend**: Supabase (PostgreSQL, Realtime, REST API)
- **Scanner**: Html5-QRCode

---

## 📦 Panduan Instalasi & Menjalankan Proyek

1. **Clone repositori**:
   ```bash
   git clone https://github.com/devcraftid/First-Claim.git
   cd First-Claim
   ```

2. **Instal dependensi**:
   ```bash
   npm install
   ```

3. **Konfigurasi Environment**:
   Salin file `.env.example` menjadi `.env` dan masukkan kredensial Supabase Anda:
   ```bash
   cp .env.example .env
   ```
   Isi file `.env`:
   ```env
   VITE_SUPABASE_URL=https://your-project.supabase.co
   VITE_SUPABASE_ANON_KEY=your-anon-public-key
   ```

4. **Setup Database**:
   Jalankan query DDL yang terdapat pada file `supabase_schema.sql` di SQL Editor dashboard Supabase Anda.

5. **Jalankan aplikasi di mode lokal**:
   ```bash
   npm run dev
   ```

---

## 📄 Lisensi
Hak Cipta Dilindungi © 2026 PT First Logistik Indonesia.
