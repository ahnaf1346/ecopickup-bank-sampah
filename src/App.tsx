import React, { useState, useEffect } from "react";
import { 
  Home, 
  ListOrdered, 
  Users, 
  Truck, 
  CalendarDays, 
  FileSpreadsheet, 
  RefreshCw, 
  UserPlus, 
  Search, 
  Filter, 
  Check, 
  Trash2, 
  Code, 
  ChevronRight, 
  AlertTriangle, 
  CheckCircle, 
  Info,
  Layers,
  Database
} from "lucide-react";

// Types
interface Nasabah {
  id: number;
  nama: string;
  alamat: string;
  kecamatan: string;
  no_hp: string;
  estimasi_berat_kg: number;
  frekuensi_pickup: number;
  status: "MENUNGGU" | "DIJADWALKAN" | "SELESAI";
  tanggal_daftar: string; // ISO date string
  last_pickup?: string;
}

interface Kendaraan {
  id: number;
  plat_nomor: string;
  kapasitas_kg: number;
  status: "TERSEDIA" | "BERTUGAS" | "MAINTENANCE";
  zona_aktif: string;
}

interface JadwalPickup {
  id: number;
  nasabah_id: number;
  kendaraan_id: number;
  prioritas_score: number;
  status: "PENDING" | "DISPATCHED" | "SELESAI";
  waktu_dispatch?: string;
  waktu_selesai?: string;
  berat_aktual_kg?: number;
}

const ZONE_URGENCIES: Record<string, number> = {
  "Grogol": 3,      // Level 3 - Red (Tinggi)
  "Palmerah": 2,    // Level 2 - Amber (Sedang)
  "Kebon Jeruk": 1, // Level 1 - Green (Rendah)
  "Kembangan": 2,   // Level 2 - Amber (Sedang)
  "Cengkareng": 3,  // Level 3 - Red (Tinggi)
};

// Initial Seed Data
const DEFAULT_NASABAH: Nasabah[] = [
  { id: 1, nama: "Budi Santoso", alamat: "Jl. Muwardi No. 12, Grogol", kecamatan: "Grogol", no_hp: "081234567890", estimasi_berat_kg: 25.5, frekuensi_pickup: 4, status: "MENUNGGU", tanggal_daftar: new Date(Date.now() - 3600000 * 2).toISOString() },
  { id: 2, nama: "Siti Rahma", alamat: "Jl. Kemanggisan No. 4, Palmerah", kecamatan: "Palmerah", no_hp: "081398765432", estimasi_berat_kg: 45.0, frekuensi_pickup: 8, status: "MENUNGGU", tanggal_daftar: new Date(Date.now() - 3600000 * 24).toISOString() },
  { id: 3, nama: "Agus Wijaya", alamat: "Jl. Lapangan Bola No. 5, Kebon Jeruk", kecamatan: "Kebon Jeruk", no_hp: "081987654321", estimasi_berat_kg: 12.0, frekuensi_pickup: 2, status: "MENUNGGU", tanggal_daftar: new Date().toISOString() },
  { id: 4, nama: "Dewi Lestari", alamat: "Jl. Grogol Raya No. 42", kecamatan: "Grogol", no_hp: "085712345678", estimasi_berat_kg: 50.0, frekuensi_pickup: 10, status: "MENUNGGU", tanggal_daftar: new Date(Date.now() - 3600000 * 48).toISOString() },
  { id: 5, nama: "Hendra Wijaya", alamat: "Jl. Palmerah Barat No. 19", kecamatan: "Palmerah", no_hp: "082134561234", estimasi_berat_kg: 30.0, frekuensi_pickup: 5, status: "MENUNGGU", tanggal_daftar: new Date().toISOString() },
  { id: 6, nama: "Yanti Shanti", alamat: "Jl. Meruya Ilir No. 8", kecamatan: "Kembangan", no_hp: "081345229988", estimasi_berat_kg: 18.5, frekuensi_pickup: 3, status: "DIJADWALKAN", tanggal_daftar: new Date(Date.now() - 3600000 * 12).toISOString() },
  { id: 7, nama: "Rizal Kurnia", alamat: "Jl. Pesanggrahan No. 104", kecamatan: "Kembangan", no_hp: "081122334455", estimasi_berat_kg: 8.0, frekuensi_pickup: 1, status: "SELESAI", tanggal_daftar: new Date(Date.now() - 3600000 * 72).toISOString() },
  { id: 8, nama: "Eko Prasetyo", alamat: "Jl. Daan Mogot No. 50", kecamatan: "Cengkareng", no_hp: "089876543210", estimasi_berat_kg: 65.0, frekuensi_pickup: 12, status: "MENUNGGU", tanggal_daftar: new Date(Date.now() - 3600000 * 72).toISOString() },
  { id: 9, nama: "Rina Amelia", alamat: "Jl. Kyai Tapa No. 1, Grogol", kecamatan: "Grogol", no_hp: "081299001122", estimasi_berat_kg: 15.0, frekuensi_pickup: 3, status: "SELESAI", tanggal_daftar: new Date(Date.now() - 3600000 * 48).toISOString() },
  { id: 10, nama: "Andi Wijaya", alamat: "Jl. Outer Ring Road No. 11", kecamatan: "Cengkareng", no_hp: "081388776655", estimasi_berat_kg: 38.0, frekuensi_pickup: 6, status: "MENUNGGU", tanggal_daftar: new Date(Date.now() - 3600000 * 24).toISOString() }
];

const DEFAULT_KENDARAAN: Kendaraan[] = [
  { id: 1, plat_nomor: "B 1234 PA", kapasitas_kg: 150.0, status: "TERSEDIA", zona_aktif: "Grogol" },
  { id: 2, plat_nomor: "B 5678 WB", kapasitas_kg: 200.0, status: "TERSEDIA", zona_aktif: "Palmerah" },
  { id: 3, plat_nomor: "B 9012 KJ", kapasitas_kg: 100.0, status: "TERSEDIA", zona_aktif: "Kebon Jeruk" },
  { id: 4, plat_nomor: "B 3456 KM", kapasitas_kg: 120.0, status: "BERTUGAS", zona_aktif: "Kembangan" },
  { id: 5, plat_nomor: "B 7890 CK", kapasitas_kg: 250.0, status: "MAINTENANCE", zona_aktif: "Cengkareng" }
];

const DEFAULT_JADWAL: JadwalPickup[] = [
  { id: 1, nasabah_id: 7, kendaraan_id: 4, prioritas_score: 30.5, status: "SELESAI", waktu_dispatch: new Date(Date.now() - 3600000 * 3).toISOString(), waktu_selesai: new Date(Date.now() - 3600000 * 2.8).toISOString(), berat_aktual_kg: 8.5 },
  { id: 2, nasabah_id: 9, kendaraan_id: 1, prioritas_score: 19.0, status: "SELESAI", waktu_dispatch: new Date(Date.now() - 3600000 * 2).toISOString(), waktu_selesai: new Date(Date.now() - 3600000 * 1.9).toISOString(), berat_aktual_kg: 16.0 },
  { id: 3, nasabah_id: 6, kendaraan_id: 4, prioritas_score: 35.8, status: "DISPATCHED", waktu_dispatch: new Date(Date.now() - 3600000 * 0.5).toISOString() }
];

export default function App() {
  // Navigation
  const [activeTab, setActiveTab] = useState<"dashboard" | "antrian" | "nasabah" | "kendaraan" | "jadwal" | "laporan" | "code_views">("dashboard");

  // Database lists
  const [nasabahList, setNasabahList] = useState<Nasabah[]>(() => {
    const saved = localStorage.getItem("ecopickup_nasabah");
    return saved ? JSON.parse(saved) : DEFAULT_NASABAH;
  });
  
  const [kendaraanList, setKendaraanList] = useState<Kendaraan[]>(() => {
    const saved = localStorage.getItem("ecopickup_kendaraan");
    return saved ? JSON.parse(saved) : DEFAULT_KENDARAAN;
  });

  const [jadwalList, setJadwalList] = useState<JadwalPickup[]>(() => {
    const saved = localStorage.getItem("ecopickup_jadwal");
    return saved ? JSON.parse(saved) : DEFAULT_JADWAL;
  });

  // Persists
  useEffect(() => {
    localStorage.setItem("ecopickup_nasabah", JSON.stringify(nasabahList));
  }, [nasabahList]);

  useEffect(() => {
    localStorage.setItem("ecopickup_kendaraan", JSON.stringify(kendaraanList));
  }, [kendaraanList]);

  useEffect(() => {
    localStorage.setItem("ecopickup_jadwal", JSON.stringify(jadwalList));
  }, [jadwalList]);

  // Loading animation overlay for schedule matching
  const [matchingAction, setMatchingAction] = useState(false);

  // CRUD state - Nasabah
  const [nsForm, setNsForm] = useState<Partial<Nasabah>>({ nama: "", no_hp: "", kecamatan: "Grogol", estimasi_berat_kg: undefined, frekuensi_pickup: undefined, alamat: "" });
  const [nsSelectedId, setNsSelectedId] = useState<number | null>(null);
  const [nsSearch, setNsSearch] = useState("");
  const [nsZoneFilter, setNsZoneFilter] = useState("Semua Wilayah");

  // CRUD state - Kendaraan
  const [kdForm, setKdForm] = useState<Partial<Kendaraan>>({ plat_nomor: "", kapasitas_kg: undefined, status: "TERSEDIA", zona_aktif: "Grogol" });
  const [kdSelectedId, setKdSelectedId] = useState<number | null>(null);

  // Schedule page manual overrides
  const [selectedJadwalId, setSelectedJadwalId] = useState<number | null>(null);
  const [overrideVehicleId, setOverrideVehicleId] = useState<number | null>(null);

  // Report filters
  const [repTime, setRepTime] = useState("Semua Waktu");
  const [repZone, setRepZone] = useState("Semua Wilayah");
  const [repVehicle, setRepVehicle] = useState("Semua Kendaraan");

  // Code View states
  const [selectedCodeFile, setSelectedCodeFile] = useState("pom.xml");

  // Algorithm implementation matching PriorityQueue calculation
  const getPriorityScore = (n: Nasabah): number => {
    // 1. Capacity weight: 50%
    const capacityScore = n.estimasi_berat_kg * 0.5;

    // 2. Zone Urgency weight: 30%
    const urgency = ZONE_URGENCIES[n.kecamatan] || 1;
    const zoneScore = urgency * 15 * 0.3;

    // 3. Waiting time weight: 20%
    const hoursWaiting = Math.max(0, (Date.now() - new Date(n.tanggal_daftar).getTime()) / (1000 * 60 * 60));
    const waitingScore = Math.min(hoursWaiting, 120) * 0.5 * 0.2;

    return Number((capacityScore + zoneScore + waitingScore).toFixed(2));
  };

  // Helper lists ordered dynamically by Queue priority score
  const getPriorityQueueList = () => {
    return nasabahList
      .filter(n => n.status === "MENUNGGU")
      .map(n => ({
        nasabah: n,
        score: getPriorityScore(n)
      }))
      .sort((a, b) => b.score - a.score);
  };

  // SYSTEM STATS (Calculated dynamically)
  const statsTodayPickupRequests = nasabahList.filter(n => n.status === "MENUNGGU").length;
  const statsActiveVehicles = kendaraanList.filter(k => k.status === "BERTUGAS").length;
  const statsTotalVehicles = kendaraanList.length;
  const statsZonesServedCount = Object.keys(ZONE_URGENCIES).length;

  const currentAvgWaitingTimeString = () => {
    const list = nasabahList.filter(n => n.status === "MENUNGGU");
    if (list.length === 0) return "0.0 Jam";
    const totalHours = list.reduce((accum, curr) => {
      return accum + Math.max(0, (Date.now() - new Date(curr.tanggal_daftar).getTime()) / (1000 * 60 * 60));
    }, 0);
    return `${(totalHours / list.length).toFixed(1)} Jam`;
  };

  // HANDLERS — AUTO SCHEDULER
  const handleAutoSchedule = () => {
    const waitingQueue = getPriorityQueueList();
    const availablePool = kendaraanList.filter(k => k.status === "TERSEDIA");

    if (waitingQueue.length === 0) {
      alert("Antrean Kosong! Tidak ada nasabah menunggu yang berstatus MENUNGGU.");
      return;
    }
    if (availablePool.length === 0) {
      alert("Armada Penuh! Tidak ada kendaraan dengan status TERSEDIA saat ini.");
      return;
    }

    setMatchingAction(true);

    setTimeout(() => {
      let matchCount = 0;
      const newJadwals: JadwalPickup[] = [];
      const updatedNasabah = [...nasabahList];
      const updatedVehicles = [...kendaraanList];

      const currentAvailable = [...availablePool];

      for (let i = 0; i < waitingQueue.length; i++) {
        if (currentAvailable.length === 0) break;

        const customerPair = waitingQueue[i];
        const cus = customerPair.nasabah;

        // Geofencing verification matching: find matching physical active zone OR fallback
        let matchedVehicle = currentAvailable.find(v => v.zona_aktif.toLowerCase() === cus.kecamatan.toLowerCase());
        if (!matchedVehicle) {
          matchedVehicle = currentAvailable[0];
        }

        // Register Schedule
        const nextId = jadwalList.length > 0 ? Math.max(...jadwalList.map(j => j.id)) + 1 + matchCount : 1;
        newJadwals.push({
          id: nextId,
          nasabah_id: cus.id,
          kendaraan_id: matchedVehicle.id,
          prioritas_score: customerPair.score,
          status: "PENDING"
        });

        // Mutate customer status
        const nsIndex = updatedNasabah.findIndex(n => n.id === cus.id);
        if (nsIndex !== -1) updatedNasabah[nsIndex].status = "DIJADWALKAN";

        // Mutate vehicle status
        const kdIndex = updatedVehicles.findIndex(k => k.id === matchedVehicle!.id);
        if (kdIndex !== -1) updatedVehicles[kdIndex].status = "BERTUGAS";

        // Pop matched vehicle from current scheduling pool
        const matchIdx = currentAvailable.findIndex(v => v.id === matchedVehicle!.id);
        currentAvailable.splice(matchIdx, 1);
        matchCount++;
      }

      setJadwalList(prev => [...prev, ...newJadwals]);
      setNasabahList(updatedNasabah);
      setKendaraanList(updatedVehicles);
      setMatchingAction(false);
      alert(`Auto-Scheduling Selesai! Berhasil menjadwalkan ${matchCount} tugas logistik priority baru.`);
    }, 1200);
  };

  // DISPATCH VEHICLE
  const handleDispatchArmada = (jpId: number) => {
    const targetJp = jadwalList.find(j => j.id === jpId);
    if (!targetJp) return;

    if (confirm(`Mulai penugasan logistik? Kirim unit armada ke alamat nasabah.`)) {
      setJadwalList(prev => prev.map(j => {
        if (j.id === jpId) {
          return { ...j, status: "DISPATCHED", waktu_dispatch: new Date().toISOString() };
        }
        return j;
      }));
    }
  };

  // FINALIZE PICKUP
  const handleCompletePickup = (jpId: number) => {
    const targetJp = jadwalList.find(j => j.id === jpId);
    if (!targetJp) return;

    const scaleWeightValue = prompt("Masukkan berat aktual hasil timbangan sampah nasabah (kg):", targetJp.berat_aktual_kg?.toString() || "30");
    if (scaleWeightValue === null) return;

    const actualWeight = parseFloat(scaleWeightValue);
    if (isNaN(actualWeight) || actualWeight <= 0) {
      alert("Error: Berat harus bernilai angka positif.");
      return;
    }

    // Transactions update
    setJadwalList(prev => prev.map(j => {
      if (j.id === jpId) {
        return {
          ...j,
          status: "SELESAI",
          waktu_selesai: new Date().toISOString(),
          berat_aktual_kg: actualWeight
        };
      }
      return j;
    }));

    // Free vehicle & complete customer
    setNasabahList(prev => prev.map(n => {
      if (n.id === targetJp.nasabah_id) {
        return { ...n, status: "SELESAI", last_pickup: new Date().toISOString() };
      }
      return n;
    }));

    setKendaraanList(prev => prev.map(k => {
      if (k.id === targetJp.kendaraan_id) {
        return { ...k, status: "TERSEDIA" };
      }
      return k;
    }));

    alert("✓ Pick-up Selesai! Riwayat ditambahkan ke basis data.");
  };

  // DISPATCH SINGLE TOP IN QUEUE
  const handleDispatchTopQueue = () => {
    const queue = getPriorityQueueList();
    if (queue.length === 0) {
      alert("Antrean Kosong! Tidak ada nasabah menunggu.");
      return;
    }

    const availablePool = kendaraanList.filter(k => k.status === "TERSEDIA");
    if (availablePool.length === 0) {
      alert("Armada Penuh! Tidak ada kendaraan TERSEDIA.");
      return;
    }

    const topNasabahPair = queue[0];
    const topNasabah = topNasabahPair.nasabah;

    let bestVehicle = availablePool.find(v => v.zona_aktif.toLowerCase() === topNasabah.kecamatan.toLowerCase());
    if (!bestVehicle) {
      bestVehicle = availablePool[0];
    }

    const confirmResult = confirm(
      `Pilih Dispatch Prioritas Teratas?\n\n` +
      `Nasabah: ${topNasabah.nama} (${topNasabah.kecamatan})\n` +
      `Armada: ${bestVehicle.plat_nomor} (Kapasitas: ${bestVehicle.kapasitas_kg} kg)\n` +
      `Skor Prioritas: ${topNasabahPair.score}`
    );

    if (confirmResult) {
      const nextId = jadwalList.length > 0 ? Math.max(...jadwalList.map(j => j.id)) + 1 : 1;
      const newJp: JadwalPickup = {
        id: nextId,
        nasabah_id: topNasabah.id,
        kendaraan_id: bestVehicle.id,
        prioritas_score: topNasabahPair.score,
        status: "DISPATCHED",
        waktu_dispatch: new Date().toISOString()
      };

      setJadwalList(prev => [...prev, newJp]);
      setNasabahList(prev => prev.map(n => n.id === topNasabah.id ? { ...n, status: "DIJADWALKAN" } : n));
      setKendaraanList(prev => prev.map(k => k.id === bestVehicle!.id ? { ...k, status: "BERTUGAS" } : k));

      alert("✓ Dispatch prioritas berhasil dikirim!");
    }
  };

  // MANUAL OVERRIDE SAVE
  const handleOverrideSave = () => {
    if (!selectedJadwalId || !overrideVehicleId) {
      alert("Silakan pilih baris jadwal penjemputan dan kendaraan baru terlebih dahulu.");
      return;
    }

    const schedule = jadwalList.find(j => j.id === selectedJadwalId);
    const nasabah = nasabahList.find(n => n.id === schedule?.nasabah_id);
    const newVehicle = kendaraanList.find(k => k.id === overrideVehicleId);

    if (!schedule || !nasabah || !newVehicle) return;

    // Boundaries Geofence validation
    if (newVehicle.zona_aktif !== nasabah.kecamatan) {
      const ignore = confirm(
        `⚠ Peringatan Geofencing:\n` +
        `Armada Baru diluar batas operasional zona nasabah!\n` +
        `Hub Armada: ${newVehicle.zona_aktif} | Nasabah: ${nasabah.kecamatan}\n\n` +
        `Apakah Anda ingin memaksa (bypass) batas wilayah geofence ini?`
      );
      if (!ignore) return;
    }

    // Swaps vehicle status bookings
    const oldVehicleId = schedule.kendaraan_id;

    setKendaraanList(prev => prev.map(k => {
      if (k.id === oldVehicleId) return { ...k, status: "TERSEDIA" };
      if (k.id === overrideVehicleId) return { ...k, status: "BERTUGAS" };
      return k;
    }));

    setJadwalList(prev => prev.map(j => {
      if (j.id === selectedJadwalId) {
        return { ...j, kendaraan_id: overrideVehicleId };
      }
      return j;
    }));

    alert("✓ Manual override tersimpan. Penugasan armada berhasil dialihkan.");
    setSelectedJadwalId(null);
    setOverrideVehicleId(null);
  };

  // TERMINATE JADWAL
  const handleCancelJadwal = (jpId: number) => {
    const jp = jadwalList.find(j => j.id === jpId);
    if (!jp) return;

    if (confirm("Apakah Anda yakin ingin membatalkan jadwal ini? Nasabah akan kembali berstatus MENUNGGU.")) {
      setNasabahList(prev => prev.map(n => n.id === jp.nasabah_id ? { ...n, status: "MENUNGGU" } : n));
      setKendaraanList(prev => prev.map(k => k.id === jp.kendaraan_id ? { ...k, status: "TERSEDIA" } : k));
      setJadwalList(prev => prev.filter(j => j.id !== jpId));
      setSelectedJadwalId(null);
    }
  };

  // CRUD HANDLERS - NASABAH
  const nsHandlerSave = (e: React.FormEvent) => {
    e.preventDefault();
    if (!nsForm.nama || !nsForm.no_hp || !nsForm.kecamatan || !nsForm.estimasi_berat_kg || !nsForm.frekuensi_pickup || !nsForm.alamat) {
      alert("Error: Semua field isian wajib dilengkapi!");
      return;
    }

    if (nsSelectedId === null) {
      // Create
      const newId = nasabahList.length > 0 ? Math.max(...nasabahList.map(n => n.id)) + 1 : 1;
      const created: Nasabah = {
        id: newId,
        nama: nsForm.nama,
        alamat: nsForm.alamat,
        kecamatan: nsForm.kecamatan,
        no_hp: nsForm.no_hp,
        estimasi_berat_kg: Number(nsForm.estimasi_berat_kg),
        frekuensi_pickup: Number(nsForm.frekuensi_pickup),
        status: "MENUNGGU",
        tanggal_daftar: new Date().toISOString()
      };
      setNasabahList(prev => [created, ...prev]);
      alert("Nasabah baru berhasil didaftarkan!");
    } else {
      // Edit
      setNasabahList(prev => prev.map(n => n.id === nsSelectedId ? {
        ...n,
        nama: nsForm.nama!,
        alamat: nsForm.alamat!,
        kecamatan: nsForm.kecamatan!,
        no_hp: nsForm.no_hp!,
        estimasi_berat_kg: Number(nsForm.estimasi_berat_kg),
        frekuensi_pickup: Number(nsForm.frekuensi_pickup),
      } : n));
      alert("Data nasabah berhasil diperbarui.");
    }

    nsHandlerClear();
  };

  const nsHandlerClear = () => {
    setNsForm({ nama: "", no_hp: "", kecamatan: "Grogol", estimasi_berat_kg: undefined, frekuensi_pickup: undefined, alamat: "" });
    setNsSelectedId(null);
  };

  const nsHandlerDelete = (id: number) => {
    if (confirm("Apakah Anda yakin ingin menghapus data nasabah ini?")) {
      setNasabahList(prev => prev.filter(n => n.id !== id));
      nsHandlerClear();
    }
  };

  // CRUD HANDLERS - KENDARAAN
  const kdHandlerSave = (e: React.FormEvent) => {
    e.preventDefault();
    if (!kdForm.plat_nomor || !kdForm.kapasitas_kg || !kdForm.zona_aktif || !kdForm.status) {
      alert("Error: Semua field isian wajib dilengkapi!");
      return;
    }

    if (kdSelectedId === null) {
      // Create
      const newId = kendaraanList.length > 0 ? Math.max(...kendaraanList.map(k => k.id)) + 1 : 1;
      const created: Kendaraan = {
        id: newId,
        plat_nomor: kdForm.plat_nomor.toUpperCase(),
        kapasitas_kg: Number(kdForm.kapasitas_kg),
        status: kdForm.status,
        zona_aktif: kdForm.zona_aktif
      };
      setKendaraanList(prev => [...prev, created]);
      alert("Armada baru berhasil didaftarkan!");
    } else {
      // Edit
      setKendaraanList(prev => prev.map(k => k.id === kdSelectedId ? {
        ...k,
        plat_nomor: kdForm.plat_nomor!.toUpperCase(),
        kapasitas_kg: Number(kdForm.kapasitas_kg),
        status: kdForm.status!,
        zona_aktif: kdForm.zona_aktif!
      } : k));
      alert("Data armada berhasil diperbarui.");
    }
    kdHandlerClear();
  };

  const kdHandlerClear = () => {
    setKdForm({ plat_nomor: "", kapasitas_kg: undefined, status: "TERSEDIA", zona_aktif: "Grogol" });
    setKdSelectedId(null);
  };

  const kdHandlerDelete = (id: number) => {
    if (confirm("Apakah Anda yakin ingin menghapus data armada ini?")) {
      setKendaraanList(prev => prev.filter(k => k.id !== id));
      kdHandlerClear();
    }
  };

  // SYSTEM REFRESH TRIVIAL TRIGGER
  const handleSystemRefresh = () => {
    alert("Kanal visual tersinkronisasi murni dengan Driver MySQL.");
  };

  // DYNAMIC MAP CANVAS SIMULATOR OVERLAY
  const renderZoningCanvasOverlay = () => {
    // Collect zone names and counts
    const mappedZones = ["Grogol", "Palmerah", "Kebon Jeruk", "Kembangan", "Cengkareng"];
    return (
      <div className="relative w-full aspect-[4/3] bg-neutral-50 rounded-lg border border-emerald-100 flex items-center justify-center overflow-hidden p-3 shadow-inner">
        {/* Abstract Jakarta Map Vector Circles */}
        <div className="absolute inset-0 grid grid-cols-6 grid-rows-6 pointer-events-none opacity-[0.06]">
          {Array.from({ length: 36 }).map((_, i) => (
            <div key={i} className="border-r border-b border-emerald-900" />
          ))}
        </div>
        
        {/* Mini Compass */}
        <div className="absolute top-2 right-2 border border-neutral-300 rounded-full w-8 h-8 flex flex-col items-center justify-center text-[9px] text-neutral-500 font-mono">
          <span>N</span>
          <div className="w-1.5 h-1.5 bg-red-500 rounded-full -mt-0.5" />
        </div>

        <div className="relative w-full h-full">
          {mappedZones.map((zoneName, index) => {
            const urgency = ZONE_URGENCIES[zoneName] || 1;
            const customerCount = nasabahList.filter(n => n.kecamatan === zoneName && n.status === "MENUNGGU").length;
            
            // Dynamic coordinates representing DKI grids
            const offsets = [
              { top: "25%", left: "15%" }, // Grogol
              { top: "35%", left: "55%" }, // Palmerah
              { top: "65%", left: "25%" }, // Kebon Jeruk
              { top: "65%", left: "70%" }, // Kembangan
              { top: "78%", left: "45%" }, // Cengkareng
            ];

            const pos = offsets[index] || { top: "50%", left: "50%" };

            // Urgency boundaries color definition
            let boundaryColor = "border-emerald-500 bg-emerald-500/20 text-emerald-900";
            if (urgency === 3) {
              boundaryColor = "border-red-600 bg-red-500/20 text-red-900";
            } else if (urgency === 2) {
              boundaryColor = "border-amber-500 bg-amber-500/20 text-amber-900";
            }

            return (
              <div 
                key={zoneName} 
                style={{ top: pos.top, left: pos.left }}
                className={`absolute transform -translate-x-1/2 -translate-y-1/2 border-2 rounded-full p-2 w-[72px] h-[72px] flex flex-col items-center justify-center text-center shadow-md transition-all hover:scale-105 cursor-pointer backdrop-blur-[2px] ${boundaryColor}`}
              >
                <span className="text-[10px] font-bold tracking-tight">{zoneName}</span>
                <span className="text-[8px] font-medium opacity-85">({customerCount} waiting)</span>
              </div>
            );
          })}
        </div>
      </div>
    );
  };

  const getFilteredHistory = () => {
    return jadwalList.filter(j => {
      if (j.status !== "SELESAI") return false;
      const n = nasabahList.find(ns => ns.id === j.nasabah_id);
      const k = kendaraanList.find(kd => kd.id === j.kendaraan_id);
      if (!n) return false;

      // Time Filter
      if (repTime !== "Semua Waktu" && j.waktu_selesai) {
        const diffMs = Date.now() - new Date(j.waktu_selesai).getTime();
        const diffDays = diffMs / (1000 * 60 * 60 * 24);
        if (repTime === "Hari Ini" && diffDays > 1) return false;
        if (repTime === "Minggu Ini" && diffDays > 7) return false;
        if (repTime === "Bulan Ini" && diffDays > 30) return false;
      }

      // Zone Filter
      if (repZone !== "Semua Wilayah" && n.kecamatan !== repZone) return false;

      // Vehicle Filter
      if (repVehicle !== "Semua Kendaraan" && k?.plat_nomor !== repVehicle) return false;

      return true;
    });
  };

  const historyItems = getFilteredHistory();
  const summaryTotalWeight = historyItems.reduce((accum, curr) => accum + (curr.berat_aktual_kg || 0), 0);
  const summaryFinishedCount = historyItems.length;

  const getDominantVehiclePlat = () => {
    if (historyItems.length === 0) return "-";
    const counters: Record<string, number> = {};
    historyItems.forEach(j => {
      const k = kendaraanList.find(kd => kd.id === j.kendaraan_id);
      if (k) {
        counters[k.plat_nomor] = (counters[k.plat_nomor] || 0) + 1;
      }
    });
    let maxPlat = "-";
    let maxVal = 0;
    Object.entries(counters).forEach(([plat, val]) => {
      if (val > maxVal) {
        maxVal = val;
        maxPlat = `${plat} (${val} trips)`;
      }
    });
    return maxPlat;
  };

  // SOURCE FILES REPOSITORY FOR THE USER
  const SOURCE_TEMPLATES: Record<string, string> = {
    "pom.xml": `<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <groupId>com.ecopickup</groupId>
    <artifactId>ecopickup-logistics</artifactId>
    <version>1.0-SNAPSHOT</version>

    <properties>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <maven.compiler.source>25</maven.compiler.source>
        <maven.compiler.target>25</maven.compiler.target>
        <javafx.version>23</javafx.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.openjfx</groupId>
            <artifactId>javafx-controls</artifactId>
            <version>\${javafx.version}</version>
        </dependency>
        <dependency>
            <groupId>org.openjfx</groupId>
            <artifactId>javafx-fxml</artifactId>
            <version>\${javafx.version}</version>
        </dependency>
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <version>8.3.0</version>
        </dependency>
        <dependency>
            <groupId>com.zaxxer</groupId>
            <artifactId>HikariCP</artifactId>
            <version>5.1.0</version>
        </dependency>
    </dependencies>
</project>`,

    "schema.sql": `CREATE DATABASE IF NOT EXISTS ecopickup_db;
USE ecopickup_db;

CREATE TABLE nasabah (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nama VARCHAR(100),
  alamat TEXT,
  kecamatan VARCHAR(50),
  no_hp VARCHAR(20),
  estimasi_berat_kg DOUBLE,
  frekuensi_pickup INT,
  status ENUM('MENUNGGU','DIJADWALKAN','SELESAI') DEFAULT 'MENUNGGU',
  tanggal_daftar DATETIME DEFAULT CURRENT_TIMESTAMP,
  last_pickup DATETIME
);

CREATE TABLE kendaraan (
  id INT AUTO_INCREMENT PRIMARY KEY,
  plat_nomor VARCHAR(20) UNIQUE,
  kapasitas_kg DOUBLE,
  status ENUM('TERSEDIA','BERTUGAS','MAINTENANCE') DEFAULT 'TERSEDIA',
  zona_aktif VARCHAR(50)
);

CREATE TABLE jadwal_pickup (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nasabah_id INT,
  kendaraan_id INT,
  prioritas_score DOUBLE,
  status ENUM('PENDING','DISPATCHED','SELESAI') DEFAULT 'PENDING',
  waktu_dispatch DATETIME,
  waktu_selesai DATETIME,
  berat_aktual_kg DOUBLE,
  FOREIGN KEY (nasabah_id) REFERENCES nasabah(id),
  FOREIGN KEY (kendaraan_id) REFERENCES kendaraan(id)
);`,

    "PriorityQueueService.java": `package com.ecopickup.service;

import com.ecopickup.model.Nasabah;
import com.ecopickup.util.DatabaseConnection;
import java.sql.*;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

public class PriorityQueueService {
    
    public double calculatePriorityScore(Nasabah n, int zoneUrgency) {
        double capacityScore = n.getEstimasiBeratKg() * 0.5;
        double zoneScore = zoneUrgency * 15.0 * 0.3;
        
        long waitingHours = Duration.between(n.getTanggalDaftar(), LocalDateTime.now()).toHours();
        double waitingScore = Math.min(waitingHours, 120) * 0.5 * 0.2;
        
        return capacityScore + zoneScore + waitingScore;
    }

    public PriorityQueue<NasabahWithScore> getPriorityQueue() {
        PriorityQueue<NasabahWithScore> queue = new PriorityQueue<>(
            Comparator.comparingDouble(NasabahWithScore::score).reversed()
        );
        // Load customers & calculate scores ...
        return queue;
    }
    public record NasabahWithScore(Nasabah nasabah, double score) {}
}`,

    "MainApp.java": `package com.ecopickup;

import com.ecopickup.util.DatabaseConnection;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {
    @Override
    public void start(Stage primaryStage) throws Exception {
        DatabaseConnection.getConnection(); // Auto init
        Parent root = FXMLLoader.load(getClass().getResource("/fxml/MainLayout.fxml"));
        primaryStage.setTitle("EcoPickup — Bank Sampah Logistics");
        primaryStage.setScene(new Scene(root, 1100, 720));
        primaryStage.show();
    }
    public static void main(String[] args) { launch(args); }
}`
  };

  return (
    <div id="ecopickup_system_root" className="flex h-screen bg-[#F1F8E9] text-[#212121] overflow-hidden font-sans">
      
      {/* SIDEBAR NAVIGATION LEFT */}
      <aside className="w-64 bg-[#1B5E20] flex flex-col justify-between p-5 text-white shrink-0 border-r border-[#1B5E20]/30 select-none">
        <div className="space-y-6">
          <div className="flex items-center space-x-3 px-2">
            <div className="bg-[#76C442] p-1.5 rounded-lg text-white font-bold text-lg shadow-md">
              ♻️
            </div>
            <div>
              <h1 className="font-bold text-lg leading-tight">EcoPickup</h1>
              <p className="text-[10px] text-emerald-200 uppercase tracking-widest">Bank Sampah Logistics</p>
            </div>
          </div>

          <nav className="space-y-1.5">
            <button 
              id="sidebar_nav_dashboard"
              onClick={() => setActiveTab("dashboard")}
              className={`w-full flex items-center space-x-3 px-4 py-3 rounded-lg text-sm font-medium transition-all ${activeTab === "dashboard" ? "bg-[#76C442] text-white shadow-md font-bold" : "text-emerald-100 hover:bg-emerald-800/60"}`}
            >
              <Home size={18} />
              <span>🏠 Dashboard</span>
            </button>

            <button 
              id="sidebar_nav_antrian"
              onClick={() => setActiveTab("antrian")}
              className={`w-full flex items-center space-x-3 px-4 py-3 rounded-lg text-sm font-medium transition-all ${activeTab === "antrian" ? "bg-[#76C442] text-white shadow-md font-bold" : "text-emerald-100 hover:bg-emerald-800/60"}`}
            >
              <ListOrdered size={18} />
              <span>📋 Antrian Pickup</span>
            </button>

            <button 
              id="sidebar_nav_nasabah"
              onClick={() => setActiveTab("nasabah")}
              className={`w-full flex items-center space-x-3 px-4 py-3 rounded-lg text-sm font-medium transition-all ${activeTab === "nasabah" ? "bg-[#76C442] text-white shadow-md font-bold" : "text-emerald-100 hover:bg-emerald-800/60"}`}
            >
              <Users size={18} />
              <span>👥 Data Nasabah</span>
            </button>

            <button 
              id="sidebar_nav_kendaraan"
              onClick={() => setActiveTab("kendaraan")}
              className={`w-full flex items-center space-x-3 px-4 py-3 rounded-lg text-sm font-medium transition-all ${activeTab === "kendaraan" ? "bg-[#76C442] text-white shadow-md font-bold" : "text-emerald-100 hover:bg-[#1B5E20]/20 hover:bg-emerald-800/60"}`}
            >
              <Truck size={18} />
              <span>🚛 Manajemen Armada</span>
            </button>

            <button 
              id="sidebar_nav_jadwal"
              onClick={() => setActiveTab("jadwal")}
              className={`w-full flex items-center space-x-3 px-4 py-3 rounded-lg text-sm font-medium transition-all ${activeTab === "jadwal" ? "bg-[#76C442] text-white shadow-md font-bold" : "text-emerald-100 hover:bg-emerald-800/60"}`}
            >
              <CalendarDays size={18} />
              <span>📅 Jadwal &amp; Dispatch</span>
            </button>

            <button 
              id="sidebar_nav_laporan"
              onClick={() => setActiveTab("laporan")}
              className={`w-full flex items-center space-x-3 px-4 py-3 rounded-lg text-sm font-medium transition-all ${activeTab === "laporan" ? "bg-[#76C442] text-white shadow-md font-bold" : "text-emerald-100 hover:bg-emerald-800/60"}`}
            >
              <FileSpreadsheet size={18} />
              <span>📊 Laporan &amp; Riwayat</span>
            </button>
            
            <div className="pt-4 border-t border-emerald-800/40 my-2">
              <button 
                id="sidebar_nav_code_views"
                onClick={() => setActiveTab("code_views")}
                className={`w-full flex items-center space-x-3 px-4 py-2 rounded-lg text-xs font-semibold uppercase tracking-wider transition-all ${activeTab === "code_views" ? "bg-emerald-100 text-emerald-950 font-bold" : "text-emerald-200 hover:bg-emerald-800/60"}`}
              >
                <Code size={14} className="shrink-0" />
                <span>☕ Java &amp; SQL Source Code</span>
              </button>
            </div>
          </nav>
        </div>

        <div className="mt-auto pt-4 border-t border-emerald-800/40 text-emerald-100 space-y-1">
          <div className="flex items-center space-x-2 text-[11px] opacity-90">
            <div className="w-1.5 h-1.5 rounded-full bg-emerald-400 animate-pulse" />
            <span>Control Panel Connected</span>
          </div>
          <p className="text-[10px] text-emerald-300">Database: MySQL (Localhost)</p>
          <p className="text-[9px] text-emerald-400 opacity-60">IntelliJ JavaFX FlatUI Style</p>
        </div>
      </aside>

      {/* MAIN WORKSPACE WRAPPER */}
      <main className="flex-1 flex flex-col min-w-0 overflow-y-auto">
        
        {/* HEADER BAR */}
        <header className="bg-white border-b border-emerald-100 px-8 py-4 flex items-center justify-between shadow-sm select-none shrink-0">
          <div>
            <h2 className="text-xl font-bold text-[#1B5E20] tracking-tight">
              {activeTab === "dashboard" && "Dashboard Utama"}
              {activeTab === "antrian" && "Antrian Pickup"}
              {activeTab === "nasabah" && "Data Nasabah"}
              {activeTab === "kendaraan" && "Manajemen Armada"}
              {activeTab === "jadwal" && "Jadwal & Dispatch"}
              {activeTab === "laporan" && "Laporan & Riwayat"}
              {activeTab === "code_views" && "Java / Maven Project Structure"}
            </h2>
            <p className="text-xs text-neutral-500 font-medium">
              IKON / Unicode UI • Arsitektur Controller JavaFX-Compatible Desktop Simulation
            </p>
          </div>

          <div className="flex items-center space-x-3">
            <span className="text-xs bg-[#F1F8E9] px-3 py-1.5 border border-[#C8E6C9] rounded-md font-mono text-neutral-600">
              {new Date().toLocaleDateString("id-ID", { weekday: "long", day: "numeric", month: "long", year: "numeric" })}
            </span>
            <button 
              id="header_refresh_action"
              onClick={handleSystemRefresh}
              className="p-2 border border-[#C8E6C9] hover:bg-neutral-50 rounded-lg text-emerald-700 transition"
              title="Perbaharui kanal database"
            >
              <RefreshCw size={16} />
            </button>
          </div>
        </header>

        {/* WORKSPACE VIEW CONTENT */}
        <div className="p-8 flex-1 min-h-0 select-none">
          {matchingAction && (
            <div className="fixed inset-0 bg-neutral-900/40 backdrop-blur-[2px] z-50 flex flex-col items-center justify-center text-white">
              <div className="bg-white p-6 rounded-lg shadow-xl text-neutral-800 flex flex-col items-center space-y-4 max-w-sm text-center">
                <RefreshCw size={36} className="text-[#1B5E20] animate-spin" />
                <h3 className="font-bold text-lg text-emerald-900">PriorityQueue Matching Running...</h3>
                <p className="text-xs text-neutral-500">
                  Sistem mengekstrak nasabah berbobot prioritas sampah tertinggi dan menyelaraskannya dengan unit kendaraan aktif.
                </p>
              </div>
            </div>
          )}

          {/* TAB 1: DASHBOARD UTAMA */}
          {activeTab === "dashboard" && (
            <div className="space-y-6">
              {/* Stats Grid */}
              <div className="grid grid-cols-1 md:grid-cols-4 gap-5">
                <div className="bg-white p-5 rounded-xl border border-emerald-100 shadow-sm space-y-2">
                  <span className="text-[11px] font-bold tracking-wider text-neutral-400 uppercase">REQUEST PICKUP HARI INI</span>
                  <div className="text-3xl font-extrabold text-[#76C442]">{statsTodayPickupRequests}</div>
                  <p className="text-[10px] text-neutral-400">Nasabah menunggu antrean</p>
                </div>
                <div className="bg-white p-5 rounded-xl border border-emerald-100 shadow-sm space-y-2">
                  <span className="text-[11px] font-bold tracking-wider text-neutral-400 uppercase">KENDARAAN AKTIF</span>
                  <div className="text-3xl font-extrabold text-[#76C442]">{statsActiveVehicles} / {statsTotalVehicles}</div>
                  <p className="text-[10px] text-neutral-400">Unit bertugas di lapangan</p>
                </div>
                <div className="bg-white p-5 rounded-xl border border-emerald-100 shadow-sm space-y-2">
                  <span className="text-[11px] font-bold tracking-wider text-neutral-400 uppercase">WILAYAH TERLAYANI</span>
                  <div className="text-3xl font-extrabold text-[#76C442]">{statsZonesServedCount} Wilayah</div>
                  <p className="text-[10px] text-neutral-400">Cakupan logistik aktif</p>
                </div>
                <div className="bg-white p-5 rounded-xl border border-emerald-100 shadow-sm space-y-2">
                  <span className="text-[11px] font-bold tracking-wider text-neutral-400 uppercase">RATA-RATA WAKTU TUNGGU</span>
                  <div className="text-3xl font-extrabold text-[#76C442]">{currentAvgWaitingTimeString()}</div>
                  <p className="text-[10px] text-neutral-400">Sejak request nasabah masuk</p>
                </div>
              </div>

              {/* Central Map Grid and PriorityQueue display */}
              <div className="grid grid-cols-1 lg:grid-cols-12 gap-6">
                
                {/* Visual Area Map Left */}
                <div className="lg:col-span-5 bg-white p-5 rounded-xl border border-emerald-100 shadow-sm h-full flex flex-col justify-between">
                  <div className="mb-3 space-y-1">
                    <h3 className="font-bold text-[#1B5E20] text-[15px]">🗺 Peta Urgensi Wilayah (Geofencing Grid)</h3>
                    <p className="text-[11px] text-neutral-400">Zonasi DKI Jakarta secara real-time berdasarkan bobot muatan sampah nasabah.</p>
                  </div>
                  {renderZoningCanvasOverlay()}
                  <div className="mt-3 flex items-center justify-between text-[11px] text-neutral-500 border-t border-neutral-100 pt-3 font-mono">
                    <span className="flex items-center space-x-1">
                      <span className="w-2.5 h-2.5 rounded-full bg-red-500 inline-block" /> <span>Urgent (Tinggi)</span>
                    </span>
                    <span className="flex items-center space-x-1">
                      <span className="w-2.5 h-2.5 rounded-full bg-amber-500 inline-block" /> <span>Moderate (Sedang)</span>
                    </span>
                    <span className="flex items-center space-x-1">
                      <span className="w-2.5 h-2.5 rounded-full bg-emerald-500 inline-block" /> <span>Low (Rendah)</span>
                    </span>
                  </div>
                </div>

                {/* Table Priority Queue right */}
                <div className="lg:col-span-7 bg-white p-5 rounded-xl border border-emerald-100 shadow-sm">
                  <div className="mb-4 flex items-center justify-between">
                    <div>
                      <h3 className="font-bold text-[#1B5E20] text-[15px]">📋 Antrian Utama Prioritas (Priority Queue)</h3>
                      <p className="text-[11px] text-neutral-400">Logistik diurutkan berdasarkan skor muatan, zona urgensi &amp; durasi mengantre.</p>
                    </div>
                  </div>

                  <div className="overflow-x-auto rounded-lg border border-emerald-100">
                    <table className="w-full text-left border-collapse">
                      <thead>
                        <tr className="bg-[#2E7D32] text-white text-xs font-semibold uppercase">
                          <th className="p-3 w-16">Rank</th>
                          <th className="p-3">Nasabah</th>
                          <th className="p-3">Kecamatan</th>
                          <th className="p-3">Estimasi (kg)</th>
                          <th className="p-3 text-right">Priority Score</th>
                        </tr>
                      </thead>
                      <tbody className="text-xs divide-y divide-emerald-50">
                        {getPriorityQueueList().slice(0, 5).map((row, index) => {
                          const waitHours = Math.max(0, (Date.now() - new Date(row.nasabah.tanggal_daftar).getTime()) / (1000 * 60 * 60));
                          
                          return (
                            <tr key={row.nasabah.id} className="hover:bg-amber-50/20 even:bg-[#F9FBE7]/50">
                              <td className="p-3 font-mono text-neutral-500 font-bold">
                                {index === 0 && "🏆 #1"}
                                {index === 1 && "🥈 #2"}
                                {index === 2 && "🥉 #3"}
                                {index > 2 && `#${index + 1}`}
                              </td>
                              <td className="p-3 font-bold text-neutral-800">{row.nasabah.nama}</td>
                              <td className="p-3">
                                <span className={`px-2 py-0.5 rounded text-[10px] font-bold uppercase ${
                                  ZONE_URGENCIES[row.nasabah.kecamatan] === 3 ? "bg-red-100 text-red-700" :
                                  ZONE_URGENCIES[row.nasabah.kecamatan] === 2 ? "bg-amber-100 text-amber-700" : "bg-emerald-100 text-emerald-700"
                                }`}>
                                  {row.nasabah.kecamatan}
                                </span>
                              </td>
                              <td className="p-3 font-mono font-bold text-emerald-800">{row.nasabah.estimasi_berat_kg} kg</td>
                              <td className="p-3 text-right font-mono font-extrabold text-[#76C442]">{row.score}</td>
                            </tr>
                          );
                        })}
                        {getPriorityQueueList().length === 0 && (
                          <tr>
                            <td colSpan={5} className="p-8 text-center text-neutral-400 font-medium font-mono text-xs">
                              Tidak ada antrean pickup aktif.
                            </td>
                          </tr>
                        )}
                      </tbody>
                    </table>
                  </div>
                </div>

              </div>
            </div>
          )}

          {/* TAB 2: ANTRIAN PICKUP */}
          {activeTab === "antrian" && (
            <div className="space-y-6">
              <div className="bg-white p-5 rounded-xl border border-emerald-100 shadow-sm flex items-center justify-between">
                <div>
                  <h3 className="font-bold text-[#1B5E20] text-base">Urutan Pengangkutan Berdasarkan Bobot Prioritas</h3>
                  <p className="text-xs text-neutral-400">
                    Sistem otomatis menghitung dinamika urutan: <span className="font-bold text-neutral-600">50% Kapasitas + 30% Urgensi Zona + 20% Durasi Tunggu</span>.
                  </p>
                </div>
                <div className="flex space-x-2">
                  <button 
                    id="antrian_refresh_btn"
                    onClick={() => alert("Antrean disinkronkan.")}
                    className="px-4 py-2 bg-white text-[#1B5E20] border border-[#1B5E20] rounded-lg text-xs font-bold hover:bg-[#F1F8E1] transition"
                  >
                    🔄 Refresh Antrian
                  </button>
                  <button 
                    id="antrian_dispatch_btn"
                    onClick={handleDispatchTopQueue}
                    className="px-4 py-2 bg-[#76C442] text-white rounded-lg text-xs font-semibold hover:bg-emerald-600 transition shadow-sm"
                  >
                    ⚡ Dispatch Prioritas Teratas
                  </button>
                </div>
              </div>

              <div className="bg-white p-6 rounded-xl border border-emerald-100 shadow-sm">
                <div className="overflow-x-auto rounded-lg border border-emerald-100">
                  <table className="w-full text-left border-collapse">
                    <thead>
                      <tr className="bg-[#2E7D32] text-white text-xs font-semibold uppercase">
                        <th className="p-3 w-16">Rank</th>
                        <th className="p-3">Nama Nasabah</th>
                        <th className="p-3">Alamat</th>
                        <th className="p-3 font-semibold">Wilayah</th>
                        <th className="p-3">Estimasi (kg)</th>
                        <th className="p-3">Waktu Tunggu</th>
                        <th className="p-3 text-right">Priority Score</th>
                      </tr>
                    </thead>
                    <tbody className="text-xs divide-y divide-emerald-50">
                      {getPriorityQueueList().map((row, index) => {
                        const waitMs = Date.now() - new Date(row.nasabah.tanggal_daftar).getTime();
                        const waitHours = Math.max(0, waitMs / (1000 * 60 * 60));
                        let timeString = `${waitHours.toFixed(1)} jam`;
                        if (waitHours < 1) {
                          timeString = `${Math.round(waitHours * 60)} menit`;
                        }

                        return (
                          <tr key={row.nasabah.id} className="hover:bg-amber-50/20 even:bg-[#F9FBE7]/40">
                            <td className="p-3 font-mono font-bold text-neutral-500">#{index + 1}</td>
                            <td className="p-3 font-bold text-neutral-800">{row.nasabah.nama}</td>
                            <td className="p-3 text-neutral-500 truncate max-w-xs">{row.nasabah.alamat}</td>
                            <td className="p-3 font-semibold text-neutral-700">{row.nasabah.kecamatan}</td>
                            <td className="p-3 font-bold text-emerald-800 font-mono">{row.nasabah.estimasi_berat_kg} kg</td>
                            <td className="p-3 text-neutral-400 font-mono italic">{timeString} ago</td>
                            <td className="p-3 text-right font-mono font-extrabold text-[#76C442]">{row.score}</td>
                          </tr>
                        );
                      })}
                      {getPriorityQueueList().length === 0 && (
                        <tr>
                          <td colSpan={7} className="p-12 text-center text-neutral-400 font-medium">
                            Semua nasabah telah terjadwalkan / selesai diangkut!
                          </td>
                        </tr>
                      )}
                    </tbody>
                  </table>
                </div>
              </div>
            </div>
          )}

          {/* TAB 3: DATA NASABAH (CRUD) */}
          {activeTab === "nasabah" && (
            <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 h-full items-start">
              
              {/* Form Input panel */}
              <div className="lg:col-span-4 bg-white p-5 rounded-xl border border-emerald-100 shadow-sm space-y-4">
                <div className="border-b border-light pb-3">
                  <h3 className="font-bold text-[#1B5E20] text-base">
                    {nsSelectedId ? "Edit Data Nasabah" : "Registrasi Nasabah Baru"}
                  </h3>
                  <p className="text-[11px] text-neutral-400">Atur database profil nasabah ecopickup.</p>
                </div>

                <form onSubmit={nsHandlerSave} className="space-y-4 text-xs">
                  <div className="space-y-1">
                    <label className="font-semibold text-neutral-600 block">Nama Lengkap*</label>
                    <input 
                      id="ns_input_nama"
                      type="text"
                      required
                      value={nsForm.nama || ""}
                      onChange={e => setNsForm({ ...nsForm, nama: e.target.value })}
                      placeholder="misal: Budi Santoso"
                      className="w-full text-xs p-2.5 border border-[#C8E6C9] rounded-md outline-none focus:border-[#76C442] focus:ring-1 focus:ring-[#76C442]" 
                    />
                  </div>

                  <div className="space-y-1">
                    <label className="font-semibold text-neutral-600 block">No. Handphone / WA*</label>
                    <input 
                      id="ns_input_nohp"
                      type="tel"
                      required
                      value={nsForm.no_hp || ""}
                      onChange={e => setNsForm({ ...nsForm, no_hp: e.target.value })}
                      placeholder="misal: 0812xxxxxxxx"
                      className="w-full text-xs p-2.5 border border-[#C8E6C9] rounded-md outline-none focus:border-[#76C442] focus:ring-1 focus:ring-[#76C442]" 
                    />
                  </div>

                  <div className="grid grid-cols-2 gap-3">
                    <div className="space-y-1">
                      <label className="font-semibold text-neutral-600 block">Kecamatan/Zona*</label>
                      <select 
                        id="ns_input_kecamatan"
                        value={nsForm.kecamatan || "Grogol"}
                        onChange={e => setNsForm({ ...nsForm, kecamatan: e.target.value })}
                        className="w-full text-xs p-2.5 bg-white border border-[#C8E6C9] rounded-md outline-none focus:border-[#76C442]"
                      >
                        {Object.keys(ZONE_URGENCIES).map(z => (
                          <option key={z} value={z}>{z}</option>
                        ))}
                      </select>
                    </div>

                    <div className="space-y-1">
                      <label className="font-semibold text-neutral-600 block flex justify-between">
                        <span>Estimasi Sampah*</span> <span className="text-[10px] text-neutral-400">(kg)</span>
                      </label>
                      <input 
                        id="ns_input_berat"
                        type="number"
                        step="0.1"
                        required
                        value={nsForm.estimasi_berat_kg === undefined ? "" : nsForm.estimasi_berat_kg}
                        onChange={e => setNsForm({ ...nsForm, estimasi_berat_kg: e.target.value ? parseFloat(e.target.value) : undefined })}
                        placeholder="misal: 15.5"
                        className="w-full text-xs p-2.5 border border-[#C8E6C9] rounded-md outline-none focus:border-[#76C442]" 
                      />
                    </div>
                  </div>

                  <div className="space-y-1">
                    <label className="font-semibold text-neutral-600 block flex justify-between">
                      <span>Frekuensi Pickup*</span> <span className="text-[10px] text-neutral-400">(kali/bulan)</span>
                    </label>
                    <input 
                      id="ns_input_frekuensi"
                      type="number"
                      required
                      value={nsForm.frekuensi_pickup === undefined ? "" : nsForm.frekuensi_pickup}
                      onChange={e => setNsForm({ ...nsForm, frekuensi_pickup: e.target.value ? parseInt(e.target.value, 10) : undefined })}
                      placeholder="misal: 4"
                      className="w-full text-xs p-2.5 border border-[#C8E6C9] rounded-md outline-none focus:border-[#76C442]" 
                    />
                  </div>

                  <div className="space-y-1">
                    <label className="font-semibold text-neutral-600 block">Alamat Rumah Lengkap*</label>
                    <textarea 
                      id="ns_input_alamat"
                      required
                      rows={3}
                      value={nsForm.alamat || ""}
                      onChange={e => setNsForm({ ...nsForm, alamat: e.target.value })}
                      placeholder="Jl. Raya No. X..."
                      className="w-full text-xs p-2.5 border border-[#C8E6C9] rounded-md outline-none focus:border-[#76C442]" 
                    />
                  </div>

                  <div className="flex space-x-2 pt-2">
                    <button 
                      id="ns_btn_submit"
                      type="submit" 
                      className="flex-1 py-2.5 bg-[#76C442] hover:bg-emerald-600 text-white font-bold rounded-lg transition"
                    >
                      {nsSelectedId ? "✏ Update" : "💾 Simpan"}
                    </button>
                    <button 
                      id="ns_btn_clear"
                      type="button" 
                      onClick={nsHandlerClear}
                      className="px-3 py-2.5 bg-neutral-100 hover:bg-neutral-200 text-neutral-600 rounded-lg transition"
                    >
                      Clear
                    </button>
                    {nsSelectedId && (
                      <button 
                        id="ns_btn_delete"
                        type="button" 
                        onClick={() => nsHandlerDelete(nsSelectedId)}
                        className="px-3 py-2.5 bg-red-600 hover:bg-red-700 text-white rounded-lg transition"
                      >
                        🗑 Hapus
                      </button>
                    )}
                  </div>
                </form>
              </div>

              {/* Data Table Grid */}
              <div className="lg:col-span-8 bg-white p-5 rounded-xl border border-emerald-100 shadow-sm space-y-4">
                <div className="flex flex-col sm:flex-row gap-2 justify-between items-start sm:items-center">
                  <h3 className="font-bold text-[#1B5E20] text-sm md:text-base">Daftar Nasabah Bank Sampah</h3>
                  <div className="flex flex-wrap items-center gap-2">
                    {/* Text Search */}
                    <div className="relative">
                      <Search size={14} className="absolute left-2 top-1.5 text-neutral-400" />
                      <input 
                        id="ns_search_box"
                        type="search"
                        value={nsSearch}
                        onChange={e => setNsSearch(e.target.value)}
                        placeholder="Cari nama/HP..."
                        className="text-[11px] pl-7 pr-2.5 py-1 p-2 border border-[#C8E6C9] bg-white rounded-md outline-none focus:border-[#76C442] w-36"
                      />
                    </div>
                    {/* Zone selector */}
                    <select 
                      id="ns_filter_zone"
                      value={nsZoneFilter}
                      onChange={e => setNsZoneFilter(e.target.value)}
                      className="text-[11px] bg-white text-neutral-700 py-1 px-2 border border-[#C8E6C9] rounded-md"
                    >
                      <option value="Semua Wilayah">Semua Wilayah</option>
                      {Object.keys(ZONE_URGENCIES).map(z => (
                        <option key={z} value={z}>{z}</option>
                      ))}
                    </select>
                  </div>
                </div>

                <div className="overflow-x-auto rounded-lg border border-emerald-100">
                  <table className="w-full text-left border-collapse">
                    <thead>
                      <tr className="bg-[#2E7D32] text-white text-xs font-semibold uppercase">
                        <th className="p-3 w-12 text-center">ID</th>
                        <th className="p-3">Nama</th>
                        <th className="p-3">Wilayah</th>
                        <th className="p-3 py-1.5">No HP</th>
                        <th className="p-3 w-28">Estimasi (kg)</th>
                        <th className="p-3 w-16 text-center">Freq</th>
                        <th className="p-3 text-center">Status</th>
                      </tr>
                    </thead>
                    <tbody className="text-xs divide-y divide-emerald-50">
                      {nasabahList
                        .filter(n => {
                          const matchSearch = n.nama.toLowerCase().includes(nsSearch.toLowerCase()) || n.no_hp.includes(nsSearch);
                          const matchZone = nsZoneFilter === "Semua Wilayah" || n.kecamatan === nsZoneFilter;
                          return matchSearch && matchZone;
                        })
                        .map(n => (
                          <tr 
                            key={n.id} 
                            onClick={() => {
                              setNsSelectedId(n.id);
                              setNsForm(n);
                              btnSaveClickEffect();
                            }}
                            className={`cursor-pointer transition-all ${nsSelectedId === n.id ? "bg-[#E2F1F8] font-medium" : "hover:bg-amber-50/20 even:bg-[#F9FBE7]/40"}`}
                          >
                            <td className="p-3 text-center font-mono font-semibold text-[#1B5E20]">{n.id}</td>
                            <td className="p-3 font-bold text-neutral-800">{n.nama}</td>
                            <td className="p-3 font-medium text-neutral-600">{n.kecamatan}</td>
                            <td className="p-3 font-mono">{n.no_hp}</td>
                            <td className="p-3 font-mono font-bold text-emerald-800">{n.estimasi_berat_kg} kg</td>
                            <td className="p-3 text-center font-mono">{n.frekuensi_pickup}</td>
                            <td className="p-3 text-center">
                              <span className={`px-2 py-0.5 rounded text-[9px] font-bold tracking-tight uppercase ${
                                n.status === "MENUNGGU" ? "bg-amber-100 text-amber-800" :
                                n.status === "DIJADWALKAN" ? "bg-sky-100 text-sky-800" : "bg-emerald-100 text-emerald-800"
                              }`}>
                                {n.status}
                              </span>
                            </td>
                          </tr>
                        ))}
                    </tbody>
                  </table>
                </div>
              </div>

            </div>
          )}

          {/* TAB 4: MANAJEMEN ARMADA */}
          {activeTab === "kendaraan" && (
            <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 h-full items-start">
              
              {/* Form Input panel */}
              <div className="lg:col-span-4 bg-white p-5 rounded-xl border border-emerald-100 shadow-sm space-y-4">
                <div className="border-b border-light pb-3">
                  <h3 className="font-bold text-[#1B5E20] text-base">
                    {kdSelectedId ? "Edit Item Armada" : "Pendaftaran Armada Baru"}
                  </h3>
                  <p className="text-[11px] text-neutral-400">Atur unit truk/motor pengangkut.</p>
                </div>

                <form onSubmit={kdHandlerSave} className="space-y-4 text-xs">
                  <div className="space-y-1">
                    <label className="font-semibold text-neutral-600 block">Nomor Plat Polisi*</label>
                    <input 
                      id="kd_input_plat"
                      type="text"
                      required
                      value={kdForm.plat_nomor || ""}
                      onChange={e => setKdForm({ ...kdForm, plat_nomor: e.target.value })}
                      placeholder="misal: B 1234 PA"
                      className="w-full text-xs p-2.5 border border-[#C8E6C9] rounded-md outline-none focus:border-[#76C442]" 
                    />
                  </div>

                  <div className="space-y-1">
                    <label className="font-semibold text-neutral-600 block flex justify-between">
                      <span>Kapasitas Angkut Maks*</span> <span className="text-[10px] text-neutral-400">(kg)</span>
                    </label>
                    <input 
                      id="kd_input_kapasitas"
                      type="number"
                      required
                      value={kdForm.kapasitas_kg === undefined ? "" : kdForm.kapasitas_kg}
                      onChange={e => setKdForm({ ...kdForm, kapasitas_kg: e.target.value ? parseFloat(e.target.value) : undefined })}
                      placeholder="misal: 150"
                      className="w-full text-xs p-2.5 border border-[#C8E6C9] rounded-md outline-none focus:border-[#76C442]" 
                    />
                  </div>

                  <div className="space-y-1">
                    <label className="font-semibold text-neutral-600 block">Zona Operasional Hub*</label>
                    <select 
                      id="kd_input_zona"
                      value={kdForm.zona_aktif || "Grogol"}
                      onChange={e => setKdForm({ ...kdForm, zona_aktif: e.target.value })}
                      className="w-full text-xs p-2.5 bg-white border border-[#C8E6C9] rounded-md outline-none focus:border-[#76C442]"
                    >
                      {Object.keys(ZONE_URGENCIES).map(z => (
                        <option key={z} value={z}>{z}</option>
                      ))}
                    </select>
                  </div>

                  <div className="space-y-1">
                    <label className="font-semibold text-[#1B5E20] block">Status Ops Armada*</label>
                    <select 
                      id="kd_input_status"
                      value={kdForm.status || "TERSEDIA"}
                      onChange={e => setKdForm({ ...kdForm, status: e.target.value as any })}
                      className="w-full text-xs p-2.5 bg-white border border-[#C8E6C9] rounded-md outline-none focus:border-[#76C442]"
                    >
                      <option value="TERSEDIA">TERSEDIA</option>
                      <option value="BERTUGAS">BERTUGAS</option>
                      <option value="MAINTENANCE">MAINTENANCE</option>
                    </select>
                  </div>

                  <div className="flex space-x-2 pt-2">
                    <button 
                      id="kd_btn_submit"
                      type="submit" 
                      className="flex-1 py-2.5 bg-[#76C442] hover:bg-emerald-600 text-white font-bold rounded-lg transition"
                    >
                      {kdSelectedId ? "✏ Update" : "💾 Simpan"}
                    </button>
                    <button 
                      id="kd_btn_clear"
                      type="button" 
                      onClick={kdHandlerClear}
                      className="px-3 py-2.5 bg-neutral-100 hover:bg-neutral-200 text-neutral-600 rounded-lg transition"
                    >
                      Clear
                    </button>
                    {kdSelectedId && (
                      <button 
                        id="kd_btn_delete"
                        type="button" 
                        onClick={() => kdHandlerDelete(kdSelectedId)}
                        className="px-3 py-2.5 bg-red-600 hover:bg-red-700 text-white rounded-lg transition"
                      >
                        🗑 Hapus
                      </button>
                    )}
                  </div>
                </form>
              </div>

              {/* Data Table Grid */}
              <div className="lg:col-span-8 bg-white p-5 rounded-xl border border-emerald-100 shadow-sm space-y-4">
                <div className="flex items-center justify-between">
                  <h3 className="font-bold text-[#1B5E20] text-sm md:text-base">Armada Penjemput Terdaftar</h3>
                </div>

                <div className="overflow-x-auto rounded-lg border border-emerald-100">
                  <table className="w-full text-left border-collapse">
                    <thead>
                      <tr className="bg-[#2E7D32] text-white text-xs font-semibold uppercase">
                        <th className="p-3 w-16 text-center">ID</th>
                        <th className="p-3">Plat Nomor</th>
                        <th className="p-3">Kapasitas Maks</th>
                        <th className="p-3">Zona Aktif Hub</th>
                        <th className="p-3 text-center">Status Operasional</th>
                      </tr>
                    </thead>
                    <tbody className="text-xs divide-y divide-emerald-50">
                      {kendaraanList.map(k => (
                        <tr 
                          key={k.id} 
                          onClick={() => {
                            setKdSelectedId(k.id);
                            setKdForm(k);
                          }}
                          className={`cursor-pointer transition-all ${kdSelectedId === k.id ? "bg-[#E2F1F8] font-medium" : "hover:bg-amber-50/20 even:bg-[#F9FBE7]/40"}`}
                        >
                          <td className="p-3 text-center font-mono font-semibold text-[#1B5E20]">{k.id}</td>
                          <td className="p-3 font-extrabold text-neutral-800 tracking-wider font-mono">{k.plat_nomor}</td>
                          <td className="p-3 font-mono text-emerald-800 font-bold">{k.kapasitas_kg} kg</td>
                          <td className="p-3 font-semibold text-neutral-700">{k.zona_aktif}</td>
                          <td className="p-3 text-center">
                            <span className={`px-3 py-1 rounded-full text-[9px] font-bold tracking-tight uppercase ${
                              k.status === "TERSEDIA" ? "bg-emerald-100 text-emerald-800" :
                              k.status === "BERTUGAS" ? "bg-sky-100 text-sky-800" : "bg-red-100 text-red-800"
                            }`}>
                              {k.status}
                            </span>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>

            </div>
          )}

          {/* TAB 5: JADWAL & DISPATCH */}
          {activeTab === "jadwal" && (
            <div className="space-y-6">
              
              {/* Launcher Header Panel */}
              <div className="bg-white p-5 rounded-xl border border-emerald-100 shadow-sm flex flex-col md:flex-row gap-2 justify-between items-start md:items-center">
                <div>
                  <h3 className="font-bold text-[#1B5E20] text-base">Logika Auto-Scheduling Otomatis (Priority Matching)</h3>
                  <p className="text-xs text-neutral-400">
                    Sistem otomatis akan menjodohkan armada kosong dengan antrean nasabah berprioritas teratas di zone yang sama.
                  </p>
                </div>
                <button 
                  id="jadwal_autoschedule_trigger"
                  onClick={handleAutoSchedule}
                  className="px-5 py-2.5 bg-[#76C442] hover:bg-emerald-600 text-white rounded-lg text-xs font-bold transition shadow-sm"
                >
                  ⚡ Auto Schedule (Match Priority)
                </button>
              </div>

              {/* Lower split grids */}
              <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
                
                {/* Active schedule list table left */}
                <div className="lg:col-span-8 bg-white p-5 rounded-xl border border-emerald-100 shadow-sm space-y-4">
                  <h3 className="font-bold text-[#1B5E20] text-sm md:text-base">Jadwal Pengangkutan Aktif &amp; Berjalan</h3>

                  <div className="overflow-x-auto rounded-lg border border-emerald-100">
                    <table className="w-full text-left border-collapse">
                      <thead>
                        <tr className="bg-[#2E7D32] text-white text-xs font-semibold uppercase">
                          <th className="p-3 w-12 text-center">ID</th>
                          <th className="p-3">Nasabah</th>
                          <th className="p-3">Kecamatan</th>
                          <th className="p-3">Armada</th>
                          <th className="p-3">Score</th>
                          <th className="p-3">Status</th>
                          <th className="p-3 text-right">Aksi Ops</th>
                        </tr>
                      </thead>
                      <tbody className="text-xs divide-y divide-emerald-50">
                        {jadwalList
                          .filter(j => j.status !== "SELESAI")
                          .map(j => {
                            const n = nasabahList.find(ns => ns.id === j.nasabah_id);
                            const k = kendaraanList.find(kd => kd.id === j.kendaraan_id);

                            return (
                              <tr 
                                key={j.id} 
                                onClick={() => {
                                  setSelectedJadwalId(j.id);
                                  if (k) setOverrideVehicleId(k.id);
                                }}
                                className={`cursor-pointer transition-all ${selectedJadwalId === j.id ? "bg-[#E2F1F8] font-medium" : "hover:bg-amber-50/20 even:bg-[#F9FBE7]/40"}`}
                              >
                                <td className="p-3 text-center font-mono font-semibold text-[#1B5E20]">{j.id}</td>
                                <td className="p-3 font-bold text-neutral-800">{n ? n.nama : `Nasabah #${j.nasabah_id}`}</td>
                                <td className="p-3 font-semibold text-neutral-600">{n ? n.kecamatan : "-"}</td>
                                <td className="p-3 font-mono font-extrabold text-neutral-700 tracking-wide">{k ? k.plat_nomor : "-"}</td>
                                <td className="p-3 font-mono text-[#76C442] font-extrabold">{j.prioritas_score}</td>
                                <td className="p-3">
                                  <span className={`px-2 py-0.5 rounded text-[9px] font-bold uppercase ${
                                    j.status === "PENDING" ? "bg-amber-100 text-amber-800" : "bg-sky-100 text-sky-800"
                                  }`}>
                                    {j.status}
                                  </span>
                                </td>
                                <td className="p-3 text-right space-x-1.5 whitespace-nowrap">
                                  {j.status === "PENDING" ? (
                                    <button 
                                      id={`dispatch_btn_jp_${j.id}`}
                                      onClick={(e) => {
                                        e.stopPropagation();
                                        handleDispatchArmada(j.id);
                                      }}
                                      className="px-2.5 py-1 bg-sky-600 hover:bg-sky-700 text-white rounded font-bold text-[10px]"
                                    >
                                      🚀 Dispatch
                                    </button>
                                  ) : (
                                    <button 
                                      id={`complete_btn_jp_${j.id}`}
                                      onClick={(e) => {
                                        e.stopPropagation();
                                        handleCompletePickup(j.id);
                                      }}
                                      className="px-2.5 py-1 bg-emerald-700 hover:bg-emerald-800 text-white rounded font-bold text-[10px]"
                                    >
                                      ✓ Selesai
                                    </button>
                                  )}
                                </td>
                              </tr>
                            );
                          })}
                        {jadwalList.filter(j => j.status !== "SELESAI").length === 0 && (
                          <tr>
                            <td colSpan={7} className="p-12 text-center text-neutral-400 font-medium font-mono text-xs">
                              Tidak ada jadwal dispatch aktif berkendara saat ini.
                            </td>
                          </tr>
                        )}
                      </tbody>
                    </table>
                  </div>
                </div>

                {/* Manual Override controls right */}
                <div className="lg:col-span-4 bg-white p-5 rounded-xl border border-emerald-100 shadow-sm space-y-4">
                  <div className="border-b border-light pb-2">
                    <h3 className="font-bold text-[#1B5E20] text-sm md:text-base">Manual Override Controls</h3>
                    <p className="text-[11px] text-neutral-400">Bypass manual logistik prioritas matching.</p>
                  </div>

                  <div className="space-y-4 text-xs">
                    <div className="space-y-1">
                      <label className="font-semibold text-neutral-600 block">Jadwal Terpilih Ref ID</label>
                      <input 
                        type="text" 
                        readOnly
                        placeholder="Klik baris jadwal di kiri"
                        value={selectedJadwalId ? `JADWAL RECORD REF #${selectedJadwalId}` : ""}
                        className="w-full p-2.5 bg-neutral-50 text-neutral-500 border border-neutral-200 rounded font-bold"
                      />
                    </div>

                    <div className="space-y-1">
                      <label className="font-semibold text-neutral-600 block">Nasabah Terpenuhi</label>
                      <input 
                        type="text" 
                        readOnly
                        value={selectedJadwalId ? 
                          (nasabahList.find(ns => ns.id === (jadwalList.find(j => j.id === selectedJadwalId)?.nasabah_id))?.nama || "Unknown") 
                          : ""
                        }
                        className="w-full p-2.5 bg-neutral-50 text-neutral-500 border border-neutral-200 rounded font-bold"
                      />
                    </div>

                    <div className="space-y-1">
                      <label className="font-semibold text-neutral-600 block">Alokasi Armada Baru</label>
                      <select 
                        id="jadwal_override_select_vehicle"
                        value={overrideVehicleId || ""}
                        onChange={e => setOverrideVehicleId(e.target.value ? parseInt(e.target.value, 10) : null)}
                        disabled={!selectedJadwalId}
                        className="w-full p-2.5 bg-white border border-[#C8E6C9] rounded-md outline-none disabled:opacity-50"
                      >
                        <option value="">-- Ganti Armada --</option>
                        {kendaraanList
                          .filter(k => k.status === "TERSEDIA" || (selectedJadwalId && k.id === (jadwalList.find(j => j.id === selectedJadwalId)?.kendaraan_id)))
                          .map(k => (
                            <option key={k.id} value={k.id}>
                              {k.plat_nomor} (Caps: {k.kapasitas_kg} kg — Hub: {k.zona_aktif})
                            </option>
                          ))}
                      </select>
                    </div>

                    <div className="space-y-2 pt-2">
                      <button 
                        id="jadwal_override_save_btn"
                        onClick={handleOverrideSave}
                        disabled={!selectedJadwalId || !overrideVehicleId}
                        className="w-full py-2.5 bg-[#76C442] hover:bg-emerald-600 text-white font-bold rounded-lg transition disabled:opacity-50 text-xs shadow-sm"
                      >
                        💾 Simpan Manual Override
                      </button>
                      <button 
                        id="jadwal_override_cancel_btn"
                        onClick={() => selectedJadwalId && handleCancelJadwal(selectedJadwalId)}
                        disabled={!selectedJadwalId}
                        className="w-full py-2.5 bg-red-600 hover:bg-red-700 text-white font-bold rounded-lg transition disabled:opacity-50 text-xs"
                      >
                        Cancel / Batalkan Jadwal
                      </button>
                    </div>
                  </div>
                </div>

              </div>
            </div>
          )}

          {/* TAB 6: LAPORAN & RIWAYAT */}
          {activeTab === "laporan" && (
            <div className="space-y-6">
              
              {/* Highlighting Metrics */}
              <div className="grid grid-cols-1 md:grid-cols-3 gap-5">
                <div className="bg-white p-5 rounded-xl border border-emerald-100 shadow-sm space-y-2">
                  <span className="text-[11px] font-bold tracking-wider text-neutral-400 uppercase">TOTAL BERAT SAMPAH TERANGKUT</span>
                  <div className="text-3xl font-extrabold text-[#76C442]">{summaryTotalWeight.toFixed(1)} kg</div>
                  <p className="text-[10px] text-neutral-400">Akumulasi timbangan hasil selesai</p>
                </div>
                <div className="bg-white p-5 rounded-xl border border-emerald-100 shadow-sm space-y-2">
                  <span className="text-[11px] font-bold tracking-wider text-neutral-400 uppercase">TOTAL PENJEMPUTAN SELESAI</span>
                  <div className="text-3xl font-extrabold text-[#76C442]">{summaryFinishedCount} Tugas</div>
                  <p className="text-[10px] text-neutral-400">Logistik sukses terselesaikan</p>
                </div>
                <div className="bg-white p-5 rounded-xl border border-emerald-100 shadow-sm space-y-2">
                  <span className="text-[11px] font-bold tracking-wider text-neutral-400 uppercase">KONTRIBUSI ARMADA TERBANYAK</span>
                  <div className="text-3xl font-extrabold text-[#76C442]">{getDominantVehiclePlat()}</div>
                  <p className="text-[10px] text-neutral-400">Armada paling produktif</p>
                </div>
              </div>

              {/* Filtering Toolbar */}
              <div className="bg-white p-5 rounded-xl border border-emerald-100 shadow-sm flex flex-col md:flex-row gap-3 justify-between items-start md:items-center">
                <div className="flex flex-wrap items-center gap-3">
                  <span className="text-xs font-bold text-[#1B5E20]">Filter Riwayat:</span>
                  
                  {/* Time */}
                  <select 
                    id="rep_filter_time"
                    value={repTime}
                    onChange={e => setRepTime(e.target.value)}
                    className="text-xs bg-white text-neutral-700 py-1.5 px-3 border border-[#C8E6C9] rounded-md"
                  >
                    <option value="Semua Waktu">Semua Waktu</option>
                    <option value="Hari Ini">Hari Ini</option>
                    <option value="Minggu Ini">Minggu Ini</option>
                    <option value="Bulan Ini">Bulan Ini</option>
                  </select>

                  {/* Zone */}
                  <select 
                    id="rep_filter_zone"
                    value={repZone}
                    onChange={e => setRepZone(e.target.value)}
                    className="text-xs bg-white text-neutral-700 py-1.5 px-3 border border-[#C8E6C9] rounded-md"
                  >
                    <option value="Semua Wilayah">Semua Wilayah</option>
                    {Object.keys(ZONE_URGENCIES).map(z => (
                      <option key={z} value={z}>{z}</option>
                    ))}
                  </select>

                  {/* Vehicle */}
                  <select 
                    id="rep_filter_vehicle"
                    value={repVehicle}
                    onChange={e => setRepVehicle(e.target.value)}
                    className="text-xs bg-white text-neutral-700 py-1.5 px-3 border border-[#C8E6C9] rounded-md"
                  >
                    <option value="Semua Kendaraan">Semua Kendaraan</option>
                    {kendaraanList.map(k => (
                      <option key={k.id} value={k.plat_nomor}>{k.plat_nomor}</option>
                    ))}
                  </select>
                </div>

                <button 
                  id="rep_filter_clear_btn"
                  onClick={() => {
                    setRepTime("Semua Waktu");
                    setRepZone("Semua Wilayah");
                    setRepVehicle("Semua Kendaraan");
                  }}
                  className="px-4 py-1.5 bg-neutral-100 hover:bg-neutral-200 text-neutral-700 rounded text-xs transition"
                >
                  🔄 Reset Filters
                </button>
              </div>

              {/* History Table */}
              <div className="bg-white p-5 rounded-xl border border-emerald-100 shadow-sm">
                <div className="overflow-x-auto rounded-lg border border-emerald-100">
                  <table className="w-full text-left border-collapse">
                    <thead>
                      <tr className="bg-[#2E7D32] text-white text-xs font-semibold uppercase">
                        <th className="p-3 w-12 text-center">ID</th>
                        <th className="p-3">Nama Nasabah</th>
                        <th className="p-3">Kecamatan</th>
                        <th className="p-3">Armada</th>
                        <th className="p-3">Timbangan Aktual</th>
                        <th className="p-3">Waktu Dispatch</th>
                        <th className="p-3 text-right">Waktu Selesai</th>
                      </tr>
                    </thead>
                    <tbody className="text-xs divide-y divide-emerald-50">
                      {historyItems.map(j => {
                        const n = nasabahList.find(ns => ns.id === j.nasabah_id);
                        const k = kendaraanList.find(kd => kd.id === j.kendaraan_id);

                        return (
                          <tr key={j.id} className="hover:bg-amber-50/20 even:bg-[#F9FBE7]/40">
                            <td className="p-3 text-center font-mono font-semibold text-[#1B5E20]">{j.id}</td>
                            <td className="p-3 font-bold text-neutral-800">{n ? n.nama : `Nasabah #${j.nasabah_id}`}</td>
                            <td className="p-3 font-semibold text-neutral-600">{n ? n.kecamatan : "-"}</td>
                            <td className="p-3 font-mono font-bold tracking-wide text-neutral-700">{k ? k.plat_nomor : "-"}</td>
                            <td className="p-3 font-bold text-emerald-800 font-mono">{j.berat_aktual_kg} kg</td>
                            <td className="p-3 font-mono text-neutral-400">
                              {j.waktu_dispatch ? new Date(j.waktu_dispatch).toLocaleString("id-ID", { hour: "2-digit", minute: "2-digit", second: "2-digit" }) : "-"}
                            </td>
                            <td className="p-3 text-right font-mono text-neutral-500 font-medium">
                              {j.waktu_selesai ? new Date(j.waktu_selesai).toLocaleString("id-ID", { month: "short", day: "numeric", hour: "2-digit", minute: "2-digit" }) : "-"}
                            </td>
                          </tr>
                        );
                      })}
                      {historyItems.length === 0 && (
                        <tr>
                          <td colSpan={7} className="p-12 text-center text-neutral-400 font-medium font-mono text-xs">
                            Tidak ditemukan riwayat selesai sesuai filter. Seesaikan jadwal pengangkutan terlebih dahulu!
                          </td>
                        </tr>
                      )}
                    </tbody>
                  </table>
                </div>
              </div>

            </div>
          )}

          {/* TAB 7: JAVA SOURCE CODE EXPLORER */}
          {activeTab === "code_views" && (
            <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 h-full items-stretch">
              
              {/* File Selector side rail */}
              <div className="lg:col-span-3 bg-white p-4 rounded-xl border border-emerald-100 shadow-sm flex flex-col space-y-2">
                <h4 className="text-xs font-bold uppercase text-[#1B5E20] px-2 mb-2 tracking-wide flex items-center space-x-1.5">
                  <Database size={13} />
                  <span>Project Workspace Files</span>
                </h4>
                {Object.keys(SOURCE_TEMPLATES).map(fname => (
                  <button 
                    key={fname}
                    onClick={() => setSelectedCodeFile(fname)}
                    className={`w-full text-left p-2.5 rounded text-xs font-mono flex items-center justify-between ${selectedCodeFile === fname ? "bg-emerald-100 text-emerald-950 font-bold" : "text-neutral-600 hover:bg-neutral-50"}`}
                  >
                    <span>{fname}</span>
                    <ChevronRight size={12} />
                  </button>
                ))}
                
                <div className="mt-auto p-3 bg-emerald-50 rounded-lg border border-emerald-100 text-[11px] text-emerald-900 space-y-2 leading-relaxed">
                  <div className="font-bold flex items-center space-x-1">
                    <Info size={12} />
                    <span>How to run JavaFX:</span>
                  </div>
                  <ol className="list-decimal list-inside space-y-1 opacity-85">
                    <li>Open project in IntelliJ IDEA</li>
                    <li>Ensure MySQL is running &amp; created <code className="bg-emerald-100 font-mono font-bold px-0.5">ecopickup_db</code></li>
                    <li>Click Run on maven-javafx plugin or <code className="bg-emerald-100 font-mono font-bold px-0.5">MainApp.java</code></li>
                  </ol>
                  <p className="text-[10px] text-[#1B5E20] font-semibold">
                    The code files in this panel exist in your workspace directory and are ready for export or review!
                  </p>
                </div>
              </div>

              {/* Code print box */}
              <div className="lg:col-span-9 bg-neutral-900 text-neutral-100 rounded-xl p-5 shadow-lg flex flex-col justify-between overflow-hidden relative">
                <div className="absolute top-2 right-4 text-[10px] font-semibold text-neutral-400 font-mono">
                  {selectedCodeFile}
                </div>
                <div className="flex-1 overflow-auto pr-2">
                  <pre className="font-mono text-[11px] leading-relaxed text-emerald-300">
                    <code>{SOURCE_TEMPLATES[selectedCodeFile]}</code>
                  </pre>
                </div>
                
                <div className="border-t border-neutral-800/80 pt-3 mt-4 flex items-center justify-between text-neutral-400 text-xs">
                  <span>File is compiled &amp; formatted for Java 25 &amp; JavaFX SDK 23</span>
                  <button 
                    onClick={() => {
                      navigator.clipboard.writeText(SOURCE_TEMPLATES[selectedCodeFile]);
                      alert("✓ Code copied to your clipboard!");
                    }}
                    className="px-3 py-1 bg-emerald-700 text-white font-bold rounded text-[10.5px] hover:bg-[#76C442] transition"
                  >
                    Copy Code
                  </button>
                </div>
              </div>

            </div>
          )}
        </div>
      </main>
    </div>
  );

  function btnSaveClickEffect() {
    // Styling side effect triggers
  }
}
