import React from 'react';
import { AppProvider, useApp } from './context/AppContext';
import { Navbar } from './components/Navbar';
import { Footer } from './components/Footer';
import { Toast } from './components/Toast';
import { MobileBottomNav } from './components/MobileBottomNav';
import { AdminLoginModal } from './components/AdminLoginModal';
import { SupabaseConfigModal } from './components/SupabaseConfigModal';
import { PublicLanding } from './views/PublicLanding';
import { PublicTracking } from './views/PublicTracking';
import { CustomerClaimForm } from './views/CustomerClaimForm';
import { DashboardView } from './views/DashboardView';
import { ReportsView } from './views/ReportsView';
import { ClaimDetailModal } from './views/ClaimDetailModal';
import { PrintDocumentView } from './views/PrintDocumentView';
import { Shield, Lock, ArrowRight } from 'lucide-react';

const AdminGate = () => {
  const { setIsLoginModalOpen, setActiveTab } = useApp();

  return (
    <div className="min-h-[70vh] flex items-center justify-center p-3 sm:p-4">
      <div className="bg-white border border-slate-200 shadow-xl rounded-2xl sm:rounded-3xl p-5 sm:p-8 max-w-lg w-full text-center space-y-4 sm:space-y-5 animate-scale-up">
        <div className="w-16 h-16 bg-orange-100 rounded-2xl flex items-center justify-center mx-auto text-orange-600 border border-orange-200 shadow-inner">
          <Lock className="w-8 h-8" />
        </div>

        <div>
          <span className="inline-block bg-orange-100 text-orange-800 text-xs font-black uppercase px-3 py-1 rounded-full mb-2">
            Akses Terbatas
          </span>
          <h2 className="text-xl sm:text-2xl font-black text-slate-900 tracking-tight">
            Login Admin Logistik Diperlukan
          </h2>
          <p className="text-xs sm:text-sm text-slate-600 mt-2 leading-relaxed">
            Halaman ini khusus untuk Staff & Admin Operasional Logistik PT First Logistik Gudang Pondok Aren guna verifikasi investigasi fisik, penetapan ganti rugi, dan pencetakan Berita Acara Kerusakan Barang (BAKB).
          </p>
        </div>

        <div className="pt-2 space-y-3">
          <button
            onClick={() => setIsLoginModalOpen(true)}
            className="w-full bg-orange-600 hover:bg-orange-500 text-white font-bold py-3 px-6 rounded-xl shadow-lg shadow-orange-600/30 transition flex items-center justify-center space-x-2 text-sm"
          >
            <Shield className="w-4 h-4" />
            <span>Login Sebagai Admin Sekarang</span>
            <ArrowRight className="w-4 h-4 ml-1" />
          </button>

          <button
            onClick={() => setActiveTab('home')}
            className="w-full bg-slate-100 hover:bg-slate-200 text-slate-700 font-semibold py-2.5 px-4 rounded-xl text-xs transition"
          >
            Kembali ke Beranda Publik
          </button>
        </div>
      </div>
    </div>
  );
};

const MainContent = () => {
  const { activeTab, printDocument, isAdminLoggedIn } = useApp();

  // If currently in print document preview mode
  if (printDocument) {
    return (
      <main className="flex-1 pb-24 lg:pb-0">
        <PrintDocumentView />
      </main>
    );
  }

  return (
    <main className="flex-1 pb-24 lg:pb-0">
      {activeTab === 'home' && <PublicLanding />}
      {activeTab === 'track' && <PublicTracking />}
      {(activeTab === 'report-damage' || activeTab === 'submit-claim') && <CustomerClaimForm />}
      {activeTab === 'dashboard' && (isAdminLoggedIn ? <DashboardView /> : <AdminGate />)}
      {activeTab === 'reports' && (isAdminLoggedIn ? <ReportsView /> : <AdminGate />)}
    </main>
  );
};

const AppShell = () => {
  const { 
    isConfigModalOpen, 
    setIsConfigModalOpen,
    isLoginModalOpen,
    setIsLoginModalOpen
  } = useApp();

  return (
    <div className="min-h-screen flex flex-col bg-slate-50 text-slate-800 antialiased font-sans">
      <Navbar />
      <MainContent />
      <ClaimDetailModal />
      <AdminLoginModal
        isOpen={isLoginModalOpen}
        onClose={() => setIsLoginModalOpen(false)}
      />
      <SupabaseConfigModal 
        isOpen={isConfigModalOpen} 
        onClose={() => setIsConfigModalOpen(false)} 
      />
      <Toast />
      <Footer />
      <MobileBottomNav />
    </div>
  );
};

export default function App() {
  return (
    <AppProvider>
      <AppShell />
    </AppProvider>
  );
}
