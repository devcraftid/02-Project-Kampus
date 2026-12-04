import React, { useState } from 'react';
import { useApp } from '../context/AppContext';
import { CLAIM_STATUSES } from '../data/initialData';
import {
  Search,
  Printer,
  Eye,
  Truck,
  Shield,
  RefreshCw,
  Plus,
  Database,
  MapPin,
  Calendar,
  AlertTriangle,
  ArrowRight,
  UserCheck
} from 'lucide-react';

export const DashboardView = () => {
  const {
    claims,
    isLoading,
    isSupabaseConnected,
    currentRole,
    setSelectedClaimId,
    setPrintDocument,
    setActiveTab,
    setIsConfigModalOpen,
    refreshClaimsFromSupabase,
    isAdminLoggedIn,
    adminUser
  } = useApp();

  const [filterStatus, setFilterStatus] = useState('ALL');
  const [searchTerm, setSearchTerm] = useState('');

  // Operational status counts
  const totalReports = claims.length;
  const countPending = claims.filter(c => c.status === 'MENUNGGU_VERIFIKASI' || c.status === 'VERIFIKASI_BERKAS').length;
  const countProcessing = claims.filter(c => c.status === 'SEDANG_DIPROSES' || c.status === 'INVESTIGASI').length;
  const countApproved = claims.filter(c => c.status === 'DISETUJUI').length;
  const countCompleted = claims.filter(c => c.status === 'SELESAI').length;
  const countRejected = claims.filter(c => c.status === 'DITOLAK').length;

  const totalDisbursed = claims
    .filter(c => c.status === 'SELESAI')
    .reduce((sum, c) => sum + (c.adminReview?.approvedAmount || c.damageDetails?.claimedAmount || 0), 0);

  // Filter logic
  const filteredClaims = claims.filter(c => {
    if (filterStatus === 'PENDING') {
      return c.status === 'MENUNGGU_VERIFIKASI' || c.status === 'VERIFIKASI_BERKAS';
    }
    if (filterStatus === 'PROCESSING') {
      return c.status === 'SEDANG_DIPROSES' || c.status === 'INVESTIGASI';
    }
    if (filterStatus === 'APPROVED') {
      return c.status === 'DISETUJUI';
    }
    if (filterStatus === 'COMPLETED') {
      return c.status === 'SELESAI';
    }
    if (filterStatus === 'REJECTED') {
      return c.status === 'DITOLAK';
    }

    if (searchTerm) {
      const q = searchTerm.toLowerCase();
      const matchResi = (c.resiNumber || '').toLowerCase().includes(q);
      const matchTicket = (c.ticketCode || '').toLowerCase().includes(q);
      const matchReporter = (c.reporter?.name || '').toLowerCase().includes(q);
      const matchItem = (c.packageInfo?.itemDescription || '').toLowerCase().includes(q);
      const matchLocation = (c.discoveryLocation || '').toLowerCase().includes(q);
      return matchResi || matchTicket || matchReporter || matchItem || matchLocation;
    }

    return true;
  });

  return (
    <div className="max-w-7xl mx-auto px-3 sm:px-6 py-5 sm:py-8 space-y-6 sm:space-y-8">
      {/* Admin Logistik Operational Header */}
      <div className="bg-slate-900 text-white rounded-3xl p-5 sm:p-7 shadow-xl border border-slate-800 flex flex-col md:flex-row items-start md:items-center justify-between gap-4">
        <div className="space-y-2">
          <div className="flex flex-wrap items-center gap-2">
            <span className="text-xs text-orange-400 font-bold uppercase tracking-wider flex items-center space-x-1">
              <Shield className="w-3.5 h-3.5 text-orange-500" />
              <span>Panel Operasional Admin Logistik</span>
            </span>
            <span className="text-slate-500">•</span>
            <span className="inline-flex items-center px-2 py-0.5 rounded text-[10px] sm:text-[11px] font-semibold bg-emerald-500/20 text-emerald-300 border border-emerald-500/30">
              <UserCheck className="w-3 h-3 mr-1" />
              <span>{adminUser?.name || 'Admin Logistik'}</span>
            </span>
          </div>

          <h1 className="text-xl sm:text-2xl font-black text-white tracking-tight">
            Pengelolaan Data Klaim Kerusakan Paket
          </h1>

          <p className="text-xs text-slate-300 max-w-2xl leading-relaxed">
            Pusat verifikasi investigasi kerusakan paket dari kurir/karyawan di <strong>Gudang Pondok Aren, Tangsel</strong>. Tetapkan status klaim, nominal ganti rugi, dan cetak Berita Acara Kerusakan Barang (BAKB).
          </p>
        </div>

        <div className="flex items-center space-x-2 w-full sm:w-auto">
          <button
            onClick={() => setActiveTab('report-damage')}
            className="flex-1 sm:flex-initial bg-orange-600 hover:bg-orange-500 text-white font-bold px-4 py-2.5 rounded-xl text-xs transition shadow-lg shadow-orange-600/30 flex items-center justify-center space-x-1.5"
          >
            <Plus className="w-4 h-4" />
            <span>+ Lapor Paket Rusak</span>
          </button>
          <button
            onClick={refreshClaimsFromSupabase}
            className="bg-slate-800 hover:bg-slate-700 text-white font-medium px-3 sm:px-4 py-2.5 rounded-xl text-xs border border-slate-700 transition flex items-center justify-center space-x-1.5"
            title="Refresh data dari Supabase"
          >
            <RefreshCw className="w-4 h-4 text-orange-400" />
            <span className="hidden sm:inline">Refresh Data</span>
          </button>
        </div>
      </div>

      {/* Metrics Cards */}
      <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-5 gap-2.5 sm:gap-3">
        <div
          onClick={() => setFilterStatus('ALL')}
          className={`p-3.5 sm:p-4 rounded-2xl border cursor-pointer transition ${filterStatus === 'ALL' ? 'bg-orange-50 border-orange-500 shadow-sm' : 'bg-white border-slate-200 hover:border-slate-300'}`}
        >
          <div className="text-[11px] sm:text-xs text-slate-500 font-medium">Total Laporan Masuk</div>
          <div className="text-xl sm:text-2xl font-black text-slate-900 mt-1">{totalReports}</div>
          <div className="text-[10px] text-slate-400 mt-0.5">Semua Laporan Kurir</div>
        </div>

        <div
          onClick={() => setFilterStatus('PENDING')}
          className={`p-3.5 sm:p-4 rounded-2xl border cursor-pointer transition relative ${filterStatus === 'PENDING' ? 'bg-amber-50 border-amber-500 shadow-sm' : 'bg-white border-slate-200 hover:border-slate-300'}`}
        >
          <div className="text-[11px] sm:text-xs text-amber-700 font-bold flex items-center justify-between">
            <span>Perlu Verifikasi</span>
            {countPending > 0 && <span className="w-2 h-2 rounded-full bg-amber-500 animate-ping" />}
          </div>
          <div className="text-xl sm:text-2xl font-black text-amber-700 mt-1">{countPending}</div>
          <div className="text-[10px] text-amber-600 font-medium mt-0.5">Laporan Baru Kurir</div>
        </div>

        <div
          onClick={() => setFilterStatus('PROCESSING')}
          className={`p-3.5 sm:p-4 rounded-2xl border cursor-pointer transition ${filterStatus === 'PROCESSING' ? 'bg-sky-50 border-sky-500 shadow-sm' : 'bg-white border-slate-200 hover:border-slate-300'}`}
        >
          <div className="text-[11px] sm:text-xs text-sky-700 font-medium">Sedang Diproses</div>
          <div className="text-xl sm:text-2xl font-black text-sky-700 mt-1">{countProcessing}</div>
          <div className="text-[10px] text-slate-400 mt-0.5">Tahap Investigasi</div>
        </div>

        <div
          onClick={() => setFilterStatus('COMPLETED')}
          className={`p-3.5 sm:p-4 rounded-2xl border cursor-pointer transition ${filterStatus === 'COMPLETED' ? 'bg-emerald-50 border-emerald-500 shadow-sm' : 'bg-white border-slate-200 hover:border-slate-300'}`}
        >
          <div className="text-[11px] sm:text-xs text-emerald-700 font-medium">Selesai / Dicairkan</div>
          <div className="text-xl sm:text-2xl font-black text-emerald-700 mt-1">{countCompleted}</div>
          <div className="text-[10px] text-emerald-600 font-medium mt-0.5">Rp {totalDisbursed.toLocaleString('id-ID')}</div>
        </div>

        <div
          onClick={() => setFilterStatus('REJECTED')}
          className={`p-3.5 sm:p-4 rounded-2xl border cursor-pointer transition col-span-2 sm:col-span-1 ${filterStatus === 'REJECTED' ? 'bg-rose-50 border-rose-500 shadow-sm' : 'bg-white border-slate-200 hover:border-slate-300'}`}
        >
          <div className="text-[11px] sm:text-xs text-rose-700 font-medium">Ditolak</div>
          <div className="text-xl sm:text-2xl font-black text-rose-700 mt-1">{countRejected}</div>
          <div className="text-[10px] text-slate-400 mt-0.5">Tidak Memenuhi Syarat</div>
        </div>
      </div>

      {/* Main Table Container & Mobile Cards Container */}
      <div className="bg-white rounded-3xl border border-slate-200 shadow-sm overflow-hidden">
        {/* Table Search & Filter Bar */}
        <div className="p-3.5 sm:p-5 border-b border-slate-200 flex flex-col md:flex-row items-stretch md:items-center justify-between gap-3 bg-slate-50/70">
          <div className="flex overflow-x-auto space-x-1.5 pb-1 md:pb-0 scrollbar-none">
            <button
              onClick={() => setFilterStatus('ALL')}
              className={`px-3 py-1.5 rounded-xl text-xs font-semibold whitespace-nowrap transition ${filterStatus === 'ALL' ? 'bg-slate-900 text-white' : 'bg-white text-slate-600 border border-slate-300'}`}
            >
              Semua ({totalReports})
            </button>
            <button
              onClick={() => setFilterStatus('PENDING')}
              className={`px-3 py-1.5 rounded-xl text-xs font-bold whitespace-nowrap transition ${filterStatus === 'PENDING' ? 'bg-amber-500 text-slate-950' : 'bg-white text-slate-600 border border-slate-300'}`}
            >
              Menunggu Verifikasi ({countPending})
            </button>
            <button
              onClick={() => setFilterStatus('PROCESSING')}
              className={`px-3 py-1.5 rounded-xl text-xs font-medium whitespace-nowrap transition ${filterStatus === 'PROCESSING' ? 'bg-sky-600 text-white' : 'bg-white text-slate-600 border border-slate-300'}`}
            >
              Sedang Diproses ({countProcessing})
            </button>
            <button
              onClick={() => setFilterStatus('COMPLETED')}
              className={`px-3 py-1.5 rounded-xl text-xs font-medium whitespace-nowrap transition ${filterStatus === 'COMPLETED' ? 'bg-emerald-600 text-white' : 'bg-white text-slate-600 border border-slate-300'}`}
            >
              Selesai ({countCompleted})
            </button>
            <button
              onClick={() => setFilterStatus('REJECTED')}
              className={`px-3 py-1.5 rounded-xl text-xs font-medium whitespace-nowrap transition ${filterStatus === 'REJECTED' ? 'bg-rose-600 text-white' : 'bg-white text-slate-600 border border-slate-300'}`}
            >
              Ditolak ({countRejected})
            </button>
          </div>

          <div className="relative w-full md:w-72">
            <Search className="w-4 h-4 text-slate-400 absolute left-3 top-1/2 -translate-y-1/2" />
            <input
              type="text"
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              placeholder="Cari resi, kurir, barang..."
              className="w-full pl-9 pr-3 py-2 bg-white border border-slate-300 rounded-xl text-xs focus:outline-none focus:ring-2 focus:ring-orange-500 font-medium"
            />
          </div>
        </div>

        {/* Loading Spinner */}
        {isLoading && (
          <div className="py-16 text-center space-y-3">
            <RefreshCw className="w-8 h-8 text-orange-600 animate-spin mx-auto" />
            <p className="text-xs text-slate-500">Memuat data klaim dari database Supabase...</p>
          </div>
        )}

        {/* Empty State */}
        {!isLoading && filteredClaims.length === 0 && (
          <div className="text-center py-16 px-4 space-y-3">
            <div className="w-14 h-14 bg-orange-50 rounded-2xl flex items-center justify-center mx-auto text-orange-500 border border-orange-200">
              <Truck className="w-7 h-7" />
            </div>
            <div className="font-bold text-slate-800 text-base">
              Belum Ada Laporan Kerusakan
            </div>
            <p className="text-xs text-slate-500 max-w-sm mx-auto">
              {searchTerm
                ? `Tidak ada laporan yang cocok dengan kata kunci "${searchTerm}".`
                : 'Kurir atau staf yang menemukan barang rusak dapat mendaftarkan laporan melalui formulir pelaporan.'}
            </p>
            <div className="pt-2">
              <button
                onClick={() => setActiveTab('report-damage')}
                className="bg-orange-600 hover:bg-orange-500 text-white font-bold text-xs px-5 py-2.5 rounded-xl shadow transition"
              >
                + Buat Laporan Barang Rusak
              </button>
            </div>
          </div>
        )}

        {/* ======================================================== */}
        {/* MOBILE VIEW (< md): Card-Based List for Mobile Devices   */}
        {/* ======================================================== */}
        {!isLoading && filteredClaims.length > 0 && (
          <div className="md:hidden divide-y divide-slate-200">
            {filteredClaims.map((claim) => {
              const statusConf = CLAIM_STATUSES[claim.status] || {
                label: claim.status?.replace('_', ' ') || 'PROSES',
                color: 'bg-slate-100 text-slate-700 border-slate-300'
              };
              const firstPhoto = claim.damageDetails?.photos?.[0]?.url;

              return (
                <div key={claim.id} className="p-4 space-y-3 hover:bg-slate-50/80 transition">
                  {/* Top: Resi, Ticket, Status Badge */}
                  <div className="flex items-start justify-between gap-2">
                    <div>
                      <div className="text-[11px] text-orange-600 font-bold font-mono">
                        {claim.ticketCode}
                      </div>
                      <div className="text-base font-black text-slate-900 font-mono tracking-wide">
                        {claim.resiNumber}
                      </div>
                    </div>
                    <span className={`inline-flex items-center px-2.5 py-1 rounded-full text-[10px] font-black border ${statusConf.color}`}>
                      {statusConf.label}
                    </span>
                  </div>

                  {/* Middle Info: Reporter & Item */}
                  <div className="grid grid-cols-2 gap-2 text-xs bg-slate-50 p-2.5 rounded-xl border border-slate-100">
                    <div>
                      <span className="text-[10px] text-slate-400 block font-medium">Pelapor / Kurir:</span>
                      <span className="font-bold text-slate-800">{claim.reporter?.name || '-'}</span>
                      <span className="text-[10px] text-slate-500 block">{claim.reporter?.role || 'Kurir'}</span>
                    </div>
                    <div>
                      <span className="text-[10px] text-slate-400 block font-medium">Lokasi Penemuan:</span>
                      <span className="font-semibold text-slate-800 truncate block">
                        {claim.discoveryLocation || 'Hub Pondok Aren'}
                      </span>
                      <span className="text-[10px] text-slate-500 block">
                        {new Date(claim.createdAt).toLocaleDateString('id-ID', { day: 'numeric', month: 'short' })}
                      </span>
                    </div>
                  </div>

                  {/* Damage details & photo thumbnail */}
                  <div className="flex items-center space-x-3 text-xs">
                    {firstPhoto && (
                      <div 
                        onClick={() => setSelectedClaimId(claim.id)}
                        className="w-14 h-14 rounded-xl overflow-hidden border border-slate-200 flex-shrink-0 cursor-pointer group/thumb relative bg-slate-900 shadow-sm"
                        title="Klik untuk lihat detail & perbesar foto"
                      >
                        <img
                          src={firstPhoto}
                          alt="Thumbnail"
                          className="w-full h-full object-cover group-hover/thumb:scale-110 transition-transform"
                        />
                      </div>
                    )}
                    <div className="flex-1 min-w-0">
                      <div className="font-semibold text-slate-900 truncate">
                        {claim.packageInfo?.itemDescription || 'Paket Tanpa Deskripsi'}
                      </div>
                      <div className="text-rose-600 font-bold text-[11px] truncate">
                        ⚠️ {claim.damageDetails?.damageType || 'Kerusakan Fisik'}
                      </div>
                      {claim.damageDetails?.claimedAmount > 0 && (
                        <div className="text-slate-500 text-[10px]">
                          Estimasi: Rp {Number(claim.damageDetails.claimedAmount).toLocaleString('id-ID')}
                        </div>
                      )}
                    </div>
                  </div>

                  {/* Actions for Mobile */}
                  <div className="flex items-center space-x-2 pt-1">
                    <button
                      onClick={() => setSelectedClaimId(claim.id)}
                      className="flex-1 bg-orange-600 hover:bg-orange-500 text-white font-bold py-2.5 px-3 rounded-xl text-xs shadow-md shadow-orange-600/30 transition flex items-center justify-center space-x-1.5"
                    >
                      <Eye className="w-3.5 h-3.5" />
                      <span>{currentRole === 'ADMIN' ? 'Proses & Verifikasi' : 'Buka Detail'}</span>
                      <ArrowRight className="w-3.5 h-3.5 ml-0.5" />
                    </button>

                    {(claim.status === 'SELESAI' || claim.status === 'DISETUJUI') && (
                      <button
                        onClick={() => setPrintDocument({ type: 'BAKB', data: claim })}
                        title="Cetak BAKB"
                        className="bg-slate-100 hover:bg-slate-200 text-slate-800 p-2.5 rounded-xl border border-slate-300 transition flex items-center justify-center"
                      >
                        <Printer className="w-4 h-4 text-slate-700" />
                      </button>
                    )}
                  </div>
                </div>
              );
            })}
          </div>
        )}

        {/* ======================================================== */}
        {/* DESKTOP VIEW (>= md): Full Detailed Operational Table    */}
        {/* ======================================================== */}
        {!isLoading && filteredClaims.length > 0 && (
          <div className="hidden md:block overflow-x-auto">
            <table className="w-full text-left text-xs text-slate-600">
              <thead className="bg-slate-100/80 text-slate-700 font-bold uppercase tracking-wider text-[11px] border-b border-slate-200">
                <tr>
                  <th className="px-4 py-3.5">No. Resi / Tiket</th>
                  <th className="px-4 py-3.5">Pelapor (Kurir / Staf)</th>
                  <th className="px-4 py-3.5">Lokasi Penemuan</th>
                  <th className="px-4 py-3.5">Barang & Kerusakan</th>
                  <th className="px-4 py-3.5">Status Laporan</th>
                  <th className="px-4 py-3.5 text-right">Aksi</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-200 bg-white">
                {filteredClaims.map((claim) => {
                  const statusConf = CLAIM_STATUSES[claim.status] || {
                    label: claim.status?.replace('_', ' ') || 'PROSES',
                    color: 'bg-slate-100 text-slate-700 border-slate-300'
                  };

                  return (
                    <tr key={claim.id} className="hover:bg-slate-50/80 transition group">
                      {/* Resi & Ticket */}
                      <td className="px-4 py-3.5 whitespace-nowrap">
                        <div className="font-black text-slate-900 font-mono text-xs">{claim.resiNumber}</div>
                        <div className="text-[11px] text-orange-600 font-bold">{claim.ticketCode}</div>
                        <div className="text-[10px] text-slate-400">
                          {new Date(claim.createdAt).toLocaleDateString('id-ID', { day: 'numeric', month: 'short', year: 'numeric' })}
                        </div>
                      </td>

                      {/* Reporter (Kurir / Karyawan) */}
                      <td className="px-4 py-3.5">
                        <div className="font-semibold text-slate-900">{claim.reporter?.name || '-'}</div>
                        <div className="text-[11px] text-slate-500">{claim.reporter?.role || 'Kurir Lapangan'}</div>
                        {claim.reporter?.employeeId && (
                          <div className="text-[10px] text-slate-400 font-mono">ID: {claim.reporter.employeeId}</div>
                        )}
                      </td>

                      {/* Discovery Location */}
                      <td className="px-4 py-3.5 max-w-xs">
                        <div className="text-slate-800 font-medium truncate" title={claim.discoveryLocation}>
                          {claim.discoveryLocation || 'Hub Pondok Aren'}
                        </div>
                        <div className="text-[10px] text-slate-400">
                          {claim.senderInfo?.city} → {claim.receiverInfo?.city}
                        </div>
                      </td>

                      {/* Package Item & Damage */}
                      <td className="px-4 py-3.5 max-w-xs">
                        <div className="font-medium text-slate-900 truncate" title={claim.packageInfo?.itemDescription}>
                          {claim.packageInfo?.itemDescription}
                        </div>
                        <div className="text-[11px] text-rose-600 font-bold truncate" title={claim.damageDetails?.damageType}>
                          {claim.damageDetails?.damageType}
                        </div>
                      </td>

                      {/* Status */}
                      <td className="px-4 py-3.5 whitespace-nowrap">
                        <span className={`inline-flex items-center px-2.5 py-1 rounded-full text-[11px] font-bold border ${statusConf.color}`}>
                          {statusConf.label}
                        </span>
                      </td>

                      {/* Actions */}
                      <td className="px-4 py-3.5 whitespace-nowrap text-right space-x-1">
                        <button
                          onClick={() => setSelectedClaimId(claim.id)}
                          className="bg-orange-600 hover:bg-orange-500 text-white font-medium px-3 py-1.5 rounded-xl text-xs shadow-sm transition inline-flex items-center space-x-1"
                        >
                          <Eye className="w-3.5 h-3.5" />
                          <span>{currentRole === 'ADMIN' ? 'Proses & Verifikasi' : 'Detail'}</span>
                        </button>

                        {(claim.status === 'SELESAI' || claim.status === 'DISETUJUI') && (
                          <button
                            onClick={() => setPrintDocument({ type: 'BAKB', data: claim })}
                            title="Cetak Berita Acara Kerusakan Barang (BAKB)"
                            className="bg-slate-100 hover:bg-slate-200 text-slate-800 p-1.5 rounded-xl border border-slate-300 transition inline-flex items-center"
                          >
                            <Printer className="w-3.5 h-3.5 text-slate-600" />
                          </button>
                        )}
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}

        {/* Table Footer */}
        <div className="p-3.5 sm:p-4 bg-slate-50 border-t border-slate-200 flex flex-col sm:flex-row items-center justify-between text-xs text-slate-500 gap-2">
          <div>
            Menampilkan <strong>{filteredClaims.length}</strong> data laporan kerusakan paket
          </div>
          <div className="text-slate-400 text-center sm:text-right">
            Gudang Pondok Aren: Jl. Camat Pd. Aren No.25, Tangsel
          </div>
        </div>
      </div>
    </div>
  );
};
