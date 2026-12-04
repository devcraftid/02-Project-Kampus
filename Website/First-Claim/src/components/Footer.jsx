import React from 'react';
import { Shield, CheckCircle2, Truck, MapPin, Phone, Mail, Clock } from 'lucide-react';
import { useApp } from '../context/AppContext';

export const Footer = () => {
  const { setActiveTab, isAdminLoggedIn, setIsLoginModalOpen } = useApp();

  return (
    <footer className="bg-slate-950 text-slate-400 text-sm border-t border-slate-800 no-print mt-auto">
      <div className="max-w-7xl mx-auto px-4 pt-10 pb-28 sm:pb-12 sm:px-6">
        <div className="grid grid-cols-1 md:grid-cols-4 gap-8 mb-8">
          {/* Brand Info with Real Logo */}
          <div className="space-y-4 md:col-span-2">
            <div className="flex items-center space-x-3">
              <div className="bg-white p-1 rounded-xl shadow border border-slate-700/80">
                <img 
                  src="/logo.png" 
                  alt="First Logistics Logo" 
                  className="w-10 h-10 object-contain rounded-lg"
                />
              </div>
              <div>
                <span className="font-black text-white text-lg tracking-tight italic">FIRST </span>
                <span className="font-extrabold text-orange-500 text-lg tracking-tight italic">LOGISTICS</span>
                <p className="text-[11px] text-slate-400 font-medium">PT First Logistik Indonesia</p>
              </div>
            </div>
            <p className="text-slate-400 text-xs leading-relaxed max-w-md">
              Sistem Informasi Pengelolaan Data Klaim & Kerusakan Paket. Menghubungkan kurir lapangan dengan tim admin secara terpusat untuk penanganan kerusakan paket yang transparan dan akurat.
            </p>
            <div className="flex flex-wrap items-center gap-4 text-xs text-slate-300">
              <span className="flex items-center space-x-1">
                <Truck className="w-4 h-4 text-orange-400" />
                <span>Pelaporan Lapangan Cepat</span>
              </span>
              <span className="flex items-center space-x-1">
                <Shield className="w-4 h-4 text-blue-400" />
                <span>Verifikasi Admin Terintegrasi</span>
              </span>
            </div>
          </div>

          {/* Quick Links */}
          <div>
            <h4 className="text-white font-bold mb-3 text-sm">Navigasi Sistem</h4>
            <ul className="space-y-2 text-xs">
              <li>
                <button onClick={() => setActiveTab('home')} className="hover:text-orange-400 transition">
                  Beranda Portal
                </button>
              </li>
              <li>
                <button onClick={() => setActiveTab('track')} className="hover:text-orange-400 transition">
                  Cek Status Laporan Resi
                </button>
              </li>
              <li>
                <button onClick={() => setActiveTab('report-damage')} className="hover:text-orange-400 transition">
                  Lapor Barang Rusak (Kurir)
                </button>
              </li>
              <li>
                <button 
                  onClick={() => {
                    if (isAdminLoggedIn) {
                      setActiveTab('dashboard');
                    } else {
                      setIsLoginModalOpen(true);
                    }
                  }} 
                  className="hover:text-orange-400 transition flex items-center space-x-1"
                >
                  <span>Panel Kelola Klaim (Admin)</span>
                </button>
              </li>
              <li>
                <button 
                  onClick={() => {
                    if (isAdminLoggedIn) {
                      setActiveTab('reports');
                    } else {
                      setIsLoginModalOpen(true);
                    }
                  }} 
                  className="hover:text-orange-400 transition"
                >
                  Laporan & Cetak BAKB
                </button>
              </li>
              {!isAdminLoggedIn && (
                <li>
                  <button 
                    onClick={() => setIsLoginModalOpen(true)} 
                    className="text-orange-400 font-bold hover:text-orange-300 transition"
                  >
                    🔒 Login Admin Logistik
                  </button>
                </li>
              )}
            </ul>
          </div>

          {/* Official Warehouse Location & Contact */}
          <div>
            <h4 className="text-white font-bold mb-3 text-sm flex items-center space-x-1.5">
              <MapPin className="w-4 h-4 text-orange-400" />
              <span>Gudang Operasional</span>
            </h4>
            <div className="bg-slate-900/90 p-3.5 rounded-xl border border-slate-800 text-xs space-y-2 text-slate-300">
              <p className="font-semibold text-white">Gudang Pondok Aren Tangsel</p>
              <p className="text-slate-400 text-[11px] leading-relaxed">
                Jl. Camat Pd. Aren No.25, Pd. Pucung, Kec. Pd. Aren, Kota Tangerang Selatan, Banten 15229
              </p>
              <div className="pt-2 border-t border-slate-800 space-y-1 text-[11px] text-slate-400">
                <div className="flex items-center space-x-1.5">
                  <Phone className="w-3.5 h-3.5 text-orange-400" />
                  <span className="font-mono text-slate-300">(021) 7890-1234</span>
                </div>
                <div className="flex items-center space-x-1.5">
                  <Clock className="w-3.5 h-3.5 text-orange-400" />
                  <span>Operasional: 24 Jam Non-Stop</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div className="pt-6 border-t border-slate-800/80 flex flex-col md:flex-row items-center justify-between text-xs text-slate-500">
          <p>© {new Date().getFullYear()} PT First Logistik Indonesia. Hak Cipta Dilindungi.</p>
          <p className="mt-2 md:mt-0">
            Gudang: Pondok Aren, Kota Tangerang Selatan, Banten
          </p>
        </div>
      </div>
    </footer>
  );
};
