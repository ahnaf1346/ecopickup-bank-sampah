package com.ecopickup.controller;

import com.ecopickup.model.JadwalPickup;
import com.ecopickup.model.Kendaraan;
import com.ecopickup.model.Nasabah;
import com.ecopickup.repository.JadwalRepository;
import com.ecopickup.repository.KendaraanRepository;
import com.ecopickup.repository.NasabahRepository;
import com.ecopickup.service.DispatchService;
import com.ecopickup.service.GeofencingService;
import com.ecopickup.service.PriorityQueueService;
import com.ecopickup.util.AlertUtil;
import com.ecopickup.util.DatabaseConnection;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;

import java.util.List;
import java.util.Optional;
import java.util.PriorityQueue;

public class JadwalController {

    @FXML private TableView<JadwalPickup> tblJadwal;
    @FXML private TableColumn<JadwalPickup, Integer> colId;
    @FXML private TableColumn<JadwalPickup, String> colNasabah;
    @FXML private TableColumn<JadwalPickup, String> colKecamatan;
    @FXML private TableColumn<JadwalPickup, String> colArmada;
    @FXML private TableColumn<JadwalPickup, Double> colScore;
    @FXML private TableColumn<JadwalPickup, String> colStatus;

    // Override Form
    @FXML private TextField txtOverrideId;
    @FXML private TextField txtOverrideNasabah;
    @FXML private ComboBox<Kendaraan> cmbOverrideKendaraan;

    private final JadwalRepository jadwalRepo = new JadwalRepository();
    private final KendaraanRepository kendaraanRepo = new KendaraanRepository();
    private final NasabahRepository nasabahRepo = new NasabahRepository();
    
    private final PriorityQueueService pqService = new PriorityQueueService();
    private final DispatchService dispatchService = new DispatchService();
    private final GeofencingService geofenceService = new GeofencingService();

    private JadwalPickup selectedJadwal = null;

    @FXML
    public void initialize() {
        // Table columns binding
        colId.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getId()).asObject());
        colNasabah.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getNamaNasabah()));
        colKecamatan.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getKecamatanNasabah()));
        colArmada.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getPlatKendaraan()));
        colScore.setCellValueFactory(cellData -> new SimpleDoubleProperty(cellData.getValue().getPrioritasScore()).asObject());
        colStatus.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getStatus()));

        loadTableData();
        loadKendaraanCombobox();
    }

    private void loadTableData() {
        // Load active schedules (PENDING and DISPATCHED)
        List<JadwalPickup> all = jadwalRepo.findAll();
        List<JadwalPickup> active = all.stream()
                .filter(j -> !j.getStatus().equals("SELESAI"))
                .toList();
        tblJadwal.setItems(FXCollections.observableArrayList(active));
    }

    private void loadKendaraanCombobox() {
        List<Kendaraan> available = kendaraanRepo.findAvailable();
        cmbOverrideKendaraan.setItems(FXCollections.observableArrayList(available));
    }

    @FXML
    void handleTableClick(MouseEvent event) {
        selectedJadwal = tblJadwal.getSelectionModel().getSelectedItem();
        if (selectedJadwal != null) {
            txtOverrideId.setText(String.valueOf(selectedJadwal.getId()));
            txtOverrideNasabah.setText(selectedJadwal.getNamaNasabah());
            
            // Highlight matching vehicle in override combobox if available
            if (selectedJadwal.getKendaraan() != null) {
                cmbOverrideKendaraan.getSelectionModel().select(selectedJadwal.getKendaraan());
            }
        }
    }

    @FXML
    void handleAutoSchedule(ActionEvent event) {
        PriorityQueue<PriorityQueueService.NasabahWithScore> queue = pqService.getPriorityQueue();
        if (queue.isEmpty()) {
            AlertUtil.showWarning("Antrean Kosong", null, "Tidak ada nasabah menunggu penjemputan.");
            return;
        }

        List<Kendaraan> availableVehicles = kendaraanRepo.findAvailable();
        if (availableVehicles.isEmpty()) {
            AlertUtil.showWarning("Armada Penuh", null, "Tidak ada kendaraan tersedia saat ini untuk menjadwalkan any pickup.");
            return;
        }

        int matchCount = 0;
        
        // Loop and align PriorityQueue top elements to Vehicles
        while (!queue.isEmpty() && !availableVehicles.isEmpty()) {
            PriorityQueueService.NasabahWithScore pair = queue.poll();
            Nasabah nasabahPos = pair.nasabah();
            
            // Find matched vehicle (using Geofence verification)
            Kendaraan bestMatch = null;
            for (Kendaraan v : availableVehicles) {
                if (geofenceService.checkGeofence(v, nasabahPos)) {
                    bestMatch = v;
                    break;
                }
            }

            // Fallback to first vehicle if none matching geofence
            if (bestMatch == null) {
                bestMatch = availableVehicles.get(0);
            }

            // Register schedule
            JadwalPickup jp = new JadwalPickup();
            jp.setNasabahId(nasabahPos.getId());
            jp.setKendaraanId(bestMatch.getId());
            jp.setPrioritasScore(pair.score());
            jp.setStatus("PENDING");

            if (jadwalRepo.insert(jp)) {
                // Update states to lock bookings
                nasabahRepo.updateStatus(nasabahPos.getId(), "DIJADWALKAN");
                kendaraanRepo.updateStatus(bestMatch.getId(), "BERTUGAS");
                
                // Remove vehicle from available pool
                availableVehicles.remove(bestMatch);
                matchCount++;
            }
        }

        AlertUtil.showInfo(
            "Auto Schedule Selesai", 
            null, 
            "Berhasil menjadwalkan " + matchCount + " penugasan logistik baru berbasis prioritas tertinggi antrean."
        );
        
        loadTableData();
        loadKendaraanCombobox();
    }

    @FXML
    void handleDispatch(ActionEvent event) {
        if (selectedJadwal == null) {
            AlertUtil.showWarning("Pilih Jadwal", null, "Silakan pilih jadwal penjemputan di tabel.");
            return;
        }

        if (selectedJadwal.getStatus().equals("DISPATCHED")) {
            AlertUtil.showWarning("Sudah Didispatch", null, "Jadwal penjemputan terpilih sudah berada dalam status DISPATCHED.");
            return;
        }

        boolean ok = dispatchService.dispatchVehicle(
            selectedJadwal.getId(), 
            selectedJadwal.getNasabahId(), 
            selectedJadwal.getKendaraanId()
        );

        if (ok) {
            AlertUtil.showInfo("Dispatch Berhasil", null, "Armada " + selectedJadwal.getPlatKendaraan() + " telah diperintahkan meluncur ke lapangan!");
            loadTableData();
            clearForm();
        } else {
            AlertUtil.showError("Gagal Dispatch", null, "Kesalahan terjadi saat memproses status dispatch.");
        }
    }

    @FXML
    void handleComplete(ActionEvent event) {
        if (selectedJadwal == null) {
            AlertUtil.showWarning("Pilih Jadwal", null, "Silakan pilih jadwal penjemputan di tabel.");
            return;
        }

        if (!selectedJadwal.getStatus().equals("DISPATCHED")) {
            AlertUtil.showWarning("Gagal Selesai", null, "Hanya armada yang berstatus DISPATCHED yang dapat menyelesaikan tugas.");
            return;
        }

        // Prompt user to enter actual weight of garbage collected
        TextInputDialog dialog = new TextInputDialog(String.valueOf(selectedJadwal.getBeratNasabah()));
        dialog.setTitle("Konfirmasi Berat Sampah");
        dialog.setHeaderText("Selesaikan Penjemputan - " + selectedJadwal.getNamaNasabah());
        dialog.setContentText("Masukkan berat aktual hasil timbangan (kg):");

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent()) {
            double beratAktual;
            try {
                beratAktual = Double.parseDouble(result.get());
                if (beratAktual <= 0) throw new NumberFormatException();
            } catch (NumberFormatException e) {
                AlertUtil.showWarning("Input Salah", null, "Berat aktual sampah harus berupa angka positif!");
                return;
            }

            boolean ok = dispatchService.completePickup(
                selectedJadwal.getId(),
                selectedJadwal.getNasabahId(),
                selectedJadwal.getKendaraanId(),
                beratAktual
            );

            if (ok) {
                AlertUtil.showInfo("Pickup Selesai", null, "Tugas berhasil diselesaikan! Data sampah seberat " + beratAktual + " kg terinput!");
                loadTableData();
                loadKendaraanCombobox();
                clearForm();
            } else {
                AlertUtil.showError("Gagal", null, "Terjadi kesalahan internal saat menyelesaikan jadwal pickup.");
            }
        }
    }

    @FXML
    void handleOverrideSave(ActionEvent event) {
        if (selectedJadwal == null) {
            AlertUtil.showWarning("Pilih Jadwal", null, "Pilih jadwal penjemputan di tabel untuk dioverride.");
            return;
        }

        Kendaraan newVehicle = cmbOverrideKendaraan.getSelectionModel().getSelectedItem();
        if (newVehicle == null) {
            AlertUtil.showWarning("Pilih Armada", null, "Silakan pilih armada baru dalam combobox.");
            return;
        }

        // Perform geofence check as safety recommendation check
        if (!geofenceService.checkGeofence(newVehicle, selectedJadwal.getNasabah())) {
            boolean ignoreGeofence = AlertUtil.showConfirmation(
                "Peringatan Geofencing",
                "Armada Baru Diluar Zona Operasional Resmi",
                "Zona armada: " + newVehicle.getZonaAktif() + " | Zona nasabah: " + selectedJadwal.getKecamatanNasabah() + "\n" +
                "Apakah Anda yakin ingin mengabaikan (bypass) batas wilayah geofence?"
            );
            if (!ignoreGeofence) return;
        }

        // Update database swap vehicles
        int oldVehicleId = selectedJadwal.getKendaraanId();
        selectedJadwal.setKendaraanId(newVehicle.getId());
        selectedJadwal.setKendaraan(newVehicle);

        if (jadwalRepo.update(selectedJadwal)) {
            // Free the previous vehicle status, lease the new one
            kendaraanRepo.updateStatus(oldVehicleId, "TERSEDIA");
            kendaraanRepo.updateStatus(newVehicle.getId(), "BERTUGAS");

            AlertUtil.showInfo("Override Sukses", null, "Kombinasi armada berhasil dialihkan secara manual.");
            loadTableData();
            loadKendaraanCombobox();
            clearForm();
        } else {
            AlertUtil.showError("Gagal", null, "Gagal mengupdate manual override.");
        }
    }

    @FXML
    void handleDeleteJadwal(ActionEvent event) {
        if (selectedJadwal == null) {
            AlertUtil.showWarning("Pilih Jadwal", null, "Silakan pilih jadwal terlebih dahulu.");
            return;
        }

        boolean confirm = AlertUtil.showConfirmation("Batalkan Jadwal", null, "Apakah Anda yakin ingin membatalkan jadwal ini?");
        if (confirm) {
            // Restore States: Customer is waiting, vehicle is available
            nasabahRepo.updateStatus(selectedJadwal.getNasabahId(), "MENUNGGU");
            if (selectedJadwal.getKendaraanId() > 0) {
                kendaraanRepo.updateStatus(selectedJadwal.getKendaraanId(), "TERSEDIA");
            }

            // Direct execution statement deletion using table ID
            try (java.sql.Connection conn = DatabaseConnection.getConnection();
                 java.sql.PreparedStatement stmt = conn.prepareStatement("DELETE FROM jadwal_pickup WHERE id = ?")) {
                stmt.setInt(1, selectedJadwal.getId());
                stmt.executeUpdate();

                AlertUtil.showInfo("Dibatalkan", null, "Jadwal penjemputan berhasil dibatalkan. Nasabah masuk kembali ke Antrean.");
                loadTableData();
                loadKendaraanCombobox();
                clearForm();
            } catch (java.sql.SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private void clearForm() {
        txtOverrideId.clear();
        txtOverrideNasabah.clear();
        cmbOverrideKendaraan.getSelectionModel().clearSelection();
        selectedJadwal = null;
        tblJadwal.getSelectionModel().clearSelection();
    }
}
