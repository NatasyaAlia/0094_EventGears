package ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import model.CreateLoanRequest
import ui.viewmodel.EquipmentViewModel
import ui.viewmodel.LoanActionUiState
import ui.viewmodel.LoanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormLoanScreen(
    equipmentId: String,
    equipmentViewModel: EquipmentViewModel,
    loanViewModel: LoanViewModel,
    onNavigateBack: () -> Unit
) {
    val selectedEquipment by equipmentViewModel.selectedEquipment.collectAsState()
    val actionState by loanViewModel.actionState.collectAsState()

    var quantityText by remember { mutableStateOf("1") }
    var borrowDate by remember { mutableStateOf("") }
    var returnDate by remember { mutableStateOf("") }
    var purpose by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(equipmentId) {
        equipmentViewModel.loadEquipmentById(equipmentId)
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
                title = { Text("Ajukan Peminjaman") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            selectedEquipment?.let { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(text = item.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Stok tersedia: ${item.availableStock} unit",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            OutlinedTextField(
                value = quantityText,
                onValueChange = { quantityText = it },
                label = { Text("Jumlah Unit") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = borrowDate,
                onValueChange = { borrowDate = it },
                label = { Text("Tanggal Pinjam (YYYY-MM-DD)") },
                placeholder = { Text("2026-12-30") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = returnDate,
                onValueChange = { returnDate = it },
                label = { Text("Tanggal Kembali (YYYY-MM-DD)") },
                placeholder = { Text("2027-01-02") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = purpose,
                onValueChange = { purpose = it },
                label = { Text("Keperluan / Nama Acara") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            localError?.let {
                Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            if (actionState is LoanActionUiState.Error) {
                Text(
                    text = (actionState as LoanActionUiState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    val qty = quantityText.toIntOrNull()
                    if (qty == null || qty <= 0) {
                        localError = "Jumlah unit harus lebih dari 0."
                        return@Button
                    }
                    if (borrowDate.isBlank() || returnDate.isBlank() || purpose.isBlank()) {
                        localError = "Tanggal pinjam, tanggal kembali, dan keperluan wajib diisi."
                        return@Button
                    }
                    localError = null
                    loanViewModel.createLoan(
                        CreateLoanRequest(
                            equipmentId = equipmentId,
                            quantity = qty,
                            borrowDate = borrowDate.trim(),
                            returnDate = returnDate.trim(),
                            purpose = purpose.trim()
                        )
                    )
                },
                enabled = actionState !is LoanActionUiState.Loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Kirim Pengajuan")
            }
        }
    }
}
