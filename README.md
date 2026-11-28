# 🎓 Sistem Informasi E-Learning & Manajemen Akademik — PKBM Alimmutamad

![Java](https://img.shields.io/badge/Java-18-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/UI-Java%20Swing%20%2B%20FlatLaf-2563EB?style=for-the-badge)
![MySQL](https://img.shields.io/badge/Database-MySQL%208.4-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Maven](https://img.shields.io/badge/Build-Apache%20Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![JasperReports](https://img.shields.io/badge/Report-JasperReports-10B981?style=for-the-badge)

Aplikasi desktop berbasis **Java Swing (MVC Architecture)** untuk digitalisasi proses pembelajaran, presensi harian, evaluasi tugas/ujian, dan pencetakan raport PDF di **PKBM Alimmutamad** (Program Kesetaraan Paket B & Paket C).

---

## ✨ Fitur Utama Berdasarkan Hak Akses (Role)

### 1. 🏛️ Kepala PKBM (Admin Akademik)
* **Dashboard Analitik Java 2D:** Statistik real-time jumlah siswa aktif, guru pengampu, dan grafik rekap kehadiran sekolah.
* **Manajemen Pengguna & Pengampu:** Pengelolaan data Guru dan Siswa (Paket B / Paket C) serta validasi penugasan mata pelajaran agar tidak terjadi jadwal/pengampu ganda.
* **Kontrol Jadwal & Penerbitan Raport:** Pengaturan jadwal kelas dan aktivasi status penerbitan raport semester bagi siswa.

### 2. 👨‍🏫 Guru Pengampu
* **Dashboard Progres Kelas:** Ringkasan modul yang diunggah, tugas aktif, serta grafik capaian kelas berbasis Java 2D.
* **Manajemen Modul Materi:** Unggah, edit, dan distribusi bahan ajar berbentuk dokumen (`PDF/Word/PPT`) maupun tautan video pembelajaran.
* **Tugas & Ujian (UTS/UAS):** Pembuatan soal pilihan ganda dan esai dengan pembobotan otomatis (`40% PG : 60% Esai`) serta koreksi nilai siswa.
* **Rekap Nilai & Presensi:** Pemantauan kehadiran dan kalkulasi nilai akhir otomatis (`10% Absensi`, `20% Tugas`, `30% UTS`, `40% UAS`).

### 3. 🎒 Siswa (Paket B & Paket C)
* **Dashboard Statistik Pribadi:** Visualisasi Java 2D interaktif untuk memantau persentase penyelesaian tugas, ujian, ketersediaan modul, dan tingkat kehadiran pribadi.
* **Akses Materi & Pengumpulan Tugas:** Pratinjau materi per mata pelajaran, pengerjaan tugas daring, serta ujian UTS/UAS terjadwal.
* **Presensi Mandiri & Raport Digital:** Pencatatan kehadiran otomatis berbasis toleransi waktu jam pelajaran dan unduh raport semester dalam format **PDF (JasperReports)**.

---

## 🛠️ Teknologi & Library yang Digunakan

| Komponen | Teknologi / Versi | Fungsi |
| :--- | :--- | :--- |
| **Bahasa & JDK** | Java SE 18 | Bahasa pemrograman utama (PBO / MVC) |
| **Antarmuka (GUI)** | Java Swing + FlatLaf `3.7.1` & Java 2D | Tampilan modern, *StatCard*, dan grafik batang animasi |
| **Database** | MySQL (`pkbm_alimutamad`) + Connector/J `8.4.0` | Penyimpanan data terpusat |
| **Pelaporan** | JasperReports `6.20.6` | Generate & cetak raport akademik ke PDF |
| **Komponen Tambahan** | JCalendar `1.4` & AbsoluteLayout | Pemilih tanggal dan tata letak form NetBeans |
| **Build Tool** | Apache Maven | Manajemen dependensi dan kompilasi proyek |

---

## 📂 Struktur Proyek

    e_learning/
    ├── src/main/java/
    │   ├── config/               # Konfigurasi koneksi database MySQL (KoneksiDB)
    │   ├── controller/           # Logika bisnis & penghubung View-DAO (MVC)
    │   ├── dao/                  # Data Access Object (Query CRUD SQL)
    │   ├── model/                # Entitas data & manajemen sesi login
    │   ├── view/                 # Antarmuka Swing, Modal Dialog, & Grafik Java 2D
    │   └── elearning/resources/  # Aset ikon & template laporan (.jasper)
    ├── .gitignore                # Filter file build & cache lokal
    ├── pom.xml                   # Konfigurasi dependensi Maven
    └── README.md                 # Dokumentasi proyek

---

## 🚀 Cara Menjalankan Proyek

1. **Clone Repository**

       git clone https://github.com/loopkyy/e_learning_java.git

2. **Siapkan Database MySQL**
   * Jalankan layanan MySQL (via **Laragon** atau XAMPP).
   * Buat database baru bernama **`pkbm_alimutamad`**, lalu impor file skema `.sql`.
   * Pastikan konfigurasi di `src/main/java/config/KoneksiDB.java` sesuai (`user: root`, `password: ""`, `port: 3306`).

3. **Buka & Jalankan di NetBeans**
   * Buka NetBeans IDE -> **File** -> **Open Project...** -> pilih folder `e_learning`.
   * Klik kanan proyek -> **Build with Dependencies** untuk mengunduh library Maven otomatis.
   * Jalankan aplikasi melalui kelas utama (`LoginForm`).

---

## 👤 Pengembang

* **Rizky Riaadha Rismandana** — Teknik Informatika, Fakultas Ilmu Komputer, Universitas Kuningan (`TINFC-2025-01`)
* **GitHub:** [@loopkyy](https://github.com/loopkyy)