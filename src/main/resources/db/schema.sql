-- MySQL Database Schema for EcoPickup — Bank Sampah Logistics System
-- Database name: ecopickup_db

CREATE DATABASE IF NOT EXISTS ecopickup_db;
USE ecopickup_db;

-- 1. Zona Wilayah
CREATE TABLE IF NOT EXISTS zona_wilayah (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nama_zona VARCHAR(50) UNIQUE,
  urgensi_level INT DEFAULT 1,  -- 1=rendah, 2=sedang, 3=tinggi
  total_nasabah INT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. Nasabah table
CREATE TABLE IF NOT EXISTS nasabah (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nama VARCHAR(100) NOT NULL,
  alamat TEXT,
  kecamatan VARCHAR(50),
  no_hp VARCHAR(20),
  estimasi_berat_kg DOUBLE,
  frekuensi_pickup INT,
  status ENUM('MENUNGGU','DIJADWALKAN','SELESAI') DEFAULT 'MENUNGGU',
  tanggal_daftar DATETIME DEFAULT CURRENT_TIMESTAMP,
  last_pickup DATETIME
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. Kendaraan table
CREATE TABLE IF NOT EXISTS kendaraan (
  id INT AUTO_INCREMENT PRIMARY KEY,
  plat_nomor VARCHAR(20) UNIQUE NOT NULL,
  kapasitas_kg DOUBLE NOT NULL,
  status ENUM('TERSEDIA','BERTUGAS','MAINTENANCE') DEFAULT 'TERSEDIA',
  zona_aktif VARCHAR(50)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. Jadwal Pickup
CREATE TABLE IF NOT EXISTS jadwal_pickup (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nasabah_id INT,
  kendaraan_id INT,
  prioritas_score DOUBLE,
  status ENUM('PENDING','DISPATCHED','SELESAI') DEFAULT 'PENDING',
  waktu_dispatch DATETIME,
  waktu_selesai DATETIME,
  berat_aktual_kg DOUBLE,
  FOREIGN KEY (nasabah_id) REFERENCES nasabah(id) ON DELETE CASCADE,
  FOREIGN KEY (kendaraan_id) REFERENCES kendaraan(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
