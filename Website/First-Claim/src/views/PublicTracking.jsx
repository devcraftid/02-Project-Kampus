import React, { useState, useEffect } from 'react';
import { useApp } from '../context/AppContext';
import { CLAIM_STATUSES } from '../data/initialData';
import { BarcodeScannerModal } from '../components/BarcodeScannerModal';
import { ImageZoomModal } from '../components/ImageZoomModal';
import {
  Search,
  Package,
  Clock,
  CheckCircle2,
  XCircle,
  AlertCircle,
  Printer,
  ExternalLink,
  ShieldCheck,
  Truck,
  MapPin,
  Calendar,
  Barcode,
  ZoomIn
} from 'lucide-react';

export const PublicTracking = () => {
  const { trackQuery, setTrackQuery, claims, setSelectedClaimId, setPrintDocument, setActiveTab } = useApp();
  const [searchTerm, setSearchTerm] = useState(trackQuery || '');
  const [searchedClaim, setSearchedClaim] = useState(null);
  const [hasSearched, setHasSearched] = useState(false);
  const [isBarcodeModalOpen, setIsBarcodeModalOpen] = useState(false);
  const [isZoomOpen, setIsZoomOpen] = useState(false);
  const [zoomIndex, setZoomIndex] = useState(0);

  useEffect(() => {
    if (trackQuery) {
      setSearchTerm(trackQuery);
      performSearch(trackQuery);
    }
  }, [trackQuery, claims]);

  const performSearch = (query) => {
    const q = (query || '').trim().toUpperCase();
    if (!q) {
      setSearchedClaim(null);
      setHasSearched(false);
      return;
    }

    const found = claims.find(c =>
      (c.resiNumber || '').toUpperCase() === q ||
      (c.ticketCode || '').toUpperCase() === q ||
      (c.id || '').toUpperCase() === q
    );

    setSearchedClaim(found || null);
    setHasSearched(true);
  };

  const handleSearchSubmit = (e) => {
    e.preventDefault();
    performSearch(searchTerm);
  };

  const handleQuickClick = (resi) => {
    setSearchTerm(resi);
    setTrackQuery(resi);
    performSearch(resi);
  };

  // Operational Stepper stages
  const steps = [
    { key: 'MENUNGGU_VERIFIKASI', label: '1. Laporan Masuk', desc: 'Dilaporkan Kurir' },
    { key: 'SEDANG_DIPROSES', label: '2. Diproses Admin', desc: 'Pengecekan Fisik' },
    { key: 'DISETUJUI', label: '3. Disetujui', desc: 'Keputusan Ganti Rugi' },
    { key: 'SELESAI', label: '4. Selesai', desc: 'Pencairan / Retur' },
  ];

  const getStepStatus = (stepKey, currentStatus) => {
    if (currentStatus === 'DITOLAK') {
      return 'rejected';
    }
    const order = ['MENUNGGU_VERIFIKASI', 'SEDANG_DIPROSES', 'DISETUJUI', 'SELESAI'];
    const currentIndex = order.indexOf(currentStatus);
    const stepIndex = order.indexOf(stepKey);

    if (stepIndex < currentIndex) return 'completed';
    if (stepIndex === currentIndex) return 'active';
    return 'upcoming';
  };

  const sampleRealClaims = claims.slice(0, 4);

  return (
    <div className="max-w-5xl mx-auto px-3 sm:px-6 py-6 sm:py-10 space-y-6 sm:space-y-8">
      {/* Title & Search Header */}
      <div className="text-center space-y-2 sm:space-y-3">
        <span className="text-orange-700 bg-orange-100 border border-orange-200 px-3 py-1 rounded-full text-xs font-bold uppercase tracking-wider inline-block">
          Pelacakan Laporan Kerusakan
        </span>
        <h1 className="text-2xl sm:text-3xl font-extrabold text-slate-900 tracking-tight">
          Cek Status Laporan Kerusakan Paket
        </h1>
        <p className="text-slate-600 text-xs sm:text-sm max-w-lg mx-auto">
          Pantau progres laporan barang rusak yang dilaporkan kurir hingga verifikasi keputusan oleh Admin Logistik Gudang Pondok Aren.
        </p>

        {/* Search Input Box */}
        <div className="max-w-xl mx-auto pt-2 sm:pt-3">
          <form onSubmit={handleSearchSubmit} className="flex flex-col sm:flex-row gap-2">
            <div className="relative flex-1 flex gap-1.5 sm:gap-2">
              <div className="relative flex-1 min-w-0">
                <Search className="w-4 h-4 sm:w-5 sm:h-5 text-slate-400 absolute left-3 sm:left-3.5 top-1/2 -translate-y-1/2" />
                <input
                  type="text"
                  value={searchTerm}
                  onChange={(e) => setSearchTerm(e.target.value)}
                  placeholder="Ketik resi manual..."
                  className="w-full pl-9 sm:pl-11 pr-3 sm:pr-4 py-2.5 sm:py-3 bg-white border border-slate-300 rounded-xl focus:outline-none focus:ring-2 focus:ring-orange-500 shadow-sm text-xs sm:text-sm font-medium font-mono"
                />
              </div>

              <button
                type="button"
                onClick={() => setIsBarcodeModalOpen(true)}
                className="bg-slate-900 hover:bg-slate-800 text-orange-400 hover:text-white px-3 sm:px-3.5 py-2.5 sm:py-3 rounded-xl border border-slate-700 flex items-center justify-center transition flex-shrink-0 shadow-sm text-xs font-bold"
                title="Scan barcode dari kamera atau foto"
              >
                <Barcode className="w-4 h-4 text-orange-400 sm:mr-1" />
                <span className="hidden sm:inline">Scan Resi</span>
              </button>
            </div>

            <button
              type="submit"
              className="bg-orange-600 hover:bg-orange-500 text-white font-bold px-5 py-2.5 sm:py-3 rounded-xl transition shadow-lg shadow-orange-600/30 flex items-center justify-center space-x-2 text-xs sm:text-sm flex-shrink-0"
            >
              <span>Lacak Status</span>
            </button>
          </form>

          {/* Quick Resi Clickers based on actual Supabase data */}
          <div className="mt-3 flex flex-wrap items-center justify-center gap-1.5 text-xs text-slate-500">
            {sampleRealClaims.length > 0 ? (
              <>
                <span className="text-[11px] text-slate-400">Resi Tersedia:</span>
                {sampleRealClaims.map((c) => (
                  <button
                    key={c.id}
                    onClick={() => handleQuickClick(c.resiNumber)}
                    className="text-orange-600 hover:text-orange-700 font-mono font-bold bg-orange-50 px-2 py-0.5 rounded-lg border border-orange-200 transition text-[11px]"
                  >
                    {c.resiNumber}
                  </button>
                ))}
              </>
            ) : (
              <span className="text-slate-400 text-xs">
                Belum ada data resi. Kurir dapat membuat laporan baru terlebih dahulu.
              </span>
            )}
          </div>
        </div>
      </div>

      {/* Search Result - Not Found */}
      {hasSearched && !searchedClaim && (
        <div className="bg-white border border-rose-200 rounded-3xl p-6 sm:p-8 text-center space-y-3 shadow-sm animate-scale-up">
          <div className="w-12 h-12 bg-rose-50 text-rose-500 rounded-2xl flex items-center justify-center mx-auto border border-rose-100">
            <AlertCircle className="w-6 h-6" />
          </div>
          <h3 className="font-bold text-slate-800 text-base sm:text-lg">Data Laporan Tidak Ditemukan</h3>
          <p className="text-slate-500 text-xs max-w-md mx-auto">
            Nomor resi atau kode tiket <strong>"{searchTerm}"</strong> tidak terdaftar dalam database. Pastikan nomor yang dimasukkan sudah sesuai dengan label resi fisik paket.
          </p>
          <div className="pt-2">
            <button
              onClick={() => setActiveTab('report-damage')}
              className="bg-orange-600 hover:bg-orange-500 text-white font-semibold text-xs px-5 py-2.5 rounded-xl shadow transition"
            >
              + Buat Laporan Kerusakan untuk Resi Ini
            </button>
          </div>
        </div>
      )}

      {/* Search Result - Found */}
      {searchedClaim && (
        <div className="space-y-6 animate-scale-up">
          {/* Main Status Header Card */}
          <div className="bg-white rounded-3xl border border-slate-200 shadow-xl overflow-hidden">
            <div className="bg-gradient-to-r from-slate-950 via-slate-900 to-slate-950 text-white p-5 sm:p-8 border-b border-orange-500/20">
              <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
                <div>
                  <div className="flex items-center space-x-2">
                    <span className="text-xs text-orange-400 font-bold uppercase tracking-wider">
                      Tiket: {searchedClaim.ticketCode}
                    </span>
                    <span className="text-slate-600">•</span>
                    <span className="text-[11px] text-slate-400 font-mono">
                      ID: {searchedClaim.id}
                    </span>
                  </div>
                  <h2 className="text-2xl sm:text-3xl font-black mt-1 tracking-tight text-white font-mono">
                    {searchedClaim.resiNumber}
                  </h2>
                  <p className="text-xs text-slate-300 mt-1">
                    Dilaporkan oleh: <strong>{searchedClaim.reporter?.name || 'Kurir'}</strong> ({searchedClaim.reporter?.role || 'Kurir Lapangan'})
                  </p>
                  <p className="text-[11px] text-slate-400 mt-0.5 flex items-center space-x-1">
                    <MapPin className="w-3 h-3 text-orange-400 flex-shrink-0" />
                    <span>Lokasi: {searchedClaim.discoveryLocation}</span>
                  </p>
                </div>

                <div className="flex flex-col sm:items-end space-y-2">
                  <span className={`inline-flex items-center px-4 py-1.5 rounded-full text-xs font-black border ${CLAIM_STATUSES[searchedClaim.status]?.color || 'bg-slate-100 text-slate-700'}`}>
                    {CLAIM_STATUSES[searchedClaim.status]?.label || searchedClaim.status}
                  </span>

                  {searchedClaim.packageInfo?.insured && (
                    <span className="inline-flex items-center space-x-1 text-[11px] text-emerald-300 bg-emerald-950/60 border border-emerald-500/40 px-2.5 py-0.5 rounded-md">
                      <ShieldCheck className="w-3.5 h-3.5" />
                      <span>Paket Terlindungi Asuransi</span>
                    </span>
                  )}
                </div>
              </div>
            </div>

            {/* Stepper Progress Bar */}
            <div className="p-4 sm:p-6 bg-slate-50/70 border-b border-slate-200">
              <h3 className="text-xs font-bold text-slate-500 uppercase tracking-wider mb-3">
                Tahapan Penanganan Laporan
              </h3>

              {searchedClaim.status === 'DITOLAK' ? (
                <div className="p-4 bg-rose-50 border border-rose-200 rounded-2xl flex items-center space-x-3 text-rose-800">
                  <XCircle className="w-6 h-6 text-rose-600 flex-shrink-0" />
                  <div>
                    <h4 className="font-bold text-sm">Laporan / Klaim Ditolak</h4>
                    <p className="text-xs text-rose-700 mt-0.5">
                      {searchedClaim.adminReview?.notes || 'Kerusakan diakibatkan packing standar dari pengirim yang tidak memenuhi ketentuan logistik.'}
                    </p>
                  </div>
                </div>
              ) : (
                <div className="grid grid-cols-2 sm:grid-cols-4 gap-2.5 sm:gap-3">
                  {steps.map((st, idx) => {
                    const status = getStepStatus(st.key, searchedClaim.status);
                    const isCompleted = status === 'completed';
                    const isActive = status === 'active';

                    return (
                      <div
                        key={st.key}
                        className={`p-3 rounded-2xl border transition-all ${isActive
                          ? 'bg-orange-600 text-white border-orange-600 shadow-md ring-2 ring-orange-300'
                          : isCompleted
                            ? 'bg-emerald-50 text-emerald-900 border-emerald-200'
                            : 'bg-white text-slate-400 border-slate-200'
                          }`}
                      >
                        <div className="flex items-center space-x-1.5 mb-1">
                          {isCompleted ? (
                            <CheckCircle2 className="w-4 h-4 text-emerald-600" />
                          ) : isActive ? (
                            <Clock className="w-4 h-4 text-white animate-spin" />
                          ) : (
                            <div className="w-4 h-4 rounded-full border border-slate-300 flex items-center justify-center text-[9px] font-bold">
                              {idx + 1}
                            </div>
                          )}
                          <span className={`text-xs font-bold ${isActive ? 'text-white' : isCompleted ? 'text-emerald-800' : 'text-slate-600'}`}>
                            {st.label}
                          </span>
                        </div>
                        <p className={`text-[10px] ${isActive ? 'text-orange-100' : 'text-slate-500'}`}>
                          {st.desc}
                        </p>
                      </div>
                    );
                  })}
                </div>
              )}
            </div>

            {/* Quick Actions & Official BAKB Print button */}
            <div className="p-4 bg-white border-b border-slate-200 flex flex-wrap items-center justify-between gap-3">
              <div className="text-xs text-slate-600">
                Nilai Ganti Rugi Disetujui: <strong className="text-emerald-600 text-sm font-bold">
                  Rp {Number(searchedClaim.adminReview?.approvedAmount || 0).toLocaleString('id-ID')}
                </strong>
              </div>

              <div className="flex items-center space-x-2">
                {(searchedClaim.status === 'SELESAI' || searchedClaim.status === 'DISETUJUI') && (
                  <button
                    onClick={() => setPrintDocument({ type: 'BAKB', data: searchedClaim })}
                    className="bg-slate-900 hover:bg-slate-800 text-white text-xs font-semibold px-3 py-1.5 rounded-xl transition flex items-center space-x-1.5 shadow"
                  >
                    <Printer className="w-3.5 h-3.5 text-orange-400" />
                    <span>Cetak BAKB</span>
                  </button>
                )}

                <button
                  onClick={() => setSelectedClaimId(searchedClaim.id)}
                  className="bg-orange-50 hover:bg-orange-100 text-orange-700 text-xs font-semibold px-3 py-1.5 rounded-xl border border-orange-200 transition flex items-center space-x-1"
                >
                  <ExternalLink className="w-3.5 h-3.5" />
                  <span>Detail Lengkap</span>
                </button>
              </div>
            </div>

            {/* Claim Content Details Grid */}
            <div className="p-4 sm:p-6 grid grid-cols-1 md:grid-cols-2 gap-6">
              {/* Left Column: Shipment & Reporter Details */}
              <div className="space-y-4">
                <h4 className="font-bold text-slate-900 text-sm flex items-center space-x-2 border-b border-slate-100 pb-2">
                  <Package className="w-4 h-4 text-orange-600" />
                  <span>Rincian Pengiriman & Penemuan</span>
                </h4>

                <div className="bg-slate-50 p-4 rounded-2xl space-y-2.5 text-xs text-slate-700 border border-slate-100">
                  <div className="flex justify-between">
                    <span className="text-slate-500">Nama Barang:</span>
                    <span className="font-semibold text-slate-900">{searchedClaim.packageInfo?.itemDescription}</span>
                  </div>
                  <div className="flex justify-between">
                    <span className="text-slate-500">Lokasi Penemuan:</span>
                    <span className="font-bold text-slate-900">{searchedClaim.discoveryLocation}</span>
                  </div>
                  <div className="flex justify-between">
                    <span className="text-slate-500">Pelapor (Kurir):</span>
                    <span className="font-medium">{searchedClaim.reporter?.name} ({searchedClaim.reporter?.role})</span>
                  </div>
                  <div className="flex justify-between">
                    <span className="text-slate-500">Rute Pengiriman:</span>
                    <span className="font-medium">{searchedClaim.senderInfo?.city} → {searchedClaim.receiverInfo?.city}</span>
                  </div>
                </div>

                {/* Damage & Evidence */}
                <h4 className="font-bold text-slate-900 text-sm flex items-center space-x-2 border-b border-slate-100 pb-2 pt-2">
                  <AlertCircle className="w-4 h-4 text-amber-600" />
                  <span>Kondisi Kerusakan & Bukti Foto</span>
                </h4>

                <div className="space-y-2 text-xs">
                  <div>
                    <span className="font-semibold text-slate-700">Jenis Kerusakan: </span>
                    <span className="text-rose-600 font-bold">{searchedClaim.damageDetails?.damageType}</span>
                  </div>
                  <p className="text-slate-600 bg-amber-50/50 p-3 rounded-xl border border-amber-100 italic">
                    "{searchedClaim.damageDetails?.chronology}"
                  </p>

                  <div className="pt-2">
                    <div className="flex items-center justify-between mb-2">
                      <span className="font-semibold text-slate-700 block text-xs">Dokumentasi Foto Fisik:</span>
                      <span className="text-[10px] text-orange-600 font-semibold bg-orange-50 px-2 py-0.5 rounded-full border border-orange-200">
                        🔍 Klik foto untuk Zoom
                      </span>
                    </div>
                    <div className="grid grid-cols-2 gap-2">
                      {(searchedClaim.damageDetails?.photos || []).map((photo, i) => (
                        <div
                          key={i}
                          onClick={() => {
                            setZoomIndex(i);
                            setIsZoomOpen(true);
                          }}
                          className="group relative rounded-xl overflow-hidden border border-slate-200 bg-slate-900 aspect-video shadow-sm cursor-pointer hover:border-orange-500 hover:ring-2 hover:ring-orange-400/50 transition-all"
                          title="Klik untuk Zoom In / Out foto ini"
                        >
                          <img
                            src={photo.url}
                            alt={photo.label}
                            className="w-full h-full object-cover group-hover:scale-105 group-hover:opacity-90 transition duration-200"
                          />
                          <div className="absolute inset-0 bg-slate-950/40 opacity-0 group-hover:opacity-100 flex items-center justify-center transition-opacity duration-200">
                            <div className="px-2 py-1 rounded-full bg-orange-600 text-white text-[10px] font-bold flex items-center space-x-1 shadow-lg">
                              <ZoomIn className="w-3 h-3" />
                              <span>Zoom In-Out</span>
                            </div>
                          </div>
                          <div className="absolute inset-x-0 bottom-0 bg-slate-950/80 backdrop-blur-sm p-1 text-[10px] text-white truncate text-center font-medium">
                            {photo.label}
                          </div>
                        </div>
                      ))}
                    </div>
                  </div>
                </div>
              </div>

              {/* Right Column: Timeline Audit Trail */}
              <div className="space-y-4">
                <h4 className="font-bold text-slate-900 text-sm flex items-center space-x-2 border-b border-slate-100 pb-2">
                  <Clock className="w-4 h-4 text-orange-600" />
                  <span>Riwayat Tindak Lanjut Penanganan</span>
                </h4>

                <div className="relative border-l-2 border-slate-200 pl-4 space-y-4 my-2">
                  {(searchedClaim.timeline || []).map((item, idx) => (
                    <div key={idx} className="relative group">
                      <div className="absolute -left-[23px] top-1 w-3.5 h-3.5 rounded-full bg-orange-600 border-2 border-white shadow-sm" />
                      <div className="text-xs">
                        <div className="flex items-center justify-between">
                          <span className="font-bold text-slate-900">{item.title}</span>
                          <span className="text-[10px] text-slate-400">{item.time}</span>
                        </div>
                        <p className="text-slate-600 text-[11px] mt-0.5">{item.note}</p>
                        <span className="text-[10px] text-orange-600 font-medium block mt-0.5">
                          Oleh: {item.by}
                        </span>
                      </div>
                    </div>
                  ))}
                </div>

                {/* Admin Decision Note if Available */}
                {searchedClaim.adminReview && (
                  <div className="bg-orange-50/80 border border-orange-200 rounded-2xl p-4 space-y-2 text-xs text-orange-950 mt-4">
                    <div className="flex items-center space-x-2 font-bold text-orange-800">
                      <ShieldCheck className="w-4 h-4 text-orange-600" />
                      <span>Catatan Keputusan Admin Logistik</span>
                    </div>
                    <p className="text-slate-700">
                      Ditinjau oleh: <strong>{searchedClaim.adminReview.reviewedBy}</strong>
                    </p>
                    <p className="bg-white p-2.5 rounded-xl border border-orange-100 italic text-slate-700">
                      "{searchedClaim.adminReview.notes}"
                    </p>
                  </div>
                )}
              </div>
            </div>
          </div>
        </div>
      )}

      {/* Barcode Scanner Modal for Quick Tracking */}
      <BarcodeScannerModal
        isOpen={isBarcodeModalOpen}
        onClose={() => setIsBarcodeModalOpen(false)}
        onScanSuccess={(scannedResi) => {
          setSearchTerm(scannedResi);
          setTrackQuery(scannedResi);
          performSearch(scannedResi);
        }}
      />

      {/* Lightbox Image Zoom In / Out Modal */}
      <ImageZoomModal
        isOpen={isZoomOpen}
        onClose={() => setIsZoomOpen(false)}
        photos={searchedClaim?.damageDetails?.photos || []}
        initialIndex={zoomIndex}
      />
    </div>
  );
};
