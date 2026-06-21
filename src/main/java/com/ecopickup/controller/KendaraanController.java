package com.ecopickup.controller;

import com.ecopickup.model.Kendaraan;
import com.ecopickup.repository.KendaraanRepository;
import com.ecopickup.util.AlertUtil;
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

public class KendaraanController {

    @FXML private TextField txtPlat;
    @FXML private TextField txtKapasitas;
    @FXML private ComboBox<String> cmbZona;
    @FXML private ComboBox<String> cmbStatus;

    @FXML private Button btnSave;
    @FXML private Button btnClear;
    @FXML private Button btnDelete;

    @FXML private TableView<Kendaraan> tblKendaraan;
    @FXML private TableColumn<Kendaraan, Integer> colId;
    @FXML private TableColumn<Kendaraan, String> colPlat;
    @FXML private TableColumn<Kendaraan, Double> colKapasitas;
    @FXML private TableColumn<Kendaraan, String> colZona;
    @FXML private TableColumn<Kendaraan, String> colStatus;

    private final KendaraanRepository kendaraanRepo = new KendaraanRepository();
    private Kendaraan selectedKendaraan = null;

    private final String[] zonesList = {"Grogol", "Palmerah", "Kebon Jeruk", "Kembangan", "Cengkareng"};
    private final String[] statusList = {"TERSEDIA", "BERTUGAS", "MAINTENANCE"};

    @FXML
    public void initialize() {
        cmbZona.setItems(FXCollections.observableArrayList(zonesList));
        cmbStatus.setItems(FXCollections.observableArrayList(statusList));

        colId.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getId()).asObject());
        colPlat.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getPlatNomor()));
        colKapasitas.setCellValueFactory(cellData -> new SimpleDoubleProperty(cellData.getValue().getKapasitasKg()).asObject());
        colZona.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getZonaAktif()));
        colStatus.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getStatus()));

        loadTableData();
    }

    private void loadTableData() {
        List<Kendaraan> list = kendaraanRepo.findAll();
        tblKendaraan.setItems(FXCollections.observableArrayList(list));
    }

    @FXML
    void handleTableClick(MouseEvent event) {
        selectedKendaraan = tblKendaraan.getSelectionModel().getSelectedItem();
        if (selectedKendaraan != null) {
            txtPlat.setText(selectedKendaraan.getPlatNomor());
            txtKapasitas.setText(String.valueOf(selectedKendaraan.getKapasitasKg()));
            cmbZona.getSelectionModel().select(selectedKendaraan.getZonaAktif());
            cmbStatus.getSelectionModel().select(selectedKendaraan.getStatus());
            btnSave.setText("✏ Update");
        }
    }

    @FXML
    void handleClear(ActionEvent event) {
        clearForm();
    }

    private void clearForm() {
        txtPlat.clear();
        txtKapasitas.clear();
        cmbZona.getSelectionModel().clearSelection();
        cmbStatus.getSelectionModel().clearSelection();
        selectedKendaraan = null;
        btnSave.setText("💾 Simpan");
        tblKendaraan.getSelectionModel().clearSelection();
    }

    @FXML
    void handleDelete(ActionEvent event) {
        if (selectedKendaraan == null) {
            AlertUtil.showWarning("Pilih Data", null, "Silakan pilih armada di tabel yang ingin dihapus.");
            return;
        }

        boolean confirm = AlertUtil.showConfirmation(
            "Konfirmasi Hapus",
            null,
            "Apakah Anda yakin ingin menghapus armada: " + selectedKendaraan.getPlatNomor() + "?"
        );

        if (confirm) {
            if (kendaraanRepo.delete(selectedKendaraan.getId())) {
                AlertUtil.showInfo("Sukses", null, "Armada berhasil dihapus.");
                clearForm();
                loadTableData();
            } else {
                AlertUtil.showError("Gagal", null, "Gagal menghapus data armada.");
            }
        }
    }

    @FXML
    void handleSave(ActionEvent event) {
        String plat = txtPlat.getText().trim().toUpperCase();
        String kapasitasStr = txtKapasitas.getText().trim();
        String zona = cmbZona.getSelectionModel().getSelectedItem();
        String status = cmbStatus.getSelectionModel().getSelectedItem();

        if (plat.isEmpty() || kapasitasStr.isEmpty() || zona == null || status == null) {
            AlertUtil.showWarning("Input Kurang Lengkap", null, "Semua formulir isian wajib diisi!");
            return;
        }

        double kapasitas;
        try {
            kapasitas = Double.parseDouble(kapasitasStr);
            if (kapasitas <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            AlertUtil.showWarning("Input Salah", null, "Kapasitas angkut harus berupa angka positif!");
            return;
        }

        if (selectedKendaraan == null) {
            // INSERT Mode
            Kendaraan k = new Kendaraan();
            k.setPlatNomor(plat);
            k.setKapasitasKg(kapasitas);
            k.setZonaAktif(zona);
            k.setStatus(status);

            if (kendaraanRepo.insert(k)) {
                AlertUtil.showInfo("Sukses", null, "Armada baru berhasil didaftarkan!");
                clearForm();
                loadTableData();
            } else {
                AlertUtil.showError("Gagal", null, "Gagal mendaftarkan armada.");
            }
        } else {
            // UPDATE Mode
            selectedKendaraan.setPlatNomor(plat);
            selectedKendaraan.setKapasitasKg(kapasitas);
            selectedKendaraan.setZonaAktif(zona);
            selectedKendaraan.setStatus(status);

            if (kendaraanRepo.update(selectedKendaraan)) {
                AlertUtil.showInfo("Sukses", null, "Data armada berhasil diperbarui.");
                clearForm();
                loadTableData();
            } else {
                AlertUtil.showError("Gagal", null, "Gagal memperbarui data armada.");
            }
        }
    }
}
