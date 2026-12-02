/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

import { useCallback, useEffect, useState } from 'react';
import { Bot } from 'lucide-react';
import {
  INITIAL_CHAT_THREADS,
  INITIAL_NOTIFICATIONS,
  INITIAL_ORDERS,
  INITIAL_SAVED_ADDRESSES,
  INITIAL_WALLET_HISTORY,
  MALANG_LOCATIONS,
  PRIMARY_DRIVER,
  USER_AVATAR_URL,
  formatRupiah,
} from './data/relokaData';
import {
  AppMode,
  BlockchainNetwork,
  ChatThread,
  DriverProfile,
  DriverTabId,
  FleetId,
  MalangLocation,
  ManifestChecklistItem,
  NotificationItem,
  OrderRecord,
  OrderStatus,
  SavedAddress,
  ServiceId,
  TabId,
  UserProfile,
  WalletTransaction,
  Web3WalletState,
} from './types/reloka';
import { DeviceShell } from './components/DeviceShell';
import { HomeScreen } from './components/HomeScreen';
import { BookingFlowModal } from './components/BookingFlowModal';
import { LiveTrackingScreen } from './components/LiveTrackingScreen';
import { OrdersScreen } from './components/OrdersScreen';
import { ChatScreen } from './components/ChatScreen';
import { ProfileScreen } from './components/ProfileScreen';
import { VolumeCalculatorModal } from './components/VolumeCalculatorModal';
import { DriverModeView } from './components/DriverModeView';
import { RelokaAIScannerModal } from './components/RelokaAIScannerModal';
import { RelokaAIChatModal } from './components/RelokaAIChatModal';

interface BookingPreset {
  serviceId?: ServiceId;
  fleetId?: FleetId;
  pickupId?: string;
  dropoffId?: string;
  voucherCode?: string;
  cargoItems?: string[];
  volumeQuantities?: Record<string, number>;
  recommendedByCalc?: boolean;
  recommendedByAI?: boolean;
  cargoPhotoAttached?: boolean;
}

export default function App() {
  const [isDarkMode, setIsDarkMode] = useState<boolean>(false);
  const [appMode, setAppMode] = useState<AppMode>('user');
  const [activeTab, setActiveTab] = useState<TabId>('home');
  const [driverTab, setDriverTab] = useState<DriverTabId>('jobs');
  const [currentLocation, setCurrentLocation] = useState<MalangLocation>(MALANG_LOCATIONS[0]);
  const [userProfile, setUserProfile] = useState<UserProfile>({
    name: 'Raka Pratama',
    email: 'raka.pratama@student.ub.ac.id',
    phone: '0857-9012-3488',
    campusOrJob: 'Universitas Brawijaya (UB)',
    nimOrId: '235150201111042',
    ktmVerified: true,
    avatarUrl: USER_AVATAR_URL,
  });
  const [driverProfile, setDriverProfile] = useState<DriverProfile>(PRIMARY_DRIVER);
  const [driverBalance, setDriverBalance] = useState<number>(645000);
  const [driverTripsToday, setDriverTripsToday] = useState<number>(3);
  const [walletBalance, setWalletBalance] = useState<number>(250000);
  const [walletHistory, setWalletHistory] = useState<WalletTransaction[]>(INITIAL_WALLET_HISTORY);
  const [notifications, setNotifications] = useState<NotificationItem[]>(INITIAL_NOTIFICATIONS);
  const [orders, setOrders] = useState<OrderRecord[]>(INITIAL_ORDERS);
  const [chatThreads, setChatThreads] = useState<ChatThread[]>(INITIAL_CHAT_THREADS);
  const [activeChatThreadId, setActiveChatThreadId] = useState<string | null>(null);
  const [relokaPoints, setRelokaPoints] = useState<number>(1250);
  const [web3Wallet, setWeb3Wallet] = useState<Web3WalletState>({
    connected: false,
    network: 'Polygon PoS',
    rlkBalance: 245,
  });
  const [savedAddresses, setSavedAddresses] = useState<SavedAddress[]>(INITIAL_SAVED_ADDRESSES);

  // Flow overlays
  const [bookingPreset, setBookingPreset] = useState<BookingPreset | null>(null);
  const [isBookingOpen, setIsBookingOpen] = useState<boolean>(false);
  const [isVolumeCalcOpen, setIsVolumeCalcOpen] = useState<boolean>(false);
  const [isAIScannerOpen, setIsAIScannerOpen] = useState<boolean>(false);
  const [isAIChatOpen, setIsAIChatOpen] = useState<boolean>(false);
  const [trackingOrderId, setTrackingOrderId] = useState<string | null>(null);
  const [globalToast, setGlobalToast] = useState<string>('');

  const showToast = (msg: string) => {
    setGlobalToast(msg);
    setTimeout(() => setGlobalToast(''), 2800);
  };

  useEffect(() => {
    document.documentElement.classList.toggle('dark', isDarkMode);
  }, [isDarkMode]);

  const handleToggleDarkMode = () => {
    setIsDarkMode((prev) => {
      const next = !prev;
      showToast(next ? 'Mode Gelap diaktifkan' : 'Mode Terang diaktifkan');
      return next;
    });
  };

  const activeOrder =
    orders.find(
      (o) =>
        o.status === 'searching' ||
        o.status === 'pickup' ||
        o.status === 'loading' ||
        o.status === 'transit'
    ) || null;

  const trackingOrder = orders.find((o) => o.id === trackingOrderId) || null;

  const handleTopUp = (amount: number) => {
    setWalletBalance((prev) => prev + amount);
    setWalletHistory((prev) => [
      {
        id: `tx-${Date.now()}`,
        title: 'Isi Saldo RelokaPay Instan',
        date: 'Baru saja',
        amount,
        type: 'topup',
      },
      ...prev,
    ]);
    showToast(`Saldo RelokaPay bertambah ${formatRupiah(amount)}`);
  };

  const handleMarkAllRead = () => {
    setNotifications((prev) => prev.map((n) => ({ ...n, unread: false })));
  };

  const handleStartBooking = (preset?: BookingPreset) => {
    setBookingPreset({
      pickupId: currentLocation.id,
      ...preset,
    });
    setIsBookingOpen(true);
  };

  const handleConfirmOrder = (newOrder: OrderRecord) => {
    if (newOrder.paymentMethod === 'relokapay') {
      setWalletBalance((prev) => Math.max(0, prev - newOrder.totalPrice));
      setWalletHistory((prev) => [
        {
          id: `tx-${Date.now()}`,
          title: `Pembayaran Order #${newOrder.id}`,
          date: 'Baru saja',
          amount: -newOrder.totalPrice,
          type: 'payment',
        },
        ...prev,
      ]);
    }

    setOrders((prev) => [{ ...newOrder, driver: driverProfile }, ...prev]);
    setIsBookingOpen(false);
    setBookingPreset(null);

    if (newOrder.status === 'scheduled') {
      setActiveTab('orders');
      showToast(`Pindahan terjadwal #${newOrder.id} berhasil dibuat!`);
    } else {
      setTrackingOrderId(newOrder.id);
      // Add automatic welcome message to driver chat thread
      setChatThreads((prev) =>
        prev.map((t) =>
          t.id === 'thread-budi'
            ? {
                ...t,
                unread: t.unread + 1,
                messages: [
                  ...t.messages,
                  {
                    id: `m-${Date.now()}`,
                    sender: 'driver',
                    text: `Pesanan #${newOrder.id} diterima! Saya segera menuju ${newOrder.pickup.name.split(' (')[0]} ya Mas.`,
                    timestamp: '09:42',
                  },
                ],
              }
            : t
        )
      );
    }
  };

  const handleUpdateOrderStatus = useCallback(
    (orderId: string, status: OrderStatus) => {
      setOrders((prev) =>
        prev.map((o) => {
          if (o.id !== orderId) return o;
          if (status === 'completed' && o.status !== 'completed') {
            setDriverBalance((b) => b + Math.round(o.totalPrice * 0.85));
            setDriverTripsToday((t) => t + 1);
          }
          return { ...o, status };
        })
      );
    },
    []
  );

  const handleSaveManifest = (
    orderId: string,
    manifestHash: string,
    checklist: ManifestChecklistItem[]
  ) => {
    setOrders((prev) =>
      prev.map((o) =>
        o.id === orderId
          ? {
              ...o,
              manifestHash,
              manifestTimestamp: 'Baru saja · 09:43 WIB',
              manifestChecklist: checklist,
            }
          : o
      )
    );
    setWeb3Wallet((prev) => ({ ...prev, rlkBalance: prev.rlkBalance + 10 }));
    showToast('Berita Acara Digital tercatat On-Chain! +10 RLK Token.');
  };

  const handleCompleteWithReview = (
    orderId: string,
    rating: number,
    tipAmount: number,
    tags: string[]
  ) => {
    const targetOrder = orders.find((o) => o.id === orderId);
    const earnedRlk = targetOrder?.rlkEarned || 25;

    setOrders((prev) =>
      prev.map((o) =>
        o.id === orderId
          ? {
              ...o,
              status: 'completed',
              rating,
              tipAmount,
              reviewTags: tags,
              escrowStatus: o.escrowProtected !== false ? 'RELEASED' : o.escrowStatus,
              escrowReleasedAt:
                o.escrowProtected !== false ? 'Baru saja · 09:45 WIB' : o.escrowReleasedAt,
            }
          : o
      )
    );

    if (tipAmount > 0 && walletBalance >= tipAmount) {
      setWalletBalance((prev) => prev - tipAmount);
      setWalletHistory((prev) => [
        {
          id: `tx-tip-${Date.now()}`,
          title: `Tip Driver Order #${orderId}`,
          date: 'Baru saja',
          amount: -tipAmount,
          type: 'payment',
        },
        ...prev,
      ]);
    }

    setRelokaPoints((prev) => prev + 150);
    setWeb3Wallet((prev) => ({ ...prev, rlkBalance: prev.rlkBalance + earnedRlk }));
    setTrackingOrderId(null);
    setActiveTab('orders');
    showToast(`Escrow cair! +150 RelokaPoints & +${earnedRlk} RLK Token.`);
  };

  const handleCancelScheduled = (orderId: string) => {
    setOrders((prev) => prev.filter((o) => o.id !== orderId));
    showToast(`Jadwal pindahan #${orderId} dibatalkan.`);
  };

  const handleSelectChatThread = (threadId: string | null) => {
    setActiveChatThreadId(threadId);
    if (threadId) {
      setChatThreads((prev) =>
        prev.map((t) => (t.id === threadId ? { ...t, unread: 0 } : t))
      );
    }
  };

  const handleSendChatMessage = (threadId: string, text: string) => {
    const nowTime = '09:43';
    setChatThreads((prev) =>
      prev.map((t) =>
        t.id === threadId
          ? {
              ...t,
              messages: [
                ...t.messages,
                {
                  id: `u-${Date.now()}`,
                  sender: 'user',
                  text,
                  timestamp: nowTime,
                },
              ],
            }
          : t
      )
    );

    // Simulated contextual reply
    setTimeout(() => {
      const lower = text.toLowerCase();
      let reply = 'Siap Mas, segera saya proses dan meluncur ke lokasi.';
      if (threadId === 'thread-cs') {
        reply =
          'Terima kasih sudah menghubungi Reloka Care Malang. Tim kami siap membantu kendala pindahanmu!';
      } else if (lower.includes('posisi') || lower.includes('mana')) {
        reply = 'Saya sudah dekat perempatan Jl. Sumbersari Mas, sekitar 3 menit lagi sampai.';
      } else if (lower.includes('pecah') || lower.includes('hati')) {
        reply = 'Siap Mas, saya bawa selimut pelindung & tali pengikat ekstra biar aman.';
      } else if (lower.includes('depan') || lower.includes('turun')) {
        reply = 'Mantap Mas, saya sudah nyalakan lampu hazard di depan gerbang.';
      }

      setChatThreads((prev) =>
        prev.map((t) =>
          t.id === threadId
            ? {
                ...t,
                messages: [
                  ...t.messages,
                  {
                    id: `d-${Date.now()}`,
                    sender: 'driver',
                    text: reply,
                    timestamp: nowTime,
                  },
                ],
              }
            : t
        )
      );
    }, 700);
  };

  const handleRedeemPoints = (cost: number) => {
    setRelokaPoints((prev) => Math.max(0, prev - cost));
    setWalletBalance((prev) => prev + 15000);
    setWalletHistory((prev) => [
      {
        id: `tx-pts-${Date.now()}`,
        title: 'Tukar 500 RelokaPoints',
        date: 'Baru saja',
        amount: 15000,
        type: 'cashback',
      },
      ...prev,
    ]);
  };

  const handleRedeemRlk = (cost: number) => {
    setWeb3Wallet((prev) => ({ ...prev, rlkBalance: Math.max(0, prev.rlkBalance - cost) }));
    setWalletBalance((prev) => prev + 15000);
    setWalletHistory((prev) => [
      {
        id: `tx-rlk-${Date.now()}`,
        title: 'Tukar 100 RLK Token',
        date: 'Baru saja',
        amount: 15000,
        type: 'cashback',
      },
      ...prev,
    ]);
    showToast('100 RLK berhasil ditukar menjadi Rp 15.000!');
  };

  const unreadChatCount = chatThreads.reduce((acc, t) => acc + t.unread, 0);
  const activeOrderCount = orders.filter(
    (o) =>
      o.status === 'searching' ||
      o.status === 'pickup' ||
      o.status === 'loading' ||
      o.status === 'transit'
  ).length;

  const overlayContent = isAIScannerOpen ? (
    <RelokaAIScannerModal
      onClose={() => setIsAIScannerOpen(false)}
      onApplyScanResult={({ fleetId, quantities, cargoChips }) => {
        setIsAIScannerOpen(false);
        handleStartBooking({
          fleetId,
          serviceId: fleetId === 'pickup_bak' || fleetId === 'truk_engkel' ? 'apartemen' : 'kost',
          cargoItems: cargoChips,
          volumeQuantities: quantities,
          recommendedByAI: true,
          cargoPhotoAttached: true,
        });
      }}
    />
  ) : isAIChatOpen ? (
    <RelokaAIChatModal
      onClose={() => setIsAIChatOpen(false)}
      onOpenAIScanner={() => {
        setIsAIChatOpen(false);
        setIsAIScannerOpen(true);
      }}
      onStartQuickBooking={(preset) => {
        setIsAIChatOpen(false);
        handleStartBooking({
          serviceId: 'kost',
          ...preset,
        });
      }}
    />
  ) : isVolumeCalcOpen ? (
    <VolumeCalculatorModal
      onClose={() => setIsVolumeCalcOpen(false)}
      onApplyRecommendation={({ fleetId, quantities, cargoChips }) => {
        setIsVolumeCalcOpen(false);
        handleStartBooking({
          fleetId,
          serviceId: fleetId === 'pickup_bak' || fleetId === 'truk_engkel' ? 'apartemen' : 'kost',
          cargoItems: cargoChips,
          volumeQuantities: quantities,
          recommendedByCalc: true,
        });
      }}
    />
  ) : isBookingOpen ? (
    <BookingFlowModal
      initialPreset={bookingPreset || undefined}
      walletBalance={walletBalance}
      onTopUpQuick={handleTopUp}
      onClose={() => setIsBookingOpen(false)}
      onConfirmOrder={handleConfirmOrder}
    />
  ) : trackingOrder ? (
    <LiveTrackingScreen
      order={trackingOrder}
      onUpdateStatus={handleUpdateOrderStatus}
      onSaveManifest={handleSaveManifest}
      onCompleteWithReview={handleCompleteWithReview}
      onOpenChatWithDriver={() => {
        setTrackingOrderId(null);
        setActiveTab('chat');
        handleSelectChatThread('thread-budi');
      }}
      onClose={() => setTrackingOrderId(null)}
    />
  ) : null;

  const customerThread =
    chatThreads.find((t) => t.id === 'thread-budi') || chatThreads[0];

  const handleSendDriverChatMessage = (text: string) => {
    setChatThreads((prev) =>
      prev.map((t) =>
        t.id === 'thread-budi'
          ? {
              ...t,
              unread: t.unread + 1,
              messages: [
                ...t.messages,
                {
                  id: `drv-${Date.now()}`,
                  sender: 'driver',
                  text,
                  timestamp: '09:44',
                },
              ],
            }
          : t
      )
    );
  };

  const handleSwitchMode = (mode: AppMode) => {
    setAppMode(mode);
    setIsBookingOpen(false);
    setIsVolumeCalcOpen(false);
    setIsAIScannerOpen(false);
    setIsAIChatOpen(false);
    setTrackingOrderId(null);
    showToast(
      mode === 'driver'
        ? 'Beralih ke Mode Mitra Driver RELOKA'
        : 'Beralih ke Mode User RELOKA'
    );
  };

  const showFloatingAI =
    appMode === 'user' &&
    activeTab !== 'chat' &&
    !isBookingOpen &&
    !isVolumeCalcOpen &&
    !isAIScannerOpen &&
    !isAIChatOpen &&
    !trackingOrder;

  return (
    <DeviceShell
      appMode={appMode}
      onSwitchMode={handleSwitchMode}
      isDarkMode={isDarkMode}
      onToggleDarkMode={handleToggleDarkMode}
      activeTab={activeTab}
      onTabChange={(tab) => {
        setActiveTab(tab);
        if (tab !== 'chat') setActiveChatThreadId(null);
      }}
      driverTab={driverTab}
      onDriverTabChange={setDriverTab}
      unreadChatCount={unreadChatCount}
      activeOrderCount={activeOrderCount}
      driverPendingJobCount={activeOrderCount > 0 ? activeOrderCount : 1}
      hideBottomNav={
        appMode === 'user' && Boolean(activeTab === 'chat' && activeChatThreadId)
      }
      floatingAction={
        showFloatingAI ? (
          <button
            type="button"
            onClick={() => setIsAIChatOpen(true)}
            aria-label="Tanya RelokaAI"
            className="absolute right-4 bottom-[80px] z-20 flex h-11 items-center gap-2 rounded-2xl bg-gradient-to-r from-[#2563EB] to-indigo-600 px-3.5 text-xs font-extrabold text-white shadow-lg shadow-blue-600/30 transition-transform hover:scale-[1.02] active:scale-95"
          >
            <Bot className="h-4 w-4" />
            Tanya RelokaAI
          </button>
        ) : null
      }
      overlay={
        <>
          {appMode === 'user' ? overlayContent : null}
          {globalToast && (
            <div className="pointer-events-none absolute top-11 left-4 right-4 z-50 rounded-2xl bg-[#0F172A] dark:bg-slate-800 border border-transparent dark:border-slate-700 px-4 py-2.5 text-center text-xs font-semibold text-white shadow-lg">
              {globalToast}
            </div>
          )}
        </>
      }
    >
      {appMode === 'driver' ? (
        <DriverModeView
          driverTab={driverTab}
          driverProfile={driverProfile}
          isDarkMode={isDarkMode}
          onToggleDarkMode={handleToggleDarkMode}
          onUpdateDriverProfile={(updated) => {
            setDriverProfile(updated);
            setChatThreads((prev) =>
              prev.map((t) =>
                t.id === 'thread-budi'
                  ? {
                      ...t,
                      name: updated.name,
                      plate: updated.plate,
                      role: `Mitra Driver · ${updated.plate}`,
                    }
                  : t
              )
            );
            showToast('Profil Mitra Driver diperbarui');
          }}
          userProfile={userProfile}
          orders={orders}
          onAcceptOrCreateSampleOrder={(sampleOrder) => {
            setOrders((prev) => [{ ...sampleOrder, driver: driverProfile }, ...prev]);
            showToast(`Order #${sampleOrder.id} diterima! Menuju lokasi jemput.`);
          }}
          onUpdateOrderStatus={(orderId, status) => {
            handleUpdateOrderStatus(orderId, status);
            if (status === 'completed') {
              showToast(`Pengantaran #${orderId} selesai! Saldo mitra bertambah.`);
            }
          }}
          driverBalance={driverBalance}
          driverTripsToday={driverTripsToday}
          onWithdrawEarnings={(amt, bank) => {
            setDriverBalance((prev) => Math.max(0, prev - amt));
            showToast(`Penarikan ${formatRupiah(amt)} ke ${bank.split(' ·')[0]} diproses!`);
          }}
          customerChatThread={customerThread}
          onSendDriverMessage={handleSendDriverChatMessage}
          onSwitchToUserMode={() => handleSwitchMode('user')}
        />
      ) : (
        <>
          {activeTab === 'home' && (
            <HomeScreen
              currentLocation={currentLocation}
              onLocationChange={(loc) => {
                setCurrentLocation(loc);
                showToast(`Lokasi diubah ke ${loc.name.split(' (')[0]}`);
              }}
              isDarkMode={isDarkMode}
              onToggleDarkMode={handleToggleDarkMode}
              walletBalance={walletBalance}
              walletHistory={walletHistory}
              onTopUp={handleTopUp}
              notifications={notifications}
              onMarkAllRead={handleMarkAllRead}
              activeOrder={activeOrder}
              onOpenTracking={() => activeOrder && setTrackingOrderId(activeOrder.id)}
              onStartBooking={handleStartBooking}
              onOpenVolumeCalculator={() => setIsVolumeCalcOpen(true)}
              onOpenAIScanner={() => setIsAIScannerOpen(true)}
            />
          )}

          {activeTab === 'orders' && (
            <OrdersScreen
              orders={orders}
              onTrackOrder={(order) => setTrackingOrderId(order.id)}
              onRebookOrder={(preset) => handleStartBooking(preset)}
              onCancelScheduled={handleCancelScheduled}
            />
          )}

          {activeTab === 'chat' && (
            <ChatScreen
              threads={chatThreads}
              activeThreadId={activeChatThreadId}
              onSelectThread={handleSelectChatThread}
              onSendMessage={handleSendChatMessage}
            />
          )}

          {activeTab === 'profile' && (
            <ProfileScreen
              userProfile={userProfile}
              onUpdateProfile={(updated) => {
                setUserProfile(updated);
                showToast('Profil akun berhasil disimpan!');
              }}
              onSwitchToDriverMode={() => handleSwitchMode('driver')}
              isDarkMode={isDarkMode}
              onToggleDarkMode={handleToggleDarkMode}
              relokaPoints={relokaPoints}
              onRedeemPoints={(cost) => handleRedeemPoints(cost)}
              web3Wallet={web3Wallet}
              onConnectWallet={(provider) => {
                setWeb3Wallet((prev) => ({
                  ...prev,
                  connected: true,
                  provider,
                  address: '0x71C...9A4F',
                }));
                showToast(`${provider} terhubung ke RelokaChain!`);
              }}
              onDisconnectWallet={() => {
                setWeb3Wallet((prev) => ({
                  ...prev,
                  connected: false,
                  provider: undefined,
                  address: undefined,
                }));
                showToast('Koneksi wallet Web3 diputus.');
              }}
              onSwitchWeb3Network={(net: BlockchainNetwork) => {
                setWeb3Wallet((prev) => ({ ...prev, network: net }));
                showToast(`Jaringan Web3 dialihkan ke ${net}`);
              }}
              onRedeemRlk={handleRedeemRlk}
              savedAddresses={savedAddresses}
              onAddAddress={(addr) => {
                setSavedAddresses((prev) => [addr, ...prev]);
                showToast(`Alamat "${addr.label}" disimpan`);
              }}
              onDeleteAddress={(id) => {
                setSavedAddresses((prev) => prev.filter((a) => a.id !== id));
              }}
              onBookFromAddress={(locationId) =>
                handleStartBooking({ pickupId: locationId, serviceId: 'kost' })
              }
              onOpenSupportChat={() => {
                setActiveTab('chat');
                handleSelectChatThread('thread-cs');
              }}
            />
          )}
        </>
      )}
    </DeviceShell>
  );
}
