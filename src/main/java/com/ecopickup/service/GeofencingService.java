package com.ecopickup.service;

import com.ecopickup.model.Kendaraan;
import com.ecopickup.model.Nasabah;

public class GeofencingService {

    /**
     * Simulates a geofence check between a Vehicle's designated active zone and a Customer's location zone.
     * In our physical simulator, vehicles are matched on string values representing DKI Jakarta subdistricts (Kecamatan).
     * 
     * @return true if the vehicle is authorized to operate in this zone, false otherwise.
     */
    public boolean checkGeofence(Kendaraan kendaraan, Nasabah nasabah) {
        if (kendaraan == null || nasabah == null) {
            return false;
        }

        String vZone = kendaraan.getZonaAktif();
        String nZone = nasabah.getKecamatan();

        if (vZone == null || nZone == null) {
            return false;
        }

        // Standard exact match or wildcards for unrestricted units
        return vZone.equalsIgnoreCase(nZone) || vZone.equalsIgnoreCase("All Zones") || vZone.equalsIgnoreCase("Semua");
    }

    /**
     * Returns a human readable distance estimation or routing boundary status for safety dashboard logs.
     */
    public String getGeofenceStatus(Kendaraan kendaraan, Nasabah nasabah) {
        if (checkGeofence(kendaraan, nasabah)) {
            return "MATCHED - Vehicle inside target zoning boundaries.";
        }
        return "OUT OF BOUNDS - Vehicle zone (" + kendaraan.getZonaAktif() + ") does not align with Customer's zone (" + nasabah.getKecamatan() + ").";
    }
}
