# Pemrograman 2

Kumpulan project praktikum mata kuliah Pemrograman 2 — Universitas Pamulang.

## Tech Stack

| Kategori | Tools |
|----------|-------|
| Bahasa | Java 8 |
| Build | Maven |
| IDE | Apache NetBeans |
| Database | Microsoft SQL Server (SQL Authentication) |
| Web Server | Apache Tomcat |
| Laporan | JasperReports 6.20 |
| Packaging | Launch4j + NSIS |

## Daftar Pertemuan

| Pertemuan | Topik | Tipe | Project |
|-----------|-------|------|---------|
| [01](Pertemuan-01/) | Input Nilai Mahasiswa | Console | `InputNilaiMahasiswa` |
| [02](Pertemuan-02/) | OOP Mahasiswa | Console | `OOPMahasiswa` |
| [03](Pertemuan-03/) | Kalkulator GUI | Desktop Swing | `KalkulatorGUI` |
| [04](Pertemuan-04/) | Aplikasi MDI Data Siswa | Desktop Swing MDI | `DataSiswaMDI` |
| [05](Pertemuan-05/) | CRUD Data Mahasiswa (JDBC) | Desktop + SQL Server | `DataMahasiswaJDBC` |
| [06](Pertemuan-06/) | Cari Data Mahasiswa | Desktop + SQL Server | `CariDataMahasiswa` |
| [07](Pertemuan-07/) | Laporan Mahasiswa (JasperReports) | Desktop + SQL Server | `LaporanMahasiswaJasper` |
| [08](Pertemuan-08/) | Packaging Aplikasi (Launch4j + NSIS) | Desktop → EXE | `AplikasiAdministrasiNilai` |
| [09](Pertemuan-09/) | Aplikasi Penjualan Barang | Desktop + SQL Server | `AplikasiPenjualanBarang` |
| [10](Pertemuan-10/) | Session dan Cookies (JSP) | Web JSP | `SessionCookieLogin` |
| [11](Pertemuan-11/) | Java Servlet | Web Servlet | `HitungNilaiServlet`, `HitungHargaServlet` |
| [12](Pertemuan-12/) | Servlet URL Mapping (web.xml) | Web Servlet | `ServletURLMapping` |
| [13](Pertemuan-13/) | Layout JSP + CSS | Web JSP | `LayoutAdministrasiNilai` |
| [14](Pertemuan-14/) | Aplikasi Web MVC Base | Web MVC + SQL Server | `AplikasiPenilaianMahasiswa` |
| [15](Pertemuan-15/) | Web MVC + Transaksi Nilai | Web MVC + SQL Server | `AplikasiPenilaianMahasiswa` |
| [16](Pertemuan-16/) | Web MVC + Laporan PDF | Web MVC + SQL Server | `AplikasiPenilaianMahasiswa` |
| [17](Pertemuan-17/) | Aplikasi Rent Car | Web MVC + SQL Server | `AplikasiRentCar` |
| [UTS](UTS/) | Manajemen Produk (Stack) | Desktop Swing | `manajemenproduk` |

> Pertemuan 14 → 15 → 16 adalah satu project yang berkembang bertahap (by progress).

## Setup

### 1. Database (SQL Server)
Aktifkan **Mixed Mode Authentication** di SQL Server:
SSMS → klik kanan server → Properties → Security → pilih **SQL Server and Windows Authentication mode** → restart service SQL Server.

Jalankan file `script_db.sql` / `script_db_sqlserver.sql` di masing-masing folder project menggunakan SSMS.

Semua project menggunakan login yang sama:
```
user     : app_user
password : AppUser123!
```

### 2. Buka Project di NetBeans
File → Open Project → pilih folder project yang ada `pom.xml`-nya → NetBeans otomatis detect sebagai Maven project → dependency (SQL Server driver, JasperReports, dll) di-download otomatis.

### 3. Jalankan
- **Desktop**: klik kanan project → Run (F6)
- **Web**: klik kanan project → Run → otomatis deploy ke Tomcat → buka browser

### 4. Tomcat (untuk project web P10-P17)
Pastikan Tomcat sudah terdaftar di NetBeans:
Services → Servers → Add Server → pilih Apache Tomcat → arahkan ke folder instalasi Tomcat.
