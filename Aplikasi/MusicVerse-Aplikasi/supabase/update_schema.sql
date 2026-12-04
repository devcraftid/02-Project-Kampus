-- MUSICVERSE SCHEMA UPDATE SCRIPT
-- Copy this into Supabase SQL Editor and run it

-- 1. Alter Existing Tables safely
ALTER TABLE public.profiles ADD COLUMN IF NOT EXISTS is_banned BOOLEAN DEFAULT FALSE;
ALTER TABLE public.songs ADD COLUMN IF NOT EXISTS status TEXT CHECK (status IN ('pending', 'approved', 'rejected')) DEFAULT 'pending';

-- 2. Create New Tables safely
CREATE TABLE IF NOT EXISTS public.reports (
    id UUID DEFAULT uuid_generate_v4() PRIMARY KEY,
    reporter_id UUID REFERENCES public.profiles(id) ON DELETE CASCADE,
    target_id UUID NOT NULL,
    target_type TEXT CHECK (target_type IN ('user', 'song', 'artist', 'playlist')),
    reason TEXT NOT NULL,
    status TEXT CHECK (status IN ('pending', 'investigating', 'resolved', 'dismissed')) DEFAULT 'pending',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT TIMEZONE('utc'::text, NOW()) NOT NULL
);

CREATE TABLE IF NOT EXISTS public.revenue (
    id UUID DEFAULT uuid_generate_v4() PRIMARY KEY,
    transaction_date DATE DEFAULT CURRENT_DATE,
    amount_usd NUMERIC(10, 2) NOT NULL,
    source TEXT CHECK (source IN ('subscription', 'ads', 'donations', 'merch')),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT TIMEZONE('utc'::text, NOW()) NOT NULL
);

CREATE TABLE IF NOT EXISTS public.analytics (
    id UUID DEFAULT uuid_generate_v4() PRIMARY KEY,
    snapshot_date DATE DEFAULT CURRENT_DATE UNIQUE,
    active_users BIGINT DEFAULT 0,
    new_signups BIGINT DEFAULT 0,
    total_streams BIGINT DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT TIMEZONE('utc'::text, NOW()) NOT NULL
);

CREATE TABLE IF NOT EXISTS public.system_settings (
    setting_key TEXT PRIMARY KEY,
    setting_value TEXT NOT NULL,
    description TEXT,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT TIMEZONE('utc'::text, NOW()) NOT NULL
);

-- 3. Enable RLS for New Tables
ALTER TABLE public.reports ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.revenue ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.analytics ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.system_settings ENABLE ROW LEVEL SECURITY;

-- 4. Admin Policies for New Tables (Allow all for testing purposes since logic is in app)
CREATE POLICY "Reports viewable by everyone" ON public.reports FOR SELECT USING (true);
CREATE POLICY "Revenue viewable by everyone" ON public.revenue FOR SELECT USING (true);
CREATE POLICY "Analytics viewable by everyone" ON public.analytics FOR SELECT USING (true);
CREATE POLICY "System settings viewable by everyone" ON public.system_settings FOR SELECT USING (true);
