import React, { useState } from 'react';
import { useApp } from '../context/AppContext';
import {
  FileText,
  Printer,
  DollarSign,
  CheckCircle2,
  XCircle,
  Clock,
  FileSpreadsheet,
  Package,
  ShieldCheck,
  Eye,
  MapPin
} from 'lucide-react';
import { CLAIM_STATUSES } from '../data/initialData';

export const ReportsView = () => {
  const { claims, setPrintDocument, setSelectedClaimId } = useApp();

  const totalClaims = claims.length;
  const approvedClaims = claims.filter(c => c.status === 'SELESAI' || c.status === 'DISETUJUI');
  const finishedClaims = claims.filter(c => c.status === 'SELESAI');
  const rejectedClaims = claims.filter(c => c.status === 'DITOLAK');

  const totalDisbursedAmount = finishedClaims.reduce((acc, c) => {
    return acc + (c.adminReview?.approvedAmount || c.damageDetails?.claimedAmount || 0);
  }, 0);

  const approvalRate = totalClaims > 0 ? Math.round((approvedClaims.length / totalClaims) * 100) : 0;

  // Export to CSV
  const handleExportCSV = () => {
    if (claims.length === 0) {
      alert('Tidak ada data laporan untuk diekspor.');
      return;
    }

    const headers = ['No Resi', 'Kode Tiket', 'Tanggal', 'Pelapor', 'Peran', 'No HP', 'Lokasi Penemuan', 'Asal', 'Tujuan', 'Barang', 'Layanan', 'Nilai Klaim (Rp)', 'Nilai Disetujui (Rp)', 'Status'];
    const rows = claims.map(c => [
      c.resiNumber,
      c.ticketCode,
      new Date(c.createdAt).toLocaleDateString('id-ID'),
      `"${c.reporter?.name || c.claimant?.name || ''}"`,
      c.reporter?.role || '',
      c.reporter?.phone || '',
      `"${c.discoveryLocation || ''}"`,
      c.senderInfo?.city || '',
      c.receiverInfo?.city || '',
      `"${c.packageInfo?.itemDescription || ''}"`,
      c.packageInfo?.serviceType || '',
      c.damageDetails?.claimedAmount || 0,
      c.adminReview?.approvedAmount || 0,
      c.status
    ]);

    const csvContent = 'data:text/csv;charset=utf-8,' + [headers.join(','), ...rows.map(e => e.join(','))].join('\n');
    const encodedUri = encodeURI(csvContent);
    const link = document.createElement('a');
    link.setAttribute('href', encodedUri);
    link.setAttribute('download', `rekap_laporan_kerusakan_first_logistik_${Date.now()}.csv`);
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
  };

  return (
    <div className="max-w-7xl mx-auto px-3 sm:px-6 py-6 sm:py-8 space-y-6 sm:space-y-8">
      {/* Header */}
      <div className="bg-gradient-to-r from-slate-950 via-slate-900 to-slate-950 text-white rounded-2xl sm:rounded-3xl p-4 sm:p-8 shadow-xl border border-orange-500/20 flex flex-col md:flex-row items-start md:items-center justify-between gap-4">
        <div>
          <span className="text-xs text-orange-400 font-bold uppercase tracking-wider block">
            Panel Eksekutif & Admin Logistik
          </span>
          <h1 className="text-lg sm:text-2xl font-black text-white mt-1 tracking-tight">
            Laporan Rekapitulasi & Penerbitan BAKB
          </h1>
          <p className="text-xs text-slate-300 mt-1 max-w-xl leading-relaxed">
            Data analitik terpadu dari database Supabase untuk pemantauan mutu operasional serta pencetakan Berita Acara Kerusakan Barang (BAKB) Gudang Pondok Aren.
          </p>
        </div>

        <div className="flex flex-col sm:flex-row items-stretch sm:items-center gap-2 w-full sm:w-auto">
          <button
            onClick={() => setPrintDocument({ type: 'MONTHLY_REPORT', data: null })}
            className="w-full sm:w-auto bg-orange-600 hover:bg-orange-500 text-white font-bold px-4 py-2.5 rounded-xl text-xs transition shadow-lg shadow-orange-600/30 flex items-center justify-center space-x-1.5"
          >
            <Printer className="w-4 h-4 text-orange-200" />
            <span>Cetak Rekap Bulanan</span>
          </button>

          <button
            onClick={handleExportCSV}
            className="w-full sm:w-auto bg-slate-800 hover:bg-slate-700 text-white font-medium px-4 py-2.5 rounded-xl text-xs border border-slate-700 transition flex items-center justify-center space-x-1.5"
          >
            <FileSpreadsheet className="w-4 h-4 text-emerald-400" />
            <span>Ekspor CSV</span>
          </button>
        </div>
      </div>

      {/* KPI Cards */}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-3 sm:gap-4">
        <div className="bg-white p-4 sm:p-5 rounded-2xl border border-slate-200 shadow-sm space-y-1 sm:space-y-2">
          <div className="flex items-center justify-between text-slate-500 text-xs">
            <span>Total Ganti Rugi</span>
            <DollarSign className="w-4 h-4 text-emerald-600" />
          </div>
          <div className="text-xl sm:text-2xl font-black text-slate-900">
            Rp {totalDisbursedAmount.toLocaleString('id-ID')}
          </div>
          <p className="text-[10px] sm:text-[11px] text-emerald-600 font-medium">
            Dari {finishedClaims.length} klaim selesai dicairkan
          </p>
        </div>

        <div className="bg-white p-4 sm:p-5 rounded-2xl border border-slate-200 shadow-sm space-y-1 sm:space-y-2">
          <div className="flex items-center justify-between text-slate-500 text-xs">
            <span>Rasio Disetujui</span>
            <CheckCircle2 className="w-4 h-4 text-orange-600" />
          </div>
          <div className="text-xl sm:text-2xl font-black text-slate-900">
            {approvalRate}%
          </div>
          <p className="text-[10px] sm:text-[11px] text-slate-500">
            {approvedClaims.length} disetujui / {totalClaims} total laporan
          </p>
        </div>

        <div className="bg-white p-4 sm:p-5 rounded-2xl border border-slate-200 shadow-sm space-y-1 sm:space-y-2">
          <div className="flex items-center justify-between text-slate-500 text-xs">
            <span>Resolusi Rata-Rata</span>
            <Clock className="w-4 h-4 text-amber-600" />
          </div>
          <div className="text-xl sm:text-2xl font-black text-slate-900">
            2,4 Hari
          </div>
          <p className="text-[10px] sm:text-[11px] text-emerald-600 font-medium">
            Memenuhi target SLA maks. 3 hari
          </p>
        </div>

        <div className="bg-white p-4 sm:p-5 rounded-2xl border border-slate-200 shadow-sm space-y-1 sm:space-y-2">
          <div className="flex items-center justify-between text-slate-500 text-xs">
            <span>Laporan Ditolak</span>
            <XCircle className="w-4 h-4 text-rose-600" />
          </div>
          <div className="text-xl sm:text-2xl font-black text-slate-900">
            {rejectedClaims.length} Kasus
          </div>
          <p className="text-[10px] sm:text-[11px] text-rose-600 font-medium">
            Kemasan asal tidak standar
          </p>
        </div>
      </div>

      {/* BAKB Archive List */}
      <div className="bg-white rounded-3xl border border-slate-200 shadow-sm overflow-hidden">
        <div className="p-4 sm:p-5 border-b border-slate-200 flex items-center justify-between bg-slate-50/60">
          <h3 className="font-bold text-slate-900 text-sm flex items-center space-x-2">
            <FileText className="w-4 h-4 text-orange-600" />
            <span>Daftar Arsip Berita Acara Kerusakan Barang (BAKB)</span>
          </h3>
          <span className="text-xs text-slate-500 hidden sm:inline">Database Supabase Live</span>
        </div>

        {/* Mobile Cards for Reports (< md) */}
        <div className="md:hidden divide-y divide-slate-200">
          {claims.length === 0 ? (
            <div className="text-center py-12 text-slate-400 text-xs">
              Belum ada data laporan pada database Supabase.
            </div>
          ) : (
            claims.map((claim) => {
              const statusConf = CLAIM_STATUSES[claim.status] || {
                label: claim.status?.replace('_', ' ') || 'PROSES',
                color: 'bg-slate-100 text-slate-700 border-slate-300'
              };

              return (
                <div key={claim.id} className="p-4 space-y-2.5">
                  <div className="flex items-start justify-between">
                    <div>
                      <div className="font-mono font-black text-slate-900 text-sm">{claim.resiNumber}</div>
                      <div className="text-[11px] text-orange-600 font-bold">{claim.ticketCode}</div>
                    </div>
                    <span className={`px-2 py-0.5 rounded-full text-[10px] font-bold border ${statusConf.color}`}>
                      {statusConf.label}
                    </span>
                  </div>

                  <div className="text-xs text-slate-600 space-y-0.5 bg-slate-50 p-2.5 rounded-xl">
                    <div>Pelapor: <strong className="text-slate-800">{claim.reporter?.name || claim.claimant?.name || '-'}</strong></div>
                    <div>Barang: <span className="text-slate-800">{claim.packageInfo?.itemDescription}</span></div>
                    <div>Ganti Rugi: <strong className="text-emerald-700 font-mono">
                      {claim.adminReview?.approvedAmount ? `Rp ${Number(claim.adminReview.approvedAmount).toLocaleString('id-ID')}` : '-'}
                    </strong></div>
                  </div>

                  <div className="flex items-center space-x-2 pt-1">
                    <button
                      onClick={() => setPrintDocument({ type: 'BAKB', data: claim })}
                      className="flex-1 bg-slate-900 hover:bg-slate-800 text-white font-bold py-2 rounded-xl text-xs transition flex items-center justify-center space-x-1.5 shadow"
                    >
                      <Printer className="w-3.5 h-3.5 text-orange-400" />
                      <span>Cetak BAKB</span>
                    </button>
                    <button
                      onClick={() => setSelectedClaimId(claim.id)}
                      className="px-3 py-2 bg-orange-50 hover:bg-orange-100 text-orange-700 font-semibold rounded-xl text-xs border border-orange-200 transition"
                    >
                      Detail
                    </button>
                  </div>
                </div>
              );
            })
          )}
        </div>

        {/* Desktop Table (>= md) */}
        <div className="hidden md:block overflow-x-auto">
          <table className="w-full text-left text-xs text-slate-600">
            <thead className="bg-slate-100 text-slate-700 font-bold uppercase text-[11px] border-b border-slate-200">
              <tr>
                <th className="px-4 py-3.5">No. Resi</th>
                <th className="px-4 py-3.5">Pelapor</th>
                <th className="px-4 py-3.5">Barang & Kerusakan</th>
                <th className="px-4 py-3.5">Ganti Rugi Disetujui</th>
                <th className="px-4 py-3.5">Status</th>
                <th className="px-4 py-3.5 text-right">Dokumen</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-200">
              {claims.length === 0 ? (
                <tr>
                  <td colSpan={6} className="text-center py-12 text-slate-400">
                    Belum ada data laporan pada database Supabase.
                  </td>
                </tr>
              ) : (
                claims.map((claim) => (
                  <tr key={claim.id} className="hover:bg-slate-50 transition">
                    <td className="px-4 py-3.5 whitespace-nowrap">
                      <span className="font-mono font-bold text-slate-900 text-xs">{claim.resiNumber}</span>
                      <span className="block text-[10px] text-orange-600 font-bold">{claim.ticketCode}</span>
                    </td>
                    <td className="px-4 py-3.5">
                      <div className="font-semibold text-slate-900">{claim.reporter?.name || claim.claimant?.name || '-'}</div>
                      <div className="text-[10px] text-slate-400">{claim.discoveryLocation || 'Gudang Pondok Aren'}</div>
                    </td>
                    <td className="px-4 py-3.5">
                      <div className="truncate max-w-xs font-medium text-slate-900">{claim.packageInfo?.itemDescription}</div>
                      <div className="text-[10px] text-rose-600 font-bold">{claim.damageDetails?.damageType}</div>
                    </td>
                    <td className="px-4 py-3.5 whitespace-nowrap font-mono font-bold text-emerald-700">
                      {claim.adminReview?.approvedAmount ? (
                        `Rp ${Number(claim.adminReview.approvedAmount).toLocaleString('id-ID')}`
                      ) : (
                        '-'
                      )}
                    </td>
                    <td className="px-4 py-3.5 whitespace-nowrap">
                      <span className={`px-2.5 py-1 rounded-full text-[10px] font-bold border ${CLAIM_STATUSES[claim.status]?.color || 'bg-slate-100'}`}>
                        {CLAIM_STATUSES[claim.status]?.label || claim.status}
                      </span>
                    </td>
                    <td className="px-4 py-3.5 whitespace-nowrap text-right space-x-2">
                      <button
                        onClick={() => setPrintDocument({ type: 'BAKB', data: claim })}
                        className="bg-slate-900 hover:bg-slate-800 text-white px-3 py-1.5 rounded-xl text-xs font-semibold inline-flex items-center space-x-1 shadow transition"
                      >
                        <Printer className="w-3.5 h-3.5 text-orange-400" />
                        <span>Cetak BAKB</span>
                      </button>
                      <button
                        onClick={() => setSelectedClaimId(claim.id)}
                        className="bg-orange-50 hover:bg-orange-100 text-orange-700 px-3 py-1.5 rounded-xl text-xs font-medium border border-orange-200 transition"
                      >
                        Lihat Detail
                      </button>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};
