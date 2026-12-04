import React from 'react';
import { useApp } from '../context/AppContext';
import { 
  Home, 
  Search, 
  Truck, 
  ShieldCheck, 
  Lock, 
  LayoutDashboard, 
  FileText,
  Plus
} from 'lucide-react';

export const MobileBottomNav = () => {
  const {
    activeTab,
    setActiveTab,
    currentRole,
    setCurrentRole,
    isAdminLoggedIn,
    setIsLoginModalOpen,
    claims
  } = useApp();

  const pendingCount = claims.filter(
    c => c.status === 'MENUNGGU_VERIFIKASI' || c.status === 'VERIFIKASI_BERKAS'
  ).length;

  const handleAdminDashboardClick = () => {
    if (!isAdminLoggedIn) {
      setIsLoginModalOpen(true);
    } else {
      setCurrentRole('ADMIN');
      setActiveTab('dashboard');
    }
  };

  const handleLaporClick = () => {
    setCurrentRole('PUBLIC');
    setActiveTab('report-damage');
  };

  return (
    <nav className="fixed bottom-0 left-0 right-0 z-40 bg-slate-950/95 backdrop-blur-lg border-t border-slate-800 text-slate-400 lg:hidden no-print shadow-[0_-4px_24px_rgba(0,0,0,0.5)]">
      {/* Dynamic Grid: 5 columns if Admin is logged in, 4 columns for Public */}
      <div className={`grid ${isAdminLoggedIn ? 'grid-cols-5' : 'grid-cols-4'} items-center h-16 px-1 max-w-lg mx-auto`}>
        {/* 1. Beranda */}
        <button
          onClick={() => setActiveTab('home')}
          className={`flex flex-col items-center justify-center h-full transition py-1 relative ${
            activeTab === 'home' 
              ? 'text-orange-500 font-bold' 
              : 'text-slate-400 hover:text-slate-200'
          }`}
        >
          {activeTab === 'home' && (
            <span className="absolute top-0 w-8 h-1 bg-orange-500 rounded-full" />
          )}
          <Home className="w-5 h-5 mb-0.5" />
          <span className="text-[10px] leading-tight">Beranda</span>
        </button>

        {/* 2. Cek Resi */}
        <button
          onClick={() => setActiveTab('track')}
          className={`flex flex-col items-center justify-center h-full transition py-1 relative ${
            activeTab === 'track' 
              ? 'text-orange-500 font-bold' 
              : 'text-slate-400 hover:text-slate-200'
          }`}
        >
          {activeTab === 'track' && (
            <span className="absolute top-0 w-8 h-1 bg-orange-500 rounded-full" />
          )}
          <Search className="w-5 h-5 mb-0.5" />
          <span className="text-[10px] leading-tight">Cek Resi</span>
        </button>

        {/* 3. Lapor Rusak (Center Elevated Touch Target) */}
        <button
          onClick={handleLaporClick}
          className="flex flex-col items-center justify-center h-full transition py-1 relative group"
        >
          <div className={`-mt-5 p-3 rounded-2xl transition shadow-lg flex items-center justify-center ${
            activeTab === 'report-damage' || activeTab === 'submit-claim'
              ? 'bg-gradient-to-tr from-orange-600 to-amber-500 text-white shadow-orange-600/50 ring-4 ring-slate-950 scale-105' 
              : 'bg-gradient-to-tr from-orange-600 to-amber-600 text-white shadow-orange-600/30 ring-4 ring-slate-950 group-hover:scale-105'
          }`}>
            <Truck className="w-5 h-5 text-white" />
          </div>
          <span className={`text-[10px] leading-tight mt-1 font-bold ${
            activeTab === 'report-damage' || activeTab === 'submit-claim' 
              ? 'text-orange-400' 
              : 'text-orange-300'
          }`}>
            Lapor Rusak
          </span>
        </button>

        {/* 4. Kelola Klaim (Admin Dashboard) or Login Admin */}
        <button
          onClick={handleAdminDashboardClick}
          className={`flex flex-col items-center justify-center h-full transition py-1 relative ${
            activeTab === 'dashboard' 
              ? 'text-orange-500 font-bold' 
              : 'text-slate-400 hover:text-slate-200'
          }`}
        >
          {activeTab === 'dashboard' && (
            <span className="absolute top-0 w-8 h-1 bg-orange-500 rounded-full" />
          )}
          <div className="relative">
            {isAdminLoggedIn ? (
              <LayoutDashboard className="w-5 h-5 mb-0.5 text-emerald-400" />
            ) : (
              <Lock className="w-5 h-5 mb-0.5 text-slate-400" />
            )}
            {pendingCount > 0 && isAdminLoggedIn && (
              <span className="absolute -top-1.5 -right-2.5 bg-orange-500 text-slate-950 font-black text-[9px] w-4 h-4 rounded-full flex items-center justify-center shadow animate-pulse">
                {pendingCount}
              </span>
            )}
          </div>
          <span className="text-[10px] leading-tight">
            {isAdminLoggedIn ? 'Kelola' : 'Login Admin'}
          </span>
        </button>

        {/* 5. Laporan & BAKB (Only shown when Admin is logged in) */}
        {isAdminLoggedIn && (
          <button
            onClick={() => {
              setCurrentRole('ADMIN');
              setActiveTab('reports');
            }}
            className={`flex flex-col items-center justify-center h-full transition py-1 relative ${
              activeTab === 'reports' 
                ? 'text-orange-500 font-bold' 
                : 'text-slate-400 hover:text-slate-200'
            }`}
          >
            {activeTab === 'reports' && (
              <span className="absolute top-0 w-8 h-1 bg-orange-500 rounded-full" />
            )}
            <FileText className="w-5 h-5 mb-0.5 text-slate-300" />
            <span className="text-[10px] leading-tight">BAKB</span>
          </button>
        )}
      </div>
    </nav>
  );
};
