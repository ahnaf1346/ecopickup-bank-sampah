package com.ecopickup.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class MainLayoutController {

    @FXML private BorderPane contentArea;
    @FXML private Label lblHeaderTitle;
    @FXML private Label lblHeaderSubtitle;
    
    @FXML private Button btnDashboard;
    @FXML private Button btnAntrian;
    @FXML private Button btnNasabah;
    @FXML private Button btnKendaraan;
    @FXML private Button btnJadwal;
    @FXML private Button btnLaporan;

    private List<Button> navButtons;

    @FXML
    public void initialize() {
        navButtons = List.of(btnDashboard, btnAntrian, btnNasabah, btnKendaraan, btnJadwal, btnLaporan);
        
        // Setup today date layout
        LocalDate today = LocalDate.now();
        String formattedDate = today.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy"));
        lblHeaderSubtitle.setText("Logistics Control Panel | " + formattedDate);
        
        // Load default dashboard
        loadView("/fxml/Dashboard.fxml", "Dashboard Utama", btnDashboard);
    }

    @FXML
    void handleNavDashboard(ActionEvent event) {
        loadView("/fxml/Dashboard.fxml", "Dashboard Utama", btnDashboard);
    }

    @FXML
    void handleNavAntrian(ActionEvent event) {
        loadView("/fxml/Antrian.fxml", "Antrian Penjemputan (Priority Queue)", btnAntrian);
    }

    @FXML
    void handleNavNasabah(ActionEvent event) {
        loadView("/fxml/Nasabah.fxml", "Manajemen Data Nasabah", btnNasabah);
    }

    @FXML
    void handleNavKendaraan(ActionEvent event) {
        loadView("/fxml/Kendaraan.fxml", "Manajemen Armada Penjemput", btnKendaraan);
    }

    @FXML
    void handleNavJadwal(ActionEvent event) {
        loadView("/fxml/Jadwal.fxml", "Penjadwalan & Dispatching Kendaraan", btnJadwal);
    }

    @FXML
    void handleNavLaporan(ActionEvent event) {
        loadView("/fxml/Laporan.fxml", "Riwayat & Laporan Penjemputan", btnLaporan);
    }

    private void loadView(String fxmlPath, String headerTitle, Button activeButton) {
        try {
            // Set header
            lblHeaderTitle.setText(headerTitle);
            
            // Highlight active button
            for (Button btn : navButtons) {
                btn.getStyleClass().remove("sidebar-nav-item-active");
            }
            activeButton.getStyleClass().add("sidebar-nav-item-active");

            // Load sub FXML
            java.net.URL fxmlUrl = com.ecopickup.util.ResourceLoader.getResource(fxmlPath);
            if (fxmlUrl == null) {
                throw new java.io.FileNotFoundException("Gagal menemukan sub-view FXML: " + fxmlPath);
            }
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent view = loader.load();
            
            // Place inside contentArea center
            contentArea.setCenter(view);
            
        } catch (IOException e) {
            System.err.println("Error loading FXML view: " + fxmlPath);
            e.printStackTrace();
        }
    }
}
