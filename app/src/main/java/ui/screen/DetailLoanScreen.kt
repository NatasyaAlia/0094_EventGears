package ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ui.viewmodel.LoanActionUiState
import ui.viewmodel.LoanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailLoanScreen(
    loanId: String,
    isAdmin: Boolean,
    loanViewModel: LoanViewModel,
    onNavigateBack: () -> Unit,
    onVerifyReturnClick: (String) -> Unit
) {
    val selectedLoan by loanViewModel.selectedLoan.collectAsState()
    val actionState by loanViewModel.actionState.collectAsState()
    var adminNote by remember { mutableStateOf("") }

    LaunchedEffect(loanId) {
        loanViewModel.loadLoanById(loanId)
    }

    LaunchedEffect(actionState) {
        if (actionState is LoanActionUiState.Success) {
            loanViewModel.resetActionState()
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Peminjaman") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { innerPadding ->
        val loan = selectedLoan
        if (loan == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = loan.equipmentName ?: "Peralatan #${loan.equipmentId.take(6)}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                AssistChip(onClick = {}, label = { Text("Status: ${loan.status}") })
                HorizontalDivider()

                if (!loan.userName.isNullOrBlank()) {
                    LoanDetailRow("Peminjam", loan.userName)
                }
                LoanDetailRow("Jumlah", "${loan.quantity} unit")
                LoanDetailRow("Tanggal Pinjam", loan.borrowDate)
                LoanDetailRow("Tanggal Kembali", loan.returnDate)
                LoanDetailRow("Keperluan", loan.purpose ?: "-")
                if (!loan.adminNote.isNullOrBlank()) {
                    LoanDetailRow("Catatan Admin", loan.adminNote)
                }

                if (actionState is LoanActionUiState.Error) {
                    Text(
                        text = (actionState as LoanActionUiState.Error).message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                if (isAdmin && loan.status == "PENDING") {
                    OutlinedTextField(
                        value = adminNote,
                        onValueChange = { adminNote = it },
                        label = { Text("Catatan Admin (wajib jika menolak)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { loanViewModel.rejectLoan(loan.id, adminNote.ifBlank { "Pengajuan ditolak" }) },
                            modifier = Modifier.weight(1f),
                            enabled = actionState !is LoanActionUiState.Loading
                        ) {
                            Text("Tolak")
                        }
                        Button(
                            onClick = { loanViewModel.approveLoan(loan.id, adminNote.ifBlank { null }) },
                            modifier = Modifier.weight(1f),
                            enabled = actionState !is LoanActionUiState.Loading
                        ) {
                            Text("Setujui")
                        }
                    }
                }

                if (isAdmin && loan.status == "APPROVED") {
                    Button(
                        onClick = { onVerifyReturnClick(loan.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text("Verifikasi Pengembalian")
                    }
                }

                if (!isAdmin && loan.status == "PENDING") {
                    OutlinedButton(
                        onClick = { loanViewModel.cancelLoan(loan.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        enabled = actionState !is LoanActionUiState.Loading
                    ) {
                        Text("Batalkan Pengajuan", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
private fun LoanDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}