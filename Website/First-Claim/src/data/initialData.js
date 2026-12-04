// Konfigurasi Role & Status untuk Sistem Informasi Pengelolaan Klaim PT First Logistik
export const ROLES = {
  PUBLIC: { 
    id: 'PUBLIC', 
    label: 'Publik (Kurir / Karyawan)', 
    badge: 'bg-emerald-100 text-emerald-800',
    description: 'Kurir atau staf lapangan yang menemukan dan melaporkan paket rusak'
  },
  ADMIN: { 
    id: 'ADMIN', 
    label: 'Admin Logistik', 
    badge: 'bg-blue-100 text-blue-800',
    description: 'Petugas klaim yang memverifikasi, menginvestigasi, dan memutuskan status ganti rugi'
  },
};

export const CLAIM_STATUSES = {
  MENUNGGU_VERIFIKASI: { 
    key: 'MENUNGGU_VERIFIKASI', 
    label: 'Menunggu Verifikasi', 
    color: 'bg-amber-50 text-amber-700 border-amber-300', 
    step: 1 
  },
  SEDANG_DIPROSES: { 
    key: 'SEDANG_DIPROSES', 
    label: 'Sedang Diproses / Investigasi', 
    color: 'bg-blue-50 text-blue-700 border-blue-300', 
    step: 2 
  },
  DISETUJUI: { 
    key: 'DISETUJUI', 
    label: 'Klaim Disetujui', 
    color: 'bg-teal-50 text-teal-700 border-teal-300', 
    step: 3 
  },
  SELESAI: { 
    key: 'SELESAI', 
    label: 'Selesai (Ganti Rugi Cair)', 
    color: 'bg-emerald-50 text-emerald-700 border-emerald-300', 
    step: 4 
  },
  DITOLAK: { 
    key: 'DITOLAK', 
    label: 'Klaim Ditolak', 
    color: 'bg-rose-50 text-rose-700 border-rose-300', 
    step: -1 
  },
};
