import React, { useState } from 'react';
import { useApp } from '../context/AppContext';
import {
  ShieldCheck,
  Search,
  FilePlus2,
  LayoutDashboard,
  FileText,
  Truck,
  MapPin,
  Lock,
  LogOut,
  UserCheck,
  RotateCcw,
  Menu,
  X,
  Home,
  ChevronRight,
  Database
} from 'lucide-react';

export const Navbar = () => {
  const {
    activeTab,
    setActiveTab,
    claims,
    refreshClaimsFromSupabase,
    isAdminLoggedIn,
    adminUser,
    logoutAdmin,
    setIsLoginModalOpen
  } = useApp();

  const [isMobileMenuOpen, setIsMobileMenuOpen] = useState(false);

  const pendingAdmin = claims.filter(
    c => c.status === 'MENUNGGU_VERIFIKASI' || c.status === 'VERIFIKASI_BERKAS'
  ).length;

  const navigateTo = (tab) => {
    setActiveTab(tab);
    setIsMobileMenuOpen(false);
  };

  return (
    <header className="bg-slate-900 text-white sticky top-0 z-40 shadow-xl border-b border-slate-800 no-print">
      {/* Top Banner: Warehouse Address & Operating Info */}
      <div className="bg-slate-950 border-b border-slate-800/80 px-3 sm:px-6 py-1.5 text-xs">
        <div className="max-w-7xl mx-auto flex items-center justify-between gap-2">
          {/* Warehouse Address Badge */}
          <div className="flex items-center space-x-2 text-slate-300 min-w-0">
            <span className="flex items-center space-x-1 text-orange-400 bg-orange-950/60 border border-orange-500/30 px-2 py-0.5 rounded-lg text-[10px] sm:text-[11px] font-semibold truncate">
              <MapPin className="w-3 h-3 flex-shrink-0 text-orange-500" />
              <span className="truncate max-w-[200px] sm:max-w-md lg:max-w-xl">
                Gudang: Jl. Camat Pd. Aren No.25, Pd. Pucung, Kec. Pd. Aren, Kota Tangerang Selatan
              </span>
            </span>
          </div>

          {/* Operating hours & refresh */}
          <div className="flex items-center space-x-2 text-slate-400 text-[11px] flex-shrink-0">
            <span className="hidden md:inline text-slate-400 text-[10px]">
              24 Jam Operasional
            </span>
            <button
              onClick={refreshClaimsFromSupabase}
              title="Perbarui data laporan dari Supabase"
              className="px-2 py-0.5 bg-slate-900 hover:bg-slate-800 text-slate-300 hover:text-white rounded-md border border-slate-800 flex items-center space-x-1 transition text-[10px] sm:text-[11px]"
            >
              <RotateCcw className="w-2.5 h-2.5 sm:w-3 sm:h-3 text-orange-400" />
              <span className="hidden sm:inline">Refresh Data</span>
            </button>
          </div>
        </div>
      </div>

      {/* Main Navigation Bar */}
      <div className="max-w-7xl mx-auto px-3 sm:px-6">
        <div className="flex items-center justify-between h-14 sm:h-20">
          {/* Logo Brand with Real Image */}
          <div
            onClick={() => navigateTo('home')}
            className="flex items-center space-x-2 sm:space-x-3 cursor-pointer group flex-shrink-0"
          >
            <div className="bg-white p-1 rounded-xl shadow-md border border-slate-700/80 group-hover:scale-105 transition-transform">
              <img
                src="/logo.png"
                alt="First Logistics Logo"
                className="w-8 h-8 sm:w-11 sm:h-11 object-contain rounded-lg"
              />
            </div>
            <div>
              <div className="flex items-center space-x-1">
                <span className="font-black text-base sm:text-xl tracking-tight text-white italic">FIRST</span>
                <span className="font-extrabold text-base sm:text-xl tracking-tight text-orange-500 italic">LOGISTICS</span>
              </div>
              <p className="text-[10px] sm:text-[11px] text-slate-400 font-medium tracking-tight leading-none hidden sm:block">
                Sistem Informasi Pengelolaan Klaim Kerusakan Paket
              </p>
            </div>
          </div>

          {/* Desktop Navigation Links */}
          <nav className="hidden lg:flex items-center space-x-1">
            <button
              onClick={() => navigateTo('home')}
              className={`px-3.5 py-2 rounded-xl text-sm font-semibold transition ${activeTab === 'home'
                ? 'bg-orange-600 text-white shadow-md shadow-orange-600/30'
                : 'text-slate-300 hover:text-white hover:bg-slate-800'
                }`}
            >
              Beranda
            </button>

            <button
              onClick={() => navigateTo('track')}
              className={`px-3.5 py-2 rounded-xl text-sm font-semibold transition flex items-center space-x-1.5 ${activeTab === 'track'
                ? 'bg-orange-600 text-white shadow-md shadow-orange-600/30'
                : 'text-slate-300 hover:text-white hover:bg-slate-800'
                }`}
            >
              <Search className="w-4 h-4" />
              <span>Cek Resi</span>
            </button>

            <button
              onClick={() => navigateTo('report-damage')}
              className={`px-3.5 py-2 rounded-xl text-sm font-semibold transition flex items-center space-x-1.5 ${activeTab === 'report-damage'
                ? 'bg-orange-600 text-white shadow-md shadow-orange-600/30'
                : 'text-orange-400 hover:text-white hover:bg-slate-800'
                }`}
            >
              <FilePlus2 className="w-4 h-4" />
              <span>Lapor Barang Rusak</span>
            </button>

            {/* Menu Admin: Visible if logged in */}
            {isAdminLoggedIn && (
              <>
                <button
                  onClick={() => navigateTo('dashboard')}
                  className={`px-3.5 py-2 rounded-xl text-sm font-semibold transition flex items-center space-x-1.5 ${activeTab === 'dashboard'
                    ? 'bg-orange-600 text-white shadow-md shadow-orange-600/30'
                    : 'text-slate-300 hover:text-white hover:bg-slate-800'
                    }`}
                >
                  <LayoutDashboard className="w-4 h-4" />
                  <span>Kelola Klaim</span>
                  {pendingAdmin > 0 && (
                    <span className="bg-orange-500 text-slate-950 text-[10px] px-1.5 py-0.5 rounded-full font-black">
                      {pendingAdmin}
                    </span>
                  )}
                </button>

                <button
                  onClick={() => navigateTo('reports')}
                  className={`px-3.5 py-2 rounded-xl text-sm font-semibold transition flex items-center space-x-1.5 ${activeTab === 'reports'
                    ? 'bg-orange-600 text-white shadow-md shadow-orange-600/30'
                    : 'text-slate-300 hover:text-white hover:bg-slate-800'
                    }`}
                >
                  <FileText className="w-4 h-4" />
                  <span>Laporan & BAKB</span>
                </button>
              </>
            )}
          </nav>

          {/* Right Action Bar */}
          <div className="flex items-center space-x-1.5 sm:space-x-3">
            {/* If Admin is NOT logged in: Show "Login Admin" button */}
            {!isAdminLoggedIn ? (
              <button
                onClick={() => setIsLoginModalOpen(true)}
                className="bg-slate-800 hover:bg-slate-700 text-orange-400 hover:text-orange-300 border border-orange-500/40 px-2.5 py-1.5 sm:px-3.5 sm:py-2 rounded-xl text-xs sm:text-sm font-bold transition flex items-center space-x-1.5 shadow-md"
              >
                <Lock className="w-3.5 h-3.5 sm:w-4 sm:h-4 text-orange-500" />
                <span className="hidden xs:inline">Login Admin</span>
                <span className="xs:hidden">Login</span>
              </button>
            ) : (
              /* If Admin is logged in: Show Admin User Badge & Logout Button */
              <div className="flex items-center space-x-1 sm:space-x-2">
                <button
                  onClick={() => navigateTo('dashboard')}
                  className="flex items-center space-x-1.5 bg-slate-800 hover:bg-slate-750 border border-slate-700 rounded-xl px-2.5 py-1.5 sm:px-3 sm:py-2 text-xs transition"
                  title="Buka Dashboard Admin"
                >
                  <span className="w-2 h-2 rounded-full bg-emerald-400 animate-pulse"></span>
                  <div className="text-left hidden sm:block">
                    <span className="text-white font-bold block leading-none text-xs">
                      {adminUser?.name || 'Admin'}
                    </span>
                    <span className="text-[10px] text-emerald-400 font-medium leading-none">
                      Online
                    </span>
                  </div>
                </button>

                <button
                  onClick={logoutAdmin}
                  title="Keluar / Logout Admin"
                  className="bg-rose-950/60 hover:bg-rose-900 text-rose-300 border border-rose-500/30 p-2 sm:px-2.5 sm:py-2 rounded-xl text-xs font-semibold transition flex items-center space-x-1"
                >
                  <LogOut className="w-3.5 h-3.5" />
                  <span className="hidden sm:inline">Logout</span>
                </button>
              </div>
            )}

            {/* Quick Courier Action CTA */}
            <button
              onClick={() => navigateTo('report-damage')}
              className="bg-orange-600 hover:bg-orange-500 text-white font-bold px-2.5 py-1.5 sm:px-4 sm:py-2 rounded-xl text-xs sm:text-sm shadow-lg shadow-orange-600/30 transition flex items-center space-x-1"
            >
              <Truck className="w-3.5 h-3.5 sm:w-4 sm:h-4" />
              <span className="hidden sm:inline">Lapor Kerusakan</span>
              <span className="sm:hidden">Lapor</span>
            </button>

            {/* Mobile Hamburger Toggle Button (lg:hidden) */}
            <button
              onClick={() => setIsMobileMenuOpen(!isMobileMenuOpen)}
              className="p-2 rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-300 hover:text-white border border-slate-700 lg:hidden transition flex items-center justify-center"
              aria-label="Buka Menu Navigasi"
            >
              {isMobileMenuOpen ? <X className="w-5 h-5 text-orange-400" /> : <Menu className="w-5 h-5" />}
            </button>
          </div>
        </div>
      </div>

      {/* MOBILE SLIDE-OVER MENU DRAWER (lg:hidden) */}
      {isMobileMenuOpen && (
        <div className="fixed inset-0 z-50 lg:hidden animate-fade-in no-print">
          {/* Backdrop */}
          <div 
            className="fixed inset-0 bg-slate-950/80 backdrop-blur-sm"
            onClick={() => setIsMobileMenuOpen(false)}
          />

          {/* Drawer Content */}
          <div className="fixed top-0 right-0 bottom-0 w-[82vw] max-w-sm bg-slate-900 border-l border-slate-800 shadow-2xl flex flex-col justify-between p-5 overflow-y-auto animate-scale-up">
            <div className="space-y-6">
              {/* Drawer Header */}
              <div className="flex items-center justify-between border-b border-slate-800 pb-4">
                <div className="flex items-center space-x-2.5">
                  <div className="bg-white p-1 rounded-xl shadow-md border border-slate-700">
                    <img src="/logo.png" alt="Logo" className="w-8 h-8 object-contain" />
                  </div>
                  <div>
                    <div className="font-black text-sm tracking-tight text-white italic">
                      FIRST <span className="text-orange-500">LOGISTICS</span>
                    </div>
                    <span className="text-[10px] text-slate-400">Menu Navigasi Mobile</span>
                  </div>
                </div>

                <button
                  onClick={() => setIsMobileMenuOpen(false)}
                  className="p-1.5 rounded-xl bg-slate-800 text-slate-400 hover:text-white"
                >
                  <X className="w-5 h-5" />
                </button>
              </div>

              {/* User Identity / Role Banner */}
              <div className="p-3.5 rounded-2xl bg-slate-950 border border-slate-800">
                {isAdminLoggedIn ? (
                  <div className="flex items-center justify-between">
                    <div>
                      <div className="flex items-center space-x-1.5 text-xs font-bold text-white">
                        <ShieldCheck className="w-4 h-4 text-emerald-400" />
                        <span>{adminUser?.name || 'Admin Logistik'}</span>
                      </div>
                      <span className="text-[10px] text-emerald-400">Status: Online (Admin Aktif)</span>
                    </div>
                    <button
                      onClick={() => {
                        logoutAdmin();
                        setIsMobileMenuOpen(false);
                      }}
                      className="text-[11px] text-rose-400 hover:text-rose-300 font-bold bg-rose-950/50 px-2 py-1 rounded-lg border border-rose-500/30"
                    >
                      Logout
                    </button>
                  </div>
                ) : (
                  <div className="flex items-center justify-between">
                    <div>
                      <span className="text-xs font-bold text-slate-200 block">Mode Publik / Kurir</span>
                      <span className="text-[10px] text-slate-400">Akses pelaporan paket</span>
                    </div>
                    <button
                      onClick={() => {
                        setIsMobileMenuOpen(false);
                        setIsLoginModalOpen(true);
                      }}
                      className="bg-orange-600 hover:bg-orange-500 text-white font-bold text-xs px-2.5 py-1 rounded-lg shadow"
                    >
                      Login Admin
                    </button>
                  </div>
                )}
              </div>

              {/* Navigation Links */}
              <nav className="space-y-1.5 text-sm">
                <button
                  onClick={() => navigateTo('home')}
                  className={`w-full flex items-center justify-between p-3 rounded-2xl transition font-bold ${
                    activeTab === 'home'
                      ? 'bg-orange-600 text-white shadow-md'
                      : 'text-slate-300 hover:bg-slate-800 hover:text-white'
                  }`}
                >
                  <div className="flex items-center space-x-3">
                    <Home className="w-4 h-4" />
                    <span>Beranda Utama</span>
                  </div>
                  <ChevronRight className="w-4 h-4 opacity-50" />
                </button>

                <button
                  onClick={() => navigateTo('track')}
                  className={`w-full flex items-center justify-between p-3 rounded-2xl transition font-bold ${
                    activeTab === 'track'
                      ? 'bg-orange-600 text-white shadow-md'
                      : 'text-slate-300 hover:bg-slate-800 hover:text-white'
                  }`}
                >
                  <div className="flex items-center space-x-3">
                    <Search className="w-4 h-4" />
                    <span>Cek Resi & Status Klaim</span>
                  </div>
                  <ChevronRight className="w-4 h-4 opacity-50" />
                </button>

                <button
                  onClick={() => navigateTo('report-damage')}
                  className={`w-full flex items-center justify-between p-3 rounded-2xl transition font-bold ${
                    activeTab === 'report-damage'
                      ? 'bg-orange-600 text-white shadow-md'
                      : 'text-orange-400 hover:bg-slate-800 hover:text-white'
                  }`}
                >
                  <div className="flex items-center space-x-3">
                    <Truck className="w-4 h-4" />
                    <span>Lapor Barang Rusak (Kurir)</span>
                  </div>
                  <ChevronRight className="w-4 h-4 opacity-50" />
                </button>

                {/* Admin Exclusive Tabs */}
                {isAdminLoggedIn ? (
                  <>
                    <button
                      onClick={() => navigateTo('dashboard')}
                      className={`w-full flex items-center justify-between p-3 rounded-2xl transition font-bold ${
                        activeTab === 'dashboard'
                          ? 'bg-orange-600 text-white shadow-md'
                          : 'text-slate-300 hover:bg-slate-800 hover:text-white'
                      }`}
                    >
                      <div className="flex items-center space-x-3">
                        <LayoutDashboard className="w-4 h-4 text-orange-400" />
                        <span>Kelola Klaim</span>
                      </div>
                      <div className="flex items-center space-x-1.5">
                        {pendingAdmin > 0 && (
                          <span className="bg-orange-500 text-slate-950 text-[10px] px-2 py-0.5 rounded-full font-black">
                            {pendingAdmin} Baru
                          </span>
                        )}
                        <ChevronRight className="w-4 h-4 opacity-50" />
                      </div>
                    </button>

                    <button
                      onClick={() => navigateTo('reports')}
                      className={`w-full flex items-center justify-between p-3 rounded-2xl transition font-bold ${
                        activeTab === 'reports'
                          ? 'bg-orange-600 text-white shadow-md'
                          : 'text-slate-300 hover:bg-slate-800 hover:text-white'
                      }`}
                    >
                      <div className="flex items-center space-x-3">
                        <FileText className="w-4 h-4 text-emerald-400" />
                        <span>Laporan Rekapitulasi & BAKB</span>
                      </div>
                      <ChevronRight className="w-4 h-4 opacity-50" />
                    </button>
                  </>
                ) : (
                  <div className="pt-2">
                    <button
                      onClick={() => {
                        setIsMobileMenuOpen(false);
                        setIsLoginModalOpen(true);
                      }}
                      className="w-full p-3 rounded-2xl bg-slate-950 border border-orange-500/30 text-orange-400 font-bold flex items-center justify-between text-xs"
                    >
                      <div className="flex items-center space-x-2.5">
                        <Lock className="w-4 h-4" />
                        <span>Login Admin Logistik</span>
                      </div>
                      <ChevronRight className="w-4 h-4 opacity-50" />
                    </button>
                  </div>
                )}
              </nav>
            </div>

            {/* Drawer Bottom Info */}
            <div className="pt-6 border-t border-slate-800 space-y-3">
              <div className="text-[11px] text-slate-400 space-y-1">
                <div className="flex items-start space-x-1.5 text-slate-300">
                  <MapPin className="w-3.5 h-3.5 text-orange-400 flex-shrink-0 mt-0.5" />
                  <span>Jl. Camat Pd. Aren No.25, Pd. Pucung, Kec. Pd. Aren, Kota Tangerang Selatan</span>
                </div>
                <div className="flex items-center space-x-1.5 text-emerald-400 pt-1">
                  <Database className="w-3.5 h-3.5" />
                  <span>Database Supabase: Terhubung Live</span>
                </div>
              </div>

              <button
                onClick={() => {
                  refreshClaimsFromSupabase();
                  setIsMobileMenuOpen(false);
                }}
                className="w-full py-2 bg-slate-800 hover:bg-slate-700 text-slate-300 rounded-xl text-xs font-semibold flex items-center justify-center space-x-1.5 transition"
              >
                <RotateCcw className="w-3.5 h-3.5 text-orange-400" />
                <span>Perbarui Data Real-Time</span>
              </button>
            </div>
          </div>
        </div>
      )}
    </header>
  );
};
