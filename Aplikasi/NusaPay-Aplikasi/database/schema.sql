-- ==========================================
-- NUSAPAY SUPABASE POSTGRESQL SCHEMA
-- Eksekusi kode ini di Supabase SQL Editor
-- ==========================================

-- 1. Create Custom Types
CREATE TYPE kyc_tier_enum AS ENUM ('UNVERIFIED', 'TIER_1', 'TIER_2');
CREATE TYPE transaction_type_enum AS ENUM ('DEPOSIT', 'WITHDRAW', 'TRANSFER', 'EXCHANGE', 'FEE_CHARGE');
CREATE TYPE transaction_status_enum AS ENUM ('PENDING', 'COMPLETED', 'FAILED');

-- 2. Create Users Table
CREATE TABLE public.users (
    id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    full_name VARCHAR(100) NOT NULL,
    phone_number VARCHAR(20) UNIQUE NOT NULL,
    pin_hash TEXT NOT NULL,
    kyc_tier kyc_tier_enum DEFAULT 'UNVERIFIED',
    is_suspended BOOLEAN DEFAULT false,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

-- Index for fast lookup by phone number (for P2P Transfer)
CREATE INDEX idx_users_phone ON public.users(phone_number);

-- 3. Create Currencies Table
CREATE TABLE public.currencies (
    code CHAR(3) PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    symbol VARCHAR(5) NOT NULL,
    decimals INT DEFAULT 2 CHECK (decimals >= 0),
    spread_margin DECIMAL(5,4) DEFAULT 0.0,
    is_active BOOLEAN DEFAULT true
);

-- Insert Default Currencies
INSERT INTO public.currencies (code, name, symbol, decimals, spread_margin) VALUES
('IDR', 'Indonesian Rupiah', 'Rp', 0, 0.0),
('USD', 'US Dollar', '$', 2, 0.015),
('EUR', 'Euro', '€', 2, 0.018);

-- 4. Create Wallets Table
CREATE TABLE public.wallets (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES public.users(id) ON DELETE CASCADE,
    currency_code CHAR(3) NOT NULL REFERENCES public.currencies(code),
    balance DECIMAL(19,4) DEFAULT 0.0000 CHECK (balance >= 0),
    is_default BOOLEAN DEFAULT false,
    updated_at TIMESTAMPTZ DEFAULT NOW(),
    UNIQUE (user_id, currency_code)
);

-- 5. Create Transactions Table (Append Only Ledger)
CREATE TABLE public.transactions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    wallet_id UUID NOT NULL REFERENCES public.wallets(id),
    type transaction_type_enum NOT NULL,
    amount DECIMAL(19,4) NOT NULL,
    fee DECIMAL(19,4) DEFAULT 0.0,
    status transaction_status_enum DEFAULT 'PENDING',
    reference_id UUID, -- For linking transfer IN and OUT
    created_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX idx_transactions_wallet ON public.transactions(wallet_id);
CREATE INDEX idx_transactions_created_at ON public.transactions(created_at DESC);

-- 6. Create KYC Documents Table
CREATE TABLE public.kyc_documents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES public.users(id) ON DELETE CASCADE,
    document_type VARCHAR(50),
    file_url TEXT,
    status VARCHAR(20) DEFAULT 'PENDING',
    reviewer_id UUID,
    submitted_at TIMESTAMPTZ DEFAULT NOW()
);


-- ==========================================
-- ROW LEVEL SECURITY (RLS) POLICIES
-- ==========================================
ALTER TABLE public.users ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.currencies ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.wallets ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.transactions ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.kyc_documents ENABLE ROW LEVEL SECURITY;

-- Currencies: Semua orang bisa baca
CREATE POLICY "Currencies are readable by everyone" ON public.currencies FOR SELECT USING (true);

-- Users: Hanya bisa baca dan update miliknya sendiri
CREATE POLICY "Users can view own profile" ON public.users FOR SELECT USING (auth.uid() = id);
CREATE POLICY "Users can update own profile" ON public.users FOR UPDATE USING (auth.uid() = id);

-- Wallets: Hanya bisa baca miliknya sendiri (Insert/Update harus lewat backend/Edge Functions)
CREATE POLICY "Users can view own wallets" ON public.wallets FOR SELECT USING (auth.uid() = user_id);

-- Transactions: Hanya bisa baca miliknya sendiri (Append only di backend)
CREATE POLICY "Users can view own transactions" ON public.transactions FOR SELECT 
USING (wallet_id IN (SELECT id FROM public.wallets WHERE user_id = auth.uid()));

-- KYC: Bisa baca dan upload miliknya sendiri
CREATE POLICY "Users can view own kyc" ON public.kyc_documents FOR SELECT USING (auth.uid() = user_id);
CREATE POLICY "Users can insert own kyc" ON public.kyc_documents FOR INSERT WITH CHECK (auth.uid() = user_id);


-- ==========================================
-- DATABASE TRIGGERS & FUNCTIONS
-- ==========================================

-- Trigger: Set updated_at
CREATE OR REPLACE FUNCTION set_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER wallets_updated_at BEFORE UPDATE ON public.wallets FOR EACH ROW EXECUTE PROCEDURE set_updated_at();
CREATE TRIGGER users_updated_at BEFORE UPDATE ON public.users FOR EACH ROW EXECUTE PROCEDURE set_updated_at();

-- Trigger: Handle New User Registration (Auto create Profile & IDR Wallet)
CREATE OR REPLACE FUNCTION public.handle_new_user() 
RETURNS TRIGGER AS $$
DECLARE
  v_full_name TEXT;
  v_phone TEXT;
  v_pin TEXT;
BEGIN
  -- Mengambil data dari metadata, beri nilai default jika kosong agar tidak error NOT NULL
  v_full_name := COALESCE(new.raw_user_meta_data->>'full_name', 'User ' || left(new.id::text, 8));
  v_phone := COALESCE(new.raw_user_meta_data->>'phone', left(new.id::text, 20));
  v_pin := COALESCE(new.raw_user_meta_data->>'pin_hash', '000000');

  -- 1. Insert ke tabel users
  INSERT INTO public.users (id, full_name, phone_number, pin_hash)
  VALUES (new.id, v_full_name, v_phone, v_pin);
  
  -- 2. Insert ke tabel wallets (cek dulu apakah IDR ada di tabel currencies)
  IF EXISTS (SELECT 1 FROM public.currencies WHERE code = 'IDR') THEN
    INSERT INTO public.wallets (user_id, currency_code, is_default)
    VALUES (new.id, 'IDR', true);
  END IF;
  
  RETURN new;
EXCEPTION WHEN OTHERS THEN
  -- Jika terjadi error di database, Supabase akan mengembalikan pesan error ini ke aplikasi Android
  RAISE EXCEPTION 'Gagal membuat profil: %', SQLERRM;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

CREATE TRIGGER on_auth_user_created
  AFTER INSERT ON auth.users
  FOR EACH ROW EXECUTE PROCEDURE public.handle_new_user();


-- ==========================================
-- VIEWS
-- ==========================================
CREATE OR REPLACE VIEW v_admin_dashboard AS
SELECT 
    COUNT(id) AS total_users,
    SUM(CASE WHEN kyc_tier = 'TIER_1' THEN 1 ELSE 0 END) AS verified_users,
    (SELECT COUNT(*) FROM public.kyc_documents WHERE status = 'PENDING') AS pending_kyc_reviews
FROM public.users;
