import { createClient } from '@supabase/supabase-js';

// Retrieve credentials from .env or localStorage
export const getStoredCredentials = () => {
  const envUrl = import.meta.env.VITE_SUPABASE_URL;
  const envKey = import.meta.env.VITE_SUPABASE_ANON_KEY;

  const localUrl = localStorage.getItem('supabase_url');
  const localKey = localStorage.getItem('supabase_anon_key');

  const url = (localUrl && localUrl.trim()) || (envUrl && envUrl.trim()) || '';
  const anonKey = (localKey && localKey.trim()) || (envKey && envKey.trim()) || '';

  return {
    url,
    anonKey,
    isConfigured: Boolean(url && anonKey && url.startsWith('http'))
  };
};

let supabaseInstance = null;

export const getSupabase = () => {
  const { url, anonKey, isConfigured } = getStoredCredentials();

  if (!isConfigured) {
    return null;
  }

  try {
    if (!supabaseInstance || supabaseInstance.supabaseUrl !== url) {
      supabaseInstance = createClient(url, anonKey, {
        auth: {
          persistSession: false
        }
      });
    }
    return supabaseInstance;
  } catch (err) {
    console.error('Error initializing Supabase client:', err);
    return null;
  }
};

export const saveSupabaseCredentials = (url, anonKey) => {
  if (url) localStorage.setItem('supabase_url', url.trim());
  if (anonKey) localStorage.setItem('supabase_anon_key', anonKey.trim());
  supabaseInstance = null;
  return getSupabase();
};

export const clearSupabaseCredentials = () => {
  localStorage.removeItem('supabase_url');
  localStorage.removeItem('supabase_anon_key');
  supabaseInstance = null;
};

// Test connection and check if 'claims' table exists
export const testConnection = async () => {
  const client = getSupabase();
  if (!client) {
    return { success: false, message: 'URL atau Anon Key Supabase belum diisi.' };
  }

  try {
    const { data, error } = await client
      .from('claims')
      .select('id')
      .limit(1);

    if (error) {
      if (error.code === '42P01') {
        return { 
          success: false, 
          message: 'Tabel "claims" belum dibuat di database Supabase Anda. Silakan jalankan script SQL yang tersedia di SQL Editor Supabase.' 
        };
      }
      if (error.code === '42501') {
        return {
          success: false,
          message: 'Izin akses tabel belum diaktifkan untuk role anon. Buka Supabase SQL Editor dan jalankan: GRANT ALL ON TABLE public.claims TO anon, authenticated;'
        };
      }
      return { success: false, message: `Error Supabase: ${error.message}` };
    }

    return { 
      success: true, 
      message: 'Koneksi ke database Supabase berhasil terhubung secara live!' 
    };
  } catch (err) {
    return { success: false, message: `Gagal menghubungkan: ${err.message}` };
  }
};
