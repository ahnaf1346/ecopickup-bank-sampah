package com.ecopickup.controller;

import com.ecopickup.model.Kendaraan;
import com.ecopickup.model.Nasabah;
import com.ecopickup.model.JadwalPickup;
import com.ecopickup.repository.KendaraanRepository;
import com.ecopickup.repository.JadwalRepository;
import com.ecopickup.repository.NasabahRepository;
import com.ecopickup.service.PriorityQueueService;
import com.ecopickup.service.DispatchService;
import com.ecopickup.util.AlertUtil;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.util.List;
import java.util.PriorityQueue;

public class AntrianController {

    @FXML private TableView<PriorityQueueService.NasabahWithScore> tblAntrian;
    @FXML private TableColumn<PriorityQueueService.NasabahWithScore, Integer> colRank;
    @FXML private TableColumn<PriorityQueueService.NasabahWithScore, String> colNama;
    @FXML private TableColumn<PriorityQueueService.NasabahWithScore, String> colAlamat;
    @FXML private TableColumn<PriorityQueueService.NasabahWithScore, String> colWilayah;
    @FXML private TableColumn<PriorityQueueService.NasabahWithScore, Double> colBerat;
    @FXML private TableColumn<PriorityQueueService.NasabahWithScore, String> colNoHp;
    @FXML private TableColumn<PriorityQueueService.NasabahWithScore, Double> colScore;

    private final PriorityQueueService pqService = new PriorityQueueService();
    private final KendaraanRepository kendaraanRepo = new KendaraanRepository();
    private final JadwalRepository jadwalRepo = new JadwalRepository();
    private final NasabahRepository nasabahRepo = new NasabahRepository();
    private final DispatchService dispatchService = new DispatchService();

    @FXML
    public void initialize() {
        loadAntrianData();
    }

    private void loadAntrianData() {
        PriorityQueue<PriorityQueueService.NasabahWithScore> queue = pqService.getPriorityQueue();
        ObservableList<PriorityQueueService.NasabahWithScore> items = FXCollections.observableArrayList();
        
        while (!queue.isEmpty()) {
            items.add(queue.poll());
        }

        colRank.setCellValueFactory(cellData -> new SimpleIntegerProperty(tblAntrian.getItems().indexOf(cellData.getValue()) + 1).asObject());
        colNama.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().nasabah().getNama()));
        colAlamat.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().nasabah().getAlamat()));
        colWilayah.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().nasabah().getKecamatan()));
        colBerat.setCellValueFactory(cellData -> new SimpleDoubleProperty(cellData.getValue().nasabah().getEstimasiBeratKg()).asObject());
        colNoHp.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().nasabah().getNoHp()));
        colScore.setCellValueFactory(cellData -> new SimpleDoubleProperty(cellData.getValue().score()).asObject());

        tblAntrian.setItems(items);
    }

    @FXML
    void handleRefresh(ActionEvent event) {
        loadAntrianData();
        AlertUtil.showInfo("Refreshed", null, "Antrean pickup berhasil diperbarui!");
    }

    @FXML
    void handleAutoDispatchTop(ActionEvent event) {
        PriorityQueue<PriorityQueueService.NasabahWithScore> queue = pqService.getPriorityQueue();
        if (queue.isEmpty()) {
            AlertUtil.showWarning("Antrean Kosong", null, "Tidak ada nasabah dalam antrean dengan status MENUNGGU.");
            return;
        }

        List<Kendaraan> availableVehicles = kendaraanRepo.findAvailable();
        if (availableVehicles.isEmpty()) {
            AlertUtil.showWarning("Armada Penuh", null, "Tidak ada kendaraan tersedia (TERSEDIA) untuk saat ini.");
            return;
        }

        // Extract highest priority customer
        PriorityQueueService.NasabahWithScore topNasabahPair = queue.peek();
        Nasabah targetNasabah = topNasabahPair.nasabah();
        
        // Find best-fit vehicle (matching zone ideally, or simply the first available pool)
        Kendaraan bestVehicle = availableVehicles.get(0);
        for (Kendaraan v : availableVehicles) {
            if (v.getZonaAktif().equalsIgnoreCase(targetNasabah.getKecamatan())) {
                bestVehicle = v;
                break;
            }
        }

        boolean confirm = AlertUtil.showConfirmation(
            "Konfirmasi Dispatch Penugasan", 
            "Apakah Anda yakin ingin menugaskan Armada ini?",
            "Menugaskan nasabah prioritas utama: " + targetNasabah.getNama() + " (" + targetNasabah.getKecamatan() + ")\n" +
            "Kepada armada: " + bestVehicle.getPlatNomor() + " (Kapasitas: " + bestVehicle.getKapasitasKg() + " kg)"
        );

        if (confirm) {
            // Write to database as dispatch schedule
            JadwalPickup jp = new JadwalPickup();
            jp.setNasabahId(targetNasabah.getId());
            jp.setKendaraanId(bestVehicle.getId());
            jp.setPrioritasScore(topNasabahPair.score());
            jp.setStatus("DISPATCHED"); // Starting as dispatched immediately
            
            if (jadwalRepo.insert(jp)) {
                // Perform state alterations transactionally
                if (dispatchService.dispatchVehicle(jp.getId(), targetNasabah.getId(), bestVehicle.getId())) {
                    AlertUtil.showInfo("Sukses Dispatch", null, "Penugasan logistik berhasil didispatch!");
                    loadAntrianData();
                } else {
                    AlertUtil.showError("Gagal Dispatch", null, "Terjadi kesalahan internal saat memperbarui status dispatch.");
                }
            } else {
                AlertUtil.showError("Gagal Dispatch", null, "Gagal membuat baris jadwal penjemputan.");
            }
        }
    }
}
