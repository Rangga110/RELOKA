import React, { useState } from 'react';
import {
  ArrowLeft,
  Bot,
  Camera,
  Send,
  Sparkles,
  Truck,
  X,
} from 'lucide-react';
import { FLEET_OPTIONS, MALANG_LOCATIONS, calculateRouteMetrics, computeOrderPricing, formatRupiah } from '../data/relokaData';
import { FleetId } from '../types/reloka';

interface RelokaAIChatModalProps {
  onClose: () => void;
  onOpenAIScanner: () => void;
  onStartQuickBooking: (preset: {
    pickupId?: string;
    dropoffId?: string;
    fleetId?: FleetId;
  }) => void;
}

interface AIMessage {
  id: string;
  role: 'assistant' | 'user';
  text: string;
  actionType?: 'scanner' | 'book_suhat' | 'book_pickup';
  timestamp: string;
}

const QUICK_PROMPTS = [
  'Checklist packing pindahan kost',
  'Estimasi biaya Sumbersari → Suhat',
  'Tips pindahan saat hujan di Malang',
  'Blind Van vs Pickup Bak?',
];

export const RelokaAIChatModal: React.FC<RelokaAIChatModalProps> = ({
  onClose,
  onOpenAIScanner,
  onStartQuickBooking,
}) => {
  const [messages, setMessages] = useState<AIMessage[]>([
    {
      id: 'ai-welcome',
      role: 'assistant',
      text: 'Halo! Saya RelokaAI, asisten pintar pindahanmu di Malang. Tanya saya soal checklist packing, estimasi tarif rute Malang, prediksi cuaca, atau pilih armada yang pas!',
      actionType: 'scanner',
      timestamp: '09:42',
    },
  ]);
  const [input, setInput] = useState('');

  const buildSmartReply = (query: string): Omit<AIMessage, 'id' | 'role' | 'timestamp'> => {
    const q = query.toLowerCase();

    if (q.includes('checklist') || q.includes('packing') || q.includes('kardus')) {
      return {
        text: 'Checklist Packing Anak Kost Malang:\n1. Pisahkan barang elektronik & charger pakai bubble wrap.\n2. Lipat baju langsung di koper/kardus besar & beri label nama kamar.\n3. Kosongkan dispenser/kulkas min. 3 jam sebelum armada datang.\n4. Pakai Berita Acara Digital On-Chain saat muat barang biar aman!',
        actionType: 'scanner',
      };
    }

    if (q.includes('sumbersari') || q.includes('suhat') || q.includes('biaya') || q.includes('tarif') || q.includes('estimasi')) {
      const pickup = MALANG_LOCATIONS[0];
      const dropoff = MALANG_LOCATIONS[1];
      const metrics = calculateRouteMetrics(pickup, dropoff);
      const van = FLEET_OPTIONS[1];
      const est = computeOrderPricing({
        fleet: van,
        distanceKm: metrics.distanceKm,
        helpersCount: 0,
        packingBundle: false,
        insurance: true,
        voucherCode: 'MABAMALANG',
      });
      return {
        text: `Estimasi rute Sumbersari → Soekarno-Hatta (${metrics.distanceKm} km · ~${metrics.durationMin} mnt):\n• Blind Van: ${formatRupiah(est.totalPrice)} (sudah termasuk diskon MABAMALANG Rp 15.000 & asuransi).\n• Jam paling lancar: 09.00–11.00 WIB sebelum macet Suhat sore.`,
        actionType: 'book_suhat',
      };
    }

    if (q.includes('hujan') || q.includes('cuaca') || q.includes('macet')) {
      return {
        text: 'Tips Pindahan Saat Musim Hujan di Malang:\n• Area Lowokwaru & Dinoyo sering hujan lokal mulai pukul 14.30 WIB.\n• Pilih armada tertutup (Blind Van) agar kasur & kardus pakaian tidak basah.\n• Jika bawa kulkas/lemari pakai Pickup Bak, pastikan aktifkan opsi Paket Kardus & Terpal Anti-Air.',
        actionType: 'book_suhat',
      };
    }

    if (q.includes('blind van') || q.includes('pickup') || q.includes('armada')) {
      return {
        text: 'Perbedaan cepat armada favorit Malang:\n• Blind Van (Rp 65rb): muat kasur lipat, meja belajar, koper & 6 kardus — tertutup rapat anti hujan.\n• Pickup Bak (Rp 115rb): wajib kalau ada kulkas, mesin cuci, lemari 2 pintu, atau springbed Queen.\nKamu juga bisa foto kamarmu via Scan Barang AI!',
        actionType: 'scanner',
      };
    }

    return {
      text: 'Siap membantu! Untuk estimasi paling akurat, kamu bisa ketuk tombol Scan Barang via AI di bawah atau langsung hitung rute Sumbersari, Dinoyo, Sawojajar, hingga Sukun.',
      actionType: 'scanner',
    };
  };

  const handleSend = (textOverride?: string) => {
    const content = (textOverride ?? input).trim();
    if (!content) return;

    const userMsg: AIMessage = {
      id: `u-${Date.now()}`,
      role: 'user',
      text: content,
      timestamp: '09:43',
    };
    setMessages((prev) => [...prev, userMsg]);
    if (!textOverride) setInput('');

    setTimeout(() => {
      const smart = buildSmartReply(content);
      setMessages((prev) => [
        ...prev,
        {
          id: `a-${Date.now()}`,
          role: 'assistant',
          text: smart.text,
          actionType: smart.actionType,
          timestamp: '09:43',
        },
      ]);
    }, 350);
  };

  return (
    <div className="absolute inset-0 z-50 flex flex-col justify-end bg-slate-900/60 dark:bg-black/75 backdrop-blur-xs">
      <div className="flex h-[84%] flex-col rounded-t-3xl bg-[#F8FAFC] dark:bg-slate-950 shadow-2xl border-t border-slate-200 dark:border-slate-800 overflow-hidden">
        {/* Header */}
        <div className="flex h-14 shrink-0 items-center justify-between border-b border-slate-200/80 dark:border-slate-800 bg-white dark:bg-slate-900 px-4">
          <div className="flex items-center gap-2.5">
            <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-gradient-to-br from-[#2563EB] to-indigo-600 text-white">
              <Bot className="h-5 w-5" />
            </div>
            <div>
              <p className="text-sm font-bold text-[#0F172A] dark:text-slate-100">RelokaAI Assistant</p>
              <p className="text-[11px] font-medium text-[#2563EB] dark:text-blue-400">
                Powered by AI · Spesialis Pindahan Malang
              </p>
            </div>
          </div>
          <button
            type="button"
            onClick={onClose}
            aria-label="Tutup asisten"
            className="flex h-9 w-9 items-center justify-center rounded-full bg-slate-100 dark:bg-slate-800 text-slate-600 dark:text-slate-300"
          >
            <X className="h-4 w-4" />
          </button>
        </div>

        {/* Messages */}
        <div className="flex-1 overflow-y-auto px-4 py-4 space-y-3 no-scrollbar">
          {messages.map((msg) => {
            const isUser = msg.role === 'user';
            return (
              <div
                key={msg.id}
                className={`flex flex-col ${isUser ? 'items-end' : 'items-start'}`}
              >
                <div
                  className={`max-w-[85%] rounded-2xl px-3.5 py-2.5 text-xs leading-relaxed whitespace-pre-line ${
                    isUser
                      ? 'bg-[#2563EB] text-white rounded-br-sm'
                      : 'bg-white dark:bg-slate-900 text-[#0F172A] dark:text-slate-100 border border-slate-100 dark:border-slate-800 shadow-xs rounded-bl-sm'
                  }`}
                >
                  {msg.text}

                  {!isUser && msg.actionType === 'scanner' && (
                    <button
                      type="button"
                      onClick={() => {
                        onClose();
                        onOpenAIScanner();
                      }}
                      className="mt-2.5 flex w-full items-center justify-center gap-1.5 rounded-xl bg-blue-50 dark:bg-blue-950/60 border border-blue-200 dark:border-blue-800 px-3 py-2 text-[11px] font-bold text-[#2563EB] dark:text-blue-300 hover:bg-blue-100 dark:hover:bg-blue-900/50"
                    >
                      <Camera className="h-3.5 w-3.5" />
                      Buka Scan Barang AI
                    </button>
                  )}

                  {!isUser && msg.actionType === 'book_suhat' && (
                    <button
                      type="button"
                      onClick={() => {
                        onClose();
                        onStartQuickBooking({
                          pickupId: 'sumbersari',
                          dropoffId: 'suhat',
                          fleetId: 'blind_van',
                        });
                      }}
                      className="mt-2.5 flex w-full items-center justify-center gap-1.5 rounded-xl bg-[#F59E0B] px-3 py-2 text-[11px] font-bold text-white"
                    >
                      <Truck className="h-3.5 w-3.5" />
                      Pesan Rute Sumbersari → Suhat
                    </button>
                  )}
                </div>
                <span className="mt-1 px-1 text-[10px] text-slate-400">{msg.timestamp}</span>
              </div>
            );
          })}
        </div>

        {/* Quick Prompts + Composer */}
        <div className="shrink-0 border-t border-slate-200/80 dark:border-slate-800 bg-white dark:bg-slate-900 px-3 py-2.5 space-y-2">
          <div className="flex gap-1.5 overflow-x-auto pb-0.5 no-scrollbar">
            {QUICK_PROMPTS.map((prompt) => (
              <button
                key={prompt}
                type="button"
                onClick={() => handleSend(prompt)}
                className="shrink-0 flex items-center gap-1 rounded-xl border border-blue-100 dark:border-blue-900 bg-blue-50/70 dark:bg-blue-950/50 px-2.5 py-1.5 text-[11px] font-semibold text-[#2563EB] dark:text-blue-300 whitespace-nowrap"
              >
                <Sparkles className="h-3 w-3 shrink-0" />
                {prompt}
              </button>
            ))}
          </div>

          <form
            onSubmit={(e) => {
              e.preventDefault();
              handleSend();
            }}
            className="flex items-center gap-2"
          >
            <input
              type="text"
              value={input}
              onChange={(e) => setInput(e.target.value)}
              placeholder="Tanya tarif, packing, atau cuaca Malang..."
              className="h-11 flex-1 rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 px-3 text-xs text-[#0F172A] dark:text-slate-100 placeholder:text-slate-400 dark:placeholder:text-slate-500 focus:border-[#2563EB] focus:bg-white dark:focus:bg-slate-800 focus:outline-none"
            />
            <button
              type="submit"
              aria-label="Kirim pertanyaan"
              className="flex h-11 w-11 shrink-0 items-center justify-center rounded-xl bg-[#2563EB] text-white active:scale-95"
            >
              <Send className="h-4 w-4" />
            </button>
          </form>
        </div>
      </div>
    </div>
  );
};
