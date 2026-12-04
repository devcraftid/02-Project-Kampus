import React, { useState, useRef } from 'react';
import { useApp } from '../context/AppContext';
import { BarcodeScannerModal } from '../components/BarcodeScannerModal';
import { LiveCameraModal } from '../components/LiveCameraModal';
import { ImageZoomModal } from '../components/ImageZoomModal';
import { 
  FilePlus2, 
  Package, 
  Upload, 
  CheckCircle2, 
  AlertCircle, 
  Sparkles, 
  Truck, 
  MapPin, 
  User, 
  Camera, 
  Trash2, 
  Plus, 
  Barcode, 
  Image as ImageIcon,
  FolderOpen,
  ZoomIn
} from 'lucide-react';

export const CustomerClaimForm = () => {
  const { submitNewDamageReport, setActiveTab, setTrackQuery, showToast } = useApp();
  const fileInputRef = useRef(null);

  // Modals State
  const [isBarcodeModalOpen, setIsBarcodeModalOpen] = useState(false);
  const [isCameraModalOpen, setIsCameraModalOpen] = useState(false);
  const [isZoomOpen, setIsZoomOpen] = useState(false);
  const [zoomIndex, setZoomIndex] = useState(0);

  // Form State
  const [formData, setFormData] = useState({
    resiNumber: '',
    reporterName: '',
    reporterRole: 'Kurir Pengantaran (Last Mile)',
    employeeId: '',
    phone: '',
    email: '',
    discoveryLocation: 'Gudang Pondok Aren Tangsel (Jl. Camat Pd. Aren No.25)',
    senderName: '',
    senderCity: 'Jakarta Selatan',
    senderAddress: '',
    receiverName: '',
    receiverCity: 'Tangerang Selatan',
    receiverAddress: '',
    serviceType: 'REGULER',
    category: 'Elektronik & Gadget',
    itemDescription: '',
    weightKg: '1.5',
    insured: false,
    itemValue: '1000000',
    claimedAmount: '1000000',
    damageType: 'Kemasan Luar Sobek & Layar Barang Pecah',
    severity: 'Rusak Berat (Tidak Berfungsi)',
    chronology: '',
    bankName: 'BCA (Bank Central Asia)',
    accountNumber: '',
    accountHolder: '',
    agreeTerms: true
  });

  // Real Uploaded Photos State
  const [photos, setPhotos] = useState([]);
  const [isProcessingImage, setIsProcessingImage] = useState(false);

  const handleChange = (e) => {
    const { name, value, type, checked } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: type === 'checkbox' ? checked : value
    }));
  };

  // Callback when barcode/resi is successfully scanned
  const handleBarcodeScanned = (scannedResi) => {
    setFormData(prev => ({
      ...prev,
      resiNumber: scannedResi
    }));
    showToast(`Nomor resi ${scannedResi} berhasil dipindai!`, 'success');
  };

  // Compress image client-side to ensure lightweight upload into Supabase & localStorage (~80-120KB)
  const compressImage = (file) => {
    return new Promise((resolve, reject) => {
      const reader = new FileReader();
      reader.onload = (readerEvent) => {
        const img = new Image();
        img.onload = () => {
          const canvas = document.createElement('canvas');
          let width = img.width;
          let height = img.height;
          const maxDim = 900;

          if (width > maxDim || height > maxDim) {
            if (width > height) {
              height = Math.round((height * maxDim) / width);
              width = maxDim;
            } else {
              width = Math.round((width * maxDim) / height);
              height = maxDim;
            }
          }

          canvas.width = width;
          canvas.height = height;
          const ctx = canvas.getContext('2d');
          ctx.drawImage(img, 0, 0, width, height);
          const compressedDataUrl = canvas.toDataURL('image/jpeg', 0.82);
          resolve(compressedDataUrl);
        };
        img.onerror = reject;
        img.src = readerEvent.target.result;
      };
      reader.onerror = reject;
      reader.readAsDataURL(file);
    });
  };

  // Handle file input selection (from gallery/computer file manager)
  const handleFileChange = async (e) => {
    const files = Array.from(e.target.files || []);
    if (!files.length) return;

    setIsProcessingImage(true);
    const newPhotos = [];

    for (let i = 0; i < files.length; i++) {
      const file = files[i];
      if (!file.type.startsWith('image/')) continue;

      try {
        const compressedUrl = await compressImage(file);
        const indexNumber = photos.length + newPhotos.length + 1;
        let defaultLabel = `Foto Bukti #${indexNumber}`;
        if (indexNumber === 1) defaultLabel = 'Foto Fisik Kemasan Paket Rusak';
        else if (indexNumber === 2) defaultLabel = 'Foto Label Resi / Barcode';
        else if (indexNumber === 3) defaultLabel = 'Foto Detail Bagian Pecah / Sobek';

        newPhotos.push({
          id: `${Date.now()}-${i}-${Math.random().toString(36).slice(2, 6)}`,
          label: defaultLabel,
          url: compressedUrl,
          fileName: file.name
        });
      } catch (err) {
        console.error('Gagal memproses gambar:', err);
      }
    }

    setPhotos(prev => [...prev, ...newPhotos]);
    setIsProcessingImage(false);
    if (fileInputRef.current) fileInputRef.current.value = '';
    showToast(`${newPhotos.length} foto berhasil ditambahkan dari galeri!`, 'success');
  };

  // Callback when a photo is captured directly from live camera
  const handlePhotoCapturedFromCamera = (dataUrl) => {
    const indexNumber = photos.length + 1;
    let defaultLabel = `Foto Kamera #${indexNumber}`;
    if (indexNumber === 1) defaultLabel = 'Foto Kamera: Kemasan Paket Rusak';
    else if (indexNumber === 2) defaultLabel = 'Foto Kamera: Label Resi Barcode';
    else if (indexNumber === 3) defaultLabel = 'Foto Kamera: Kerusakan Fisik';

    const newPhoto = {
      id: `${Date.now()}-${Math.random().toString(36).slice(2, 6)}`,
      label: defaultLabel,
      url: dataUrl,
      fileName: `camera_capture_${Date.now()}.jpg`
    };

    setPhotos(prev => [...prev, newPhoto]);
    showToast('Foto berhasil diambil dari kamera!', 'success');
  };

  // Remove photo by id
  const handleRemovePhoto = (id) => {
    setPhotos(prev => prev.filter(p => p.id !== id));
  };

  // Update photo label
  const handleUpdateLabel = (id, newLabel) => {
    setPhotos(prev => prev.map(p => p.id === id ? { ...p, label: newLabel } : p));
  };

  // Load realistic sample photos for demonstration
  const handleLoadSamplePhotos = () => {
    setPhotos([
      {
        id: 'sample-1',
        label: 'Foto Fisik Kardus Paket Rusak',
        url: 'https://images.unsplash.com/photo-1586528116311-ad8dd3c8310d?w=800&auto=format&fit=crop&q=80',
        fileName: 'kardus_rusak.jpg'
      },
      {
        id: 'sample-2',
        label: 'Foto Label Resi Barcode Paket',
        url: 'https://images.unsplash.com/photo-1578575437130-527eed3abbec?w=800&auto=format&fit=crop&q=80',
        fileName: 'label_resi.jpg'
      }
    ]);
    showToast('Contoh foto bukti kerusakan berhasil dimuat!', 'info');
  };

  // Quick Preset Sample for Rapid Demonstration
  const fillSampleCourierReport = () => {
    const randomResi = `FL-${Math.floor(1000000000 + Math.random() * 9000000000)}`;
    setFormData({
      resiNumber: randomResi,
      reporterName: 'Agus Setiawan',
      reporterRole: 'Kurir Pengantaran (Last Mile)',
      employeeId: 'KR-TGL-0219',
      phone: '0812-3456-7890',
      email: 'agus.setiawan@firstlogistik.id',
      discoveryLocation: 'Gudang Pondok Aren Tangsel (Jl. Camat Pd. Aren No.25) - Area Unloading Armada',
      senderName: 'Toko Elektronik Makmur',
      senderCity: 'Jakarta Selatan',
      senderAddress: 'Jl. Fatmawati No. 18, Jakarta Selatan',
      receiverName: 'Hendri Kurniawan',
      receiverCity: 'Tangerang Selatan',
      receiverAddress: 'Jl. Bintaro Utama Sektor 3A No. 40, Pondok Aren, Tangsel',
      serviceType: 'EXPRESS 24H',
      category: 'Elektronik & Gadget',
      itemDescription: 'Monitor LED 24 Inch & Adaptor Charger',
      weightKg: '3.2',
      insured: true,
      itemValue: '1850000',
      claimedAmount: '1850000',
      damageType: 'Kardus Penyok Parah & Layar Panel Monitor Retak',
      severity: 'Rusak Total (Tidak Berfungsi)',
      chronology: 'Saat proses unloading dari armada truk transit di Gudang Pondok Aren Tangsel, ditemukan kardus dalam keadaan penyok di sudut kanan dan sobek tertimpa muatan berat. Saat dibuka di depan kepala gudang, panel kaca monitor di dalamnya mengalami retak melintang.',
      bankName: 'BCA (Bank Central Asia)',
      accountNumber: '8910294821',
      accountHolder: 'Hendri Kurniawan',
      agreeTerms: true
    });

    handleLoadSamplePhotos();
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!formData.resiNumber || !formData.reporterName || !formData.itemDescription) {
      alert('Mohon lengkapi data nomor resi, nama pelapor, dan deskripsi barang rusak.');
      return;
    }

    // Pass the real photos array
    const createdReport = await submitNewDamageReport({
      ...formData,
      photos: photos.length > 0 ? photos : [
        { label: 'Foto Paket Rusak Saat Ditemukan', url: 'https://images.unsplash.com/photo-1586528116311-ad8dd3c8310d?w=600&auto=format&fit=crop&q=80' },
        { label: 'Foto Label Resi Paket', url: 'https://images.unsplash.com/photo-1578575437130-527eed3abbec?w=600&auto=format&fit=crop&q=80' }
      ]
    });

    if (createdReport) {
      setTrackQuery(createdReport.resiNumber);
      setActiveTab('track');
    }
  };

  return (
    <div className="max-w-4xl mx-auto px-3 sm:px-6 py-6 sm:py-10 space-y-6 sm:space-y-8">
      {/* Header */}
      <div className="text-center space-y-2">
        <span className="text-orange-700 bg-orange-50 border border-orange-200 px-3.5 py-1 rounded-full text-xs font-bold uppercase tracking-wider inline-flex items-center space-x-1">
          <Truck className="w-3.5 h-3.5 text-orange-600" />
          <span>Formulir Pelaporan Staf Lapangan & Kurir</span>
        </span>
        <h1 className="text-2xl sm:text-3xl font-extrabold text-slate-900 tracking-tight">
          Laporan Kerusakan Paket First Logistics
        </h1>
        <p className="text-slate-600 text-xs sm:text-sm max-w-xl mx-auto">
          Unit Operasional Gudang: <strong>Jl. Camat Pd. Aren No.25, Pd. Pucung, Kec. Pd. Aren, Kota Tangerang Selatan</strong>
        </p>
      </div>

      {/* Quick Demo Autofill Bar */}
      <div className="bg-orange-50/80 border border-orange-200 rounded-2xl p-4 flex flex-col sm:flex-row items-center justify-between gap-3 shadow-sm">
        <div className="flex items-center space-x-2 text-xs text-orange-950 font-medium">
          <Truck className="w-5 h-5 text-orange-600 flex-shrink-0" />
          <span>Pengujian Cepat Sidang: Klik tombol untuk mengisi data kurir beserta foto bukti secara otomatis.</span>
        </div>
        <button
          type="button"
          onClick={fillSampleCourierReport}
          className="w-full sm:w-auto bg-orange-600 hover:bg-orange-500 text-white text-xs font-bold px-4 py-2 rounded-xl shadow transition flex items-center justify-center space-x-1.5 whitespace-nowrap"
        >
          <Sparkles className="w-3.5 h-3.5" />
          <span>Isi Contoh Laporan & Foto</span>
        </button>
      </div>

      <form onSubmit={handleSubmit} className="space-y-6">
        {/* SECTION 1: IDENTITAS PELAPOR (KURIR / KARYAWAN) */}
        <div className="bg-white rounded-2xl sm:rounded-3xl border border-slate-200 shadow-sm p-4 sm:p-7 space-y-4 sm:space-y-5">
          <div className="flex items-center space-x-3 border-b border-slate-100 pb-3">
            <div className="w-8 h-8 rounded-xl bg-orange-100 text-orange-700 flex items-center justify-center font-bold text-sm">
              1
            </div>
            <div>
              <h2 className="font-bold text-slate-900 text-base">Identitas Pelapor (Kurir / Karyawan)</h2>
              <p className="text-xs text-slate-500">Data staf yang menemukan barang rusak di lapangan atau gudang</p>
            </div>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
            <div>
              <label className="block text-xs font-bold text-slate-700 mb-1">
                Nama Lengkap Petugas / Kurir <span className="text-rose-500">*</span>
              </label>
              <input
                type="text"
                name="reporterName"
                required
                value={formData.reporterName}
                onChange={handleChange}
                placeholder="Contoh: Agus Setiawan"
                className="w-full px-3.5 py-2.5 bg-slate-50 border border-slate-300 rounded-xl text-sm focus:bg-white focus:ring-2 focus:ring-orange-500 font-medium"
              />
            </div>

            <div>
              <label className="block text-xs font-bold text-slate-700 mb-1">
                Peran / Bagian Petugas <span className="text-rose-500">*</span>
              </label>
              <select
                name="reporterRole"
                value={formData.reporterRole}
                onChange={handleChange}
                className="w-full px-3.5 py-2.5 bg-slate-50 border border-slate-300 rounded-xl text-sm font-medium"
              >
                <option value="Kurir Pengantaran (Last Mile)">Kurir Pengantaran (Last Mile)</option>
                <option value="Supir Armada Transit (Line Haul)">Supir Armada Transit (Line Haul)</option>
                <option value="Petugas Sortir Hub Pondok Aren">Petugas Sortir Hub Pondok Aren</option>
                <option value="Staff Checker Inbound/Outbound">Staff Checker Inbound/Outbound</option>
                <option value="Kepala Gudang Lapangan">Kepala Gudang Lapangan</option>
              </select>
            </div>

            <div>
              <label className="block text-xs font-bold text-slate-700 mb-1">
                ID Karyawan / NIK Petugas
              </label>
              <input
                type="text"
                name="employeeId"
                value={formData.employeeId}
                onChange={handleChange}
                placeholder="Contoh: KR-TGL-0219"
                className="w-full px-3.5 py-2.5 bg-slate-50 border border-slate-300 rounded-xl text-sm font-mono focus:bg-white focus:ring-2 focus:ring-orange-500"
              />
            </div>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-bold text-slate-700 mb-1">
                No. WhatsApp / HP Aktif <span className="text-rose-500">*</span>
              </label>
              <input
                type="text"
                name="phone"
                required
                value={formData.phone}
                onChange={handleChange}
                placeholder="081234567890"
                className="w-full px-3.5 py-2.5 bg-slate-50 border border-slate-300 rounded-xl text-sm focus:bg-white focus:ring-2 focus:ring-orange-500"
              />
            </div>

            <div>
              <label className="block text-xs font-bold text-slate-700 mb-1">
                Titik Lokasi Ditemukan Rusak <span className="text-rose-500">*</span>
              </label>
              <input
                type="text"
                name="discoveryLocation"
                required
                value={formData.discoveryLocation}
                onChange={handleChange}
                placeholder="Contoh: Gudang Pondok Aren Tangsel / Truk B-1234-CD"
                className="w-full px-3.5 py-2.5 bg-slate-50 border border-slate-300 rounded-xl text-sm focus:bg-white focus:ring-2 focus:ring-orange-500 font-medium"
              />
            </div>
          </div>
        </div>

        {/* SECTION 2: IDENTITAS RESI & PENGIRIMAN (BISA INPUT MANUAL & BISA SCAN) */}
        <div className="bg-white rounded-2xl sm:rounded-3xl border border-slate-200 shadow-sm p-4 sm:p-7 space-y-4 sm:space-y-5">
          <div className="flex items-center space-x-3 border-b border-slate-100 pb-3">
            <div className="w-8 h-8 rounded-xl bg-slate-800 text-orange-400 flex items-center justify-center font-bold text-sm">
              2
            </div>
            <div>
              <h2 className="font-bold text-slate-900 text-base">Identitas Paket & Nomor Resi (AWB)</h2>
              <p className="text-xs text-slate-500">Bisa ketik nomor resi secara manual atau scan barcode dari kamera/foto</p>
            </div>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            {/* Resi input with Manual Input + Scan Button */}
            <div>
              <div className="flex items-center justify-between mb-1">
                <label className="text-xs font-bold text-slate-700">
                  Nomor Resi Paket (AWB) <span className="text-rose-500">*</span>
                </label>
                <span className="text-[11px] text-slate-400">Manual / Scan Barcode</span>
              </div>

              <div className="flex gap-2">
                <input
                  type="text"
                  name="resiNumber"
                  required
                  value={formData.resiNumber}
                  onChange={handleChange}
                  placeholder="Ketik manual (misal: FL-8829103948)"
                  className="flex-1 min-w-0 px-3.5 py-2.5 bg-slate-50 border border-slate-300 rounded-xl text-sm font-mono uppercase font-black focus:bg-white focus:ring-2 focus:ring-orange-500"
                />

                <button
                  type="button"
                  onClick={() => setIsBarcodeModalOpen(true)}
                  className="bg-orange-600 hover:bg-orange-500 text-white font-bold px-3 sm:px-4 py-2.5 rounded-xl text-xs flex items-center space-x-1.5 shadow-md shadow-orange-600/30 transition flex-shrink-0"
                  title="Scan barcode dari kamera atau foto"
                >
                  <Barcode className="w-4 h-4" />
                  <span className="hidden sm:inline">Scan Resi</span>
                  <span className="sm:hidden">Scan</span>
                </button>
              </div>
              <p className="text-[11px] text-slate-500 mt-1">
                Ketik nomor resi fisik secara langsung atau gunakan tombol <strong>Scan Resi</strong> untuk memindai barcode secara otomatis.
              </p>
            </div>

            <div>
              <label className="block text-xs font-bold text-slate-700 mb-1">
                Layanan Pengiriman
              </label>
              <select
                name="serviceType"
                value={formData.serviceType}
                onChange={handleChange}
                className="w-full px-3.5 py-2.5 bg-slate-50 border border-slate-300 rounded-xl text-sm font-medium"
              >
                <option value="REGULER">REGULER</option>
                <option value="EXPRESS 24H">EXPRESS 24H</option>
                <option value="CARGO">CARGO (Muatan Berat)</option>
                <option value="SAME DAY">SAME DAY</option>
              </select>
            </div>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-bold text-slate-700 mb-1">
                Nama Pengirim & Kota Asal
              </label>
              <input
                type="text"
                name="senderName"
                value={formData.senderName}
                onChange={handleChange}
                placeholder="Nama Pengirim (misal: Toko Elektronik)"
                className="w-full px-3.5 py-2.5 bg-slate-50 border border-slate-300 rounded-xl text-sm"
              />
            </div>

            <div>
              <label className="block text-xs font-bold text-slate-700 mb-1">
                Nama Penerima & Kota Tujuan
              </label>
              <input
                type="text"
                name="receiverName"
                value={formData.receiverName}
                onChange={handleChange}
                placeholder="Nama Penerima (misal: Hendri)"
                className="w-full px-3.5 py-2.5 bg-slate-50 border border-slate-300 rounded-xl text-sm"
              />
            </div>
          </div>
        </div>

        {/* SECTION 3: KONDISI KERUSAKAN & BUKTI FOTO (BISA FOTO KAMERA & BISA UPLOAD GAMBAR) */}
        <div className="bg-white rounded-2xl sm:rounded-3xl border border-slate-200 shadow-sm p-4 sm:p-7 space-y-4 sm:space-y-6">
          <div className="flex items-center space-x-3 border-b border-slate-100 pb-3">
            <div className="w-8 h-8 rounded-xl bg-rose-100 text-rose-700 flex items-center justify-center font-bold text-sm">
              3
            </div>
            <div>
              <h2 className="font-bold text-slate-900 text-base">Detail Kerusakan Fisik & Foto Barang</h2>
              <p className="text-xs text-slate-500">Bisa ambil foto langsung dengan kamera atau unggah gambar dari galeri</p>
            </div>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div>
              <label className="block text-xs font-bold text-slate-700 mb-1">
                Nama / Deskripsi Barang <span className="text-rose-500">*</span>
              </label>
              <input
                type="text"
                name="itemDescription"
                required
                value={formData.itemDescription}
                onChange={handleChange}
                placeholder="Contoh: Monitor Komputer / Lampu Gantung"
                className="w-full px-3.5 py-2.5 bg-slate-50 border border-slate-300 rounded-xl text-sm font-medium"
              />
            </div>

            <div>
              <label className="block text-xs font-bold text-slate-700 mb-1">
                Jenis Kerusakan Fisik <span className="text-rose-500">*</span>
              </label>
              <input
                type="text"
                name="damageType"
                required
                value={formData.damageType}
                onChange={handleChange}
                placeholder="Contoh: Kardus Sobek & Layar Retak"
                className="w-full px-3.5 py-2.5 bg-slate-50 border border-slate-300 rounded-xl text-sm font-medium text-rose-600"
              />
            </div>
          </div>

          <div>
            <label className="block text-xs font-bold text-slate-700 mb-1">
              Kronologi Saat Ditemukan Rusak <span className="text-rose-500">*</span>
            </label>
            <textarea
              name="chronology"
              required
              rows={3}
              value={formData.chronology}
              onChange={handleChange}
              placeholder="Ceritakan kronologi penemuan (misal: Saat proses bongkar muat di Gudang Pondok Aren, kardus tampak basah dan penyok tertindih paket lain)..."
              className="w-full px-3.5 py-2.5 bg-slate-50 border border-slate-300 rounded-xl text-sm focus:bg-white focus:ring-2 focus:ring-orange-500"
            />
          </div>

          {/* DUAL ACTION PHOTO BUTTONS (BISA FOTO & BISA UPLOAD GAMBAR) */}
          <div className="space-y-4 pt-2">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <label className="text-xs font-bold text-slate-800 flex items-center space-x-1.5">
                <Camera className="w-4 h-4 text-orange-600" />
                <span>Dokumentasi Foto Bukti Fisik:</span>
              </label>

              <button
                type="button"
                onClick={handleLoadSamplePhotos}
                className="text-[11px] text-orange-600 hover:text-orange-700 font-semibold underline flex items-center space-x-1"
              >
                <Sparkles className="w-3.5 h-3.5" />
                <span>Muat Contoh Foto (Demo)</span>
              </button>
            </div>

            {/* Hidden File Input for Gallery Picker */}
            <input
              type="file"
              ref={fileInputRef}
              onChange={handleFileChange}
              accept="image/*"
              multiple
              className="hidden"
            />

            {/* 2 Dedicated Distinct Buttons for Camera & File Gallery */}
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
              {/* Option 1: Live Camera Button */}
              <button
                type="button"
                onClick={() => setIsCameraModalOpen(true)}
                className="p-4 rounded-2xl bg-gradient-to-r from-orange-600 to-amber-600 hover:from-orange-500 hover:to-amber-500 text-white shadow-lg shadow-orange-600/20 transition flex items-center space-x-3 group text-left"
              >
                <div className="w-12 h-12 bg-white/20 rounded-xl flex items-center justify-center flex-shrink-0 group-hover:scale-110 transition-transform">
                  <Camera className="w-6 h-6 text-white" />
                </div>
                <div>
                  <h4 className="font-bold text-sm text-white">Ambil Foto dengan Kamera</h4>
                  <p className="text-[11px] text-orange-100">Jepret langsung menggunakan kamera ponsel atau webcam</p>
                </div>
              </button>

              {/* Option 2: Upload File / Gallery Button */}
              <button
                type="button"
                onClick={() => fileInputRef.current && fileInputRef.current.click()}
                className="p-4 rounded-2xl bg-slate-900 hover:bg-slate-800 text-white shadow-lg transition flex items-center space-x-3 group text-left border border-slate-700"
              >
                <div className="w-12 h-12 bg-slate-800 rounded-xl flex items-center justify-center flex-shrink-0 group-hover:scale-110 transition-transform border border-slate-700 text-orange-400">
                  <FolderOpen className="w-6 h-6" />
                </div>
                <div>
                  <h4 className="font-bold text-sm text-white">Unggah Gambar dari Galeri</h4>
                  <p className="text-[11px] text-slate-400">Pilih file foto dari galeri HP atau file explorer komputer</p>
                </div>
              </button>
            </div>

            {/* Drop / Tap Target Zone */}
            <div
              onClick={() => fileInputRef.current && fileInputRef.current.click()}
              className="border-2 border-dashed border-orange-200 hover:border-orange-400 bg-orange-50/30 hover:bg-orange-50/60 rounded-2xl p-5 text-center cursor-pointer transition text-xs text-slate-500"
            >
              <span>{isProcessingImage ? 'Sedang memproses foto...' : 'Atau klik di sini untuk memilih beberapa gambar sekaligus (Format: JPG, PNG, WEBP)'}</span>
            </div>

            {/* UPLOADED PHOTO PREVIEWS GALLERY */}
            {photos.length > 0 && (
              <div className="space-y-3 pt-2">
                <div className="text-xs font-bold text-slate-700 flex items-center justify-between">
                  <span>Foto Terlampir ({photos.length} Gambar):</span>
                  <div className="flex items-center space-x-2">
                    <button
                      type="button"
                      onClick={() => setIsCameraModalOpen(true)}
                      className="text-xs text-orange-600 font-bold hover:text-orange-700 flex items-center space-x-1"
                    >
                      <Camera className="w-3.5 h-3.5" />
                      <span>+ Foto Kamera</span>
                    </button>
                    <span className="text-slate-300">•</span>
                    <button
                      type="button"
                      onClick={() => fileInputRef.current && fileInputRef.current.click()}
                      className="text-xs text-orange-600 font-bold hover:text-orange-700 flex items-center space-x-1"
                    >
                      <Plus className="w-3.5 h-3.5" />
                      <span>+ Upload Gambar</span>
                    </button>
                  </div>
                </div>

                <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 gap-3">
                  {photos.map((photo, index) => (
                    <div 
                      key={photo.id || index}
                      className="bg-slate-50 rounded-2xl border border-slate-200 p-2.5 relative group shadow-sm flex flex-col justify-between"
                    >
                      {/* Thumbnail with Zoom Click */}
                      <div 
                        onClick={() => {
                          setZoomIndex(index);
                          setIsZoomOpen(true);
                        }}
                        className="relative rounded-xl overflow-hidden aspect-video bg-slate-900 mb-2 cursor-pointer group/thumb hover:ring-2 hover:ring-orange-400 transition-all"
                        title="Klik untuk Zoom In / Out foto ini"
                      >
                        <img 
                          src={photo.url} 
                          alt={photo.label}
                          className="w-full h-full object-cover group-hover/thumb:scale-105 group-hover/thumb:opacity-90 transition-transform" 
                        />
                        <div className="absolute inset-0 bg-slate-950/40 opacity-0 group-hover/thumb:opacity-100 flex items-center justify-center transition-opacity duration-200">
                          <div className="px-2 py-1 rounded-full bg-orange-600 text-white text-[10px] font-bold flex items-center space-x-1 shadow-lg">
                            <ZoomIn className="w-3 h-3" />
                            <span>Zoom In-Out</span>
                          </div>
                        </div>
                        <button
                          type="button"
                          onClick={(e) => {
                            e.stopPropagation();
                            handleRemovePhoto(photo.id);
                          }}
                          className="absolute top-2 right-2 p-1.5 rounded-lg bg-slate-900/80 hover:bg-rose-600 text-white transition shadow z-10"
                          title="Hapus foto ini"
                        >
                          <Trash2 className="w-3.5 h-3.5" />
                        </button>
                        <span className="absolute bottom-1.5 left-2 bg-slate-950/80 text-white text-[10px] font-bold px-2 py-0.5 rounded">
                          #{index + 1}
                        </span>
                      </div>

                      {/* Label Input */}
                      <div>
                        <label className="text-[10px] text-slate-400 font-bold block mb-0.5">
                          Keterangan Foto:
                        </label>
                        <input
                          type="text"
                          value={photo.label}
                          onChange={(e) => handleUpdateLabel(photo.id, e.target.value)}
                          placeholder="Contoh: Tampak Samping / Resi"
                          className="w-full px-2.5 py-1.5 bg-white border border-slate-200 rounded-lg text-xs font-medium focus:ring-1 focus:ring-orange-500"
                        />
                      </div>
                    </div>
                  ))}
                </div>
              </div>
            )}
          </div>
        </div>

        {/* Submit Button */}
        <div className="flex flex-col sm:flex-row items-center justify-end gap-3 pt-2">
          <button
            type="button"
            onClick={() => setActiveTab('home')}
            className="w-full sm:w-auto px-6 py-3 border border-slate-300 rounded-xl text-xs font-semibold text-slate-700 hover:bg-slate-100 transition"
          >
            Batal
          </button>
          <button
            type="submit"
            className="w-full sm:w-auto bg-orange-600 hover:bg-orange-500 text-white font-bold px-8 py-3 rounded-xl shadow-lg shadow-orange-600/30 transition flex items-center justify-center space-x-2 text-xs sm:text-sm"
          >
            <CheckCircle2 className="w-4 h-4 text-orange-200" />
            <span>Kirim Laporan & Foto ke Admin Logistik</span>
          </button>
        </div>
      </form>

      {/* Barcode Scanner Modal */}
      <BarcodeScannerModal
        isOpen={isBarcodeModalOpen}
        onClose={() => setIsBarcodeModalOpen(false)}
        onScanSuccess={handleBarcodeScanned}
      />

      {/* Live Camera Snapshot Modal */}
      <LiveCameraModal
        isOpen={isCameraModalOpen}
        onClose={() => setIsCameraModalOpen(false)}
        onPhotoCaptured={handlePhotoCapturedFromCamera}
      />

      {/* Lightbox Image Zoom In / Out Modal */}
      <ImageZoomModal
        isOpen={isZoomOpen}
        onClose={() => setIsZoomOpen(false)}
        photos={photos}
        initialIndex={zoomIndex}
      />
    </div>
  );
};
