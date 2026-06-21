package com.ecopickup.service;

import com.ecopickup.model.Nasabah;
import com.ecopickup.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

public class PriorityQueueService {

    // Retrieve active urgencies of zones dynamically of MySQL
    private Map<String, Integer> getZoneUrgencies() {
        Map<String, Integer> map = new HashMap<>();
        String sql = "SELECT nama_zona, urgensi_level FROM zona_wilayah";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("nama_zona"), rs.getInt("urgensi_level"));
            }
        } catch (SQLException e) {
            System.err.println("Failed to read zone urgencies: " + e.getMessage());
        }
        return map;
    }

    /**
     * Calculates priority score dynamically for a Nasabah.
     * Score components:
     * 1. Customer Waste Capacity (kg) - weight 0.5
     * 2. Zone Urgency level (1-3) - weight 0.3 (levels multiplied for scaling)
     * 3. Waiting time (hours since registered/queued) - weight 0.2
     */
    public double calculatePriorityScore(Nasabah n, int zoneUrgencyLevel) {
        // Component A: Capacity (kg)
        double capacityScore = n.getEstimasiBeratKg() * 0.5;

        // Component B: Zone Urgency (1 = Green, 2 = Amber, 3 = Red)
        double zoneScore = zoneUrgencyLevel * 15.0 * 0.3;

        // Component C: Dynamic Waiting Time (hours since date registered)
        long hoursWaiting = 1;
        if (n.getTanggalDaftar() != null) {
            hoursWaiting = Duration.between(n.getTanggalDaftar(), LocalDateTime.now()).toHours();
            if (hoursWaiting < 0) hoursWaiting = 0; // Guard against offset differences
        }
        double waitingScore = Math.min(hoursWaiting, 120) * 0.5 * 0.2; // Cap at 120 hours maximum wait benefit

        return capacityScore + zoneScore + waitingScore;
    }

    /**
     * Build and return a PriorityQueue of waiting customers ordered by highest priority score.
     */
    public PriorityQueue<NasabahWithScore> getPriorityQueue() {
        Map<String, Integer> zoneUrgencies = getZoneUrgencies();
        
        // PriorityQueue comparing descending order of priority scores
        PriorityQueue<NasabahWithScore> queue = new PriorityQueue<>(
            Comparator.comparingDouble(NasabahWithScore::score).reversed()
        );

        String sql = "SELECT * FROM nasabah WHERE status = 'MENUNGGU'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                double estimasi_berat = rs.getDouble("estimasi_berat_kg");
                String kecamatan = rs.getString("kecamatan");
                int urgency = zoneUrgencies.getOrDefault(kecamatan, 1);
                
                Nasabah n = new Nasabah();
                n.setId(rs.getInt("id"));
                n.setNama(rs.getString("nama"));
                n.setAlamat(rs.getString("alamat"));
                n.setKecamatan(kecamatan);
                n.setNoHp(rs.getString("no_hp"));
                n.setEstimasiBeratKg(estimasi_berat);
                n.setFrekuensiPickup(rs.getInt("frekuensi_pickup"));
                n.setStatus(rs.getString("status"));
                
                java.sql.Timestamp ts = rs.getTimestamp("tanggal_daftar");
                if (ts != null) {
                    n.setTanggalDaftar(ts.toLocalDateTime());
                }

                double score = calculatePriorityScore(n, urgency);
                queue.add(new NasabahWithScore(n, score));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return queue;
    }

    // Helper Record for queue elements pairing Nasabah and their dynamic score
    public record NasabahWithScore(Nasabah nasabah, double score) {}
}
