package ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import model.ReturnVerification
import ui.viewmodel.ReturnListUiState
import ui.viewmodel.ReturnViewModel
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReturnHistoryScreen(
    returnViewModel: ReturnViewModel,
    onNavigateBack: () -> Unit
) {
    val listState by returnViewModel.listState.collectAsState()
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        returnViewModel.loadReturns()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Riwayat Pengembalian") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = { returnViewModel.loadReturns() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Muat Ulang")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Cari nama alat atau kondisi...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )

            when (val state = listState) {
                is ReturnListUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is ReturnListUiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = state.message, color = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(onClick = { returnViewModel.loadReturns() }) {
                                Text("Coba Lagi")
                            }
                        }
                    }
                }
                is ReturnListUiState.Success -> {
                    val filtered = state.items.filter { item ->
                        val q = searchQuery.trim().lowercase()
                        q.isBlank() ||
                                (item.equipmentName?.lowercase()?.contains(q) == true) ||
                                item.returnCondition.lowercase().contains(q) ||
                                (item.borrowerName?.lowercase()?.contains(q) == true)
                    }
                    if (filtered.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Belum ada riwayat verifikasi pengembalian.")
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 24.dp)
                        ) {
                            items(filtered, key = { it.id }) { item ->
                                ReturnCard(item = item)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReturnCard(item: ReturnVerification) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.equipmentName ?: "Peminjaman #${item.loanId.take(6)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                AssistChip(
                    onClick = {},
                    label = { Text(item.returnCondition, style = MaterialTheme.typography.labelSmall) }
                )
            }
            if (!item.borrowerName.isNullOrBlank()) {
                Text(
                    text = "Peminjam: ${item.borrowerName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (!item.damageNotes.isNullOrBlank()) {
                Text(text = "Catatan: ${item.damageNotes}", style = MaterialTheme.typography.bodySmall)
            }
            if (!item.proofPhotoPath.isNullOrBlank()) {
                val photoFile = File(item.proofPhotoPath)
                if (photoFile.exists()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    AsyncImage(
                        model = photoFile,
                        contentDescription = "Bukti Pengembalian",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                    )
                }
            }
            if (!item.verifiedAt.isNullOrBlank()) {
                Text(
                    text = "Diverifikasi: ${item.verifiedAt.take(10)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}