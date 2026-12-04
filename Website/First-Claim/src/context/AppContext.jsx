import React, { createContext, useContext, useState, useEffect, useCallback } from 'react';
import { getSupabase, getStoredCredentials } from '../lib/supabase';
import { ROLES, CLAIM_STATUSES } from '../data/initialData';

const AppContext = createContext();

// Converter: Database row (snake_case) -> Frontend Claim (camelCase)
export const mapDbToClaim = (row) => ({
  id: row.id,
  ticketCode: row.ticket_code,
  resiNumber: row.resi_number,
  createdAt: row.created_at,
  reporter: {
    name: row.claimant_name,
    role: row.claimant_role || 'Kurir Lapangan',
    phone: row.claimant_phone || '',
    employeeId: row.claimant_identity_number || '',
    email: row.claimant_email || ''
  },
  discoveryLocation: row.sender_hub_origin || 'Hub Operasional',
  senderInfo: {
    name: row.sender_name || '-',
    city: row.sender_city || '-',
    address: row.sender_address || '-'
  },
  receiverInfo: {
    name: row.receiver_name || '-',
    city: row.receiver_city || '-',
    address: row.receiver_address || '-'
  },
  packageInfo: {
    serviceType: row.service_type || 'REGULER',
    category: row.category || 'Barang Umum',
    itemDescription: row.item_description || '',
    weightKg: Number(row.weight_kg) || 1.0,
    insured: Boolean(row.insured),
    itemValue: Number(row.item_value) || 0
  },
  damageDetails: {
    damageType: row.damage_type || '',
    severity: row.severity || 'Rusak Berat',
    chronology: row.chronology || '',
    claimedAmount: Number(row.claimed_amount) || Number(row.item_value) || 0,
    photos: Array.isArray(row.photos) ? row.photos : []
  },
  bankInfo: {
    bankName: row.bank_name || '-',
    accountNumber: row.account_number || '-',
    accountHolder: row.account_holder || '-'
  },
  status: row.status || 'MENUNGGU_VERIFIKASI',
  adminReview: row.cs_review || row.manager_approval || null,
  settlement: row.settlement || null,
  timeline: Array.isArray(row.timeline) ? row.timeline : []
});

// Converter: Frontend Claim -> Database row (snake_case)
export const mapClaimToDb = (c) => ({
  id: c.id,
  ticket_code: c.ticketCode,
  resi_number: c.resiNumber,
  created_at: c.createdAt,
  claimant_name: c.reporter.name,
  claimant_role: c.reporter.role,
  claimant_phone: c.reporter.phone,
  claimant_email: c.reporter.email || `${c.reporter.employeeId || 'kurir'}@firstlogistik.id`,
  claimant_identity_number: c.reporter.employeeId,
  sender_name: c.senderInfo?.name || '-',
  sender_city: c.senderInfo?.city || '-',
  sender_hub_origin: c.discoveryLocation,
  sender_address: c.senderInfo?.address || '-',
  receiver_name: c.receiverInfo?.name || '-',
  receiver_city: c.receiverInfo?.city || '-',
  receiver_hub_destination: c.receiverInfo?.city || '-',
  receiver_address: c.receiverInfo?.address || '-',
  service_type: c.packageInfo.serviceType,
  category: c.packageInfo.category,
  item_description: c.packageInfo.itemDescription,
  weight_kg: c.packageInfo.weightKg,
  insured: c.packageInfo.insured,
  item_value: c.packageInfo.itemValue,
  damage_type: c.damageDetails.damageType,
  severity: c.damageDetails.severity,
  chronology: c.damageDetails.chronology,
  claimed_amount: c.damageDetails.claimedAmount,
  photos: c.damageDetails.photos,
  bank_name: c.bankInfo?.bankName || '-',
  account_number: c.bankInfo?.accountNumber || '-',
  account_holder: c.bankInfo?.accountHolder || '-',
  status: c.status,
  cs_review: c.adminReview,
  timeline: c.timeline
});

export const AppProvider = ({ children }) => {
  const [claims, setClaims] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [isSupabaseConnected, setIsSupabaseConnected] = useState(false);
  const [supabaseError, setSupabaseError] = useState(null);

  // Admin Authentication State
  const [isAdminLoggedIn, setIsAdminLoggedIn] = useState(() => {
    return localStorage.getItem('fl_admin_logged_in') === 'true';
  });
  const [adminUser, setAdminUser] = useState(() => {
    const saved = localStorage.getItem('fl_admin_user');
    if (saved) {
      try { return JSON.parse(saved); } catch (e) { /* ignore */ }
    }
    return {
      name: 'Admin Logistik',
      email: 'admin@firstlogistik.id',
      role: 'ADMIN',
      warehouse: 'Hub Pondok Aren'
    };
  });
  const [isLoginModalOpen, setIsLoginModalOpen] = useState(false);

  // 2 Roles: 'PUBLIC' (Kurir / Karyawan) | 'ADMIN' (Admin Logistik)
  const [currentRole, setCurrentRole] = useState(() => {
    const isLogged = localStorage.getItem('fl_admin_logged_in') === 'true';
    return isLogged ? 'ADMIN' : 'PUBLIC';
  });

  // Navigation tab: 'home' | 'track' | 'report-damage' | 'dashboard' | 'reports'
  const [activeTab, setActiveTab] = useState('home');

  // Search Resi / Ticket
  const [trackQuery, setTrackQuery] = useState('');

  // Selected claim for modal
  const [selectedClaimId, setSelectedClaimId] = useState(null);

  // Print view state
  const [printDocument, setPrintDocument] = useState(null);

  // Supabase Config Modal visibility
  const [isConfigModalOpen, setIsConfigModalOpen] = useState(false);

  // Toast state
  const [toast, setToast] = useState(null);

  const showToast = (message, type = 'info') => {
    setToast({ message, type });
    setTimeout(() => {
      setToast(null);
    }, 4500);
  };

  // Admin Login Handler
  const loginAdmin = async (emailOrUser, password) => {
    const cleanUser = (emailOrUser || '').trim().toLowerCase();
    const cleanPass = (password || '').trim();

    // Check credentials (supports admin / admin123 or admin@firstlogistik.id / admin123)
    const isValidAdmin = (cleanUser === 'admin' || cleanUser === 'admin@firstlogistik.id' || cleanUser === 'staff@firstlogistik.id') && (cleanPass === 'admin123' || cleanPass === 'logistik2026');

    if (isValidAdmin) {
      const userObj = {
        name: cleanUser.includes('staff') ? 'Staff Admin Lapangan' : 'Admin Operasional Logistik',
        email: cleanUser.includes('@') ? cleanUser : 'admin@firstlogistik.id',
        role: 'ADMIN',
        warehouse: 'Hub Pondok Aren, Tangsel'
      };
      setIsAdminLoggedIn(true);
      setAdminUser(userObj);
      setCurrentRole('ADMIN');
      localStorage.setItem('fl_admin_logged_in', 'true');
      localStorage.setItem('fl_admin_user', JSON.stringify(userObj));
      setActiveTab('dashboard');
      return { success: true, user: userObj };
    }

    // Attempt Supabase Auth signInWithPassword if Supabase is connected
    const client = getSupabase();
    if (client && cleanUser.includes('@')) {
      try {
        const { data, error } = await client.auth.signInWithPassword({
          email: cleanUser,
          password: cleanPass
        });
        if (!error && data?.user) {
          const userObj = {
            name: data.user.user_metadata?.full_name || 'Admin Logistik',
            email: data.user.email,
            role: 'ADMIN',
            warehouse: 'Hub Pondok Aren, Tangsel'
          };
          setIsAdminLoggedIn(true);
          setAdminUser(userObj);
          setCurrentRole('ADMIN');
          localStorage.setItem('fl_admin_logged_in', 'true');
          localStorage.setItem('fl_admin_user', JSON.stringify(userObj));
          setActiveTab('dashboard');
          return { success: true, user: userObj };
        }
      } catch (authErr) {
        console.error('Supabase Auth error:', authErr);
      }
    }

    return { 
      success: false, 
      message: 'Username / Email atau Password salah. Silakan periksa kembali kredensial akun Anda.' 
    };
  };

  // Admin Logout Handler
  const logoutAdmin = () => {
    setIsAdminLoggedIn(false);
    setCurrentRole('PUBLIC');
    localStorage.removeItem('fl_admin_logged_in');
    localStorage.removeItem('fl_admin_user');
    setActiveTab('home');
    showToast('Admin berhasil logout. Anda kembali ke mode publik/kurir.', 'info');
  };

  // Safe Role Switcher with Auth Guard
  const handleRoleChange = (targetRole) => {
    if (targetRole === 'ADMIN') {
      if (!isAdminLoggedIn) {
        setIsLoginModalOpen(true);
        return;
      }
      setCurrentRole('ADMIN');
      setActiveTab('dashboard');
    } else {
      setCurrentRole('PUBLIC');
      if (activeTab === 'dashboard' || activeTab === 'reports') {
        setActiveTab('home');
      }
    }
  };

  // Fetch real data from Supabase
  const fetchClaims = useCallback(async () => {
    setIsLoading(true);
    setSupabaseError(null);

    // Read cache from localStorage first
    let cachedClaims = [];
    try {
      const saved = localStorage.getItem('fl_claims_cache');
      if (saved) cachedClaims = JSON.parse(saved);
    } catch (e) { /* ignore */ }

    const client = getSupabase();
    if (!client) {
      setIsSupabaseConnected(false);
      setIsLoading(false);
      if (cachedClaims.length > 0) setClaims(cachedClaims);
      return;
    }

    try {
      const { data, error } = await client
        .from('claims')
        .select('*')
        .order('created_at', { ascending: false });

      if (error) {
        console.warn('Supabase fetch returned error (using local cache):', error.message);
        setSupabaseError(error.message);
        setIsSupabaseConnected(false);
        if (cachedClaims.length > 0) {
          setClaims(cachedClaims);
        }
      } else {
        setIsSupabaseConnected(true);
        const mapped = (data || []).map(mapDbToClaim);
        setClaims(mapped);
        try {
          localStorage.setItem('fl_claims_cache', JSON.stringify(mapped));
        } catch (e) { /* ignore */ }
      }
    } catch (err) {
      console.warn('Failed to connect to Supabase (using local cache):', err.message);
      setSupabaseError(err.message);
      setIsSupabaseConnected(false);
      if (cachedClaims.length > 0) {
        setClaims(cachedClaims);
      }
    } finally {
      setIsLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchClaims();
  }, [fetchClaims]);

  // Submit new damage report by Kurir / Karyawan (Publik)
  const submitNewDamageReport = async (formData) => {
    const randomTicket = Math.floor(1000 + Math.random() * 9000);
    const timestampStr = Date.now().toString().slice(-4);
    const claimId = `CLM-${new Date().getFullYear()}${String(new Date().getMonth() + 1).padStart(2, '0')}-${timestampStr}`;
    const ticketCode = `TK-FL-${randomTicket}`;
    const nowISO = new Date().toISOString();
    const formattedNow = new Date().toLocaleDateString('id-ID', {
      day: 'numeric',
      month: 'short',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });

    const newReport = {
      id: claimId,
      ticketCode: ticketCode,
      resiNumber: formData.resiNumber.trim().toUpperCase(),
      createdAt: nowISO,
      reporter: {
        name: formData.reporterName,
        role: formData.reporterRole || 'Kurir Lapangan',
        phone: formData.phone || '',
        employeeId: formData.employeeId || '',
        email: formData.email || `${formData.employeeId || 'kurir'}@firstlogistik.id`
      },
      discoveryLocation: formData.discoveryLocation || 'Gudang Pondok Aren Tangsel',
      senderInfo: {
        name: formData.senderName || '-',
        city: formData.senderCity || 'Jakarta',
        address: formData.senderAddress || '-'
      },
      receiverInfo: {
        name: formData.receiverName || '-',
        city: formData.receiverCity || 'Tangerang Selatan',
        address: formData.receiverAddress || '-'
      },
      packageInfo: {
        serviceType: formData.serviceType || 'REGULER',
        category: formData.category || 'Barang Umum',
        itemDescription: formData.itemDescription,
        weightKg: Number(formData.weightKg) || 1.0,
        insured: formData.insured === 'true' || formData.insured === true,
        itemValue: Number(formData.itemValue) || 0
      },
      damageDetails: {
        damageType: formData.damageType,
        severity: formData.severity || 'Rusak Berat',
        chronology: formData.chronology,
        claimedAmount: Number(formData.claimedAmount) || Number(formData.itemValue) || 0,
        photos: formData.photos && formData.photos.length > 0 ? formData.photos : [
          { label: 'Foto Paket Rusak Saat Ditemukan', url: 'https://images.unsplash.com/photo-1586528116311-ad8dd3c8310d?w=600&auto=format&fit=crop&q=80' },
          { label: 'Foto Label Resi Paket', url: 'https://images.unsplash.com/photo-1578575437130-527eed3abbec?w=600&auto=format&fit=crop&q=80' }
        ]
      },
      bankInfo: {
        bankName: formData.bankName || '-',
        accountNumber: formData.accountNumber || '-',
        accountHolder: formData.accountHolder || '-'
      },
      status: 'MENUNGGU_VERIFIKASI',
      adminReview: null,
      settlement: null,
      timeline: [
        {
          stage: 'MENUNGGU_VERIFIKASI',
          title: 'Laporan Kerusakan Dibuat',
          time: formattedNow,
          by: `${formData.reporterName} (${formData.reporterRole || 'Kurir/Karyawan'})`,
          note: `Laporan penemuan barang rusak dibuat di lokasi: ${formData.discoveryLocation}. No Tiket: ${ticketCode}`
        }
      ]
    };

    let syncedToSupabase = false;
    const client = getSupabase();
    if (client) {
      try {
        const dbPayload = mapClaimToDb(newReport);
        const { error } = await client.from('claims').insert(dbPayload);
        if (error) {
          console.warn('Supabase insert warning (42501 permission or network):', error.message);
          // Don't fail the user! Inform them gently
          if (error.code === '42501') {
            showToast(`Laporan tersimpan di sistem lokal (Tabel Supabase perlu perintah GRANT di SQL Editor). No Tiket: ${ticketCode}`, 'warning');
          } else {
            showToast(`Laporan tersimpan di sistem lokal. No Tiket: ${ticketCode}`, 'info');
          }
        } else {
          syncedToSupabase = true;
          showToast(`Laporan berhasil disimpan ke database Supabase! No Tiket: ${ticketCode}`, 'success');
        }
      } catch (err) {
        console.warn('Supabase network error (fallback to local):', err.message);
      }
    }

    if (!syncedToSupabase && !client) {
      showToast(`Laporan kerusakan berhasil didaftarkan! No Tiket: ${ticketCode}`, 'success');
    }

    // Always update local state & cache
    setClaims(prev => {
      const updated = [newReport, ...prev.filter(c => c.id !== newReport.id)];
      try {
        localStorage.setItem('fl_claims_cache', JSON.stringify(updated));
      } catch (e) { /* ignore */ }
      return updated;
    });

    return newReport;
  };

  // Process Admin Action (Update Status, Notes, Compensation)
  const processAdminAction = async (claimId, { newStatus, adminNotes, approvedAmount, adminName }) => {
    const formattedNow = new Date().toLocaleDateString('id-ID', {
      day: 'numeric',
      month: 'short',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });

    const targetClaim = claims.find(c => c.id === claimId);
    if (!targetClaim) return;

    const adminReview = {
      reviewedBy: adminName || 'Admin Klaim PT First Logistik',
      reviewedAt: new Date().toISOString(),
      notes: adminNotes || 'Laporan telah ditinjau dan diperbarui oleh Admin.',
      approvedAmount: Number(approvedAmount) || 0
    };

    let titleText = 'Laporan Diperbarui Admin';
    if (newStatus === 'SEDANG_DIPROSES') titleText = 'Klaim Sedang Diproses & Investigasi';
    if (newStatus === 'DISETUJUI') titleText = 'Klaim Kerusakan Disetujui Admin';
    if (newStatus === 'SELESAI') titleText = 'Klaim Selesai & Ganti Rugi Dicairkan';
    if (newStatus === 'DITOLAK') titleText = 'Klaim Ditolak oleh Admin';

    const newTimelineItem = {
      stage: newStatus,
      title: titleText,
      time: formattedNow,
      by: adminName || 'Admin Logistik',
      note: adminNotes || `Status laporan diubah menjadi ${newStatus}.`
    };

    const updatedTimeline = [...(targetClaim.timeline || []), newTimelineItem];

    // Always update local state & cache immediately
    setClaims(prev => {
      const updated = prev.map(c => c.id === claimId ? {
        ...c,
        status: newStatus,
        adminReview,
        timeline: updatedTimeline
      } : c);
      try {
        localStorage.setItem('fl_claims_cache', JSON.stringify(updated));
      } catch (e) { /* ignore */ }
      return updated;
    });

    showToast(`Status klaim berhasil diperbarui menjadi ${newStatus}`, 'success');

    // Supabase update in background
    const client = getSupabase();
    if (client) {
      try {
        await client
          .from('claims')
          .update({
            status: newStatus,
            cs_review: adminReview,
            manager_approval: adminReview,
            timeline: updatedTimeline
          })
          .eq('id', claimId);
      } catch (e) {
        console.warn('Supabase update warning:', e);
      }
    }
  };

  const selectedClaim = claims.find(c => c.id === selectedClaimId);

  return (
    <AppContext.Provider value={{
      claims,
      isLoading,
      isSupabaseConnected,
      supabaseError,
      refreshClaimsFromSupabase: fetchClaims,
      // Admin Auth
      isAdminLoggedIn,
      adminUser,
      isLoginModalOpen,
      setIsLoginModalOpen,
      loginAdmin,
      logoutAdmin,
      handleRoleChange,
      // Roles & Nav
      currentRole,
      setCurrentRole,
      activeTab,
      setActiveTab,
      trackQuery,
      setTrackQuery,
      selectedClaimId,
      setSelectedClaimId,
      selectedClaim,
      submitNewDamageReport,
      processAdminAction,
      printDocument,
      setPrintDocument,
      isConfigModalOpen,
      setIsConfigModalOpen,
      toast,
      showToast
    }}>
      {children}
    </AppContext.Provider>
  );
};

export const useApp = () => useContext(AppContext);
