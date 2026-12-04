import React, { useState } from 'react';
import { useApp } from '../context/AppContext';
import { Printer, ArrowLeft, Download, FileText, CheckCircle2, Building, Shield, Truck, MapPin } from 'lucide-react';

export const PrintDocumentView = () => {
  const { printDocument, setPrintDocument, claims } = useApp();
  const [selectedMonth, setSelectedMonth] = useState('2026-11');

  // Trigger browser print dialog
  const handlePrint = () => {
    window.print();
  };

  const claim = printDocument?.data || claims[0];

  return (
    <div className="max-w-4xl mx-auto px-4 sm:px-6 py-8 space-y-6">
      {/* Control Bar (hidden when printing) */}
      <div className="bg-slate-900 text-white p-4 rounded-2xl flex flex-wrap items-center justify-between gap-4 no-print shadow-xl">
        <div className="flex items-center space-x-3">
          <button
            onClick={() => setPrintDocument(null)}
            className="p-2 bg-slate-800 hover:bg-slate-700 text-slate-200 rounded-xl transition flex items-center space-x-1 text-xs"
          >
            <ArrowLeft className="w-4 h-4" />
            <span>Kembali</span>
          </button>
          <div>
            <span className="text-xs text-orange-400 font-bold uppercase tracking-wider block">
              Pratinjau Dokumen Resmi First Logistics
            </span>
            <h2 className="text-sm font-bold text-white">
              {printDocument?.type === 'MONTHLY_REPORT' ? 'Laporan Rekapitulasi Klaim Kerusakan' : 'Berita Acara Kerusakan Barang (BAKB)'}
            </h2>
          </div>
        </div>

        <div className="flex items-center space-x-2">
          {printDocument?.type === 'MONTHLY_REPORT' && (
            <select
              value={selectedMonth}
              onChange={(e) => setSelectedMonth(e.target.value)}
              className="bg-slate-800 text-white text-xs px-3 py-2 rounded-xl border border-slate-700 focus:outline-none"
            >
              <option value="2026-11">November 2026</option>
              <option value="2026-10">Oktober 2026</option>
            </select>
          )}

          <button
            onClick={handlePrint}
            className="bg-orange-600 hover:bg-orange-500 text-white font-bold px-4 py-2 rounded-xl text-xs transition shadow-md flex items-center space-x-1.5"
          >
            <Printer className="w-4 h-4" />
            <span>Cetak Dokumen / Simpan PDF</span>
          </button>
        </div>
      </div>

      {/* Mobile Hint for Wide Document */}
      <div className="sm:hidden bg-amber-50 border border-amber-200 text-amber-900 px-3 py-2 rounded-xl text-[11px] flex items-center space-x-1.5 no-print">
        <span>📄 Format surat resmi A4: Geser ke samping untuk melihat dokumen lengkap sebelum dicetak.</span>
      </div>

      {/* DOCUMENT PREVIEW CONTAINER */}
      <div className="overflow-x-auto -mx-2 sm:mx-0 pb-2">
        <div className="min-w-[640px] sm:min-w-0 bg-white p-6 sm:p-12 rounded-2xl border border-slate-200 shadow-xl text-slate-900 print-card font-serif">
        {/* ======================================================== */}
        {/* TYPE 1: BERITA ACARA KERUSAKAN BARANG (BAKB)             */}
        {/* ======================================================== */}
        {printDocument?.type !== 'MONTHLY_REPORT' && claim ? (
          <div className="space-y-6">
            {/* Kop Surat PT First Logistik with Official Logo & Tangsel Address */}
            <div className="border-b-2 border-slate-900 pb-4 flex items-center justify-between">
              <div className="flex items-center space-x-4">
                <img 
                  src="/logo.png" 
                  alt="First Logistics Logo" 
                  className="w-16 h-16 object-contain"
                />
                <div>
                  <h1 className="text-xl font-black font-sans tracking-tight text-slate-950 uppercase italic">
                    PT FIRST LOGISTIK INDONESIA
                  </h1>
                  <p className="text-[11px] font-sans text-slate-600 leading-tight">
                    Divisi Operasional & Manajemen Klaim Kerusakan Kargo Logistik<br />
                    Gudang Pusat: Jl. Camat Pd. Aren No.25, Pd. Pucung, Kec. Pd. Aren, Kota Tangerang Selatan, Banten 15229<br />
                    Telp: (021) 7890-1234 | Email: ops-claim@firstlogistik.id | www.firstlogistik.co.id
                  </p>
                </div>
              </div>
              <div className="text-right font-sans text-xs">
                <span className="font-bold text-slate-900 block">DOKUMEN RESMI</span>
                <span className="text-[10px] text-slate-500 font-mono">BAKB-FL-TANGSEL-2026</span>
              </div>
            </div>

            {/* Document Title */}
            <div className="text-center space-y-1 py-2">
              <h2 className="text-lg font-bold uppercase tracking-wider underline font-sans text-slate-950">
                BERITA ACARA KERUSAKAN BARANG (BAKB)
              </h2>
              <p className="text-xs font-mono text-slate-700">
                Nomor: BAKB/FL/TGL/{new Date(claim.createdAt).getFullYear()}/{claim.id?.replace('CLM-', '') || '001'}
              </p>
            </div>

            <p className="text-xs font-sans text-justify leading-relaxed">
              Pada hari ini, tanggal <strong>{new Date().toLocaleDateString('id-ID', { weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' })}</strong>, telah dilakukan pemeriksaan fisik dan penyusunan Berita Acara Kerusakan Barang kiriman berdasarkan laporan penemuan paket rusak oleh kurir/karyawan lapangan dengan rincian sebagai berikut:
            </p>

            {/* Section I: Data Resi & Pelapor */}
            <div className="space-y-2 font-sans text-xs">
              <h3 className="font-bold uppercase tracking-wider text-slate-900 border-b border-slate-300 pb-1">
                I. IDENTITAS RESI & PELAPORAN
              </h3>
              <table className="w-full text-left text-xs border border-slate-300">
                <tbody>
                  <tr className="border-b border-slate-200">
                    <td className="p-2 bg-slate-50 font-bold w-1/4">Nomor Resi (AWB)</td>
                    <td className="p-2 font-mono font-bold text-orange-600 w-1/4">{claim.resiNumber}</td>
                    <td className="p-2 bg-slate-50 font-bold w-1/4">Kode Tiket Laporan</td>
                    <td className="p-2 font-mono w-1/4">{claim.ticketCode}</td>
                  </tr>
                  <tr className="border-b border-slate-200">
                    <td className="p-2 bg-slate-50 font-bold">Pelapor (Kurir/Staf)</td>
                    <td className="p-2">{claim.reporter?.name || '-'} ({claim.reporter?.role || 'Kurir Lapangan'})</td>
                    <td className="p-2 bg-slate-50 font-bold">Lokasi Penemuan</td>
                    <td className="p-2 font-semibold text-rose-700">{claim.discoveryLocation || 'Gudang Pondok Aren Tangsel'}</td>
                  </tr>
                  <tr className="border-b border-slate-200">
                    <td className="p-2 bg-slate-50 font-bold">Nama Pengirim</td>
                    <td className="p-2">{claim.senderInfo?.name || '-'} ({claim.senderInfo?.city || '-'})</td>
                    <td className="p-2 bg-slate-50 font-bold">Nama Penerima</td>
                    <td className="p-2">{claim.receiverInfo?.name || '-'} ({claim.receiverInfo?.city || '-'})</td>
                  </tr>
                  <tr className="border-b border-slate-200">
                    <td className="p-2 bg-slate-50 font-bold">Layanan & Berat</td>
                    <td className="p-2">{claim.packageInfo?.serviceType || 'REGULER'} / {claim.packageInfo?.weightKg || 1} Kg</td>
                    <td className="p-2 bg-slate-50 font-bold">Status Asuransi</td>
                    <td className="p-2 font-semibold text-emerald-700">
                      {claim.packageInfo?.insured ? 'Berasuransi Resmi' : 'Non-Asuransi'}
                    </td>
                  </tr>
                  <tr>
                    <td className="p-2 bg-slate-50 font-bold">Deskripsi Barang</td>
                    <td className="p-2 font-semibold" colSpan={3}>{claim.packageInfo?.itemDescription || '-'}</td>
                  </tr>
                </tbody>
              </table>
            </div>

            {/* Section II: Kondisi Fisik Kerusakan */}
            <div className="space-y-2 font-sans text-xs">
              <h3 className="font-bold uppercase tracking-wider text-slate-900 border-b border-slate-300 pb-1">
                II. KONDISI FISIK KERUSAKAN
              </h3>
              <table className="w-full text-left text-xs border border-slate-300">
                <tbody>
                  <tr className="border-b border-slate-200">
                    <td className="p-2 bg-slate-50 font-bold w-1/3">Jenis Kerusakan Fisik</td>
                    <td className="p-2 font-bold text-rose-700" colSpan={2}>{claim.damageDetails?.damageType || '-'}</td>
                  </tr>
                  <tr className="border-b border-slate-200">
                    <td className="p-2 bg-slate-50 font-bold">Tingkat Keparahan</td>
                    <td className="p-2" colSpan={2}>{claim.damageDetails?.severity || 'Rusak Berat'}</td>
                  </tr>
                  <tr>
                    <td className="p-2 bg-slate-50 font-bold">Kronologi Penemuan</td>
                    <td className="p-2 italic text-slate-700" colSpan={2}>
                      "{claim.damageDetails?.chronology || '-'}"
                    </td>
                  </tr>
                </tbody>
              </table>

              {/* Lampiran Foto Fisik Kerusakan */}
              {claim.damageDetails?.photos && claim.damageDetails.photos.length > 0 && (
                <div className="pt-2">
                  <p className="font-bold text-[11px] text-slate-900 mb-1.5 font-sans">
                    Lampiran Dokumentasi Foto Fisik Paket & Kerusakan:
                  </p>
                  <div className="grid grid-cols-2 sm:grid-cols-3 gap-2">
                    {claim.damageDetails.photos.map((photo, i) => (
                      <div key={i} className="border border-slate-300 rounded-lg p-1 bg-slate-50 text-center">
                        <img 
                          src={photo.url} 
                          alt={photo.label} 
                          className="w-full h-28 object-cover rounded"
                        />
                        <p className="text-[10px] text-slate-600 mt-1 truncate font-sans">
                          {photo.label}
                        </p>
                      </div>
                    ))}
                  </div>
                </div>
              )}
            </div>

            {/* Section III: Keputusan Admin */}
            <div className="space-y-2 font-sans text-xs">
              <h3 className="font-bold uppercase tracking-wider text-slate-900 border-b border-slate-300 pb-1">
                III. KEPUTUSAN VERIFIKASI ADMIN LOGISTIK
              </h3>
              <div className="bg-slate-50 p-3 rounded-lg border border-slate-200 space-y-1.5">
                <div className="flex justify-between">
                  <span className="text-slate-600">Status Keputusan:</span>
                  <span className="font-bold uppercase text-orange-600">{claim.status}</span>
                </div>
                <div className="flex justify-between border-t border-slate-200 pt-1">
                  <span className="text-slate-900 font-bold">Nominal Ganti Rugi Disetujui:</span>
                  <span className="font-extrabold font-mono text-sm text-emerald-800">
                    Rp {Number(claim.adminReview?.approvedAmount || claim.damageDetails?.claimedAmount || 0).toLocaleString('id-ID')}
                  </span>
                </div>
                {claim.adminReview?.notes && (
                  <div className="text-[11px] text-slate-600 pt-1 border-t border-slate-200">
                    Catatan Admin: <em>"{claim.adminReview.notes}"</em>
                  </div>
                )}
              </div>
            </div>

            {/* Formal Signature Columns */}
            <div className="pt-6 font-sans">
              <div className="grid grid-cols-3 gap-4 text-center text-xs">
                <div>
                  <p className="text-slate-600 text-[10px]">Pelapor (Kurir / Staf Lapangan),</p>
                  <div className="h-16 flex items-end justify-center">
                    <span className="text-[10px] text-slate-400 font-mono">(Telah Terverifikasi)</span>
                  </div>
                  <p className="font-bold underline text-slate-900">{claim.reporter?.name || 'Kurir Lapangan'}</p>
                  <p className="text-[10px] text-slate-500">{claim.reporter?.role || 'Kurir First Logistics'}</p>
                </div>

                <div>
                  <p className="text-slate-600 text-[10px]">Petugas Admin Logistik,</p>
                  <div className="h-16 flex items-end justify-center">
                    <span className="text-[10px] text-slate-400 font-mono">Digital Signature</span>
                  </div>
                  <p className="font-bold underline text-slate-900">{claim.adminReview?.reviewedBy || 'Admin Klaim'}</p>
                  <p className="text-[10px] text-slate-500">Staf Klaim & Asuransi</p>
                </div>

                <div>
                  <p className="text-slate-600 text-[10px]">Supervisor Gudang Pondok Aren,</p>
                  <div className="h-16 flex items-end justify-center">
                    <span className="text-[10px] text-slate-400 font-mono">Digital Signature</span>
                  </div>
                  <p className="font-bold underline text-slate-900">Ir. Bambang Hartono, M.M.</p>
                  <p className="text-[10px] text-slate-500">Head of Warehouse Operations</p>
                </div>
              </div>
            </div>
          </div>
        ) : printDocument?.type !== 'MONTHLY_REPORT' ? (
          <div className="py-12 text-center text-slate-500">
            Tidak ada data klaim yang dipilih untuk dicetak.
          </div>
        ) : null}

        {/* ======================================================== */}
        {/* TYPE 2: REKAPITULASI LAPORAN BULANAN                     */}
        {/* ======================================================== */}
        {printDocument?.type === 'MONTHLY_REPORT' && (
          <div className="space-y-6 font-sans">
            {/* Kop Surat */}
            <div className="border-b-2 border-slate-900 pb-4 flex items-center justify-between">
              <div className="flex items-center space-x-4">
                <img 
                  src="/logo.png" 
                  alt="First Logistics Logo" 
                  className="w-16 h-16 object-contain"
                />
                <div>
                  <h1 className="text-xl font-black tracking-tight text-slate-950 uppercase italic">
                    PT FIRST LOGISTIK INDONESIA
                  </h1>
                  <p className="text-[11px] text-slate-600 leading-tight">
                    Laporan Eksekutif Manajemen Klaim Kerusakan & Asuransi Paket Logistik<br />
                    Gudang Pusat: Jl. Camat Pd. Aren No.25, Pd. Pucung, Kec. Pd. Aren, Kota Tangerang Selatan, Banten 15229
                  </p>
                </div>
              </div>
              <div className="text-right text-xs">
                <span className="font-bold text-slate-900 block">PERIODE LAPORAN:</span>
                <span className="font-bold text-orange-600 font-mono text-sm">{selectedMonth} (November 2026)</span>
              </div>
            </div>

            <div className="text-center py-2">
              <h2 className="text-lg font-black uppercase tracking-wider underline text-slate-950">
                LAPORAN REKAPITULASI DATA KERUSAKAN PAKET
              </h2>
              <p className="text-xs text-slate-600">
                Dokumentasi Riwayat Penyelesaian Laporan Barang Rusak Kurir & Karyawan
              </p>
            </div>

            {/* Summary KPI Grid */}
            <div className="grid grid-cols-4 gap-3 text-xs">
              <div className="bg-slate-50 p-3 rounded-lg border border-slate-200">
                <span className="text-slate-500 block text-[10px]">Total Laporan Masuk</span>
                <strong className="text-base text-slate-900">{claims.length} Kasus</strong>
              </div>
              <div className="bg-emerald-50 p-3 rounded-lg border border-emerald-200">
                <span className="text-emerald-700 block text-[10px]">Laporan Disetujui</span>
                <strong className="text-base text-emerald-800">
                  {claims.filter(c => c.status === 'SELESAI' || c.status === 'DISETUJUI').length} Kasus
                </strong>
              </div>
              <div className="bg-rose-50 p-3 rounded-lg border border-rose-200">
                <span className="text-rose-700 block text-[10px]">Laporan Ditolak</span>
                <strong className="text-base text-rose-800">
                  {claims.filter(c => c.status === 'DITOLAK').length} Kasus
                </strong>
              </div>
              <div className="bg-blue-50 p-3 rounded-lg border border-blue-200">
                <span className="text-blue-700 block text-[10px]">Total Kompensasi Dibayarkan</span>
                <strong className="text-sm font-mono text-blue-900">
                  Rp {claims.filter(c => c.status === 'SELESAI').reduce((s, c) => s + (c.adminReview?.approvedAmount || 0), 0).toLocaleString('id-ID')}
                </strong>
              </div>
            </div>

            {/* Data Table */}
            <div className="border border-slate-300 rounded-lg overflow-hidden">
              <table className="w-full text-left text-[11px]">
                <thead className="bg-slate-100 font-bold uppercase border-b border-slate-300">
                  <tr>
                    <th className="p-2">No. Resi & Tiket</th>
                    <th className="p-2">Pelapor (Kurir)</th>
                    <th className="p-2">Lokasi Penemuan</th>
                    <th className="p-2">Deskripsi Barang Rusak</th>
                    <th className="p-2">Ganti Rugi</th>
                    <th className="p-2">Status</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-200">
                  {claims.length === 0 ? (
                    <tr>
                      <td colSpan={6} className="p-4 text-center text-slate-400">
                        Belum ada data klaim di database Supabase untuk periode ini.
                      </td>
                    </tr>
                  ) : (
                    claims.map((c) => (
                      <tr key={c.id}>
                        <td className="p-2 font-mono font-bold">
                          {c.resiNumber}
                          <span className="block text-[10px] text-slate-400 font-sans">{c.ticketCode}</span>
                        </td>
                        <td className="p-2">
                          {c.reporter?.name || '-'}
                          <span className="block text-[10px] text-slate-500">{c.reporter?.role || 'Kurir'}</span>
                        </td>
                        <td className="p-2">
                          {c.discoveryLocation || '-'}
                        </td>
                        <td className="p-2">
                          {c.packageInfo?.itemDescription || '-'}
                          <span className="block text-[10px] text-rose-600 font-semibold">{c.damageDetails?.damageType || '-'}</span>
                        </td>
                        <td className="p-2 font-mono font-bold text-emerald-700">
                          {c.adminReview?.approvedAmount ? `Rp ${Number(c.adminReview.approvedAmount).toLocaleString('id-ID')}` : '-'}
                        </td>
                        <td className="p-2">
                          <span className="px-2 py-0.5 rounded text-[10px] font-bold bg-slate-100 border border-slate-300">
                            {c.status}
                          </span>
                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>

            {/* Sign-off */}
            <div className="pt-8 flex justify-end">
              <div className="text-center text-xs w-64 space-y-1">
                <p className="text-slate-600">Tangerang Selatan, {new Date().toLocaleDateString('id-ID', { day: 'numeric', month: 'long', year: 'numeric' })}</p>
                <p className="font-semibold text-slate-800">Mengetahui & Mengesahkan,</p>
                <div className="h-16 flex items-end justify-center">
                  <span className="text-[10px] text-slate-400 font-mono">(Tanda Tangan & Cap Sah)</span>
                </div>
                <p className="font-bold underline text-slate-900 text-sm">Ir. Bambang Hartono, M.M.</p>
                <p className="text-[11px] text-slate-500">Head of Operations Gudang Pondok Aren</p>
              </div>
            </div>
          </div>
        )}
        </div>
      </div>
    </div>
  );
};
