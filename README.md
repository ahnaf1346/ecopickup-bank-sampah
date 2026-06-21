# EcoPickup — Bank Sampah Logistics System

Sistem Desktop Manajemen Antrian (Priority Queue Logistics), Data Nasabah, Armada Kendaraan, dan Dispatching otomatis berbasis Penyelarasan Prioritas (Priority-Based Scheduling) untuk Bank Sampah.

Aplikasi ini menggunakan arsitektur **MVC (Model-View-Controller)** lengkap, dibangun dengan **Java 25**, **JavaFX (FXML + CSS Styling)**, dan **MySQL** sebagai database penyimpanan data.

---

## 🚀 Cara Menjalankan Aplikasi di IntelliJ IDEA

Ikuti panduan mudah berikut untuk langsung melakukan *running* aplikasi tanpa perlu konfigurasi tambahan:

### 1. Prasyarat Sistem
* **Java SDK 25** (atau versi minimal Java SDK 21+).
* **MySQL Server** (berjalan pada port standard `3306`).
* **Maven** (sudah *embedded* bawaan IntelliJ IDEA).

### 2. Persiapan Database MySQL
1. Buka MySQL Client / phpMyAdmin / HeidiSQL Anda.
2. Buat database baru bernama `ecopickup_db`:
   ```sql
   CREATE DATABASE ecopickup_db;
   ```
3. Run schema tabel yang berada pada file `src/main/resources/db/schema.sql` untuk membuat tabel-tabel utama.
4. (Opsional) Jalankan query seed pada file `src/main/resources/db/data_dummy.sql` untuk menambahkan data dummy awal demi kemudahan testing.

> **Catatan Auto-Creation**: Aplikasi ini dilengkapi dengan logika *Auto-Create Tables* di file `DatabaseConnection.java`. Jika Anda menjalankan aplikasi pertama kali dan database `ecopickup_db` sudah ada, aplikasi akan otomatis mematangkan pembuatan tabel dan melakukan *seeding* mandiri jika data kosong.

### 3. Konfigurasi Kredensial Database
Kredensial default diatur ke:
* **Host / URL**: `jdbc:mysql://localhost:3306/ecopickup_db`
* **Username**: `root`
* **Password**: *(kosong)*

Jika password root MySQL Anda berbeda, Anda dapat membuat file bernama `config.properties` di dalam folder `src/main/resources/` dengan isian:
```properties
db.url=jdbc:mysql://localhost:3306/ecopickup_db?createDatabaseIfNotExist=true&useSSL=false
db.username=namapengguna
db.password=kata_sandi_mysql
```

### 4. Menjalankan Aplikasi di IntelliJ IDEA
1. Buka IntelliJ IDEA, pilih **File** -> **Open** -> Arahkan ke root folder project (pastikan file `pom.xml` terdeteksi).
2. Setelah sinkronisasi Maven selesai (*indexing dependencies*), buka tab **Maven** di sisi kanan IntelliJ IDEA.
3. Masuk ke folder **Plugins** -> **javafx** -> Double-click pada **javafx:run** (`mvn javafx:run`).
4. **Selesai!** Aplikasi GUI Desktop modern akan langsung menyala di layar Anda.

---

## 🎨 Logika Prioritas Pengangkutan (Priority Queue)

Penentuan antrean logistik diatur oleh struktur data `PriorityQueue` dinamis dengan formula pembobotan:
1. **Kapasitas Sampah Nasabah (Kg)** — Memiliki **Bobot Tinggi (50%)**: Diambil dari isian estimasi berat sampah.
2. **Tingkat Urgensi Wilayah (Zona)** — Memiliki **Bobot Menengah (30%)**: Berdasarkan pengelompokan wilayah:
   * Level 3 (Zona Merah): *Grogol, Cengkareng*
   * Level 2 (Zona Oranye): *Palmerah, Kembangan*
   * Level 1 (Zona Hijau): *Kebon Jeruk*
3. **Durasi Waktu Tunggu** — Memiliki **Bobot Dinamis Rendah (20%)**: Dihitung dari jam pendaftaran nasabah. Semakin lama nasabah mengantre, prioritasnya akan terus naik menyeimbangi bobot muatan.

---

## 📁 Struktur Folder Project Maven

Berikut adalah representasi pohon silsilah file lengkap yang siap diekspor ke IntelliJ:
```text
src/
  main/
    java/
      com.ecopickup/
        MainApp.java               ← Entry point JavaFX Application
        controller/
          MainLayoutController.java ← Pengendali navigasi sidebar frame
          DashboardController.java  ← Manajemen visual map & pintasan PQ
          AntrianController.java    ← Antrean prioritas pengangkutan
          NasabahController.java    ← Input & validasi CRUD Nasabah
          KendaraanController.java  ← Pangkalan & edit armada kendaraan
          JadwalController.java     ← Auto-Schedule & Dispatching mekanik
          LaporanController.java    ← Statistik & filter riwayat pickup
        model/
          Nasabah.java              ← POJO Entity Nasabah
          Kendaraan.java            ← POJO Entity Kendaraan
          JadwalPickup.java         ← POJO Entity Jadwal
          ZonaWilayah.java          ← POJO Entity Zona
        service/
          PriorityQueueService.java  ← Algoritma scoring prioritas & antrean
          DispatchService.java       ← Handler transaksional dispatch & penyelesaian
          GeofencingService.java     ← Validasi batas geofence wilayah operasional
        repository/
          NasabahRepository.java     ← Transaksi SQL database Nasabah
          KendaraanRepository.java   ← Transaksi SQL database Kendaraan
          JadwalRepository.java      ← Transaksi SQL database Jadwal
        util/
          DatabaseConnection.java    ← Singleton MySQL connector pool HikariCP
          AlertUtil.java             ← Utility pemanggil Alert Dialog JavaFX
    resources/
      fxml/
        MainLayout.fxml            ← Struktur Visual Utama Sidebar
        Dashboard.fxml             ← Tampilan Dashboard Panel
        Antrian.fxml               ← Tampilan Antrean Utama
        Nasabah.fxml               ← Tampilan Menu data nasabah
        Kendaraan.fxml             ← Tampilan Menu data armada
        Jadwal.fxml                ← Tampilan Menu dispatch & override
        Laporan.fxml               ← Tampilan Laporan riwayat pikap
      css/
        main.css                    ← Source styling modern FlatUI CSS
      db/
        schema.sql                 ← Query inisialisasi tabel MySQL
        data_dummy.sql             ← Query seed data dummy testing
pom.xml                            ← File Konfigurasi Maven Dependency
```

---

*EcoPickup © 2026 — Bank Sampah Logistical Control System.*
*Dibuat eksklusif untuk kemudahan operasional pembersihan kota DKI Jakarta.*
