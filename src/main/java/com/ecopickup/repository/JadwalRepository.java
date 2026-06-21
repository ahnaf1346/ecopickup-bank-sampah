package com.ecopickup.repository;

import com.ecopickup.model.JadwalPickup;
import com.ecopickup.model.Kendaraan;
import com.ecopickup.model.Nasabah;
import com.ecopickup.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class JadwalRepository {

    public List<JadwalPickup> findAll() {
        return findByQuery("SELECT j.*, n.nama, n.alamat, n.kecamatan, n.no_hp, n.estimasi_berat_kg, n.frekuensi_pickup, n.status as n_status, k.plat_nomor, k.kapasitas_kg, k.status as k_status, k.zona_aktif " +
                "FROM jadwal_pickup j " +
                "JOIN nasabah n ON j.nasabah_id = n.id " +
                "LEFT JOIN kendaraan k ON j.kendaraan_id = k.id " +
                "ORDER BY j.prioritas_score DESC, j.id DESC");
    }

    public List<JadwalPickup> findByStatus(String status) {
        return findByQuery("SELECT j.*, n.nama, n.alamat, n.kecamatan, n.no_hp, n.estimasi_berat_kg, n.frekuensi_pickup, n.status as n_status, k.plat_nomor, k.kapasitas_kg, k.status as k_status, k.zona_aktif " +
                "FROM jadwal_pickup j " +
                "JOIN nasabah n ON j.nasabah_id = n.id " +
                "LEFT JOIN kendaraan k ON j.kendaraan_id = k.id " +
                "WHERE j.status = '" + status + "' " +
                "ORDER BY j.prioritas_score DESC, j.id DESC");
    }

    private List<JadwalPickup> findByQuery(String sql) {
        List<JadwalPickup> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToJadwal(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean insert(JadwalPickup jp) {
        String sql = "INSERT INTO jadwal_pickup (nasabah_id, kendaraan_id, prioritas_score, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, jp.getNasabahId());
            if (jp.getKendaraanId() > 0) {
                stmt.setInt(2, jp.getKendaraanId());
            } else {
                stmt.setNull(2, Types.INTEGER);
            }
            stmt.setDouble(3, jp.getPrioritasScore());
            stmt.setString(4, jp.getStatus() != null ? jp.getStatus() : "PENDING");

            int affected = stmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        jp.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(JadwalPickup jp) {
        String sql = "UPDATE jadwal_pickup SET nasabah_id = ?, kendaraan_id = ?, prioritas_score = ?, status = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, jp.getNasabahId());
            if (jp.getKendaraanId() > 0) {
                stmt.setInt(2, jp.getKendaraanId());
            } else {
                stmt.setNull(2, Types.INTEGER);
            }
            stmt.setDouble(3, jp.getPrioritasScore());
            stmt.setString(4, jp.getStatus());
            stmt.setInt(5, jp.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean dispatch(int id) {
        // Dispatch transitions scheduling from PENDING to DISPATCHED
        String sql = "UPDATE jadwal_pickup SET status = 'DISPATCHED', waktu_dispatch = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setTimestamp(1, new Timestamp(System.currentTimeMillis()));
            stmt.setInt(2, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean complete(int id, double beratAktual) {
        // Completing scheduling: update status to SELESAI, set end time, set actual weight
        String sql = "UPDATE jadwal_pickup SET status = 'SELESAI', waktu_selesai = ?, berat_aktual_kg = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setTimestamp(1, new Timestamp(System.currentTimeMillis()));
            stmt.setDouble(2, beratAktual);
            stmt.setInt(3, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<JadwalPickup> findCompletedHistory(String rangeFilter, String zoneFilter, String vehiclePlat) {
        List<JadwalPickup> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT j.*, n.nama, n.alamat, n.kecamatan, n.no_hp, n.estimasi_berat_kg, n.frekuensi_pickup, n.status as n_status, k.plat_nomor, k.kapasitas_kg, k.status as k_status, k.zona_aktif " +
                "FROM jadwal_pickup j " +
                "JOIN nasabah n ON j.nasabah_id = n.id " +
                "LEFT JOIN kendaraan k ON j.kendaraan_id = k.id " +
                "WHERE j.status = 'SELESAI' "
        );

        if (zoneFilter != null && !zoneFilter.equals("Semua Wilayah") && !zoneFilter.trim().isEmpty()) {
            sql.append("AND n.kecamatan = ? ");
        }
        if (vehiclePlat != null && !vehiclePlat.equals("Semua Kendaraan") && !vehiclePlat.trim().isEmpty()) {
            sql.append("AND k.plat_nomor = ? ");
        }
        
        // Dynamic time filtering
        if (rangeFilter != null) {
            switch (rangeFilter) {
                case "Hari Ini" -> sql.append("AND DATE(j.waktu_selesai) = CURDATE() ");
                case "Minggu Ini" -> sql.append("AND j.waktu_selesai >= DATE_SUB(NOW(), INTERVAL 7 DAY) ");
                case "Bulan Ini" -> sql.append("AND j.waktu_selesai >= DATE_SUB(NOW(), INTERVAL 30 DAY) ");
            }
        }

        sql.append("ORDER BY j.waktu_selesai DESC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            
            int index = 1;
            if (zoneFilter != null && !zoneFilter.equals("Semua Wilayah") && !zoneFilter.trim().isEmpty()) {
                stmt.setString(index++, zoneFilter);
            }
            if (vehiclePlat != null && !vehiclePlat.equals("Semua Kendaraan") && !vehiclePlat.trim().isEmpty()) {
                stmt.setString(index++, vehiclePlat);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToJadwal(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private JadwalPickup mapResultSetToJadwal(ResultSet rs) throws SQLException {
        JadwalPickup j = new JadwalPickup();
        j.setId(rs.getInt("id"));
        j.setNasabahId(rs.getInt("nasabah_id"));
        j.setKendaraanId(rs.getInt("kendaraan_id"));
        j.setPrioritasScore(rs.getDouble("prioritas_score"));
        j.setStatus(rs.getString("status"));
        
        Timestamp tDispatch = rs.getTimestamp("waktu_dispatch");
        if (tDispatch != null) {
            j.setWaktuDispatch(tDispatch.toLocalDateTime());
        }
        Timestamp tSelesai = rs.getTimestamp("waktu_selesai");
        if (tSelesai != null) {
            j.setWaktuSelesai(tSelesai.toLocalDateTime());
        }
        j.setBeratAktualKg(rs.getDouble("berat_aktual_kg"));

        // Map Nasabah Object
        Nasabah n = new Nasabah();
        n.setId(rs.getInt("nasabah_id"));
        n.setNama(rs.getString("nama"));
        n.setAlamat(rs.getString("alamat"));
        n.setKecamatan(rs.getString("kecamatan"));
        n.setNoHp(rs.getString("no_hp"));
        n.setEstimasiBeratKg(rs.getDouble("estimasi_berat_kg"));
        n.setFrekuensiPickup(rs.getInt("frekuensi_pickup"));
        n.setStatus(rs.getString("n_status"));
        j.setNasabah(n);

        // Map Kendaraan Object if available
        int kId = rs.getInt("kendaraan_id");
        if (kId > 0) {
            Kendaraan k = new Kendaraan();
            k.setId(kId);
            k.setPlatNomor(rs.getString("plat_nomor"));
            k.setKapasitasKg(rs.getDouble("kapasitas_kg"));
            k.setStatus(rs.getString("k_status"));
            k.setZonaAktif(rs.getString("zona_aktif"));
            j.setKendaraan(k);
        }

        return j;
    }
}
