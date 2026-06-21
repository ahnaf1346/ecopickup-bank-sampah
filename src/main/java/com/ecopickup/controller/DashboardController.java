package com.ecopickup.controller;

import com.ecopickup.model.Nasabah;
import com.ecopickup.service.PriorityQueueService;
import com.ecopickup.util.DatabaseConnection;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.paint.Color;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;

public class DashboardController {

    @FXML private Label lblTotalRequest;
    @FXML private Label lblVehiclesActive;
    @FXML private Label lblZonesCount;
    @FXML private Label lblAvgWait;

    @FXML private Canvas mapCanvas;

    @FXML private TableView<PriorityQueueService.NasabahWithScore> tblPriorityQueue;
    @FXML private TableColumn<PriorityQueueService.NasabahWithScore, Integer> colNo;
    @FXML private TableColumn<PriorityQueueService.NasabahWithScore, String> colNama;
    @FXML private TableColumn<PriorityQueueService.NasabahWithScore, String> colWilayah;
    @FXML private TableColumn<PriorityQueueService.NasabahWithScore, Double> colBerat;
    @FXML private TableColumn<PriorityQueueService.NasabahWithScore, Double> colScore;

    private final PriorityQueueService pqService = new PriorityQueueService();

    @FXML
    public void initialize() {
        loadStatistics();
        loadPriorityQueueTable();
        drawSafetyMap();
    }

    private void loadStatistics() {
        int totalRequests = 0;
        int activeVehicles = 0;
        int totalVehicles = 0;
        int activeZones = 0;
        double avgWaitHours = 0.0;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt1 = conn.prepareStatement("SELECT COUNT(*) FROM nasabah WHERE status = 'MENUNGGU'");
             PreparedStatement stmt2 = conn.prepareStatement("SELECT COUNT(*) FROM kendaraan WHERE status = 'BERTUGAS'");
             PreparedStatement stmt3 = conn.prepareStatement("SELECT COUNT(*) FROM kendaraan");
             PreparedStatement stmt4 = conn.prepareStatement("SELECT COUNT(*) FROM zona_wilayah");
             PreparedStatement stmt5 = conn.prepareStatement(
                     "SELECT AVG(TIMESTAMPDIFF(HOUR, tanggal_daftar, NOW())) FROM nasabah WHERE status = 'MENUNGGU'")) {

            try (ResultSet rs = stmt1.executeQuery()) { if (rs.next()) totalRequests = rs.getInt(1); }
            try (ResultSet rs = stmt2.executeQuery()) { if (rs.next()) activeVehicles = rs.getInt(1); }
            try (ResultSet rs = stmt3.executeQuery()) { if (rs.next()) totalVehicles = rs.getInt(1); }
            try (ResultSet rs = stmt4.executeQuery()) { if (rs.next()) activeZones = rs.getInt(1); }
            try (ResultSet rs = stmt5.executeQuery()) { if (rs.next()) avgWaitHours = rs.getDouble(1); }

        } catch (SQLException e) {
            System.err.println("Failed to load statistics: " + e.getMessage());
        }

        lblTotalRequest.setText(String.valueOf(totalRequests));
        lblVehiclesActive.setText(activeVehicles + " / " + totalVehicles);
        lblZonesCount.setText(activeZones + " Wilayah");
        lblAvgWait.setText(String.format("%.1f Jam", avgWaitHours));
    }

    private void loadPriorityQueueTable() {
        PriorityQueue<PriorityQueueService.NasabahWithScore> pq = pqService.getPriorityQueue();
        ObservableList<PriorityQueueService.NasabahWithScore> data = FXCollections.observableArrayList();
        
        int limit = 5;
        while (!pq.isEmpty() && limit > 0) {
            data.add(pq.poll());
            limit--;
        }

        colNo.setCellValueFactory(cellData -> new SimpleIntegerProperty(tblPriorityQueue.getItems().indexOf(cellData.getValue()) + 1).asObject());
        colNama.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().nasabah().getNama()));
        colWilayah.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().nasabah().getKecamatan()));
        colBerat.setCellValueFactory(cellData -> new SimpleDoubleProperty(cellData.getValue().nasabah().getEstimasiBeratKg()).asObject());
        colScore.setCellValueFactory(cellData -> new SimpleDoubleProperty(cellData.getValue().score()).asObject());

        tblPriorityQueue.setItems(data);
        
        // Re-number ranks correctly
        tblPriorityQueue.setRowFactory(tv -> new TableRowWithIndex());
    }

    private static class TableRowWithIndex extends javafx.scene.control.TableRow<PriorityQueueService.NasabahWithScore> {
        @Override
        protected void updateItem(PriorityQueueService.NasabahWithScore item, boolean empty) {
            super.updateItem(item, empty);
            if (!empty) {
                // Keep default styles
            }
        }
    }

    private void drawSafetyMap() {
        GraphicsContext gc = mapCanvas.getGraphicsContext2D();
        double w = mapCanvas.getWidth();
        double h = mapCanvas.getHeight();

        // Clear background
        gc.setFill(Color.web("#FAFAFA"));
        gc.fillRect(0, 0, w, h);

        // Draw grids for decoration
        gc.setStroke(Color.web("#E0E0E0"));
        gc.setLineWidth(1);
        for (int i = 0; i < w; i += 40) {
            gc.strokeLine(i, 0, i, h);
        }
        for (int i = 0; i < h; i += 40) {
            gc.strokeLine(0, i, w, i);
        }

        // Draw decorative lines for compass
        gc.setStroke(Color.web("#BDBDBD"));
        gc.strokeOval(w - 50, 20, 30, 30);
        gc.fillText("N", w - 40, 16);

        // Fetch regions and their current database urgency levels
        List<ZonePoint> zones = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM zona_wilayah")) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String name = rs.getString("nama_zona");
                int level = rs.getInt("urgensi_level");
                int qty = rs.getInt("total_nasabah");
                
                // Map the subdistricts to coordinate locations
                switch (name) {
                    case "Grogol" -> zones.add(new ZonePoint(name, level, qty, 50, 60));
                    case "Palmerah" -> zones.add(new ZonePoint(name, level, qty, 190, 70));
                    case "Kebon Jeruk" -> zones.add(new ZonePoint(name, level, qty, 80, 150));
                    case "Kembangan" -> zones.add(new ZonePoint(name, level, qty, 230, 150));
                    case "Cengkareng" -> zones.add(new ZonePoint(name, level, qty, 150, 200));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Draw boundaries/shapes
        for (ZonePoint zp : zones) {
            Color zoneColor;
            Color strokeColor;
            switch (zp.urgencyLevel) {
                case 3 -> {
                    zoneColor = Color.web("#D32F2F", 0.5); // Red Danger
                    strokeColor = Color.web("#D32F2F");
                }
                case 2 -> {
                    zoneColor = Color.web("#FF8F00", 0.5); // Amber Warning
                    strokeColor = Color.web("#FF8F00");
                }
                default -> {
                    zoneColor = Color.web("#76C442", 0.5); // Fresh Green
                    strokeColor = Color.web("#76C442");
                }
            }

            // Draw zone coverage circular footprint
            gc.setFill(zoneColor);
            gc.fillOval(zp.x - 25, zp.y - 25, 50, 50);

            gc.setStroke(strokeColor);
            gc.setLineWidth(2);
            gc.strokeOval(zp.x - 25, zp.y - 25, 50, 50);

            // Draw Label text
            gc.setFill(Color.web("#212121"));
            gc.setFont(javafx.scene.text.Font.font("System", javafx.scene.text.FontWeight.BOLD, 10));
            gc.fillText(zp.name, zp.x - 20, zp.y + 4);
            
            // Draw Sub text inside bubble
            gc.setFont(javafx.scene.text.Font.font("System", 8));
            gc.setFill(Color.web("#333333"));
            gc.fillText("(" + zp.totalNasabah + " nsbh)", zp.x - 18, zp.y + 14);
        }
    }

    private record ZonePoint(String name, int urgencyLevel, int totalNasabah, double x, double y) {}
}
