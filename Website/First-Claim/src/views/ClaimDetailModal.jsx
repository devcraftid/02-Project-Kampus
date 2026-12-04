import React, { useState } from 'react';
import { useApp } from '../context/AppContext';
import { CLAIM_STATUSES, ROLES } from '../data/initialData';
import { 
  X, 
  Package, 
  User, 
  AlertCircle, 
  Clock, 
  CheckCircle2, 
  XCircle, 
  Printer, 
  CreditCard, 
  Building2, 
  ShieldCheck, 
  FileCheck,
  Send,
  Camera,
  MapPin,
  Truck,
  Shield,
  ZoomIn
} from 'lucide-react';
import { ImageZoomModal } from '../components/ImageZoomModal';

export const ClaimDetailModal = () => {
  const { 
    selectedClaim, 
    setSelectedClaimId, 
    currentRole, 
    processAdminAction,
    setPrintDocument 
  } = useApp();

  const [activeSubTab, setActiveSubTab] = useState('overview'); // 'overview' | 'timeline' | 'action'
  const [isZoomOpen, setIsZoomOpen] = useState(false);
  const [zoomIndex, setZoomIndex] = useState(0);

  // Admin Action State
  const [targetStatus, setTargetStatus] = useState('SEDANG_DIPROSES');
  const [adminName, setAdminName] = useState('Admin Klaim Logistik');
  const [approvedAmount, setApprovedAmount] = useState(
    selectedClaim?.damageDetails?.claimedAmount || '0'
  );
  const [adminNotes, setAdminNotes] = useState('');

  if (!selectedClaim) return null;

  const statusConf = CLAIM_STATUSES[selectedClaim.status] || { 
    label: selectedClaim.status?.replace('_', ' ') || 'PROSES', 
    color: 'bg-slate-100 text-slate-700' 
  };

  const handleAdminSubmit = (e) => {
    e.preventDefault();
    processAdminAction(selectedClaim.id, {
      newStatus: targetStatus,
      adminNotes: adminNotes || `Status laporan diubah menjadi ${targetStatus}`,
      approvedAmount: Number(approvedAmount) || 0,
      adminName
    });
    setSelectedClaimId(null);
  };

  return (
    <div className="fixed inset-0 z-50 bg-slate-950/80 backdrop-blur-sm flex items-center justify-center p-2 sm:p-6 overflow-y-auto no-print">
      <div className="bg-white rounded-2xl sm:rounded-3xl shadow-2xl border border-slate-200 w-full max-w-4xl max-h-[94vh] sm:max-h-[90vh] flex flex-col overflow-hidden animate-scale-up text-slate-800">
        {/* Modal Header */}
        <div className="bg-gradient-to-r from-slate-950 via-slate-900 to-slate-950 text-white p-4 sm:p-6 flex items-start justify-between gap-2 sm:gap-4 border-b border-orange-500/20">
          <div className="flex-1 min-w-0 pr-1">
            <div className="flex flex-wrap items-center gap-1.5 text-xs text-orange-400 font-bold uppercase tracking-wider">
              <span>Tiket: {selectedClaim.ticketCode}</span>
              <span className="text-slate-600 hidden sm:inline">•</span>
              <span className="text-slate-400 font-mono text-[11px]">ID: {selectedClaim.id}</span>
            </div>
            <h2 className="text-lg sm:text-2xl font-black text-white mt-1 font-mono truncate">
              Resi: {selectedClaim.resiNumber}
            </h2>
            <p className="text-xs text-slate-300 mt-0.5 truncate">
              Pelapor: <strong>{selectedClaim.reporter?.name || '-'}</strong> ({selectedClaim.reporter?.role || 'Kurir'}) • {selectedClaim.packageInfo?.itemDescription || '-'}
            </p>
          </div>

          <div className="flex items-center space-x-2 flex-shrink-0">
            <span className={`px-2.5 py-1 rounded-full text-[10px] sm:text-xs font-black border ${statusConf.color}`}>
              {statusConf.label}
            </span>
            <button
              onClick={() => setSelectedClaimId(null)}
              className="p-1.5 rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-300 hover:text-white transition"
              title="Tutup Modal"
            >
              <X className="w-5 h-5" />
            </button>
          </div>
        </div>

        {/* Sub-tab Navigation */}
        <div className="bg-slate-100 border-b border-slate-200 px-3 sm:px-6 py-2 flex items-center justify-between overflow-x-auto scrollbar-none gap-2">
          <div className="flex space-x-1.5 sm:space-x-2">
            <button
              onClick={() => setActiveSubTab('overview')}
              className={`px-3 py-1.5 rounded-xl text-xs font-bold transition whitespace-nowrap ${activeSubTab === 'overview' ? 'bg-white text-orange-600 shadow-sm' : 'text-slate-600 hover:text-slate-900'}`}
            >
              Rincian & Bukti
            </button>
            <button
              onClick={() => setActiveSubTab('timeline')}
              className={`px-3 py-1.5 rounded-xl text-xs font-bold transition whitespace-nowrap ${activeSubTab === 'timeline' ? 'bg-white text-orange-600 shadow-sm' : 'text-slate-600 hover:text-slate-900'}`}
            >
              Riwayat ({(selectedClaim.timeline || []).length})
            </button>
            <button
              onClick={() => setActiveSubTab('action')}
              className={`px-3 py-1.5 rounded-xl text-xs font-bold transition whitespace-nowrap flex items-center space-x-1 ${
                activeSubTab === 'action' 
                  ? 'bg-orange-600 text-white shadow-sm' 
                  : 'text-orange-700 bg-orange-50 border border-orange-200 hover:bg-orange-100'
              }`}
            >
              <span>{currentRole === 'ADMIN' ? 'Tindakan Admin' : 'Status'}</span>
            </button>
          </div>

          {(selectedClaim.status === 'SELESAI' || selectedClaim.status === 'DISETUJUI') && (
            <button
              onClick={() => {
                setPrintDocument({ type: 'BAKB', data: selectedClaim });
                setSelectedClaimId(null);
              }}
              className="bg-slate-900 hover:bg-slate-800 text-white text-xs font-semibold px-2.5 py-1.5 sm:px-3 sm:py-1.5 rounded-xl transition flex items-center space-x-1.5 shadow flex-shrink-0 whitespace-nowrap"
            >
              <Printer className="w-3.5 h-3.5 text-orange-400" />
              <span className="hidden xs:inline">Cetak BAKB</span>
              <span className="xs:hidden">BAKB</span>
            </button>
          )}
        </div>

        {/* Modal Body */}
        <div className="p-4 sm:p-6 overflow-y-auto space-y-4 sm:space-y-6 flex-1 text-xs">
          {/* TAB 1: OVERVIEW & EVIDENCE */}
          {activeSubTab === 'overview' && (
            <div className="space-y-6">
              {/* Reporter Info & Location */}
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <div className="bg-slate-50 p-4 rounded-xl border border-slate-200 space-y-2">
                  <div className="font-bold text-slate-800 text-xs flex items-center space-x-1.5">
                    <Truck className="w-4 h-4 text-emerald-600" />
                    <span>Identitas Pelapor (Kurir / Karyawan)</span>
                  </div>
                  <p className="font-semibold text-slate-900 text-sm">{selectedClaim.reporter?.name || '-'}</p>
                  <p className="text-slate-600">{selectedClaim.reporter?.role || 'Kurir Lapangan'}</p>
                  <p className="text-[11px] text-slate-400 font-mono">
                    ID: {selectedClaim.reporter?.employeeId || '-'} • Telp: {selectedClaim.reporter?.phone || '-'}
                  </p>
                </div>

                <div className="bg-slate-50 p-4 rounded-xl border border-slate-200 space-y-2">
                  <div className="font-bold text-slate-800 text-xs flex items-center space-x-1.5">
                    <MapPin className="w-4 h-4 text-rose-600" />
                    <span>Titik Lokasi Ditemukan Rusak</span>
                  </div>
                  <p className="font-bold text-slate-900 text-sm">{selectedClaim.discoveryLocation || 'Hub Operasional'}</p>
                  <p className="text-slate-600">Rute Pengiriman: {selectedClaim.senderInfo?.city} → {selectedClaim.receiverInfo?.city}</p>
                  <p className="text-[11px] text-slate-400">
                    Pengirim: {selectedClaim.senderInfo?.name} | Penerima: {selectedClaim.receiverInfo?.name}
                  </p>
                </div>
              </div>

              {/* Package Specs */}
              <div className="bg-white border border-slate-200 rounded-xl p-4 space-y-3">
                <div className="font-bold text-slate-900 text-xs flex items-center justify-between border-b border-slate-100 pb-2">
                  <span className="flex items-center space-x-1.5">
                    <Package className="w-4 h-4 text-blue-600" />
                    <span>Spesifikasi Paket Kiriman</span>
                  </span>
                  <span className="text-blue-600 font-semibold">{selectedClaim.packageInfo?.serviceType}</span>
                </div>

                <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 text-slate-600">
                  <div>
                    <span className="text-slate-400 block text-[10px]">Kategori Barang:</span>
                    <strong className="text-slate-800">{selectedClaim.packageInfo?.category}</strong>
                  </div>
                  <div>
                    <span className="text-slate-400 block text-[10px]">Berat Paket:</span>
                    <strong className="text-slate-800">{selectedClaim.packageInfo?.weightKg} Kg</strong>
                  </div>
                  <div>
                    <span className="text-slate-400 block text-[10px]">Estimasi Nilai Barang:</span>
                    <strong className="text-slate-800">Rp {Number(selectedClaim.packageInfo?.itemValue || 0).toLocaleString('id-ID')}</strong>
                  </div>
                  <div>
                    <span className="text-slate-400 block text-[10px]">Asuransi:</span>
                    <strong className={selectedClaim.packageInfo?.insured ? 'text-emerald-600' : 'text-slate-600'}>
                      {selectedClaim.packageInfo?.insured ? 'Berasuransi' : 'Non-Asuransi'}
                    </strong>
                  </div>
                </div>
              </div>

              {/* Damage & Chronology */}
              <div className="bg-amber-50/60 border border-amber-200 rounded-xl p-4 space-y-3">
                <div className="font-bold text-amber-900 text-xs flex items-center space-x-1.5">
                  <AlertCircle className="w-4 h-4 text-amber-600" />
                  <span>Keterangan Kerusakan & Kronologi Penemuan</span>
                </div>

                <div className="space-y-1.5">
                  <div className="text-slate-700">
                    <span className="font-bold">Jenis Kerusakan: </span>
                    <span className="text-rose-600 font-bold">{selectedClaim.damageDetails?.damageType}</span>
                    <span className="text-slate-400"> ({selectedClaim.damageDetails?.severity})</span>
                  </div>
                  <p className="bg-white p-3 rounded-lg border border-amber-200 text-slate-700 leading-relaxed italic">
                    "{selectedClaim.damageDetails?.chronology}"
                  </p>
                </div>

                {/* Evidence Photos */}
                <div>
                  <div className="flex items-center justify-between mb-2">
                    <span className="font-bold text-slate-800 flex items-center space-x-1.5 text-xs">
                      <Camera className="w-3.5 h-3.5 text-orange-600" />
                      <span>Foto Bukti Fisik Paket:</span>
                    </span>
                    <span className="text-[11px] text-orange-600 font-semibold bg-orange-50 px-2 py-0.5 rounded-full border border-orange-200">
                      🔍 Klik foto untuk Zoom In-Out
                    </span>
                  </div>
                  <div className="grid grid-cols-2 sm:grid-cols-3 gap-3">
                    {(selectedClaim.damageDetails?.photos || []).map((photo, i) => (
                      <div 
                        key={i} 
                        onClick={() => {
                          setZoomIndex(i);
                          setIsZoomOpen(true);
                        }}
                        className="group relative rounded-xl overflow-hidden border border-slate-300 bg-slate-900 aspect-video shadow-sm cursor-pointer hover:border-orange-500 hover:ring-2 hover:ring-orange-400/50 transition-all"
                        title="Klik untuk Zoom In / Out foto ini"
                      >
                        <img 
                          src={photo.url} 
                          alt={photo.label} 
                          className="w-full h-full object-cover group-hover:scale-105 group-hover:opacity-90 transition duration-200"
                        />
                        {/* Hover Zoom Overlay */}
                        <div className="absolute inset-0 bg-slate-950/40 opacity-0 group-hover:opacity-100 flex items-center justify-center transition-opacity duration-200">
                          <div className="px-2.5 py-1 rounded-full bg-orange-600 text-white text-[10px] font-bold flex items-center space-x-1 shadow-lg">
                            <ZoomIn className="w-3.5 h-3.5" />
                            <span>Zoom In-Out</span>
                          </div>
                        </div>
                        <div className="absolute inset-x-0 bottom-0 bg-slate-900/85 backdrop-blur-sm p-1.5 text-[10px] text-white text-center truncate font-medium">
                          {photo.label}
                        </div>
                      </div>
                    ))}
                  </div>
                </div>
              </div>

              {/* Bank Account */}
              <div className="bg-slate-50 p-4 rounded-xl border border-slate-200 flex items-center justify-between">
                <div>
                  <span className="text-slate-400 text-[10px] block font-bold uppercase tracking-wider">Rekening Tujuan Kompensasi (Jika Ada):</span>
                  <p className="font-semibold text-slate-900 text-xs">
                    {selectedClaim.bankInfo?.bankName} - {selectedClaim.bankInfo?.accountNumber} (a.n {selectedClaim.bankInfo?.accountHolder})
                  </p>
                </div>
                <CreditCard className="w-6 h-6 text-slate-400" />
              </div>
            </div>
          )}

          {/* TAB 2: TIMELINE */}
          {activeSubTab === 'timeline' && (
            <div className="space-y-4">
              <div className="font-bold text-slate-900 text-sm flex items-center space-x-2 border-b border-slate-200 pb-2">
                <Clock className="w-4 h-4 text-blue-600" />
                <span>Riwayat Penanganan Laporan</span>
              </div>

              <div className="relative border-l-2 border-blue-500 ml-3 pl-6 space-y-6 my-4">
                {(selectedClaim.timeline || []).map((item, idx) => (
                  <div key={idx} className="relative">
                    <div className="absolute -left-[31px] top-1 w-4 h-4 rounded-full bg-blue-600 border-2 border-white shadow" />
                    <div className="bg-slate-50 p-3.5 rounded-xl border border-slate-200 space-y-1">
                      <div className="flex items-center justify-between">
                        <span className="font-bold text-slate-900 text-xs">{item.title}</span>
                        <span className="text-[10px] text-slate-400">{item.time}</span>
                      </div>
                      <p className="text-slate-600 text-xs">{item.note}</p>
                      <div className="text-[11px] text-blue-600 font-semibold pt-1 border-t border-slate-100 flex items-center space-x-1">
                        <span>Oleh: {item.by}</span>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}

          {/* TAB 3: ACTION (ADMIN ONLY / VIEW FOR PUBLIC) */}
          {activeSubTab === 'action' && (
            <div className="space-y-6">
              {currentRole === 'ADMIN' ? (
                <form onSubmit={handleAdminSubmit} className="space-y-4 bg-white p-5 rounded-2xl border border-slate-200 shadow-sm">
                  <div className="p-3.5 bg-orange-50 border border-orange-200 rounded-xl space-y-1">
                    <h3 className="font-bold text-orange-950 text-sm flex items-center space-x-1.5">
                      <Shield className="w-4 h-4 text-orange-600" />
                      <span>Form Tindak Lanjut Admin Logistik</span>
                    </h3>
                    <p className="text-slate-600 text-xs">
                      Tinjau kondisi kerusakan yang dilaporkan kurir, tentukan status kelayakan klaim, dan simpan keputusan ke database Supabase.
                    </p>
                  </div>

                  <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                    <div>
                      <label className="block text-xs font-bold text-slate-700 mb-1">
                        Ubah Status Laporan:
                      </label>
                      <select
                        value={targetStatus}
                        onChange={(e) => setTargetStatus(e.target.value)}
                        className="w-full px-3 py-2.5 bg-slate-50 border border-slate-300 rounded-xl text-xs font-bold focus:ring-2 focus:ring-orange-500"
                      >
                        <option value="SEDANG_DIPROSES">SEDANG DIPROSES (Investigasi)</option>
                        <option value="DISETUJUI">DISETUJUI (Tanggung Jawab Ekspedisi)</option>
                        <option value="SELESAI">SELESAI (Ganti Rugi Dicairkan)</option>
                        <option value="DITOLAK">DITOLAK (Kemasan Pengirim Rusak)</option>
                      </select>
                    </div>

                    <div>
                      <label className="block text-xs font-bold text-slate-700 mb-1">
                        Nama Admin Peninjau:
                      </label>
                      <input
                        type="text"
                        value={adminName}
                        onChange={(e) => setAdminName(e.target.value)}
                        className="w-full px-3 py-2.5 bg-slate-50 border border-slate-300 rounded-xl text-xs focus:ring-2 focus:ring-orange-500"
                      />
                    </div>
                  </div>

                  <div>
                    <label className="block text-xs font-bold text-slate-700 mb-1">
                      Nominal Ganti Rugi yang Disetujui (Rp):
                    </label>
                    <input
                      type="number"
                      value={approvedAmount}
                      onChange={(e) => setApprovedAmount(e.target.value)}
                      className="w-full px-3 py-2.5 bg-slate-50 border border-slate-300 rounded-xl text-xs font-bold text-emerald-700 focus:ring-2 focus:ring-orange-500"
                    />
                  </div>

                  <div>
                    <label className="block text-xs font-bold text-slate-700 mb-1">
                      Catatan Verifikasi & Solusi Admin:
                    </label>
                    <textarea
                      rows={3}
                      required
                      value={adminNotes}
                      onChange={(e) => setAdminNotes(e.target.value)}
                      placeholder="Tuliskan catatan verifikasi (misal: Kerusakan akibat benturan conveyor, klaim disetujui untuk penggantian biaya)..."
                      className="w-full px-3 py-2.5 bg-slate-50 border border-slate-300 rounded-xl text-xs focus:ring-2 focus:ring-orange-500"
                    />
                  </div>

                  <button
                    type="submit"
                    className="w-full bg-orange-600 hover:bg-orange-500 text-white font-bold py-3 px-4 rounded-xl shadow-lg shadow-orange-600/30 transition flex items-center justify-center space-x-1.5 text-xs"
                  >
                    <CheckCircle2 className="w-4 h-4 text-orange-200" />
                    <span>Simpan Keputusan Admin ke Supabase</span>
                  </button>
                </form>
              ) : (
                <div className="p-5 bg-slate-50 border border-slate-200 rounded-2xl space-y-3">
                  <h3 className="font-bold text-slate-900 text-sm flex items-center space-x-2">
                    <Shield className="w-4 h-4 text-orange-600" />
                    <span>Status Tindak Lanjut oleh Admin</span>
                  </h3>
                  {selectedClaim.adminReview ? (
                    <div className="space-y-2 text-xs bg-white p-4 rounded-lg border border-slate-200">
                      <p>Ditinjau oleh: <strong>{selectedClaim.adminReview.reviewedBy}</strong></p>
                      <p>Status: <strong className="text-blue-700">{selectedClaim.status}</strong></p>
                      {selectedClaim.adminReview.approvedAmount > 0 && (
                        <p>Nominal Ganti Rugi: <strong className="text-emerald-700 font-mono">Rp {Number(selectedClaim.adminReview.approvedAmount).toLocaleString('id-ID')}</strong></p>
                      )}
                      <p className="italic bg-slate-50 p-2.5 rounded border border-slate-100">
                        "{selectedClaim.adminReview.notes}"
                      </p>
                    </div>
                  ) : (
                    <p className="text-xs text-slate-600">
                      Laporan saat ini masih berstatus <strong>{selectedClaim.status}</strong> dan sedang menunggu verifikasi dari Admin Logistik.
                    </p>
                  )}
                  <p className="text-[11px] text-slate-400">
                    *Untuk mengubah status dan memutuskan klaim, silakan ganti peran ke <strong>Admin Logistik</strong> pada bilah atas.
                  </p>
                </div>
              )}
            </div>
          )}
        </div>

        {/* Modal Footer */}
        <div className="bg-slate-100 p-4 border-t border-slate-200 flex items-center justify-between">
          <span className="text-[11px] text-slate-500">
            Sistem Informasi Klaim PT First Logistik
          </span>
          <button
            onClick={() => setSelectedClaimId(null)}
            className="px-4 py-2 bg-white hover:bg-slate-200 text-slate-700 font-semibold rounded-xl border border-slate-300 text-xs transition"
          >
            Tutup
          </button>
        </div>
      </div>

      {/* Lightbox Image Zoom In / Out Modal */}
      <ImageZoomModal
        isOpen={isZoomOpen}
        onClose={() => setIsZoomOpen(false)}
        photos={selectedClaim.damageDetails?.photos || []}
        initialIndex={zoomIndex}
      />
    </div>
  );
};
