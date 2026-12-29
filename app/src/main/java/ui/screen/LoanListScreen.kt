package ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import model.RentalRequest
import ui.viewmodel.LoanListUiState
import ui.viewmodel.LoanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoanListScreen(
    isAdmin: Boolean,
    loanViewModel: LoanViewModel,
    onNavigateBack: () -> Unit,
    onLoanClick: (String) -> Unit
) {
    val listState by loanViewModel.listState.collectAsState()
    var selectedStatus by remember { mutableStateOf("Semua") }
    var searchQuery by remember { mutableStateOf("") }

    val statuses = listOf("Semua", "PENDING", "APPROVED", "REJECTED", "RETURNED", "CANCELLED")

    LaunchedEffect(Unit) {
        loanViewModel.loadLoans(selectedStatus)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isAdmin) "Kelola Peminjaman" else "Peminjaman Saya") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = { loanViewModel.loadLoans(selectedStatus) }) {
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
                placeholder = { Text("Cari nama alat atau keperluan...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                statuses.forEach { status ->
                    FilterChip(
                        selected = selectedStatus == status,
                        onClick = {
                            selectedStatus = status
                            loanViewModel.loadLoans(status)
                        },
                        label = { Text(status) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            when (val state = listState) {
                is LoanListUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is LoanListUiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = state.message, color = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(onClick = { loanViewModel.loadLoans(selectedStatus) }) {
                                Text("Coba Lagi")
                            }
                        }
                    }
                }
                is LoanListUiState.Success -> {
                    val filtered = state.items.filter { loan ->
                        val q = searchQuery.trim().lowercase()
                        q.isBlank() ||
                                (loan.equipmentName?.lowercase()?.contains(q) == true) ||
                                (loan.purpose?.lowercase()?.contains(q) == true) ||
                                (loan.userName?.lowercase()?.contains(q) == true) ||
                                (loan.adminNote?.lowercase()?.contains(q) == true)
                    }
                    if (filtered.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Belum ada data peminjaman.")
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 24.dp)
                        ) {
                            items(filtered, key = { it.id }) { loan ->
                                LoanCard(loan = loan, isAdmin = isAdmin, onClick = { onLoanClick(loan.id) })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LoanCard(
    loan: RentalRequest,
    isAdmin: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = loan.equipmentName ?: "Peralatan #${loan.equipmentId.take(6)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                AssistChip(
                    onClick = onClick,
                    label = { Text(loan.status, style = MaterialTheme.typography.labelSmall) }
                )
            }
            if (isAdmin && !loan.userName.isNullOrBlank()) {
                Text(
                    text = "Peminjam: ${loan.userName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "Jumlah: ${loan.quantity} unit | ${loan.borrowDate} s.d. ${loan.returnDate}",
                style = MaterialTheme.typography.bodySmall
            )
            if (!loan.purpose.isNullOrBlank()) {
                Text(
                    text = "Keperluan: ${loan.purpose}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            val noteText = loan.adminNote?.takeIf { it.isNotBlank() }
            if (noteText != null || loan.status == "APPROVED" || loan.status == "REJECTED" || loan.status == "RETURNED") {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Catatan Admin: ${noteText ?: "-"}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}