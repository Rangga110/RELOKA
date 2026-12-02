package id.reloka.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.reloka.app.data.RelokaRepository
import id.reloka.app.model.*
import id.reloka.app.ui.components.MalangRouteMapCanvas
import id.reloka.app.ui.theme.*
import id.reloka.app.viewmodel.RelokaUiState
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingFlowSheet(
    state: RelokaUiState,
    onOpenVolumeCalculator: () -> Unit,
    onConfirmOrder: (OrderRecord) -> Unit,
    onClose: () -> Unit
) {
    var step by remember { mutableIntStateOf(1) }
    var pickupId by remember { mutableStateOf(state.presetPickupId) }
    var dropoffId by remember { mutableStateOf(state.presetDropoffId) }
    var pickupFloor by remember { mutableStateOf(RelokaRepository.floorOptions[1]) }
    var dropoffFloor by remember { mutableStateOf(RelokaRepository.floorOptions[0]) }
    var isScheduled by remember { mutableStateOf(false) }
    var fleetId by remember(state.presetFleetId) { mutableStateOf(state.presetFleetId) }
    var helpersCount by remember { mutableIntStateOf(state.presetServiceId.defaultHelpers) }
    var packingBundle by remember { mutableStateOf(state.presetServiceId.defaultPacking) }
    var insurance by remember { mutableStateOf(true) }
    var cargoItems by remember(state.presetCargoItems) { mutableStateOf(state.presetCargoItems) }
    var driverNotes by remember { mutableStateOf("") }
    var voucherInput by remember { mutableStateOf(state.presetVoucher) }
    var appliedVoucher by remember { mutableStateOf(state.presetVoucher) }
    var paymentMethod by remember { mutableStateOf(PaymentMethod.RELOKAPAY) }

    val pickup = RelokaRepository.malangLocations.find { it.id == pickupId } ?: RelokaRepository.malangLocations[0]
    val dropoff = RelokaRepository.malangLocations.find { it.id == dropoffId } ?: RelokaRepository.malangLocations[1]
    val (distanceKm, durationMin) = remember(pickup, dropoff) { RelokaRepository.calculateRouteMetrics(pickup, dropoff) }
    val pricing = remember(fleetId, distanceKm, helpersCount, packingBundle, insurance, appliedVoucher) {
        RelokaRepository.computeOrderPricing(fleetId, distanceKm, helpersCount, packingBundle, insurance, appliedVoucher)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = when (step) {
                                1 -> "Tentukan Rute Pindahan"
                                2 -> "Pilih Armada Reloka"
                                3 -> "Layanan & Detail Barang"
                                else -> "Ringkasan & Pembayaran"
                            },
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text("Langkah $step dari 4", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { if (step > 1) step-- else onClose() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.Close, contentDescription = "Tutup")
                    }
                }
            )
        },
        bottomBar = {
            Surface(shadowElevation = 8.dp, color = MaterialTheme.colorScheme.surface) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Estimasi Total (${fleetId.shortName})", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(RelokaRepository.formatRupiah(pricing.totalPrice), fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            if (step < 4) {
                                step++
                            } else {
                                val newOrder = OrderRecord(
                                    id = "RLK-${26200 + Random.nextInt(700)}",
                                    createdAt = "Baru saja · 09:42",
                                    scheduledFor = if (isScheduled) "Besok · 09:00 WIB" else null,
                                    serviceId = state.presetServiceId,
                                    fleetId = fleetId,
                                    pickup = pickup,
                                    dropoff = dropoff,
                                    pickupFloor = pickupFloor,
                                    dropoffFloor = dropoffFloor,
                                    distanceKm = distanceKm,
                                    durationMin = durationMin,
                                    helpersCount = helpersCount,
                                    packingBundle = packingBundle,
                                    insurance = insurance,
                                    cargoItems = cargoItems,
                                    driverNotes = driverNotes.ifBlank { "Kabari saat mendekati titik jemput ya Mas." },
                                    voucherCode = pricing.appliedVoucher?.code,
                                    discountAmount = pricing.discountAmount,
                                    paymentMethod = paymentMethod,
                                    baseFare = pricing.baseFare,
                                    distanceFare = pricing.distanceFare,
                                    addonsFare = pricing.addonsFare,
                                    totalPrice = pricing.totalPrice,
                                    status = if (isScheduled) OrderStatus.SCHEDULED else OrderStatus.SEARCHING,
                                    driver = state.driverProfile
                                )
                                onConfirmOrder(newOrder)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = if (step == 4) RelokaAmber else RelokaBlue)
                    ) {
                        Text(if (step < 4) "Lanjutkan" else "Pesan Reloka Sekarang", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (step) {
                1 -> {
                    item {
                        MalangRouteMapCanvas(pickup = pickup, dropoff = dropoff, distanceKm = distanceKm, durationMin = durationMin)
                    }
                    item {
                        Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Titik Jemput", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RelokaBlue)
                                RelokaRepository.malangLocations.take(5).forEach { loc ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().clickable { pickupId = loc.id }.padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(selected = pickupId == loc.id, onClick = { pickupId = loc.id })
                                        Text(loc.name, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                                HorizontalDivider()
                                Text("Titik Tujuan", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RelokaAmber)
                                RelokaRepository.malangLocations.drop(1).take(5).forEach { loc ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().clickable { dropoffId = loc.id }.padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(selected = dropoffId == loc.id, onClick = { dropoffId = loc.id })
                                        Text(loc.name, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Jadwalkan untuk besok (09:00 WIB)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Switch(checked = isScheduled, onCheckedChange = { isScheduled = it })
                            }
                        }
                    }
                }

                2 -> {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable { onOpenVolumeCalculator() },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Calculate, contentDescription = null, tint = RelokaBlue)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        if (state.recommendedByCalc) "Rekomendasi Aktif: ${fleetId.shortName}" else "Kalkulator Volume Barang Otomatis",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text("Hitung otomatis apakah cukup Blind Van atau Pickup", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text("Hitung", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RelokaBlue)
                            }
                        }
                    }
                    items(FleetId.entries.size) { index ->
                        val f = FleetId.entries[index]
                        val selected = f == fleetId
                        Surface(
                            modifier = Modifier.fillMaxWidth().clickable { fleetId = f },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = androidx.compose.foundation.BorderStroke(if (selected) 2.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(f.fleetName, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                    Text("${f.maxWeight} · ${f.dimensions} · ETA ${f.etaMinutes} mnt", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(Modifier.height(4.dp))
                                    Text(f.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(RelokaRepository.formatRupiah(f.basePrice), fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = RelokaBlue)
                            }
                        }
                    }
                }

                3 -> {
                    item {
                        Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column {
                                        Text("Tenaga Angkut (Helper)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text("+Rp 35.000/orang", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = { helpersCount = (helpersCount - 1).coerceAtLeast(0) }) {
                                            Icon(Icons.Default.Remove, contentDescription = null)
                                        }
                                        Text("$helpersCount", fontWeight = FontWeight.Bold)
                                        IconButton(onClick = { helpersCount = (helpersCount + 1).coerceAtMost(3) }) {
                                            Icon(Icons.Default.Add, contentDescription = null)
                                        }
                                    }
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column {
                                        Text("Paket Kardus & Bubble Wrap", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text("+Rp 25.000", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Switch(checked = packingBundle, onCheckedChange = { packingBundle = it })
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column {
                                        Text("Asuransi Barang", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text("+Rp 5.000", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Switch(checked = insurance, onCheckedChange = { insurance = it })
                                }
                            }
                        }
                    }
                    item {
                        Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Catatan untuk Driver", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                OutlinedTextField(
                                    value = driverNotes,
                                    onValueChange = { driverNotes = it },
                                    placeholder = { Text("Contoh: Masuk gang depan warung...", fontSize = 12.sp) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                4 -> {
                    item {
                        Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Kode Voucher Promo", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = voucherInput,
                                        onValueChange = { voucherInput = it },
                                        placeholder = { Text("MABAMALANG") },
                                        modifier = Modifier.weight(1f),
                                        singleLine = true
                                    )
                                    Button(onClick = { appliedVoucher = voucherInput }) {
                                        Text("Pakai")
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("Metode Pembayaran", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                PaymentMethod.entries.forEach { pm ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().clickable { paymentMethod = pm }.padding(vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(selected = paymentMethod == pm, onClick = { paymentMethod = pm })
                                        Column {
                                            Text(pm.label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                            Text(pm.subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Rincian Biaya", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Tarif Armada", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(RelokaRepository.formatRupiah(pricing.baseFare), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Biaya Jarak ($distanceKm km)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(RelokaRepository.formatRupiah(pricing.distanceFare), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Layanan Tambahan", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(RelokaRepository.formatRupiah(pricing.addonsFare), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                                if (pricing.discountAmount > 0) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Diskon Voucher", fontSize = 12.sp, color = RelokaGreen)
                                        Text("-${RelokaRepository.formatRupiah(pricing.discountAmount)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RelokaGreen)
                                    }
                                }
                                HorizontalDivider()
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Total Pembayaran", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Text(RelokaRepository.formatRupiah(pricing.totalPrice), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = RelokaBlue)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
