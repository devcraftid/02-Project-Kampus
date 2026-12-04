-- ==========================================
-- MUSICVERSE SUPABASE DATABASE SCHEMA
-- ==========================================
-- Jalankan script ini di menu "SQL Editor" pada dashboard Supabase Anda.

-- 1. EXTENSIONS
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- 2. TABLES

-- PROFILES (Berelasi otomatis dengan auth.users Supabase)
CREATE TABLE public.profiles (
    id UUID REFERENCES auth.users(id) ON DELETE CASCADE PRIMARY KEY,
    email TEXT UNIQUE NOT NULL,
    display_name TEXT NOT NULL,
    avatar_url TEXT,
    role TEXT CHECK (role IN ('user', 'artist', 'admin')) DEFAULT 'user',
    is_banned BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT TIMEZONE('utc'::text, NOW()) NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT TIMEZONE('utc'::text, NOW()) NOT NULL
);

-- ARTISTS (Ekstensi dari profiles khusus untuk role 'artist')
CREATE TABLE public.artists (
    id UUID REFERENCES public.profiles(id) ON DELETE CASCADE PRIMARY KEY,
    bio TEXT,
    banner_url TEXT,
    is_verified BOOLEAN DEFAULT FALSE,
    total_streams BIGINT DEFAULT 0,
    total_followers BIGINT DEFAULT 0
);

-- ALBUMS
CREATE TABLE public.albums (
    id UUID DEFAULT uuid_generate_v4() PRIMARY KEY,
    artist_id UUID REFERENCES public.artists(id) ON DELETE CASCADE,
    title TEXT NOT NULL,
    cover_url TEXT,
    release_date DATE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT TIMEZONE('utc'::text, NOW()) NOT NULL
);

-- SONGS
CREATE TABLE public.songs (
    id UUID DEFAULT uuid_generate_v4() PRIMARY KEY,
    artist_id UUID REFERENCES public.artists(id) ON DELETE CASCADE,
    album_id UUID REFERENCES public.albums(id) ON DELETE SET NULL,
    title TEXT NOT NULL,
    audio_url TEXT NOT NULL,
    cover_url TEXT,
    duration_seconds INTEGER NOT NULL,
    genre TEXT,
    stream_count BIGINT DEFAULT 0,
    status TEXT CHECK (status IN ('pending', 'approved', 'rejected')) DEFAULT 'pending',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT TIMEZONE('utc'::text, NOW()) NOT NULL
);

-- PLAYLISTS
CREATE TABLE public.playlists (
    id UUID DEFAULT uuid_generate_v4() PRIMARY KEY,
    owner_id UUID REFERENCES public.profiles(id) ON DELETE CASCADE,
    title TEXT NOT NULL,
    description TEXT,
    cover_url TEXT,
    is_public BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT TIMEZONE('utc'::text, NOW()) NOT NULL
);

-- PLAYLIST SONGS (Tabel Relasi)
CREATE TABLE public.playlist_songs (
    playlist_id UUID REFERENCES public.playlists(id) ON DELETE CASCADE,
    song_id UUID REFERENCES public.songs(id) ON DELETE CASCADE,
    added_at TIMESTAMP WITH TIME ZONE DEFAULT TIMEZONE('utc'::text, NOW()) NOT NULL,
    PRIMARY KEY (playlist_id, song_id)
);

-- USER FAVORITES (Lagu yang di-like)
CREATE TABLE public.user_favorites (
    user_id UUID REFERENCES public.profiles(id) ON DELETE CASCADE,
    song_id UUID REFERENCES public.songs(id) ON DELETE CASCADE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT TIMEZONE('utc'::text, NOW()) NOT NULL,
    PRIMARY KEY (user_id, song_id)
);

-- FOLLOWS (Relasi Follower - Following)
CREATE TABLE public.follows (
    follower_id UUID REFERENCES public.profiles(id) ON DELETE CASCADE,
    followed_id UUID REFERENCES public.profiles(id) ON DELETE CASCADE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT TIMEZONE('utc'::text, NOW()) NOT NULL,
    PRIMARY KEY (follower_id, followed_id)
);

-- REPORTS & COMPLAINTS
CREATE TABLE public.reports (
    id UUID DEFAULT uuid_generate_v4() PRIMARY KEY,
    reporter_id UUID REFERENCES public.profiles(id) ON DELETE CASCADE,
    target_id UUID NOT NULL, -- Could be user_id or song_id
    target_type TEXT CHECK (target_type IN ('user', 'song', 'artist', 'playlist')),
    reason TEXT NOT NULL,
    status TEXT CHECK (status IN ('pending', 'investigating', 'resolved', 'dismissed')) DEFAULT 'pending',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT TIMEZONE('utc'::text, NOW()) NOT NULL
);

-- REVENUE (Simulated real data for Admin)
CREATE TABLE public.revenue (
    id UUID DEFAULT uuid_generate_v4() PRIMARY KEY,
    transaction_date DATE DEFAULT CURRENT_DATE,
    amount_usd NUMERIC(10, 2) NOT NULL,
    source TEXT CHECK (source IN ('subscription', 'ads', 'donations', 'merch')),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT TIMEZONE('utc'::text, NOW()) NOT NULL
);

-- ANALYTICS (Daily snapshots for Admin graphs)
CREATE TABLE public.analytics (
    id UUID DEFAULT uuid_generate_v4() PRIMARY KEY,
    snapshot_date DATE DEFAULT CURRENT_DATE UNIQUE,
    active_users BIGINT DEFAULT 0,
    new_signups BIGINT DEFAULT 0,
    total_streams BIGINT DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT TIMEZONE('utc'::text, NOW()) NOT NULL
);

-- SYSTEM SETTINGS (App configs)
CREATE TABLE public.system_settings (
    setting_key TEXT PRIMARY KEY,
    setting_value TEXT NOT NULL,
    description TEXT,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT TIMEZONE('utc'::text, NOW()) NOT NULL
);


-- ==========================================
-- 3. ROW LEVEL SECURITY (RLS) POLICIES
-- ==========================================

ALTER TABLE public.profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.artists ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.albums ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.songs ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.playlists ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.playlist_songs ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.user_favorites ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.follows ENABLE ROW LEVEL SECURITY;

-- Profiles: Semua orang bisa melihat profil, tapi hanya bisa mengedit profil sendiri
CREATE POLICY "Public profiles are viewable by everyone." ON public.profiles FOR SELECT USING (true);
CREATE POLICY "Users can update own profile." ON public.profiles FOR UPDATE USING (auth.uid() = id);

-- Songs: Semua orang bisa mendengar lagu, hanya artist yang bisa insert/update lagunya (contoh sederhana)
CREATE POLICY "Songs are viewable by everyone." ON public.songs FOR SELECT USING (true);

-- Playlists: Bisa dilihat jika is_public = true atau pemiliknya sendiri
CREATE POLICY "Public playlists are viewable by everyone." ON public.playlists FOR SELECT USING (is_public = true OR auth.uid() = owner_id);
CREATE POLICY "Users can insert own playlists." ON public.playlists FOR INSERT WITH CHECK (auth.uid() = owner_id);
CREATE POLICY "Users can update own playlists." ON public.playlists FOR UPDATE USING (auth.uid() = owner_id);
CREATE POLICY "Users can delete own playlists." ON public.playlists FOR DELETE USING (auth.uid() = owner_id);

-- ==========================================
-- 4. DATABASE TRIGGERS
-- ==========================================

-- Trigger untuk otomatis membuat record di tabel public.profiles saat ada user baru register di auth.users Supabase
CREATE OR REPLACE FUNCTION public.handle_new_user() 
RETURNS trigger AS $$
BEGIN
  INSERT INTO public.profiles (id, email, display_name, avatar_url, role)
  VALUES (
      new.id, 
      new.email, 
      COALESCE(new.raw_user_meta_data->>'display_name', split_part(new.email, '@', 1)),
      new.raw_user_meta_data->>'avatar_url',
      COALESCE(new.raw_user_meta_data->>'role', 'user')
  )
  ON CONFLICT (id) DO NOTHING;
  RETURN new;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

CREATE TRIGGER on_auth_user_created
  AFTER INSERT ON auth.users
  FOR EACH ROW EXECUTE PROCEDURE public.handle_new_user();
