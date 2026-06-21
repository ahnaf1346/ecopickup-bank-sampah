package com.ecopickup.repository;

import com.ecopickup.model.Nasabah;
import com.ecopickup.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NasabahRepository {

    public List<Nasabah> findAll() {
        List<Nasabah> list = new ArrayList<>();
        String sql = "SELECT * FROM nasabah ORDER BY tanggal_daftar DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToNasabah(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Nasabah findById(int id) {
        String sql = "SELECT * FROM nasabah WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToNasabah(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Nasabah> findByStatus(String status) {
        List<Nasabah> list = new ArrayList<>();
        String sql = "SELECT * FROM nasabah WHERE status = ? ORDER BY estimasi_berat_kg DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToNasabah(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Nasabah> searchAndFilter(String keyword, String zone) {
        List<Nasabah> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM nasabah WHERE 1=1 ");
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (nama LIKE ? OR no_hp LIKE ? OR alamat LIKE ?) ");
        }
        if (zone != null && !zone.equals("Semua Wilayah") && !zone.trim().isEmpty()) {
            sql.append("AND kecamatan = ? ");
        }
        sql.append("ORDER BY tanggal_daftar DESC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            
            int index = 1;
            if (keyword != null && !keyword.trim().isEmpty()) {
                String search = "%" + keyword.trim() + "%";
                stmt.setString(index++, search);
                stmt.setString(index++, search);
                stmt.setString(index++, search);
            }
            if (zone != null && !zone.equals("Semua Wilayah") && !zone.trim().isEmpty()) {
                stmt.setString(index++, zone);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToNasabah(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean insert(Nasabah nasabah) {
        String sql = "INSERT INTO nasabah (nama, alamat, kecamatan, no_hp, estimasi_berat_kg, frekuensi_pickup, status, tanggal_daftar) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, nasabah.getNama());
            stmt.setString(2, nasabah.getAlamat());
            stmt.setString(3, nasabah.getKecamatan());
            stmt.setString(4, nasabah.getNoHp());
            stmt.setDouble(5, nasabah.getEstimasiBeratKg());
            stmt.setInt(6, nasabah.getFrekuensiPickup());
            stmt.setString(7, nasabah.getStatus() != null ? nasabah.getStatus() : "MENUNGGU");
            stmt.setTimestamp(8, nasabah.getTanggalDaftar() != null ? Timestamp.valueOf(nasabah.getTanggalDaftar()) : new Timestamp(System.currentTimeMillis()));

            int row = stmt.executeUpdate();
            if (row > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        nasabah.setId(generatedKeys.getInt(1));
                    }
                }
                updateZonaTotalNasabah(nasabah.getKecamatan());
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(Nasabah nasabah) {
        String sql = "UPDATE nasabah SET nama = ?, alamat = ?, kecamatan = ?, no_hp = ?, estimasi_berat_kg = ?, frekuensi_pickup = ?, status = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nasabah.getNama());
            stmt.setString(2, nasabah.getAlamat());
            stmt.setString(3, nasabah.getKecamatan());
            stmt.setString(4, nasabah.getNoHp());
            stmt.setDouble(5, nasabah.getEstimasiBeratKg());
            stmt.setInt(6, nasabah.getFrekuensiPickup());
            stmt.setString(7, nasabah.getStatus());
            stmt.setInt(8, nasabah.getId());

            int affected = stmt.executeUpdate();
            if (affected > 0) {
                updateZonaTotalNasabah(nasabah.getKecamatan());
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int id) {
        Nasabah n = findById(id);
        String sql = "DELETE FROM nasabah WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            int affected = stmt.executeUpdate();
            if (affected > 0 && n != null) {
                updateZonaTotalNasabah(n.getKecamatan());
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateStatus(int id, String status) {
        String sql = "UPDATE nasabah SET status = ?, last_pickup = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            if (status.equals("SELESAI")) {
                stmt.setTimestamp(2, new Timestamp(System.currentTimeMillis()));
            } else {
                stmt.setNull(2, Types.TIMESTAMP);
            }
            stmt.setInt(3, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private void updateZonaTotalNasabah(String zoneName) {
        String sqlCount = "SELECT COUNT(*) FROM nasabah WHERE kecamatan = ?";
        String sqlUpdate = "UPDATE zona_wilayah SET total_nasabah = ? WHERE nama_zona = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmtCount = conn.prepareStatement(sqlCount);
             PreparedStatement stmtUpdate = conn.prepareStatement(sqlUpdate)) {
            stmtCount.setString(1, zoneName);
            try (ResultSet rs = stmtCount.executeQuery()) {
                if (rs.next()) {
                    int count = rs.getInt(1);
                    stmtUpdate.setInt(1, count);
                    stmtUpdate.setString(2, zoneName);
                    stmtUpdate.executeUpdate();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private Nasabah mapResultSetToNasabah(ResultSet rs) throws SQLException {
        Nasabah n = new Nasabah();
        n.setId(rs.getInt("id"));
        n.setNama(rs.getString("nama"));
        n.setAlamat(rs.getString("alamat"));
        n.setKecamatan(rs.getString("kecamatan"));
        n.setNoHp(rs.getString("no_hp"));
        n.setEstimasiBeratKg(rs.getDouble("estimasi_berat_kg"));
        n.setFrekuensiPickup(rs.getInt("frekuensi_pickup"));
        n.setStatus(rs.getString("status"));
        
        Timestamp tDaftar = rs.getTimestamp("tanggal_daftar");
        if (tDaftar != null) {
            n.setTanggalDaftar(tDaftar.toLocalDateTime());
        }
        
        Timestamp tLast = rs.getTimestamp("last_pickup");
        if (tLast != null) {
            n.setLastPickup(tLast.toLocalDateTime());
        }
        return n;
    }
}
