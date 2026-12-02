package id.reloka.app.viewmodel

import androidx.lifecycle.ViewModel
import id.reloka.app.data.RelokaRepository
import id.reloka.app.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.random.Random

data class RelokaUiState(
    val isDarkMode: Boolean = false,
    val appMode: AppMode = AppMode.USER,
    val activeUserTab: UserTab = UserTab.HOME,
    val activeDriverTab: DriverTab = DriverTab.JOBS,
    val currentLocation: MalangLocation = RelokaRepository.malangLocations.first(),
    val userProfile: UserProfile = RelokaRepository.defaultUser,
    val driverProfile: DriverProfile = RelokaRepository.defaultDriver,
    val walletBalance: Int = 250000,
    val walletHistory: List<WalletTransaction> = RelokaRepository.initialWalletHistory,
    val driverBalance: Int = 645000,
    val driverTripsToday: Int = 3,
    val isDriverOnline: Boolean = true,
    val relokaPoints: Int = 1250,
    val orders: List<OrderRecord> = RelokaRepository.initialOrders,
    val chatThreads: List<ChatThread> = RelokaRepository.initialChatThreads,
    val activeChatThreadId: String? = null,
    val savedAddresses: List<SavedAddress> = RelokaRepository.initialSavedAddresses,
    val isBookingOpen: Boolean = false,
    val isVolumeCalcOpen: Boolean = false,
    val trackingOrderId: String? = null,
    val presetServiceId: ServiceId = ServiceId.KOST,
    val presetFleetId: FleetId = FleetId.BLIND_VAN,
    val presetPickupId: String = "sumbersari",
    val presetDropoffId: String = "suhat",
    val presetVoucher: String = "",
    val presetCargoItems: List<String> = listOf("Kasur", "Kardus Pakaian"),
    val volumeQuantities: Map<String, Int> = mapOf("kardus_sedang" to 4, "koper_besar" to 1, "kasur_lipat" to 1),
    val recommendedByCalc: Boolean = false,
    val toastMessage: String? = null
)

class RelokaViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(RelokaUiState())
    val uiState: StateFlow<RelokaUiState> = _uiState.asStateFlow()

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    fun toggleDarkMode() {
        _uiState.update {
            val next = !it.isDarkMode
            it.copy(
                isDarkMode = next,
                toastMessage = if (next) "Mode Gelap diaktifkan" else "Mode Terang diaktifkan"
            )
        }
    }

    fun switchAppMode(mode: AppMode) {
        _uiState.update {
            it.copy(
                appMode = mode,
                isBookingOpen = false,
                isVolumeCalcOpen = false,
                trackingOrderId = null,
                toastMessage = if (mode == AppMode.DRIVER) {
                    "Beralih ke Mode Mitra Driver RELOKA"
                } else {
                    "Beralih ke Mode User RELOKA"
                }
            )
        }
    }

    fun selectUserTab(tab: UserTab) {
        _uiState.update {
            it.copy(
                activeUserTab = tab,
                activeChatThreadId = if (tab != UserTab.CHAT) null else it.activeChatThreadId
            )
        }
    }

    fun selectDriverTab(tab: DriverTab) {
        _uiState.update { it.copy(activeDriverTab = tab) }
    }

    fun toggleDriverOnline(online: Boolean) {
        _uiState.update { it.copy(isDriverOnline = online) }
    }

    fun setCurrentLocation(loc: MalangLocation) {
        _uiState.update {
            it.copy(
                currentLocation = loc,
                toastMessage = "Lokasi diubah ke ${loc.name.substringBefore(" (")}"
            )
        }
    }

    fun topUpWallet(amount: Int) {
        _uiState.update {
            it.copy(
                walletBalance = it.walletBalance + amount,
                walletHistory = listOf(
                    WalletTransaction("tx-${System.currentTimeMillis()}", "Isi Saldo RelokaPay Instan", "Baru saja", amount)
                ) + it.walletHistory,
                toastMessage = "Saldo RelokaPay bertambah ${RelokaRepository.formatRupiah(amount)}"
            )
        }
    }

    fun openBooking(
        serviceId: ServiceId = ServiceId.KOST,
        fleetId: FleetId = serviceId.defaultFleet,
        pickupId: String = _uiState.value.currentLocation.id,
        dropoffId: String = "suhat",
        voucherCode: String = "",
        cargoItems: List<String> = listOf("Kasur", "Kardus Pakaian"),
        recommendedByCalc: Boolean = false
    ) {
        _uiState.update {
            it.copy(
                isBookingOpen = true,
                isVolumeCalcOpen = false,
                presetServiceId = serviceId,
                presetFleetId = fleetId,
                presetPickupId = pickupId,
                presetDropoffId = dropoffId,
                presetVoucher = voucherCode,
                presetCargoItems = cargoItems,
                recommendedByCalc = recommendedByCalc
            )
        }
    }

    fun closeBooking() {
        _uiState.update { it.copy(isBookingOpen = false) }
    }

    fun openVolumeCalculator() {
        _uiState.update { it.copy(isVolumeCalcOpen = true) }
    }

    fun closeVolumeCalculator() {
        _uiState.update { it.copy(isVolumeCalcOpen = false) }
    }

    fun applyVolumeRecommendation(
        fleetId: FleetId,
        quantities: Map<String, Int>,
        chips: List<String>
    ) {
        val service = if (fleetId == FleetId.PICKUP_BAK || fleetId == FleetId.TRUK_ENGKEL) {
            ServiceId.APARTEMEN
        } else {
            ServiceId.KOST
        }
        _uiState.update {
            it.copy(
                volumeQuantities = quantities,
                isVolumeCalcOpen = false
            )
        }
        openBooking(
            serviceId = service,
            fleetId = fleetId,
            cargoItems = chips.ifEmpty { listOf("Kasur", "Kardus Pakaian") },
            recommendedByCalc = true
        )
    }

    fun confirmOrder(order: OrderRecord) {
        _uiState.update { state ->
            val updatedWallet = if (order.paymentMethod == PaymentMethod.RELOKAPAY) {
                (state.walletBalance - order.totalPrice).coerceAtLeast(0)
            } else {
                state.walletBalance
            }
            val updatedHistory = if (order.paymentMethod == PaymentMethod.RELOKAPAY) {
                listOf(
                    WalletTransaction("tx-${System.currentTimeMillis()}", "Pembayaran Order #${order.id}", "Baru saja", -order.totalPrice)
                ) + state.walletHistory
            } else {
                state.walletHistory
            }

            val updatedThreads = if (order.status != OrderStatus.SCHEDULED) {
                state.chatThreads.map { t ->
                    if (t.id == "thread-budi") {
                        t.copy(
                            unread = t.unread + 1,
                            messages = t.messages + ChatMessage(
                                "m-${System.currentTimeMillis()}",
                                ChatSender.DRIVER,
                                "Pesanan #${order.id} diterima! Saya segera menuju ${order.pickup.name.substringBefore(" (")} ya Mas.",
                                "09:42"
                            )
                        )
                    } else t
                }
            } else state.chatThreads

            state.copy(
                walletBalance = updatedWallet,
                walletHistory = updatedHistory,
                orders = listOf(order.copy(driver = state.driverProfile)) + state.orders,
                chatThreads = updatedThreads,
                isBookingOpen = false,
                activeUserTab = if (order.status == OrderStatus.SCHEDULED) UserTab.ORDERS else state.activeUserTab,
                trackingOrderId = if (order.status == OrderStatus.SCHEDULED) null else order.id,
                toastMessage = if (order.status == OrderStatus.SCHEDULED) {
                    "Pindahan terjadwal #${order.id} berhasil dibuat!"
                } else null
            )
        }
    }

    fun openTracking(orderId: String) {
        _uiState.update { it.copy(trackingOrderId = orderId) }
    }

    fun closeTracking() {
        _uiState.update { it.copy(trackingOrderId = null) }
    }

    fun updateOrderStatus(orderId: String, newStatus: OrderStatus) {
        _uiState.update { state ->
            var addedEarnings = 0
            var addedTrip = 0
            val updatedOrders = state.orders.map { ord ->
                if (ord.id == orderId) {
                    if (newStatus == OrderStatus.COMPLETED && ord.status != OrderStatus.COMPLETED) {
                        addedEarnings = (ord.totalPrice * 0.85).toInt()
                        addedTrip = 1
                    }
                    ord.copy(status = newStatus)
                } else ord
            }
            state.copy(
                orders = updatedOrders,
                driverBalance = state.driverBalance + addedEarnings,
                driverTripsToday = state.driverTripsToday + addedTrip,
                toastMessage = if (newStatus == OrderStatus.COMPLETED) {
                    "Pengantaran #$orderId selesai!"
                } else null
            )
        }
    }

    fun completeOrderWithReview(orderId: String, rating: Int, tipAmount: Int) {
        _uiState.update { state ->
            val deductTip = if (tipAmount > 0 && state.walletBalance >= tipAmount) tipAmount else 0
            state.copy(
                orders = state.orders.map {
                    if (it.id == orderId) it.copy(status = OrderStatus.COMPLETED, rating = rating, tipAmount = tipAmount)
                    else it
                },
                walletBalance = state.walletBalance - deductTip,
                relokaPoints = state.relokaPoints + 150,
                trackingOrderId = null,
                activeUserTab = UserTab.ORDERS,
                toastMessage = "Terima kasih! +150 RelokaPoints ditambahkan."
            )
        }
    }

    fun acceptIncomingDriverSampleOrder() {
        val state = _uiState.value
        val sample = OrderRecord(
            id = "RLK-${26310 + Random.nextInt(80)}",
            createdAt = "Baru saja · 09:42",
            serviceId = ServiceId.APARTEMEN,
            fleetId = FleetId.PICKUP_BAK,
            pickup = RelokaRepository.malangLocations[0],
            dropoff = RelokaRepository.malangLocations[7],
            pickupFloor = "Lantai 2 Tanpa Lift",
            dropoffFloor = "Lantai 1 (Akses Mudah)",
            distanceKm = 7.4,
            durationMin = 23,
            helpersCount = 1,
            packingBundle = true,
            insurance = true,
            cargoItems = listOf("Kasur", "Kulkas", "Kardus Pakaian"),
            driverNotes = "Masuk gang depan Indomaret Sumbersari.",
            discountAmount = 15000,
            paymentMethod = PaymentMethod.RELOKAPAY,
            baseFare = 115000,
            distanceFare = 35100,
            addonsFare = 65000,
            totalPrice = 200100,
            status = OrderStatus.PICKUP,
            driver = state.driverProfile
        )
        _uiState.update {
            it.copy(
                orders = listOf(sample) + it.orders,
                toastMessage = "Order #${sample.id} diterima! Menuju titik jemput."
            )
        }
    }

    fun withdrawDriverEarnings(amount: Int, bankLabel: String) {
        _uiState.update {
            it.copy(
                driverBalance = (it.driverBalance - amount).coerceAtLeast(0),
                toastMessage = "Penarikan ${RelokaRepository.formatRupiah(amount)} ke $bankLabel diproses!"
            )
        }
    }

    fun selectChatThread(threadId: String?) {
        _uiState.update { state ->
            state.copy(
                activeChatThreadId = threadId,
                chatThreads = state.chatThreads.map { t ->
                    if (t.id == threadId) t.copy(unread = 0) else t
                }
            )
        }
    }

    fun sendUserChatMessage(threadId: String, text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val reply = when {
            threadId == "thread-cs" -> "Terima kasih menghubungi Reloka Care Malang. Tim kami siap membantu!"
            trimmed.contains("posisi", true) || trimmed.contains("mana", true) -> "Saya sudah dekat perempatan Jl. Sumbersari Mas, sekitar 3 menit lagi sampai."
            trimmed.contains("pecah", true) || trimmed.contains("hati", true) -> "Siap Mas, saya bawa selimut pelindung & tali pengikat ekstra."
            else -> "Siap Mas, segera saya proses dan meluncur ke lokasi."
        }
        _uiState.update { state ->
            state.copy(
                chatThreads = state.chatThreads.map { t ->
                    if (t.id == threadId) {
                        t.copy(
                            messages = t.messages +
                                ChatMessage("u-${System.currentTimeMillis()}", ChatSender.USER, trimmed, "09:43") +
                                ChatMessage("d-${System.currentTimeMillis() + 1}", ChatSender.DRIVER, reply, "09:43")
                        )
                    } else t
                }
            )
        }
    }

    fun sendDriverChatMessage(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        _uiState.update { state ->
            state.copy(
                chatThreads = state.chatThreads.map { t ->
                    if (t.id == "thread-budi") {
                        t.copy(
                            unread = t.unread + 1,
                            messages = t.messages + ChatMessage("drv-${System.currentTimeMillis()}", ChatSender.DRIVER, trimmed, "09:44")
                        )
                    } else t
                }
            )
        }
    }

    fun updateUserProfile(updated: UserProfile) {
        _uiState.update {
            it.copy(
                userProfile = updated,
                toastMessage = "Profil akun berhasil disimpan!"
            )
        }
    }

    fun updateDriverProfile(updated: DriverProfile) {
        _uiState.update { state ->
            state.copy(
                driverProfile = updated,
                chatThreads = state.chatThreads.map { t ->
                    if (t.id == "thread-budi") {
                        t.copy(name = updated.name, role = "Mitra Driver · ${updated.plate}")
                    } else t
                },
                toastMessage = "Profil Mitra Driver diperbarui"
            )
        }
    }

    fun redeemPoints(cost: Int) {
        _uiState.update { state ->
            if (state.relokaPoints < cost) {
                state.copy(toastMessage = "RelokaPoints belum mencukupi.")
            } else {
                state.copy(
                    relokaPoints = state.relokaPoints - cost,
                    walletBalance = state.walletBalance + 15000,
                    walletHistory = listOf(
                        WalletTransaction("tx-${System.currentTimeMillis()}", "Tukar $cost RelokaPoints", "Baru saja", 15000)
                    ) + state.walletHistory,
                    toastMessage = "Berhasil tukar $cost poin ke Saldo RelokaPay Rp 15.000!"
                )
            }
        }
    }

    fun addSavedAddress(address: SavedAddress) {
        _uiState.update {
            it.copy(
                savedAddresses = listOf(address) + it.savedAddresses,
                toastMessage = "Alamat \"${address.label}\" disimpan"
            )
        }
    }

    fun deleteSavedAddress(id: String) {
        _uiState.update { state ->
            state.copy(savedAddresses = state.savedAddresses.filterNot { it.id == id })
        }
    }

    fun cancelScheduledOrder(orderId: String) {
        _uiState.update { state ->
            state.copy(
                orders = state.orders.filterNot { it.id == orderId },
                toastMessage = "Jadwal pindahan #$orderId dibatalkan."
            )
        }
    }
}
