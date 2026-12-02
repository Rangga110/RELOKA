package id.reloka.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.reloka.app.model.SavedAddress
import id.reloka.app.model.UserProfile
import id.reloka.app.ui.theme.*
import id.reloka.app.viewmodel.RelokaUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    state: RelokaUiState,
    onToggleDarkMode: () -> Unit,
    onUpdateProfile: (UserProfile) -> Unit,
    onSwitchToDriverMode: () -> Unit,
    onRedeemPoints: (Int) -> Unit,
    onAddAddress: (SavedAddress) -> Unit,
    onDeleteAddress: (String) -> Unit,
    onBookFromAddress: (String) -> Unit,
    onOpenSupportChat: () -> Unit
) {
    var showEditSheet by remember { mutableStateOf(false) }
    var showAddAddrSheet by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // User Profile Card + Edit Profile Button
        item {
            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(56.dp).background(RelokaBlue, RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(state.userProfile.name.take(2).uppercase(), color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(state.userProfile.name, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
                            Text(state.userProfile.email, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(state.userProfile.phone, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        OutlinedButton(onClick = { showEditSheet = true }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Edit", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.School, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    if (state.userProfile.ktmVerified) "Verifikasi KTM Mahasiswa Malang – Aktif" else "Akun Reguler",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text("${state.userProfile.campusOrJob} · ID ${state.userProfile.nimOrId}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }

        // Mode Tampilan (Terang / Gelap)
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (state.isDarkMode) Icons.Default.DarkMode else Icons.Default.LightMode,
                                contentDescription = null,
                                tint = RelokaAmber
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                "Mode Tampilan: ${if (state.isDarkMode) "Gelap" else "Terang"}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                if (state.isDarkMode) "Nyaman di mata saat malam hari" else "Tampilan cerah & kontras tinggi",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(checked = state.isDarkMode, onCheckedChange = { onToggleDarkMode() })
                }
            }
        }

        // Toggle Mode Mitra Driver Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth().clickable { onSwitchToDriverMode() },
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier.size(42.dp).background(RelokaSlate, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.LocalShipping, contentDescription = null, tint = Color.White)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Beralih ke Mode Mitra Driver", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Text("Simulasi terima order & update rute driver", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Surface(shape = RoundedCornerShape(10.dp), color = RelokaAmber) {
                        Text("Buka", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                    }
                }
            }
        }

        // RelokaPoints
        item {
            Surface(shape = RoundedCornerShape(16.dp), color = RelokaSlate) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("RelokaPoints · Penjelajah Malang", fontSize = 12.sp, color = Color(0xFFCBD5E1))
                        Text("${state.relokaPoints} Poin", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    }
                    Button(
                        onClick = { onRedeemPoints(500) },
                        colors = ButtonDefaults.buttonColors(containerColor = RelokaAmber, contentColor = RelokaSlate)
                    ) {
                        Text("Tukar 500 Poin", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Saved Addresses
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Alamat Tersimpan", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                TextButton(onClick = { showAddAddrSheet = true }) {
                    Text("+ Tambah", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        items(state.savedAddresses) { addr ->
            Surface(
                modifier = Modifier.fillMaxWidth().clickable { onBookFromAddress(addr.locationId) },
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(addr.label, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text("${addr.detail} · ${addr.floor}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { onDeleteAddress(addr.id) }) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Help Center
        item {
            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface) {
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { onOpenSupportChat() }.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Pusat Bantuan & Chat CS", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text("Chat CS", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }

    if (showEditSheet) {
        var name by remember { mutableStateOf(state.userProfile.name) }
        var email by remember { mutableStateOf(state.userProfile.email) }
        var phone by remember { mutableStateOf(state.userProfile.phone) }
        var campus by remember { mutableStateOf(state.userProfile.campusOrJob) }
        var nim by remember { mutableStateOf(state.userProfile.nimOrId) }
        var ktm by remember { mutableStateOf(state.userProfile.ktmVerified) }

        ModalBottomSheet(onDismissRequest = { showEditSheet = false }) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Edit Profil Akun", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Lengkap") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("No. HP") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = campus, onValueChange = { campus = it }, label = { Text("Kampus / Instansi") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = nim, onValueChange = { nim = it }, label = { Text("NIM / ID") }, modifier = Modifier.fillMaxWidth())
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Verifikasi KTM Aktif", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Switch(checked = ktm, onCheckedChange = { ktm = it })
                }
                Button(
                    onClick = {
                        onUpdateProfile(UserProfile(name, email, phone, campus, nim, ktm))
                        showEditSheet = false
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Simpan Perubahan Profil", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    if (showAddAddrSheet) {
        var label by remember { mutableStateOf("") }
        var detail by remember { mutableStateOf("") }
        ModalBottomSheet(onDismissRequest = { showAddAddrSheet = false }) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Tambah Alamat Tersimpan", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Label Alamat") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = detail, onValueChange = { detail = it }, label = { Text("Detail Jalan / Gang") }, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        if (label.isNotBlank() && detail.isNotBlank()) {
                            onAddAddress(SavedAddress("addr-${System.currentTimeMillis()}", label, "sumbersari", detail, "Lantai 1 (Akses Mudah)"))
                            showAddAddrSheet = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Simpan Alamat", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}
