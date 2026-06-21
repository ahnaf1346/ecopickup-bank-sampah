package com.ecopickup.model;

import java.time.LocalDateTime;

public class JadwalPickup {
    private int id;
    private int nasabahId;
    private int kendaraanId;
    private double prioritasScore;
    private String status; // PENDING, DISPATCHED, SELESAI
    private LocalDateTime waktuDispatch;
    private LocalDateTime waktuSelesai;
    private double beratAktualKg;

    // Associated Object models for clean View binding
    private Nasabah nasabah;
    private Kendaraan kendaraan;

    // Constructors
    public JadwalPickup() {}

    public JadwalPickup(int id, int nasabahId, int kendaraanId, double prioritasScore, 
                        String status, LocalDateTime waktuDispatch, LocalDateTime waktuSelesai, 
                        double beratAktualKg) {
        this.id = id;
        this.nasabahId = nasabahId;
        this.kendaraanId = kendaraanId;
        this.prioritasScore = prioritasScore;
        this.status = status;
        this.waktuDispatch = waktuDispatch;
        this.waktuSelesai = waktuSelesai;
        this.beratAktualKg = beratAktualKg;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getNasabahId() { return nasabahId; }
    public void setNasabahId(int nasabahId) { this.nasabahId = nasabahId; }

    public int getKendaraanId() { return kendaraanId; }
    public void setKendaraanId(int kendaraanId) { this.kendaraanId = kendaraanId; }

    public double getPrioritasScore() { return prioritasScore; }
    public void setPrioritasScore(double prioritasScore) { this.prioritasScore = prioritasScore; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getWaktuDispatch() { return waktuDispatch; }
    public void setWaktuDispatch(LocalDateTime waktuDispatch) { this.waktuDispatch = waktuDispatch; }

    public LocalDateTime getWaktuSelesai() { return waktuSelesai; }
    public void setWaktuSelesai(LocalDateTime waktuSelesai) { this.waktuSelesai = waktuSelesai; }

    public double getBeratAktualKg() { return beratAktualKg; }
    public void setBeratAktualKg(double beratAktualKg) { this.beratAktualKg = beratAktualKg; }

    public Nasabah getNasabah() { return nasabah; }
    public void setNasabah(Nasabah nasabah) { 
        this.nasabah = nasabah; 
        if (nasabah != null) {
            this.nasabahId = nasabah.getId();
        }
    }

    public Kendaraan getKendaraan() { return kendaraan; }
    public void setKendaraan(Kendaraan kendaraan) { 
        this.kendaraan = kendaraan; 
        if (kendaraan != null) {
            this.kendaraanId = kendaraan.getId();
        }
    }

    // Helper property getters for table column bindings
    public String getNamaNasabah() {
        return nasabah != null ? nasabah.getNama() : "Nasabah #" + nasabahId;
    }

    public String getKecamatanNasabah() {
        return nasabah != null ? nasabah.getKecamatan() : "-";
    }

    public double getBeratNasabah() {
        return nasabah != null ? nasabah.getEstimasiBeratKg() : 0.0;
    }

    public String getPlatKendaraan() {
        return kendaraan != null ? kendaraan.getPlatNomor() : (kendaraanId > 0 ? "Kendaraan #" + kendaraanId : "-");
    }

    public String getZonaKendaraan() {
        return kendaraan != null ? kendaraan.getZonaAktif() : "-";
    }
}
