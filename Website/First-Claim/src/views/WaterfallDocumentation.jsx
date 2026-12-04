import React from 'react';
import { WATERFALL_STAGES, BLACKBOX_TEST_CASES, ROLES } from '../data/initialData';
import { 
  BookOpen, 
  CheckCircle2, 
  Layers, 
  Code2, 
  Database, 
  ShieldCheck, 
  TrendingUp, 
  AlertCircle,
  FileText,
  Users,
  GitBranch,
  Cpu,
  Award
} from 'lucide-react';
import { useApp } from '../context/AppContext';

export const WaterfallDocumentation = () => {
  const { setActiveTab } = useApp();

  return (
    <div className="max-w-6xl mx-auto px-4 sm:px-6 py-10 space-y-12">
      {/* Skripsi Title Hero Banner */}
      <div className="bg-gradient-to-br from-slate-900 via-blue-950 to-indigo-950 text-white rounded-3xl p-8 sm:p-12 shadow-2xl border border-blue-800/40 relative overflow-hidden">
        <div className="max-w-3xl space-y-4 relative z-10">
          <div className="inline-flex items-center space-x-2 bg-amber-500/20 text-amber-300 border border-amber-500/40 px-3.5 py-1.5 rounded-full text-xs font-bold">
            <Award className="w-4 h-4 text-amber-400" />
            <span>Dokumentasi Metodologi Penelitian Skripsi</span>
          </div>

          <h1 className="text-2xl sm:text-4xl font-black tracking-tight leading-snug">
            “Pengembangan Sistem Informasi Pengelolaan Data Klaim Kerusakan Paket Berbasis Web Menggunakan Metode Waterfall pada PT First Logistik”
          </h1>

          <p className="text-slate-300 text-sm leading-relaxed">
            Halaman ini disusun khusus untuk keperluan presentasi dan sidang skripsi, memuat penjelasan komprehensif mengenai penerapan model <strong>Classic Waterfall SDLC</strong> (Analisis, Desain, Implementasi, Pengujian, dan Pemeliharaan) dalam memecahkan permasalahan pengelolaan klaim kerusakan kargo logistik.
          </p>

          <div className="pt-2 flex flex-wrap gap-3">
            <button
              onClick={() => setActiveTab('dashboard')}
              className="bg-amber-500 hover:bg-amber-400 text-slate-950 font-bold px-5 py-2.5 rounded-xl text-xs transition shadow-lg flex items-center space-x-2"
            >
              <span>Uji Coba Sistem Aplikasi</span>
            </button>
            <button
              onClick={() => setActiveTab('reports')}
              className="bg-slate-800 hover:bg-slate-700 text-white font-medium px-4 py-2.5 rounded-xl text-xs border border-slate-700 transition"
            >
              Pratinjau Dokumen Berita Acara (BAKB)
            </button>
          </div>
        </div>
      </div>

      {/* Comparison: Sistem Lama vs Sistem Baru */}
      <section className="space-y-6">
        <div className="text-center space-y-2">
          <span className="text-blue-600 font-bold text-xs uppercase tracking-wider">
            Latar Belakang Masalah & Manfaat
          </span>
          <h2 className="text-2xl font-black text-slate-900">
            Komparasi Sistem Sebelum & Sesudah Implementasi
          </h2>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
          {/* Sistem Lama */}
          <div className="bg-rose-50/60 border border-rose-200 rounded-2xl p-6 space-y-4">
            <div className="flex items-center space-x-2 text-rose-800 font-bold text-sm">
              <AlertCircle className="w-5 h-5 text-rose-600" />
              <span>Sistem Lama (Manual WhatsApp / Formulir Kertas)</span>
            </div>
            <ul className="space-y-2.5 text-xs text-slate-700">
              <li className="flex items-start space-x-2">
                <span className="text-rose-500 font-bold">✗</span>
                <span><strong>Pengajuan Klaim Tercecer:</strong> Pelanggan melapor lewat chat WhatsApp CS atau email, sering kali terlewat atau tidak tercatat di buku agenda kantor cabang.</span>
              </li>
              <li className="flex items-start space-x-2">
                <span className="text-rose-500 font-bold">✗</span>
                <span><strong>Tidak Ada Pelacakan Real-time:</strong> Pelanggan harus terus menanyakan status klaim ke CS secara berulang-ulang tanpa kejelasan durasi.</span>
              </li>
              <li className="flex items-start space-x-2">
                <span className="text-rose-500 font-bold">✗</span>
                <span><strong>Penyusunan BAKB Manual:</strong> Berita Acara Kerusakan Barang dibuat menggunakan lembar cetak fisik yang rawan hilang dan lambat ditandatangani antar cabang.</span>
              </li>
              <li className="flex items-start space-x-2">
                <span className="text-rose-500 font-bold">✗</span>
                <span><strong>Waktu Resolusi Lambat:</strong> Proses klaim memakan waktu 14 hingga 21 hari kerja karena birokrasi persetujuan dokumen fisik yang berjenjang.</span>
              </li>
            </ul>
          </div>

          {/* Sistem Baru */}
          <div className="bg-emerald-50/70 border border-emerald-200 rounded-2xl p-6 space-y-4">
            <div className="flex items-center space-x-2 text-emerald-800 font-bold text-sm">
              <CheckCircle2 className="w-5 h-5 text-emerald-600" />
              <span>Sistem Informasi Baru Berbasis Web (PT First Logistik)</span>
            </div>
            <ul className="space-y-2.5 text-xs text-slate-700">
              <li className="flex items-start space-x-2">
                <span className="text-emerald-600 font-bold">✓</span>
                <span><strong>Portal Mandiri Terpusat:</strong> Pelanggan mengisi formulir digital dengan validasi format resi dan bukti video unboxing secara terstruktur.</span>
              </li>
              <li className="flex items-start space-x-2">
                <span className="text-emerald-600 font-bold">✓</span>
                <span><strong>Pelacakan Resi Transparan:</strong> Pelanggan dapat memantau setiap tahapan secara realtime menggunakan nomor resi atau kode tiket pengajuan.</span>
              </li>
              <li className="flex items-start space-x-2">
                <span className="text-emerald-600 font-bold">✓</span>
                <span><strong>Auto-Generate BAKB Resmi:</strong> Berita Acara Kerusakan Barang diterbitkan otomatis oleh sistem dan siap dicetak/diekspor dengan kop surat sah.</span>
              </li>
              <li className="flex items-start space-x-2">
                <span className="text-emerald-600 font-bold">✓</span>
                <span><strong>SLA Terkontrol Cepat:</strong> Proses verifikasi hingga pencairan dana selesai dalam waktu 1-3 hari kerja dengan approval terintegrasi.</span>
              </li>
            </ul>
          </div>
        </div>
      </section>

      {/* 5 Tahapan Waterfall SDLC */}
      <section className="space-y-6">
        <div className="text-center space-y-2">
          <span className="text-blue-600 font-bold text-xs uppercase tracking-wider">
            Software Development Life Cycle (SDLC)
          </span>
          <h2 className="text-2xl font-black text-slate-900">
            Penerapan 5 Tahapan Model Waterfall
          </h2>
          <p className="text-slate-600 text-xs max-w-xl mx-auto">
            Metode Waterfall dipilih karena alur bisnis klaim logistik bersifat sekuensial dan membutuhkan kepatuhan regulasi ketat (verifikasi dokumen harus selesai sebelum investigasi dilakukan, dan investigasi harus tuntas sebelum manajer memberikan approval ganti rugi).
          </p>
        </div>

        <div className="space-y-4">
          {WATERFALL_STAGES.map((st, index) => (
            <div key={index} className="bg-white border border-slate-200 rounded-2xl p-6 shadow-sm space-y-4 hover:border-blue-300 transition">
              <div className="flex items-start justify-between">
                <div className="flex items-center space-x-3">
                  <div className="w-9 h-9 rounded-xl bg-blue-600 text-white font-black flex items-center justify-center text-sm">
                    {index + 1}
                  </div>
                  <div>
                    <h3 className="font-bold text-slate-900 text-base">{st.phase}</h3>
                    <p className="text-xs text-slate-500 mt-0.5">{st.goal}</p>
                  </div>
                </div>
              </div>

              <div className="grid grid-cols-1 md:grid-cols-2 gap-4 pt-2 border-t border-slate-100 text-xs">
                <div>
                  <span className="font-bold text-slate-800 block mb-1">Aktivitas Utama yang Dilakukan:</span>
                  <ul className="space-y-1 list-disc list-inside text-slate-600">
                    {st.activities.map((act, i) => (
                      <li key={i}>{act}</li>
                    ))}
                  </ul>
                </div>

                <div>
                  <span className="font-bold text-slate-800 block mb-1">Luaran (Deliverables / Hasil Kerja):</span>
                  <ul className="space-y-1 text-slate-600">
                    {st.deliverables.map((del, i) => (
                      <li key={i} className="flex items-center space-x-1.5">
                        <CheckCircle2 className="w-3.5 h-3.5 text-blue-600 flex-shrink-0" />
                        <span>{del}</span>
                      </li>
                    ))}
                  </ul>
                </div>
              </div>
            </div>
          ))}
        </div>
      </section>

      {/* Multi-Aktor & Use Case Structure */}
      <section className="space-y-6">
        <div className="text-center space-y-2">
          <span className="text-blue-600 font-bold text-xs uppercase tracking-wider">
            Hak Akses & Batasan Pengguna
          </span>
          <h2 className="text-2xl font-black text-slate-900">
            Matriks 4 Aktor Sistem Informasi
          </h2>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
          <div className="bg-white p-5 rounded-2xl border border-slate-200 space-y-3">
            <div className="w-10 h-10 rounded-xl bg-emerald-100 text-emerald-800 flex items-center justify-center font-bold">
              👤
            </div>
            <h4 className="font-bold text-slate-900 text-sm">Pelanggan (Customer)</h4>
            <p className="text-xs text-slate-600 leading-relaxed">
              Mendaftarkan pengajuan klaim kerusakan baru, mengunggah foto kemasan & video unboxing, memantau status resi realtime, serta mengunduh BAKB resmi.
            </p>
          </div>

          <div className="bg-white p-5 rounded-2xl border border-slate-200 space-y-3">
            <div className="w-10 h-10 rounded-xl bg-blue-100 text-blue-800 flex items-center justify-center font-bold">
              🎧
            </div>
            <h4 className="font-bold text-slate-900 text-sm">Customer Service (CS)</h4>
            <p className="text-xs text-slate-600 leading-relaxed">
              Memvalidasi kelengkapan berkas fisik, mengecek masa kedaluwarsa klaim (SLA 3x24 jam), menyetujui berkas untuk investigasi atau menolak jika syarat tidak sesuai.
            </p>
          </div>

          <div className="bg-white p-5 rounded-2xl border border-slate-200 space-y-3">
            <div className="w-10 h-10 rounded-xl bg-amber-100 text-amber-800 flex items-center justify-center font-bold">
              🔍
            </div>
            <h4 className="font-bold text-slate-900 text-sm">Investigator Hub</h4>
            <p className="text-xs text-slate-600 leading-relaxed">
              Menganalisis rekaman CCTV dan serah terima antar hub transit, menentukan titik kerusakan, memeriksa standar bubble wrap/packing, serta merekomendasikan % ganti rugi.
            </p>
          </div>

          <div className="bg-white p-5 rounded-2xl border border-slate-200 space-y-3">
            <div className="w-10 h-10 rounded-xl bg-purple-100 text-purple-800 flex items-center justify-center font-bold">
              👔
            </div>
            <h4 className="font-bold text-slate-900 text-sm">Manajer Operasional</h4>
            <p className="text-xs text-slate-600 leading-relaxed">
              Memberikan persetujuan akhir (Approval) atas nominal ganti rugi, menerbitkan disposisi pencairan dana ke divisi keuangan, serta mencetak laporan rekapitulasi.
            </p>
          </div>
        </div>
      </section>

      {/* Black Box Testing Matrix */}
      <section className="space-y-6">
        <div className="text-center space-y-2">
          <span className="text-blue-600 font-bold text-xs uppercase tracking-wider">
            Pengujian Perangkat Lunak
          </span>
          <h2 className="text-2xl font-black text-slate-900">
            Hasil Pengujian Black Box Testing
          </h2>
          <p className="text-slate-600 text-xs max-w-lg mx-auto">
            Seluruh fungsi utama telah diuji menggunakan skenario input-output untuk memastikan fungsionalitas aplikasi berjalan 100% sesuai kebutuhan.
          </p>
        </div>

        <div className="bg-white rounded-2xl border border-slate-200 overflow-hidden shadow-sm">
          <div className="overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead className="bg-slate-100 font-bold uppercase text-slate-700 border-b border-slate-200">
                <tr>
                  <th className="p-3 w-16">Kode</th>
                  <th className="p-3">Fitur yang Diuji</th>
                  <th className="p-3">Skenario Pengujian</th>
                  <th className="p-3">Hasil yang Diharapkan</th>
                  <th className="p-3 text-center w-24">Hasil</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-200 text-slate-600">
                {BLACKBOX_TEST_CASES.map((tc) => (
                  <tr key={tc.id} className="hover:bg-slate-50">
                    <td className="p-3 font-mono font-bold text-blue-700">{tc.id}</td>
                    <td className="p-3 font-semibold text-slate-900">{tc.feature}</td>
                    <td className="p-3">{tc.scenario}</td>
                    <td className="p-3">{tc.expected}</td>
                    <td className="p-3 text-center">
                      <span className="inline-flex items-center space-x-1 px-2.5 py-1 rounded-full text-[10px] font-bold bg-emerald-100 text-emerald-800">
                        <CheckCircle2 className="w-3 h-3 text-emerald-600" />
                        <span>{tc.status}</span>
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </section>
    </div>
  );
};
