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
import model.EquipmentRequest
import ui.viewmodel.EquipmentActionUiState
import ui.viewmodel.EquipmentViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormEquipmentScreen(
    equipmentId: String?,
    viewModel: EquipmentViewModel,
    onNavigateBack: () -> Unit
) {
    val isEditMode = !equipmentId.isNullOrBlank()
    val selectedEquipment by viewModel.selectedEquipment.collectAsState()
    val actionState by viewModel.actionState.collectAsState()

    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Audio") }
    var description by remember { mutableStateOf("") }
    var totalStockText by remember { mutableStateOf("") }
    var availableStockText by remember { mutableStateOf("") }
    var condition by remember { mutableStateOf("BAIK") }
    var localError by remember { mutableStateOf<String?>(null) }

    val categories = listOf("Audio", "Visual", "Komunikasi", "Pencahayaan", "Dokumentasi")
    val conditions = listOf("BAIK", "RUSAK_RINGAN", "RUSAK_BERAT")

    LaunchedEffect(equipmentId) {
        if (isEditMode && equipmentId != null) {
            viewModel.loadEquipmentById(equipmentId)
        }
    }

    LaunchedEffect(selectedEquipment, isEditMode) {
        if (isEditMode && selectedEquipment != null && selectedEquipment!!.id == equipmentId) {
            name = selectedEquipment!!.name
            category = selectedEquipment!!.category
            description = selectedEquipment!!.description ?: ""
            totalStockText = selectedEquipment!!.totalStock.toString()
            availableStockText = selectedEquipment!!.availableStock.toString()
            condition = selectedEquipment!!.condition
        }
    }

    LaunchedEffect(actionState) {
        if (actionState is EquipmentActionUiState.Success) {
            viewModel.resetActionState()
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Edit Peralatan" else "Tambah Peralatan") },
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
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nama Peralatan") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text(text = "Kategori", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.take(3).forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat) }
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.drop(3).forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat) }
                    )
                }
            }

            OutlinedTextField(
                value = totalStockText,
                onValueChange = { totalStockText = it },
                label = { Text("Total Stok") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            if (isEditMode) {
                OutlinedTextField(
                    value = availableStockText,
                    onValueChange = { availableStockText = it },
                    label = { Text("Stok Tersedia") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Text(text = "Kondisi", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                conditions.forEach { cond ->
                    FilterChip(
                        selected = condition == cond,
                        onClick = { condition = cond },
                        label = { Text(cond) }
                    )
                }
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Deskripsi (Opsional)") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            localError?.let {
                Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            if (actionState is EquipmentActionUiState.Error) {
                Text(
                    text = (actionState as EquipmentActionUiState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    val totalStock = totalStockText.toIntOrNull()
                    val availableStock = availableStockText.toIntOrNull()
                    if (name.isBlank() || totalStock == null || totalStock <= 0) {
                        localError = "Nama alat dan total stok (> 0) wajib diisi."
                        return@Button
                    }
                    localError = null
                    val request = EquipmentRequest(
                        name = name.trim(),
                        category = category,
                        description = description.trim().ifBlank { null },
                        totalStock = totalStock,
                        availableStock = if (isEditMode) availableStock else totalStock,
                        condition = condition
                    )
                    if (isEditMode && equipmentId != null) {
                        viewModel.updateEquipment(equipmentId, request)
                    } else {
                        viewModel.createEquipment(request)
                    }
                },
                enabled = actionState !is EquipmentActionUiState.Loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(if (isEditMode) "Simpan Perubahan" else "Tambah Peralatan")
            }
        }
    }
}