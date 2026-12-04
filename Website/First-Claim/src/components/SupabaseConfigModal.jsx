import React, { useState, useEffect } from 'react';
import { 
  getStoredCredentials, 
  saveSupabaseCredentials, 
  testConnection, 
  clearSupabaseCredentials 
} from '../lib/supabase';
import { useApp } from '../context/AppContext';
import { 
  Database, 
  CheckCircle2, 
  AlertCircle, 
  X, 
  Copy, 
  RefreshCw, 
  Server,
  Key,
  ShieldCheck
} from 'lucide-react';

export const SupabaseConfigModal = ({ isOpen, onClose }) => {
  const { showToast, refreshClaimsFromSupabase } = useApp();
  const [url, setUrl] = useState('');
  const [anonKey, setAnonKey] = useState('');
  const [testing, setTesting] = useState(false);
  const [testResult, setTestResult] = useState(null);
  const [copiedSql, setCopiedSql] = useState(false);

  useEffect(() => {
    if (isOpen) {
      const creds = getStoredCredentials();
      setUrl(creds.url);
      setAnonKey(creds.anonKey);
      setTestResult(null);
    }
  }, [isOpen]);

  if (!isOpen) return null;

  const handleSaveAndTest = async () => {
    if (!url || !anonKey) {
      setTestResult({
        success: false,
        message: 'Mohon isi Project URL dan Anon Key Supabase Anda.'
      });
      return;
    }

    saveSupabaseCredentials(url, anonKey);
    setTesting(true);
    setTestResult(null);

    const result = await testConnection();
    setTesting(false);
    setTestResult(result);

    if (result.success) {
      showToast('Koneksi ke Supabase berhasil! Mengambil data real...', 'success');
      if (refreshClaimsFromSupabase) {
        refreshClaimsFromSupabase();
      }
    }
  };

  const handleClear = () => {
    clearSupabaseCredentials();
    setUrl('');
    setAnonKey('');
    setTestResult(null);
    showToast('Konfigurasi Supabase telah dibersihkan.', 'info');
  };

  const copySqlSchema = () => {
    const sqlText = `-- Jalankan di Supabase Dashboard -> SQL Editor -> Run
CREATE TABLE IF NOT EXISTS public.claims (
    id TEXT PRIMARY KEY,
    ticket_code TEXT UNIQUE NOT NULL,
    resi_number TEXT NOT NULL,
    created_at TIMESTAMPTZ DEFAULT TIMEZONE('utc'::TEXT, NOW()) NOT NULL,
    claimant_name TEXT NOT NULL,
    claimant_role TEXT DEFAULT 'Kurir Lapangan',
    claimant_phone TEXT,
    claimant_email TEXT,
    claimant_identity_number TEXT,
    sender_name TEXT DEFAULT '-',
    sender_city TEXT DEFAULT 'Jakarta',
    sender_hub_origin TEXT DEFAULT 'Gudang Pondok Aren Tangsel',
    sender_address TEXT,
    receiver_name TEXT DEFAULT '-',
    receiver_city TEXT DEFAULT 'Tangerang Selatan',
    receiver_hub_destination TEXT,
    receiver_address TEXT,
    service_type TEXT DEFAULT 'REGULER',
    category TEXT DEFAULT 'Barang Umum',
    item_description TEXT NOT NULL,
    weight_kg NUMERIC DEFAULT 1.0,
    insured BOOLEAN DEFAULT FALSE,
    item_value NUMERIC DEFAULT 0,
    damage_type TEXT NOT NULL,
    severity TEXT DEFAULT 'Rusak Berat',
    chronology TEXT NOT NULL,
    claimed_amount NUMERIC DEFAULT 0,
    photos JSONB DEFAULT '[]'::JSONB,
    bank_name TEXT DEFAULT '-',
    account_number TEXT DEFAULT '-',
    account_holder TEXT DEFAULT '-',
    status TEXT DEFAULT 'MENUNGGU_VERIFIKASI',
    cs_review JSONB DEFAULT NULL,
    manager_approval JSONB DEFAULT NULL,
    settlement JSONB DEFAULT NULL,
    timeline JSONB DEFAULT '[]'::JSONB
);

-- Index Pencarian Cepat
CREATE INDEX IF NOT EXISTS idx_claims_resi ON public.claims(resi_number);
CREATE INDEX IF NOT EXISTS idx_claims_ticket ON public.claims(ticket_code);

-- Berikan Izin Akses ke role anon dan authenticated
GRANT ALL ON TABLE public.claims TO anon, authenticated, service_role;
GRANT ALL ON ALL SEQUENCES IN SCHEMA public TO anon, authenticated, service_role;

-- Aktifkan RLS dengan kebijakan publik
ALTER TABLE public.claims ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Public can view all claims" ON public.claims;
CREATE POLICY "Public can view all claims" ON public.claims FOR SELECT TO public, anon, authenticated USING (true);

DROP POLICY IF EXISTS "Public can insert new claims" ON public.claims;
CREATE POLICY "Public can insert new claims" ON public.claims FOR INSERT TO public, anon, authenticated WITH CHECK (true);

DROP POLICY IF EXISTS "Public can update claim status" ON public.claims;
CREATE POLICY "Public can update claim status" ON public.claims FOR UPDATE TO public, anon, authenticated USING (true) WITH CHECK (true);

DROP POLICY IF EXISTS "Public can delete claims" ON public.claims;
CREATE POLICY "Public can delete claims" ON public.claims FOR DELETE TO public, anon, authenticated USING (true);
`;

    navigator.clipboard.writeText(sqlText);
    setCopiedSql(true);
    showToast('Script SQL berhasil disalin ke clipboard!', 'success');
    setTimeout(() => setCopiedSql(false), 3000);
  };

  return (
    <div className="fixed inset-0 z-50 bg-slate-950/75 backdrop-blur-sm flex items-center justify-center p-4 overflow-y-auto no-print">
      <div className="bg-white rounded-2xl shadow-2xl border border-slate-200 w-full max-w-2xl overflow-hidden animate-scale-up text-slate-800">
        {/* Header */}
        <div className="bg-gradient-to-r from-slate-950 via-slate-900 to-slate-950 text-white p-5 flex items-center justify-between border-b border-orange-500/30">
          <div className="flex items-center space-x-3">
            <div className="w-10 h-10 rounded-xl bg-orange-500/20 border border-orange-400/40 flex items-center justify-center text-orange-400">
              <Database className="w-5 h-5" />
            </div>
            <div>
              <h3 className="font-extrabold text-base text-white flex items-center space-x-2">
                <span>Konfigurasi Supabase First Logistics</span>
              </h3>
              <p className="text-xs text-slate-300">
                Hubungkan aplikasi dengan database PostgreSQL Supabase Anda secara real-time
              </p>
            </div>
          </div>
          <button
            onClick={onClose}
            className="p-1.5 rounded-lg bg-slate-800 hover:bg-slate-700 text-slate-300 hover:text-white transition"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Body */}
        <div className="p-6 space-y-6 text-xs max-h-[75vh] overflow-y-auto">
          {/* Quick Notice */}
          <div className="bg-orange-50 border border-orange-200 rounded-xl p-4 space-y-2 text-orange-950">
            <div className="flex items-center space-x-2 font-bold text-orange-900">
              <ShieldCheck className="w-4 h-4 text-orange-600" />
              <span>Koneksi Database PostgreSQL Supabase</span>
            </div>
            <p className="text-slate-700 leading-relaxed">
              Semua data laporan kurir, foto bukti, dan status persetujuan admin disimpan langsung ke tabel <strong>public.claims</strong> pada database Supabase Anda.
            </p>
          </div>

          {/* Form Credentials */}
          <div className="space-y-4">
            <div>
              <label className="block font-bold text-slate-700 mb-1 flex items-center justify-between">
                <span>Supabase Project URL:</span>
              </label>
              <div className="relative">
                <Server className="w-4 h-4 text-slate-400 absolute left-3 top-1/2 -translate-y-1/2" />
                <input
                  type="text"
                  value={url}
                  onChange={(e) => setUrl(e.target.value)}
                  placeholder="https://your-project-id.supabase.co"
                  className="w-full pl-9 pr-3 py-2.5 bg-slate-50 border border-slate-300 rounded-xl text-xs font-mono focus:bg-white focus:ring-2 focus:ring-orange-500"
                />
              </div>
            </div>

            <div>
              <label className="block font-bold text-slate-700 mb-1 flex items-center justify-between">
                <span>Supabase Anon Public API Key:</span>
              </label>
              <div className="relative">
                <Key className="w-4 h-4 text-slate-400 absolute left-3 top-1/2 -translate-y-1/2" />
                <input
                  type="password"
                  value={anonKey}
                  onChange={(e) => setAnonKey(e.target.value)}
                  placeholder="eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
                  className="w-full pl-9 pr-3 py-2.5 bg-slate-50 border border-slate-300 rounded-xl text-xs font-mono focus:bg-white focus:ring-2 focus:ring-orange-500"
                />
              </div>
            </div>
          </div>

          {/* Test Connection Feedback */}
          {testResult && (
            <div className={`p-4 rounded-xl border flex items-start space-x-3 ${testResult.success ? 'bg-emerald-50 border-emerald-300 text-emerald-900' : 'bg-rose-50 border-rose-300 text-rose-900'}`}>
              {testResult.success ? (
                <CheckCircle2 className="w-5 h-5 text-emerald-600 flex-shrink-0 mt-0.5" />
              ) : (
                <AlertCircle className="w-5 h-5 text-rose-600 flex-shrink-0 mt-0.5" />
              )}
              <div>
                <strong className="block font-bold text-xs">
                  {testResult.success ? 'Koneksi Berhasil!' : 'Perlu Penyesuaian Izin Database (RLS)'}
                </strong>
                <p className="text-xs mt-0.5 leading-relaxed">{testResult.message}</p>
              </div>
            </div>
          )}

          {/* SQL Schema Step */}
          <div className="bg-slate-900 text-slate-200 rounded-xl p-4 space-y-3">
            <div className="flex items-center justify-between">
              <span className="font-bold text-white flex items-center space-x-1.5">
                <Database className="w-4 h-4 text-orange-400" />
                <span>Skrip SQL Tabel & Izin Akses (claims)</span>
              </span>
              <button
                type="button"
                onClick={copySqlSchema}
                className="bg-orange-600 hover:bg-orange-500 text-white font-bold px-3 py-1.5 rounded-lg text-xs flex items-center space-x-1 transition shadow shadow-orange-600/30"
              >
                <Copy className="w-3.5 h-3.5" />
                <span>{copiedSql ? '✓ Tersalin!' : 'Salin Skrip SQL'}</span>
              </button>
            </div>
            <p className="text-[11px] text-slate-400 leading-relaxed">
              Jika muncul pesan <em>"permission denied for table claims"</em>, klik <strong>"Salin Skrip SQL"</strong> di atas, buka menu <strong>SQL Editor</strong> di dashboard Supabase Anda, tempel (*paste*), lalu klik <strong>Run</strong> untuk mengaktifkan izin tabel bagi role `anon`.
            </p>
          </div>
        </div>

        {/* Footer */}
        <div className="bg-slate-50 p-4 border-t border-slate-200 flex items-center justify-between">
          <button
            type="button"
            onClick={handleClear}
            className="text-slate-500 hover:text-rose-600 text-xs font-medium transition"
          >
            Hapus Konfigurasi
          </button>

          <div className="flex items-center space-x-2">
            <button
              type="button"
              onClick={onClose}
              className="px-4 py-2 border border-slate-300 rounded-xl text-xs font-semibold text-slate-700 hover:bg-slate-100 transition"
            >
              Tutup
            </button>
            <button
              type="button"
              disabled={testing}
              onClick={handleSaveAndTest}
              className="bg-orange-600 hover:bg-orange-500 disabled:opacity-50 text-white px-5 py-2 rounded-xl text-xs font-bold transition flex items-center space-x-1.5 shadow shadow-orange-600/25"
            >
              {testing ? (
                <>
                  <RefreshCw className="w-3.5 h-3.5 animate-spin" />
                  <span>Menguji Koneksi...</span>
                </>
              ) : (
                <>
                  <CheckCircle2 className="w-3.5 h-3.5" />
                  <span>Simpan & Sambungkan</span>
                </>
              )}
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};
