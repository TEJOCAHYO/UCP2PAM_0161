package com.example.peternakanku.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.peternakanku.data.model.HewanDto
import com.example.peternakanku.data.model.HewanRequest
import com.example.peternakanku.ui.viewmodel.TernakViewModel
import java.text.NumberFormat
import java.util.Locale

private val EmeraldPrimary = Color(0xFF1B5E20)
private val EmeraldLight = Color(0xFFE8F5E9)

private fun formatRupiah(amount: Int): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    formatter.maximumFractionDigits = 0
    return formatter.format(amount)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: TernakViewModel,
    onAddHewan: () -> Unit,
    onSelectHewan: (HewanDto) -> Unit,
    onLogout: () -> Unit
) {
    val session by viewModel.userSession.collectAsState()
    val hewanList by viewModel.filteredHewanList.collectAsState()
    val totalCount by viewModel.totalCount.collectAsState()
    val tersediaCount by viewModel.tersediaCount.collectAsState()
    val terjualCount by viewModel.terjualCount.collectAsState()
    val selectedJenis by viewModel.selectedJenis.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) { viewModel.loadHewan() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("TernakKU", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 18.sp)
                        Text("Halo, ${session.username}", color = Color(0xFFC8E6C9), fontSize = 12.sp)
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.loadHewan() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = Color.White)
                    }
                    IconButton(onClick = { viewModel.logout(onLogout) }) {
                        Icon(Icons.Default.Close, contentDescription = "Logout", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = EmeraldPrimary)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddHewan,
                containerColor = EmeraldPrimary,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Ternak")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            // Rekap 3 Statistik Utama: Total, Tersedia, Terjual
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCard("Total Ternak", totalCount.toString(), EmeraldLight, EmeraldPrimary, Modifier.weight(1f))
                StatCard("Tersedia", tersediaCount.toString(), Color(0xFFE0F2F1), Color(0xFF00695C), Modifier.weight(1f))
                StatCard("Terjual", terjualCount.toString(), Color(0xFFFFF8E1), Color(0xFFEF6C00), Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Pencarian Nama / Jenis Hewan
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateSearch(it) },
                placeholder = { Text("Cari nama atau jenis hewan...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Filter Kategori Jenis Ternak
            Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                listOf("Semua", "Sapi", "Kambing", "Domba", "Ayam").forEach { jenis ->
                    FilterChip(
                        selected = selectedJenis == jenis,
                        onClick = { viewModel.updateJenisFilter(jenis) },
                        label = { Text(jenis) },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            uiState.errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
            }

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = EmeraldPrimary)
                }
            } else if (hewanList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Belum ada data katalog hewan. Tekan + untuk menambah.", color = Color.Gray)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(hewanList) { hewan ->
                        HewanItemCard(hewan = hewan, onClick = { onSelectHewan(hewan) })
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, bg: Color, fg: Color, modifier: Modifier) {
    Card(colors = CardDefaults.cardColors(containerColor = bg), shape = RoundedCornerShape(10.dp), modifier = modifier) {
        Column(modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = fg)
            Text(label, fontSize = 11.sp, color = fg, maxLines = 1)
        }
    }
}

@Composable
private fun HewanItemCard(hewan: HewanDto, onClick: () -> Unit) {
    val isTerjual = hewan.status.equals("terjual", ignoreCase = true)
    val badgeColor = if (isTerjual) Color(0xFFEF6C00) else Color(0xFF2E7D32)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(hewan.nama, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("Jenis: ${hewan.jenis}", fontSize = 13.sp, color = Color.DarkGray)
                Text("Harga: ${formatRupiah(hewan.harga)}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = EmeraldPrimary)
                if (!hewan.tanggalLahir.isNullOrBlank()) {
                    Text("Lahir: ${hewan.tanggalLahir}", fontSize = 12.sp, color = Color.Gray)
                }
            }
            Surface(color = badgeColor.copy(alpha = 0.15f), shape = RoundedCornerShape(8.dp)) {
                Text(
                    text = hewan.status.uppercase(),
                    color = badgeColor,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailHewanScreen(
    hewan: HewanDto,
    viewModel: TernakViewModel,
    onEdit: () -> Unit,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Hapus Data Ternak") },
            text = { Text("Yakin ingin menghapus ${hewan.nama} (${hewan.jenis}) secara permanen?") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    viewModel.deleteHewan(hewan.id) { onBack() }
                }) { Text("Hapus", color = Color.Red, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Batal") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail ${hewan.nama}", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.Close, contentDescription = "Kembali", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = EmeraldPrimary)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(hewan.nama, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Text("Jenis Hewan: ${hewan.jenis}")
                    Text("Tanggal Lahir: ${hewan.tanggalLahir ?: "-"}")
                    Text("Harga: ${formatRupiah(hewan.harga)}", fontWeight = FontWeight.SemiBold, color = EmeraldPrimary)
                    Text("Status Penjualan: ${hewan.status.uppercase()}", fontWeight = FontWeight.Bold)
                }
            }

            // Tombol Aksi Cepat Ubah Status (Tersedia <-> Terjual)
            val isTersedia = hewan.status.equals("tersedia", ignoreCase = true)
            Button(
                onClick = {
                    val nextStatus = if (isTersedia) "terjual" else "tersedia"
                    val req = HewanRequest(
                        nama = hewan.nama,
                        jenis = hewan.jenis,
                        tanggalLahir = hewan.tanggalLahir ?: "2025-01-01",
                        harga = hewan.harga,
                        status = nextStatus
                    )
                    viewModel.saveHewan(hewan.id, req) { onBack() }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isTersedia) Color(0xFFEF6C00) else Color(0xFF00695C)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isTersedia) "Tandai Sudah Terjual" else "Ubah Status Jadi Tersedia")
            }

            uiState.errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = onEdit,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Edit Data")
                }

                OutlinedButton(
                    onClick = { showDeleteDialog = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Hapus")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormHewanScreen(
    existingHewan: HewanDto?,
    viewModel: TernakViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val isEdit = existingHewan != null

    var nama by remember { mutableStateOf(existingHewan?.nama ?: "") }
    var jenis by remember { mutableStateOf(existingHewan?.jenis ?: "Sapi") }
    var tanggalLahir by remember { mutableStateOf(existingHewan?.tanggalLahir ?: "2025-01-15") }
    var hargaText by remember { mutableStateOf(existingHewan?.harga?.toString() ?: "") }
    var status by remember { mutableStateOf(existingHewan?.status ?: "tersedia") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "Edit Data Hewan" else "Tambah Katalog Hewan", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.Close, contentDescription = "Kembali", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = EmeraldPrimary)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = nama,
                onValueChange = { nama = it },
                label = { Text("Nama / Kode Hewan (contoh: Sapi Limousin 01)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Jenis Hewan:", fontWeight = FontWeight.Medium, fontSize = 13.sp)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                listOf("Sapi", "Kambing", "Domba", "Ayam").forEach { item ->
                    FilterChip(
                        selected = jenis == item,
                        onClick = { jenis = item },
                        label = { Text(item) },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            }

            OutlinedTextField(
                value = tanggalLahir,
                onValueChange = { tanggalLahir = it },
                label = { Text("Tanggal Lahir (YYYY-MM-DD)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = hargaText,
                onValueChange = { hargaText = it },
                label = { Text("Harga (Rp)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Status Ketersediaan:", fontWeight = FontWeight.Medium, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("tersedia", "terjual").forEach { st ->
                    FilterChip(
                        selected = status == st,
                        onClick = { status = st },
                        label = { Text(st.replaceFirstChar { it.uppercase() }) }
                    )
                }
            }

            uiState.errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    val hargaVal = hargaText.toIntOrNull() ?: 0
                    val req = HewanRequest(
                        nama = nama.trim(),
                        jenis = jenis,
                        tanggalLahir = tanggalLahir.trim(),
                        harga = hargaVal,
                        status = status
                    )
                    viewModel.saveHewan(existingHewan?.id, req) { onBack() }
                },
                enabled = !uiState.isLoading && nama.isNotBlank() && tanggalLahir.isNotBlank() && (hargaText.toIntOrNull() ?: 0) > 0,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                if (uiState.isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp))
                else Text(if (isEdit) "Simpan Perubahan" else "Simpan Data Hewan", fontWeight = FontWeight.Bold)
            }
        }
    }
}
