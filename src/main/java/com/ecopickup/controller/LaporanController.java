package com.ecopickup.controller;

import com.ecopickup.model.JadwalPickup;
import com.ecopickup.model.Kendaraan;
import com.ecopickup.repository.JadwalRepository;
import com.ecopickup.repository.KendaraanRepository;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LaporanController {

    @FXML private Label lblTotalSampahVal;
    @FXML private Label lblTotalSelesaiVal;
    @FXML private Label lblJuaraArmadaVal;

    @FXML private ComboBox<String> cmbFilterWaktu;
    @FXML private ComboBox<String> cmbFilterZona;
    @FXML private ComboBox<String> cmbFilterPlat;

    @FXML private TableView<JadwalPickup> tblHistory;
    @FXML private TableColumn<JadwalPickup, Integer> colId;
    @FXML private TableColumn<JadwalPickup, String> colNasabah;
    @FXML private TableColumn<JadwalPickup, String> colKecamatan;
    @FXML private TableColumn<JadwalPickup, String> colArmada;
    @FXML private TableColumn<JadwalPickup, Double> colBerat;
    @FXML private TableColumn<JadwalPickup, String> colWaktuMulai;
    @FXML private TableColumn<JadwalPickup, String> colWaktuSelesai;

    private final JadwalRepository jadwalRepo = new JadwalRepository();
    private final KendaraanRepository kendaraanRepo = new KendaraanRepository();

    private final String[] zonesList = {"Grogol", "Palmerah", "Kebon Jeruk", "Kembangan", "Cengkareng"};
    private final String[] timeRanges = {"Semua Waktu", "Hari Ini", "Minggu Ini", "Bulan Ini"};

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");

    @FXML
    public void initialize() {
        // Build filters
        cmbFilterWaktu.setItems(FXCollections.observableArrayList(timeRanges));
        cmbFilterWaktu.getSelectionModel().selectFirst();

        ObservableList<String> zoneListWithAll = FXCollections.observableArrayList("Semua Wilayah");
        zoneListWithAll.addAll(zonesList);
        cmbFilterZona.setItems(zoneListWithAll);
        cmbFilterZona.getSelectionModel().selectFirst();

        loadVehicleFilterCombobox();

        // Bind table columns
        colId.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getId()).asObject());
        colNasabah.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getNamaNasabah()));
        colKecamatan.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getKecamatanNasabah()));
        colArmada.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getPlatKendaraan()));
        colBerat.setCellValueFactory(cellData -> new SimpleDoubleProperty(cellData.getValue().getBeratAktualKg()).asObject());
        
        colWaktuMulai.setCellValueFactory(cellData -> {
            var val = cellData.getValue().getWaktuDispatch();
            return new SimpleStringProperty(val != null ? val.format(formatter) : "-");
        });
        
        colWaktuSelesai.setCellValueFactory(cellData -> {
            var val = cellData.getValue().getWaktuSelesai();
            return new SimpleStringProperty(val != null ? val.format(formatter) : "-");
        });

        loadReportAndHistory();
    }

    private void loadVehicleFilterCombobox() {
        ObservableList<String> list = FXCollections.observableArrayList("Semua Kendaraan");
        List<Kendaraan> all = kendaraanRepo.findAll();
        for (Kendaraan k : all) {
            list.add(k.getPlatNomor());
        }
        cmbFilterPlat.setItems(list);
        cmbFilterPlat.getSelectionModel().selectFirst();
    }

    private void loadReportAndHistory() {
        String range = cmbFilterWaktu.getSelectionModel().getSelectedItem();
        String zone = cmbFilterZona.getSelectionModel().getSelectedItem();
        String plat = cmbFilterPlat.getSelectionModel().getSelectedItem();

        // Query database completions using dynamic filter values
        List<JadwalPickup> list = jadwalRepo.findCompletedHistory(range, zone, plat);
        tblHistory.setItems(FXCollections.observableArrayList(list));

        // Compute Summary Highlights
        double totalWeight = 0.0;
        int countCompletions = list.size();
        
        Map<String, Integer> vehicleCounters = new HashMap<>();

        for (JadwalPickup j : list) {
            totalWeight += j.getBeratAktualKg();
            String platNum = j.getPlatKendaraan();
            if (platNum != null && !platNum.equals("-")) {
                vehicleCounters.put(platNum, vehicleCounters.getOrDefault(platNum, 0) + 1);
            }
        }

        // Determine best performing vehicle
        String bestVehicle = "-";
        int maxTrips = 0;
        for (Map.Entry<String, Integer> entry : vehicleCounters.entrySet()) {
            if (entry.getValue() > maxTrips) {
                maxTrips = entry.getValue();
                bestVehicle = entry.getKey() + " (" + entry.getValue() + " trips)";
            }
        }

        lblTotalSampahVal.setText(String.format("%.1f kg", totalWeight));
        lblTotalSelesaiVal.setText(countCompletions + " Tugas");
        lblJuaraArmadaVal.setText(bestVehicle);
    }

    @FXML
    void handleFilterApply(ActionEvent event) {
        loadReportAndHistory();
    }

    @FXML
    void handleClearFilters(ActionEvent event) {
        cmbFilterWaktu.getSelectionModel().selectFirst();
        cmbFilterZona.getSelectionModel().selectFirst();
        cmbFilterPlat.getSelectionModel().selectFirst();
        loadReportAndHistory();
    }
}
