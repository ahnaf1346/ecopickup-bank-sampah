-- Dummy Data Seed for EcoPickup — Bank Sampah Logistics System
USE ecopickup_db;

-- Clear previous records if any to avoid duplicates
SET FOREIGN_KEY_CHECKS = 0;
DELETE FROM jadwal_pickup;
DELETE FROM nasabah;
DELETE FROM kendaraan;
DELETE FROM zona_wilayah;
ALTER TABLE jadwal_pickup AUTO_INCREMENT = 1;
ALTER TABLE nasabah AUTO_INCREMENT = 1;
ALTER TABLE kendaraan AUTO_INCREMENT = 1;
ALTER TABLE zona_wilayah AUTO_INCREMENT = 1;
SET FOREIGN_KEY_CHECKS = 1;

-- 1. Insert Zona Wilayah
INSERT INTO zona_wilayah (nama_zona, urgensi_level, total_nasabah) VALUES
('Grogol', 3, 4),      -- Urgent (Level 3 - Red Zone)
('Palmerah', 2, 3),    -- Moderate (Level 2 - Amber Zone)
('Kebon Jeruk', 1, 3), -- Low (Level 1 - Green Zone)
('Kembangan', 2, 2),   -- Moderate (Level 2 - Amber Zone)
('Cengkareng', 3, 2);  -- Urgent (Level 3 - Red Zone)

-- 2. Insert Nasabah
INSERT INTO nasabah (nama, alamat, kecamatan, no_hp, estimasi_berat_kg, frekuensi_pickup, status, tanggal_daftar) VALUES
('Budi Santoso', 'Jl. Muwardi No. 12, Grogol', 'Grogol', '081234567890', 25.5, 4, 'MENUNGGU', NOW()),
('Siti Rahma', 'Jl. Kemanggisan No. 4, Palmerah', 'Palmerah', '081398765432', 45.0, 8, 'MENUNGGU', NOW() - INTERVAL 1 DAY),
('Agus Wijaya', 'Jl. Lapangan Bola No. 5, Kebon Jeruk', 'Kebon Jeruk', '081987654321', 12.0, 2, 'MENUNGGU', NOW()),
('Dewi Lestari', 'Jl. Grogol Raya No. 42', 'Grogol', '085712345678', 50.0, 10, 'MENUNGGU', NOW() - INTERVAL 2 DAY),
('Hendra Wijaya', 'Jl. Palmerah Barat No. 19', 'Palmerah', '082134561234', 30.0, 5, 'MENUNGGU', NOW()),
('Yanti Shanti', 'Jl. Meruya Ilir No. 8', 'Kembangan', '081345229988', 18.5, 3, 'DIJADWALKAN', NOW() - INTERVAL 12 HOUR),
('Rizal Kurnia', 'Jl. Pesanggrahan No. 104', 'Kembangan', '081122334455', 8.0, 1, 'SELESAI', NOW() - INTERVAL 3 DAY),
('Eko Prasetyo', 'Jl. Daan Mogot No. 50', 'Cengkareng', '089876543210', 65.0, 12, 'MENUNGGU', NOW() - INTERVAL 3 DAY),
('Rina Amelia', 'Jl. Kyai Tapa No. 1, Grogol', 'Grogol', '081299001122', 15.0, 3, 'SELESAI', NOW() - INTERVAL 2 DAY),
('Andi Wijaya', 'Jl. Outer Ring Road No. 11', 'Cengkareng', '081388776655', 38.0, 6, 'MENUNGGU', NOW() - INTERVAL 1 DAY);

-- 3. Insert Kendaraan
INSERT INTO kendaraan (plat_nomor, kapasitas_kg, status, zona_aktif) VALUES
('B 1234 PA', 150.0, 'TERSEDIA', 'Grogol'),
('B 5678 WB', 200.0, 'TERSEDIA', 'Palmerah'),
('B 9012 KJ', 100.0, 'TERSEDIA', 'Kebon Jeruk'),
('B 3456 KM', 120.0, 'BERTUGAS', 'Kembangan'),
('B 7890 CK', 250.0, 'MAINTENANCE', 'Cengkareng');

-- 4. Insert Jadwal Pickup (Historical & Active)
INSERT INTO jadwal_pickup (nasabah_id, kendaraan_id, prioritas_score, status, waktu_dispatch, waktu_selesai, berat_aktual_kg) VALUES
(7, 4, 30.5, 'SELESAI', NOW() - INTERVAL 3 DAY, NOW() - INTERVAL 3 DAY + INTERVAL 2 HOUR, 8.5),
(9, 1, 19.0, 'SELESAI', NOW() - INTERVAL 2 DAY, NOW() - INTERVAL 2 DAY + INTERVAL 1 HOUR, 16.0),
(6, 4, 35.8, 'DISPATCHED', NOW() - INTERVAL 1 HOUR, NULL, NULL);
