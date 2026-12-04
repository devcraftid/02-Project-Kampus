import React, { useEffect, useRef, useState } from 'react';
import { Html5Qrcode, Html5QrcodeSupportedFormats } from 'html5-qrcode';
import { 
  Camera, 
  X, 
  Upload, 
  Sparkles, 
  AlertCircle, 
  CheckCircle2, 
  RefreshCw, 
  Barcode, 
  QrCode, 
  SwitchCamera,
  Zap
} from 'lucide-react';

export const BarcodeScannerModal = ({ isOpen, onClose, onScanSuccess }) => {
  const [activeTab, setActiveTab] = useState('camera'); // 'camera' | 'file' | 'demo'
  const [cameras, setCameras] = useState([]);
  const [selectedCameraId, setSelectedCameraId] = useState('');
  const [scannerError, setScannerError] = useState(null);
  const [isScanning, setIsScanning] = useState(false);
  const [scannedResult, setScannedResult] = useState('');
  const html5QrCodeRef = useRef(null);
  const scannerContainerId = 'barcode-scanner-viewport';

  // Play realistic beep sound on successful scan
  const playBeep = () => {
    try {
      const audioCtx = new (window.AudioContext || window.webkitAudioContext)();
      const osc = audioCtx.createOscillator();
      const gain = audioCtx.createGain();
      osc.type = 'sine';
      osc.frequency.setValueAtTime(1200, audioCtx.currentTime);
      gain.gain.setValueAtTime(0.15, audioCtx.currentTime);
      gain.gain.exponentialRampToValueAtTime(0.01, audioCtx.currentTime + 0.15);
      osc.connect(gain);
      gain.connect(audioCtx.destination);
      osc.start();
      osc.stop(audioCtx.currentTime + 0.15);
    } catch (e) {
      // AudioContext not allowed or disabled
    }
  };

  const handleScanSuccess = (decodedText) => {
    playBeep();
    setScannedResult(decodedText);
    stopScanner();
    setTimeout(() => {
      onScanSuccess(decodedText.trim().toUpperCase());
      onClose();
    }, 400);
  };

  // Start Camera Scanner
  const startScanner = async (cameraId) => {
    setScannerError(null);
    setIsScanning(true);

    try {
      if (!html5QrCodeRef.current) {
        html5QrCodeRef.current = new Html5Qrcode(scannerContainerId, {
          formatsToSupport: [
            Html5QrcodeSupportedFormats.CODE_128,
            Html5QrcodeSupportedFormats.CODE_39,
            Html5QrcodeSupportedFormats.EAN_13,
            Html5QrcodeSupportedFormats.EAN_8,
            Html5QrcodeSupportedFormats.UPC_A,
            Html5QrcodeSupportedFormats.QR_CODE
          ],
          verbose: false
        });
      }

      const config = {
        fps: 10,
        qrbox: { width: 280, height: 160 },
        aspectRatio: 1.777778
      };

      const cameraParam = cameraId ? { deviceId: { exact: cameraId } } : { facingMode: 'environment' };

      await html5QrCodeRef.current.start(
        cameraParam,
        config,
        (decodedText) => {
          handleScanSuccess(decodedText);
        },
        () => {
          // Frame error (ignore normal scanning frames)
        }
      );
    } catch (err) {
      console.warn('Failed to start scanner:', err);
      setScannerError('Tidak dapat mengakses kamera. Pastikan izin kamera telah diberikan atau gunakan opsi Scan dari File / Demo.');
      setIsScanning(false);
    }
  };

  // Stop Scanner
  const stopScanner = async () => {
    if (html5QrCodeRef.current && html5QrCodeRef.current.isScanning) {
      try {
        await html5QrCodeRef.current.stop();
      } catch (err) {
        // Ignore stop error
      }
    }
    setIsScanning(false);
  };

  // Handle file scan
  const handleFileScan = async (e) => {
    const file = e.target.files?.[0];
    if (!file) return;

    setScannerError(null);
    try {
      const scanner = new Html5Qrcode('file-scanner-temp', { verbose: false });
      const result = await scanner.scanFile(file, true);
      handleScanSuccess(result);
    } catch (err) {
      setScannerError('Tidak dapat mendeteksi barcode pada gambar ini. Pastikan foto barcode atau resi terlihat jelas.');
    }
  };

  // Enumerate cameras
  useEffect(() => {
    if (isOpen && activeTab === 'camera') {
      Html5Qrcode.getCameras()
        .then(devices => {
          if (devices && devices.length > 0) {
            setCameras(devices);
            // Default to back camera if available
            const backCam = devices.find(d => d.label.toLowerCase().includes('back') || d.label.toLowerCase().includes('belakang'));
            const initialId = backCam ? backCam.id : devices[0].id;
            setSelectedCameraId(initialId);
            startScanner(initialId);
          } else {
            startScanner();
          }
        })
        .catch(() => {
          startScanner();
        });
    }

    return () => {
      stopScanner();
    };
  }, [isOpen, activeTab]);

  // Clean up on modal close
  const handleCloseModal = () => {
    stopScanner();
    onClose();
  };

  if (!isOpen) return null;

  // Demo Resi presets for rapid presentation / testing
  const demoResiPresets = [
    { code: 'FL-8829103948', label: 'Monitor LED (Gudang Pondok Aren Tangsel)', type: 'Barang Elektronik' },
    { code: 'FL-5510294821', label: 'Paket Kargo Bintaro (Armada Transit)', type: 'Kargo Berat' },
    { code: 'FL-3301928475', label: 'Paket Kosmetik & Kaca (Sortir Hub)', type: 'Barang Pecah Belah' },
    { code: 'FL-7729104829', label: 'Sparepart Otomotif (Last Mile)', type: 'Otomotif' }
  ];

  return (
    <div className="fixed inset-0 z-50 bg-slate-950/80 backdrop-blur-sm flex items-center justify-center p-3 sm:p-6 overflow-y-auto no-print animate-fade-in">
      <div className="bg-white rounded-3xl shadow-2xl border border-slate-200 w-full max-w-lg overflow-hidden text-slate-800 animate-scale-up">
        {/* Header */}
        <div className="bg-gradient-to-r from-slate-950 via-slate-900 to-slate-950 text-white p-5 flex items-center justify-between border-b border-orange-500/20">
          <div className="flex items-center space-x-2.5">
            <div className="p-2 bg-orange-600 rounded-xl shadow-md">
              <Barcode className="w-5 h-5 text-white" />
            </div>
            <div>
              <h3 className="font-black text-base text-white tracking-tight flex items-center space-x-1.5">
                <span>Scan Barcode / Resi Paket</span>
              </h3>
              <p className="text-[11px] text-slate-400">
                Pindai otomatis nomor resi fisik (AWB) First Logistics
              </p>
            </div>
          </div>

          <button
            onClick={handleCloseModal}
            className="p-1.5 rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-400 hover:text-white transition"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Tab Selection: Kamera vs Upload Gambar vs Demo Cepat */}
        <div className="bg-slate-100 border-b border-slate-200 p-1.5 sm:p-2 flex items-center justify-between text-xs">
          <div className="grid grid-cols-3 gap-1 w-full font-bold">
            <button
              type="button"
              onClick={() => {
                stopScanner();
                setActiveTab('camera');
              }}
              className={`py-2 px-1.5 sm:px-2.5 rounded-xl transition flex items-center justify-center space-x-1 sm:space-x-1.5 text-[11px] sm:text-xs ${
                activeTab === 'camera'
                  ? 'bg-white text-orange-600 shadow-sm'
                  : 'text-slate-600 hover:text-slate-900'
              }`}
            >
              <Camera className="w-3.5 h-3.5 sm:w-4 sm:h-4" />
              <span>Kamera</span>
            </button>

            <button
              type="button"
              onClick={() => {
                stopScanner();
                setActiveTab('file');
              }}
              className={`py-2 px-1.5 sm:px-2.5 rounded-xl transition flex items-center justify-center space-x-1 sm:space-x-1.5 text-[11px] sm:text-xs ${
                activeTab === 'file'
                  ? 'bg-white text-orange-600 shadow-sm'
                  : 'text-slate-600 hover:text-slate-900'
              }`}
            >
              <Upload className="w-3.5 h-3.5 sm:w-4 sm:h-4" />
              <span>Unggah</span>
            </button>

            <button
              type="button"
              onClick={() => {
                stopScanner();
                setActiveTab('demo');
              }}
              className={`py-2 px-1.5 sm:px-2.5 rounded-xl transition flex items-center justify-center space-x-1 sm:space-x-1.5 text-[11px] sm:text-xs ${
                activeTab === 'demo'
                  ? 'bg-orange-600 text-white shadow-sm'
                  : 'text-orange-700 bg-orange-100/60 hover:bg-orange-100'
              }`}
            >
              <Sparkles className="w-3.5 h-3.5 sm:w-4 sm:h-4" />
              <span>Demo</span>
            </button>
          </div>
        </div>

        {/* Body Content */}
        <div className="p-5 space-y-4">
          {/* TAB 1: LIVE CAMERA SCANNER */}
          {activeTab === 'camera' && (
            <div className="space-y-3">
              {/* Camera Switcher if multiple cameras */}
              {cameras.length > 1 && (
                <div className="flex items-center justify-between text-xs bg-slate-50 p-2 rounded-xl border border-slate-200">
                  <span className="text-slate-600 flex items-center space-x-1">
                    <SwitchCamera className="w-3.5 h-3.5 text-orange-600" />
                    <span>Pilih Kamera:</span>
                  </span>
                  <select
                    value={selectedCameraId}
                    onChange={(e) => {
                      setSelectedCameraId(e.target.value);
                      stopScanner().then(() => startScanner(e.target.value));
                    }}
                    className="bg-white border border-slate-300 rounded-lg px-2 py-1 text-xs font-medium"
                  >
                    {cameras.map(cam => (
                      <option key={cam.id} value={cam.id}>{cam.label || `Kamera ${cam.id.slice(0, 5)}`}</option>
                    ))}
                  </select>
                </div>
              )}

              {/* Viewport with Animated Laser Overlay */}
              <div className="relative rounded-2xl overflow-hidden bg-slate-950 aspect-[4/3] flex items-center justify-center border-2 border-slate-800 shadow-inner">
                <div id={scannerContainerId} className="w-full h-full" />

                {/* Animated Scanner Reticle Overlay */}
                <div className="absolute inset-0 pointer-events-none flex items-center justify-center p-6">
                  <div className="w-full h-36 border-2 border-orange-500 rounded-xl relative shadow-[0_0_20px_rgba(234,88,12,0.3)]">
                    {/* Laser scanning line animation */}
                    <div className="absolute left-0 right-0 h-0.5 bg-gradient-to-r from-transparent via-orange-400 to-transparent animate-bounce top-1/2 -translate-y-1/2 shadow-[0_0_8px_#ea580c]" />
                    <div className="absolute top-2 left-2 text-[10px] bg-slate-950/80 text-orange-400 font-mono px-2 py-0.5 rounded font-bold">
                      Arahkan Barcode Resi ke Dalam Kotak
                    </div>
                  </div>
                </div>
              </div>

              {scannerError && (
                <div className="p-3 bg-amber-50 border border-amber-200 rounded-xl text-amber-800 text-xs flex items-start space-x-2">
                  <AlertCircle className="w-4 h-4 flex-shrink-0 mt-0.5 text-amber-600" />
                  <div className="space-y-1">
                    <p className="font-semibold">{scannerError}</p>
                    <p className="text-[11px] text-amber-700">
                      Anda bisa mengklik tab <strong>"Unggah Foto Resi"</strong> untuk scan dari galeri foto, atau <strong>"Simulasi Demo"</strong> untuk tes langsung.
                    </p>
                  </div>
                </div>
              )}

              <p className="text-[11px] text-slate-500 text-center">
                Mendukung barcode resi Code 128, Code 39, EAN, dan QR Code First Logistics.
              </p>
            </div>
          )}

          {/* TAB 2: SCAN DARI GAMBAR FILE */}
          {activeTab === 'file' && (
            <div className="space-y-3">
              <div className="border-2 border-dashed border-orange-300 hover:border-orange-500 bg-orange-50/50 hover:bg-orange-50/80 rounded-2xl p-8 text-center cursor-pointer transition">
                <input
                  type="file"
                  id="scan-file-input"
                  accept="image/*"
                  onChange={handleFileScan}
                  className="hidden"
                />
                <label htmlFor="scan-file-input" className="cursor-pointer block space-y-2">
                  <div className="w-14 h-14 bg-white rounded-2xl mx-auto shadow-md border border-orange-200 flex items-center justify-center text-orange-600">
                    <Upload className="w-7 h-7" />
                  </div>
                  <h4 className="font-bold text-slate-900 text-sm">
                    Pilih Foto Label Resi / Barcode
                  </h4>
                  <p className="text-xs text-slate-500 max-w-xs mx-auto">
                    Pilih gambar foto label paket dari komputer atau galeri HP. Sistem akan mendeteksi nomor resi secara otomatis.
                  </p>
                </label>
              </div>

              <div id="file-scanner-temp" className="hidden" />

              {scannerError && (
                <div className="p-3 bg-rose-50 border border-rose-200 rounded-xl text-rose-700 text-xs flex items-start space-x-2">
                  <AlertCircle className="w-4 h-4 flex-shrink-0 mt-0.5 text-rose-600" />
                  <span>{scannerError}</span>
                </div>
              )}
            </div>
          )}

          {/* TAB 3: SIMULASI CEPAT (DEMO SIDANG) */}
          {activeTab === 'demo' && (
            <div className="space-y-3">
              <div className="p-3 bg-orange-50 border border-orange-200 rounded-xl text-xs text-orange-950">
                <span className="font-bold block mb-0.5">💡 Simulasi Scan Cepat (Untuk Presentasi / Sidang):</span>
                Klik salah satu barcode resi resmi di bawah ini untuk mensimulasikan hasil pemindaian barcode fisik secara instan.
              </div>

              <div className="space-y-2">
                {demoResiPresets.map((preset) => (
                  <button
                    key={preset.code}
                    type="button"
                    onClick={() => handleScanSuccess(preset.code)}
                    className="w-full text-left p-3 rounded-2xl bg-slate-50 hover:bg-orange-50 border border-slate-200 hover:border-orange-400 transition flex items-center justify-between group"
                  >
                    <div>
                      <span className="font-mono font-black text-sm text-slate-900 group-hover:text-orange-600 tracking-wide block">
                        {preset.code}
                      </span>
                      <span className="text-[11px] text-slate-500">
                        {preset.label} • <strong className="text-slate-700">{preset.type}</strong>
                      </span>
                    </div>
                    <div className="p-2 bg-white rounded-xl border border-slate-200 group-hover:bg-orange-600 group-hover:text-white transition text-slate-400">
                      <Barcode className="w-4 h-4" />
                    </div>
                  </button>
                ))}
              </div>
            </div>
          )}

          {/* Success Banner if Scanned */}
          {scannedResult && (
            <div className="p-3.5 bg-emerald-50 border border-emerald-300 rounded-2xl flex items-center space-x-2 text-emerald-800 text-xs animate-scale-up">
              <CheckCircle2 className="w-5 h-5 text-emerald-600 flex-shrink-0" />
              <div>
                <span className="font-bold block">Resi Berhasil Dipindai!</span>
                <span className="font-mono text-sm font-black text-emerald-900">{scannedResult}</span>
              </div>
            </div>
          )}
        </div>

        {/* Footer */}
        <div className="p-4 bg-slate-50 border-t border-slate-200 flex items-center justify-end">
          <button
            type="button"
            onClick={handleCloseModal}
            className="px-5 py-2.5 bg-slate-200 hover:bg-slate-300 text-slate-700 font-bold rounded-xl text-xs transition"
          >
            Tutup
          </button>
        </div>
      </div>
    </div>
  );
};
