<div align="center">

# 02-Project-Kampus

**Kumpulan Proyek Perkuliahan, Praktikum, dan Tugas — Mobile (Android) & Web Engineering**

<p>
  <img src="https://img.shields.io/badge/Repository-02--Project--Kampus-0D1117?style=for-the-badge&logo=github&logoColor=white" alt="Repository" />
  <img src="https://img.shields.io/badge/Maintainer-devcraftid-1F6FEB?style=for-the-badge&logo=git&logoColor=white" alt="Maintainer" />
  <img src="https://img.shields.io/badge/Aplikasi-9_Projects-238636?style=for-the-badge&logo=android&logoColor=white" alt="Aplikasi" />
  <img src="https://img.shields.io/badge/Website-3_Tracks-8957E5?style=for-the-badge&logo=googlechrome&logoColor=white" alt="Website" />
</p>

<p>
  <img src="https://skillicons.dev/icons?i=kotlin,androidstudio,gradle,java,maven,php,mysql,react,nextjs,tailwind,vite,supabase,firebase,git" alt="Tech Stack" />
</p>

</div>

---

## Arsitektur & Peta Direktori

```mermaid
flowchart LR
    ROOT["02-Project-Kampus"] --> APP["Aplikasi/ (9 Projects)"]
    ROOT --> WEB["Website/ (3 Tracks)"]

    APP --> A1["CampusLife-Aplikasi"]
    APP --> A2["Kalkulator_Investasi-Aplikasi"]
    APP --> A3["KelasManager-Aplikasi"]
    APP --> A4["MusicVerse-Aplikasi"]
    APP --> A5["NusaPay-Aplikasi"]
    APP --> A6["SmartLife-Aplikasi"]
    APP --> A7["Timestime"]
    APP --> A8["UsahaCerdas-Aplikasi"]
    APP --> A9["VehiCare-Vehicle-Reminder--Aplikasi"]

    WEB --> W1["First-Claim/"]
    WEB --> W2["Pemrograman-Web2/ (Pert01 - Pert18, UTS)"]
    WEB --> W3["Pemrograman2/ (Pertemuan-01 - Pertemuan-17, UTS)"]
```

<details>
<summary><b>Struktur Lengkap Direktori Utama</b></summary>

```text
02-Project-Kampus/
├── README.md
├── Aplikasi/
│   ├── CampusLife-Aplikasi/                  # Pengingat & agenda mahasiswa (Room + ViewBinding)
│   ├── Kalkulator_Investasi-Aplikasi/        # Kalkulator investasi (Jetpack Compose)
│   ├── KelasManager-Aplikasi/                # Manajemen kelas & siswa (Jetpack Compose + SQLite)
│   ├── MusicVerse-Aplikasi/                  # Streaming musik (Jetpack Compose + Supabase)
│   ├── NusaPay-Aplikasi/                     # Dompet digital multi-module (Clean Architecture)
│   ├── SmartLife-Aplikasi/                   # Produktivitas, kesehatan & keuangan (Firebase)
│   ├── Timestime/                            # FL PROOF logistik (Android Compose + Web + Supabase)
│   ├── UsahaCerdas-Aplikasi/                 # Kasir POS & bisnis AI (Compose + Supabase)
│   └── VehiCare-Vehicle-Reminder--Aplikasi/  # Perawatan kendaraan (Android + Next.js)
└── Website/
    ├── First-Claim/                          # Sistem informasi klaim paket (React + Vite + Supabase)
    ├── Pemrograman-Web2/                     # Praktikum PHP & MySQL (Pert01 - Pert18 + UTS)
    └── Pemrograman2/                         # Praktikum Java Desktop, Servlet, JSP, MVC (01 - 17 + UTS)
```

</details>

---

## 1. Direktori `Aplikasi/`

Berisi **9 proyek aplikasi mobile Android** (Kotlin, Jetpack Compose / XML ViewBinding) beserta backend SQL/Supabase/Firebase dan companion web app.

### Ringkasan Proyek `Aplikasi/`

| Direktori | Stack Utama | Arsitektur / Database | Deskripsi Singkat |
| :--- | :--- | :--- | :--- |
| [CampusLife-Aplikasi](Aplikasi/CampusLife-Aplikasi/) | ![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white) ![Room](https://img.shields.io/badge/Room_DB-3DDC84?style=flat-square&logo=android&logoColor=black) | MVVM / Room SQLite | Pengingat cerdas & alarm jadwal kuliah mahasiswa |
| [Kalkulator_Investasi-Aplikasi](Aplikasi/Kalkulator_Investasi-Aplikasi/) | ![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white) ![Compose](https://img.shields.io/badge/Compose-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white) | Single Activity | Kalkulator simulasi investasi (Tugas Pertemuan 7) |
| [KelasManager-Aplikasi](Aplikasi/KelasManager-Aplikasi/) | ![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white) ![SQLite](https://img.shields.io/badge/SQLite-003B57?style=flat-square&logo=sqlite&logoColor=white) | Repository + SQLite | Manajemen data kelas dan mahasiswa |
| [MusicVerse-Aplikasi](Aplikasi/MusicVerse-Aplikasi/) | ![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white) ![Supabase](https://img.shields.io/badge/Supabase-3ECF8E?style=flat-square&logo=supabase&logoColor=black) | Clean / DI + Supabase | Aplikasi streaming musik modern berbasis Compose |
| [NusaPay-Aplikasi](Aplikasi/NusaPay-Aplikasi/) | ![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white) ![MultiModule](https://img.shields.io/badge/Multi--Module-0D1117?style=flat-square&logo=gradle&logoColor=white) | Multi-Module + SQL | Dompet digital modern (`core`, `domain`, `feature/*`) |
| [SmartLife-Aplikasi](Aplikasi/SmartLife-Aplikasi/) | ![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white) ![Firebase](https://img.shields.io/badge/Firebase-FFCA28?style=flat-square&logo=firebase&logoColor=black) | Material 3 + Firebase | Aplikasi manajemen tugas, kesehatan, & keuangan |
| [Timestime](Aplikasi/Timestime/) | ![Compose](https://img.shields.io/badge/Compose-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white) ![Supabase](https://img.shields.io/badge/Supabase-3ECF8E?style=flat-square&logo=supabase&logoColor=black) | Android + Web + SQL | **FL PROOF**: Dokumentasi & bukti pengiriman logistik |
| [UsahaCerdas-Aplikasi](Aplikasi/UsahaCerdas-Aplikasi/) | ![Compose](https://img.shields.io/badge/Compose-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white) ![Supabase](https://img.shields.io/badge/Supabase-3ECF8E?style=flat-square&logo=supabase&logoColor=black) | Clean / DI + AI | Aplikasi Point of Sale (POS) & manajemen bisnis |
| [VehiCare-Vehicle-Reminder--Aplikasi](Aplikasi/VehiCare-Vehicle-Reminder--Aplikasi/) | ![Android](https://img.shields.io/badge/Android-3DDC84?style=flat-square&logo=android&logoColor=black) ![Next.js](https://img.shields.io/badge/Next.js-000000?style=flat-square&logo=nextdotjs&logoColor=white) | Android + Next.js Web | Pengingat servis, pajak, dan pencatatan BBM kendaraan |

### Rincian Isi Folder & File di `Aplikasi/`

<details>
<summary><b>Detail File per Proyek di <code>Aplikasi/</code></b></summary>

1. **[CampusLife-Aplikasi](Aplikasi/CampusLife-Aplikasi/)** (`com.bondan.campuslife`)
   - Root: `README.md`, `build.gradle.kts`, `settings.gradle.kts`, `gradle.properties`, `gradlew`, `gradlew.bat`
   - `app/src/main/java/com/bondan/campuslife/`: `CampusLifeApplication.kt`, `MainActivity.kt`, `data/local/AppDatabase.kt`, `data/local/dao/ReminderDao.kt`, `data/local/entity/Reminder.kt`, `data/repository/ReminderRepository.kt`, serta UI fragments (`HomeFragment.kt`, `CalendarFragment.kt`, `ReminderListFragment.kt`, `AddEditReminderFragment.kt`, `DetailReminderFragment.kt`, `AlarmRingingActivity.kt`, `ProfileFragment.kt`, `SettingsFragment.kt`, `SplashFragment.kt`).

2. **[Kalkulator_Investasi-Aplikasi](Aplikasi/Kalkulator_Investasi-Aplikasi/)** (`com.namaanda.investmentcalculator`)
   - Root: `README.md`, `Screenshots/`, `build.gradle.kts`, `settings.gradle.kts`, `gradle/`
   - `app/src/main/java/com/namaanda/investmentcalculator/`: `MainActivity.kt` (Jetpack Compose UI perhitungan investasi).

3. **[KelasManager-Aplikasi](Aplikasi/KelasManager-Aplikasi/)** (`com.unpam.kelasmanager`)
   - Root: `README.md`, `screenshot/`, `screenshots/`, `build.gradle.kts`, `settings.gradle.kts`
   - `app/src/main/java/com/unpam/kelasmanager/`: `MainActivity.kt`, `KelasDbHelper.kt`, `Siswa.kt`, `SiswaRepository.kt`.

4. **[MusicVerse-Aplikasi](Aplikasi/MusicVerse-Aplikasi/)** (`com.musicverse.app`)
   - Root: `README.md`, `logo.png`, `supabase/`, `build.gradle.kts`, `settings.gradle.kts`
   - `app/src/main/java/com/musicverse/app/`: `MainActivity.kt`, `MusicVerseApp.kt`, `data/remote/SupabaseClient.kt`, `data/repository/` (`AdminRepositoryImpl.kt`, `ArtistRepositoryImpl.kt`, `AuthRepositoryImpl.kt`, `UserRepositoryImpl.kt`), `di/` (`AppModule.kt`, `RepositoryModule.kt`), `domain/repository/`, `navigation/` (`NavGraph.kt`, `Screen.kt`).

5. **[NusaPay-Aplikasi](Aplikasi/NusaPay-Aplikasi/)**
   - Root: `README.md`, `docs/logo.png`, `build.gradle.kts`, `settings.gradle.kts`, `gradle/libs.versions.toml`
   - `database/`: `schema.sql`, `rpc.sql`
   - Modules: `app/`, `core/`, `domain/`, serta `feature/` (`admin/`, `auth/`, `dashboard/`, `profile/`, `transaction/`, `wallet/`).

6. **[SmartLife-Aplikasi](Aplikasi/SmartLife-Aplikasi/)** (`com.smartlife.app`)
   - Root: `README.md`, `DESIGN.md`, `logo.png`, `firestore.rules`, `storage.rules`, `crash.txt`, `crash3.txt`, `build.gradle.kts`
   - `app/src/main/java/com/smartlife/app/`: `MainActivity.kt`, `data/api/` (`NewsApi.kt`, `NewsApiClient.kt`, `weather/WeatherApi.kt`, `weather/WeatherApiClient.kt`), `data/firebase/FirebaseManager.kt`, `data/model/` (`Activity.kt`, `ChatMessage.kt`, `Contact.kt`, `ExerciseLog.kt`, `Habit.kt`, `HealthCheckLog.kt`, `HealthProfile.kt`, `ImportantDocument.kt`, `MenstrualLog.kt`, `NewsModels.kt`, `Note.kt`, `Reminder.kt`, `SleepLog.kt`, `Transaction.kt`).

7. **[Timestime](Aplikasi/Timestime/)** (`com.firstlogistics.flproof` — **FL PROOF**)
   - Root: `supabase_schema.sql`, `build.gradle.kts`, `settings.gradle.kts`, `gradle/`
   - `app/src/main/java/com/firstlogistics/flproof/`: `FLProofApplication.kt`, `MainActivity.kt`, `camera/CameraQualityEvaluator.kt`, `data/database/AppDatabase.kt`, `data/dao/` (`EvidenceDao.kt`, `SeabankPackageDao.kt`), `data/entity/` (`EvidenceEntity.kt`, `SeabankPackageEntity.kt`), `data/model/` (`DocumentationCategory.kt`, `EvidenceStatus.kt`, `WatermarkConfig.kt`), `data/repository/` (`EvidenceRepository.kt`, `SeabankPackageRepository.kt`, `SettingsRepository.kt`), `export/BackupRestoreManager.kt`.
   - `web/`: `index.html`, `workmate.html`, `README.md`, `vercel.json`, `.env.example`, `logo_volume_kilo.jpg`.

8. **[UsahaCerdas-Aplikasi](Aplikasi/UsahaCerdas-Aplikasi/)** (`id.usahacerdas.app`)
   - Root: `README.md`, `app_mockup.png`, `models.json`, `supabase/`, `build.gradle.kts`
   - `app/src/main/java/id/usahacerdas/app/`: `MainActivity.kt`, `UsahaCerdasApp.kt`, `core/utils/` (`ExportUtils.kt`, `Resource.kt`), `data/repository/` (`AiRepositoryImpl.kt`, `AuthRepositoryImpl.kt`, `ContactRepositoryImpl.kt`, `ProductRepositoryImpl.kt`, `TransactionRepositoryImpl.kt`), `di/` (`RepositoryModule.kt`, `SupabaseModule.kt`), `domain/model/` (`Business.kt`, `Customer.kt`, `Product.kt`, `ProductCategory.kt`).

9. **[VehiCare-Vehicle-Reminder--Aplikasi](Aplikasi/VehiCare-Vehicle-Reminder--Aplikasi/)** (`com.vehicare.app`)
   - Root: `README.md`, `images/`, `build.gradle`, `settings.gradle`
   - `app/src/main/java/com/vehicare/app/`: `activities/MainActivity.kt`, `adapters/` (`BbmAdapter.kt`, `KendaraanAdapter.kt`, `PajakAdapter.kt`, `ReminderAdapter.kt`, `RiwayatAdapter.kt`, `ServisAdapter.kt`), `fragments/` (`BbmFragment.kt`, `DashboardFragment.kt`, `KendaraanFragment.kt`, `PajakFragment.kt`, `ReminderFragment.kt`, `RiwayatFragment.kt`, `ServisFragment.kt`, `SettingsFragment.kt`).
   - `web/`: Companion web Next.js 16 + React 19 + Tailwind CSS 4 + TypeScript (`package.json`, `next.config.ts`, `tsconfig.json`, `src/app/layout.tsx`, `src/app/page.tsx`, `src/app/globals.css`).

</details>

---

## 2. Direktori `Website/`

Berisi **3 jalur proyek web & praktikum kampus**: aplikasi web full-stack (`First-Claim`), praktikum PHP & MySQL (`Pemrograman-Web2`), serta praktikum Java Desktop, Servlet, JSP, dan Web MVC (`Pemrograman2`).

---

### 2.1 [First-Claim](Website/First-Claim/) — Sistem Informasi Klaim Kerusakan Paket

<p>
  <img src="https://img.shields.io/badge/React-19.3-61DAFB?style=flat-square&logo=react&logoColor=black" alt="React" />
  <img src="https://img.shields.io/badge/Vite-8.3-646CFF?style=flat-square&logo=vite&logoColor=white" alt="Vite" />
  <img src="https://img.shields.io/badge/Tailwind_CSS-4.3-06B6D4?style=flat-square&logo=tailwindcss&logoColor=white" alt="Tailwind" />
  <img src="https://img.shields.io/badge/Supabase-2.119-3ECF8E?style=flat-square&logo=supabase&logoColor=black" alt="Supabase" />
</p>

Aplikasi web pengelolaan data klaim dan kerusakan paket untuk operasional **PT First Logistik Indonesia** (pelaporan lapangan, scanner barcode/QR via `html5-qrcode`, verifikasi admin, dan cetak BAKB).

<details>
<summary><b>Struktur File <code>Website/First-Claim/</code></b></summary>

- **Root**: `README.md`, `index.html`, `package.json`, `package-lock.json`, `vite.config.js`, `supabase_schema.sql`, `.env.example`, `.oxlintrc.json`, `public/`
- **`src/`**:
  - Entry & State: `main.jsx`, `App.jsx`, `App.css`, `index.css`, `context/AppContext.jsx`, `lib/supabase.js`, `data/initialData.js`
  - `components/`: `Navbar.jsx`, `Footer.jsx`, `MobileBottomNav.jsx`, `AdminLoginModal.jsx`, `BarcodeScannerModal.jsx`, `LiveCameraModal.jsx`, `ImageZoomModal.jsx`, `SupabaseConfigModal.jsx`, `Toast.jsx`
  - `views/`: `PublicLanding.jsx`, `PublicTracking.jsx`, `CustomerClaimForm.jsx`, `DashboardView.jsx`, `ClaimDetailModal.jsx`, `PrintDocumentView.jsx`, `ReportsView.jsx`, `WaterfallDocumentation.jsx`

</details>

---

### 2.2 [Pemrograman-Web2](Website/Pemrograman-Web2/) — Praktikum PHP & MySQL

<p>
  <img src="https://img.shields.io/badge/PHP-777BB4?style=flat-square&logo=php&logoColor=white" alt="PHP" />
  <img src="https://img.shields.io/badge/MySQL-4479A1?style=flat-square&logo=mysql&logoColor=white" alt="MySQL" />
  <img src="https://img.shields.io/badge/PDO_%2F_MySQLi-0D1117?style=flat-square&logo=databricks&logoColor=white" alt="PDO MySQLi" />
</p>

Kumpulan modul praktikum Pemrograman Web 2 dari **Pertemuan 01 sampai Pertemuan 18** ditambah proyek **UTS**.

| Folder | Topik Materi | Daftar File di Dalam Folder |
| :--- | :--- | :--- |
| [Pert01](Website/Pemrograman-Web2/Pert01/) | Dasar PHP, Variabel Global/Lokal, Konstanta, Komentar | `latihan1.php`, `latihan2.php`, `latihan3.php`, `latihan4.php` |
| [Pert02](Website/Pemrograman-Web2/Pert02/) | Operator, Penggabungan String, Form Input `POST` | `latihan1.php`, `latihan2.php`, `latihan3.php` |
| [Pert03](Website/Pemrograman-Web2/Pert03/) | Percabangan `IF-ELSE` dan `Switch-Case` | `latihan1.php`, `latihan2.php`, `latihan3.php`, `latihan4.php` |
| [Pert04](Website/Pemrograman-Web2/Pert04/) | Perulangan (`while`, `do-while`, `for`, `foreach`) & Tabel Perkalian | `latihan1.php`, `latihan2.php`, `latihan3.php`, `latihan4.php`, `latihan5.php`, `tugas_tabel_perkalian.php` |
| [Pert05](Website/Pemrograman-Web2/Pert05/) | Operasi File (`fopen`, `fgets`, `feof`, Hit Counter) | `counter.php`, `counter.dat`, `fgets1.php`, `fgets2.php`, `test1.txt` |
| [Pert06](Website/Pemrograman-Web2/Pert06/) | Array Numerik, Array Asosiatif, dan `foreach` | `latihan1.php`, `latihan2.php`, `latihan3.php` |
| [Pert07](Website/Pemrograman-Web2/Pert07/) | Fungsi Array (`is_array`, `list`, `join`, `in_array`) | `latihan4.php`, `latihan5.php`, `latihan8.php`, `latihan9.php`, `latihan10.php` |
| [Pert08](Website/Pemrograman-Web2/Pert08/) | User Defined Function (UDF) dan Parameter | `latihan1.php`, `latihan2.php`, `latihan3.php` |
| [Pert09](Website/Pemrograman-Web2/Pert09/) | Fungsi Tanggal dan Waktu (`date`, `getdate`) | `latihan4.php`, `latihan5.php` |
| [Pert10](Website/Pemrograman-Web2/Pert10/) | Koneksi MySQL (`mysqli`) dan Query `DELETE` | `koneksi.php`, `delete.php` |
| [Pert11](Website/Pemrograman-Web2/Pert11/) | CRUD Database PDO dan Aplikasi Buku Tamu | `db.php`, `form.php`, `insert3.php`, `buku-tamu.php`, `tamu.sql`, `latih1.php` s.d. `latih7.php` |
| [Pert12](Website/Pemrograman-Web2/Pert12/) | Koneksi, `UPDATE`, dan `DELETE` Data (`mysqli`) | `koneksi.php`, `update.php`, `delete.php` |
| [Pert13](Website/Pemrograman-Web2/Pert13/) | Form Input Data Mahasiswa dan Skema Database | `action-input-data.php`, `download-script-form-input-data.php`, `koneksi-tutor.php`, `mahasiswa.sql` |
| [Pert14](Website/Pemrograman-Web2/Pert14/) | Manajemen Session (Start, Cek, dan Logout) | `session1.php`, `session2.php`, `session3.php` |
| [Pert15](Website/Pemrograman-Web2/Pert15/) | Manajemen Cookies (Set, Baca, dan Hapus) | `cookie1.php`, `cookie2.php`, `cookie3.php` |
| [Pert16](Website/Pemrograman-Web2/Pert16/) | Error Handling Session & *Headers Already Sent* | `header.php`, `query.php`, `session1.php`, `session2.php`, `session3.php` |
| [Pert17](Website/Pemrograman-Web2/Pert17/) | Redirect HTTP `header()` dan Output Sebelum Header | `contoh_header1.php`, `contoh_header2.php`, `header1.php`, `header2.php`, `test.php` |
| [Pert18](Website/Pemrograman-Web2/Pert18/) | Syntax Error, Undefined Notice, dan `include` Function | `function.php`, `if_else1.php`, `if_else2.php`, `kurung1.php`–`3.php`, `notice1.php`–`3.php`, `script1.php`, `script2.php` |
| [UTS](Website/Pemrograman-Web2/UTS/) | Aplikasi Pendaftaran Online (PHP + PDO MySQL) | `index.php`, `database.sql` |

---

### 2.3 [Pemrograman2](Website/Pemrograman2/) — Praktikum Java Desktop, Web & MVC

<p>
  <img src="https://img.shields.io/badge/Java-8-ED8B00?style=flat-square&logo=openjdk&logoColor=white" alt="Java 8" />
  <img src="https://img.shields.io/badge/Maven-C71A36?style=flat-square&logo=apachemaven&logoColor=white" alt="Maven" />
  <img src="https://img.shields.io/badge/SQL_Server-CC2927?style=flat-square&logo=microsoftsqlserver&logoColor=white" alt="SQL Server" />
  <img src="https://img.shields.io/badge/Apache_Tomcat-F8DC75?style=flat-square&logo=apachetomcat&logoColor=black" alt="Tomcat" />
</p>

Kumpulan proyek Maven/Java dari **Pertemuan 01 sampai Pertemuan 17** dan **UTS** (dokumentasi lengkap tersedia di [Pemrograman2/README.md](Website/Pemrograman2/README.md)).

| Folder | Topik & Tipe | Project & File Utama |
| :--- | :--- | :--- |
| [Pertemuan-01](Website/Pemrograman2/Pertemuan-01/) | Input Nilai Mahasiswa (Console) | `InputNilaiMahasiswa/` (`pom.xml`, `NilaiMhs.java`), `InputNilai.png`, `README.md` |
| [Pertemuan-02](Website/Pemrograman2/Pertemuan-02/) | OOP Mahasiswa (Console) | `OOPMahasiswa/` (`pom.xml`, `MainMahasiswa.java`), `DataMahasiswa.png`, `README.md` |
| [Pertemuan-03](Website/Pemrograman2/Pertemuan-03/) | Kalkulator GUI (Java Swing) | `KalkulatorGUI/` (`pom.xml`, `KalkulatorGUI.java`), `Kalkulator.png`, `README.md` |
| [Pertemuan-04](Website/Pemrograman2/Pertemuan-04/) | Aplikasi MDI Data Siswa (Swing MDI) | `DataSiswaMDI/` (`pom.xml`, `MenuUtama.java`, `DataSiswaForm.java`), `DataSiswa.png`, `README.md` |
| [Pertemuan-05](Website/Pemrograman2/Pertemuan-05/) | CRUD Data Mahasiswa (JDBC + SQL Server) | `DataMahasiswaJDBC/` (`pom.xml`, `script_db_sqlserver.sql`, `DatabaseKoneksi.java`, `DataMahasiswaForm.java`), `CRUD.png`, `README.md` |
| [Pertemuan-06](Website/Pemrograman2/Pertemuan-06/) | Cari Data Mahasiswa (JDBC + SQL Server) | `CariDataMahasiswa/` (`pom.xml`, `script_db_sqlserver.sql`, `CariDataMahasiswaForm.java`, `DatabaseKoneksi.java`), `CariDataMahasiswa.png`, `README.md` |
| [Pertemuan-07](Website/Pemrograman2/Pertemuan-07/) | Laporan Mahasiswa (JasperReports PDF) | `LaporanMahasiswaJasper/` (`pom.xml`, `script_db_sqlserver.sql`, `CetakLaporanForm.java`, `LaporanMahasiswa.jrxml`), `LaporanMahasiswaJasper.png`, `README.md` |
| [Pertemuan-08](Website/Pemrograman2/Pertemuan-08/) | Packaging Aplikasi (Launch4j + NSIS) | `AplikasiAdministrasiNilai/` (`pom.xml`, `database/script_db.sql`, `reports/`, `dist/` berisi `.jar`, `.exe`, `lib/`, `launch4j-config.xml`), `Hasil.png`, `README.md` |
| [Pertemuan-09](Website/Pemrograman2/Pertemuan-09/) | Aplikasi Penjualan Barang (Swing + SQL Server) | `AplikasiPenjualanBarang/` (`pom.xml`, `script_db_sqlserver.sql`, `koneksi/Koneksi.java`, `form/`), `PenjualanBarang.png`, `README.md` |
| [Pertemuan-10](Website/Pemrograman2/Pertemuan-10/) | Session dan Cookies (Web JSP) | `SessionCookieLogin/` (`pom.xml`, `index.jsp`, `Validasi.jsp`, `beranda.jsp`, `Logout.jsp`, `WEB-INF/web.xml`), `SessionCookie.png`, `README.md` |
| [Pertemuan-11](Website/Pemrograman2/Pertemuan-11/) | Java Servlet (`@WebServlet`) | `HitungNilaiServlet/`, `HitungHargaServlet/` (`pom.xml`, `HitungNilai.java`, `proses/HitungHarga.java`), screenshot `.png`, `README.md` |
| [Pertemuan-12](Website/Pemrograman2/Pertemuan-12/) | Servlet URL Mapping (`web.xml`) | `ServletURLMapping/` (`pom.xml`, `HitungNilai.java`, `index.jsp`, `TestJSP.jsp`, `WEB-INF/web.xml`), `ServletURL.png`, `README.md` |
| [Pertemuan-13](Website/Pemrograman2/Pertemuan-13/) | Layout JSP + CSS (Administrasi Nilai) | `LayoutAdministrasiNilai/` (`pom.xml`, `index.jsp`, `style.css`, `DataMhs.jsp`, `DataMatkul.jsp`, `InputNilai.jsp`, `LaporanNilai.jsp`, `Logout.jsp`), `Layout.png`, `README.md` |
| [Pertemuan-14](Website/Pemrograman2/Pertemuan-14/) | Web MVC Base (Master Data) | `AplikasiPenilaianMahasiswa/` (`pom.xml`, `database/`, `model/`, `view/`, `util/`, `controller/`), `AplikasiPenilaianMahasiswa.png`, `README.md` |
| [Pertemuan-15](Website/Pemrograman2/Pertemuan-15/) | Web MVC + Transaksi Nilai | `AplikasiPenilaianMahasiswa/` (+ `Nilai.java`, `NilaiController.java`), `Input.png`, `README.md` |
| [Pertemuan-16](Website/Pemrograman2/Pertemuan-16/) | Web MVC + Laporan PDF (JasperReports) | `AplikasiPenilaianMahasiswa/` (+ `LaporanNilaiController.java`, `NilaiReport.jrxml`), `AplikasiPenilaianMahasiswa.png`, `CetakLaporan.png`, `README.md` |
| [Pertemuan-17](Website/Pemrograman2/Pertemuan-17/) | Aplikasi Rent Car (Web MVC + SQL Server + PDF) | `AplikasiRentCar/` (`pom.xml`, `database/`, `com/rentcar/`, `LaporanSewa.jrxml`), 4 screenshot `.png`, `README.md` |
| [UTS](Website/Pemrograman2/UTS/) | Manajemen Produk menggunakan Stack (Swing) | `manajemenproduk/` (`Main.java`, `MainFrame.java`, `Produk.java`, `StackProduk.java`), `ManajemenProduk.png`, `README.md` |

---

<div align="center">

Maintained by **Fadel Ripai** (`devcraftid`)

</div>
