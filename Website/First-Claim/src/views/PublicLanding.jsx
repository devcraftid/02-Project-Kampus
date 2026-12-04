import React, { useState } from 'react';
import { useApp } from '../context/AppContext';
import { BarcodeScannerModal } from '../components/BarcodeScannerModal';
import {
  Package,
  Search,
  ShieldCheck,
  FileCheck2,
  Clock,
  AlertCircle,
  CheckCircle2,
  ArrowRight,
  Building2,
  FileText,
  Truck,
  Shield,
  Database,
  ChevronRight,
  Plus,
  MapPin,
  Lock,
  Barcode
} from 'lucide-react';

export const PublicLanding = () => {
  const { 
    setActiveTab, 
    setTrackQuery, 
    claims, 
    isAdminLoggedIn,
    setIsLoginModalOpen,
    handleRoleChange 
  } = useApp();
  const [inputResi, setInputResi] = useState('');
  const [isBarcodeModalOpen, setIsBarcodeModalOpen] = useState(false);

  const handleTrackSubmit = (e) => {
    e.preventDefault();
    if (inputResi.trim()) {
      setTrackQuery(inputResi.trim());
      setActiveTab('track');
    }
  };

  const handleQuickTrack = (resi) => {
    setTrackQuery(resi);
    setActiveTab('track');
  };

  const recentClaims = claims.slice(0, 3);

  return (
    <div className="space-y-10 sm:space-y-16 pb-12 sm:pb-16">
      {/* Hero Section with First Logistics Signature Orange & Slate Theme */}
      <section className="relative bg-gradient-to-br from-slate-950 via-slate-900 to-slate-950 text-white pt-8 pb-16 sm:pt-12 sm:pb-20 px-3 sm:px-6 overflow-hidden border-b border-orange-500/20">
        <div className="absolute inset-0 bg-[radial-gradient(circle_at_30%_30%,rgba(242,101,34,0.12),transparent)] pointer-events-none" />

        <div className="max-w-5xl mx-auto text-center space-y-4 sm:space-y-6 relative z-10">
          {/* Logo & Warehouse Location Pill */}
          <div className="inline-flex items-center space-x-1.5 sm:space-x-2 bg-slate-900/90 border border-slate-700/80 px-3 py-1 sm:px-4 sm:py-1.5 rounded-full text-[11px] sm:text-xs font-medium shadow-md max-w-full">
            <img src="/logo.png" alt="Logo" className="w-4 h-4 sm:w-5 sm:h-5 object-contain rounded flex-shrink-0" />
            <span className="text-orange-400 font-bold truncate">First Logistics Indonesia</span>
            <span className="text-slate-500 hidden xs:inline">•</span>
            <span className="text-slate-300 items-center space-x-1 text-[10px] sm:text-[11px] hidden xs:flex truncate">
              <MapPin className="w-3 h-3 text-orange-400 flex-shrink-0" />
              <span className="truncate">Gudang Pondok Aren Tangsel</span>
            </span>
          </div>

          <h1 className="text-2xl xs:text-3xl sm:text-5xl font-black tracking-tight leading-tight">
            Pengelolaan Data Klaim & Kerusakan Paket <br className="hidden sm:inline" />
            <span className="text-transparent bg-clip-text bg-gradient-to-r from-orange-400 via-amber-300 to-orange-500">
              PT First Logistik Indonesia
            </span>
          </h1>

          <p className="text-slate-300 text-xs sm:text-base max-w-2xl mx-auto leading-relaxed px-1">
            Portal pelaporan barang rusak bagi kurir dan staf operasional, serta verifikasi ganti rugi oleh tim admin First Logistics secara akurat dan transparan.
          </p>

          {/* Quick Resi Tracking Box */}
          <div className="max-w-2xl mx-auto mt-6 sm:mt-8 bg-white/10 backdrop-blur-md p-2 sm:p-3 rounded-2xl border border-white/20 shadow-2xl">
            <form onSubmit={handleTrackSubmit} className="flex flex-col sm:flex-row gap-2">
              <div className="relative flex-1 flex gap-1.5 sm:gap-2">
                <div className="relative flex-1 min-w-0">
                  <Search className="w-4 h-4 sm:w-5 sm:h-5 text-slate-400 absolute left-3 sm:left-3.5 top-1/2 -translate-y-1/2" />
                  <input
                    type="text"
                    value={inputResi}
                    onChange={(e) => setInputResi(e.target.value)}
                    placeholder="Ketik resi manual..."
                    className="w-full pl-9 sm:pl-11 pr-3 sm:pr-4 py-2.5 sm:py-3 bg-white text-slate-900 rounded-xl focus:outline-none focus:ring-2 focus:ring-orange-500 text-xs sm:text-sm font-medium placeholder:text-slate-400 font-mono"
                  />
                </div>
                <button
                  type="button"
                  onClick={() => setIsBarcodeModalOpen(true)}
                  className="bg-slate-800/95 hover:bg-slate-800 text-orange-400 hover:text-white px-3 sm:px-3.5 py-2.5 sm:py-3 rounded-xl border border-white/20 flex items-center justify-center transition flex-shrink-0 shadow-sm text-xs font-bold"
                  title="Scan barcode dari kamera atau foto"
                >
                  <Barcode className="w-4 h-4 text-orange-400 sm:mr-1" />
                  <span className="hidden sm:inline">Scan</span>
                </button>
              </div>

              <button
                type="submit"
                className="bg-orange-600 hover:bg-orange-500 text-white font-bold px-5 py-2.5 sm:py-3 rounded-xl text-xs sm:text-sm transition shadow-lg shadow-orange-600/30 flex items-center justify-center space-x-2 flex-shrink-0"
              >
                <span>Lacak Resi</span>
                <ArrowRight className="w-4 h-4" />
              </button>
            </form>

            {/* Dynamic Real Claims from Database */}
            <div className="mt-2.5 pt-2.5 sm:mt-3 sm:pt-3 border-t border-white/10 flex flex-wrap items-center justify-center gap-1.5 text-xs text-slate-300">
              {recentClaims.length > 0 ? (
                <>
                  <span className="text-slate-400 font-medium text-[11px] sm:text-xs">Laporan Terkini:</span>
                  {recentClaims.map((rc) => (
                    <button
                      key={rc.id}
                      onClick={() => handleQuickTrack(rc.resiNumber)}
                      className="bg-slate-800/80 hover:bg-slate-700 text-orange-300 px-2 py-0.5 sm:px-2.5 sm:py-1 rounded-md border border-slate-700 transition font-mono text-[11px] sm:text-xs"
                    >
                      {rc.resiNumber}
                    </button>
                  ))}
                </>
              ) : (
                <div className="text-slate-400 text-[11px] flex items-center space-x-1.5">
                  <Database className="w-3.5 h-3.5 text-orange-400" />
                  <span>Belum ada data resi di database Supabase.</span>
                </div>
              )}
            </div>
          </div>

          <div className="flex flex-col sm:flex-row items-stretch sm:items-center justify-center gap-2.5 sm:gap-4 pt-2 sm:pt-4">
            <button
              onClick={() => {
                handleRoleChange('PUBLIC');
                setActiveTab('report-damage');
              }}
              className="w-full sm:w-auto bg-orange-600 hover:bg-orange-500 text-white font-bold px-5 py-3 rounded-xl shadow-lg shadow-orange-600/30 transition flex items-center justify-center space-x-2 text-xs sm:text-sm"
            >
              <Truck className="w-4 h-4 sm:w-5 sm:h-5 text-orange-200" />
              <span>Kurir: Lapor Barang Rusak</span>
            </button>
            <button
              onClick={() => {
                handleRoleChange('ADMIN');
              }}
              className="w-full sm:w-auto bg-slate-800/90 hover:bg-slate-800 text-slate-200 border border-slate-700 font-semibold px-5 py-3 rounded-xl transition flex items-center justify-center space-x-2 text-xs sm:text-sm"
            >
              <Shield className="w-4 h-4 text-orange-400" />
              <span>Admin: Kelola Klaim</span>
            </button>
          </div>
        </div>
      </section>

      {/* Highlights / Key Metrics */}
      <section className="max-w-7xl mx-auto px-3 sm:px-6 -mt-8 sm:-mt-12 relative z-20">
        <div className="grid grid-cols-2 lg:grid-cols-4 gap-2.5 sm:gap-4">
          <div className="bg-white p-3.5 sm:p-5 rounded-2xl shadow-xl border border-slate-100 flex items-center space-x-2.5 sm:space-x-4">
            <div className="p-2 sm:p-3 bg-orange-50 text-orange-600 rounded-xl flex-shrink-0">
              <Truck className="w-5 h-5 sm:w-6 sm:h-6" />
            </div>
            <div className="min-w-0">
              <p className="text-[10px] sm:text-xs text-slate-500 font-medium truncate">Akses Kurir</p>
              <p className="text-sm sm:text-xl font-extrabold text-slate-900 truncate">Lapor Cepat</p>
            </div>
          </div>

          <div className="bg-white p-3.5 sm:p-5 rounded-2xl shadow-xl border border-slate-100 flex items-center space-x-2.5 sm:space-x-4">
            <div className="p-2 sm:p-3 bg-slate-100 text-slate-800 rounded-xl flex-shrink-0">
              <ShieldCheck className="w-5 h-5 sm:w-6 sm:h-6 text-orange-600" />
            </div>
            <div className="min-w-0">
              <p className="text-[10px] sm:text-xs text-slate-500 font-medium truncate">Verifikasi Admin</p>
              <p className="text-sm sm:text-xl font-extrabold text-slate-900 truncate">Gudang Tangsel</p>
            </div>
          </div>

          <div className="bg-white p-3.5 sm:p-5 rounded-2xl shadow-xl border border-slate-100 flex items-center space-x-2.5 sm:space-x-4">
            <div className="p-2 sm:p-3 bg-orange-50 text-orange-600 rounded-xl flex-shrink-0">
              <Package className="w-5 h-5 sm:w-6 sm:h-6" />
            </div>
            <div className="min-w-0">
              <p className="text-[10px] sm:text-xs text-slate-500 font-medium truncate">Total Laporan</p>
              <p className="text-sm sm:text-xl font-extrabold text-slate-900 truncate">{claims.length} Kasus</p>
            </div>
          </div>

          <div className="bg-white p-3.5 sm:p-5 rounded-2xl shadow-xl border border-slate-100 flex items-center space-x-2.5 sm:space-x-4">
            <div className="p-2 sm:p-3 bg-slate-100 text-slate-800 rounded-xl flex-shrink-0">
              <FileText className="w-5 h-5 sm:w-6 sm:h-6 text-orange-600" />
            </div>
            <div className="min-w-0">
              <p className="text-[10px] sm:text-xs text-slate-500 font-medium truncate">Penerbitan</p>
              <p className="text-sm sm:text-xl font-extrabold text-slate-900 truncate">BAKB Otomatis</p>
            </div>
          </div>
        </div>
      </section>

      {/* 3-Step Simple Logistics Workflow */}
      <section className="max-w-7xl mx-auto px-4 sm:px-6">
        <div className="text-center space-y-3 mb-12">
          <span className="text-orange-600 font-bold text-xs uppercase tracking-wider">
            Alur Penanganan Kerusakan Paket
          </span>
          <h2 className="text-2xl sm:text-3xl font-extrabold text-slate-900">
            3 Langkah Mudah Penyelesaian Kerusakan Paket
          </h2>
          <p className="text-slate-600 text-xs sm:text-sm max-w-xl mx-auto">
            Sistem menghubungkan kurir lapangan langsung dengan tim admin logistik secara akurat dan terdokumentasi.
          </p>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
          {/* Step 1 */}
          <div className="bg-white p-6 rounded-2xl border border-slate-200 shadow-sm hover:shadow-md transition">
            <div className="w-10 h-10 rounded-xl bg-orange-100 text-orange-700 font-extrabold flex items-center justify-center mb-4">
              1
            </div>
            <h3 className="text-base font-bold text-slate-900 mb-2">Penemuan & Laporan oleh Kurir</h3>
            <p className="text-xs text-slate-600 leading-relaxed">
              Kurir atau karyawan yang menemukan paket rusak di hub/armada menginput nomor resi, titik lokasi penemuan, dan mengunggah foto bukti fisik kemasan.
            </p>
          </div>

          {/* Step 2 */}
          <div className="bg-white p-6 rounded-2xl border border-slate-200 shadow-sm hover:shadow-md transition">
            <div className="w-10 h-10 rounded-xl bg-slate-800 text-white font-extrabold flex items-center justify-center mb-4">
              2
            </div>
            <h3 className="text-base font-bold text-slate-900 mb-2">Verifikasi & Investigasi Admin</h3>
            <p className="text-xs text-slate-600 leading-relaxed">
              Admin Logistik di Gudang Pondok Aren mengecek keabsahan foto, meninjau riwayat serah terima, dan menentukan status kelayakan klaim ganti rugi.
            </p>
          </div>

          {/* Step 3 */}
          <div className="bg-white p-6 rounded-2xl border border-slate-200 shadow-sm hover:shadow-md transition">
            <div className="w-10 h-10 rounded-xl bg-orange-500 text-white font-extrabold flex items-center justify-center mb-4">
              3
            </div>
            <h3 className="text-base font-bold text-slate-900 mb-2">Persetujuan & Berita Acara (BAKB)</h3>
            <p className="text-xs text-slate-600 leading-relaxed">
              Admin memutuskan besaran kompensasi, menerbitkan Berita Acara Kerusakan Barang (BAKB) resmi, dan memproses tindak lanjut ganti rugi.
            </p>
          </div>
        </div>
      </section>

      {/* Access Cards */}
      <section className="max-w-7xl mx-auto px-4 sm:px-6">
        <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
          <div className="bg-orange-50/70 border border-orange-200 rounded-3xl p-6 sm:p-7 space-y-3 shadow-sm">
            <div className="flex items-center space-x-2 text-orange-950 font-bold">
              <Truck className="w-5 h-5 text-orange-600" />
              <span className="text-sm sm:text-base">Laporan Kerusakan oleh Kurir / Karyawan</span>
            </div>
            <p className="text-xs text-slate-700 leading-relaxed">
              Dikhususkan untuk kurir pengantaran, supir truk armada transit, atau petugas sortir hub yang menemukan paket dalam kondisi rusak atau cacat fisik saat bertugas di lapangan.
            </p>
            <button
              onClick={() => {
                setActiveTab('report-damage');
              }}
              className="bg-orange-600 hover:bg-orange-500 text-white font-bold text-xs px-5 py-2.5 rounded-xl transition shadow shadow-orange-600/20 flex items-center space-x-1.5"
            >
              <Truck className="w-4 h-4" />
              <span>Buka Formulir Laporan Kurir</span>
            </button>
          </div>

          <div className="bg-slate-900 text-white border border-slate-800 rounded-3xl p-6 sm:p-7 space-y-3 shadow-md">
            <div className="flex items-center space-x-2 text-white font-bold">
              <Shield className="w-5 h-5 text-orange-400" />
              <span className="text-sm sm:text-base">Pemeriksaan & Persetujuan Admin Logistik</span>
            </div>
            <p className="text-xs text-slate-300 leading-relaxed">
              Dikhususkan untuk tim admin klaim di Gudang Pondok Aren Tangsel untuk memvalidasi laporan masuk, memperbarui status penanganan, mengesahkan nominal ganti rugi, dan mencetak dokumen BAKB.
            </p>
            <button
              onClick={() => {
                if (isAdminLoggedIn) {
                  setActiveTab('dashboard');
                } else {
                  setIsLoginModalOpen(true);
                }
              }}
              className="bg-white hover:bg-slate-100 text-slate-900 font-bold text-xs px-5 py-2.5 rounded-xl transition shadow flex items-center space-x-1.5"
            >
              {isAdminLoggedIn ? (
                <>
                  <Shield className="w-4 h-4 text-orange-600" />
                  <span>Buka Dashboard Admin Logistik</span>
                </>
              ) : (
                <>
                  <Lock className="w-4 h-4 text-orange-600" />
                  <span>Login ke Panel Admin Logistik</span>
                </>
              )}
            </button>
          </div>
        </div>
      </section>

      {/* Barcode Scanner Modal for Quick Resi Tracking */}
      <BarcodeScannerModal
        isOpen={isBarcodeModalOpen}
        onClose={() => setIsBarcodeModalOpen(false)}
        onScanSuccess={(scannedResi) => {
          setInputResi(scannedResi);
          setTrackQuery(scannedResi);
          setActiveTab('track');
        }}
      />
    </div>
  );
};
