package id.reloka.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.reloka.app.data.RelokaRepository
import id.reloka.app.model.FleetId
import id.reloka.app.model.OrderRecord
import id.reloka.app.model.OrderStatus
import id.reloka.app.model.ServiceId
import id.reloka.app.ui.theme.*

@Composable
fun OrdersScreen(
    orders: List<OrderRecord>,
    onTrackOrder: (String) -> Unit,
    onRebookOrder: (ServiceId, FleetId, String, String) -> Unit,
    onCancelScheduled: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Berlangsung, 1: Riwayat, 2: Terjadwal

    val activeOrders = orders.filter {
        it.status == OrderStatus.SEARCHING || it.status == OrderStatus.PICKUP ||
            it.status == OrderStatus.LOADING || it.status == OrderStatus.TRANSIT
    }
    val completedOrders = orders.filter { it.status == OrderStatus.COMPLETED }
    val scheduledOrders = orders.filter { it.status == OrderStatus.SCHEDULED }

    val list = when (selectedTab) {
        0 -> activeOrders
        1 -> completedOrders
        else -> scheduledOrders
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Text("Pesanan Saya", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
        Text("Pantau pindahan berlangsung, jadwal, dan riwayat struk", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Spacer(Modifier.height(14.dp))

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Berlangsung (${activeOrders.size})", fontSize = 11.sp) })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Riwayat (${completedOrders.size})", fontSize = 11.sp) })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Terjadwal (${scheduledOrders.size})", fontSize = 11.sp) })
        }

        Spacer(Modifier.height(14.dp))

        if (list.isEmpty()) {
            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Belum ada pesanan di kategori ini", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text("Pesanan yang kamu buat di Beranda akan muncul di sini.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(list) { order ->
                    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("#${order.id} · ${order.fleetId.shortName}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(order.status.label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                            Text("${order.pickup.name} -> ${order.dropoff.name}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Text(order.scheduledFor ?: "${order.createdAt} · ${order.distanceKm} km", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            HorizontalDivider()
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(RelokaRepository.formatRupiah(order.totalPrice), fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
                                when (order.status) {
                                    OrderStatus.COMPLETED -> Button(onClick = { onRebookOrder(order.serviceId, order.fleetId, order.pickup.id, order.dropoff.id) }) {
                                        Text("Pesan Lagi", fontSize = 12.sp)
                                    }
                                    OrderStatus.SCHEDULED -> OutlinedButton(onClick = { onCancelScheduled(order.id) }) {
                                        Text("Batalkan", fontSize = 12.sp, color = RelokaRed)
                                    }
                                    else -> Button(
                                        onClick = { onTrackOrder(order.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = RelokaAmber)
                                    ) {
                                        Text("Lacak Live", fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
