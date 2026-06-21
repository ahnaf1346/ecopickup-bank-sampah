package com.ecopickup.service;

import com.ecopickup.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;

public class DispatchService {

    /**
     * Executes vehicle dispatching.
     * Transitions:
     * - Nasabah: DIJADWALKAN
     * - Kendaraan: BERTUGAS
     * - Jadwal Pickup: DISPATCHED with current timestamp
     */
    public boolean dispatchVehicle(int jpId, int nasabahId, int kendaraanId) {
        String updateJp = "UPDATE jadwal_pickup SET status = 'DISPATCHED', waktu_dispatch = ? WHERE id = ?";
        String updateNasabah = "UPDATE nasabah SET status = 'DIJADWALKAN' WHERE id = ?";
        String updateKendaraan = "UPDATE kendaraan SET status = 'BERTUGAS' WHERE id = ?";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps1 = conn.prepareStatement(updateJp);
                 PreparedStatement ps2 = conn.prepareStatement(updateNasabah);
                 PreparedStatement ps3 = conn.prepareStatement(updateKendaraan)) {
                
                ps1.setTimestamp(1, new Timestamp(System.currentTimeMillis()));
                ps1.setInt(2, jpId);
                ps1.executeUpdate();

                ps2.setInt(1, nasabahId);
                ps2.executeUpdate();

                ps3.setInt(1, kendaraanId);
                ps3.executeUpdate();

                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                ex.printStackTrace();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
        return false;
    }

    /**
     * Completes active dispatch job.
     * Transitions:
     * - Nasabah: SELESAI, set last_pickup to now
     * - Kendaraan: TERSEDIA
     * - Jadwal Pickup: SELESAI, set waktu_selesai and actual weight
     */
    public boolean completePickup(int jpId, int nasabahId, int kendaraanId, double beratAktualKg) {
        String updateJp = "UPDATE jadwal_pickup SET status = 'SELESAI', waktu_selesai = ?, berat_aktual_kg = ? WHERE id = ?";
        String updateNasabah = "UPDATE nasabah SET status = 'SELESAI', last_pickup = ? WHERE id = ?";
        String updateKendaraan = "UPDATE kendaraan SET status = 'TERSEDIA' WHERE id = ?";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            Timestamp now = new Timestamp(System.currentTimeMillis());

            try (PreparedStatement ps1 = conn.prepareStatement(updateJp);
                 PreparedStatement ps2 = conn.prepareStatement(updateNasabah);
                 PreparedStatement ps3 = conn.prepareStatement(updateKendaraan)) {
                
                ps1.setTimestamp(1, now);
                ps1.setDouble(2, beratAktualKg);
                ps1.setInt(3, jpId);
                ps1.executeUpdate();

                ps2.setTimestamp(1, now);
                ps2.setInt(2, nasabahId);
                ps2.executeUpdate();

                ps3.setInt(1, kendaraanId);
                ps3.executeUpdate();

                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                ex.printStackTrace();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
        return false;
    }
}
