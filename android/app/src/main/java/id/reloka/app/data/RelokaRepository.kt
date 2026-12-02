package id.reloka.app.data

import id.reloka.app.model.*
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.*

object RelokaRepository {

    val malangLocations = listOf(
        MalangLocation("unmer", "Kampus Unmer Malang (Bandulan / Dieng)", "Sukun, Malang", "Jl. Terusan Dieng No. 62, Pisang Candi, Kec. Sukun, Malang", 96f, 132f, -7.9711, 112.6079),
        MalangLocation("sumbersari", "Jl. Sumbersari (Area UB/UM)", "Lowokwaru, Malang", "Jl. Sumbersari Gg. III No. 18, Lowokwaru, Kota Malang", 132f, 94f, -7.9574, 112.6132),
        MalangLocation("suhat", "Jl. Soekarno-Hatta (Suhat)", "Lowokwaru, Malang", "Jl. Soekarno-Hatta Kav. 42, Mojolangu, Malang", 162f, 52f, -7.9421, 112.6204),
        MalangLocation("dinoyo", "Dinoyo / Unisma", "Lowokwaru, Malang", "Jl. MT. Haryono No. 193, Dinoyo, Kec. Lowokwaru, Malang", 92f, 66f, -7.9378, 112.6061),
        MalangLocation("tlogomas", "Tlogomas (Kampus UMM)", "Lowokwaru, Malang", "Jl. Raya Tlogomas No. 246, Tlogomas, Lowokwaru, Malang", 52f, 44f, -7.9218, 112.5965),
        MalangLocation("sukun", "Sukun (Jl. S. Supriadi)", "Sukun, Malang", "Jl. S. Supriadi No. 88, Kec. Sukun, Kota Malang", 120f, 168f, -7.9912, 112.6194),
        MalangLocation("klojen", "Klojen / Alun-Alun Malang", "Klojen, Malang", "Jl. Basuki Rahmat No. 15, Kauman, Kec. Klojen, Malang", 178f, 128f, -7.9818, 112.6308),
        MalangLocation("sawojajar", "Perumahan Sawojajar", "Kedungkandang, Malang", "Jl. Danau Toba Blok E3 No. 11, Sawojajar, Malang", 278f, 124f, -7.9765, 112.6624),
        MalangLocation("blimbing", "Blimbing (Begawan / A. Yani)", "Blimbing, Malang", "Jl. Ahmad Yani No. 74, Purwodadi, Kec. Blimbing, Malang", 236f, 56f, -7.9395, 112.6461)
    )

    val floorOptions = listOf(
        "Lantai 1 (Akses Mudah)",
        "Lantai 2 Tanpa Lift",
        "Lantai 3+ Tanpa Lift",
        "Apartemen (Ada Lift)"
    )

    val cargoChips = listOf(
        "Kasur", "Lemari", "Kulkas", "Kardus Pakaian", "Meja Kerja", "Rak Buku", "Dispenser & Galon", "Monitor / PC"
    )

    val vouchers = listOf(
        VoucherItem("UNMERHEMAT", "Prioritas Mahasiswa UNMER", "Potongan Rp 20.000 & jemput kilat khusus KTM Unmer", false, 20000, null, 35000),
        VoucherItem("MABAMALANG", "Diskon Mahasiswa Malang", "Potongan Rp 15.000 khusus KTM Unmer, UB, UM & UMM", false, 15000, null, 40000),
        VoucherItem("AKHIRBULAN", "Pindahan Akhir Bulan Hemat", "Diskon 20% maks. Rp 25.000 semua armada pickup & van", true, 20, 25000, 60000),
        VoucherItem("SUHATHEMAT", "Promo Rute Lowokwaru - Suhat", "Potongan Rp 10.000 tanpa minimum transaksi", false, 10000, null, 18000)
    )

    val promoBanners = listOf(
        PromoBanner("promo-mhs", "PRIORITAS MAHASISWA UNMER", "Diskon 35% & Jemput Kilat Area Unmer Bandulan!", "Khusus KTM Universitas Merdeka Malang. Pakai kode UNMERHEMAT.", "UNMERHEMAT"),
        PromoBanner("promo-packing", "PAKET LENGKAP", "Paket Pindahan Akhir Bulan Hemat", "Sudah termasuk kardus & bubble wrap. Kode AKHIRBULAN.", "AKHIRBULAN")
    )

    val popularRoutes = listOf(
        PopularRoute("r4", "unmer", "klojen", "Bandulan (Unmer)", "Klojen", 3.9, 13, 65000, FleetId.BLIND_VAN),
        PopularRoute("r5", "unmer", "suhat", "Terusan Dieng (Unmer)", "Soekarno-Hatta (Suhat)", 4.9, 16, 65000, FleetId.BLIND_VAN),
        PopularRoute("r1", "sukun", "dinoyo", "Sukun", "Dinoyo", 5.4, 18, 65000, FleetId.BLIND_VAN),
        PopularRoute("r2", "sawojajar", "suhat", "Sawojajar", "Soekarno-Hatta (Suhat)", 7.2, 24, 115000, FleetId.PICKUP_BAK)
    )

    val cargoVolumeItems = listOf(
        CargoVolumeItem("kardus_sedang", "Kardus Pakaian / Buku", "50 x 40 x 40 cm", 0.08, 10, FleetId.MOTOR_BOX, "Kardus Pakaian"),
        CargoVolumeItem("koper_besar", "Koper Besar (28 inci)", "75 x 50 x 32 cm", 0.12, 18, FleetId.BLIND_VAN),
        CargoVolumeItem("kasur_lipat", "Kasur Lipat / Busa Single", "180 x 90 x 15 cm", 0.25, 12, FleetId.BLIND_VAN, "Kasur"),
        CargoVolumeItem("meja_belajar", "Meja Belajar / Kerja", "120 x 60 x 75 cm", 0.45, 22, FleetId.BLIND_VAN, "Meja Kerja"),
        CargoVolumeItem("rak_buku", "Rak Buku / Dispenser", "80 x 40 x 110 cm", 0.35, 16, FleetId.BLIND_VAN, "Rak Buku"),
        CargoVolumeItem("springbed", "Kasur Springbed Queen", "200 x 160 x 28 cm", 0.90, 42, FleetId.PICKUP_BAK, "Kasur"),
        CargoVolumeItem("kulkas", "Kulkas 1-2 Pintu", "60 x 60 x 145 cm", 0.52, 45, FleetId.PICKUP_BAK, "Kulkas"),
        CargoVolumeItem("lemari", "Lemari Pakaian 2 Pintu", "100 x 55 x 185 cm", 1.02, 60, FleetId.PICKUP_BAK, "Lemari"),
        CargoVolumeItem("mesin_cuci", "Mesin Cuci / Sofa 2 Dudukan", "130 x 75 x 80 cm", 0.78, 40, FleetId.PICKUP_BAK)
    )

    val defaultUser = UserProfile(
        name = "Raka Pratama",
        email = "raka.pratama@unmer.ac.id",
        phone = "0857-9012-3488",
        campusOrJob = "Universitas Merdeka Malang (Unmer)",
        nimOrId = "23041000142",
        ktmVerified = true
    )

    val defaultDriver = DriverProfile(
        name = "Budi Santoso",
        plate = "N 8492 AB",
        vehicle = "Daihatsu Gran Max Pickup",
        rating = 4.9,
        tripsCount = 412,
        phone = "0812-3345-8890"
    )

    val initialOrders = listOf(
        OrderRecord(
            id = "RLK-26118",
            createdAt = "28 Nov 2026 · 14:20",
            serviceId = ServiceId.KOST,
            fleetId = FleetId.BLIND_VAN,
            pickup = malangLocations[0],
            dropoff = malangLocations[6],
            pickupFloor = "Lantai 2 Tanpa Lift",
            dropoffFloor = "Lantai 1 (Akses Mudah)",
            distanceKm = 3.9,
            durationMin = 13,
            helpersCount = 1,
            packingBundle = true,
            insurance = true,
            cargoItems = listOf("Kasur", "Kardus Pakaian", "Meja Kerja"),
            driverNotes = "Masuk gang depan Kampus Unmer Jl. Terusan Dieng ya Mas.",
            voucherCode = "UNMERHEMAT",
            discountAmount = 20000,
            paymentMethod = PaymentMethod.RELOKAPAY,
            baseFare = 65000,
            distanceFare = 8600,
            addonsFare = 65000,
            totalPrice = 118600,
            status = OrderStatus.COMPLETED,
            driver = defaultDriver,
            rating = 5,
            tipAmount = 10000
        ),
        OrderRecord(
            id = "RLK-26140",
            createdAt = "01 Des 2026 · 08:15",
            scheduledFor = "05 Des 2026 · 09:00 WIB",
            serviceId = ServiceId.APARTEMEN,
            fleetId = FleetId.PICKUP_BAK,
            pickup = malangLocations[7],
            dropoff = malangLocations[1],
            pickupFloor = "Lantai 1 (Akses Mudah)",
            dropoffFloor = "Apartemen (Ada Lift)",
            distanceKm = 7.2,
            durationMin = 24,
            helpersCount = 1,
            packingBundle = false,
            insurance = true,
            cargoItems = listOf("Lemari", "Kulkas", "Kasur"),
            driverNotes = "Konfirmasi satpam Blok E3 sebelum masuk.",
            voucherCode = "AKHIRBULAN",
            discountAmount = 25000,
            paymentMethod = PaymentMethod.QRIS,
            baseFare = 115000,
            distanceFare = 33800,
            addonsFare = 40000,
            totalPrice = 163800,
            status = OrderStatus.SCHEDULED,
            driver = defaultDriver
        )
    )

    val initialChatThreads = listOf(
        ChatThread(
            id = "thread-budi",
            name = "Budi Santoso",
            role = "Mitra Driver Pickup · N 8492 AB",
            unread = 1,
            messages = listOf(
                ChatMessage("m1", ChatSender.SYSTEM, "Terhubung dengan Mitra Driver Reloka Malang.", "09:30"),
                ChatMessage("m2", ChatSender.DRIVER, "Halo Mas Raka, saya Budi mitra Reloka. Kapan pun siap pindahan di area Malang, tinggal kabari titik jemputnya ya!", "09:32")
            )
        ),
        ChatThread(
            id = "thread-cs",
            name = "Reloka Care Malang",
            role = "Bantuan Pelanggan · Respon Cepat",
            unread = 0,
            messages = listOf(
                ChatMessage("cs1", ChatSender.DRIVER, "Selamat pagi Sobat Reloka! Prioritas Verifikasi KTM Unmer Malang kamu sudah aktif. Pakai kode UNMERHEMAT untuk diskon Rp 20.000.", "Kemarin")
            )
        )
    )

    val initialWalletHistory = listOf(
        WalletTransaction("tx1", "Isi Saldo via QRIS", "29 Nov 2026 · 19:05", 300000),
        WalletTransaction("tx2", "Cashback Prioritas KTM Unmer Malang", "28 Nov 2026 · 15:10", 20000),
        WalletTransaction("tx3", "Pembayaran Order #RLK-26118", "28 Nov 2026 · 14:20", -118600)
    )

    val initialSavedAddresses = listOf(
        SavedAddress("addr1", "Kost Terusan Dieng (Unmer)", "unmer", "Kost Putra Merdeka, Kamar 2B (Jl. Terusan Dieng Gg. II)", "Lantai 2 Tanpa Lift"),
        SavedAddress("addr2", "Kost Sumbersari", "sumbersari", "Kost Melati, Kamar 4A (Gang III)", "Lantai 2 Tanpa Lift"),
        SavedAddress("addr3", "Rumah Keluarga Sawojajar", "sawojajar", "Jl. Danau Toba Blok E3 No. 11", "Lantai 1 (Akses Mudah)")
    )

    fun formatRupiah(amount: Int): String {
        val formatter = NumberFormat.getInstance(Locale("id", "ID"))
        val absVal = abs(amount)
        return if (amount < 0) "-Rp ${formatter.format(absVal)}" else "Rp ${formatter.format(absVal)}"
    }

    fun calculateRouteMetrics(pickup: MalangLocation, dropoff: MalangLocation): Pair<Double, Int> {
        if (pickup.id == dropoff.id) return 1.2 to 6
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(dropoff.lat - pickup.lat)
        val dLng = Math.toRadians(dropoff.lng - pickup.lng)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(pickup.lat)) * cos(Math.toRadians(dropoff.lat)) *
            sin(dLng / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        val roadKm = max(1.5, ((earthRadiusKm * c * 1.32) * 10.0).roundToInt() / 10.0)
        val durationMin = max(8, (roadKm * 3.1 + 2).roundToInt())
        return roadKm to durationMin
    }

    fun computeOrderPricing(
        fleet: FleetId,
        distanceKm: Double,
        helpersCount: Int,
        packingBundle: Boolean,
        insurance: Boolean,
        voucherCode: String
    ): PricingBreakdown {
        val baseFare = fleet.basePrice
        val chargeableKm = max(0.0, distanceKm - 2.0)
        val distanceFare = ((chargeableKm * fleet.perKmRate) / 100.0).roundToInt() * 100
        val addonsFare = helpersCount * 35000 + (if (packingBundle) 25000 else 0) + (if (insurance) 5000 else 0)
        val subtotal = baseFare + distanceFare + addonsFare

        val code = voucherCode.trim().uppercase()
        val matched = vouchers.find { it.code == code && subtotal >= it.minOrder }
        val discount = when {
            matched == null -> 0
            !matched.isPercent -> matched.amount
            else -> {
                val pct = (subtotal * matched.amount) / 100
                matched.maxDiscount?.let { min(pct, it) } ?: pct
            }
        }

        return PricingBreakdown(
            baseFare = baseFare,
            distanceFare = distanceFare,
            addonsFare = addonsFare,
            subtotal = subtotal,
            discountAmount = discount,
            totalPrice = max(0, subtotal - discount),
            appliedVoucher = matched
        )
    }

    fun recommendFleetByCargo(quantities: Map<String, Int>): VolumeRecommendation {
        var totalVolume = 0.0
        var totalWeight = 0
        var totalItems = 0
        var minFleetOrdinal = 0
        val bulkyNames = mutableListOf<String>()
        val chips = linkedSetOf<String>()

        for (item in cargoVolumeItems) {
            val qty = quantities[item.id] ?: 0
            if (qty <= 0) continue
            totalItems += qty
            totalVolume += item.volumeM3 * qty
            totalWeight += item.weightKg * qty
            if (item.minFleet.ordinal > minFleetOrdinal) {
                minFleetOrdinal = item.minFleet.ordinal
            }
            if (item.minFleet == FleetId.PICKUP_BAK) {
                bulkyNames.add(item.name)
            }
            item.cargoChipName?.let { chips.add(it) }
        }

        val roundedVolume = (totalVolume * 100.0).roundToInt() / 100.0
        if (totalItems == 0) {
            return VolumeRecommendation(
                fleetId = FleetId.BLIND_VAN,
                totalVolumeM3 = 0.0,
                totalWeightKg = 0,
                totalItems = 0,
                fillPercent = 0,
                reason = "Tambahkan daftar barang kamu di bawah untuk mendapatkan rekomendasi armada otomatis.",
                selectedChips = emptyList()
            )
        }

        val fleets = FleetId.entries
        var selectedFleet = fleets.last()
        for (i in minFleetOrdinal until fleets.size) {
            val f = fleets[i]
            if (roundedVolume <= f.capacityM3 && totalWeight <= f.capacityKg) {
                selectedFleet = f
                break
            }
        }

        val ratio = max(roundedVolume / selectedFleet.capacityM3, totalWeight.toDouble() / selectedFleet.capacityKg)
        val fillPercent = min(100, (ratio * 100).roundToInt())

        val reason = when (selectedFleet) {
            FleetId.MOTOR_BOX -> "Muatan ringkas ($roundedVolume m³ · $totalWeight kg) cukup pakai Motor Box agar lebih hemat."
            FleetId.BLIND_VAN -> "Total $roundedVolume m³ ($totalWeight kg) muat pas di Blind Van — tertutup rapat & aman dari hujan."
            FleetId.PICKUP_BAK -> if (bulkyNames.isNotEmpty()) {
                "Karena ada barang berdimensi tinggi (${bulkyNames.take(2).joinToString(" & ")}), disarankan memakai Pickup Bak."
            } else {
                "Total muatan $roundedVolume m³ ($totalWeight kg) melebihi kapasitas Blind Van, paling pas pakai Pickup Bak."
            }
            FleetId.TRUK_ENGKEL -> "Muatan besar ($roundedVolume m³ · $totalWeight kg) membutuhkan Truk Engkel (CDE) sekali jalan."
        }

        return VolumeRecommendation(
            fleetId = selectedFleet,
            totalVolumeM3 = roundedVolume,
            totalWeightKg = totalWeight,
            totalItems = totalItems,
            fillPercent = fillPercent,
            reason = reason,
            selectedChips = chips.toList()
        )
    }
}
