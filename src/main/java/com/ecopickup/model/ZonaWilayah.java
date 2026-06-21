package com.ecopickup.model;

public class ZonaWilayah {
    private int id;
    private String namaZona;
    private int urgensiLevel; // 1 = rendah, 2 = sedang, 3 = tinggi
    private int totalNasabah;

    // Constructors
    public ZonaWilayah() {}

    public ZonaWilayah(int id, String namaZona, int urgensiLevel, int totalNasabah) {
        this.id = id;
        this.namaZona = namaZona;
        this.urgensiLevel = urgensiLevel;
        this.totalNasabah = totalNasabah;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNamaZona() { return namaZona; }
    public void setNamaZona(String namaZona) { this.namaZona = namaZona; }

    public int getUrgensiLevel() { return urgensiLevel; }
    public void setUrgensiLevel(int urgensiLevel) { this.urgensiLevel = urgensiLevel; }

    public int getTotalNasabah() { return totalNasabah; }
    public void setTotalNasabah(int totalNasabah) { this.totalNasabah = totalNasabah; }

    public String getUrgensiString() {
        return switch (urgensiLevel) {
            case 3 -> "TINGGI (Zona Merah)";
            case 2 -> "SEDANG (Zona Oranye)";
            default -> "RENDAH (Zona Hijau)";
        };
    }

    @Override
    public String toString() {
        return namaZona + " (" + getUrgensiString() + ")";
    }
}
