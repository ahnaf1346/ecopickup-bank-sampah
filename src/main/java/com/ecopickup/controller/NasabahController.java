package com.ecopickup.controller;

import com.ecopickup.model.Nasabah;
import com.ecopickup.repository.NasabahRepository;
import com.ecopickup.util.AlertUtil;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;

import java.util.List;

public class NasabahController {

    @FXML private TextField txtNama;
    @FXML private TextField txtNoHp;
    @FXML private ComboBox<String> cmbWilayah;
    @FXML private TextField txtBerat;
    @FXML private TextField txtFrekuensi;
    @FXML private TextArea txtAlamat;

    @FXML private Button btnSave;
    @FXML private Button btnClear;
    @FXML private Button btnDelete;

    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> cmbFilterWilayah;

    @FXML private TableView<Nasabah> tblNasabah;
    @FXML private TableColumn<Nasabah, Integer> colId;
    @FXML private TableColumn<Nasabah, String> colNama;
    @FXML private TableColumn<Nasabah, String> colWilayah;
    @FXML private TableColumn<Nasabah, String> colNoHp;
    @FXML private TableColumn<Nasabah, Double> colBerat;
    @FXML private TableColumn<Nasabah, Integer> colFrekuensi;
    @FXML private TableColumn<Nasabah, String> colStatus;

    private final NasabahRepository nasabahRepo = new NasabahRepository();
    private Nasabah selectedNasabah = null;

    private final String[] zonesList = {"Grogol", "Palmerah", "Kebon Jeruk", "Kembangan", "Cengkareng"};

    @FXML
    public void initialize() {
        // Hydrate comboboxes
        cmbWilayah.setItems(FXCollections.observableArrayList(zonesList));
        
        ObservableList<String> filterList = FXCollections.observableArrayList("Semua Wilayah");
        filterList.addAll(zonesList);
        cmbFilterWilayah.setItems(filterList);
        cmbFilterWilayah.getSelectionModel().selectFirst();

        // Bind Table columns
        colId.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getId()).asObject());
        colNama.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getNama()));
        colWilayah.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getKecamatan()));
        colNoHp.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getNoHp()));
        colBerat.setCellValueFactory(cellData -> new SimpleDoubleProperty(cellData.getValue().getEstimasiBeratKg()).asObject());
        colFrekuensi.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getFrekuensiPickup()).asObject());
        colStatus.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getStatus()));

        loadTableData();
    }

    private void loadTableData() {
        List<Nasabah> list = nasabahRepo.findAll();
        tblNasabah.setItems(FXCollections.observableArrayList(list));
    }

    @FXML
    void handleSearchFilter() {
        String keyword = txtSearch.getText();
        String zone = cmbFilterWilayah.getSelectionModel().getSelectedItem();
        List<Nasabah> filtered = nasabahRepo.searchAndFilter(keyword, zone);
        tblNasabah.setItems(FXCollections.observableArrayList(filtered));
    }

    @FXML
    void handleTableClick(MouseEvent event) {
        selectedNasabah = tblNasabah.getSelectionModel().getSelectedItem();
        if (selectedNasabah != null) {
            txtNama.setText(selectedNasabah.getNama());
            txtNoHp.setText(selectedNasabah.getNoHp());
            cmbWilayah.getSelectionModel().select(selectedNasabah.getKecamatan());
            txtBerat.setText(String.valueOf(selectedNasabah.getEstimasiBeratKg()));
            txtFrekuensi.setText(String.valueOf(selectedNasabah.getFrekuensiPickup()));
            txtAlamat.setText(selectedNasabah.getAlamat());
            btnSave.setText("✏ Update");
        }
    }

    @FXML
    void handleClear(ActionEvent event) {
        clearForm();
    }

    private void clearForm() {
        txtNama.clear();
        txtNoHp.clear();
        cmbWilayah.getSelectionModel().clearSelection();
        txtBerat.clear();
        txtFrekuensi.clear();
        txtAlamat.clear();
        selectedNasabah = null;
        btnSave.setText("💾 Simpan");
        tblNasabah.getSelectionModel().clearSelection();
    }

    @FXML
    void handleDelete(ActionEvent event) {
        if (selectedNasabah == null) {
            AlertUtil.showWarning("Pilih Data", null, "Silakan pilih data nasabah di tabel yang ingin dihapus.");
            return;
        }

        boolean confirm = AlertUtil.showConfirmation(
            "Konfirmasi Hapus",
            null,
            "Apakah Anda yakin ingin menghapus nasabah: " + selectedNasabah.getNama() + "?"
        );

        if (confirm) {
            if (nasabahRepo.delete(selectedNasabah.getId())) {
                AlertUtil.showInfo("Sukses", null, "Data nasabah berhasil dihapus.");
                clearForm();
                loadTableData();
            } else {
                AlertUtil.showError("Gagal", null, "Gagal menghapus data nasabah dari database.");
            }
        }
    }

    @FXML
    void handleSave(ActionEvent event) {
        String nama = txtNama.getText().trim();
        String noHp = txtNoHp.getText().trim();
        String wilayah = cmbWilayah.getSelectionModel().getSelectedItem();
        String beratStr = txtBerat.getText().trim();
        String freqStr = txtFrekuensi.getText().trim();
        String alamat = txtAlamat.getText().trim();

        // Validation checks
        if (nama.isEmpty() || noHp.isEmpty() || wilayah == null || beratStr.isEmpty() || freqStr.isEmpty() || alamat.isEmpty()) {
            AlertUtil.showWarning("Input Kurang Lengkap", null, "Semua formulir isian wajib diisi!");
            return;
        }

        double berat;
        int frekuensi;
        try {
            berat = Double.parseDouble(beratStr);
            if (berat <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            AlertUtil.showWarning("Input Salah", null, "Estimasi Berat Sampah harus berupa angka positif!");
            return;
        }

        try {
            frekuensi = Integer.parseInt(freqStr);
            if (frekuensi <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            AlertUtil.showWarning("Input Salah", null, "Frekuensi Pickup bulanan harus berupa angka bulat positif!");
            return;
        }

        if (selectedNasabah == null) {
            // INSERT Mode
            Nasabah n = new Nasabah();
            n.setNama(nama);
            n.setNoHp(noHp);
            n.setKecamatan(wilayah);
            n.setEstimasiBeratKg(berat);
            n.setFrekuensiPickup(frekuensi);
            n.setAlamat(alamat);
            n.setStatus("MENUNGGU"); // Default status

            if (nasabahRepo.insert(n)) {
                AlertUtil.showInfo("Sukses", null, "Nasabah baru berhasil ditambahkan!");
                clearForm();
                loadTableData();
            } else {
                AlertUtil.showError("Gagal", null, "Gagal menyimpan data nasabah baru.");
            }
        } else {
            // UPDATE Mode
            selectedNasabah.setNama(nama);
            selectedNasabah.setNoHp(noHp);
            selectedNasabah.setKecamatan(wilayah);
            selectedNasabah.setEstimasiBeratKg(berat);
            selectedNasabah.setFrekuensiPickup(frekuensi);
            selectedNasabah.setAlamat(alamat);

            if (nasabahRepo.update(selectedNasabah)) {
                AlertUtil.showInfo("Sukses", null, "Data nasabah berhasil diperbarui.");
                clearForm();
                loadTableData();
            } else {
                AlertUtil.showError("Gagal", null, "Gagal memperbarui data nasabah.");
            }
        }
    }
}
