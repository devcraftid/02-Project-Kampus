-- ==========================================
-- NUSAPAY RPC (Remote Procedure Calls)
-- Eksekusi kode ini di Supabase SQL Editor
-- ==========================================

-- 1. Helper Function: Cari Pengguna berdasarkan Nomor HP (Bypass RLS)
-- Digunakan saat mencari tujuan transfer
CREATE OR REPLACE FUNCTION public.get_user_by_phone(p_phone VARCHAR)
RETURNS TABLE (
    id UUID,
    full_name VARCHAR,
    phone_number VARCHAR
) AS $$
BEGIN
    RETURN QUERY
    SELECT u.id, u.full_name, u.phone_number
    FROM public.users u
    WHERE u.phone_number = p_phone
    LIMIT 1;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;


-- 2. Proses Deposit (Top Up)
CREATE OR REPLACE FUNCTION public.process_deposit(
    p_amount NUMERIC,
    p_currency_code CHAR(3)
)
RETURNS JSON AS $$
DECLARE
    v_user_id UUID;
    v_wallet_id UUID;
BEGIN
    v_user_id := auth.uid();
    IF v_user_id IS NULL THEN
        RAISE EXCEPTION 'Not authenticated';
    END IF;

    IF p_amount <= 0 THEN
        RAISE EXCEPTION 'Amount must be greater than 0';
    END IF;

    -- Dapatkan atau buat wallet jika belum ada
    SELECT id INTO v_wallet_id FROM public.wallets WHERE user_id = v_user_id AND currency_code = p_currency_code FOR UPDATE;
    
    IF NOT FOUND THEN
        INSERT INTO public.wallets (user_id, currency_code) VALUES (v_user_id, p_currency_code) RETURNING id INTO v_wallet_id;
    END IF;

    -- Update saldo
    UPDATE public.wallets SET balance = balance + p_amount WHERE id = v_wallet_id;

    -- Catat transaksi
    INSERT INTO public.transactions (wallet_id, type, amount, status)
    VALUES (v_wallet_id, 'DEPOSIT', p_amount, 'COMPLETED');

    RETURN json_build_object('success', true, 'message', 'Deposit successful');
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;


-- 3. Proses Transfer P2P (Antar Pengguna)
CREATE OR REPLACE FUNCTION public.process_transfer(
    p_target_phone VARCHAR,
    p_amount NUMERIC,
    p_currency_code CHAR(3)
)
RETURNS JSON AS $$
DECLARE
    v_sender_id UUID;
    v_receiver_id UUID;
    v_sender_wallet_id UUID;
    v_receiver_wallet_id UUID;
    v_sender_balance NUMERIC;
    v_ref_id UUID := gen_random_uuid();
BEGIN
    v_sender_id := auth.uid();
    IF v_sender_id IS NULL THEN
        RAISE EXCEPTION 'Not authenticated';
    END IF;

    IF p_amount <= 0 THEN
        RAISE EXCEPTION 'Amount must be greater than 0';
    END IF;

    -- Cari penerima
    SELECT id INTO v_receiver_id FROM public.users WHERE phone_number = p_target_phone;
    IF v_receiver_id IS NULL THEN
        RAISE EXCEPTION 'Recipient not found';
    END IF;

    IF v_sender_id = v_receiver_id THEN
        RAISE EXCEPTION 'Cannot transfer to yourself';
    END IF;

    -- Kunci baris wallet pengirim (Mencegah Race Condition)
    SELECT id, balance INTO v_sender_wallet_id, v_sender_balance 
    FROM public.wallets WHERE user_id = v_sender_id AND currency_code = p_currency_code FOR UPDATE;

    IF v_sender_wallet_id IS NULL OR v_sender_balance < p_amount THEN
        RAISE EXCEPTION 'Insufficient balance';
    END IF;

    -- Dapatkan atau buat wallet penerima
    SELECT id INTO v_receiver_wallet_id FROM public.wallets WHERE user_id = v_receiver_id AND currency_code = p_currency_code FOR UPDATE;
    IF NOT FOUND THEN
        INSERT INTO public.wallets (user_id, currency_code) VALUES (v_receiver_id, p_currency_code) RETURNING id INTO v_receiver_wallet_id;
    END IF;

    -- Kurangi saldo pengirim
    UPDATE public.wallets SET balance = balance - p_amount WHERE id = v_sender_wallet_id;
    
    -- Tambah saldo penerima
    UPDATE public.wallets SET balance = balance + p_amount WHERE id = v_receiver_wallet_id;

    -- Catat transaksi keluar (Pengirim)
    INSERT INTO public.transactions (wallet_id, type, amount, status, reference_id)
    VALUES (v_sender_wallet_id, 'TRANSFER', -p_amount, 'COMPLETED', v_ref_id);

    -- Catat transaksi masuk (Penerima)
    INSERT INTO public.transactions (wallet_id, type, amount, status, reference_id)
    VALUES (v_receiver_wallet_id, 'TRANSFER', p_amount, 'COMPLETED', v_ref_id);

    RETURN json_build_object('success', true, 'message', 'Transfer successful');
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;


-- 4. Proses Exchange Mata Uang (Simulasi Sederhana)
CREATE OR REPLACE FUNCTION public.process_exchange(
    p_from_currency CHAR(3),
    p_to_currency CHAR(3),
    p_amount NUMERIC
)
RETURNS JSON AS $$
DECLARE
    v_user_id UUID;
    v_from_wallet_id UUID;
    v_to_wallet_id UUID;
    v_from_balance NUMERIC;
    v_rate NUMERIC;
    v_exchanged_amount NUMERIC;
    v_ref_id UUID := gen_random_uuid();
BEGIN
    v_user_id := auth.uid();
    IF v_user_id IS NULL THEN
        RAISE EXCEPTION 'Not authenticated';
    END IF;

    IF p_amount <= 0 THEN
        RAISE EXCEPTION 'Amount must be greater than 0';
    END IF;

    -- Kunci wallet asal
    SELECT id, balance INTO v_from_wallet_id, v_from_balance 
    FROM public.wallets WHERE user_id = v_user_id AND currency_code = p_from_currency FOR UPDATE;

    IF v_from_wallet_id IS NULL OR v_from_balance < p_amount THEN
        RAISE EXCEPTION 'Insufficient balance in source wallet';
    END IF;

    -- Dapatkan atau buat wallet tujuan
    SELECT id INTO v_to_wallet_id FROM public.wallets WHERE user_id = v_user_id AND currency_code = p_to_currency FOR UPDATE;
    IF NOT FOUND THEN
        INSERT INTO public.wallets (user_id, currency_code) VALUES (v_user_id, p_to_currency) RETURNING id INTO v_to_wallet_id;
    END IF;

    -- Tentukan rate (Hardcoded simulasi: USD ke IDR 15.000, IDR ke USD 1/15000)
    IF p_from_currency = 'USD' AND p_to_currency = 'IDR' THEN
        v_rate := 15000.0;
    ELSIF p_from_currency = 'IDR' AND p_to_currency = 'USD' THEN
        v_rate := 1.0 / 15000.0;
    ELSIF p_from_currency = 'EUR' AND p_to_currency = 'IDR' THEN
        v_rate := 16000.0;
    ELSIF p_from_currency = 'IDR' AND p_to_currency = 'EUR' THEN
        v_rate := 1.0 / 16000.0;
    ELSE
        v_rate := 1.0; -- Sama
    END IF;

    v_exchanged_amount := p_amount * v_rate;

    -- Potong saldo asal
    UPDATE public.wallets SET balance = balance - p_amount WHERE id = v_from_wallet_id;
    
    -- Tambah saldo tujuan
    UPDATE public.wallets SET balance = balance + v_exchanged_amount WHERE id = v_to_wallet_id;

    -- Catat transaksi Exchange Out
    INSERT INTO public.transactions (wallet_id, type, amount, status, reference_id)
    VALUES (v_from_wallet_id, 'EXCHANGE', -p_amount, 'COMPLETED', v_ref_id);

    -- Catat transaksi Exchange In
    INSERT INTO public.transactions (wallet_id, type, amount, status, reference_id)
    VALUES (v_to_wallet_id, 'EXCHANGE', v_exchanged_amount, 'COMPLETED', v_ref_id);

    RETURN json_build_object('success', true, 'message', 'Exchange successful', 'rate', v_rate, 'received', v_exchanged_amount);
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;
