import React, { useEffect, useRef, useState } from 'react';
import {
  ArrowLeft,
  Camera,
  CheckCircle2,
  Cpu,
  ImagePlus,
  RefreshCw,
  ScanLine,
  Sparkles,
  Truck,
  X,
} from 'lucide-react';
import { AI_ROOM_PRESETS, FLEET_OPTIONS, formatRupiah } from '../data/relokaData';
import { AIRoomPreset, FleetId } from '../types/reloka';

interface RelokaAIScannerModalProps {
  onClose: () => void;
  onApplyScanResult: (payload: {
    fleetId: FleetId;
    quantities: Record<string, number>;
    cargoChips: string[];
  }) => void;
}

export const RelokaAIScannerModal: React.FC<RelokaAIScannerModalProps> = ({
  onClose,
  onApplyScanResult,
}) => {
  const [selectedPreset, setSelectedPreset] = useState<AIRoomPreset>(AI_ROOM_PRESETS[0]);
  const [uploadedPreviewUrl, setUploadedPreviewUrl] = useState<string | null>(null);
  const [uploadedFileName, setUploadedFileName] = useState<string>('');
  const [isScanning, setIsScanning] = useState<boolean>(true);
  const [scanProgress, setScanProgress] = useState<number>(20);
  const [activeDetectionId, setActiveDetectionId] = useState<string | null>(null);
  const [imgError, setImgError] = useState<boolean>(false);
  const fileInputRef = useRef<HTMLInputElement | null>(null);

  const runScanAnimation = (preset: AIRoomPreset) => {
    setIsScanning(true);
    setScanProgress(18);
    setActiveDetectionId(null);

    const t1 = setTimeout(() => setScanProgress(64), 450);
    const t2 = setTimeout(() => setScanProgress(92), 900);
    const t3 = setTimeout(() => {
      setScanProgress(100);
      setIsScanning(false);
      setActiveDetectionId(preset.detections[0]?.id || null);
    }, 1350);

    return () => {
      clearTimeout(t1);
      clearTimeout(t2);
      clearTimeout(t3);
    };
  };

  useEffect(() => {
    const cleanup = runScanAnimation(selectedPreset);
    return cleanup;
  }, [selectedPreset, uploadedPreviewUrl]);

  const handleSelectPreset = (preset: AIRoomPreset) => {
    setUploadedPreviewUrl(null);
    setUploadedFileName('');
    setImgError(false);
    setSelectedPreset(preset);
  };

  const handleUploadPhoto = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const url = URL.createObjectURL(file);
    setUploadedPreviewUrl(url);
    setUploadedFileName(file.name);
    setImgError(false);
    // Match uploaded photo against realistic kost/kontrakan preset intelligently
    const lower = file.name.toLowerCase();
    if (lower.includes('rumah') || lower.includes('kulkas') || lower.includes('besar')) {
      setSelectedPreset(AI_ROOM_PRESETS[1]);
    } else {
      setSelectedPreset(AI_ROOM_PRESETS[0]);
    }
  };

  const fleet = FLEET_OPTIONS.find((f) => f.id === selectedPreset.recommendedFleet) || FLEET_OPTIONS[1];
  const activeImageUrl = uploadedPreviewUrl || selectedPreset.imageUrl;

  return (
    <div className="absolute inset-0 z-50 flex flex-col bg-[#F8FAFC] dark:bg-slate-950">
      {/* Top Header */}
      <div className="flex h-14 shrink-0 items-center justify-between border-b border-slate-200/80 dark:border-slate-800 bg-white dark:bg-slate-900 px-4">
        <button
          type="button"
          onClick={onClose}
          aria-label="Kembali"
          className="flex h-10 w-10 items-center justify-center rounded-xl text-slate-700 dark:text-slate-200 hover:bg-slate-100 dark:hover:bg-slate-800"
        >
          <ArrowLeft className="h-5 w-5" />
        </button>

        <div className="text-center">
          <div className="flex items-center justify-center gap-1.5">
            <p className="text-sm font-bold text-[#0F172A] dark:text-slate-100">Scan Barang via RelokaAI</p>
          </div>
          <p className="text-[11px] font-medium text-[#2563EB] dark:text-blue-400">
            Powered by AI · Estimasi Volume Otomatis
          </p>
        </div>

        <button
          type="button"
          onClick={onClose}
          aria-label="Tutup"
          className="flex h-10 w-10 items-center justify-center rounded-xl text-slate-500 dark:text-slate-400 hover:bg-slate-100 dark:hover:bg-slate-800"
        >
          <X className="h-5 w-5" />
        </button>
      </div>

      {/* Scrollable Body */}
      <div className="flex-1 overflow-y-auto px-4 py-4 space-y-4 no-scrollbar">
        {/* Room Preset Strip + Upload Photo */}
        <div>
          <div className="mb-2 flex items-center justify-between">
            <span className="text-xs font-bold text-[#0F172A] dark:text-slate-100">
              Pilih Contoh Kamar atau Unggah Foto
            </span>
            <button
              type="button"
              onClick={() => fileInputRef.current?.click()}
              className="flex items-center gap-1 text-xs font-bold text-[#2563EB] dark:text-blue-400 hover:underline"
            >
              <ImagePlus className="h-3.5 w-3.5" />
              Upload Foto
            </button>
            <input
              ref={fileInputRef}
              type="file"
              accept="image/*"
              onChange={handleUploadPhoto}
              className="hidden"
            />
          </div>

          <div className="flex gap-2 overflow-x-auto pb-1 no-scrollbar">
            {AI_ROOM_PRESETS.map((preset) => {
              const active = !uploadedPreviewUrl && selectedPreset.id === preset.id;
              return (
                <button
                  key={preset.id}
                  type="button"
                  onClick={() => handleSelectPreset(preset)}
                  className={`shrink-0 rounded-xl border px-3 py-2 text-left transition-all whitespace-nowrap ${
                    active
                      ? 'border-[#2563EB] bg-blue-50 dark:bg-blue-950/60 text-[#2563EB] dark:text-blue-300'
                      : 'border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900 text-slate-700 dark:text-slate-300'
                  }`}
                >
                  <p className="text-xs font-bold">{preset.title}</p>
                  <p className="text-[10px] opacity-75">{preset.subtitle}</p>
                </button>
              );
            })}
          </div>
        </div>

        {/* Computer Vision Viewport with Bounding Boxes */}
        <div className="relative overflow-hidden rounded-2xl bg-slate-900 border border-slate-200 dark:border-slate-800 shadow-sm aspect-[4/3]">
          {!imgError ? (
            <img
              src={activeImageUrl}
              alt={selectedPreset.title}
              referrerPolicy="no-referrer"
              onError={() => setImgError(true)}
              className={`h-full w-full object-cover transition-all duration-300 ${
                isScanning ? 'brightness-75 contrast-110' : 'brightness-95'
              }`}
            />
          ) : (
            <div className="flex h-full w-full flex-col items-center justify-center bg-gradient-to-br from-slate-800 to-slate-950 text-slate-300 p-4 text-center">
              <Camera className="h-8 w-8 text-blue-400 mb-2" />
              <p className="text-xs font-bold">{selectedPreset.title}</p>
            </div>
          )}

          {/* Scrim for readability */}
          <div className="pointer-events-none absolute inset-0 bg-gradient-to-t from-slate-950/75 via-transparent to-slate-950/35" />

          {/* Corner Camera Viewfinder Brackets */}
          <div className="pointer-events-none absolute inset-3">
            <span className="absolute top-0 left-0 h-4 w-4 border-t-2 border-l-2 border-blue-400 rounded-tl-md" />
            <span className="absolute top-0 right-0 h-4 w-4 border-t-2 border-r-2 border-blue-400 rounded-tr-md" />
            <span className="absolute bottom-0 left-0 h-4 w-4 border-b-2 border-l-2 border-blue-400 rounded-bl-md" />
            <span className="absolute bottom-0 right-0 h-4 w-4 border-b-2 border-r-2 border-blue-400 rounded-br-md" />
          </div>

          {/* Scanning Laser Line Animation */}
          {isScanning && (
            <>
              <div className="animate-ai-scan pointer-events-none absolute left-2 right-2 h-0.5 bg-gradient-to-r from-transparent via-cyan-300 to-transparent shadow-[0_0_12px_rgba(34,211,238,0.95)]" />
              <div className="absolute inset-0 flex flex-col items-center justify-center">
                <div className="flex items-center gap-2 rounded-2xl bg-slate-950/85 px-4 py-2.5 text-white backdrop-blur-md border border-blue-500/40 shadow-lg">
                  <ScanLine className="h-4 w-4 text-cyan-300 animate-pulse" />
                  <span className="text-xs font-bold tabular-nums">
                    Memindai dimensi barang... {scanProgress}%
                  </span>
                </div>
              </div>
            </>
          )}

          {/* Bounding Boxes Overlay (After Scan Completes) */}
          {!isScanning &&
            selectedPreset.detections.map((det) => {
              const isSelected = activeDetectionId === det.id;
              return (
                <button
                  key={det.id}
                  type="button"
                  onClick={() => setActiveDetectionId(det.id)}
                  style={{
                    left: `${det.box.left}%`,
                    top: `${det.box.top}%`,
                    width: `${det.box.width}%`,
                    height: `${det.box.height}%`,
                  }}
                  className={`absolute rounded-lg border-2 transition-all ${
                    isSelected
                      ? 'border-[#F59E0B] bg-amber-400/15 shadow-[0_0_0_2px_rgba(245,158,11,0.35)] z-20'
                      : 'border-cyan-400/90 bg-cyan-400/10 hover:bg-cyan-400/20 z-10'
                  }`}
                >
                  <span
                    className={`absolute -top-5 left-0 max-w-[140px] truncate rounded px-1.5 py-0.5 text-[10px] font-bold whitespace-nowrap shadow-sm ${
                      isSelected
                        ? 'bg-[#F59E0B] text-slate-950'
                        : 'bg-slate-950/90 text-cyan-200 border border-cyan-400/40'
                    }`}
                  >
                    {det.label} ({det.confidence}%)
                  </span>
                </button>
              );
            })}

          {/* Bottom Bar inside Preview */}
          <div className="absolute bottom-2.5 left-3 right-3 flex items-center justify-between text-white">
            <div className="flex items-center gap-1.5 text-[11px] font-semibold">
              <Cpu className="h-3.5 w-3.5 text-cyan-300" />
              <span>
                {uploadedFileName
                  ? `Foto: ${uploadedFileName.slice(0, 18)}`
                  : isScanning
                  ? 'RelokaAI Vision'
                  : `${selectedPreset.detections.length} objek terdeteksi`}
              </span>
            </div>
            <button
              type="button"
              onClick={() => runScanAnimation(selectedPreset)}
              className="flex items-center gap-1 rounded-lg bg-white/15 px-2.5 py-1 text-[11px] font-bold backdrop-blur-sm hover:bg-white/25"
            >
              <RefreshCw className="h-3 w-3" />
              Scan Ulang
            </button>
          </div>
        </div>

        {/* Detected Items Breakdown */}
        <div className="rounded-2xl bg-white dark:bg-slate-900 p-4 shadow-sm border border-slate-100 dark:border-slate-800">
          <div className="flex items-center justify-between mb-3">
            <h3 className="text-xs font-bold text-[#0F172A] dark:text-slate-100">
              Hasil Deteksi Objek RelokaAI
            </h3>
            <span className="text-[11px] font-semibold tabular-nums text-slate-500 dark:text-slate-400">
              Total {selectedPreset.totalVolumeM3} m³ · {selectedPreset.totalWeightKg} kg
            </span>
          </div>

          <div className="grid grid-cols-2 gap-2">
            {selectedPreset.detections.map((det) => {
              const active = activeDetectionId === det.id;
              return (
                <button
                  key={det.id}
                  type="button"
                  onClick={() => setActiveDetectionId(det.id)}
                  className={`rounded-xl border p-2.5 text-left transition-all ${
                    active
                      ? 'border-[#F59E0B] bg-amber-50/70 dark:bg-amber-950/40'
                      : 'border-slate-100 dark:border-slate-800 bg-slate-50/70 dark:bg-slate-800/60'
                  }`}
                >
                  <div className="flex items-center justify-between gap-1">
                    <span className="truncate text-xs font-bold text-[#0F172A] dark:text-slate-100">
                      {det.label}
                    </span>
                    <span className="shrink-0 text-[10px] font-bold tabular-nums text-emerald-600 dark:text-emerald-400">
                      {det.confidence}%
                    </span>
                  </div>
                  <p className="mt-0.5 text-[11px] tabular-nums text-slate-500 dark:text-slate-400">
                    {det.volumeM3} m³ · {det.weightKg} kg
                  </p>
                </button>
              );
            })}
          </div>
        </div>

        {/* Optimal Fleet Recommendation Card */}
        <div className="rounded-2xl bg-gradient-to-br from-[#0F172A] via-[#1E293B] to-[#1E3A8A] p-4 text-white shadow-md">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-1.5 text-amber-300 text-xs font-bold">
              <Sparkles className="h-4 w-4" />
              Rekomendasi Armada Optimal
            </div>
            <span className="text-[11px] font-semibold text-blue-200 tabular-nums">
              {selectedPreset.totalVolumeM3} m³ · {selectedPreset.totalWeightKg} kg
            </span>
          </div>

          <div className="mt-2.5 flex items-center justify-between gap-3">
            <div className="flex items-center gap-2.5 min-w-0">
              <div className="flex h-11 w-11 shrink-0 items-center justify-center rounded-xl bg-white/15">
                <Truck className="h-5 w-5 text-amber-300" />
              </div>
              <div className="min-w-0">
                <h4 className="text-base font-extrabold leading-tight">{fleet.name}</h4>
                <p className="text-xs font-semibold text-blue-200 tabular-nums">
                  Mulai {formatRupiah(fleet.basePrice)} · {fleet.maxWeight}
                </p>
              </div>
            </div>
            <CheckCircle2 className="h-6 w-6 shrink-0 text-emerald-400" />
          </div>

          <p className="mt-2.5 text-xs leading-relaxed text-slate-200">{selectedPreset.aiSummary}</p>
        </div>
      </div>

      {/* Bottom Action CTA */}
      <div className="shrink-0 border-t border-slate-200/80 dark:border-slate-800 bg-white dark:bg-slate-900 px-4 py-3">
        <button
          type="button"
          disabled={isScanning}
          onClick={() =>
            onApplyScanResult({
              fleetId: selectedPreset.recommendedFleet,
              quantities: selectedPreset.quantities,
              cargoChips: selectedPreset.cargoChips,
            })
          }
          className="flex h-12 w-full items-center justify-center gap-2 rounded-2xl bg-[#2563EB] text-sm font-bold text-white shadow-md shadow-blue-600/20 transition-transform active:scale-[0.98] disabled:opacity-50"
        >
          <Sparkles className="h-4 w-4" />
          {isScanning ? 'Sedang Memindai Barang...' : `Terapkan ke Pesanan (${fleet.shortName})`}
        </button>
      </div>
    </div>
  );
};
