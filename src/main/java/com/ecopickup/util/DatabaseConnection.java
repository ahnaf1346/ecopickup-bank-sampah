package com.ecopickup.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class DatabaseConnection {
    private static HikariDataSource dataSource;

    static {
        Properties props = new Properties();
        // Load properties with default values
        props.setProperty("db.url", "jdbc:mysql://localhost:3306/ecopickup_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true");
        props.setProperty("db.username", "root");
        props.setProperty("db.password", "");

        try (InputStream input = DatabaseConnection.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input != null) {
                props.load(input);
            }
        } catch (Exception e) {
            System.out.println("No config.properties found, using default credentials (root with blank password)");
        }

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(props.getProperty("db.url"));
        config.setUsername(props.getProperty("db.username"));
        config.setPassword(props.getProperty("db.password"));
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);
        config.setConnectionTimeout(30000);
        config.setIdleTimeout(600000);
        
        // Optimize MySQL statements
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");

        try {
            dataSource = new HikariDataSource(config);
            autoCreateTables();
        } catch (Exception e) {
            System.err.println("Database initialization failed. Please make sure MySQL is running on port 3306.");
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        if (dataSource == null) {
            throw new SQLException("HikariDataSource is not initialized. Check MySQL service.");
        }
        return dataSource.getConnection();
    }

    public static void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }

    private static void autoCreateTables() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            System.out.println("Verifying database schema...");

            // 1. Create Zona Wilayah table
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS zona_wilayah (
                  id INT AUTO_INCREMENT PRIMARY KEY,
                  nama_zona VARCHAR(50) UNIQUE,
                  urgensi_level INT DEFAULT 1,
                  total_nasabah INT DEFAULT 0
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
            """);

            // 2. Create Nasabah table
            stmt.executeUpdate("""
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
            """);

            // 3. Create Kendaraan table
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS kendaraan (
                  id INT AUTO_INCREMENT PRIMARY KEY,
                  plat_nomor VARCHAR(20) UNIQUE NOT NULL,
                  kapasitas_kg DOUBLE NOT NULL,
                  status ENUM('TERSEDIA','BERTUGAS','MAINTENANCE') DEFAULT 'TERSEDIA',
                  zona_aktif VARCHAR(50)
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
            """);

            // 4. Create Jadwal Pickup table
            stmt.executeUpdate("""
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
            """);

            // 5. Seed default zones if empty
            var rs = stmt.executeQuery("SELECT COUNT(*) FROM zona_wilayah");
            if (rs.next() && rs.getInt(1) == 0) {
                System.out.println("Seeding default zones...");
                stmt.executeUpdate("INSERT INTO zona_wilayah (nama_zona, urgensi_level, total_nasabah) VALUES ('Grogol', 3, 0)");
                stmt.executeUpdate("INSERT INTO zona_wilayah (nama_zona, urgensi_level, total_nasabah) VALUES ('Palmerah', 2, 0)");
                stmt.executeUpdate("INSERT INTO zona_wilayah (nama_zona, urgensi_level, total_nasabah) VALUES ('Kebon Jeruk', 1, 0)");
                stmt.executeUpdate("INSERT INTO zona_wilayah (nama_zona, urgensi_level, total_nasabah) VALUES ('Kembangan', 2, 0)");
                stmt.executeUpdate("INSERT INTO zona_wilayah (nama_zona, urgensi_level, total_nasabah) VALUES ('Cengkareng', 3, 0)");
            }

            // 6. Seed mock customers & vehicles if empty to make the demo active out of the box
            var rsNasabah = stmt.executeQuery("SELECT COUNT(*) FROM nasabah");
            if (rsNasabah.next() && rsNasabah.getInt(1) == 0) {
                System.out.println("Seeding initial data...");
                stmt.executeUpdate("""
                    INSERT INTO nasabah (nama, alamat, kecamatan, no_hp, estimasi_berat_kg, frekuensi_pickup, status) VALUES
                    ('Budi Santoso', 'Jl. Muwardi No. 12, Grogol', 'Grogol', '081234567890', 25.5, 4, 'MENUNGGU'),
                    ('Siti Rahma', 'Jl. Kemanggisan No. 4, Palmerah', 'Palmerah', '081398765432', 45.0, 8, 'MENUNGGU'),
                    ('Agus Wijaya', 'Jl. Lapangan Bola No. 5, Kebon Jeruk', 'Kebon Jeruk', '081987654321', 12.0, 2, 'MENUNGGU'),
                    ('Dewi Lestari', 'Jl. Grogol Raya No. 42', 'Grogol', '085712345678', 50.0, 10, 'MENUNGGU'),
                    ('Hendra Wijaya', 'Jl. Palmerah Barat No. 19', 'Palmerah', '082134561234', 30.0, 5, 'MENUNGGU'),
                    ('Yanti Shanti', 'Jl. Meruya Ilir No. 8', 'Kembangan', '081345229988', 18.5, 3, 'MENUNGGU'),
                    ('Eko Prasetyo', 'Jl. Daan Mogot No. 50', 'Cengkareng', '089876543210', 65.0, 12, 'MENUNGGU'),
                    ('Andi Wijaya', 'Jl. Outer Ring Road No. 11', 'Cengkareng', '081388776655', 38.0, 6, 'MENUNGGU');
                """);
            }

            var rsKendaraan = stmt.executeQuery("SELECT COUNT(*) FROM kendaraan");
            if (rsKendaraan.next() && rsKendaraan.getInt(1) == 0) {
                stmt.executeUpdate("""
                    INSERT INTO kendaraan (plat_nomor, kapasitas_kg, status, zona_aktif) VALUES
                    ('B 1234 PA', 150.0, 'TERSEDIA', 'Grogol'),
                    ('B 5678 WB', 200.0, 'TERSEDIA', 'Palmerah'),
                    ('B 9012 KJ', 100.0, 'TERSEDIA', 'Kebon Jeruk'),
                    ('B 3456 KM', 120.0, 'TERSEDIA', 'Kembangan');
                """);
            }
            
            System.out.println("Database schema checked and seed data verified successfully!");
        } catch (SQLException e) {
            System.err.println("Error verifying or creating tables: " + e.getMessage());
        }
    }
}
