import React, { useRef, useState, useEffect } from 'react';
import { Camera, X, RefreshCw, CheckCircle2, SwitchCamera, AlertCircle } from 'lucide-react';

export const LiveCameraModal = ({ isOpen, onClose, onPhotoCaptured }) => {
  const videoRef = useRef(null);
  const [stream, setStream] = useState(null);
  const [capturedUrl, setCapturedUrl] = useState(null);
  const [errorMsg, setErrorMsg] = useState(null);
  const [cameras, setCameras] = useState([]);
  const [selectedCameraId, setSelectedCameraId] = useState('');

  // Start Camera Stream
  const startCamera = async (deviceId) => {
    setErrorMsg(null);
    setCapturedUrl(null);

    // Stop existing stream
    if (stream) {
      stream.getTracks().forEach(track => track.stop());
    }

    try {
      const constraints = {
        video: deviceId 
          ? { deviceId: { exact: deviceId } } 
          : { facingMode: { ideal: 'environment' }, width: { ideal: 1280 }, height: { ideal: 720 } }
      };

      const mediaStream = await navigator.mediaDevices.getUserMedia(constraints);
      setStream(mediaStream);
      if (videoRef.current) {
        videoRef.current.srcObject = mediaStream;
      }
    } catch (err) {
      console.warn('Error accessing camera:', err);
      setErrorMsg('Tidak dapat mengakses kamera. Pastikan izin kamera telah disetujui pada browser.');
    }
  };

  // Enumerate cameras
  useEffect(() => {
    if (isOpen) {
      navigator.mediaDevices?.enumerateDevices()
        .then(devices => {
          const videoDevices = devices.filter(d => d.kind === 'videoinput');
          setCameras(videoDevices);
          if (videoDevices.length > 0) {
            const backCam = videoDevices.find(d => d.label.toLowerCase().includes('back') || d.label.toLowerCase().includes('belakang'));
            const initialId = backCam ? backCam.deviceId : videoDevices[0].deviceId;
            setSelectedCameraId(initialId);
            startCamera(initialId);
          } else {
            startCamera();
          }
        })
        .catch(() => {
          startCamera();
        });
    }

    return () => {
      if (stream) {
        stream.getTracks().forEach(track => track.stop());
      }
    };
  }, [isOpen]);

  // Capture frame to Canvas
  const handleSnap = () => {
    if (!videoRef.current) return;
    const video = videoRef.current;
    const canvas = document.createElement('canvas');
    canvas.width = video.videoWidth || 900;
    canvas.height = video.videoHeight || 600;
    const ctx = canvas.getContext('2d');
    ctx.drawImage(video, 0, 0, canvas.width, canvas.height);
    const dataUrl = canvas.toDataURL('image/jpeg', 0.82);
    setCapturedUrl(dataUrl);
  };

  // Retake photo
  const handleRetake = () => {
    setCapturedUrl(null);
  };

  // Confirm photo
  const handleConfirm = () => {
    if (capturedUrl) {
      onPhotoCaptured(capturedUrl);
      handleClose();
    }
  };

  // Clean close
  const handleClose = () => {
    if (stream) {
      stream.getTracks().forEach(track => track.stop());
      setStream(null);
    }
    setCapturedUrl(null);
    onClose();
  };

  if (!isOpen) return null;

  return (
    <div className="fixed inset-0 z-50 bg-slate-950/80 backdrop-blur-sm flex items-center justify-center p-3 sm:p-6 overflow-y-auto no-print animate-fade-in">
      <div className="bg-white rounded-3xl shadow-2xl border border-slate-200 w-full max-w-lg overflow-hidden text-slate-800 animate-scale-up">
        {/* Header */}
        <div className="bg-gradient-to-r from-slate-950 via-slate-900 to-slate-950 text-white p-5 flex items-center justify-between border-b border-orange-500/20">
          <div className="flex items-center space-x-2.5">
            <div className="p-2 bg-orange-600 rounded-xl shadow-md">
              <Camera className="w-5 h-5 text-white" />
            </div>
            <div>
              <h3 className="font-black text-base text-white tracking-tight">
                Ambil Foto Bukti Kerusakan
              </h3>
              <p className="text-[11px] text-slate-400">
                Arahkan kamera ke paket atau label resi yang rusak
              </p>
            </div>
          </div>

          <button
            onClick={handleClose}
            className="p-1.5 rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-400 hover:text-white transition"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Viewport & Controls */}
        <div className="p-5 space-y-4">
          {/* Camera switcher */}
          {cameras.length > 1 && !capturedUrl && (
            <div className="flex items-center justify-between text-xs bg-slate-50 p-2 rounded-xl border border-slate-200">
              <span className="text-slate-600 flex items-center space-x-1">
                <SwitchCamera className="w-3.5 h-3.5 text-orange-600" />
                <span>Kamera:</span>
              </span>
              <select
                value={selectedCameraId}
                onChange={(e) => {
                  setSelectedCameraId(e.target.value);
                  startCamera(e.target.value);
                }}
                className="bg-white border border-slate-300 rounded-lg px-2 py-1 text-xs font-medium"
              >
                {cameras.map(cam => (
                  <option key={cam.deviceId} value={cam.deviceId}>
                    {cam.label || `Kamera ${cam.deviceId.slice(0, 5)}`}
                  </option>
                ))}
              </select>
            </div>
          )}

          {/* Camera Video View or Captured Image */}
          <div className="relative rounded-2xl overflow-hidden bg-slate-950 aspect-[4/3] flex items-center justify-center border-2 border-slate-800 shadow-inner">
            {!capturedUrl ? (
              <video
                ref={videoRef}
                autoPlay
                playsInline
                muted
                className="w-full h-full object-cover"
              />
            ) : (
              <img
                src={capturedUrl}
                alt="Captured Snapshot"
                className="w-full h-full object-cover"
              />
            )}

            {/* Error Overlay */}
            {errorMsg && (
              <div className="absolute inset-0 bg-slate-950/90 p-6 flex flex-col items-center justify-center text-center space-y-2 text-white">
                <AlertCircle className="w-10 h-10 text-rose-500" />
                <p className="text-xs font-bold text-rose-300">{errorMsg}</p>
                <p className="text-[11px] text-slate-400">
                  Gunakan tombol <strong>"Unggah Gambar / Galeri"</strong> pada formulir untuk memilih file foto langsung.
                </p>
              </div>
            )}
          </div>

          {/* Actions: Shutter or Confirm */}
          <div className="flex items-center justify-center pt-2">
            {!capturedUrl ? (
              <button
                type="button"
                onClick={handleSnap}
                disabled={Boolean(errorMsg)}
                className="bg-orange-600 hover:bg-orange-500 disabled:opacity-50 text-white font-bold py-3 px-8 rounded-2xl shadow-lg shadow-orange-600/30 transition flex items-center space-x-2 text-sm"
              >
                <div className="w-4 h-4 rounded-full border-2 border-white bg-white/30 mr-1 animate-pulse" />
                <span>Ambil Foto (Jepret)</span>
              </button>
            ) : (
              <div className="flex items-center space-x-3 w-full">
                <button
                  type="button"
                  onClick={handleRetake}
                  className="flex-1 py-3 px-4 rounded-xl border border-slate-300 text-slate-700 font-bold text-xs hover:bg-slate-100 transition flex items-center justify-center space-x-1.5"
                >
                  <RefreshCw className="w-4 h-4" />
                  <span>Foto Ulang</span>
                </button>
                <button
                  type="button"
                  onClick={handleConfirm}
                  className="flex-1 py-3 px-4 rounded-xl bg-emerald-600 hover:bg-emerald-500 text-white font-bold text-xs shadow-lg shadow-emerald-600/30 transition flex items-center justify-center space-x-1.5"
                >
                  <CheckCircle2 className="w-4 h-4 text-emerald-200" />
                  <span>Gunakan Foto Ini</span>
                </button>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};
