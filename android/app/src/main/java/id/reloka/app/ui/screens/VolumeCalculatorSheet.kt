package id.reloka.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.reloka.app.data.RelokaRepository
import id.reloka.app.model.FleetId
import id.reloka.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VolumeCalculatorSheet(
    initialQuantities: Map<String, Int>,
    onApplyRecommendation: (FleetId, Map<String, Int>, List<String>) -> Unit,
    onClose: () -> Unit
) {
    var quantities by remember { mutableStateOf(initialQuantities) }
    val recommendation = remember(quantities) { RelokaRepository.recommendFleetByCargo(quantities) }
    val fleet = recommendation.fleetId

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Kalkulator Volume Barang", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text("Rekomendasi otomatis Blind Van vs Pickup", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = { quantities = emptyMap() }) {
                        Icon(Icons.Default.RestartAlt, contentDescription = "Reset")
                    }
                }
            )
        },
        bottomBar = {
            Surface(shadowElevation = 8.dp, color = MaterialTheme.colorScheme.surface) {
                Button(
                    onClick = { onApplyRecommendation(fleet, quantities, recommendation.selectedChips) },
                    enabled = recommendation.totalItems > 0,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Pilih ${fleet.shortName} (${recommendation.totalItems} barang)", fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
        ) {
            // Live Recommendation Summary
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                color = RelokaSlate
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = RelokaAmber, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Rekomendasi Armada", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = RelokaAmber)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(fleet.fleetName, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Text("Mulai ${RelokaRepository.formatRupiah(fleet.basePrice)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF93C5FD))
                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Volume: ${recommendation.totalVolumeM3} / ${fleet.capacityM3} m³", fontSize = 11.sp, color = Color(0xFFCBD5E1))
                        Text("Berat: ${recommendation.totalWeightKg} / ${fleet.capacityKg} kg", fontSize = 11.sp, color = Color(0xFFCBD5E1))
                    }
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { (recommendation.fillPercent / 100f).coerceIn(0.04f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (recommendation.fillPercent >= 85) RelokaAmber else RelokaBlue,
                        trackColor = Color.White.copy(alpha = 0.18f)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(recommendation.reason, fontSize = 11.sp, color = Color(0xFFE2E8F0))
                }
            }

            // Presets
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "Anak Kost Standar" to mapOf("kardus_sedang" to 4, "koper_besar" to 1, "kasur_lipat" to 1, "meja_belajar" to 1),
                    "Kost + Perabot Besar" to mapOf("kardus_sedang" to 5, "springbed" to 1, "kulkas" to 1, "lemari" to 1),
                    "Kirim Kardus Saja" to mapOf("kardus_sedang" to 2)
                ).forEach { (label, preset) ->
                    FilterChip(
                        selected = false,
                        onClick = { quantities = preset },
                        label = { Text(label, fontSize = 11.sp) }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(RelokaRepository.cargoVolumeItems) { item ->
                    val qty = quantities[item.id] ?: 0
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (qty > 0) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                Text("${item.dimensions} · ${item.volumeM3} m³ · ${item.weightKg} kg", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (item.minFleet == FleetId.PICKUP_BAK) {
                                    Text("Minimal Pickup Bak", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = RelokaAmber)
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                IconButton(
                                    onClick = { quantities = quantities + (item.id to (qty - 1).coerceAtLeast(0)) },
                                    enabled = qty > 0,
                                    modifier = Modifier.size(34.dp).border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = "Kurangi", modifier = Modifier.size(16.dp))
                                }
                                Text("$qty", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                IconButton(
                                    onClick = { quantities = quantities + (item.id to qty + 1) },
                                    modifier = Modifier.size(34.dp).background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(10.dp))
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Tambah", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
