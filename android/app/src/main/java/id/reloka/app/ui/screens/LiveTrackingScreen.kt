package id.reloka.app.ui.screens

import androidx.compose.foundation.background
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
import id.reloka.app.model.OrderRecord
import id.reloka.app.model.OrderStatus
import id.reloka.app.ui.components.MalangRouteMapCanvas
import id.reloka.app.ui.theme.*
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveTrackingScreen(
    order: OrderRecord,
    onUpdateStatus: (String, OrderStatus) -> Unit,
    onCompleteWithReview: (String, Int, Int) -> Unit,
    onOpenChatWithDriver: () -> Unit,
    onClose: () -> Unit
) {
    var showRatingDialog by remember { mutableStateOf(false) }
    var rating by remember { mutableIntStateOf(5) }
    var tipAmount by remember { mutableIntStateOf(10000) }

    LaunchedEffect(order.id, order.status) {
        if (order.status == OrderStatus.SEARCHING) {
            delay(1800)
            onUpdateStatus(order.id, OrderStatus.PICKUP)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            if (order.status == OrderStatus.SEARCHING) "Mencari Driver Terdekat" else "Lacak Pindahan Live",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text("#${order.id}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        },
        bottomBar = {
            if (order.status != OrderStatus.SEARCHING && order.status != OrderStatus.COMPLETED) {
                Surface(shadowElevation = 8.dp, color = MaterialTheme.colorScheme.surface) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (order.status != OrderStatus.TRANSIT) {
                            OutlinedButton(
                                onClick = {
                                    val next = when (order.status) {
                                        OrderStatus.PICKUP -> OrderStatus.LOADING
                                        OrderStatus.LOADING -> OrderStatus.TRANSIT
                                        else -> OrderStatus.TRANSIT
                                    }
                                    onUpdateStatus(order.id, next)
                                },
                                modifier = Modifier.weight(1f).height(48.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Tahap Berikutnya", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Button(
                            onClick = { showRatingDialog = true },
                            modifier = Modifier.weight(1.3f).height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RelokaAmber)
                        ) {
                            Text("Simulasikan Selesai", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                        }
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
            item {
                MalangRouteMapCanvas(
                    pickup = order.pickup,
                    dropoff = order.dropoff,
                    distanceKm = order.distanceKm,
                    durationMin = order.durationMin,
                    trackingStatus = order.status
                )
            }

            if (order.status == OrderStatus.SEARCHING) {
                item {
                    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = RelokaBlue)
                            Spacer(Modifier.height(14.dp))
                            Text("Menghubungkan ke Mitra Reloka...", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text("Mencari armada terdekat di ${order.pickup.area}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            } else {
                item {
                    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier.size(48.dp).background(RelokaBlue, RoundedCornerShape(14.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("BS", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${order.driver.name} · ★ ${order.driver.rating}", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    Text("${order.driver.vehicle} · ${order.driver.plate}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilledTonalButton(onClick = onOpenChatWithDriver, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Chat Driver", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(onClick = {}, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Telepon", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                item {
                    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Status Pindahan", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            val steps = listOf(OrderStatus.PICKUP, OrderStatus.LOADING, OrderStatus.TRANSIT, OrderStatus.COMPLETED)
                            val currentIdx = steps.indexOf(order.status)
                            steps.forEachIndexed { idx, st ->
                                val done = idx <= currentIdx
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = if (done) RelokaGreen else MaterialTheme.colorScheme.outlineVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        st.label,
                                        fontSize = 13.sp,
                                        fontWeight = if (idx == currentIdx) FontWeight.Bold else FontWeight.Medium,
                                        color = if (done) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRatingDialog) {
        AlertDialog(
            onDismissRequest = { showRatingDialog = false },
            title = { Text("Pindahan Selesai!", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Beri rating & tip apresiasi untuk ${order.driver.name}:", fontSize = 13.sp)
                    Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                        (1..5).forEach { s ->
                            IconButton(onClick = { rating = s }) {
                                Icon(
                                    Icons.Default.Star,
                                    contentDescription = "$s bintang",
                                    tint = if (s <= rating) RelokaAmber else MaterialTheme.colorScheme.outlineVariant
                                )
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(0, 5000, 10000).forEach { tip ->
                            FilterChip(
                                selected = tipAmount == tip,
                                onClick = { tipAmount = tip },
                                label = { Text(if (tip == 0) "Tanpa Tip" else RelokaRepository.formatRupiah(tip), fontSize = 11.sp) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    showRatingDialog = false
                    onCompleteWithReview(order.id, rating, tipAmount)
                }) {
                    Text("Kirim Ulasan")
                }
            }
        )
    }
}
