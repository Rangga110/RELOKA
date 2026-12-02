package id.reloka.app.model

enum class AppMode { USER, DRIVER }

enum class UserTab(val label: String) {
    HOME("Beranda"),
    ORDERS("Pesanan"),
    CHAT("Chat"),
    PROFILE("Akun")
}

enum class DriverTab(val label: String) {
    JOBS("Orderan"),
    EARNINGS("Dompet"),
    CHAT("Chat"),
    PROFILE("Mitra")
}

enum class ServiceId(
    val title: String,
    val subtitle: String,
    val vehicleLabel: String,
    val defaultFleet: FleetId,
    val defaultHelpers: Int,
    val defaultPacking: Boolean
) {
    KOST("Pindahan Kost", "Kardus, koper & meja lipat", "Motor / Blind Van", FleetId.BLIND_VAN, 0, false),
    APARTEMEN("Pindahan Apartemen", "Kontrakan & unit full isi", "Pickup Bak / Van", FleetId.PICKUP_BAK, 1, false),
    BARANG_BESAR("Angkut Barang Besar", "Lemari, kulkas & kasur", "Engkel Box / CDE", FleetId.TRUK_ENGKEL, 1, false),
    PACKING("Jasa Packing & Tenaga", "Kardus, bubble wrap & helper", "Paket Lengkap", FleetId.PICKUP_BAK, 2, true)
}

enum class FleetId(
    val fleetName: String,
    val shortName: String,
    val maxWeight: String,
    val dimensions: String,
    val description: String,
    val basePrice: Int,
    val perKmRate: Int,
    val etaMinutes: Int,
    val capacityM3: Double,
    val capacityKg: Int
) {
    MOTOR_BOX(
        fleetName = "Motor Box / Kurir",
        shortName = "Motor Box",
        maxWeight = "Maks. 50 kg",
        dimensions = "60 x 50 x 50 cm",
        description = "Ideal untuk 2-3 kardus pakaian, rice cooker & koper kabin",
        basePrice = 18000,
        perKmRate = 2500,
        etaMinutes = 5,
        capacityM3 = 0.25,
        capacityKg = 50
    ),
    BLIND_VAN(
        fleetName = "Blind Van / City Car",
        shortName = "Blind Van",
        maxWeight = "Maks. 500 kg",
        dimensions = "210 x 135 x 120 cm",
        description = "Muat koper besar, kasur lipat, meja belajar & 6+ kardus aman dari hujan",
        basePrice = 65000,
        perKmRate = 4500,
        etaMinutes = 8,
        capacityM3 = 3.4,
        capacityKg = 500
    ),
    PICKUP_BAK(
        fleetName = "Pickup Bak / Box",
        shortName = "Pickup Bak",
        maxWeight = "Maks. 1.000 kg",
        dimensions = "240 x 160 x 140 cm",
        description = "Muat lemari 2 pintu, kulkas, mesin cuci & kasur springbed Queen",
        basePrice = 115000,
        perKmRate = 6500,
        etaMinutes = 10,
        capacityM3 = 5.4,
        capacityKg = 1000
    ),
    TRUK_ENGKEL(
        fleetName = "Truk Engkel (CDE)",
        shortName = "Truk Engkel",
        maxWeight = "Maks. 2.000 kg",
        dimensions = "320 x 175 x 175 cm",
        description = "Pindahan 1 rumah penuh, sofa set, lemari besar & banyak perabot",
        basePrice = 240000,
        perKmRate = 9500,
        etaMinutes = 15,
        capacityM3 = 9.8,
        capacityKg = 2000
    )
}

enum class OrderStatus(val label: String) {
    SEARCHING("Mencari Driver"),
    PICKUP("Menuju Lokasi Jemput"),
    LOADING("Proses Muat Barang"),
    TRANSIT("Dalam Perjalanan"),
    COMPLETED("Selesai"),
    SCHEDULED("Terjadwal")
}

enum class PaymentMethod(val label: String, val subtitle: String) {
    RELOKAPAY("RelokaPay", "Instan & bebas biaya admin"),
    QRIS("QRIS", "Scan dari semua aplikasi bank/e-wallet"),
    EWALLET("GoPay / OVO / DANA", "Hubungkan dompet digital"),
    VA("Transfer Virtual Account", "BCA, Mandiri, BNI, BRI"),
    TUNAI("Tunai ke Driver", "Bayar langsung di titik tujuan")
}

data class MalangLocation(
    val id: String,
    val name: String,
    val area: String,
    val address: String,
    val mapX: Float,
    val mapY: Float,
    val lat: Double,
    val lng: Double
)

data class UserProfile(
    val name: String,
    val email: String,
    val phone: String,
    val campusOrJob: String,
    val nimOrId: String,
    val ktmVerified: Boolean
)

data class DriverProfile(
    val name: String,
    val plate: String,
    val vehicle: String,
    val rating: Double,
    val tripsCount: Int,
    val phone: String
)

data class VoucherItem(
    val code: String,
    val title: String,
    val description: String,
    val isPercent: Boolean,
    val amount: Int,
    val maxDiscount: Int?,
    val minOrder: Int
)

data class PromoBanner(
    val id: String,
    val kicker: String,
    val title: String,
    val subtitle: String,
    val voucherCode: String
)

data class PopularRoute(
    val id: String,
    val fromId: String,
    val toId: String,
    val fromLabel: String,
    val toLabel: String,
    val distanceKm: Double,
    val durationMin: Int,
    val startingPrice: Int,
    val recommendedFleet: FleetId
)

data class CargoVolumeItem(
    val id: String,
    val name: String,
    val dimensions: String,
    val volumeM3: Double,
    val weightKg: Int,
    val minFleet: FleetId,
    val cargoChipName: String? = null
)

data class VolumeRecommendation(
    val fleetId: FleetId,
    val totalVolumeM3: Double,
    val totalWeightKg: Int,
    val totalItems: Int,
    val fillPercent: Int,
    val reason: String,
    val selectedChips: List<String>
)

data class PricingBreakdown(
    val baseFare: Int,
    val distanceFare: Int,
    val addonsFare: Int,
    val subtotal: Int,
    val discountAmount: Int,
    val totalPrice: Int,
    val appliedVoucher: VoucherItem?
)

data class OrderRecord(
    val id: String,
    val createdAt: String,
    val scheduledFor: String? = null,
    val serviceId: ServiceId,
    val fleetId: FleetId,
    val pickup: MalangLocation,
    val dropoff: MalangLocation,
    val pickupFloor: String,
    val dropoffFloor: String,
    val distanceKm: Double,
    val durationMin: Int,
    val helpersCount: Int,
    val packingBundle: Boolean,
    val insurance: Boolean,
    val cargoItems: List<String>,
    val driverNotes: String,
    val voucherCode: String? = null,
    val discountAmount: Int = 0,
    val paymentMethod: PaymentMethod,
    val baseFare: Int,
    val distanceFare: Int,
    val addonsFare: Int,
    val totalPrice: Int,
    val status: OrderStatus,
    val driver: DriverProfile,
    val rating: Int? = null,
    val tipAmount: Int? = null
)

enum class ChatSender { USER, DRIVER, SYSTEM }

data class ChatMessage(
    val id: String,
    val sender: ChatSender,
    val text: String,
    val timestamp: String
)

data class ChatThread(
    val id: String,
    val name: String,
    val role: String,
    val unread: Int,
    val messages: List<ChatMessage>
)

data class WalletTransaction(
    val id: String,
    val title: String,
    val date: String,
    val amount: Int
)

data class SavedAddress(
    val id: String,
    val label: String,
    val locationId: String,
    val detail: String,
    val floor: String
)
