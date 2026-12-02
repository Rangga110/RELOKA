package id.reloka.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DriverModeScreen(
    state: RelokaUiState,
    activeOrder: OrderRecord?,
    onToggleOnline: (Boolean) -> Unit,
    onToggleDarkMode: () -> Unit,
    onAcceptSampleOrder: () -> Unit,
    onUpdateOrderStatus: (String, OrderStatus) -> Unit,
    onWithdrawEarnings: (Int, String) -> Unit,
    onSendDriverMessage: (String) -> Unit,
    onUpdateDriverProfile: (DriverProfile) -> Unit,
    onSwitchToUserMode: () -> Unit
) {
    var showEditDriverSheet by remember { mutableStateOf(false) }
    var showWithdrawSheet by remember { mutableStateOf(false) }
    var chatDraft by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // Driver Header
        Surface(color = RelokaSlate) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("RELOKA MITRA DRIVER", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF93C5FD))
                        Text(state.driverProfile.name, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        Text("${state.driverProfile.vehicle} · ${state.driverProfile.plate}", fontSize = 11.sp, color = Color(0xFFCBD5E1))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onToggleDarkMode,
                            modifier = Modifier
                                .size(38.dp)
                                .background(Color.White.copy(alpha = 0.14f), RoundedCornerShape(10.dp))
                        ) {
                            Icon(
                                imageVector = if (state.isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = "Mode Gelap / Terang",
                                tint = if (state.isDarkMode) RelokaAmber else Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        FilledTonalButton(
                            onClick = onSwitchToUserMode,
                            colors = ButtonDefaults.filledTonalButtonColors(containerColor = Color.White.copy(alpha = 0.16f), contentColor = Color.White)
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Mode User", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Surface(shape = RoundedCornerShape(14.dp), color = Color.White.copy(alpha = 0.1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                if (state.isDriverOnline) "Status Online · Siap Terima Order" else "Sedang Istirahat (Offline)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text("Area Siaga: Lowokwaru, Malang", fontSize = 11.sp, color = Color(0xFFCBD5E1))
                        }
                        Switch(checked = state.isDriverOnline, onCheckedChange = onToggleOnline)
                    }
                }
            }
        }

        when (state.activeDriverTab) {
            DriverTab.JOBS -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (!state.isDriverOnline) {
                        item {
                            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface) {
                                Column(modifier = Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Kamu sedang Offline", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                    Text("Aktifkan status Online di atas untuk menerima orderan.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    } else if (activeOrder != null) {
                        item {
                            MalangRouteMapCanvas(
                                pickup = activeOrder.pickup,
                                dropoff = activeOrder.dropoff,
                                distanceKm = activeOrder.distanceKm,
                                durationMin = activeOrder.durationMin,
                                trackingStatus = activeOrder.status
                            )
                        }
                        item {
                            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Column {
                                            Text("Pelanggan", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text(state.userProfile.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("Pendapatan Bersih", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text(RelokaRepository.formatRupiah((activeOrder.totalPrice * 0.85).toInt()), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = RelokaGreen)
                                        }
                                    }
                                    HorizontalDivider()
                                    Text("Jemput: ${activeOrder.pickup.name} (${activeOrder.pickupFloor})", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                    Text("Tujuan: ${activeOrder.dropoff.name} (${activeOrder.dropoffFloor})", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                    Text("Catatan: \"${activeOrder.driverNotes}\"", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                                    val (btnLabel, nextStatus) = when (activeOrder.status) {
                                        OrderStatus.SEARCHING -> "Terima Order & Menuju Jemput" to OrderStatus.PICKUP
                                        OrderStatus.PICKUP -> "Tiba di Lokasi · Mulai Muat Barang" to OrderStatus.LOADING
                                        OrderStatus.LOADING -> "Muat Selesai · Berangkat ke Tujuan" to OrderStatus.TRANSIT
                                        else -> "Selesaikan Pengantaran" to OrderStatus.COMPLETED
                                    }
                                    Button(
                                        onClick = { onUpdateOrderStatus(activeOrder.id, nextStatus) },
                                        modifier = Modifier.fillMaxWidth().height(48.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (nextStatus == OrderStatus.COMPLETED) RelokaGreen else MaterialTheme.colorScheme.primary
                                        )
                                    ) {
                                        Text(btnLabel, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    } else {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("ORDER MASUK BARU · 1.4 km dari posisimu", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                                    Text("Potensi Pendapatan: Rp 170.000 · Pickup Bak · 7.4 km", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = RelokaGreen)
                                    Text("Sumbersari (Area UB) -> Perumahan Sawojajar", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                    Button(
                                        onClick = onAcceptSampleOrder,
                                        modifier = Modifier.fillMaxWidth().height(46.dp),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Terima Order Sekarang", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            DriverTab.EARNINGS -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Surface(shape = RoundedCornerShape(16.dp), color = RelokaBlue) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Saldo Dompet Mitra", fontSize = 12.sp, color = Color(0xFFDBEAFE))
                                    Text(RelokaRepository.formatRupiah(state.driverBalance), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                }
                                Button(
                                    onClick = { showWithdrawSheet = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = RelokaAmber, contentColor = RelokaSlate)
                                ) {
                                    Text("Tarik Saldo", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("Pindahan Hari Ini", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("${state.driverTripsToday} Trip", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                            Surface(modifier = Modifier.weight(1f), shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("Rating Mitra", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("★ ${state.driverProfile.rating}", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                }
            }

            DriverTab.CHAT -> {
                val thread = state.chatThreads.first()
                Column(modifier = Modifier.fillMaxSize()) {
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(thread.messages) { msg ->
                            val isDriver = msg.sender == ChatSender.DRIVER
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = if (isDriver) Alignment.End else Alignment.Start
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isDriver) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                                ) {
                                    Text(
                                        msg.text,
                                        fontSize = 13.sp,
                                        color = if (isDriver) Color.White else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                                Text(msg.timestamp, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 4.dp) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("Saya sudah dekat titik jemput", "Barang sudah aman terikat").forEach { qr ->
                                    AssistChip(onClick = { onSendDriverMessage(qr) }, label = { Text(qr, fontSize = 11.sp) })
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = chatDraft,
                                    onValueChange = { chatDraft = it },
                                    placeholder = { Text("Balas pelanggan...", fontSize = 12.sp) },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                                IconButton(
                                    onClick = {
                                        onSendDriverMessage(chatDraft)
                                        chatDraft = ""
                                    },
                                    modifier = Modifier.size(46.dp).background(MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Kirim", tint = Color.White)
                                }
                            }
                        }
                    }
                }
            }

            DriverTab.PROFILE -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column {
                                        Text(state.driverProfile.name, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
                                        Text("${state.driverProfile.vehicle} · ${state.driverProfile.plate}", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                        Text(state.driverProfile.phone, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    OutlinedButton(onClick = { showEditDriverSheet = true }) {
                                        Text("Edit Profil", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Text("Armada Terverifikasi · STNK, SIM & Uji Kir Aktif", fontSize = 12.sp, color = RelokaGreen, fontWeight = FontWeight.Bold)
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
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (state.isDarkMode) Icons.Default.DarkMode else Icons.Default.LightMode,
                                        contentDescription = null,
                                        tint = RelokaAmber
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text("Mode Tampilan: ${if (state.isDarkMode) "Gelap" else "Terang"}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                        Text("Sesuaikan kenyamanan layar driver", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Switch(checked = state.isDarkMode, onCheckedChange = { onToggleDarkMode() })
                            }
                        }
                    }
                    item {
                        Button(
                            onClick = onSwitchToUserMode,
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Kembali ke Mode User (Pelanggan)", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (showWithdrawSheet) {
        ModalBottomSheet(onDismissRequest = { showWithdrawSheet = false }) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Tarik Saldo Mitra", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text("Saldo tersedia: ${RelokaRepository.formatRupiah(state.driverBalance)}", fontSize = 13.sp)
                Button(
                    onClick = {
                        onWithdrawEarnings(state.driverBalance.coerceAtMost(200000), "BCA")
                        showWithdrawSheet = false
                    },
                    enabled = state.driverBalance >= 50000,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Tarik ${RelokaRepository.formatRupiah(state.driverBalance.coerceAtMost(200000))} ke BCA", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    if (showEditDriverSheet) {
        var name by remember { mutableStateOf(state.driverProfile.name) }
        var vehicle by remember { mutableStateOf(state.driverProfile.vehicle) }
        var plate by remember { mutableStateOf(state.driverProfile.plate) }
        var phone by remember { mutableStateOf(state.driverProfile.phone) }

        ModalBottomSheet(onDismissRequest = { showEditDriverSheet = false }) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Edit Profil Mitra Driver", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Mitra") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = vehicle, onValueChange = { vehicle = it }, label = { Text("Armada") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = plate, onValueChange = { plate = it }, label = { Text("Plat Nomor") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("No. HP") }, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        onUpdateDriverProfile(state.driverProfile.copy(name = name, vehicle = vehicle, plate = plate, phone = phone))
                        showEditDriverSheet = false
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Simpan Profil Mitra", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}
