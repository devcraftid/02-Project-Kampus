import React, { useState, useEffect } from 'react';
import { 
  X, 
  ZoomIn, 
  ZoomOut, 
  RotateCw, 
  RotateCcw, 
  ChevronLeft, 
  ChevronRight, 
  Maximize2,
  RefreshCw
} from 'lucide-react';

export const ImageZoomModal = ({ isOpen, onClose, photos = [], initialIndex = 0 }) => {
  const [currentIndex, setCurrentIndex] = useState(initialIndex);
  const [scale, setScale] = useState(1);
  const [rotation, setRotation] = useState(0);
  const [isDragging, setIsDragging] = useState(false);
  const [position, setPosition] = useState({ x: 0, y: 0 });
  const [dragStart, setDragStart] = useState({ x: 0, y: 0 });

  // Update current index when initialIndex changes or modal opens
  useEffect(() => {
    if (isOpen) {
      setCurrentIndex(initialIndex);
      resetTransform();
    }
  }, [isOpen, initialIndex]);

  // Reset zoom, rotation and pan
  const resetTransform = () => {
    setScale(1);
    setRotation(0);
    setPosition({ x: 0, y: 0 });
  };

  // Keyboard navigation & ESC close
  useEffect(() => {
    if (!isOpen) return;

    const handleKeyDown = (e) => {
      if (e.key === 'Escape') {
        onClose();
      } else if (e.key === 'ArrowRight') {
        handleNext();
      } else if (e.key === 'ArrowLeft') {
        handlePrev();
      } else if (e.key === '+' || e.key === '=') {
        handleZoomIn();
      } else if (e.key === '-' || e.key === '_') {
        handleZoomOut();
      } else if (e.key === '0') {
        resetTransform();
      }
    };

    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, [isOpen, currentIndex, photos.length]);

  if (!isOpen || !photos || photos.length === 0) return null;

  const currentPhoto = photos[currentIndex] || photos[0];
  const photoUrl = typeof currentPhoto === 'string' ? currentPhoto : (currentPhoto?.url || currentPhoto?.preview || '');
  const photoLabel = typeof currentPhoto === 'string' ? '' : (currentPhoto?.label || 'Foto Kerusakan Paket');

  // Zoom handlers (from 0.5x up to 4x)
  const handleZoomIn = () => {
    setScale(prev => Math.min(prev + 0.35, 4));
  };

  const handleZoomOut = () => {
    setScale(prev => {
      const nextScale = Math.max(prev - 0.35, 0.5);
      if (nextScale <= 1) setPosition({ x: 0, y: 0 });
      return nextScale;
    });
  };

  const handleRotate = () => {
    setRotation(prev => (prev + 90) % 360);
  };

  // Toggle zoom between 1x and 2x on click/double click
  const handleImageClick = (e) => {
    e.stopPropagation();
    if (scale === 1) {
      setScale(2);
    } else {
      resetTransform();
    }
  };

  // Carousel navigation
  const handleNext = () => {
    resetTransform();
    setCurrentIndex(prev => (prev + 1) % photos.length);
  };

  const handlePrev = () => {
    resetTransform();
    setCurrentIndex(prev => (prev - 1 + photos.length) % photos.length);
  };

  // Drag and Pan handlers when zoomed in
  const handleMouseDown = (e) => {
    if (scale <= 1) return;
    setIsDragging(true);
    setDragStart({ x: e.clientX - position.x, y: e.clientY - position.y });
  };

  const handleMouseMove = (e) => {
    if (!isDragging || scale <= 1) return;
    setPosition({
      x: e.clientX - dragStart.x,
      y: e.clientY - dragStart.y
    });
  };

  const handleMouseUp = () => {
    setIsDragging(false);
  };

  // Touch handlers for mobile devices
  const handleTouchStart = (e) => {
    if (scale <= 1 || e.touches.length !== 1) return;
    setIsDragging(true);
    setDragStart({
      x: e.touches[0].clientX - position.x,
      y: e.touches[0].clientY - position.y
    });
  };

  const handleTouchMove = (e) => {
    if (!isDragging || scale <= 1 || e.touches.length !== 1) return;
    setPosition({
      x: e.touches[0].clientX - dragStart.x,
      y: e.touches[0].clientY - dragStart.y
    });
  };

  const handleTouchEnd = () => {
    setIsDragging(false);
  };

  // Mouse wheel zoom
  const handleWheel = (e) => {
    e.preventDefault();
    if (e.deltaY < 0) {
      handleZoomIn();
    } else {
      handleZoomOut();
    }
  };

  return (
    <div 
      className="fixed inset-0 z-50 bg-slate-950/95 backdrop-blur-md flex flex-col justify-between select-none animate-fade-in no-print"
      onClick={onClose}
    >
      {/* Top Bar: Title, Photo Counter, and Close Button */}
      <div 
        className="px-4 sm:px-8 py-4 flex items-center justify-between text-white bg-gradient-to-b from-slate-950/90 to-transparent z-10"
        onClick={e => e.stopPropagation()}
      >
        <div className="space-y-0.5">
          <div className="flex items-center space-x-2">
            <span className="text-xs bg-orange-600 px-2.5 py-0.5 rounded-full font-bold">
              Foto Bukti Fisik
            </span>
            {photos.length > 1 && (
              <span className="text-xs text-slate-400 font-mono">
                {currentIndex + 1} dari {photos.length}
              </span>
            )}
          </div>
          <h3 className="text-sm sm:text-base font-bold text-white max-w-md truncate">
            {photoLabel || 'Foto Kerusakan Paket'}
          </h3>
        </div>

        {/* Close Button */}
        <button
          onClick={onClose}
          className="p-2.5 rounded-2xl bg-slate-800/80 hover:bg-rose-600 text-slate-300 hover:text-white transition shadow-lg"
          title="Tutup Pratinjau (ESC)"
        >
          <X className="w-6 h-6" />
        </button>
      </div>

      {/* Center Image Viewport */}
      <div 
        className="relative flex-1 flex items-center justify-center p-2 sm:p-6 overflow-hidden cursor-pointer"
        onWheel={handleWheel}
        onMouseDown={handleMouseDown}
        onMouseMove={handleMouseMove}
        onMouseUp={handleMouseUp}
        onMouseLeave={handleMouseUp}
      >
        {/* Previous Button */}
        {photos.length > 1 && (
          <button
            onClick={(e) => {
              e.stopPropagation();
              handlePrev();
            }}
            className="absolute left-3 sm:left-6 z-20 p-3 rounded-2xl bg-slate-900/80 hover:bg-orange-600 text-white transition shadow-xl border border-slate-700/80 group"
            title="Foto Sebelumnya (Panah Kiri)"
          >
            <ChevronLeft className="w-6 h-6 group-hover:-translate-x-0.5 transition-transform" />
          </button>
        )}

        {/* The Zoomable Image */}
        <div 
          className="relative transition-transform duration-100 ease-out flex items-center justify-center max-w-full max-h-full"
          style={{
            transform: `translate(${position.x}px, ${position.y}px) scale(${scale}) rotate(${rotation}deg)`,
            cursor: scale > 1 ? (isDragging ? 'grabbing' : 'grab') : 'zoom-in',
            touchAction: scale > 1 ? 'none' : 'auto'
          }}
          onClick={handleImageClick}
          onMouseDown={handleMouseDown}
          onMouseMove={handleMouseMove}
          onMouseUp={handleMouseUp}
          onTouchStart={handleTouchStart}
          onTouchMove={handleTouchMove}
          onTouchEnd={handleTouchEnd}
          onWheel={handleWheel}
        >
          <img
            src={photoUrl}
            alt={photoLabel || 'Foto Bukti Kerusakan'}
            className="max-h-[75vh] max-w-[90vw] object-contain rounded-2xl shadow-2xl pointer-events-auto border border-slate-800"
            draggable={false}
          />
        </div>

        {/* Next Button */}
        {photos.length > 1 && (
          <button
            onClick={(e) => {
              e.stopPropagation();
              handleNext();
            }}
            className="absolute right-3 sm:right-6 z-20 p-3 rounded-2xl bg-slate-900/80 hover:bg-orange-600 text-white transition shadow-xl border border-slate-700/80 group"
            title="Foto Selanjutnya (Panah Kanan)"
          >
            <ChevronRight className="w-6 h-6 group-hover:translate-x-0.5 transition-transform" />
          </button>
        )}
      </div>

      {/* Bottom Floating Control Bar */}
      <div 
        className="px-4 py-4 flex flex-col items-center justify-center bg-gradient-to-t from-slate-950/90 to-transparent z-10 space-y-2"
        onClick={e => e.stopPropagation()}
      >
        {/* Floating Toolbar Pill */}
        <div className="bg-slate-900/90 border border-slate-700/80 backdrop-blur-md rounded-2xl px-4 py-2 flex items-center space-x-3 text-white shadow-2xl text-xs">
          {/* Zoom Out */}
          <button
            onClick={handleZoomOut}
            disabled={scale <= 0.5}
            className="p-2 rounded-xl hover:bg-slate-800 text-slate-300 hover:text-white disabled:opacity-40 transition"
            title="Zoom Out (-)"
          >
            <ZoomOut className="w-5 h-5" />
          </button>

          {/* Current Scale Display */}
          <span className="font-mono font-bold text-orange-400 min-w-[50px] text-center">
            {Math.round(scale * 100)}%
          </span>

          {/* Zoom In */}
          <button
            onClick={handleZoomIn}
            disabled={scale >= 4}
            className="p-2 rounded-xl hover:bg-slate-800 text-slate-300 hover:text-white disabled:opacity-40 transition"
            title="Zoom In (+)"
          >
            <ZoomIn className="w-5 h-5" />
          </button>

          <span className="w-px h-5 bg-slate-700" />

          {/* Rotate Button */}
          <button
            onClick={handleRotate}
            className="p-2 rounded-xl hover:bg-slate-800 text-slate-300 hover:text-white transition"
            title="Putar 90 Derajat"
          >
            <RotateCw className="w-5 h-5" />
          </button>

          {/* Reset Transform */}
          <button
            onClick={resetTransform}
            className="p-2 rounded-xl hover:bg-slate-800 text-slate-300 hover:text-white transition"
            title="Kembalikan Ukuran Semula (0)"
          >
            <RefreshCw className="w-4 h-4" />
          </button>
        </div>

        <p className="text-[11px] text-slate-400 hidden sm:block text-center">
          Klik gambar untuk zoom in/out • Gunakan scroll mouse untuk memperbesar/memperkecil • Geser saat diperbesar
        </p>
      </div>
    </div>
  );
};
