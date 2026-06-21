package com.ecopickup.model;

public class Kendaraan {
    private int id;
    private String platNomor;
    private double kapasitasKg;
    private String status; // TERSEDIA, BERTUGAS, MAINTENANCE
    private String zonaAktif;

    // Constructors
    public Kendaraan() {}

    public Kendaraan(int id, String platNomor, double kapasitasKg, String status, String zonaAktif) {
        this.id = id;
        this.platNomor = platNomor;
        this.kapasitasKg = kapasitasKg;
        this.status = status;
        this.zonaAktif = zonaAktif;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getPlatNomor() { return platNomor; }
    public void setPlatNomor(String platNomor) { this.platNomor = platNomor; }

    public double getKapasitasKg() { return kapasitasKg; }
    public void setKapasitasKg(double kapasitasKg) { this.kapasitasKg = kapasitasKg; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getZonaAktif() { return zonaAktif; }
    public void setZonaAktif(String zonaAktif) { this.zonaAktif = zonaAktif; }

    @Override
    public String toString() {
        return platNomor + " [" + kapasitasKg + " kg - " + status + "]";
    }
}
