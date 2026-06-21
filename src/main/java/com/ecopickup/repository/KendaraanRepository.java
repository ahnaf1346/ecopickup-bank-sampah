package com.ecopickup.repository;

import com.ecopickup.model.Kendaraan;
import com.ecopickup.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KendaraanRepository {

    public List<Kendaraan> findAll() {
        List<Kendaraan> list = new ArrayList<>();
        String sql = "SELECT * FROM kendaraan ORDER BY plat_nomor ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToKendaraan(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Kendaraan> findAvailable() {
        List<Kendaraan> list = new ArrayList<>();
        String sql = "SELECT * FROM kendaraan WHERE status = 'TERSEDIA' ORDER BY kapasitas_kg DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSetToKendaraan(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Kendaraan findById(int id) {
        String sql = "SELECT * FROM kendaraan WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToKendaraan(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean insert(Kendaraan k) {
        String sql = "INSERT INTO kendaraan (plat_nomor, kapasitas_kg, status, zona_aktif) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, k.getPlatNomor());
            stmt.setDouble(2, k.getKapasitasKg());
            stmt.setString(3, k.getStatus() != null ? k.getStatus() : "TERSEDIA");
            stmt.setString(4, k.getZonaAktif());

            int affected = stmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        k.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(Kendaraan k) {
        String sql = "UPDATE kendaraan SET plat_nomor = ?, kapasitas_kg = ?, status = ?, zona_aktif = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, k.getPlatNomor());
            stmt.setDouble(2, k.getKapasitasKg());
            stmt.setString(3, k.getStatus());
            stmt.setString(4, k.getZonaAktif());
            stmt.setInt(5, k.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateStatus(int id, String status) {
        String sql = "UPDATE kendaraan SET status = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM kendaraan WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private Kendaraan mapResultSetToKendaraan(ResultSet rs) throws SQLException {
        Kendaraan k = new Kendaraan();
        k.setId(rs.getInt("id"));
        k.setPlatNomor(rs.getString("plat_nomor"));
        k.setKapasitasKg(rs.getDouble("kapasitas_kg"));
        k.setStatus(rs.getString("status"));
        k.setZonaAktif(rs.getString("zona_aktif"));
        return k;
    }
}
