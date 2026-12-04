-- ==============================================================================
-- SISTEM INFORMASI PENGELOLAAN DATA KLAIM KERUSAKAN PAKET (PT FIRST LOGISTIK)
-- SUPABASE DATABASE SCHEMA & PRIVILEGES
-- Jalankan skrip SQL ini di Supabase Dashboard -> SQL Editor -> New Query -> Run
-- ==============================================================================

-- 1. Buat Tabel Klaim (jika belum ada)
CREATE TABLE IF NOT EXISTS public.claims (
    id TEXT PRIMARY KEY,
    ticket_code TEXT UNIQUE NOT NULL,
    resi_number TEXT NOT NULL,
    created_at TIMESTAMPTZ DEFAULT TIMEZONE('utc'::TEXT, NOW()) NOT NULL,
    
    -- Identitas Pelapor (Kurir / Karyawan / Publik)
    claimant_name TEXT NOT NULL,
    claimant_role TEXT DEFAULT 'Kurir Lapangan',
    claimant_phone TEXT,
    claimant_email TEXT,
    claimant_identity_number TEXT,
    
    -- Informasi Pengirim & Lokasi Penemuan
    sender_name TEXT DEFAULT '-',
    sender_city TEXT DEFAULT 'Jakarta',
    sender_hub_origin TEXT DEFAULT 'Gudang Pondok Aren Tangsel',
    sender_address TEXT,
    
    -- Informasi Penerima
    receiver_name TEXT DEFAULT '-',
    receiver_city TEXT DEFAULT 'Tangerang Selatan',
    receiver_hub_destination TEXT,
    receiver_address TEXT,
    
    -- Informasi Paket Kiriman
    service_type TEXT DEFAULT 'REGULER',
    category TEXT DEFAULT 'Barang Umum',
    item_description TEXT NOT NULL,
    weight_kg NUMERIC DEFAULT 1.0,
    insured BOOLEAN DEFAULT FALSE,
    item_value NUMERIC DEFAULT 0,
    
    -- Rincian Kerusakan
    damage_type TEXT NOT NULL,
    severity TEXT DEFAULT 'Rusak Berat',
    chronology TEXT NOT NULL,
    claimed_amount NUMERIC DEFAULT 0,
    photos JSONB DEFAULT '[]'::JSONB,
    
    -- Rekening Pengembalian Dana
    bank_name TEXT DEFAULT '-',
    account_number TEXT DEFAULT '-',
    account_holder TEXT DEFAULT '-',
    
    -- Status Penanganan
    status TEXT DEFAULT 'MENUNGGU_VERIFIKASI', -- 'MENUNGGU_VERIFIKASI', 'SEDANG_DIPROSES', 'DISETUJUI', 'SELESAI', 'DITOLAK'
    
    -- Catatan Admin & Timeline
    cs_review JSONB DEFAULT NULL,
    manager_approval JSONB DEFAULT NULL,
    settlement JSONB DEFAULT NULL,
    timeline JSONB DEFAULT '[]'::JSONB
);

-- 2. Index Pencarian Cepat
CREATE INDEX IF NOT EXISTS idx_claims_resi ON public.claims(resi_number);
CREATE INDEX IF NOT EXISTS idx_claims_ticket ON public.claims(ticket_code);
CREATE INDEX IF NOT EXISTS idx_claims_status ON public.claims(status);

-- 3. Berikan Hak Akses (Privileges) ke role anon dan authenticated
GRANT ALL ON TABLE public.claims TO anon, authenticated, service_role;
GRANT ALL ON ALL SEQUENCES IN SCHEMA public TO anon, authenticated, service_role;

-- 4. Aktifkan dan Konfigurasi Row Level Security (RLS)
ALTER TABLE public.claims ENABLE ROW LEVEL SECURITY;

DROP POLICY IF EXISTS "Public can view all claims" ON public.claims;
CREATE POLICY "Public can view all claims" 
ON public.claims FOR SELECT 
TO public, anon, authenticated
USING (true);

DROP POLICY IF EXISTS "Public can insert new claims" ON public.claims;
CREATE POLICY "Public can insert new claims" 
ON public.claims FOR INSERT 
TO public, anon, authenticated
WITH CHECK (true);

DROP POLICY IF EXISTS "Public can update claim status" ON public.claims;
CREATE POLICY "Public can update claim status" 
ON public.claims FOR UPDATE 
TO public, anon, authenticated
USING (true)
WITH CHECK (true);

DROP POLICY IF EXISTS "Public can delete claims" ON public.claims;
CREATE POLICY "Public can delete claims" 
ON public.claims FOR DELETE 
TO public, anon, authenticated
USING (true);

-- Selesai!
