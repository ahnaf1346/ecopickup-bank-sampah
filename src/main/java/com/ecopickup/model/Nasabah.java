package com.ecopickup.model;

import java.time.LocalDateTime;

public class Nasabah {
    private int id;
    private String nama;
    private String alamat;
    private String kecamatan;
    private String noHp;
    private double estimasiBeratKg;
    private int frekuensiPickup;
    private String status; // MENUNGGU, DIJADWALKAN, SELESAI
    private LocalDateTime tanggalDaftar;
    private LocalDateTime lastPickup;

    // Constructors
    public Nasabah() {}

    public Nasabah(int id, String nama, String alamat, String kecamatan, String noHp, 
                   double estimasiBeratKg, int frekuensiPickup, String status, 
                   LocalDateTime tanggalDaftar, LocalDateTime lastPickup) {
        this.id = id;
        this.nama = nama;
        this.alamat = alamat;
        this.kecamatan = kecamatan;
        this.noHp = noHp;
        this.estimasiBeratKg = estimasiBeratKg;
        this.frekuensiPickup = frekuensiPickup;
        this.status = status;
        this.tanggalDaftar = tanggalDaftar;
        this.lastPickup = lastPickup;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getAlamat() { return alamat; }
    public void setAlamat(String alamat) { this.alamat = alamat; }

    public String getKecamatan() { return kecamatan; }
    public void setKecamatan(String kecamatan) { this.kecamatan = kecamatan; }

    public String getNoHp() { return noHp; }
    public void setNoHp(String noHp) { this.noHp = noHp; }

    public double getEstimasiBeratKg() { return estimasiBeratKg; }
    public void setEstimasiBeratKg(double estimasiBeratKg) { this.estimasiBeratKg = estimasiBeratKg; }

    public int getFrekuensiPickup() { return frekuensiPickup; }
    public void setFrekuensiPickup(int frekuensiPickup) { this.frekuensiPickup = frekuensiPickup; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getTanggalDaftar() { return tanggalDaftar; }
    public void setTanggalDaftar(LocalDateTime tanggalDaftar) { this.tanggalDaftar = tanggalDaftar; }

    public LocalDateTime getLastPickup() { return lastPickup; }
    public void setLastPickup(LocalDateTime lastPickup) { this.lastPickup = lastPickup; }

    @Override
    public String toString() {
        return nama + " (" + kecamatan + " - " + estimasiBeratKg + " kg)";
    }
}
