package com.unpam.kelasmanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    KelasManagerApp()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KelasManagerApp() {
    val context = LocalContext.current
    val repository = remember { SiswaRepository(context) }
    val scope = rememberCoroutineScope()

    var siswaList by remember { mutableStateOf<List<Siswa>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }
    
    var showForm by remember { mutableStateOf(false) }
    var currentSiswa by remember { mutableStateOf<Siswa?>(null) }
    
    var showDeleteConfirm by remember { mutableStateOf<Siswa?>(null) }

    var totalSiswa by remember { mutableIntStateOf(0) }
    var averageIpk by remember { mutableDoubleStateOf(0.0) }
    var activeCount by remember { mutableIntStateOf(0) }

    fun loadData() {
        scope.launch(Dispatchers.IO) {
            val list = if (searchQuery.isBlank()) {
                repository.getAll()
            } else {
                repository.search(searchQuery)
            }
            val total = repository.getTotalSiswa()
            val avg = repository.getAverageIpk()
            val active = repository.getActiveSiswaCount()
            
            withContext(Dispatchers.Main) {
                siswaList = list
                totalSiswa = total
                averageIpk = avg
                activeCount = active
            }
        }
    }

    LaunchedEffect(searchQuery) {
        loadData()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kelas Manager") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                currentSiswa = null
                showForm = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Siswa")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // AppHeader (StatChip)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatChip("Total Siswa", totalSiswa.toString())
                StatChip("Rata-rata IPK", String.format("%.2f", averageIpk))
                StatChip("Aktif", activeCount.toString())
            }

            // SearchBar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Cari Nama atau NIM") },
                modifier = Modifier.fillMaxWidth()
            )

            // List Siswa
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(siswaList, key = { it.id }) { siswa ->
                    SiswaCard(
                        siswa = siswa,
                        onEdit = {
                            currentSiswa = it
                            showForm = true
                        },
                        onDelete = {
                            showDeleteConfirm = it
                        }
                    )
                }
            }
        }
    }

    if (showForm) {
        FormDialog(
            siswa = currentSiswa,
            onDismiss = { showForm = false },
            onSave = { siswa ->
                scope.launch(Dispatchers.IO) {
                    if (siswa.id == 0) {
                        repository.insert(siswa)
                    } else {
                        repository.update(siswa)
                    }
                    withContext(Dispatchers.Main) {
                        loadData()
                        showForm = false
                    }
                }
            }
        )
    }

    showDeleteConfirm?.let { siswa ->
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = null },
            title = { Text("Konfirmasi Hapus") },
            text = { Text("Apakah Anda yakin ingin menghapus data ${siswa.nama}?") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch(Dispatchers.IO) {
                        repository.delete(siswa.id)
                        withContext(Dispatchers.Main) {
                            loadData()
                            showDeleteConfirm = null
                        }
                    }
                }) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
fun StatChip(label: String, value: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, style = MaterialTheme.typography.bodySmall)
            Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SiswaCard(siswa: Siswa, onEdit: (Siswa) -> Unit, onDelete: (Siswa) -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = siswa.nama, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(text = "NIM: ${siswa.nim} | Jurusan: ${siswa.jurusan}", style = MaterialTheme.typography.bodyMedium)
                Text(text = "IPK: ${siswa.ipk}", style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = if (siswa.statusAktif == 1) "Aktif" else "Tidak Aktif",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (siswa.statusAktif == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
            }
            Row {
                IconButton(onClick = { onEdit(siswa) }) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit")
                }
                IconButton(onClick = { onDelete(siswa) }) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
fun FormDialog(siswa: Siswa?, onDismiss: () -> Unit, onSave: (Siswa) -> Unit) {
    var nama by remember { mutableStateOf(siswa?.nama ?: "") }
    var nim by remember { mutableStateOf(siswa?.nim ?: "") }
    var jurusan by remember { mutableStateOf(siswa?.jurusan ?: "") }
    var ipkText by remember { mutableStateOf(siswa?.ipk?.toString() ?: "") }
    var statusAktif by remember { mutableStateOf(siswa?.statusAktif == 1) }

    var errorMsg by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (siswa == null) "Tambah Siswa" else "Edit Siswa") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (errorMsg.isNotEmpty()) {
                    Text(text = errorMsg, color = MaterialTheme.colorScheme.error)
                }
                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it },
                    label = { Text("Nama") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = nim,
                    onValueChange = { nim = it },
                    label = { Text("NIM") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = jurusan,
                    onValueChange = { jurusan = it },
                    label = { Text("Jurusan") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = ipkText,
                    onValueChange = { ipkText = it },
                    label = { Text("IPK") },
                    singleLine = true
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = statusAktif,
                        onCheckedChange = { statusAktif = it }
                    )
                    Text("Status Aktif")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (nama.isBlank() || nim.isBlank() || jurusan.isBlank() || ipkText.isBlank()) {
                    errorMsg = "Semua field harus diisi"
                    return@TextButton
                }
                val ipk = ipkText.toDoubleOrNull()
                if (ipk == null || ipk < 0.0 || ipk > 4.0) {
                    errorMsg = "IPK tidak valid (harus angka 0 - 4)"
                    return@TextButton
                }

                val newSiswa = Siswa(
                    id = siswa?.id ?: 0,
                    nama = nama,
                    nim = nim,
                    jurusan = jurusan,
                    ipk = ipk,
                    statusAktif = if (statusAktif) 1 else 0
                )
                onSave(newSiswa)
            }) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}